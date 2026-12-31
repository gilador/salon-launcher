package il.home.salon;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

/** Keeps a Guard on disk and tells it what happens to this process. */
final class Safety {
    private static Safety only;

    private final Guard guard = new Guard();
    private final SharedPreferences prefs;
    private final Handler main = new Handler(Looper.getMainLooper());
    private long shownAt;
    private final Runnable steady = new Runnable() {
        @Override public void run() {
            guard.steady();
            save(false);
        }
    };

    /** Created once in each process. */
    static Safety of(Context context) {
        if (only == null) only = new Safety(context.getApplicationContext());
        return only;
    }

    private Safety(Context app) {
        prefs = app.getSharedPreferences("guard", Context.MODE_PRIVATE); // apart from the settings, which may be what is broken
        try {
            guard.failures = prefs.getInt("failures", 0);
            guard.open = prefs.getBoolean("open", false);
            guard.version = prefs.getLong("version", 0);
        } catch (ClassCastException e) {
            Log.w("Salon", "guard: " + e);
        }
        long installed = 0;
        try {
            installed = app.getPackageManager().getPackageInfo(app.getPackageName(), 0).lastUpdateTime;
        } catch (PackageManager.NameNotFoundException e) {
            Log.w("Salon", "guard: " + e);
        }
        guard.load(installed);
        save(true);
        final Thread.UncaughtExceptionHandler system = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override public void uncaughtException(Thread t, Throwable e) {
                try {
                    guard.crashed();
                    save(true);
                } catch (Throwable ignored) {
                    // the system must still hear about the first one
                }
                if (system != null) system.uncaughtException(t, e);
            }
        });
        Log.i("Salon", "guard: " + guard.failures + " failures");
    }

    boolean tripped() {
        return guard.tripped();
    }

    void shown() {
        shownAt = SystemClock.elapsedRealtime();
        guard.shown();
        save(true); // on disk before anything can go wrong
        main.postDelayed(steady, Guard.STEADY);
    }

    void hidden() {
        main.removeCallbacks(steady);
        guard.hidden(SystemClock.elapsedRealtime() - shownAt);
        save(false);
    }

    void retry() {
        guard.retry();
        save(true);
    }

    private void save(boolean now) {
        SharedPreferences.Editor e = prefs.edit().putInt("failures", guard.failures).putBoolean("open", guard.open).putLong("version", guard.version);
        if (now) e.commit();
        else e.apply();
    }
}
