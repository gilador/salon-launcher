package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;

import java.util.List;

/** Clock, date, weather line, top menu and the app row. Text with a soft shadow is baked; it changes once a minute. */
final class Overlay {
    // Hebrew only; other languages get theirs from Android
    private static final String[] DAYS = {"ראשון", "שני", "שלישי", "רביעי", "חמישי", "שישי", "שבת"};
    private static final String[] MONTHS = {"ינואר", "פברואר", "מרץ", "אפריל", "מאי", "יוני", "יולי", "אוגוסט", "ספטמבר", "אוקטובר", "נובמבר", "דצמבר"};

    private static final String SOURCE = "Open-Meteo.com";

    private final boolean rtl = Words.now.rtl;
    private final Ui ui;
    private final List<App> row;
    private final Look look;
    private final float q, right, tileTop, step;
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.SUBPIXEL_TEXT_FLAG), image = new Paint();
    private final RectF infoBox, menuBox;
    private final float[] menuL = new float[Ui.MENU], menuR = new float[Ui.MENU];
    private final Look.Ring ring;
    private Bitmap info, menu;
    private String clock = "", date = "", condition = "", temp = "";
    private float lift;
    /** The place to name, the one named now, and how far its name has faded in. */
    private int place = -1, named = -1;
    private float naming;

    Overlay(Ui ui, List<App> row, Look look) {
        this.ui = ui;
        this.row = row;
        this.look = look;
        q = look.q;
        right = look.W - 5 * q;
        tileTop = look.H - 4.5f * q - look.tileH;
        step = look.tileW + 1.6f * q;
        ring = look.new Ring();
        text.setColor(0xffffffff);
        text.setShadowLayer(.8f * q, 0, 0, 0x66000000);
        infoBox = new RectF((int) (55 * q), (int) (6.5f * q), (int) (97 * q), (int) (33 * q));
        menuType();
        float x = 5 * q;
        for (int n = 0; n < Ui.MENU; n++) { // at the left either way, but read from its own side
            int i = rtl ? Ui.MENU - 1 - n : n;
            menuL[i] = x;
            menuR[i] = x + text.measureText(Words.now.menu[i]);
            x = menuR[i] + 3 * q;
        }
        menuBox = new RectF((int) (3 * q), (int) (2 * q), (int) x, (int) (7 * q));
    }

    /** In Hebrew. */
    static String date(int weekday, int day, int month) {
        return (weekday == 6 ? "" : "יום ") + DAYS[weekday] + ", " + day + " ב" + MONTHS[month];
    }

    /** For a screen reader. */
    String spoken() {
        return clock + ", " + date + (temp.isEmpty() ? "" : ", " + temp) + (condition.isEmpty() ? "" : ", " + condition) + (place < 0 ? "" : ", " + Words.now.captions[place]);
    }

    /** Where a tile of the row stands, for a panel that hangs above it. */
    float tileCentre(int i) {
        return tileLeft(i) + look.tileW / 2;
    }

    /** slot may be between two places while a tile glides. */
    private float tileLeft(float slot) {
        return rtl ? right - slot * step - look.tileW : 5 * q + slot * step;
    }

    float tileTop() {
        return tileTop;
    }

    void setText(String clock, String date, String temp, String condition) {
        if (clock.equals(this.clock) && date.equals(this.date) && temp.equals(this.temp) && condition.equals(this.condition)) return;
        this.clock = clock;
        this.date = date;
        this.temp = temp;
        this.condition = condition;
        if (info != null) bakeInfo();
    }

    void setPlace(int i) {
        place = i;
    }

    void step(float dt) {
        // one name goes and the next comes in the time the view takes to change
        naming = M.cl(naming + (named == place ? dt : -dt) * 2 / Backdrop.ARRIVE);
        if (naming == 0) named = place;
        lift = Look.ease(lift, ui.moving ? 1 : 0, dt, .07f);
        for (int i = 0; i < row.size(); i++) {
            App app = row.get(i);
            app.slot = app.slot < 0 ? i : Look.ease(app.slot, i, dt, .07f);
            if (app.art != null) app.shown = Math.min(1, app.shown + dt / .2f);
        }
        if (ui.onMenu) {
            int i = ui.menuAt;
            ring.aim(1, menuL[i] - .5f * q, 3.1f * q, menuR[i] + .5f * q, 5.7f * q);
        } else {
            float l = tileLeft(ui.rowAt);
            ring.aim(0, l, tileTop, l + look.tileW, tileTop + look.tileH);
        }
        ring.step(dt);
    }

    /** Appear settled, with nothing gliding in. */
    void settle() {
        for (int i = 0; i < row.size(); i++) row.get(i).slot = i;
        lift = ui.moving ? 1 : 0;
        ring.lose();
        step(0);
    }

    boolean ready() {
        return menu != null;
    }

    void build() {
        release();
        info = Bitmap.createBitmap((int) infoBox.width(), (int) infoBox.height(), Bitmap.Config.ARGB_8888);
        bakeInfo();
        Bitmap made = Bitmap.createBitmap((int) menuBox.width(), (int) menuBox.height(), Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(made);
        c.translate(-menuBox.left, -menuBox.top);
        menuType();
        for (int i = 0; i < Ui.MENU; i++) c.drawText(Words.now.menu[i], menuL[i], 3.4f * q - text.ascent(), text);
        menu = made;
    }

    private void menuType() {
        text.setTypeface(Typeface.SANS_SERIF);
        text.setTextSize(1.7f * q);
        text.setTextAlign(Paint.Align.LEFT);
    }

    private void bakeInfo() {
        info.eraseColor(0);
        Canvas c = new Canvas(info);
        c.translate(-infoBox.left, -infoBox.top);
        text.setTextAlign(Paint.Align.RIGHT);
        text.setTypeface(look.light);
        text.setTextSize(12 * q);
        // the prototype gives the digits a line exactly as tall as their font size
        c.drawText(clock, 95 * q, 8 * q + (12 * q - text.descent() - text.ascent()) / 2, text);
        text.setTypeface(Typeface.SANS_SERIF);
        text.setTextSize(2.2f * q);
        c.drawText(date, 94.4f * q, 21.6f * q - text.ascent(), text);
        text.setTextSize(2.6f * q);
        text.setTypeface(look.heavy);
        float base = 26.2f * q - text.ascent(), used = 0;
        if (!rtl) { // the temperature is read first, so here it stands further in
            text.setTypeface(Typeface.SANS_SERIF);
            used = condition.isEmpty() ? 0 : text.measureText(condition) + q;
            text.setTypeface(look.heavy);
        }
        if (!temp.isEmpty()) {
            c.drawText(temp, 94.4f * q - used, base, text);
            if (rtl) used = text.measureText(temp) + q;
        }
        text.setTypeface(Typeface.SANS_SERIF);
        c.drawText(condition, 94.4f * q - (rtl ? used : 0), base, text);
        if (temp.isEmpty() && condition.isEmpty()) return;
        text.setTextSize(1.1f * q);
        text.setAlpha(170);
        c.drawText(SOURCE, 94.4f * q, 30 * q - text.ascent(), text); // their licence asks for this beside the weather
        text.setAlpha(255);
    }

    void release() {
        if (info != null) info.recycle();
        if (menu != null) menu.recycle();
        info = menu = null;
    }

    int bytes() {
        return (info == null ? 0 : info.getByteCount()) + (menu == null ? 0 : menu.getByteCount());
    }

    /** a fades all of it behind the grid of apps; away is how far focus has gone to a panel. */
    void draw(Canvas c, float a, float away) {
        if (a <= 0) return;
        image.setAlpha(Math.round(255 * a));
        c.drawBitmap(info, null, infoBox, image);
        c.drawBitmap(menu, null, menuBox, image);
        if (named >= 0) look.text(c, look.plain, Words.now.captions[named], 5 * q, look.H - 2 * q, 1.3f, Paint.Align.LEFT, .7f * naming * a);
        float up = -lift * .9f * q;
        int focused = ui.onMenu ? -1 : ui.rowAt;
        for (int i = 0; i < row.size(); i++) if (i != focused) tile(c, i, 0, a);
        if (focused >= 0 && focused < row.size()) tile(c, focused, up, a);
        if (ui.onMenu || focused < row.size()) ring.draw(c, up, a * (1 - .65f * away));
        if (lift > 0 && focused >= 0) {
            float mid = tileTop + look.tileH / 2 + up, x = tileLeft(ui.rowAt);
            boolean before = ui.rowAt > 0, after = ui.rowAt < row.size() - 1;
            if (rtl ? before : after) arrow(c, x + look.tileW + 1.1f * q, mid, 1, a * lift);
            if (rtl ? after : before) arrow(c, x - 1.1f * q, mid, -1, a * lift);
        }
    }

    private void tile(Canvas c, int i, float dy, float a) {
        App app = row.get(i);
        look.tile(c, app, tileLeft(Math.max(0, app.slot)), tileTop + dy, a, true);
    }

    /** A disc on the ring with a chevron: the tile can go this way. */
    private void arrow(Canvas c, float x, float y, int d, float a) {
        look.fill.setColor(M.alpha(0xffffff, a));
        c.drawCircle(x, y, 1.25f * q, look.fill);
        look.ring.setColor(M.alpha(Look.GLASS, a));
        c.drawLine(x - .25f * d * q, y - .55f * q, x + .3f * d * q, y, look.ring);
        c.drawLine(x + .3f * d * q, y, x - .25f * d * q, y + .55f * q, look.ring);
    }
}
