package il.home.salon;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Finds the installed TV apps and paints their tiles, both on one background thread. Called from the main thread. */
final class Apps {
    private static final String TAG = "Salon";

    interface Listener {
        void appsFound(List<App> sorted);
        void inputsFound(List<Ports.Port> ports);
    }

    private final Context context;
    private final PackageManager pm;
    private final Listener listener;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final HashMap<String, App> known = new HashMap<String, App>();
    private int tileW, tileH;
    private boolean started;
    /** Changes when pictures are thrown away, so that late ones are not kept. */
    private volatile int round;

    Apps(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
        pm = context.getPackageManager();
    }

    App get(String pkg) {
        return known.get(pkg);
    }

    void setTile(float w, float h) {
        if ((int) Math.ceil(w) != tileW) release();
        tileW = (int) Math.ceil(w);
        tileH = (int) Math.ceil(h);
    }

    /** The row's pictures come first, from what was installed last time. */
    void start(List<App> row) {
        started = true;
        paint(row);
        refresh();
        refreshInputs();
    }

    void stop() {
        started = false;
        release();
    }

    void close() {
        worker.shutdownNow();
    }

    /** Reads every name again, in the language now set. */
    void reload() {
        refresh(new HashMap<String, App>());
    }

    private void release() {
        round++;
        for (App a : known.values()) a.drop();
    }

    // ---- what is installed

    void refresh() {
        refresh(new HashMap<String, App>(known));
    }

    private void refresh(final HashMap<String, App> old) {
        worker.execute(new Runnable() {
            @Override public void run() {
                final List<App> found;
                try {
                    found = query(old);
                } catch (RuntimeException e) { // the package service can fail while an app is being installed
                    Log.w(TAG, "apps: " + e);
                    return;
                }
                main.post(new Runnable() {
                    @Override public void run() {
                        ArrayList<App> gone = new ArrayList<App>(known.values());
                        gone.removeAll(found);
                        known.clear();
                        for (App a : found) known.put(a.pkg, a);
                        listener.appsFound(found);
                        for (App a : gone) a.drop(); // only now that nothing draws them
                    }
                });
            }
        });
    }

    private List<App> query(HashMap<String, App> old) {
        Intent tv = new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER);
        HashMap<String, App> found = new HashMap<String, App>();
        for (ResolveInfo r : pm.queryIntentActivities(tv, 0)) {
            ActivityInfo i = r.activityInfo;
            // one tile for each package: the row remembers packages
            if (i.packageName.equals(context.getPackageName()) || i.packageName.equals("il.home.spike") || found.containsKey(i.packageName)) continue;
            App a = old.get(i.packageName);
            if (a == null || !a.activity.equals(i.name) || !a.source.equals(String.valueOf(i.applicationInfo.sourceDir))) {
                CharSequence label = r.loadLabel(pm);
                a = new App(i.packageName, i.name, label == null || label.toString().trim().isEmpty() ? i.packageName : label.toString().trim(),
                        String.valueOf(i.applicationInfo.sourceDir));
            }
            found.put(i.packageName, a);
        }
        ArrayList<App> l = new ArrayList<App>(found.values());
        final Collator order = Collator.getInstance(new Locale("he"));
        Collections.sort(l, new Comparator<App>() {
            @Override public int compare(App a, App b) {
                int d = order.compare(a.label, b.label);
                return d != 0 ? d : a.pkg.compareTo(b.pkg);
            }
        });
        return l;
    }

    void refreshInputs() {
        worker.execute(new Runnable() {
            @Override public void run() {
                final List<Ports.Port> ports = Inputs.query(context);
                main.post(new Runnable() {
                    @Override public void run() {
                        listener.inputsFound(ports);
                    }
                });
            }
        });
    }

    // ---- pictures

    /** Paints the tiles that have none yet. */
    void paint(List<App> apps) {
        if (!started || tileW == 0) return;
        for (final App a : apps) {
            if (a.asked) continue;
            a.asked = true;
            final int mine = round, w = tileW, h = tileH;
            worker.execute(new Runnable() {
                @Override public void run() {
                    if (mine != round) return; // left while this was waiting
                    final boolean[] banner = new boolean[1];
                    Bitmap b = null;
                    try {
                        b = picture(a, w, h, banner);
                    } catch (Exception | OutOfMemoryError e) { // another app's resources: anything can be wrong with them
                        Log.w(TAG, "picture of " + a.pkg + ": " + e);
                    }
                    final Bitmap done = b;
                    main.post(new Runnable() {
                        @Override public void run() {
                            if (done == null) return; // the tile stays with its name
                            if (mine == round) a.show(done, banner[0]);
                            else done.recycle();
                        }
                    });
                }
            });
        }
    }

    /** The app's banner filling the tile, or its icon on a quiet colour of its own. Always opaque, so two bytes a pixel do. */
    private Bitmap picture(App a, int w, int h, boolean[] banner) throws PackageManager.NameNotFoundException {
        ActivityInfo info = pm.getActivityInfo(new android.content.ComponentName(a.pkg, a.activity), 0);
        Drawable d = info.loadBanner(pm); // falls back to the whole app's banner by itself
        banner[0] = d != null;
        if (d == null) d = info.loadIcon(pm);
        // drawn at twice the size and halved, which keeps small print in a banner legible
        Bitmap big = Bitmap.createBitmap(w * 2, h * 2, Bitmap.Config.ARGB_8888);
        int iw = d.getIntrinsicWidth(), ih = d.getIntrinsicHeight();
        if (iw <= 0 || ih <= 0) {
            iw = banner[0] ? 16 : 1;
            ih = banner[0] ? 9 : 1;
        }
        float room = banner[0] ? 1 : .5f, scale = Math.min(w * 2f / iw, h * 2f * room / ih);
        int dw = Math.round(iw * scale), dh = Math.round(ih * scale);
        if (banner[0] && dw > w * 1.9f && dh > h * 1.9f) { // close enough to fill without bars
            dw = w * 2;
            dh = h * 2;
        }
        int x = w - dw / 2, y = h - dh / 2;
        d.setBounds(new Rect(x, y, x + dw, y + dh));
        d.draw(new Canvas(big));

        Bitmap small = Bitmap.createScaledBitmap(big, 32, 18, true);
        int[] px = new int[32 * 18];
        small.getPixels(px, 0, 32, 0, 0, 32, 18);
        if (small != big) small.recycle();

        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.RGB_565);
        Canvas c = new Canvas(out);
        c.drawColor(M.ground(px));
        c.drawBitmap(big, null, new Rect(0, 0, w, h), new Paint(Paint.FILTER_BITMAP_FLAG | Paint.DITHER_FLAG));
        big.recycle();
        return out;
    }
}
