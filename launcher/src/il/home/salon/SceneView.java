package il.home.salon;

import android.content.Context;
import android.graphics.Canvas;
import android.icu.text.SimpleDateFormat;
import android.os.SystemClock;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.Choreographer;
import android.view.Display;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/** Owns the frame loop: when to draw, what time it is, and (in a debug build) how long drawing took. */
final class SceneView extends View implements Choreographer.FrameCallback {
    private static final String TAG = "Salon";
    private static final long SECOND = 1_000_000_000L;
    private static final int FPS = 30;

    interface Listener {
        /** The size is known, and with it the size of a tile. */
        void sized(float tileW, float tileH);
        /** Once a minute, only while frames are being drawn. */
        void minute();
    }

    private final Ui ui;
    private final List<App> row = new ArrayList<App>(), grid = new ArrayList<App>();
    private final List<Ports.Port> ports = new ArrayList<Ports.Port>();
    private final Listener listener;
    private final World world = new World();
    private final Choreographer choreographer = Choreographer.getInstance();
    private Look look;
    private Scene scene;
    private Overlay overlay;
    private Panels panels;

    private boolean started, resumed, dreaming, screenOn = true, running, unsettled = true;
    private Weather.Reading reading;
    private int shownMinute = -1, shownDay = -1;
    private boolean shownFresh;
    private long nextClock, nextMinute;

    // set only by the test extras of a debug build
    private float fixedHour = -1;
    private Weather.Reading fixed;
    private int fixedPlace = -1;

    /** When stillness began, and when to try again for a scene that did not fit in memory. */
    private long stillSince, sceneRetry;
    private long period, target, last;
    // statistics for the current report
    private long since, drawSum, drawWorst;
    private int frames, missed;

    SceneView(Context context, Ui ui, Listener listener) {
        super(context);
        this.ui = ui;
        this.listener = listener;
        setFocusable(true);
        setDefaultFocusHighlightEnabled(false); // the ring is ours
    }

    // ---- what to show

    void setWeather(Weather.Reading r) {
        reading = r;
        shownMinute = -1;
        nextClock = 0;
    }

    /** hour or place below 0 follows the real clock; r null follows the real weather. */
    void fix(float hour, Weather.Reading r, int place) {
        fixedHour = hour;
        fixedPlace = place;
        fixed = r;
        shownMinute = -1;
        nextClock = 0;
    }

    void setApps(List<App> inRow, List<App> all) {
        row.clear();
        row.addAll(inRow);
        grid.clear();
        grid.addAll(all);
        names();
    }

    void setPorts(List<Ports.Port> l) {
        ports.clear();
        ports.addAll(l);
        names();
    }

    private void names() {
        if (look == null) return;
        for (App a : grid) {
            if (a.name != null) continue;
            a.name = look.fit(look.bold, a.label, 1.7f, look.tileW - 2 * look.q);
            a.caption = look.fit(look.plain, a.label, 1.45f, look.tileW + look.q);
        }
        for (Ports.Port p : ports) p.note = look.fit(look.plain, p.note, 1.7f, 18 * look.q);
    }

    void notice(String text) {
        if (panels != null) panels.notice(text);
    }

    /** A screen reader that asks also hears the time and the weather as they are now. */
    @Override public void onInitializeAccessibilityNodeInfo(AccessibilityNodeInfo info) {
        super.onInitializeAccessibilityNodeInfo(info);
        if (overlay != null) info.setContentDescription(getContentDescription() + ". " + overlay.spoken());
    }

    // ---- when to run

    void setStarted(boolean on) {
        started = on;
        if (on) unsettled = true;
        dreaming = false;
        update();
        if (!on) release();
    }

    /** Something of the system's covers part of the screen: stay visible, stand still. */
    void setResumed(boolean on) {
        resumed = on;
        update();
    }

    void setDreaming(boolean on) {
        dreaming = on;
        update();
    }

    /** Frees every bitmap, unless the scene can still be seen, moving or frozen. */
    void release() {
        if (started || scene == null) return;
        scene.release();
        overlay.release();
    }

