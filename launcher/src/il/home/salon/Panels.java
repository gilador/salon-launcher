package il.home.salon;

import android.graphics.Canvas;
import android.graphics.Paint;

import java.util.List;

/** The panels over the scene: dark glass, the row's type and its ring. Each fades and rises in, and fades out. */
final class Panels {
    private static final String[] TITLE = {"", "כל האפליקציות", "HDMI", "הגדרות", "עיר למזג האוויר", "מקומות ברקע", "החלפת מקום"};
    private static final String[] SETTING = {"הגדרות הטלוויזיה", "עיר למזג האוויר", "מקומות ברקע", "החלפת מקום"};
    private static final String[] ACTION = {"הזזה", "הסרה מהשורה", "הוספה לשורה"};
    static final String CREDIT = "מזג אוויר: Open-Meteo.com, רישיון CC BY 4.0", SOURCES = "מקורות הטלוויזיה", HINT = "לחיצה ארוכה על OK להוספה או הסרה";
    private static final float FADE = .06f, NOTICE = 3.2f;

    private final Ui ui;
    private final List<App> grid;
    private final List<Ports.Port> ports;
    private final Look look;
    private final Overlay overlay;
    private final float q;
    private final Look.Ring ring, menuRing;

    // the panel being drawn outlives the one in Ui by its fade
    private int shown, shownAt;
    private float open, scroll;
    private boolean fresh;
    private float menuOpen, menuX, menuY;
    private int menuCount;
    private final String[] menuItems = new String[2];
    private String menuTitle = "", menuFor;
    private String notice = "";
    private float noticeAge = NOTICE;

    // geometry of the panel being drawn, in pixels
    private float l, t, r, b, lineW, lineH, pitchX, pitchY, top;
    private int cols, count;

    Panels(Ui ui, List<App> grid, List<Ports.Port> ports, Look look, Overlay overlay) {
        this.ui = ui;
        this.grid = grid;
        this.ports = ports;
        this.look = look;
        this.overlay = overlay;
        q = look.q;
        ring = look.new Ring();
        menuRing = look.new Ring();
    }

    static String action(int a) {
        return ACTION[a];
    }

    static String setting(int i) {
        return SETTING[i];
    }

    /** What a line of the settings is set to. */
    static String value(Ui ui, int i) {
        return i == Ui.SET_CITY ? Cities.NAMES[ui.city] : i == Ui.SET_PLACES ? ui.tour.summary() : i == Ui.SET_PACE ? ui.tour.every() : "";
    }

    static String title(int panel) {
        return TITLE[panel];
    }

    void notice(String text) {
        notice = text;
        noticeAge = 0;
    }

    /** How far the grid covers the row and the clock. */
    float cover() {
        return shown == Ui.APPS ? open : 0;
    }

    /** How far focus has moved from the row to anything here. */
    float away() {
        return Math.max(open, menuOpen);
    }

    void settle() {
        step(100);
        noticeAge = NOTICE;
    }

    void step(float dt) {
        if (ui.panel != Ui.NONE) {
            if (shown != ui.panel) {
                shown = ui.panel;
                fresh = true;
                ring.lose();
            }
            shownAt = ui.at;
        }
        open = Look.ease(open, ui.panel == Ui.NONE ? 0 : 1, dt, FADE);
        if (open == 0) shown = Ui.NONE;
        if (shown != Ui.NONE) {
            measure();
            float x = r - pad() - lineW - shownAt % cols * pitchX, y = shownAt / cols * pitchY;
            if (shown == Ui.APPS) {
                float view = b - top, all = (count + cols - 1) / cols * pitchY + q, to = scroll;
                if (y - q < to) to = y - q;
                if (y + pitchY + .4f * q > to + view) to = y + pitchY + .4f * q - view;
                to = Math.max(0, Math.min(to, all - view));
                scroll = fresh ? to : Look.ease(scroll, to, dt, .09f);
                for (int i = 0; i < grid.size(); i++) if (grid.get(i).art != null) grid.get(i).shown = Math.min(1, grid.get(i).shown + dt / .2f);
            }
            fresh = false;
            ring.aim(shown, x, y, x + lineW, y + lineH);
            ring.step(dt);
        }

        if (ui.target != null && !ui.target.equals(menuFor)) hang();
        if (ui.target == null) menuFor = null;
        menuOpen = Look.ease(menuOpen, ui.target == null ? 0 : 1, dt, FADE);
        if (ui.target != null) {
            float y = menuY + 4.6f * q + ui.targetAt * 5.8f * q;
            menuRing.aim(0, menuX + 1.6f * q, y, menuX + 22.4f * q, y + 4.6f * q);
        }
        menuRing.step(dt);
        noticeAge = Math.min(NOTICE, noticeAge + dt);
    }

