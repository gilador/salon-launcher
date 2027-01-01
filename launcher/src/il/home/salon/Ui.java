package il.home.salon;

import java.util.ArrayList;
import java.util.List;

/** What has focus, which panel is open, and what each key does. No Android and no drawing, so all of it is tested. */
final class Ui {
    static final int LEFT = 0, RIGHT = 1, UP = 2, DOWN = 3;
    /** Top menu, in reading order. */
    static final int MENU_APPS = 0, MENU_HDMI = 1, MENU_SETTINGS = 2, MENU = 3;
    static final int NONE = 0, APPS = 1, HDMI = 2, SETTINGS = 3, CITIES = 4, PLACES = 5, PACE = 6, LANGUAGES = 7;
    static final int APP_COLS = 5, CHOICE_COLS = 3;
    static final int SET_TV = 0, SET_CITY = 1, SET_PLACES = 2, SET_PACE = 3, SET_LANGUAGE = 4, SETTINGS_LINES = 5;
    /** What the small menu of an app can offer. */
    static final int MOVE = 0, REMOVE = 1, ADD = 2;

    interface Host {
        void launch(String pkg);
        void openInput(int index);
        void openTvSettings();
        void cityChosen(int index);
        void tourChanged();
        void languageChosen(int index);
        void rowChanged();
        void panelOpened(int panel);
        void notice(String text);
    }

    final RowStore store;
    final Tour tour;
    private final Host host;
    /** Installed apps in grid order, and the ones in the row. */
    final ArrayList<String> apps = new ArrayList<String>(), row = new ArrayList<String>();
    boolean loaded;
    /** language is an index into Words.CODES. */
    int inputs, city, language;

    boolean onMenu, moving;
    int rowAt, menuAt;
    int panel, at;
    /** The app whose small menu is open, or null. */
    String target;
    int targetAt, actionCount;
    final int[] actions = new int[2];
    /** OK went down here and has not been used up. */
    private boolean armed;

    Ui(RowStore store, Tour tour, Host host) {
        this.store = store;
        this.tour = tour;
        this.host = host;
    }

    // ---- keys

    void okDown(boolean repeat) {
        if (!repeat) armed = true;
        else if (armed && held()) armed = false;
    }

    /** True when a long press did something; otherwise its release counts as an ordinary press. */
    private boolean held() {
        if (moving || target != null) return false;
        String pkg = panel == APPS ? item(apps, at) : panel == NONE && !onMenu ? item(row, rowAt) : null;
        if (pkg == null) return false;
        actionCount = 0;
        if (panel == NONE) actions[actionCount++] = MOVE;
        actions[actionCount++] = store.has(pkg) ? REMOVE : ADD;
        target = pkg;
        targetAt = 0;
        return true;
    }

    void okUp(boolean cancelled) {
        boolean press = armed && !cancelled;
        armed = false;
        if (press) press();
    }

    /** Forget a key that is down: its release may go to another app, or never come. */
    void disarm() {
        armed = false;
    }

    private void press() {
        if (moving) {
            moving = false;
        } else if (target != null) {
            act(target, actions[targetAt]);
        } else if (panel == NONE) {
            if (onMenu) open(menuAt == MENU_APPS ? APPS : menuAt == MENU_HDMI ? HDMI : SETTINGS, 0);
            else if (item(row, rowAt) != null) host.launch(row.get(rowAt));
        } else if (panel == APPS) {
            if (item(apps, at) != null) host.launch(apps.get(at));
        } else if (panel == HDMI) {
            host.openInput(at);
        } else if (panel == SETTINGS) {
            if (at == SET_TV) host.openTvSettings();
            else if (at == SET_CITY) open(CITIES, city);
            else if (at == SET_PLACES) open(PLACES, 0);
            else if (at == SET_PACE) open(PACE, tour.pace);
            else open(LANGUAGES, language);
        } else if (panel == PLACES) { // any number of them, so it stays open
            if (tour.toggle(at)) host.tourChanged();
            else host.notice(Words.now.lastPlace);
        } else if (panel == PACE) {
            tour.pace = at;
            host.tourChanged();
            open(SETTINGS, SET_PACE);
        } else if (panel == LANGUAGES) {
            language = at;
            host.languageChosen(at);
            open(SETTINGS, SET_LANGUAGE);
        } else {
            city = at;
            host.cityChosen(at);
            open(SETTINGS, SET_CITY);
        }
    }