    @Override public void onScreenStateChanged(int state) {
        super.onScreenStateChanged(state);
        screenOn = state != SCREEN_STATE_OFF;
        update();
    }

    /** Everything that was lettered or laid out in the old language is made again. */
    void languageChanged() {
        size(getWidth(), getHeight());
    }

    @Override protected void onSizeChanged(int w, int h, int ow, int oh) {
        size(w, h);
    }

    private void size(int w, int h) {
        if (scene != null) {
            scene.release();
            overlay.release();
        }
        scene = null;
        overlay = null;
        panels = null;
        look = null;
        if (w > 0 && h > 0) {
            look = new Look(w, h);
            scene = new Scene(world, w, h);
            overlay = new Overlay(ui, row, look);
            panels = new Panels(ui, grid, ports, look, overlay);
            for (App a : grid) a.name = null;
            names();
            shownMinute = -1;
            unsettled = true;
            listener.sized(look.tileW, look.tileH);
        }
        update();
    }

    @Override public boolean isOpaque() {
        return true;
    }

    private void update() {
        boolean run = started && resumed && !dreaming && screenOn && scene != null;
        if (run && !running && stillSince != 0 && SystemClock.elapsedRealtime() - stillSince > 30000) unsettled = true; // nobody remembers the old sky
        if (run && unsettled) { // also when only the size changed
            unsettled = false;
            clock();
            world.settle(world.hourTarget);
            overlay.settle();
            panels.settle();
        }
        if (run == running) return;
        running = run;
        if (run) {
            // the time may have moved while frozen, even by days; no need to replay it
            clock();
            world.hour = world.hourTarget;
            nextClock = 0;
            nextMinute = System.nanoTime() + 60 * SECOND;
            pace();
            choreographer.postFrameCallback(this);
            if (Flags.DEBUG) Log.i(TAG, "RESUMED");
        } else {
            choreographer.removeFrameCallback(this);
            stillSince = SystemClock.elapsedRealtime();
            if (Flags.DEBUG) Log.i(TAG, "PAUSED");
        }
    }

    /** Whole number of display refreshes per frame, never faster than asked: even spacing matters more than the exact rate. */
    private void pace() {
        Display d = getDisplay();
        float hz = d == null ? 60 : d.getRefreshRate();
        if (hz < 20) hz = 60;
        int every = Math.max(1, (int) Math.ceil(hz / FPS - .05f));
        period = (long) (1e9 / hz);
        target = period * every;
        last = 0;
        since = 0;
        if (Flags.DEBUG) {
            Log.i(TAG, String.format(Locale.US, "display %.2fHz, drawing every %d refresh = %.1ffps, view %dx%d", hz, every, hz / every, getWidth(), getHeight()));
        }
    }

    @Override public void doFrame(long now) {
        if (!running) return;
        if ((!overlay.ready() || !scene.ready()) && now >= sceneRetry) {
            long t = System.nanoTime();
            try {
                if (!overlay.ready()) overlay.build(); // the tiles and menu matter more than the view
                if (!scene.ready()) scene.build();
            } catch (OutOfMemoryError e) {
                Log.w(TAG, "no memory for the scene, going on without it: " + e);
                scene.release();
                sceneRetry = now + 10 * SECOND;
            }
            if (Flags.DEBUG) Log.i(TAG, "built caches in " + (System.nanoTime() - t) / 1000000 + "ms, bitmaps " + (scene.bytes() + overlay.bytes()) / 1024 + "KB");
            last = 0;
            since = 0;
            invalidate();
            choreographer.postFrameCallback(this);
            return;
        }
        if (last != 0 && now - last < target - period / 2) { // woke a refresh early
            choreographer.postFrameCallback(this);
            return;
        }
        float dt = 0;
        if (last != 0) {
            dt = Math.min((now - last) / 1e9f, .1f);
            if (now - last > target + period / 2) missed++;
        }
        last = now;
        if (now >= nextClock) {
            nextClock = now + SECOND;
            clock();
        }
        if (now >= nextMinute) {
            nextMinute = now + 60 * SECOND;
            listener.minute();
        }
        world.step(dt);
        overlay.setPlace(scene.showing());
        overlay.step(dt);
        panels.step(dt);
        invalidate(); // drawn later in this same refresh
        if (Flags.DEBUG) report(now);
        // sleep through the refreshes we skip
        long wait = target > period ? now + target - period + 2000000 - System.nanoTime() : 0;
        if (wait > 0) choreographer.postFrameCallbackDelayed(this, wait / 1000000);
        else choreographer.postFrameCallback(this);
    }