    /** Places the small menu above its tile in the row, or in the middle of the grid. */
    private void hang() {
        menuFor = ui.target;
        menuRing.lose();
        menuCount = ui.actionCount;
        for (int i = 0; i < menuCount; i++) menuItems[i] = ACTION[ui.actions[i]];
        menuTitle = "";
        for (int i = 0; i < grid.size(); i++) if (grid.get(i).pkg.equals(menuFor)) menuTitle = look.fit(look.bold, grid.get(i).label, 1.7f, 20 * q);
        float h = menuHeight();
        if (ui.panel == Ui.NONE) {
            menuX = Math.max(3 * q, Math.min(73 * q, overlay.tileCentre(ui.rowAt) - 12 * q));
            menuY = overlay.tileTop() - 2 * q - h;
        } else {
            menuX = 38 * q;
            menuY = (look.H - h) / 2;
        }
    }

    private float menuHeight() {
        return (4.6f + menuCount * 5.8f + .4f) * q;
    }

    private float pad() {
        return shown == Ui.APPS ? 3 * q : 2 * q;
    }

    private void measure() {
        cols = 1;
        lineH = 5 * q;
        float w = 36, h, gap = 1.5f * q;
        l = 3 * q;
        t = 8.2f * q;
        if (shown == Ui.APPS) {
            cols = Ui.APP_COLS;
            count = grid.size();
            lineW = look.tileW;
            lineH = look.tileH;
            pitchX = lineW + 2.2f * q;
            pitchY = lineH + 4.4f * q;
            w = (cols * pitchX - 2.2f * q) / q + 6;
            l = (look.W - w * q) / 2;
            t = 4 * q;
            r = l + w * q;
            b = look.H - 4 * q;
            top = t + 6 * q;
            return;
        }
        if (shown >= Ui.CITIES) {
            cols = Ui.CHOICE_COLS;
            count = Ui.choices(shown).length;
            lineH = (shown == Ui.PLACES ? 3.3f : 4.4f) * q; // seven lines of places end above the row
            if (shown == Ui.PLACES) gap = .8f * q;
            w = 54;
        } else {
            count = shown == Ui.SETTINGS ? Ui.SETTINGS_LINES : Math.max(1, ports.size());
        }
        r = l + w * q;
        lineW = (r - l - 4 * q - (cols - 1) * 1.5f * q) / cols;
        pitchX = lineW + 1.5f * q;
        pitchY = lineH + gap;
        top = t + 5.4f * q;
        h = (count + cols - 1) / cols * pitchY - gap + (shown == Ui.SETTINGS ? 3.6f * q : 0);
        b = top + h + 2 * q;
    }

    void draw(Canvas c) {
        if (shown != Ui.NONE && open > 0) {
            c.save();
            c.translate(0, (1 - open) * 1.2f * q);
            look.surface(c, l, t, r, b, 1.6f * q, Look.GLASS, .88f * open);
            look.text(c, look.bold, TITLE[shown], r - pad(), t + (shown == Ui.APPS ? 3.3f : 2.9f) * q, 2.2f, Paint.Align.RIGHT, open);
            if (shown == Ui.APPS) apps(c);
            else lines(c);
            c.restore();
        }
        if (menuOpen > 0) menu(c);
        if (noticeAge < NOTICE) {
            float a = M.cl(noticeAge / .12f) * M.cl((NOTICE - noticeAge) / .3f), y = (shown == Ui.APPS ? 48 : 40) * q;
            look.bold.setTextSize(1.8f * q);
            float half = look.bold.measureText(notice) / 2 + 2 * q;
            look.surface(c, look.W / 2f - half, y - 2 * q, look.W / 2f + half, y + 2 * q, 2 * q, Look.RAISED, .97f * a);
            look.text(c, look.bold, notice, look.W / 2f, y, 1.8f, Paint.Align.CENTER, a);
        }
    }