    private void act(String pkg, int action) {
        target = null;
        if (action == MOVE) {
            moving = true;
            return;
        }
        if (action == ADD && !store.add(pkg, apps)) {
            host.notice(Words.now.rowFull);
            return;
        }
        if (action == REMOVE) store.remove(pkg);
        refreshRow();
        host.rowChanged();
    }

    private void open(int p, int focus) {
        panel = p;
        at = focus;
        host.panelOpened(p);
    }

    /** Closes one thing. On the main screen there is nothing to close, and nothing happens. */
    void back() {
        armed = false;
        if (moving) {
            moving = false;
        } else if (target != null) {
            target = null;
        } else if (panel >= CITIES) {
            at = panel == CITIES ? SET_CITY : panel == PLACES ? SET_PLACES : panel == PACE ? SET_PACE : SET_LANGUAGE;
            panel = SETTINGS;
        } else {
            panel = NONE;
        }
    }

    /** Back to the plain main screen. */
    void home() {
        armed = moving = false;
        target = null;
        panel = NONE;
    }

    void go(int key) {
        armed = false;
        int along = key == LEFT ? 1 : key == RIGHT ? -1 : 0; // in reading order, which is right to left in Hebrew
        if (!Words.now.rtl) along = -along;
        if (moving) {
            if (along == 0 || !store.move(row.get(rowAt), along, apps)) return;
            store.visible(apps, row);
            rowAt += along;
            host.rowChanged();
        } else if (target != null) {
            if (along == 0) targetAt = clamp(targetAt + (key == DOWN ? 1 : -1), actionCount);
        } else if (panel != NONE) {
            goInPanel(key, along);
        } else if (along != 0) {
            if (onMenu) menuAt = clamp(menuAt + along, MENU);
            else rowAt = clamp(rowAt + along, row.size());
        } else {
            onMenu = key == UP || row.isEmpty();
        }
    }

    private void goInPanel(int key, int along) {
        int n = count(), cols = columns(), to = at;
        if (along != 0) {
            if (at / cols == (at + along + cols) / cols - 1) to = at + along; // stays on its line
        } else if (key == UP) {
            to = at - cols;
        } else if (at / cols < (n - 1) / cols) {
            to = Math.min(at + cols, n - 1); // a short last line
        }
        if (to >= 0 && to < n) at = to;
    }

    int columns() {
        return panel == APPS ? APP_COLS : panel >= CITIES ? CHOICE_COLS : 1;
    }

    int count() {
        // with no HDMI input found, one line leads to the TV's own sources
        return panel == APPS ? apps.size() : panel == SETTINGS ? SETTINGS_LINES : panel >= CITIES ? choices(panel).length : Math.max(1, inputs);
    }

    /** The names in a panel of choices. */
    static String[] choices(int panel) {
        Words w = Words.now;
        return panel == CITIES ? w.cities : panel == PLACES ? Atlas.names() : panel == PACE ? w.paces : w.languages();
    }

    boolean chosen(int panel, int i) {
        return panel == CITIES ? i == city : panel == PLACES ? tour.has(i) : i == (panel == PACE ? tour.pace : language);
    }

    // ---- the world changes underneath

    /** Installed packages in grid order. Focus stays on the same app when it can, and on something real when it cannot. */
    void setInstalled(List<String> sorted) {
        String was = panel == APPS ? item(apps, at) : null;
        apps.clear();
        apps.addAll(sorted);
        loaded = true;
        if (panel == APPS) at = keep(apps, was, at);
        if (target != null && !apps.contains(target)) target = null;
        refreshRow();
    }

    void setInputs(int n) {
        inputs = n;
        if (panel == HDMI) at = clamp(at, count());
    }

    private void refreshRow() {
        String was = item(row, rowAt);
        store.visible(apps, row);
        rowAt = keep(row, was, rowAt);
        if (moving && !row.contains(was)) moving = false;
        if (row.isEmpty()) {
            onMenu = true;
            moving = false;
        }
    }

    private static String item(List<String> l, int i) {
        return i < l.size() ? l.get(i) : null;
    }

    private static int keep(List<String> l, String was, int i) {
        int now = was == null ? -1 : l.indexOf(was);
        return now >= 0 ? now : clamp(i, l.size());
    }

    private static int clamp(int i, int n) {
        return Math.max(0, Math.min(n - 1, i));
    }
}