    private void report(long now) {
        if (since == 0) {
            since = now;
            frames = missed = 0;
            drawSum = drawWorst = 0;
        } else if (now - since >= 5 * SECOND) {
            Log.i(TAG, String.format(Locale.US, "frames=%d avg=%.2fms worst=%.2fms missed=%d target=%.1fms weather=%s hour=%.2f panel=%d",
                    frames, frames == 0 ? 0 : drawSum / 1e6 / frames, drawWorst / 1e6, missed, target / 1e6, World.KEYS[world.weather], world.hour, ui.panel));
            since = now;
            frames = missed = 0;
            drawSum = drawWorst = 0;
        }
    }

    @Override protected void onDraw(Canvas canvas) {
        if (scene == null || !overlay.ready()) {
            canvas.drawColor(0xff0b1230);
            return;
        }
        long t = Flags.DEBUG ? System.nanoTime() : 0;
        if (scene.ready()) scene.draw(canvas);
        else canvas.drawColor(0xff24405c);
        overlay.draw(canvas, 1 - panels.cover(), panels.away());
        panels.draw(canvas);
        if (Flags.DEBUG) {
            t = System.nanoTime() - t;
            frames++;
            drawSum += t;
            if (t > drawWorst) drawWorst = t;
        }
    }

    // ---- time

    private static String date(Calendar k) {
        if (Words.now.language.equals("he")) return Overlay.date(k.get(Calendar.DAY_OF_WEEK) - 1, k.get(Calendar.DAY_OF_MONTH), k.get(Calendar.MONTH));
        Locale l = Words.now.locale;
        String s = new SimpleDateFormat(DateFormat.getBestDateTimePattern(l, "EEEEdMMMM"), l).format(k.getTime());
        return s.substring(0, 1).toUpperCase(l) + s.substring(1);
    }

    /** Once a second: move the sun, decide who is out, and re-letter the overlay if what it says has changed. */
    private void clock() {
        long now = System.currentTimeMillis(), local = now + TimeZone.getDefault().getOffset(now);
        float h = fixedHour >= 0 ? fixedHour : local % 86400000L / 3600000f;
        Weather.Reading r = fixed != null ? fixed : reading;
        int condition = r == null ? World.CLEAR : Rules.condition(r.code, r.wind);
        float temp = r == null ? Float.NaN : r.temp, rise = r == null ? World.RISE : r.rise, set = r == null ? World.SET : r.set;
        world.hourTarget = h;
        if (fixedPlace >= 0) world.place = fixedPlace;
        else if (ui.panel != Ui.PLACES) world.place = ui.tour.at(local); // the view waits until the choosing is done
        world.set(condition, Rules.family(condition, temp, h, rise, set), temp, rise, set);

        // an old temperature is not shown, but the scene goes on with the last one known
        boolean fresh = r != null && (r == fixed || Rules.fresh(r.at, now));
        int minute = (int) (h * 60 + .01f), day = (int) (local / 86400000L);
        if (minute == shownMinute && day == shownDay && fresh == shownFresh) return;
        shownMinute = minute;
        shownDay = day;
        shownFresh = fresh;
        Calendar k = Calendar.getInstance();
        overlay.setText(String.format(Locale.US, "%02d:%02d", minute / 60, minute % 60),
                date(k),
                fresh ? Math.round(temp) + "°" : "", r == null ? "" : Rules.label(r.code, condition));
    }
}
