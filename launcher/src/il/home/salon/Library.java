package il.home.salon;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.io.File;
import java.io.IOException;

/** Looks once a day for new places, and only while the home screen is in view. Used from the main thread. */
final class Library {
    private static final String TAG = "Salon", FROM = "https://launcher.gor84.com/places/";

    private final SharedPreferences prefs;
    private final Shelf shelf;
    private final Handler main = new Handler(Looper.getMainLooper());
    private boolean started;
    private long retryAt;
    private int failures;
    private Web running;

    /** Puts what was downloaded before into the Atlas, so it has to come before the Tour. */
    Library(SharedPreferences prefs, File folder) {
        this.prefs = prefs;
        shelf = new Shelf(folder);
        Atlas.add(shelf.load());
    }

    void start() {
        started = true;
        failures = 0;
        retryAt = 0;
        check();
    }

    void stop() {
        started = false;
        if (running != null) running.cancel();
        running = null;
    }

    /** Cheap enough to call every minute. */
    void check() {
        if (!started || running != null || SystemClock.elapsedRealtime() < retryAt) return;
        if (!Rules.newPlacesDue(prefs.getLong("places.at", 0), System.currentTimeMillis())) return;
        final Web web = running = new Web();
        new Thread("places-web") {
            @Override public void run() {
                android.os.Process.setThreadPriority(android.os.Process.THREAD_PRIORITY_BACKGROUND);
                Shelf.News news = null;
                try {
                    news = shelf.visit(new Shelf.Source() {
                        @Override public String read(String name, int longest) throws IOException {
                            return web.read(FROM + name, longest);
                        }
                    });
                } catch (IOException | RuntimeException e) { // some network stacks throw unchecked errors when cut off
                    if (!web.cancelled) Log.w(TAG, "places: " + e);
                }
                final Shelf.News result = news;
                main.post(new Runnable() {
                    @Override public void run() {
                        done(web, result);
                    }
                });
            }
        }.start();
    }

    private void done(Web web, Shelf.News news) {
        if (news != null) Atlas.add(news.sheets); // they are on the shelf now, even if the screen was left meanwhile
        if (running != web) return;
        running = null;
        if (news == null) {
            retryAt = SystemClock.elapsedRealtime() + Rules.retryAfter(++failures);
            return;
        }
        failures = 0;
        if (news.refused > 0) Log.w(TAG, "places: " + news.refused + " could not be used");
        long now = System.currentTimeMillis();
        prefs.edit().putLong("places.at", news.refused > 0 ? now - Rules.DAY + Rules.HOUR : now).apply(); // a list just ahead of its files is right an hour later
    }
}
