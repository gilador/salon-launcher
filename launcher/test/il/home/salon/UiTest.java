package il.home.salon;

import static il.home.salon.All.eq;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

final class UiTest implements Ui.Host {
    private static final List<String> ALL = Arrays.asList("a", "b", "c", "d", "e", "f", "g", "h");
    private String log = "";
    private final Ui ui;

    private UiTest(String row) {
        ui = new Ui(new RowStore(String.join("\n", row.split(""))), new Tour(null, Tour.DEFAULT_MINUTES), this);
        ui.setInstalled(ALL);
        ui.inputs = 3;
    }

    @Override public void launch(String pkg) { log += "launch " + pkg + ";"; }
    @Override public void openInput(int i) { log += "input " + i + ";"; }
    @Override public void openTvSettings() { log += "tv;"; }
    @Override public void cityChosen(int i) { log += "city " + i + ";"; }
    @Override public void languageChosen(int i) { log += "language " + i + ";"; }
    @Override public void tourChanged() { log += "tour;"; }
    @Override public void rowChanged() { log += "row;"; }
    @Override public void panelOpened(int panel) { log += "panel " + panel + ";"; }
    @Override public void notice(String text) { log += text + ";"; }

    private String took() {
        String s = log;
        log = "";
        return s;
    }

    private void ok() {
        ui.okDown(false);
        ui.okUp(false);
    }

    private void hold() {
        ui.okDown(false);
        for (int i = 0; i < 20; i++) ui.okDown(true);
        ui.okUp(false);
    }

    private void go(int... keys) {
        for (int k : keys) ui.go(k);
    }

    private String row() {
        return String.join("", ui.row);
    }

    static void run() {
        focus();
        holding();
        uninstall();
        emptied();
        moving();
        grid();
        panels();
        leftToRight();
    }

    private static void leftToRight() {
        Words.use("fr", new ArrayList<java.util.Locale>());
        UiTest t = new UiTest("abc");
        t.go(Ui.LEFT, Ui.RIGHT);
        t.ok();
        eq("the row starts at the left", "launch b;", t.took());
        t.hold();
        t.ok();
        t.go(Ui.RIGHT);
        eq("and moves that way", "acb", t.row());
        t.ok();
        t.go(Ui.UP, Ui.RIGHT, Ui.RIGHT);
        eq("so does the menu", Ui.MENU_SETTINGS, t.ui.menuAt);
        Words.use("he", new ArrayList<java.util.Locale>());
    }

    private static void focus() {
        UiTest t = new UiTest("abc");
        t.ok();
        eq("OK launches", "launch a;", t.took());
        t.go(Ui.RIGHT);
        t.ok();
        eq("stops at the right end", "launch a;", t.took());
        t.go(Ui.LEFT, Ui.LEFT, Ui.LEFT, Ui.LEFT);
        t.ok();
        eq("stops at the left end", "launch c;", t.took());
        t.go(Ui.UP);
        All.ok("up reaches the menu", t.ui.onMenu);
        t.go(Ui.LEFT, Ui.LEFT, Ui.LEFT);
        eq("menu ends", Ui.MENU_SETTINGS, t.ui.menuAt);
        t.go(Ui.DOWN);
        t.ok();
        eq("down returns to the same tile", "launch c;", t.took());
        t.ui.back();
        eq("back does nothing on the main screen", "", t.took());
        eq("no panel", Ui.NONE, t.ui.panel);
    }

    private static void holding() {
        UiTest t = new UiTest("abc");
        t.ui.okDown(false);
        t.ui.okDown(true);
        eq("held: the menu opens", "a", t.ui.target);
        for (int i = 0; i < 30; i++) t.ui.okDown(true);
        eq("held on: still the menu, first item", 0, t.ui.targetAt);
        t.ui.okUp(false);
        eq("release launches nothing", "", t.took());
        eq("release leaves the menu open", "a", t.ui.target);
        t.ui.okUp(false);
        eq("a stray release does nothing", "", t.took());

        t = new UiTest("abc");
        t.ui.okUp(false);
        eq("release of a press that began in another app", "", t.took());
        t.ui.okDown(true);
        t.ui.okUp(false);
        eq("repeats of a press that began in another app", "", t.took());
        eq("and no menu either", null, t.ui.target);
        t.ui.okDown(false);
        t.ui.okUp(true);
        eq("cancelled press", "", t.took());
        t.ui.okDown(false);
        t.ui.disarm();
        t.ui.okUp(false);
        eq("press interrupted by a pause", "", t.took());
        t.ui.okDown(false);
        t.go(Ui.LEFT);
        t.ui.okUp(false);
        eq("arrow during a press", "", t.took());
        t.go(Ui.UP);
        t.hold();
        eq("a long press on the top menu is a press", "panel " + Ui.APPS + ";", t.took());
    }

