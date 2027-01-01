package il.home.salon;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Fetches the current weather when asked and due, and remembers the last answer. Used from the main thread. */
final class Weather {
    private static final String TAG = "Salon";
    private static final int LONGEST = 64 * 1024;

    static final class Reading {
        float temp, wind, rise, set;
        int code;
        /** When it was fetched; 0 once it no longer describes the chosen city. */
        long at;
    }

    interface Listener {
        void weatherChanged();
    }

    private final SharedPreferences prefs;
    private final Listener listener;
    private final Handler main = new Handler(Looper.getMainLooper());
    private Reading last;
    private int city;
    private boolean started;
    private long retryAt;
    private int failures;
    private Fetch running;

    Weather(SharedPreferences prefs, Listener listener) {
        this.prefs = prefs;
        this.listener = listener;
        city = prefs.getInt("city", 0);
        if (city < 0 || city >= Cities.AT.length) city = 0;
        if (prefs.contains("weather.temp")) {
            last = new Reading();
            last.temp = prefs.getFloat("weather.temp", Float.NaN);
            last.wind = prefs.getFloat("weather.wind", 0);
            last.code = prefs.getInt("weather.code", 0);
            last.rise = prefs.getFloat("weather.rise", World.RISE);
            last.set = prefs.getFloat("weather.set", World.SET);
            last.at = prefs.getLong("weather.at", 0);
        }
    }

    /** The last answer, however old, or null when there has never been one. */
    Reading last() {
        return last;
    }

    int city() {
        return city;
    }

    void setCity(int i) {
        if (i == city) return;
        city = i;
        // the old city's scene stays until the answer comes, but its temperature must not pass for the new one's
        if (last != null) last.at = 0;
        prefs.edit().putInt("city", i).putLong("weather.at", 0).apply();
        listener.weatherChanged();
        cancel();
        retryAt = 0;
        check();
    }

    void start() {
        started = true;
        failures = 0;
        retryAt = 0;
        check();
    }

    void stop() {
        started = false;
        cancel();
    }

    /** Cheap enough to call every minute. */
    void check() {
        if (!started || running != null || SystemClock.elapsedRealtime() < retryAt) return;
        if (last != null && !Rules.due(last.at, System.currentTimeMillis())) return;
        running = new Fetch(city);
        new Thread(running, "weather").start();
    }

    private void cancel() {
        if (running == null) return;
        running.web.cancel();
        running = null;
    }

    private void done(Fetch f, Reading r) {
        if (running != f) return; // the app was left, or another city was chosen
        running = null;
        if (r == null) {
            retryAt = SystemClock.elapsedRealtime() + Rules.retryAfter(++failures);
            return;
        }
        failures = 0;
        r.at = System.currentTimeMillis();
        last = r;
        prefs.edit().putFloat("weather.temp", r.temp).putFloat("weather.wind", r.wind).putInt("weather.code", r.code)
                .putFloat("weather.rise", r.rise).putFloat("weather.set", r.set).putLong("weather.at", r.at).apply();
        listener.weatherChanged();
    }

    private final class Fetch implements Runnable {
        private final int city;
        final Web web = new Web();

        Fetch(int city) {
            this.city = city;
        }

        @Override public void run() {
            Reading r = null;
            try {
                r = parse(web.read(url(city), LONGEST));
                if (r == null) Log.w(TAG, "weather: reply not usable");
            } catch (IOException | RuntimeException e) { // some network stacks throw unchecked errors when cut off
                if (!web.cancelled) Log.w(TAG, "weather: " + e);
            }
            final Reading result = r;
            main.post(new Runnable() {
                @Override public void run() {
                    done(Fetch.this, result);
                }
            });
        }
    }

    static String url(int city) {
        return String.format(Locale.US, "https://api.open-meteo.com/v1/forecast?latitude=%.2f&longitude=%.2f"
                + "&current=temperature_2m,weather_code,wind_speed_10m&daily=sunrise,sunset&timezone=Asia/Jerusalem&forecast_days=1",
                Cities.AT[city][0], Cities.AT[city][1]);
    }

    /** Null unless every part is there and makes sense for Israel. */
    static Reading parse(String json) {
        Object all = Json.parse(json), current = get(all, "current"), daily = get(all, "daily");
        Reading r = new Reading();
        r.temp = number(get(current, "temperature_2m"), -40, 60);
        r.wind = number(get(current, "wind_speed_10m"), 0, 500);
        float code = number(get(current, "weather_code"), 0, 99);
        r.rise = hour(get(daily, "sunrise"), 3, 9);
        r.set = hour(get(daily, "sunset"), 15, 21);
        if (Float.isNaN(r.temp + r.wind + code + r.rise + r.set)) return null;
        r.code = (int) code;
        return r;
    }

    private static Object get(Object o, String key) {
        return o instanceof Map ? ((Map<?, ?>) o).get(key) : null;
    }

    private static float number(Object o, float min, float max) {
        float v = o instanceof Double ? ((Double) o).floatValue() : Float.NaN;
        return v >= min && v <= max ? v : Float.NaN;
    }

    /** First of a list of local times such as 2026-12-31T06:41, as an hour of the day. */
    private static float hour(Object list, float min, float max) {
        Object o = list instanceof List && !((List<?>) list).isEmpty() ? ((List<?>) list).get(0) : null;
        if (!(o instanceof String) || !((String) o).matches("\\d{4}-\\d\\d-\\d\\dT\\d\\d:\\d\\d")) return Float.NaN;
        String s = (String) o;
        float h = Integer.parseInt(s.substring(11, 13)) + Integer.parseInt(s.substring(14, 16)) / 60f;
        return h >= min && h <= max ? h : Float.NaN;
    }
}
