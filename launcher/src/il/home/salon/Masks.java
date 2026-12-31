package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** One byte per pixel shapes, tinted by the paint when drawn: hills, clouds, glows, gradients. */
final class Masks {
    static final int HILLS = 3;
    private static final int COLS = 4;

    final int[] hillTop = new int[HILLS], hillEnd = new int[HILLS];
    private final int W, H;
    private final float cloudR;
    private final int cellW, cellH;
    private final Path path = new Path();
    private final Rect src = new Rect();
    private final RectF dst = new RectF();

    private final Bitmap[] hills = new Bitmap[HILLS];
    private Bitmap clouds;
    /** Straight-line falloff from the centre; the dark oval behind the clock; its fade along the top edge. */
    Bitmap cone, scrim, topFade, haze, moon, trail;
    /** A lamp's glow: bright in the middle, long tail. */
    Bitmap shine;
    /** Opaque white, immutable: the texture under every ribbon mesh. */
    Bitmap white;
    final RectF trailBox = new RectF();
    final float moonR;

    Masks(int W, int H) {
        this.W = W;
        this.H = H;
        cloudR = 80f * W / 1920;
        cellW = (int) Math.ceil(4.34f * cloudR) + 4;
        cellH = (int) Math.ceil(2.2f * cloudR) + 4;
        moonR = W * .021f;
        for (int k = 0; k < HILLS; k++) {
            float lo = H, hi = 0;
            for (int x = 0; x <= 90; x++) {
                float y = Land.y(x / 90f, k) * H;
                lo = Math.min(lo, y);
                hi = Math.max(hi, y);
            }
            hillTop[k] = (int) lo - 1;
            hillEnd[k] = (int) hi + 2;
        }
    }

    private static Bitmap make(int w, int h) {
        return Bitmap.createBitmap(w, h, Bitmap.Config.ALPHA_8);
    }