    private static void uninstall() {
        UiTest t = new UiTest("abc");
        t.go(Ui.LEFT, Ui.LEFT);
        t.ui.setInstalled(Arrays.asList("a", "b"));
        eq("tile is gone", "ab", t.row());
        t.ok();
        eq("focus moved to a real tile", "launch b;", t.took());

        t = new UiTest("abc");
        t.go(Ui.LEFT, Ui.LEFT);
        t.ui.setInstalled(Arrays.asList("b", "c"));
        t.ok();
        eq("focus follows its own app", "launch c;", t.took());

        t = new UiTest("abc");
        t.hold();
        t.ui.setInstalled(Arrays.asList("b", "c"));
        eq("its menu closes", null, t.ui.target);
        t.hold();
        t.ok();
        All.ok("moving", t.ui.moving);
        t.ui.setInstalled(Arrays.asList("c"));
        All.ok("the move ends", !t.ui.moving);
        t.ui.setInstalled(new ArrayList<String>());
        All.ok("nothing installed: the menu has focus", t.ui.onMenu);
        t.go(Ui.DOWN, Ui.LEFT, Ui.RIGHT, Ui.UP);
        t.ui.okDown(false);
        t.ui.okDown(true);
        t.ui.okUp(false);
        t.took();
        t.go(Ui.DOWN, Ui.LEFT);
        t.ok();
        t.hold();
        eq("an empty grid is harmless", "", t.took());

        t = new UiTest("abc");
        t.go(Ui.UP);
        t.ok();
        for (int i = 0; i < 9; i++) t.go(Ui.LEFT, Ui.DOWN);
        t.ui.setInstalled(Arrays.asList("a", "b"));
        All.ok("grid focus stays valid", t.ui.at < 2 && t.ui.at >= 0);
    }

    private static void emptied() {
        UiTest t = new UiTest("a");
        t.hold();
        t.go(Ui.DOWN);
        t.ok();
        eq("removed", "", t.row());
        eq("saved", "row;", t.took());
        All.ok("the top menu has focus", t.ui.onMenu);
        t.go(Ui.DOWN);
        All.ok("and keeps it", t.ui.onMenu);
        t.ok();
        t.hold();
        eq("offers to add", Ui.ADD, t.ui.actions[t.ui.targetAt]);
        t.ok();
        eq("added back", "a", t.row());
        t.ui.back();
        t.go(Ui.DOWN);
        t.took();
        t.ok();
        eq("and it launches", "launch a;", t.took());
    }

    private static void moving() {
        UiTest t = new UiTest("abc");
        t.hold();
        t.ok();
        All.ok("move mode", t.ui.moving && t.ui.target == null);
        t.go(Ui.LEFT);
        eq("shifted", "bac", t.row());
        eq("focus goes along", 1, t.ui.rowAt);
        eq("saved at every step", "row;", t.took());
        t.go(Ui.UP, Ui.DOWN);
        All.ok("up and down do nothing", t.ui.moving && !t.ui.onMenu);
        t.go(Ui.LEFT, Ui.LEFT, Ui.LEFT);
        eq("to the end", "bca", t.row());
        t.took();
        t.hold();
        All.ok("OK ends it", !t.ui.moving);
        eq("without launching", "", t.took());
        t.hold();
        t.ok();
        t.ui.back();
        All.ok("back ends it", !t.ui.moving);
        eq("order kept", "bca", t.row());
        eq("order survives a restart", "bca", String.join("", new RowStore(t.ui.store.saved()).visible(ALL, new ArrayList<String>())));
    }

