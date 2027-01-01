package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;

/** What moves in a place, drawn every frame in the place's own units. Allocates nothing after the constructor. */
final class Live {
    final World s;
    final Light e;
    /** World's clocks, read once per frame. */
    double t, air, drift;
    private final Masks masks;
    private final float unit;
    private Canvas c;
    private float all;
    private Backdrop.Picture pic;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint tint = new Paint(Paint.FILTER_BITMAP_FLAG), add = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint blit = new Paint(Paint.FILTER_BITMAP_FLAG), mesh = new Paint(), glow = new Paint();
    private final RectF box = new RectF();

    // short bright strokes: light on water, foam
    private static final int SPARKS = 200;
    private final Ribbons sparks = new Ribbons(SPARKS, 2);
    private int sparkN;
    private static final float[] RND = new float[2600];

    // the flag: a strip of columns
    private static final int COLS = 14;
    private final float[] cloth = new float[(COLS + 1) * 4];
    private final int[] shade = new int[(COLS + 1) * 2];
    private final float[] quad = new float[8];
    private final int[] quadC = new int[4];

    static {
        for (int i = 0; i < RND.length; i++) RND[i] = M.rnd(i);
    }

    Live(World s, Light e, Masks masks, float unit) {
        this.s = s;
        this.e = e;
        this.masks = masks;
        this.unit = unit;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        add.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        glow.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
    }

    static int mist(Light e) {
        return M.mix(e.horizon, 0xffffff, .45f * e.day);
    }

    /** The table behind M.rnd for small whole seeds. */
    static float rnd(int i) {
        return RND[i];
    }

    void begin(Canvas canvas, Backdrop.Picture p, float alpha) {
        c = canvas;
        pic = p;
        all = alpha;
        t = s.t;
        air = s.air;
        drift = s.drift;
        c.save();
        c.scale(unit, unit);
    }

    void end() {
        flush();
        c.restore();
    }

    int depth() {
        return c.getSaveCount();
    }

    /** Closes whatever was left open since depth(). */
    void back(int depth) {
        flush();
        if (c.getSaveCount() > depth) c.restoreToCount(depth);
    }

    private int faded(int k) {
        return all >= 1 ? k : M.alpha(k, (k >>> 24) / 255f * all);
    }

    /** The light the still picture was painted in, a little behind e. */
    Light painted() {
        return pic.light;
    }

    void push(double x, double y, double deg, double sx, double sy) {
        c.save();
        c.translate((float) x, (float) y);
        c.rotate((float) deg);
        c.scale((float) sx, (float) sy);
    }

    void pop() {
        c.restore();
    }

    void clip(double l, double t, double r, double b) {
        c.save();
        c.clipRect((float) l, (float) t, (float) r, (float) b);
    }

    void rect(int k, double x, double y, double w, double h) {
        fill.setColor(faded(k));
        c.drawRect((float) x, (float) y, (float) (x + w), (float) (y + h), fill);
    }

    void disc(int k, double x, double y, double r) {
        fill.setColor(faded(k));
        c.drawCircle((float) x, (float) y, (float) r, fill);
    }

    void disc(int k, double x, double y, double rx, double ry) {
        fill.setColor(faded(k));
        box.set((float) (x - rx), (float) (y - ry), (float) (x + rx), (float) (y + ry));
        c.drawOval(box, fill);
    }

    void seg(int k, double w, double x0, double y0, double x1, double y1) {
        line.setColor(faded(k));
        line.setStrokeWidth((float) w);
        c.drawLine((float) x0, (float) y0, (float) x1, (float) y1, line);
    }

    /** For outlines a place keeps and never changes. */
    void shape(Path p, int k) {
        fill.setColor(faded(k));
        c.drawPath(p, fill);
    }

    void shine(double x, double y, double r, int k, double a) {
        if (a * all < .01) return;
        add.setColor(M.alpha(k, (float) a * all));
        masks.stretch(c, masks.shine, (float) (x - r), (float) (y - r), (float) (x + r), (float) (y + r), add);
    }

    void veil(double x, double y, double w, double h, double a) {
        tint.setColor(M.alpha(mist(e), (float) a * all));
        masks.stretch(c, masks.cone, (float) (x - w), (float) (y - h), (float) (x + w), (float) (y + h), tint);
    }

    // ---- pieces painted beforehand

    void part(int i, double x, double y) {
        part(i, x, y, 0, 1, 1, 1);
    }

    void part(int i, double x, double y, double deg, double sx, double sy, double a) {
        if (pic.atlas == null) return;
        push(x, y, deg, sx, sy);
        Rect src = pic.src[i];
        float l = pic.place.parts[i][0] - 1 / unit, t = pic.place.parts[i][1] - 1 / unit;
        box.set(l, t, l + src.width() / unit, t + src.height() / unit);
        blit.setAlpha(Math.round(255 * M.cl((float) a * all)));
        c.drawBitmap(pic.atlas, src, box, blit);
        pop();
    }

