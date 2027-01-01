package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Process;
import android.util.Log;

/**
 * Shows one distant place behind the hills.
 *
 * A place is thousands of small shapes, far too many to draw every frame. A worker thread paints it
 * once into a bitmap, in the light of the moment, and again when the light has moved on; the new
 * picture fades in over the old one. Only what moves is drawn live.
 */
final class Backdrop {
    /** Nothing in a place reaches higher than this, except what it draws on the sky itself. */
    private static final double TOP = 112;
    static final float ARRIVE = 2.5f;
    private static final float RELIGHT = 1.2f;

    /** A place as painted at one moment, with its flag and its moving pieces. */
    static final class Picture {
        final Place place;
        final int index;
        final Light light = new Light();
        Rect[] src;
        Bitmap layer, atlas, cloth;

        Picture(Place place, int index) {
            this.place = place;
            this.index = index;
        }

        int bytes() {
            return (layer == null ? 0 : layer.getByteCount()) + (atlas == null ? 0 : atlas.getByteCount()) + (cloth == null ? 0 : cloth.getByteCount());
        }

        void release() {
            if (layer != null) layer.recycle();
            if (atlas != null) atlas.recycle();
            if (cloth != null) cloth.recycle();
            layer = atlas = cloth = null;
        }
    }

    private final World s;
    private final int W, top, height;
    private final float unit;
    private final Light light = new Light();
    private final Live live;
    private final Paint paint = new Paint();
    private final Handler main = new Handler(Looper.getMainLooper());
    private HandlerThread thread;
    private Handler worker;

    private Picture now, old;
    private boolean painting;
    /** Goes up on release, so that a picture finished too late is thrown away. */
    private int round;
    private double fadeFrom, paintedAt = -1e9, retryAt = -1e9;

    Backdrop(World s, Masks masks, int W, int H) {
        this.s = s;
        this.W = W;
        unit = W / 1000f;
        top = (int) (TOP * unit);
        height = masks.hillEnd[Land.MID] - top;
        live = new Live(s, light, masks, unit);
    }

    int bytes() {
        return (now == null ? 0 : now.bytes()) + (old == null ? 0 : old.bytes());
    }

    void release() {
        round++;
        painting = false;
        retryAt = paintedAt = -1e9;
        if (now != null) now.release();
        if (old != null) old.release();
        now = old = null;
        if (thread != null) thread.quitSafely();
        thread = null;
        worker = null;
    }

    /** The place in the newest picture, or -1 when there is none. */
    int showing() {
        return now == null ? -1 : now.index;
    }

    // ---- painting

    private void start(final Place place, final int index) {
        if (thread == null) {
            thread = new HandlerThread("places", Process.THREAD_PRIORITY_BACKGROUND);
            thread.start();
            worker = new Handler(thread.getLooper());
        }
        painting = true;
        final int mine = round;
        final Picture p = new Picture(place, index);
        p.light.copy(light);
        final float wind = s.wind;
        worker.post(new Runnable() {
            @Override public void run() {
                final boolean done = paint(p, W, top, height, wind);
                main.post(new Runnable() {
                    @Override public void run() {
                        if (mine != round) p.release();
                        else finished(p, done);
                    }
                });
            }
        });
    }