    private static void grid() {
        UiTest t = new UiTest("abcdef");
        t.go(Ui.UP);
        t.ok();
        eq("grid opens", "panel " + Ui.APPS + ";", t.took());
        t.go(Ui.LEFT, Ui.LEFT, Ui.LEFT, Ui.DOWN);
        eq("a short last line takes the last app", 7, t.ui.at);
        t.ok();
        eq("launch from the grid", "launch h;", t.took());
        t.hold();
        t.ok();
        eq("full row", "השורה מלאה;", t.took());
        t.go(Ui.UP);
        eq("up a line", 2, t.ui.at);
        t.hold();
        eq("in the row: offers removal only", 1, t.ui.actionCount);
        eq("remove", Ui.REMOVE, t.ui.actions[0]);
        t.ok();
        eq("removed", "abdef", t.row());
        eq("still in the grid", Ui.APPS, t.ui.panel);
        t.hold();
        t.ok();
        eq("added at the end", "abdefc", t.row());
        t.hold();
        t.ui.back();
        eq("back closes the small menu first", Ui.APPS, t.ui.panel);
        eq("small menu closed", null, t.ui.target);
        t.ui.back();
        eq("then the grid", Ui.NONE, t.ui.panel);
        for (int i = 0; i < 9; i++) t.go(Ui.LEFT);
        t.go(Ui.DOWN);
        All.ok("in the row again", !t.ui.onMenu);
    }

    private static void places(UiTest t) {
        t.go(Ui.DOWN);
        t.took();
        t.ok();
        eq("places", "panel " + Ui.PLACES + ";", t.took());
        t.ok();
        t.go(Ui.LEFT);
        t.ok();
        eq("each press is saved, and it stays open", "tour;tour;", t.took());
        eq("two hidden", Tour.KEYS.length - 2, t.ui.tour.chosen());
        t.ok();
        All.ok("pressed again: back in", t.ui.chosen(Ui.PLACES, 1) && !t.ui.chosen(Ui.PLACES, 0));
        for (int i = 2; i < Tour.KEYS.length; i++) t.ui.tour.toggle(i);
        t.took();
        t.ok();
        eq("the last place stays", "צריך להשאיר לפחות מקום אחד;", t.took());
        t.ui.back();
        eq("back from places", Ui.SET_PLACES, t.ui.at);
        t.go(Ui.DOWN);
        t.ok();
        eq("the pace", Ui.PACE, t.ui.panel);
        eq("opens on ten minutes", 10, Tour.MINUTES[t.ui.at]);
        t.took();
        t.go(Ui.DOWN);
        t.ok();
        eq("chosen pace", "tour;panel " + Ui.SETTINGS + ";", t.took());
        eq("an hour", 60, Tour.MINUTES[t.ui.tour.pace]);
        eq("on its own line", Ui.SET_PACE, t.ui.at);
        t.ok();
        t.ui.back();
        eq("back from the pace", Ui.SETTINGS, t.ui.panel);
        t.go(Ui.DOWN);
        t.ok();
        eq("languages open on the TV's own", 0, t.ui.at);
        t.took();
        t.go(Ui.LEFT);
        t.ok();
        eq("chosen language", "language 1;panel " + Ui.SETTINGS + ";", t.took());
        eq("on the language line", Ui.SET_LANGUAGE, t.ui.at);
    }

    private static void panels() {
        UiTest t = new UiTest("abc");
        t.go(Ui.UP, Ui.LEFT);
        t.ok();
        eq("inputs", Ui.HDMI, t.ui.panel);
        t.go(Ui.DOWN, Ui.DOWN, Ui.DOWN);
        t.took();
        t.ok();
        eq("third input", "input 2;", t.took());
        t.ui.back();
        t.go(Ui.LEFT);
        t.ok();
        t.took();
        t.ok();
        eq("the TV's settings", "tv;", t.took());
        t.go(Ui.DOWN);
        t.ok();
        eq("cities", Ui.CITIES, t.ui.panel);
        eq("opens on the current one", 0, t.ui.at);
        t.took();
        t.go(Ui.LEFT, Ui.DOWN);
        t.ok();
        eq("chosen", "city 4;panel " + Ui.SETTINGS + ";", t.took());
        eq("remembered", 4, t.ui.city);
        eq("back in settings", Ui.SETTINGS, t.ui.panel);
        eq("on the same line", 1, t.ui.at);
        t.ok();
        eq("next time it opens there", 4, t.ui.at);
        t.ui.back();
        eq("back from cities", Ui.SETTINGS, t.ui.panel);
        places(t);
        t.ui.back();
        eq("back from settings", Ui.NONE, t.ui.panel);
        t.go(Ui.RIGHT);
        t.ui.inputs = 0;
        t.took();
        t.ok();
        t.ok();
        eq("no inputs found: the only line is the TV's own sources", "panel " + Ui.HDMI + ";input 0;", t.took());
        t.ui.home();
        eq("home closes everything", Ui.NONE, t.ui.panel);
    }
}
