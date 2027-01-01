package il.home.salon;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityManager;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Connects the parts: keys to Ui, Ui's wishes to Android, and Android's news back to what is drawn. */
public final class MainActivity extends Activity implements Ui.Host, SceneView.Listener, Apps.Listener, Weather.Listener {
    private static final String TAG = "Salon";

    private Safety safety;
    private SharedPreferences prefs;
    private Ui ui;
    private Apps apps;
    private Weather weather;
    private Library library;
    private SceneView view;
    private AccessibilityManager reader;
    private final List<App> row = new ArrayList<App>(), grid = new ArrayList<App>();
    private List<Ports.Port> ports = new ArrayList<Ports.Port>();
    private String described = "";
    private boolean justStarted, awake;
    private long lastKey;

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context context, Intent intent) {
            String a = String.valueOf(intent.getAction());
            if (a.equals(Intent.ACTION_DREAMING_STARTED)) view.setDreaming(true);
            else if (a.equals(Intent.ACTION_DREAMING_STOPPED)) view.setDreaming(false);
            else if (a.equals(Intent.ACTION_TIME_CHANGED)) weather.start(); // a wrong clock also breaks secure connections
            else if (!intent.getBooleanExtra(Intent.EXTRA_REPLACING, false) || a.equals(Intent.ACTION_PACKAGE_ADDED)) apps.refresh(); // an update must not blink
        }
    };

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        safety = Safety.of(this);
        if (safety.tripped()) { // nothing else is even created
            startActivity(new Intent(this, SafeActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            finish();
            return;
        }
        getWindow().setBackgroundDrawable(null); // the scene covers every pixel
        prefs = getSharedPreferences("home", MODE_PRIVATE);
        library = new Library(prefs, new File(getFilesDir(), "places"));
        ui = new Ui(new RowStore(prefs.getString("row", null)), new Tour(prefs.getString("hidden", null), prefs.getInt("minutes", Tour.DEFAULT_MINUTES)), this);
        apps = new Apps(this, this);
        weather = new Weather(prefs, this);
        ui.city = weather.city();
        ui.language = Math.max(0, Arrays.asList(Words.CODES).indexOf(prefs.getString("language", "")));
        speak(getResources().getConfiguration());
        reader = (AccessibilityManager) getSystemService(ACCESSIBILITY_SERVICE);
        view = new SceneView(this, ui, this);
        view.setWeather(weather.last());
        view.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        setContentView(view);
        view.requestFocus();
        if (Flags.DEBUG) extras(getIntent());
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        ui.home();
        if (Flags.DEBUG) extras(intent);
    }

    @Override protected void onStart() {
        super.onStart();
        safety.shown();
        IntentFilter packages = new IntentFilter(Intent.ACTION_PACKAGE_ADDED);
        packages.addAction(Intent.ACTION_PACKAGE_REMOVED);
        packages.addAction(Intent.ACTION_PACKAGE_CHANGED);
        packages.addDataScheme("package");
        registerReceiver(receiver, packages);
        IntentFilter system = new IntentFilter(Intent.ACTION_DREAMING_STARTED);
        system.addAction(Intent.ACTION_DREAMING_STOPPED);
        system.addAction(Intent.ACTION_TIME_CHANGED);
        registerReceiver(receiver, system);
        apps.start(row);
        justStarted = true;
        weather.start();
        library.start();
        touched();
        view.setStarted(true);
    }

    @Override protected void onResume() {
        super.onResume();
        view.setResumed(true);
        if (!justStarted) apps.refresh(); // an app may have gone while the TV's settings covered us
        justStarted = false;
        describe();
    }

    @Override protected void onPause() {
        ui.disarm();
        view.setResumed(false);
        super.onPause();
    }

    @Override protected void onStop() {
        unregisterReceiver(receiver);
        ui.home();
        weather.stop();
        library.stop();
        view.setStarted(false);
        apps.stop();
        safety.hidden();
        super.onStop();
    }

    @Override protected void onDestroy() {
        if (apps != null) apps.close();
        super.onDestroy();
    }

    @Override public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (view != null) view.release();
    }

    @Override public void onConfigurationChanged(Configuration now) {
        super.onConfigurationChanged(now);
        if (speak(now)) view.languageChanged();
        apps.reload(); // the other apps' names are in the TV's language
        describe();
    }

    /** True when the words changed. */
    private boolean speak(Configuration tv) {
        ArrayList<Locale> l = new ArrayList<Locale>();
        for (int i = 0; i < tv.getLocales().size(); i++) l.add(tv.getLocales().get(i));
        return Words.use(Words.CODES[ui.language], l);
    }

    // ---- the screensaver stays away while the view is in use

    private void touched() {
        lastKey = SystemClock.elapsedRealtime();
        stayAwake();
    }

    private void stayAwake() {
        boolean on = Rules.keepAwake(SystemClock.elapsedRealtime() - lastKey);
        if (on == awake) return;
        awake = on;
        if (on) getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        else getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    // ---- keys

    @Override public boolean dispatchKeyEvent(KeyEvent e) {
        if (view != null) touched();
        return super.dispatchKeyEvent(e);
    }

    private static boolean isOk(int code) {
        return code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A;
    }

    @Override public boolean onKeyDown(int code, KeyEvent e) {
        if (isOk(code)) {
            if (e.getRepeatCount() == 0) ui.okDown(false);
            else if (e.isLongPress() || e.getEventTime() - e.getDownTime() >= ViewConfiguration.getLongPressTimeout()) ui.okDown(true);
        } else if (code == KeyEvent.KEYCODE_DPAD_LEFT) {
            ui.go(Ui.LEFT);
        } else if (code == KeyEvent.KEYCODE_DPAD_RIGHT) {
            ui.go(Ui.RIGHT);
        } else if (code == KeyEvent.KEYCODE_DPAD_UP) {
            ui.go(Ui.UP);
        } else if (code == KeyEvent.KEYCODE_DPAD_DOWN) {
            ui.go(Ui.DOWN);
        } else {
            return super.onKeyDown(code, e);
        }
        describe();
        return true;
    }

    @Override public boolean onKeyUp(int code, KeyEvent e) {
        if (!isOk(code)) return super.onKeyUp(code, e);
        // a remote that sends no repeats: the length of the press decides on release
        if (!e.isCanceled() && e.getEventTime() - e.getDownTime() >= ViewConfiguration.getLongPressTimeout()) ui.okDown(true);
        ui.okUp(e.isCanceled());
        describe();
        return true;
    }

    @Override public void onBackPressed() {
        ui.back(); // never leaves: this is a home screen
        describe();
    }

    // ---- what Ui asks for

    @Override public void launch(String pkg) {
        App a = apps.get(pkg);
        try {
            if (a == null) throw new IllegalStateException("not installed");
            startActivity(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER).setClassName(a.pkg, a.activity)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED));
        } catch (RuntimeException e) {
            Log.w(TAG, "launch " + pkg + ": " + e);
            notice(Words.now.noApp);
            apps.refresh();
        }
    }

    @Override public void openInput(int i) {
        if (!Inputs.open(this, i < ports.size() ? ports.get(i).id : null)) notice(Words.now.noInput);
    }

    @Override public void openTvSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        } catch (RuntimeException e) {
            Log.w(TAG, "settings: " + e);
            notice(Words.now.noSettings);
        }
    }

    @Override public void cityChosen(int i) {
        weather.setCity(i);
    }

    @Override public void languageChosen(int i) {
        prefs.edit().putString("language", Words.CODES[i]).apply();
        if (!speak(getResources().getConfiguration())) return;
        view.languageChanged();
        apps.refresh(); // sorted another way
    }

    @Override public void tourChanged() {
        prefs.edit().putString("hidden", ui.tour.saved()).putInt("minutes", Tour.MINUTES[ui.tour.pace]).apply();
    }

    @Override public void rowChanged() {
        prefs.edit().putString("row", ui.store.saved()).apply();
        fillRow();
    }

    @Override public void panelOpened(int panel) {
        if (panel == Ui.APPS) apps.paint(grid);
        if (panel == Ui.HDMI) apps.refreshInputs();
    }

    @Override public void notice(String text) {
        view.notice(text);
        if (reader.isEnabled()) view.announceForAccessibility(text);
    }

    // ---- news

    @Override public void appsFound(List<App> sorted) {
        grid.clear();
        grid.addAll(sorted);
        ArrayList<String> names = new ArrayList<String>();
        for (App a : sorted) names.add(a.pkg);
        ui.setInstalled(names);
        fillRow();
        if (ui.panel == Ui.APPS) apps.paint(grid);
        describe();
    }

    private void fillRow() {
        row.clear();
        for (String p : ui.row) row.add(apps.get(p));
        view.setApps(row, grid);
        apps.paint(row);
    }

    @Override public void inputsFound(List<Ports.Port> found) {
        ports = found;
        ui.setInputs(found.size());
        view.setPorts(found);
    }

    @Override public void sized(float tileW, float tileH) {
        apps.setTile(tileW, tileH);
        apps.paint(row);
        if (ui.panel == Ui.APPS) apps.paint(grid);
    }

    @Override public void minute() {
        weather.check();
        library.check();
        stayAwake();
    }

    @Override public void weatherChanged() {
        view.setWeather(weather.last());
    }

    // ---- for a screen reader

    private String label(String pkg) {
        App a = apps.get(pkg);
        return a == null ? "" : a.label;
    }

    /** Says what has focus, when that changed. The whole screen is one view, so this stands in for its parts. */
    private void describe() {
        String s;
        if (ui.target != null) s = label(ui.target) + ", " + Panels.action(ui.actions[ui.targetAt]);
        else if (ui.panel == Ui.APPS) s = Panels.title(Ui.APPS) + ", " + (ui.at < ui.apps.size() ? label(ui.apps.get(ui.at)) : "");
        else if (ui.panel == Ui.HDMI) s = ui.at < ports.size() ? ports.get(ui.at).name + " " + ports.get(ui.at).note : Words.now.sources;
        else if (ui.panel == Ui.SETTINGS) s = Panels.setting(ui.at) + ", " + Panels.value(ui, ui.at) + ", " + Words.now.credit;
        else if (ui.panel >= Ui.CITIES) s = Panels.title(ui.panel) + ", " + Ui.choices(ui.panel)[ui.at] + (ui.chosen(ui.panel, ui.at) ? ", " + Words.now.chosen : "");
        else if (ui.onMenu) s = Words.now.menu[ui.menuAt];
        else if (ui.rowAt < ui.row.size()) s = label(ui.row.get(ui.rowAt)) + (ui.moving ? ", " + Panels.action(Ui.MOVE) + ", " + (ui.rowAt + 1) : "");
        else s = "";
        if (s.equals(described)) return;
        described = s;
        view.setContentDescription(s);
        if (reader.isEnabled()) view.announceForAccessibility(s);
    }

    // ---- test extras, in a debug build only: weather (clear, cloudy, rain, storm), hour, temp, place (alps, giza, ...)

    private void extras(Intent intent) {
        if (intent.hasExtra("crash")) {
            view.postDelayed(new Runnable() {
                @Override public void run() {
                    throw new IllegalStateException("crash asked for by a test");
                }
            }, (long) (1000 * number(intent, "crash", 1)));
        }
        String key = intent.getStringExtra("weather");
        float hour = number(intent, "hour", -1), temp = number(intent, "temp", Float.NaN);
        Weather.Reading r = null;
        if (key != null || !Float.isNaN(temp)) {
            int w = key == null ? World.CLEAR : World.weatherOf(key);
            Weather.Reading real = weather.last();
            r = new Weather.Reading();
            r.code = new int[] {0, 3, 61, 95}[w];
            r.temp = Float.isNaN(temp) ? new int[] {17, 14, 11, 9}[w] : temp;
            r.rise = real == null ? World.RISE : real.rise;
            r.set = real == null ? World.SET : real.set;
        }
        view.fix(hour >= 24 ? hour % 24 : hour, r, Places.find(intent.getStringExtra("place")));
    }

    /** Accepts --ef, --ei or --es, so a mistyped flag does not silently give the default. */
    private static float number(Intent intent, String key, float fallback) {
        Bundle b = intent.getExtras();
        Object v = b == null ? null : b.get(key);
        if (v == null) return fallback;
        try {
            return Float.parseFloat(v.toString());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
