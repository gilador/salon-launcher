package il.home.salon;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.graphics.Shader;

/**
 * Draws the living scene back to front. Shapes come from Masks, Sprites and Ribbons; what is left
 * here is positions and colours. Objects are created in the constructor, or when a colour changes.
 */
final class Scene {
    static final float CX = .672f, Z = 1.08f;
    private static final int WARM = 0xffffcc76;
    private static final float[] ROW = {0, .35f, .7f, 1};

    private final int W, H;
    private final float U, UK; // pixels per cabin unit, and per unit in the ball game
    private final World s;
    private final Masks masks;
    private final Plants plants;
    private final Sprites sprites;
    private final Backdrop backdrop;
    private boolean ready;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bolt = new Paint(Paint.ANTI_ALIAS_FLAG), add = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint tint = new Paint(Paint.FILTER_BITMAP_FLAG), sky = new Paint(Paint.DITHER_FLAG), mesh = new Paint();
    private final RectF box = new RectF();
    private final Path path = new Path();

    // sprites are darkened towards a hill colour; one filter per amount of darkening
    private final Paint housePaint = new Paint(Paint.FILTER_BITMAP_FLAG), yardPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint flowerPaint = new Paint(Paint.FILTER_BITMAP_FLAG), wingPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private int houseKey = 1, yardKey = 1, flowerKey = 1, wingKey = 1;
    private float houseMix, yardMix;

    private int sky0, sky1, sky2;

    // ribbons
    private static final int BANDS = 3, CLOTHS = 4, DROPS = 400, CY_ROWS = 12, LAUNDRY_ROWS = 5;
    private final Ribbons[] band = new Ribbons[BANDS];
    private final Ribbons turf, cypress, laundry, drops;
    private int plantKey = 1, turfKey = 1, cypressKey = 1, laundryKey = 1, dropKey = -1;
    private final int turfN;
    private final float[] turfX, turfY, turfQ, turfE;
    private final float[][] turfG;

    // fixed tables
    private final float[] starX = new float[110], starY = new float[110], starR = new float[110], starA = new float[110], starF = new float[110];
    private final float[] cloudZ = new float[World.CLOUDS], cloudP = new float[World.CLOUDS], cloudY = new float[World.CLOUDS], cloudD = new float[World.CLOUDS];
    private final float[] townX = new float[16], townY = new float[16];
    private final float[] dropV = new float[DROPS], dropF = new float[DROPS], dropX = new float[DROPS];
    private final float[] leafF = new float[9], leafV = new float[9], leafY = new float[9];
    private static final float[][] CYPRESS = {{.07f, 1}, {.097f, 1.4f}, {.122f, .85f}, {.44f, .62f}, {.458f, .85f}, {.862f, .62f}, {.945f, 1.15f}};
    private final float[] cyBase = new float[7];
    private static final float[][] SCRUB = {{.158f, .02f}, {.262f, .015f}, {.475f, .013f}, {.52f, .012f}, {.845f, .015f}, {.925f, .02f}};
    private final float[] scrubY = new float[6];
    private final float[] scrubR = new float[30];
    private static final float[][] STONE = {{.288f, .008f}, {.3f, .005f}, {.537f, .006f}, {.955f, .007f}};
    private final float[] stoneY = new float[4];
    private static final float[][] GLOW = {{-64, -24, 26, .22f}, {-33, -20, 44, .34f}, {23, -20, 40, .3f}, {1, -50, 24, .2f}, {59.6f, -26, 28, .32f}};
    private static final float[][] CLOTH = {{.16f, 7, 10}, {.4f, 6, 8}, {.62f, 7, 11}, {.82f, 4.4f, 7}};
    private static final int[] CLOTH_C = {0xffece8de, 0xff6898b0, 0xffde8268, 0xfff0ce78};
    private static final int[] STOPS = {0, 1, 2, 1};
    private final float[] flyR = new float[24], wing = new float[3], flapV = new float[3], fly = new float[2];

    private long boltN = -1;
    private final float[] boltX = new float[10], boltY = new float[10], sideX = new float[8], sideY = new float[8];
    private float flashX;