    /** Runs on the worker. False when it did not fit in memory. */
    static boolean paint(Picture p, int W, int top, int height, float wind) {
        long from = System.nanoTime();
        float unit = W / 1000f;
        try {
            p.layer = Bitmap.createBitmap(W, height, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(p.layer);
            c.translate(0, -top);
            c.scale(unit, unit);
            p.place.paint(new Brush(c, p.light, wind));
            p.cloth = p.place.cloth(p.light);
            if (p.place.parts.length > 0) parts(p, unit, wind);
        } catch (OutOfMemoryError e) {
            Log.w("Salon", "no memory for " + p.place.key + ": " + e);
            p.release();
            return false;
        } catch (RuntimeException e) { // only a downloaded drawing could get here
            Log.w("Salon", "painting " + p.place.key + ": " + e);
            p.release();
            return false;
        }
        p.layer.prepareToDraw();
        if (Flags.DEBUG) Log.i("Salon", "painted " + p.place.key + " in " + (System.nanoTime() - from) / 1000000 + "ms, " + p.bytes() / 1024 + "KB");
        return true;
    }

    /** Packs the moving pieces into one bitmap, in rows. */
    private static void parts(Picture p, float unit, float wind) {
        float[][] parts = p.place.parts;
        p.src = new Rect[parts.length];
        int wide = Math.round(330 * unit), x = 0, y = 0, row = 0;
        for (int i = 0; i < parts.length; i++) {
            int w = (int) Math.ceil((parts[i][2] - parts[i][0]) * unit) + 2, h = (int) Math.ceil((parts[i][3] - parts[i][1]) * unit) + 2;
            if (x + w > wide) {
                x = 0;
                y += row + 1;
                row = 0;
            }
            p.src[i] = new Rect(x, y, x + w, y + h);
            x += w + 1;
            row = Math.max(row, h);
        }
        int right = 1;
        for (Rect r : p.src) right = Math.max(right, r.right);
        p.atlas = Bitmap.createBitmap(right, y + row, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(p.atlas);
        Brush b = new Brush(c, p.light, wind);
        for (int i = 0; i < parts.length; i++) {
            c.save();
            c.clipRect(p.src[i]);
            c.translate(p.src[i].left + 1 - parts[i][0] * unit, p.src[i].top + 1 - parts[i][1] * unit);
            c.scale(unit, unit);
            p.place.part(b, i);
            c.restore();
        }
    }

    private void finished(Picture p, boolean done) {
        painting = false;
        paintedAt = s.t;
        if (!done) {
            retryAt = s.t + 60;
            return;
        }
        if (old != null) old.release();
        old = now;
        now = p;
        fadeFrom = s.t;
    }

    /** One painting at a time, and never during a fade, so there are never more than two pictures. */
    private void tend() {
        if (painting || old != null || s.t < retryAt) return;
        if (now == null || now.index != s.place) {
            Place next;
            try {
                next = Places.make(s.place);
            } catch (RuntimeException e) { // a downloaded one that no longer suits this version
                Log.w("Salon", "opening " + Atlas.key(s.place) + ": " + e);
                retryAt = s.t + 60;
                return;
            }
            start(next, s.place);
            return;
        }
        float d = light.differs(now.light);
        double age = s.t - paintedAt;
        if (d > .03f && age > 20 || d > .12f && age > 2) start(now.place, now.index);
    }

    // ---- drawing

    /** Whether the plain far hill is still needed behind the place. */
    boolean bare() {
        return now == null || old == null && fade() < 1;
    }

    private float fade() {
        return (float) Math.min(1, (s.t - fadeFrom) / (old == null || old.index == now.index ? RELIGHT : ARRIVE));
    }

    void draw(Canvas c) {
        light.set(s);
        tend();
        if (now == null) return;
        float f = fade();
        if (f >= 1 && old != null) {
            old.release();
            old = null;
        }
        if (old == null) {
            show(c, now, M.sm(f));
        } else if (old.index == now.index) { // the same place in another light
            sky(c, now, 1);
            layer(c, old, 1);
            layer(c, now, M.sm(f));
            moving(c, now, 1);
        } else {
            float e = M.sm(f);
            show(c, old, Math.min(1, 2 - 2 * e));
            show(c, now, Math.min(1, 2 * e));
        }
    }

    private void show(Canvas c, Picture p, float a) {
        if (a < .01f) return;
        sky(c, p, a);
        layer(c, p, a);
        moving(c, p, a);
    }

    private void sky(Canvas c, Picture p, float a) {
        live.begin(c, p, a);
        p.place.behind(live);
        live.end();
    }

    private void layer(Canvas c, Picture p, float a) {
        paint.setAlpha(Math.round(a * 255));
        c.drawBitmap(p.layer, 0, top, paint);
    }

    private void moving(Canvas c, Picture p, float a) {
        live.begin(c, p, a);
        p.place.live(live);
        live.flag(p.place.flagX, p.place.flagY, p.place.flagH, p.place.flagAlpha(light));
        live.end();
    }
}