    /** Hangs in a calm, flies in a wind, with a ripple running along it. */
    void flag(double x0, double y0, double ht, float a) {
        Bitmap b = pic.cloth;
        a *= all;
        if (b == null || a < .01f) return;
        float px = Cloths.SCALE, k = (float) ht / 40, rim = Cloths.RIM / px, wide = b.getWidth() / px - 2 * rim;
        float droop = 1 - Math.min(1, s.wind * 1.6f), wave = (float) ht * .135f * (.7f + .3f * s.wind);
        int white = Math.round(255 * M.cl(a)) << 24;
        for (int i = 0; i <= COLS; i++) {
            float u = i / (float) COLS * (wide + 2 * rim) - rim, f = M.cl(u / wide);
            double ph = air * 3.1 - f * 5.2;
            float dy = M.sin(ph) * wave * f + droop * f * f * (float) ht * .55f, x = (float) x0 + u * k, y = (float) y0 + dy;
            cloth[i * 2] = x;
            cloth[i * 2 + 1] = y - rim * k;
            int o = (COLS + 1 + i) * 2;
            cloth[o] = x;
            cloth[o + 1] = y + (float) ht + rim * k;
            int g = Math.round(255 * (1 - Math.max(0, .04f + M.cos(ph) * .15f * Math.min(1, f * 3))));
            shade[i] = shade[COLS + 1 + i] = white | g << 16 | g << 8 | g;
        }
        blit.setAlpha(255);
        c.drawBitmapMesh(b, COLS, 1, cloth, 0, shade, 0, blit);
    }

    // ---- light

    void spark(int k, double a, double x, double y, double w, double h) {
        if (a * all < .02 || sparkN == SPARKS) return;
        float hw = (float) (w * unit / 2), X = (float) (x * unit) + hw, Y = (float) (y * unit), aa = (float) a * all;
        int i = sparkN++;
        sparks.row(i, 0, X, Y, hw);
        sparks.row(i, 1, X, Y + Math.max(1, (float) (h * unit)), hw);
        sparks.colour(i, 0, k, aa);
        sparks.colour(i, 1, k, aa);
    }

    void flush() {
        if (sparkN == 0) return;
        c.save();
        c.scale(1 / unit, 1 / unit);
        sparks.draw(c, sparkN, masks.white, mesh);
        c.restore();
        sparkN = 0;
    }

    /** Glints on open water, thickest under the sun. */
    void glints(double y, double x0, double x1) {
        float u = (s.sun - World.RISE) / (World.SET - World.RISE), sx = e.night > .5f ? 320 : (.62f - .52f * M.cl(u)) * 1000;
        int k = M.mix(0xffffff, 0xffd696, e.gold);
        for (int i = 0; i < 90; i++) {
            float f = rnd(i + 700), x = (float) ((rnd(i + 720) * 1040 + drift * 2 * (.3 + f)) % 1040) - 20;
            if (x < x0 || x > x1) continue;
            float d = (x - sx) / (40 + f * 60), n = d * d > 9 ? 0 : (float) Math.exp(-d * d);
            float a = (.1f + .75f * n * (1 - e.grey)) * (.55f + .45f * M.sin(t * (.8 + f) + i * 2));
            spark(k, a * (.35f + .5f * e.day), x, y + 2 + f * f * 52, 5 + f * 13, .5 + f * .7);
        }
    }

    /** Lamps along the shore, reflected in the water. */
    void glitter(double y, double x0, double x1, int n, int k) {
        if (e.lamp < .03f) return;
        for (int i = 0; i < n; i++) {
            float f = rnd(i + 62);
            spark(k, e.lamp * .32f * (.6f + .4f * M.sin(t * 1.2 + i)), x0 + rnd(i + 61) * (x1 - x0) + M.sin(t + i) * .7, y + 2 + f * 18, 1.7, 3 + 6 * f);
        }
    }

    /** A beam that fades with distance: from height h0 at x0 to the span y1..y2 at x1. */
    void beam(double x0, double y0, double h0, double x1, double y1, double y2, int k, double a) {
        quad[0] = quad[4] = (float) x0;
        quad[1] = (float) (y0 - h0);
        quad[2] = quad[6] = (float) x1;
        quad[3] = (float) y1;
        quad[5] = (float) (y0 + h0);
        quad[7] = (float) y2;
        quadC[0] = quadC[2] = M.alpha(k, (float) a * all);
        quadC[1] = quadC[3] = k & 0xffffff;
        c.drawBitmapMesh(masks.white, 1, 1, quad, 0, quadC, 0, glow);
    }

    /** A sheet of coloured light; the vertices belong to the place. */
    void sheet(int cols, int rows, float[] v, int[] k) {
        c.drawBitmapMesh(masks.white, cols, rows, v, 0, k, 0, glow);
    }

    float all() {
        return all;
    }

    void birds(double x, double y, int n) {
        if (e.day <= .3f || e.rain >= .2f) return;
        int k = e.lit(0xff3c4254, .1, e.day * .8);
        for (int i = 0; i < n; i++) bird(k, t * .1 + i * 1.7, x, y + i * 7, 40 + i * 12, 10, i);
    }

    void bird(int k, double q, double x, double y, double rx, double ry, int i) {
        double X = x + M.cos(q) * rx, Y = y + M.sin(q * 1.3) * ry, f = M.sin(t * 3 + i * 2) * 1.6;
        seg(k, .7, X - 3.6, Y - f, X - 1, Y - .5);
        seg(k, .7, X - 1, Y - .5, X, Y);
        seg(k, .7, X, Y, X + 1, Y - .5);
        seg(k, .7, X + 1, Y - .5, X + 3.6, Y - f);
    }

    /** Position of something that crosses the view again and again. */
    double cross(double speed, double from, double w) {
        double x = (from + t * speed) % (w + 120);
        return (x < 0 ? x + w + 120 : x) - 60;
    }
}