    Scene(World s, int W, int H) {
        this.s = s;
        this.W = W;
        this.H = H;
        U = W / 1000f * Z;
        UK = U * 1.12f;
        plants = new Plants(W, H);
        for (int i = 0; i < 3; i++) {
            wing[i] = W / 1000f * (3.3f + .9f * M.rnd(i + 8));
            flapV[i] = 6.5f + 2 * M.rnd(i + 3);
            for (int n = 1; n <= 7; n++) flyR[i * 8 + n] = M.rnd(i * 17 + n);
        }
        masks = new Masks(W, H);
        backdrop = new Backdrop(s, masks, W, H);
        sprites = new Sprites(plants, U, UK, wing, W);

        line.setStyle(Paint.Style.STROKE);
        bolt.setStyle(Paint.Style.STROKE);
        bolt.setStrokeJoin(Paint.Join.ROUND);
        add.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));

        for (int b = 0; b < BANDS; b++) band[b] = new Ribbons(bandStart(b + 1) - bandStart(b), ROW.length);
        cypress = new Ribbons(7, CY_ROWS);
        laundry = new Ribbons(CLOTHS, LAUNDRY_ROWS);
        drops = new Ribbons(DROPS, 2);

        // short, uneven turf along the ridge; bare in places
        turfX = new float[150];
        turfY = new float[150];
        turfQ = new float[150];
        turfE = new float[150];
        turfG = new float[150][6];
        int n = 0;
        for (int i = 0; i < 150; i++) {
            float x = M.rnd(i + 1200);
            if (Math.sin(x * 23) + Math.sin(x * 51 + 2) < -.35) continue;
            turfX[n] = x * W;
            turfY[n] = (Land.y(x, Land.NEAR) + .004f) * H;
            turfQ[n] = H * (.006f + .013f * M.rnd(i + 1300));
            turfE[n] = turfQ[n] * .3f * (M.rnd(i) - .5f);
            Plants.windAt(x, turfG[n]);
            n++;
        }
        turfN = n;
        turf = new Ribbons(n, 3);

        for (int i = 0; i < 110; i++) {
            starX[i] = M.rnd(i + 1) * W;
            starY[i] = M.rnd(i + 300) * H * .55f;
            starR[i] = W * (.0006f + .0009f * M.rnd(i + 50));
            starA[i] = .4f + .4f * M.rnd(i + 9);
            starF[i] = .6f + M.rnd(i);
        }
        for (int i = 0; i < World.CLOUDS; i++) {
            cloudZ[i] = .35f + .65f * (i % 5 == 0 ? .95f : M.rnd(i + 20) * .8f);
            cloudP[i] = i * .618f + M.rnd(i + 70) * .12f;
            cloudY[i] = H * (.03f + .39f * (float) M.frac(i * .7549 + .31));
            cloudD[i] = .75f + .4f * M.rnd(i + 5);
        }
        for (int i = 0; i < 16; i++) {
            float x = M.rnd(i + 400) * .9f + .05f;
            townX[i] = x > .52f && x < .83f ? -1 : x * W;
            townY[i] = (Land.y(x, Land.MID) + .012f + .05f * M.rnd(i + 500)) * H;
        }
        for (int i = 0; i < DROPS; i++) {
            dropV[i] = .7f + .5f * M.rnd(i + 5);
            dropF[i] = M.rnd(i + 800);
            dropX[i] = M.rnd(i + 900) * 1.5f - .45f;
        }
        for (int i = 0; i < 9; i++) {
            leafF[i] = M.rnd(i + 610);
            leafV[i] = .035f * (.7f + M.rnd(i + 620));
            leafY[i] = .5f + .22f * M.rnd(i + 630);
        }
        for (int i = 0; i < 7; i++) cyBase[i] = (Land.y(CYPRESS[i][0], Land.NEAR) + .012f) * H;
        for (int i = 0; i < 6; i++) {
            scrubY[i] = (Land.y(SCRUB[i][0], Land.NEAR) + .012f) * H;
            for (int j = 0; j < 5; j++) scrubR[i * 5 + j] = W * SCRUB[i][1] * (.3f + .24f * M.rnd((i + 1) * 9 + j) - .05f * Math.abs(j - 2));
        }
        for (int i = 0; i < 4; i++) stoneY[i] = (Land.y(STONE[i][0], Land.NEAR) + .012f) * H;
    }

    private int bandStart(int b) {
        return b * plants.all.length / BANDS;
    }

    /** The distant place in view, or -1. */
    int showing() {
        return backdrop.showing();
    }

    boolean ready() {
        return ready;
    }

    void build() {
        if (ready) return;
        masks.bake();
        sprites.bake();
        ready = true;
    }

    /** Safe at any time, also after a build that ran out of memory half way. */
    void release() {
        ready = false;
        backdrop.release();
        masks.release();
        sprites.release();
    }

    int bytes() {
        return masks.bytes() + sprites.bytes() + backdrop.bytes();
    }

    void draw(Canvas c) {
        plants.frame(s);
        filters();
        float fl = flash();
        sky(c, fl);
        clouds(c, fl);
        if (fl > .03f) bolt(c, M.cl(fl * 1.2f));
        hills(c);
        cabin(c);
        family(c);
        ballgame(c);
        grandma(c);
        cypresses(c);
        meadow(c);
        butterflies(c);
        rain(c);
        leaves(c);
        // darker behind the clock and along the top, so the text reads
        tint.setColor(0xff080e1e);
        masks.stretch(c, masks.scrim, W * .42f, H * .3f - W * .2604f, W * 1.26f, H * .3f + W * .2604f, tint);
        tint.setColor(M.alpha(0x080e1e, .3f));
        masks.stretch(c, masks.topFade, 0, 0, W, H * .14f, tint);
    }

    // ---- colours

    private static int tintTowards(Paint p, int near, float m, int oldKey) {
        int key = M.alpha(near, m);
        if (key != oldKey) p.setColorFilter(new PorterDuffColorFilter(key, PorterDuff.Mode.SRC_ATOP));
        return key;
    }

    private void filters() {
        float n = s.night, day = 1 - n;
        houseMix = M.cl(.13f + .52f * n + .05f * s.grey * day);
        yardMix = M.cl(.13f + .52f * n + .2f * s.grey * day);
        houseKey = tintTowards(housePaint, s.p[4], houseMix, houseKey);
        yardKey = tintTowards(yardPaint, s.p[4], yardMix, yardKey);
        wingKey = tintTowards(wingPaint, s.p[5], yardMix, wingKey);
        flowerKey = tintTowards(flowerPaint, s.p[5], tone(0), flowerKey);
    }

    private float tone(float m) {
        return M.cl(m + .1f + .62f * s.night + .22f * s.grey * (1 - s.night));
    }

    private int house(int k) {
        return M.mix(k, s.p[4], houseMix);
    }

    private int yard(int k) {
        return M.mix(k, s.p[4], yardMix);
    }

    // ---- sky

    private static float pulse(double x) {
        return x < 0 ? 0 : x < .05 ? (float) (x / .05) : (float) Math.exp(-(x - .05) / .16);
    }

    /** A strike at an irregular moment in each 8s window: a flash, then a fainter echo. */
    private float flash() {
        if (s.storm < .01f) return 0;
        long n = (long) Math.floor(s.t / 8);
        if (n != boltN) {
            boltN = n;
            flashX = M.rnd(n + 3);
            double seed = n * 13;
            float x = (.1f + .46f * flashX) * W;
            for (int i = 0; i < 10; i++) {
                if (i > 0) x += (M.rnd(seed + i) - .47f) * W * .028f;
                boltX[i] = x;
                boltY[i] = H * (.27f + .034f * i);
            }
            branch(0, 3, 1, seed);
            branch(4, 5, -1, seed);
        }
        double st = s.t - World.strike(n);
        return s.storm * Math.max(pulse(st), .55f * pulse(st - .3));
    }

    private void branch(int o, int k, int d, double seed) {
        sideX[o] = boltX[k];
        sideY[o] = boltY[k];
        for (int i = 0; i < 3; i++) {
            sideX[o + i + 1] = sideX[o + i] + d * W * (.008f + .012f * M.rnd(seed + k + i));
            sideY[o + i + 1] = sideY[o + i] + H * .026f;
        }
    }

    private void sky(Canvas c, float fl) {
        int[] p = s.p;
        if (p[0] != sky0 || p[1] != sky1 || p[2] != sky2) {
            sky0 = p[0];
            sky1 = p[1];
            sky2 = p[2];
            sky.setShader(new LinearGradient(0, 0, 0, H * .7f, new int[] {sky0, sky1, sky2}, new float[] {0, .55f, 1}, Shader.TileMode.CLAMP));
        }
        c.drawRect(0, 0, W, masks.hillEnd[Land.MID], sky);

        float sa = s.night * (1 - s.grey * 1.5f);
        if (sa > 0) {
            for (int i = 0; i < 110; i++) {
                float a = sa * (starA[i] + .3f * M.sin(s.t * starF[i] + i));
                if (a < .02f) continue;
                fill.setColor(M.alpha(0xfffaeb, a));
                c.drawCircle(starX[i], starY[i], starR[i], fill);
            }
        }
        float u = (s.sun - World.RISE) / (World.SET - World.RISE), a = M.cl(1 - s.grey * 1.4f);
        if (u > -.08f && u < 1.08f && a > 0) {
            float arc = M.sin(Math.PI * M.cl(u)), low = 1 - arc, r = W * (.024f + .012f * low);
            float x = W * (.62f - .52f * u), y = H * (.6f - .42f * arc + (u < 0 ? -u : u > 1 ? u - 1 : 0) * 1.6f);
            int k = M.mix(0xfffae1, 0xffc478, low);
            // .577 at the centre of the cone is .5 at the rim of the disc, as in the prototype
            tint.setColor(M.alpha(k, .577f * a));
            masks.glow(c, x, y, r * (6 + .5f * M.sin(s.t * .5)), tint);
            fill.setColor(M.alpha(k, a));
            c.drawCircle(x, y, r, fill);
        }
        float n = (s.sun - World.SET + 24) % 24 / (24 - World.SET + World.RISE);
        if (n < 1 && s.night > .2f) {
            float ma = M.cl((s.night - .2f) * 1.6f) * M.cl(1 - s.grey * 1.3f);
            if (ma > 0) {
                float x = W * (.52f - .42f * n), y = H * (.46f - .3f * M.sin(Math.PI * n)), o = masks.moon.getWidth() / 2f;
                tint.setColor(M.alpha(0xf4eed7, ma));
                masks.stretch(c, masks.moon, x - o, y - o, x + o, y + o, tint);
            }
        }
        if (fl > .01f) {
            tint.setColor(M.alpha(0xcdd7f5, .55f * fl));
            masks.glow(c, W * (.1f + .5f * flashX), H * .36f, W * .38f, tint);
        }
    }

    private void clouds(Canvas c, float fl) {
        int lit = M.mix(s.p[1], 0xfffaf5, .62f * (1 - s.night * .84f)), drk = M.mix(s.p[0], 0x343c4a, .6f * (1 - s.night * .6f));
        float many = M.cl((s.clouds - 5) / 15);
        for (int i = 0; i < World.CLOUDS; i++) {
            float on = M.sm(s.cloudAlpha[i]);
            if (on <= 0) continue;
            float z = cloudZ[i], v = (float) M.frac(cloudP[i] + s.drift * .0021 * z) * 1.5f - .25f;
            float edge = M.sm((v + .16f) / .2f) * M.sm((1.16f - v) / .2f), a = on * edge * (.42f + (.08f + .28f * z) * many);
            if (a < .004f) continue;
            float x = v * W + M.sin(s.air * .5 + i * 1.7) * W * .0035f * s.wind;
            float y = cloudY[i] + M.sin(s.air * .8 + i * 2.3) * H * .0032f * s.wind * s.wind;
            int k = M.mix(lit, drk, M.cl(s.dark * cloudD[i]));
            if (fl > 0) k = M.mix(k, 0xd7def5, fl * .3f);
            tint.setColor(M.alpha(k, a));
            masks.cloud(c, i, x, y, W * (.018f + .036f * z) * (1 + .15f * s.dark) * (.88f + .12f * on), tint);
        }
    }

    private void bolt(Canvas c, float a) {
        for (int pass = 0; pass < 3; pass++) {
            float w = W * (pass == 0 ? .011f : pass == 1 ? .005f : .0019f);
            bolt.setColor(M.alpha(0xe2e8ff, a * (pass == 0 ? .1f : pass == 1 ? .22f : .95f)));
            bolt.setStrokeWidth(w);
            trace(c, boltX, boltY, 0, 10);
            bolt.setStrokeWidth(w * .5f);
            trace(c, sideX, sideY, 0, 4);
            trace(c, sideX, sideY, 4, 4);
        }
    }

    private void trace(Canvas c, float[] x, float[] y, int from, int n) {
        path.rewind();
        path.moveTo(x[from], y[from]);
        for (int i = 1; i < n; i++) path.lineTo(x[from + i], y[from + i]);
        c.drawPath(path, bolt);
    }

    // ---- land

    private void hills(Canvas c) {
        float midEnd = masks.hillEnd[Land.MID];
        if (backdrop.bare()) {
            tint.setColor(s.p[3]);
            masks.hill(c, Land.FAR, 0, midEnd, tint);
        }
        backdrop.draw(c);
        if (s.rain > .02f) {
            tint.setColor(M.alpha(s.p[2], .4f * Math.min(1, s.rain * 1.6f)));
            masks.stretch(c, masks.haze, 0, H * .35f, W, H * .7f, tint);
            if (midEnd > H * .7f) c.drawRect(0, H * .7f, W, midEnd, tint);
        }
        tint.setColor(s.p[4]);
        masks.hill(c, Land.MID, 0, masks.hillEnd[Land.NEAR], tint);
        if (s.night > .3f) {
            for (int i = 0; i < 16; i++) {
                if (townX[i] < 0) continue;
                fill.setColor(M.alpha(0xffcd7d, (s.night - .3f) * 2.3f * (.75f + .2f * M.sin(s.t * .6 + i * 2))));
                c.drawCircle(townX[i], townY[i], W * .002f, fill);
            }
        }
    }

    private void cypresses(Canvas c) {
        int k = M.mix(s.p[5], s.p[4], .12f);
        boolean paint = k != cypressKey;
        cypressKey = k;
        for (int i = 0; i < 7; i++) {
            float x = CYPRESS[i][0], q = CYPRESS[i][1] * H * .15f, l = s.bend(x) * q * .75f, X = x * W, b = cyBase[i];
            for (int r = 0; r < CY_ROWS; r++) {
                float t = r / (CY_ROWS - 1f), m = 1 - t, b0 = m * m * m, b1 = 3 * t * m * m, b2 = 3 * t * t * m, b3 = t * t * t;
                float hw = q * (.03f * b0 + .2f * b1 + .13f * b2);
                cypress.row(i, r, X + l * (.05f * b1 + .5f * b2 + b3), b - q * (.25f * b1 + .75f * b2 + b3), hw);
                if (paint) cypress.colour(i, r, k, 1); // solid to the tip
            }
        }
        cypress.draw(c, 7, masks.white, mesh);
        tint.setColor(s.p[5]);
        masks.hill(c, Land.NEAR, 0, H, tint);
    }

    private void meadow(Canvas c) {
        int near = s.p[5];
        float day = 1 - s.night;
        // turf
        int k = M.mix(near, 0x78a564, .06f + .12f * day);
        boolean paint = k != turfKey;
        turfKey = k;
        float hw = W * .00055f;
        for (int i = 0; i < turfN; i++) {
            float q = turfQ[i], l = plants.bend(turfG[i]) * q * 1.6f;
            turf.row(i, 0, turfX[i], turfY[i], hw);
            turf.row(i, 1, turfX[i] + l * .35f + turfE[i] * .25f, turfY[i] - q * .55f, hw);
            turf.row(i, 2, turfX[i] + l + turfE[i], turfY[i] - q, hw);
            if (paint) for (int r = 0; r < 3; r++) turf.colour(i, r, k, Ribbons.cover(hw));
        }
        turf.draw(c, turfN, masks.white, mesh);
        // low scrub and a few stones settle the patches into the hill
        fill.setColor(M.mix(near, 0x568054, .1f + .13f * day));
        for (int i = 0; i < 6; i++) {
            float x = SCRUB[i][0], w = SCRUB[i][1], sway = s.bend(x) * W * .004f;
            for (int j = 0; j < 5; j++) c.drawCircle(x * W + (j - 2) * w * W * .42f + sway * (j % 2), scrubY[i], scrubR[i * 5 + j], fill);
        }
        fill.setColor(M.mix(near, 0x9e9c94, .12f + .4f * day));
        for (int i = 0; i < 4; i++) {
            float x = STONE[i][0] * W, w = STONE[i][1] * W;
            c.save();
            c.rotate(-.15f * M.DEG, x, stoneY[i]);
            box.set(x - w, stoneY[i] - w * .62f, x + w, stoneY[i] + w * .62f);
            c.drawOval(box, fill);
            c.restore();
        }
        // the hill again, a little lower, buries their feet
        tint.setColor(near);
        masks.hill(c, Land.NEAR, H * .013f, masks.hillEnd[Land.NEAR] + H * .05f, tint);

        paint = plantKey != flowerKey;
        plantKey = flowerKey;
        for (int n = 0; n < BANDS; n++) band(c, n, paint);
    }

    /** A third of the plants, by depth: all grass and stems in one mesh, then the flower heads over them. */
    private void band(Canvas c, int n, boolean paint) {
        Ribbons mesh = band[n];
        int from = bandStart(n), to = bandStart(n + 1);
        float stem = W * .0006f;
        for (int i = from; i < to; i++) {
            Plants.Plant f = plants.all[i];
            boolean grass = f.grass();
            float q = f.h, l = f.fan + plants.bend(f.g) * q * 1.35f, al = Math.abs(l) * .22f, w = q * (f.kind == Plants.LEAF ? .13f : .045f);
            int k = 0;
            if (paint) k = M.mix(M.mix(0x3a6c4a, 0x809e58, f.r2 * f.r2), s.p[5], tone(grass ? .38f : .15f));
            for (int r = 0; r < 4; r++) {
                float t = ROW[r], m = 1 - t, tm = 2 * t * m, tt = t * t;
                float x = f.px + l * (tm * (grass ? .3f : .15f) + tt), y = f.base - q * (tm * (grass ? .525f : .6f) + tt) + al * tt;
                float hw = grass ? w * (.5f * m * m + tm) : stem;
                mesh.row(i - from, r, x, y, hw);
                if (paint) mesh.colour(i - from, r, k, Ribbons.cover(hw));
            }
        }
        mesh.draw(c, to - from, masks.white, this.mesh);
        for (int i = from; i < to; i++) {
            Plants.Plant f = plants.all[i];
            if (f.grass()) continue;
            float l = f.fan + plants.bend(f.g) * f.h * 1.35f;
            c.save();
            c.translate(f.px + l, f.base - f.h + Math.abs(l) * .22f);
            c.rotate(((l - f.fan) / f.h * .9f + (f.r1 - .5f) * .7f) * M.DEG);
            sprites.draw(c, Sprites.FLOWER + i, flowerPaint);
            c.restore();
        }
    }

    // ---- live strokes for joints that move; round ends are circles, which the GPU batches well

    private void seg(Canvas c, float w, int k, float x0, float y0, float x1, float y1) {
        line.setColor(k);
        line.setStrokeWidth(w);
        c.drawLine(x0, y0, x1, y1, line);
    }

    private void limb(Canvas c, float w, int k, float x0, float y0, float x1, float y1) {
        seg(c, w, k, x0, y0, x1, y1);
        fill.setColor(k);
        c.drawCircle(x0, y0, w / 2, fill);
        c.drawCircle(x1, y1, w / 2, fill);
    }

    private void dot(Canvas c, float x, float y, float r, int k) {
        fill.setColor(k);
        c.drawCircle(x, y, r, fill);
    }

    private void oval(Canvas c, float x, float y, float rx, float ry, int k) {
        fill.setColor(k);
        box.set(x - rx, y - ry, x + rx, y + ry);
        c.drawOval(box, fill);
    }

    private void rect(Canvas c, float x, float y, float w, float h, int k) {
        fill.setColor(k);
        c.drawRect(x, y, x + w, y + h, fill);
    }

    private void part(Canvas c, int id, float x, float y, Paint p) {
        c.save();
        c.translate(x, y);
        sprites.draw(c, id, p);
        c.restore();
    }

    // ---- the cabin

    private void cabin(Canvas c) {
        int[] p = s.p;
        float night = s.night, L = s.light;
        tint.setColor(M.mix(p[4], 0xceb68c, .12f + .3f * (1 - night)));
        RectF tb = masks.trailBox;
        masks.stretch(c, masks.trail, tb.left, tb.top, tb.right, tb.bottom, tint);
        c.save();
        c.translate(CX * W, H * (Land.LEVEL + .024f));
        c.scale(U, U);
        oval(c, -3, 0, 82, 3.6f, M.mix(p[4], 0, .32f));
        if (s.smoke > .02f) smoke(c);
        // lit glass and passing figures sit behind the house, showing through the holes baked in it
        int glass = M.mix(M.mix(0x7496a8, p[5], .15f + .5f * night), 0x222634, .25f);
        window(c, 0, glass, L * .9f, 0);
        window(c, 1, glass, L, .1f);
        window(c, 2, glass, L * .94f, .55f);
        window(c, 3, glass, L * (s.late ? 2.4f : .8f), 0);
        sprites.draw(c, Sprites.CABIN, housePaint);
        // the door stands open while they are outside
        float w = 12.8f * (1 - .62f * s.out);
        if (s.out > .01f) rect(c, -9.4f, -26.4f, 12.8f, 26.4f, house(M.mix(0x4a322c, WARM, L * .55f * s.out + .1f * s.out)));
        rect(c, -9.4f, -26.4f, w, 26.4f, house(0x426c68));
        dot(c, -9.4f + w - 2, -13, .9f, house(0xeece78));
        rect(c, 58, -28.5f, 3.2f, 4.4f, M.mix(M.mix(0x5a5046, p[5], .5f * night), WARM, L));
        float glow = L * Math.max(.22f + .78f * night, s.dark) * (1 - (s.late ? .3f : 0));
        if (glow > .03f) {
            for (float[] g : GLOW) {
                add.setColor(M.alpha(0xffa84d, g[3] * glow));
                masks.glow(c, g[0], g[1], g[2], add);
            }
        }
        c.restore();
    }

    private void window(Canvas c, int i, int glass, float light, float who) {
        float[] g = Sprites.GLASS[i];
        float l = M.cl(light), x = g[0], y = g[1], w = g[2], h = g[3];
        rect(c, x - .4f, y - .4f, w + .8f, h + .8f, M.mix(glass, WARM, l));
        if (who == 0 || l <= .3f || s.late) return;
        float X = x - 8 + (float) M.frac(s.t * .035 + who) * (w + 16) * 2.6f;
        if (X < x - 4 || X > x + w + 4) return; // walked out of view
        int k = M.alpha(0x5c3022, .6f * l);
        dot(c, X, y + h * .42f, 2.3f, k);
        oval(c, X, y + h + 1, 4, h * .5f, k);
    }

    /** Leans and thins with the wind. */
    private void smoke(Canvas c) {
        int k = M.mix(M.mix(0xeeeef2, s.p[1], .25f + .45f * s.night), 0x969ba5, s.dark * .3f);
        for (int i = 0; i < 14; i++) {
            float f = (float) M.frac(s.t * .085 + i / 14.0);
            float x = -29 + (float) Math.pow(f, 1.25) * (6 + s.wind * 32) + M.sin(s.t * .7 + f * 7) * 3.5f * f;
            float y = -79 - f * 78 / (1 + s.wind * .38f);
            float a = s.smoke * .42f * (float) Math.pow(Math.max(0, M.sin(Math.PI * Math.min(1, f * .93f + .07f))), .8);
            dot(c, x, y, 2.6f + f * 10, M.alpha(k, a));
        }
    }

    // ---- the family, only on mild dry days; the swing and the line's pole always stand

    private void family(Canvas c) {
        float o = M.sm(s.out), porch = H * (Land.LEVEL + .024f) / U - 5, ground = H * (Land.LEVEL + .031f) / U, sx = -131;
        boolean out = o >= .02f;
        int wood = yard(Sprites.WOOD), rope = yard(0xe2d6be), skin = yard(Sprites.SKIN);
        c.save();
        c.scale(U, U);
        c.translate(CX * 1000 / Z, 0);
        yardPaint.setAlpha(255);
        part(c, Sprites.SWING, sx, ground, yardPaint);
        int pa = Math.round(o * 255);
        for (int i = 0; i < 2; i++) {
            float ox = i == 0 ? 2 : 27, ph = i == 0 ? 0 : .7f, v = M.cos(s.t * 1.75 + ph);
            float a = M.sin(s.t * 1.75 + ph) * .5f * o + (1 - o) * s.bend(.5f + ox * .004f) * .7f;
            float hx = sx + ox, x = hx + M.sin(a) * 24, y = ground - 33 + M.cos(a) * 24;
            seg(c, .6f, rope, hx, ground - 33, x, y);
            c.save();
            c.translate(x, y);
            c.rotate(-a * M.DEG);
            limb(c, 1.6f, wood, -3.4f, 0, 3.4f, 0);
            if (out) {
                limb(c, 2.2f, M.alpha(yard(0x3a5480), o), 4.4f, -1, 5.2f + v * 2.6f, 4);
                if (i == 1) limb(c, 1.8f, M.alpha(yard(Sprites.HAIR[1]), o), -2.4f, -12, -3.6f - v * 1.4f, -7.6f);
                yardPaint.setAlpha(pa);
                sprites.draw(c, Sprites.KID1 + i, yardPaint);
            }
            c.restore();
        }
        limb(c, 1.4f, wood, 113.4f, porch + 7, 113.4f, porch - 27.5f);
        if (!out) {
            c.restore();
            return;
        }
        skin = M.alpha(skin, o);
        // parent, pushing
        float px = sx - 20, lean = Math.max(0, M.cos(s.t * 1.75 - .5)) * 1.6f;
        part(c, Sprites.PARENT_LEGS, px, ground, yardPaint);
        limb(c, 5.4f, M.alpha(yard(0xc45c50), o), px + .2f, ground - 11.5f, px + lean * .6f, ground - 19);
        limb(c, 1.8f, skin, px + lean * .6f + 1, ground - 19, px + 6 + lean * 2, ground - 16.5f);
        part(c, Sprites.PARENT_HEAD, px + lean * .8f, ground, yardPaint);
        // on the porch with a warm cup
        part(c, Sprites.PORCH, 0, porch, yardPaint);
        float sip = (float) Math.pow(Math.max(0, M.sin(s.t * .45)), 12) * 4;
        int sleeve = M.alpha(yard(0x688c78), o);
        limb(c, 1.6f, sleeve, 45, porch - 14, 48.6f, porch - 11.4f);
        limb(c, 1.6f, sleeve, 48.6f, porch - 11.4f, 49.6f - sip * .5f, porch - 13 - sip);
        dot(c, 50 - sip * .5f, porch - 14 - sip, 1.2f, M.alpha(yard(0xf0ece2), o));
        // dog
        limb(c, 1.4f, M.alpha(yard(0xbc8652), o), -61, ground + .8f - 5, -57.6f, ground + .8f - 9.6f + M.sin(s.t * 8) * 1.5f);
        part(c, Sprites.DOG, -66, ground + .8f, yardPaint);
        // washing line
        float y0 = porch - 24;
        rope = M.alpha(rope, o);
        for (int i = 0; i < 5; i++) seg(c, .6f, rope, 68 + 9 * i, lineY(y0, i * .2f), 77 + 9 * i, lineY(y0, (i + 1) * .2f));
        c.restore();
        laundry(c, y0, o);
    }

    private static float lineY(float y0, float f) {
        return y0 - 2 * f + M.sin(Math.PI * f) * 3.4f;
    }

    private void laundry(Canvas c, float y0, float o) {
        int key = M.alpha(yardKey, o) ^ yardKey >>> 24;
        boolean paint = key != laundryKey;
        laundryKey = key;
        for (int i = 0; i < CLOTHS; i++) {
            float[] q = CLOTH[i];
            float x = 68 + 45 * q[0], y = lineY(y0, q[0]), h = q[2], sw = s.bend(CX + x / 1000 + i * .02f) * 13, end = h - Math.abs(sw) * .2f;
            int k = yard(CLOTH_C[i]);
            for (int r = 0; r < LAUNDRY_ROWS; r++) {
                float t = Math.min(1, r / 3f), tm = 2 * t * (1 - t);
                // the last row fades over one pixel, to soften the hem
                float yy = y + tm * h * .5f + t * t * end + (r == 4 ? 1 / U : 0);
                laundry.row(i, r, CX * W + (x + sw * (tm * .3f + t * t)) * U, yy * U, q[1] * .5f * U);
                if (paint) laundry.colour(i, r, k, r == 4 ? 0 : o);
            }
        }
        laundry.draw(c, CLOTHS, masks.white, mesh);
    }

    // ---- cool but dry: the children are out in coats, passing a ball

    private static float ax(long m) {
        return -88 + M.sin(m * 1.7) * 4;
    }

    private static float bx(long m) {
        return -34 + M.sin(m * 2.3 + 1) * 5;
    }

    private static float near(float x) {
        return M.sm(1 - Math.min(Math.abs(x), 1) / .28f);
    }

    private void ballgame(Canvas c) {
        float o = M.sm(s.play);
        if (o < .02f) return;
        float g = H * (Land.LEVEL + .062f) / UK;
        c.save();
        c.scale(UK, UK);
        c.translate(CX * 1000 / (Z * 1.12f), 0);
        yardPaint.setAlpha(Math.round(o * 255));
        // one pass takes 1.9s; every third one is lobbed
        double q = s.t / 1.9;
        long n = (long) Math.floor(q);
        float f = (float) (q - n), m = M.sm(f);
        boolean right = n % 2 == 0;
        int dir = right ? 1 : -1;
        float from = right ? ax(n) : bx(n), to = right ? bx(n + 1) : ax(n + 1), e = 1 - (float) Math.pow(1 - f, 1.5);
        float ball = from + (to - from) * e + dir * 4 * (1 - 2 * e);
        float hop = n % 3 == 0 ? M.sin(Math.PI * f) * 17 : Math.abs(M.sin(Math.PI * 2 * f)) * 3.2f * (1 - f * .5f);
        kid(c, 0, M.lerp(ax(n), ax(n + 1), m), g, near(right ? f : 1 - f), o);
        kid(c, 1, M.lerp(bx(n), bx(n + 1), m), g, near(right ? 1 - f : f), o);
        oval(c, ball, g + .6f, 2.4f, .7f, M.alpha(M.mix(s.p[4], 0, .3f), o));
        c.save();
        c.translate(ball, g - 2.4f - hop);
        c.rotate(ball * .35f * M.DEG);
        sprites.draw(c, Sprites.BALL, yardPaint);
        c.restore();
        c.restore();
    }

    private void kid(Canvas c, int i, float x, float g, float kick, float o) {
        int face = i == 0 ? 1 : -1, k = i + 1, coat = Sprites.COAT[i];
        float run = (1 - kick) * M.sin(s.t * 8 + k * 2), y = g - Math.abs(run) * .8f, l = s.bend(CX) * 9;
        int leg = M.alpha(yard(0x3e4660), o), shoe = M.alpha(yard(0x784a34), o);
        oval(c, x, g + .6f, 5.4f, 1.1f, M.alpha(M.mix(s.p[4], 0, .3f), o));
        limb(c, 2.5f, leg, x - 1.2f, y - 7, x - 1.6f - run * 2, g - .4f);
        limb(c, 2.5f, leg, x + 1.2f, y - 7, x + 1.4f + run * 2 + face * kick * 5.4f, g - .4f - kick * 2.6f);
        dot(c, x - 1.2f - run * 2 + face * .7f, g - .6f, 1.4f, shoe);
        dot(c, x + 1.8f + run * 2 + face * kick * 5.8f, g - .6f - kick * 2.8f, 1.4f, shoe);
        limb(c, 2.7f, M.alpha(yard(coat), o), x - face * 1.6f, y - 13.4f, x - face * (4.6f + kick * 1.4f), y - 9.6f - kick * 2);
        part(c, Sprites.COAT1 + i * 2, x, y, yardPaint);
        limb(c, 2.7f, M.alpha(yard(M.mix(coat, 0x281e32, .12f)), o), x + face * 1.4f, y - 13.4f, x + face * (4.8f + run * .6f), y - 10.4f - kick * 2.4f);
        limb(c, 1.6f, M.alpha(yard(Sprites.SCARF[i]), o), x - 1.6f, y - 15.4f, x - 1.6f + l * 2.6f, y - 13.6f + M.sin(s.air * 3 + k) * .7f);
        part(c, Sprites.HEAD1 + i * 2, x, y, yardPaint);
    }

    /** She keeps an eye on them from the porch, with a steaming mug. */
    private void grandma(Canvas c) {
        float o = M.sm(s.play);
        if (o < .02f) return;
        c.save();
        c.translate(CX * W, H * (Land.LEVEL + .024f) - 5 * U);
        c.scale(U, U);
        c.rotate(M.sin(s.t * 1.1) * .045f * M.DEG, 45, 0);
        yardPaint.setAlpha(Math.round(o * 255));
        sprites.draw(c, Sprites.GRANDMA, yardPaint);
        float sip = (float) Math.pow(Math.max(0, M.sin(s.t * .5)), 10), mx = 50.2f - sip * 2.2f, my = -11.6f - sip * 4.4f;
        int sleeve = M.alpha(yard(M.mix(Sprites.SHAWL, 0x3c1e32, .18f)), o);
        limb(c, 2.1f, sleeve, 45.2f, -14, 48, -10.6f);
        limb(c, 2.1f, sleeve, 48, -10.6f, mx - 1, my + .4f);
        part(c, Sprites.MUG, mx, my, yardPaint);
        for (int i = 0; i < 4; i++) {
            float f = (float) M.frac(s.t * .32 + i / 4.0);
            oval(c, mx + .3f + M.sin(s.t * 1.4 + f * 5) * 1.1f * f + s.wind * f * 1.6f, my - 2.2f - f * 8, .6f + f * 1.2f, 1 + f * 1.5f,
                    M.alpha(0xfafafc, o * .42f * M.sin(Math.PI * f) * (1 - .4f * s.night)));
        }
        c.restore();
    }

    // ---- clear mild days only: two stay with a flower patch, one wanders between patches

    private void flyAt(int i, double t) {
        float x, lift = 0;
        if (i < 2) {
            x = Plants.PATCH_X[i == 0 ? 0 : 2];
        } else {
            double q = t / 11 + i * .5;
            long n = (long) Math.floor(q);
            float f = M.sm((float) (q - n - .45) / .55f), a = Plants.PATCH_X[STOPS[(int) (n & 3)]], b = Plants.PATCH_X[STOPS[(int) (n + 1 & 3)]];
            x = a + (b - a) * f;
            lift = M.sin(Math.PI * f) * .05f;
        }
        int r = i * 8;
        x += .026f * M.sin(t * (.42 + .2 * flyR[r + 1]) + flyR[r + 2] * 6) + .011f * M.sin(t * (1.3 + .5 * flyR[r + 3]) + flyR[r + 4] * 6);
        fly[0] = x * W;
        fly[1] = H * (Land.y(M.cl(x), Land.NEAR) - (.066f + lift + .022f * M.sin(t * (.7 + .3 * flyR[r + 5]) + flyR[r + 6] * 6) + .009f * M.sin(t * (2.6 + flyR[r + 7]))));
    }

    private void butterflies(Canvas c) {
        float o = M.sm(s.flies);
        if (o < .02f) return;
        wingPaint.setAlpha(Math.round(o * 255));
        int body = M.alpha(M.mix(0x3e2e2c, s.p[5], yardMix), o);
        for (int i = 0; i < 3; i++) {
            flyAt(i, s.t + .12);
            float ahead = fly[0];
            flyAt(i, s.t);
            float g = wing[i], flap = .22f + .78f * Math.abs(M.sin(s.t * flapV[i] + i)), turn = (ahead - fly[0]) * 90 / W;
            c.save();
            c.translate(fly[0], fly[1] - (1 - o) * H * .12f);
            c.rotate((Math.max(-.6f, Math.min(.6f, turn)) + .1f) * M.DEG);
            for (int e = -1; e <= 1; e += 2) {
                c.save();
                c.scale(e * flap, 1);
                sprites.draw(c, Sprites.WING + i, wingPaint);
                c.restore();
            }
            limb(c, g * .24f, body, 0, -g * .55f, 0, g * .6f);
            c.restore();
        }
    }

    // ---- weather in front

    private void rain(Canvas c) {
        if (s.rain <= .02f) return;
        int n = Math.min(DROPS, Math.round(70 + 330 * s.rain));
        float slant = .05f + .13f * s.wind * (.8f + .15f * M.sin(s.air * .4)), slope = slant * 1.78f;
        float hw = W * (.00045f + .0002f * s.rain) * (float) Math.sqrt(1 + slope * slope), len = H * (.022f + .025f * s.storm);
        int k = M.alpha(0xd7e4f0, .2f + .12f * s.rain - .08f * s.night);
        if (k != dropKey) {
            dropKey = k;
            for (int i = 0; i < DROPS; i++) {
                drops.colour(i, 0, k, (k >>> 24) / 255f);
                drops.colour(i, 1, k, (k >>> 24) / 255f);
            }
        }
        for (int i = 0; i < n; i++) {
            float v = dropV[i], f = (float) ((dropF[i] + s.fall * v) % 1.1) - .05f, l = len * v, x = (dropX[i] + f * slant) * W, y = f * H;
            drops.row(i, 0, x, y, hw);
            drops.row(i, 1, x + l * slope, y + l, hw);
        }
        drops.draw(c, n, masks.white, mesh);
    }

    private void leaves(Canvas c) {
        if (s.storm <= .05f) return;
        int k = M.alpha(M.mix(s.p[5], 0x968250, .35f), s.storm * .8f);
        for (int i = 0; i < 9; i++) {
            float x = (float) ((leafF[i] + s.drift * leafV[i]) % 1.2) * W - .1f * W, y = H * (leafY[i] + .04f * M.sin(s.air * 2 + i * 3));
            c.save();
            c.translate(x, y);
            c.rotate((float) ((s.air * 2.2 + i) % (2 * Math.PI)) * M.DEG);
            oval(c, 0, 0, W * .0036f, W * .0015f, k);
            c.restore();
        }
    }
}