    void bake() {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(0xffffffff);
        for (int k = 0; k < HILLS; k++) {
            int h = hillEnd[k] - hillTop[k];
            hills[k] = make(W, h);
            path.rewind();
            path.moveTo(0, h);
            for (int x = 0; x <= 90; x++) path.lineTo(x / 90f * W, Land.y(x / 90f, k) * H - hillTop[k]);
            path.lineTo(W, h);
            path.close();
            new Canvas(hills[k]).drawPath(path, p);
        }

        clouds = make(cellW * COLS, cellH * ((World.CLOUDS + COLS - 1) / COLS));
        Canvas c = new Canvas(clouds);
        for (int i = 0; i < World.CLOUDS; i++) {
            float r = cloudR, x = i % COLS * cellW + 2 + 2.06f * r, y = i / COLS * cellH + 2 + 1.52f * r;
            c.drawCircle(x - 1.5f * r, y + .1f * r, .55f * r, p);
            c.drawCircle(x - .7f * r, y - .25f * r, (.7f + .2f * M.rnd(i)) * r, p);
            c.drawCircle(x + .25f * r, y - .4f * r, (.85f + .25f * M.rnd(i + 1)) * r, p);
            c.drawCircle(x + 1.15f * r, y - .05f * r, .7f * r, p);
            c.drawCircle(x + 1.8f * r, y + .18f * r, .45f * r, p);
            c.drawRect(x - 1.6f * r, y + .1f * r, x + 1.9f * r, y + .63f * r, p);
        }

        // gradients are written pixel by pixel: exact, and no shader objects
        int n = 128;
        cone = make(n, n);
        scrim = make(n, n);
        shine = make(n, n);
        Canvas gc = new Canvas(shine);
        Canvas cc = new Canvas(cone), sc = new Canvas(scrim);
        Paint dot = new Paint();
        for (int y = 0; y < n; y++) {
            for (int x = 0; x < n; x++) {
                float d = (float) Math.hypot(x + .5f - n / 2f, y + .5f - n / 2f) / (n / 2f - 1);
                put(cc, dot, x, y, 1 - d);
                put(gc, dot, x, y, d < .4f ? 1 - .65f * d / .4f : .35f * (1 - d) / .6f);
                put(sc, dot, x, y, d < .5f ? .36f - .32f * d : .2f - .4f * (d - .5f));
            }
        }
        topFade = make(4, 64);
        haze = make(4, 64);
        Canvas tc = new Canvas(topFade), hc = new Canvas(haze);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 4; x++) {
                put(tc, dot, x, y, 1 - (y + .5f) / 64);
                put(hc, dot, x, y, (y + .5f) / 64);
            }
        }

        int m = (int) Math.ceil(moonR * 2) + 4;
        moon = make(m, m);
        float o = m / 2f, r = moonR;
        path.rewind();
        dst.set(o - r, o - r, o + r, o + r);
        path.addArc(dst, -1.2f * M.DEG, 3.15f * M.DEG);
        path.quadTo(o + r * .75f, o + r * .1f, o + r * M.cos(-1.2), o + r * M.sin(-1.2));
        path.close();
        new Canvas(moon).drawPath(path, p);

        trail(p);
        int[] px = new int[16];
        java.util.Arrays.fill(px, 0xffffffff);
        white = Bitmap.createBitmap(px, 4, 4, Bitmap.Config.ARGB_8888);
    }

    private static void put(Canvas c, Paint p, int x, int y, float a) {
        if (a <= 0) return;
        p.setColor(M.alpha(0xffffff, a));
        c.drawRect(x, y, x + 1, y + 1, p);
    }

    /** The footpath from the door down behind the near hill. */
    private void trail(Paint p) {
        float u = W / 1000f * Scene.Z, b = H * (Land.LEVEL + .024f), dx = Scene.CX * W - 3 * u, e = (Land.y(.6f, Land.NEAR) + .02f) * H;
        trailBox.set((float) Math.floor(dx - 36 * u), (float) Math.floor(b - 2 * u), (float) Math.ceil(dx + 30 * u), (float) Math.ceil(e));
        trail = make((int) trailBox.width(), (int) trailBox.height());
        path.rewind();
        path.moveTo(dx - 5 * u, b - u);
        path.cubicTo(dx - 6 * u, b + H * .035f, dx + 22 * u, b + H * .04f, dx - 34 * u, e);
        path.lineTo(dx - 10 * u, e);
        path.cubicTo(dx + 42 * u, b + H * .042f, dx + 7 * u, b + H * .03f, dx + 5 * u, b - u);
        path.close();
        path.offset(-trailBox.left, -trailBox.top);
        new Canvas(trail).drawPath(path, p);
    }

    /** Hill edge moved down by dy, then solid ground to the given line. */
    void hill(Canvas c, int k, float dy, float until, Paint p) {
        dst.set(0, hillTop[k] + dy, W, hillEnd[k] + dy);
        c.drawBitmap(hills[k], null, dst, p);
        if (until > hillEnd[k] + dy) c.drawRect(0, hillEnd[k] + dy, W, until, p);
    }

    void cloud(Canvas c, int i, float x, float y, float r, Paint p) {
        float s = r / cloudR;
        int l = i % COLS * cellW, t = i / COLS * cellH;
        src.set(l, t, l + cellW, t + cellH);
        float x0 = x - 2.06f * r - 2 * s, y0 = y - 1.52f * r - 2 * s;
        dst.set(x0, y0, x0 + cellW * s, y0 + cellH * s);
        c.drawBitmap(clouds, src, dst, p);
    }

    void glow(Canvas c, float x, float y, float r, Paint p) {
        dst.set(x - r, y - r, x + r, y + r);
        c.drawBitmap(cone, null, dst, p);
    }

    void stretch(Canvas c, Bitmap b, float l, float t, float r, float e, Paint p) {
        dst.set(l, t, r, e);
        c.drawBitmap(b, null, dst, p);
    }

    int bytes() {
        int n = 0;
        for (Bitmap b : list()) if (b != null) n += b.getByteCount();
        return n;
    }

    private Bitmap[] list() {
        return new Bitmap[] {hills[0], hills[1], hills[2], clouds, cone, scrim, topFade, haze, moon, trail, white, shine};
    }

    void release() {
        for (Bitmap b : list()) if (b != null) b.recycle();
        hills[0] = hills[1] = hills[2] = null;
        clouds = cone = scrim = topFade = haze = moon = trail = white = shine = null;
    }
}