    private void apps(Canvas c) {
        look.text(c, look.plain, HINT, l + pad(), t + 3.3f * q, 1.4f, Paint.Align.LEFT, .65f * open);
        c.save();
        c.clipRect(l, top, r, b);
        c.translate(0, top + q - scroll);
        int from = Math.max(0, (int) (scroll / pitchY) - 1) * cols, to = Math.min(count, ((int) ((scroll + b - top) / pitchY) + 1) * cols);
        for (int i = from; i < to; i++) {
            App app = grid.get(i);
            float x = r - pad() - lineW - i % cols * pitchX, y = i / cols * pitchY;
            look.tile(c, app, x, y, open, false);
            look.text(c, look.plain, app.caption, x + lineW / 2, y + lineH + 1.9f * q, 1.45f, Paint.Align.CENTER, (i == shownAt ? 1 : .75f) * open);
        }
        if (count > 0) ring.draw(c, 0, open * (1 - .65f * menuOpen));
        c.restore();
    }

    private void lines(Canvas c) {
        c.save();
        c.translate(0, top);
        for (int i = 0; i < count; i++) {
            float x = r - pad() - lineW - i % cols * pitchX, y = i / cols * pitchY, mid = y + lineH / 2;
            look.surface(c, x, y, x + lineW, y + lineH, look.corner, 0xffffff, (i == shownAt ? .16f : .08f) * open);
            String name, note = "";
            if (shown >= Ui.CITIES) {
                name = Ui.choices(shown)[i];
                if (ui.chosen(shown, i)) {
                    look.fill.setColor(M.alpha(0xffcc76, open));
                    c.drawCircle(x + 1.7f * q, mid, .45f * q, look.fill);
                }
            } else if (shown == Ui.SETTINGS) {
                name = SETTING[i];
                note = value(ui, i);
            } else {
                name = ports.isEmpty() ? SOURCES : ports.get(i).name;
                if (!ports.isEmpty()) note = ports.get(i).note;
            }
            look.text(c, look.bold, name, x + lineW - 1.7f * q, mid, 1.9f, Paint.Align.RIGHT, open);
            look.text(c, look.plain, note, x + 1.7f * q, mid, 1.7f, Paint.Align.LEFT, .75f * open);
        }
        if (shown == Ui.SETTINGS) look.text(c, look.plain, CREDIT, r - pad(), b - top - 2.4f * q, 1.45f, Paint.Align.RIGHT, .65f * open);
        ring.draw(c, 0, open);
        c.restore();
    }

    private void menu(Canvas c) {
        float a = menuOpen, x = menuX;
        c.save();
        c.translate(0, (1 - a) * 1.2f * q);
        look.surface(c, x, menuY, x + 24 * q, menuY + menuHeight(), 1.6f * q, Look.GLASS, .95f * a);
        look.text(c, look.bold, menuTitle, x + 22.4f * q, menuY + 2.4f * q, 1.7f, Paint.Align.RIGHT, .75f * a);
        for (int i = 0; i < menuCount; i++) {
            float y = menuY + (4.6f + i * 5.8f) * q;
            look.surface(c, x + 1.6f * q, y, x + 22.4f * q, y + 4.6f * q, look.corner, 0xffffff, (i == ui.targetAt ? .16f : .08f) * a);
            look.text(c, look.bold, menuItems[i], x + 20.8f * q, y + 2.3f * q, 1.9f, Paint.Align.RIGHT, a);
        }
        menuRing.draw(c, 0, a);
        c.restore();
    }
}
