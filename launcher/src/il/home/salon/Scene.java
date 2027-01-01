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
    private static final int WARM = 0xffffcc76, TV_LIGHT = 0xff86b4ff, NIGHT_LIGHT = 0xffffa850;
    private static final float[] ROW = {0, .35f, .7f, 1};

    private final int W, H;
    private final float U, UK; // pixels per cabin unit, and per unit in the ball game
    private final World s;
    private final Masks masks;
    private final Plants plants;
    private final Sprites sprites;
    private final Backdrop backdrop;
    private final Yard[] yards = {new Yard(Yard.MILD), new Yard(Yard.COOL)};
    private final Pets pets = new Pets();
    private boolean ready;

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bolt = new Paint(Paint.ANTI_ALIAS_FLAG), add = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint tint = new Paint(Paint.FILTER_BITMAP_FLAG), sky = new Paint(Paint.DITHER_FLAG), mesh = new Paint();
    private final RectF box = new RectF();
    private final Path path = new Path();

    // sprites are darkened towards a hill colour; one filter per amount of darkening
    private final Paint housePaint = new Paint(Paint.FILTER_BITMAP_FLAG), yardPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint flowerPaint = new Paint(Paint.FILTER_BITMAP_FLAG), wingPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint sillPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private int sillKey = 1, houseKey = 1, yardKey = 1, flowerKey = 1, wingKey = 1;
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
        for (Yard y : yards) y.at(s.t);
        pets.at(s.t);
        filters();
        float fl = flash();
        sky(c, fl);
        clouds(c, fl);
        if (fl > .03f) bolt(c, M.cl(fl * 1.2f));
        hills(c);
        cabin(c);
        family(c);
        pets(c, false);
        people(c, yards[Yard.MILD], s.out);
        people(c, yards[Yard.COOL], s.play);
        pets(c, true);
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
        window(c, 0, glass, L * .9f);
        window(c, 1, glass, L);
        window(c, 2, glass, L * .94f);
        // on a day outdoors, only who is missing from the yard can be seen at a window
        Yard yard = yards[s.play > s.out ? Yard.COOL : Yard.MILD];
        float empty = 1 - M.sm(Math.max(s.out, s.play));
        figure(c, 1, L, .1f, yard, empty, LIVING);
        figure(c, 2, L * .94f, .55f, yard, empty, KITCHEN);
        window(c, 3, glass, L * .8f);
        if (s.tv > .01f || s.nightlight > .01f) evening(c);
        cats(c);
        sprites.draw(c, Sprites.CABIN, housePaint);
        // the door stands open while they are outside
        float open = Math.max(s.out, s.play * Math.max(yards[Yard.COOL].door, pets.door)), w = 12.8f * (1 - .62f * open);
        if (open > .01f) rect(c, -9.4f, -26.4f, 12.8f, 26.4f, house(M.mix(0x4a322c, WARM, L * .55f * open + .1f * open)));
        rect(c, -9.4f, -26.4f, w, 26.4f, house(0x426c68));
        dot(c, -9.4f + w - 2, -13, .9f, house(0xeece78));
        rect(c, 58, -28.5f, 3.2f, 4.4f, M.mix(M.mix(0x5a5046, p[5], .5f * night), WARM, L));
        float glow = L * Math.max(.22f + .78f * night, s.dark);
        if (glow > .03f) {
            for (float[] g : GLOW) {
                add.setColor(M.alpha(0xffa84d, g[3] * glow));
                masks.glow(c, g[0], g[1], g[2], add);
            }
        }
        if (s.tv > .01f) {
            // the screen's light falls out through the living room windows and onto the grass
            float a = s.tv * World.flicker(s.t);
            add.setColor(M.alpha(TV_LIGHT, .34f * a));
            masks.glow(c, -33, -20, 40, add);
            add.setColor(M.alpha(TV_LIGHT, .16f * a));
            masks.glow(c, -64, -24, 24, add);
            add.setColor(M.alpha(0xffa84d, .2f * s.tv));
            masks.glow(c, 27, -18, 22, add);
        }
        if (s.nightlight > .01f) {
            add.setColor(M.alpha(0xffa84d, .12f * s.nightlight));
            masks.glow(c, -36, -18, 26, add);
        }
        c.restore();
    }

    /** With the lamps out: the television in the living room and a bedside lamp next door, later one nightlight. */
    private void evening(Canvas c) {
        float tv = s.tv * World.flicker(s.t);
        pane(c, 0, TV_LIGHT, .3f * tv, -58, -17, 15, .3f * tv);
        pane(c, 1, TV_LIGHT, .42f * tv, -38, -15, 15, .6f * tv);
        pane(c, 1, NIGHT_LIGHT, .1f * s.nightlight, -28, -14, 11, .5f * s.nightlight);
        pane(c, 2, WARM, .2f * s.tv, 27, -16, 12, .75f * s.tv);
    }

    /** One window lit by a source inside the room: an even wash, and a pool of light around the source. */
    private void pane(Canvas c, int i, int k, float wash, float x, float y, float r, float pool) {
        if (wash < .005f) return;
        float[] g = Sprites.GLASS[i];
        c.save();
        c.clipRect(g[0] - .4f, g[1] - .4f, g[0] + g[2] + .4f, g[1] + g[3] + .4f);
        fill.setColor(M.alpha(k, wash));
        c.drawRect(g[0] - .4f, g[1] - .4f, g[0] + g[2] + .4f, g[1] + g[3] + .4f, fill);
        add.setColor(M.alpha(k, pool));
        masks.glow(c, x, y, r, add);
        c.restore();
    }

    private void window(Canvas c, int i, int glass, float light) {
        float[] g = Sprites.GLASS[i];
        float l = M.cl(light), x = g[0], y = g[1], w = g[2], h = g[3];
        rect(c, x - .4f, y - .4f, w + .8f, h + .8f, M.mix(glass, WARM, l));
    }

    private static final int[] LIVING = {Yard.MOTHER, Yard.GRANDMA}, KITCHEN = {Yard.FATHER, Yard.BIG, Yard.SMALL, Yard.TODDLER};

    /** Somebody walking about in a lit room: the first of these who is in, or anybody when the whole family is. */
    private void figure(Canvas c, int i, float light, float phase, Yard yard, float empty, int[] who) {
        float[] g = Sprites.GLASS[i];
        float l = M.cl(light), x = g[0], y = g[1], w = g[2], h = g[3], in = empty;
        int one = who[0];
        for (int p : who) {
            if (yard.indoors(p) <= in) continue;
            in = yard.indoors(p);
            one = p;
        }
        if (l <= .3f || in < .02f) return;
        float X = x - 8 + (float) M.frac(s.t * .035 + phase) * (w + 16) * 2.6f, low = Math.max(0, 1.13f - SIZE[one]) * 9;
        if (X < x - 4 || X > x + w + 4) return; // walked out of view
        int k = M.alpha(0x5c3022, .6f * l * in);
        dot(c, X, y + h * .42f + low, 2.3f, k);
        oval(c, X, y + h + 1 + low, 4, h * .5f, k);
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
        int wood = yard(Sprites.WOOD), rope = yard(0xe2d6be);
        c.save();
        c.scale(U, U);
        c.translate(CX * 1000 / Z, 0);
        yardPaint.setAlpha(255);
        part(c, Sprites.SWING, sx, ground, yardPaint);
        for (int i = 0; i < 2; i++) {
            float hx = sx + (i == 0 ? 2 : 27), a = swing(i), x = hx + M.sin(a) * 24, y = ground - 33 + M.cos(a) * 24;
            seg(c, .6f, rope, hx, ground - 33, x, y);
            c.save();
            c.translate(x, y);
            c.rotate(-a * M.DEG);
            limb(c, 1.6f, wood, -3.4f, 0, 3.4f, 0);
            c.restore();
        }
        limb(c, 1.4f, wood, 113.4f, porch + 7, 113.4f, porch - 27.5f);
        if (!out) {
            c.restore();
            return;
        }
        // washing line
        float y0 = porch - 24; // Yard.LINE_X and LINE are its place along the lawn
        rope = M.alpha(rope, o);
        for (int i = 0; i < 5; i++) seg(c, .6f, rope, 68 + 9 * i, lineY(y0, i * .2f), 77 + 9 * i, lineY(y0, (i + 1) * .2f));
        c.restore();
        laundry(c, y0, o);
    }

    private static float lineY(float y0, float f) {
        return y0 - 2 * f + M.sin(Math.PI * f) * 3.4f;
    }

    private void laundry(Canvas c, float y0, float o) {
        float[] hung = yards[Yard.MILD].hung;
        int key = M.alpha(yardKey, o) ^ yardKey >>> 24;
        for (float q : hung) key = key * 31 + Math.round(q * 255);
        boolean paint = key != laundryKey;
        laundryKey = key;
        for (int i = 0; i < CLOTHS; i++) {
            float[] q = CLOTH[i];
            float x = 68 + 45 * q[0], y = lineY(y0, q[0]), h = q[2], sw = s.bend(CX + x / 1000 + i * .02f) * 13 * hung[i], end = (h - Math.abs(sw) * .2f) * (.25f + .75f * hung[i]);
            int k = yard(CLOTH_C[i]);
            for (int r = 0; r < LAUNDRY_ROWS; r++) {
                float t = Math.min(1, r / 3f), tm = 2 * t * (1 - t);
                // the last row fades over one pixel, to soften the hem
                float yy = y + tm * h * .5f * (.25f + .75f * hung[i]) + t * t * end + (r == 4 ? 1 / U : 0);
                laundry.row(i, r, CX * W + (x + sw * (tm * .3f + t * t)) * U, yy * U, q[1] * .5f * U);
                if (paint) laundry.colour(i, r, k, r == 4 ? 0 : o * M.sm(hung[i] * 4));
            }
        }
        laundry.draw(c, CLOTHS, masks.white, mesh);
    }

    /** The angle of a swing, in radians: pushed when somebody is on it, else left to the wind. */
    private float swing(int seat) {
        Yard y = yards[Yard.MILD];
        int i = y.rider(seat);
        float push = i < 0 ? 0 : y.swinging(i) * M.sm(s.out);
        return M.sin(s.t * 1.75 + seat * .7f) * .5f * push + (1 - push) * s.bend(.5f + (seat == 0 ? 2 : 27) * .004f) * (i < 0 ? .7f : .2f);
    }

    // ---- the people: Yard says who is where, this dresses and moves them

    private static final float[] SIZE = {1, .83f, .63f, 1.27f, 1.19f, 1.13f};
    private static final int[] BLOCK_C = {0xffd8584a, 0xfff0c04c, 0xff4c8fd0, 0xff6cb06a, 0xffe58a3c, 0xffa070c0};
    private static final int[] ICE = {0xffe8503c, 0xffff9a3c, 0xfff06a9c};
    private static final float[] LIE_X = {0, -2.9f, 3, -1.3f, 1.8f, 4.6f}, LIE_Y = {0, 2.4f, 2, 4.2f, 3.9f, 3.4f};

    /** They are a little larger further down the lawn, nearer to us. */
    private static float nearer(float y) {
        return 1 + .12f * (y - Yard.SWING_Y) / 16;
    }

    private void people(Canvas c, Yard y, float weather) {
        float o = M.sm(weather);
        if (o < .02f) return;
        c.save();
        c.translate(CX * W, H * (Land.LEVEL + .024f));
        c.scale(U, U);
        // back to front; the toys lie on their own line of the lawn
        chair(c, y, o);
        boolean toys = false;
        int done = 0;
        for (int n = 0; n < Yard.PEOPLE; n++) {
            int next = -1;
            for (int i = 0; i < Yard.PEOPLE; i++) if ((done & 1 << i) == 0 && (next < 0 || y.y[i] < y.y[next])) next = i;
            done |= 1 << next;
            if (!toys && y.y[next] > Yard.MAT_Y) {
                toys(c, y, o);
                toys = true;
            }
            person(c, y, next, o * y.show[next]);
        }
        if (!toys) toys(c, y, o);
        if (y.ball > .01f) {
            oval(c, y.ballX, 21.6f, 2.7f, .8f, M.alpha(M.mix(s.p[4], 0, .3f), o * y.ball));
            c.save();
            c.translate(y.ballX, 21 - 2.7f - y.ballUp);
            c.rotate(y.ballX * .31f * M.DEG);
            c.scale(1.12f, 1.12f);
            yardPaint.setAlpha(Math.round(o * y.ball * 255));
            sprites.draw(c, Sprites.BALL, yardPaint);
            c.restore();
        }
        c.restore();
    }

    private void person(Canvas c, Yard y, int i, float o) {
        if (o < .01f) return;
        int act = y.act[i], clothes = y.mode * Yard.PEOPLE + i;
        boolean cool = y.mode == Yard.COOL, there = y.age[i] >= 0, walks = !there || act == Yard.TAG, rides = there && act <= Yard.SWING_B;
        if (i == Yard.GRANDMA && there && (act == Yard.PORCH || act == Yard.KNIT)) return; // in a chair
        float settle = there ? M.sm(y.age[i] / .6f) * M.sm(y.left[i] / .4f) : 0;
        float gait = (float) s.t * (i == Yard.TODDLER ? 11 : 8.5f) + i * 2, run = walks && y.show[i] >= 1 ? M.sin(gait) : act == Yard.BALL_LEFT || act == Yard.BALL_RIGHT ? .5f * M.sin(gait) : 0;
        boolean mat = act == Yard.CARS || act == Yard.BLOCKS || act == Yard.TREAT || act == Yard.SNACK || act == Yard.LUNCH;
        float cheer = act == Yard.BLOCKS && there && y.game > Yard.FALL + .3f ? M.sm((y.game - Yard.FALL - .3f) / .3f) * M.sm((Yard.FALL + Yard.CHEER - y.game) / .4f) : 0;
        float sit = mat ? settle * (1 - (i >= Yard.TODDLER ? 0 : cheer)) : 0, kick = i < 2 ? y.kick[i] : 0;
        float up = Math.abs(run) * .8f + cheer * Math.abs(M.sin(s.t * 7 + i)) * 2, size = SIZE[i] * nearer(y.y[i]);
        int sleeve = M.alpha(yard(cool || i >= Yard.FATHER ? M.mix(cool ? Sprites.COAT[i] : Sprites.SHIRT[i], 0x281e32, .12f) : Sprites.SKIN), o), leg = M.alpha(yard(cool || i == Yard.TODDLER || i == Yard.FATHER ? 0xff46506e : Sprites.SKIN), o);
        int shoe = M.alpha(yard(0xff784a34), o), hair = M.alpha(yard(Sprites.HAIR[i]), o);

        c.save();
        c.translate(y.x[i], y.y[i]);
        if (rides) {
            // the seat hangs 24 below the bar, and the bar 33 above the grass
            float a = swing(act) * settle;
            c.translate(M.sin(a) * 24 * settle, (M.cos(a) * 24 - 33) * settle);
            c.rotate(-a * M.DEG);
        } else {
            oval(c, 0, .6f, 5.2f * size, 1.1f * size, M.alpha(M.mix(s.p[4], 0, .3f), o));
        }
        c.scale(size * y.face[i], size);
        float hip = -(rides ? M.lerp(7, 1.9f, settle) : M.lerp(7, 2, sit)) - up, bend = rides ? settle : sit;
        float shin = rides ? M.cos(s.t * 1.75 + act * .7f) * 2.6f * y.swinging(i) : 0;
        for (int e = -1; e <= 1; e += 2) {
            float stride = e * (1.3f + run * 2.2f) + (e > 0 ? kick * 5.2f : 0), kneeX = M.lerp(e * 1.2f, 4.4f, bend), kneeY = M.lerp(hip * .5f, rides ? -1.4f : -3, bend);
            float footX = M.lerp(stride, rides ? 5 + shin : 7.4f + e * .5f, bend), footY = M.lerp(-.6f - (e > 0 ? kick * 2.8f : 0) - Math.max(0, e * run) * 1.2f, rides ? 4.2f : -.8f, bend);
            if (bend < .05f) {
                limb(c, 2.3f, leg, e * 1.2f, hip, footX, footY);
            } else {
                limb(c, 2.3f, leg, e * .8f, hip, kneeX, kneeY);
                limb(c, 2.1f, leg, kneeX, kneeY, footX, footY);
            }
            dot(c, footX + .6f, footY, 1.3f, shoe);
        }

        // where the hands are
        boolean basket = i == Yard.GRANDMA && !there && (act == Yard.HANG || act == Yard.TAKE || y.was[i] == Yard.HANG || y.was[i] == Yard.TAKE);
        float fx = 3 + run * 2.4f, fy = hip - 2.4f, bx = -3 - run * 2.4f, by = hip - 2.4f, bite = 0;
        boolean eats = there && (act == Yard.TREAT || act == Yard.SNACK || act == Yard.LUNCH), carries = y.carrier == i, drives = act == Yard.CARS && there;
        if (rides) {
            fx = M.lerp(fx, 2.4f, settle);
            fy = M.lerp(fy, hip - 8, settle);
            bx = M.lerp(bx, 1.4f, settle);
            by = M.lerp(by, hip - 9, settle);
        } else if (act == Yard.PUSH && there) {
            int rider = y.rider(Yard.SWING_A);
            float push = rider < 0 ? 0 : y.swinging(rider);
            fx = M.lerp(fx, 4.6f + 1.4f * M.cos(s.t * 1.75 - .5), push);
            bx = M.lerp(bx, fx - .6f, push);
            fy = M.lerp(fy, hip - 6, push);
            by = M.lerp(by, hip - 5.4f, push);
        } else if (i == Yard.GRANDMA && there && act != Yard.INSIDE) {
            // down to the basket, then up to the line
            float reach = M.sm(y.age[i] / .8f) * (.72f + .28f * M.sin(s.t * 1.3)) * M.sm(y.left[i] / .5f);
            fx = M.lerp(fx, 3.4f, reach);
            bx = M.lerp(bx, 1.4f, reach);
            fy = M.lerp(fy, hip - 16.5f, reach);
            by = M.lerp(by, hip - 16, reach);
        } else if (basket) {
            fx = 4.6f;
            bx = 3.8f;
            fy = by = hip - 3;
        } else if (act == Yard.WATER && there) {
            fx = M.lerp(fx, 5.2f, settle);
            fy = M.lerp(fy, hip - 3.4f, settle);
        } else if (act == Yard.RAKE && there) {
            float pull = M.sin(s.t * 2.1) * 1.3f;
            fx = M.lerp(fx, 5 + pull, settle);
            fy = M.lerp(fy, hip - 3, settle);
            bx = M.lerp(bx, 2.4f + pull, settle);
            by = M.lerp(by, hip - 6, settle);
        } else if (carries) {
            fx = 5;
            bx = 4;
            fy = by = hip - 5.4f;
        } else if (eats) {
            bite = (float) Math.pow(Math.max(0, M.sin(s.t * 1.1 + i * 2)), 4);
            fx = M.lerp(5, 3.8f, bite);
            fy = hip - M.lerp(4.4f, 8, bite);
        } else if (drives) {
            fx = M.lerp(fx, 6.4f + 2 * M.sin(s.t * 1.6), settle);
            fy = M.lerp(fy, -3.4f, settle);
        } else if (act == Yard.BLOCKS && there) {
            float turn = y.game < 0 || y.game > Yard.FALL ? 0 : handing(y.game, i);
            fx = M.lerp(4.4f, 6.4f, turn);
            fy = hip - M.lerp(1.6f, 5 + Math.min(5, y.game / Yard.EACH), turn);
            bx = M.lerp(1.5f, -4.2f, cheer);
            by = M.lerp(hip - 1, hip - 14, cheer);
            fx = M.lerp(fx, 4.2f, cheer);
            fy = M.lerp(fy, hip - 14, cheer);
        }
        // the big one's ponytail and the small one's plaits swing as they go
        float blow = s.bend(CX) * 5 + run * .8f + up * .5f;
        if (i == Yard.BIG) limb(c, 1.9f, hair, -3, hip - 11.6f, -5 - Math.abs(run) * .6f - blow * .4f, hip - 7);
        if (i == Yard.SMALL) {
            limb(c, 1.5f, hair, -2.9f, hip - 10.4f, -4.4f - blow * .4f, hip - 7.4f);
            limb(c, 1.5f, hair, 1.2f, hip - 9.2f, 1.6f - blow * .2f, hip - 6.8f);
        }
        limb(c, cool ? 2.5f : 1.6f, sleeve, -1.2f, hip - 7, bx, by);
        yardPaint.setAlpha(Math.round(o * 255));
        part(c, Sprites.BODY + clothes, 0, hip, yardPaint);
        if (cool) limb(c, 1.5f, M.alpha(yard(Sprites.SCARF[i]), o), -1.6f, hip - 8.4f, -3 - Math.abs(blow) * 1.2f, hip - 6 + M.sin(s.air * 3 + i) * .6f);
        part(c, Sprites.HEAD + clothes, 0, hip, yardPaint);
        limb(c, cool ? 2.5f : 1.6f, sleeve, 1, hip - 7, fx, fy);
        if (basket) basket(c, 5.2f, hip - 1.4f, act == Yard.HANG || y.was[i] == Yard.TAKE, o);
        else if (act == Yard.HANG || act == Yard.TAKE) basket(c, 6.4f, -.2f, y.hung[3] < .5f, o * M.sm(y.left[i] / .3f));
        if (act == Yard.RAKE && there) rake(c, fx, fy, bx, by, o * settle);
        if (carries && act == Yard.LUNCH) {
            seg(c, .8f, M.alpha(yard(0xffb08a60), o), fx - 3.4f, fy - .6f, fx + 3.6f, fy - .6f);
            for (int k = 0; k < 4; k++) sandwich(c, fx - 2.2f + (k % 3) * 2.2f, fy - 1 - k / 3 * 1.6f, 1, o);
        } else if (carries) {
            for (int k = 0; k < 3; k++) treat(c, cool, k, fx + (k - 1) * 2.2f, fy - 1, 1, o);
        } else if (eats && act == Yard.TREAT && ready(y)) {
            treat(c, cool, i, fx, fy - .6f, 1 - .75f * M.cl(y.age[i] / 24), o * M.sm(y.left[i] / .5f));
        } else if (eats && act == Yard.LUNCH && y.act[Yard.MOTHER] == Yard.LUNCH && y.age[Yard.MOTHER] > 1.5f) {
            sandwich(c, fx, fy - .3f, 1 - .7f * M.cl((y.age[i] - 3) / 20), o * M.sm(y.left[i] / .5f));
        } else if (act == Yard.SNACK) {
            float a = o * (there ? M.sm(y.left[i] / .5f) : 1), px = there ? 3.4f : fx, py = there ? -5.6f : fy - 1;
            rect(c, px - 1.7f, py - 2, 3.4f, 4.4f, M.alpha(yard(0xfff2c230), a));
            rect(c, px - 1.7f, py - .6f, 3.4f, 1.3f, M.alpha(yard(0xffd8483a), a));
        }
        c.restore();
        if (act == Yard.WATER && there) hose(c, y.x[i] - 5.2f * size, y.y[i] + (hip - 3.4f) * size, y.y[i], o * settle);
    }

    private void basket(Canvas c, float x, float y, boolean full, float o) {
        int cane = M.alpha(yard(0xffc09458), o), dark = M.alpha(yard(0xff96703e), o);
        if (full) {
            dot(c, x - 1.3f, y - 3.2f, 1.5f, M.alpha(yard(CLOTH_C[0]), o));
            dot(c, x + 1.3f, y - 3.3f, 1.4f, M.alpha(yard(CLOTH_C[1]), o));
            dot(c, x, y - 3.6f, 1.3f, M.alpha(yard(CLOTH_C[2]), o));
        }
        rect(c, x - 3, y - 3.1f, 6, 3.1f, cane);
        seg(c, .5f, dark, x - 3.2f, y - 3.1f, x + 3.2f, y - 3.1f);
        seg(c, .4f, dark, x - 3, y - 1.5f, x + 3, y - 1.5f);
    }

    private void sandwich(Canvas c, float x, float y, float size, float o) {
        float w = 1.9f * size;
        rect(c, x - w / 2, y - 1.3f, w, .55f, M.alpha(yard(0xffe8c48c), o));
        rect(c, x - w / 2, y - .8f, w, .35f, M.alpha(yard(0xff78b050), o));
        rect(c, x - w / 2, y - .5f, w, .55f, M.alpha(yard(0xffe8c48c), o));
    }

    /** Short pulls through the fallen leaves, towards a small heap. */
    private void rake(Canvas c, float fx, float fy, float bx, float by, float o) {
        int wood = M.alpha(yard(0xffb08a60), o), iron = M.alpha(yard(0xff5a5f6a), o);
        float k = (-.7f - by) / (fy - by), x = bx + (fx - bx) * k;
        seg(c, .8f, wood, bx - (fx - bx) * .5f, by - (fy - by) * .5f, x, -.7f);
        seg(c, .7f, iron, x - .6f, -.9f, x + 1.6f, -.5f);
        for (int i = 0; i < 4; i++) seg(c, .35f, iron, x - .5f + i * .65f, -.8f, x - .7f + i * .65f, .4f);
        for (int i = 0; i < 12; i++) {
            float q = Live.rnd(i + 40), lx = i < 8 ? 6.2f + q * 3.4f : 10 + q * 6, ly = i < 8 ? .6f - (1 - Math.abs(q - .5f) * 2) * 1.8f * Live.rnd(i + 60) : .8f;
            dot(c, lx, ly, .62f, M.alpha(yard(i % 3 == 0 ? 0xffd88a3c : i % 3 == 1 ? 0xffc4583c : 0xffd8b04c), o));
        }
    }

    /** The garden hose comes from the side of the house; the water falls in an arc under the swings and sways a little. */
    private void hose(Canvas c, float x, float y, float ground, float o) {
        path.rewind();
        path.moveTo(-74, -3);
        path.cubicTo(-70, 12, x + 16, ground + 4, x + 8, ground + 1.5f);
        path.quadTo(x + 2, ground - 1, x, y);
        line.setColor(M.alpha(yard(0xff3c9a6c), o));
        line.setStrokeWidth(.9f);
        c.drawPath(path, line);
        seg(c, 1.3f, M.alpha(yard(0xffe0b040), o), x + .4f, y + .1f, x - 1.8f, y - .7f);
        int drop = M.alpha(M.mix(0xffd8f0fa, s.p[4], .15f), .75f * o);
        float reach = 26 + 5 * M.sin(s.t * .7) + s.wind * 2;
        for (int i = 0; i < 34; i++) {
            float f = (float) M.frac(s.t * 1.15 + i / 34.0), spread = (Live.rnd(i) - .5f) * f;
            dot(c, x - 1.8f - f * (reach + spread * 4), y - .7f - 24 * f * (1 - f) + f * f * (ground - y) + spread * 4, .45f + .35f * f, drop);
        }
    }

    /** Grandmother's rocking chair, at the outer corner of the porch and turned towards the children; she has coffee in it, or knits. */
    private void chair(Canvas c, Yard y, float o) {
        int i = Yard.GRANDMA;
        boolean sits = y.age[i] >= 0 && (y.act[i] == Yard.PORCH || y.act[i] == Yard.KNIT), knits = sits && y.act[i] == Yard.KNIT;
        float a = o * (sits ? M.sm(y.age[i] / .4f) * M.sm(y.left[i] / .3f) : 0);
        c.save();
        c.translate(Yard.PORCH_X, Yard.PORCH_Y);
        c.scale(-1, 1);
        c.translate(-45.5f, 0);
        oval(c, 45.5f, .2f, 7.5f, .8f, M.alpha(0xff281e32, .35f * o));
        c.rotate(M.sin(s.t * 1.1) * (sits ? .06f : .012f) * M.DEG, 45, 0);
        yardPaint.setAlpha(Math.round(o * 255));
        sprites.draw(c, Sprites.ROCKER, yardPaint);
        if (sits) {
            yardPaint.setAlpha(Math.round(a * 255));
            sprites.draw(c, Sprites.GRANDMA, yardPaint);
            if (knits) knitting(c, M.cl(y.age[i] / 85), a);
            else coffee(c, a);
        }
        c.restore();
        wool(c, knits, a, o);
    }

    private void coffee(Canvas c, float o) {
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
    }

    private static final int JUMPER = 0xff4fa3a0;

    /** The jumper grows from the needles down over her lap. */
    private void knitting(Canvas c, float done, float o) {
        float tick = M.sin(s.t * 6), x = 50.4f, y = -12.4f, h = 1.6f + 5 * done;
        int sleeve = M.alpha(yard(M.mix(Sprites.SHAWL, 0x3c1e32, .18f)), o), knit = M.alpha(yard(JUMPER), o), edge = M.alpha(yard(M.mix(JUMPER, 0xffffff, .35f)), o), needle = M.alpha(yard(0xfff2e6c8), o);
        rect(c, x - 2.3f, y, 4.6f, h, knit);
        if (done > .45f) { // now it has sleeves
            limb(c, 1.5f, knit, x - 2, y + .9f, x - 3.6f, y + 1 + 2.6f * (done - .45f));
            limb(c, 1.5f, knit, x + 2, y + .9f, x + 3.6f, y + 1 + 2.6f * (done - .45f));
        }
        for (float q = 1.5f; q < h; q += 1.7f) seg(c, .45f, edge, x - 2.3f, y + q, x + 2.3f, y + q);
        seg(c, .45f, needle, x - 3.4f, y - 2.4f + tick * .5f, x + 1.6f, y + .3f);
        seg(c, .45f, needle, x + 3.4f, y - 2.4f - tick * .5f, x - 1.6f, y + .3f);
        limb(c, 2.1f, sleeve, 45.2f, -14, 47, -10.8f);
        limb(c, 2, sleeve, 47, -10.8f, x - 1.9f, y - .8f + tick * .35f);
        dot(c, x - 1.7f, y - .8f + tick * .35f, .8f, M.alpha(yard(Sprites.SKIN), o));
        dot(c, x + 1.7f, y - .8f - tick * .35f, .8f, M.alpha(yard(Sprites.SKIN), o));
    }

    /** The ball of wool lies below the porch, turns as the yarn is used, and now and then the cat has it. */
    private void wool(Canvas c, boolean knits, float a, float o) {
        float play = pose(Pets.CAT, Pets.WOOL), x = Pets.WOOL_X - play * batted() * 7, y = Pets.WOOL_Y, turn = x * .7f + (knits ? (float) s.t * .5f : 0);
        int ball = M.alpha(yard(JUMPER), o), thread = M.alpha(yard(M.mix(JUMPER, 0xffffff, .35f)), o);
        if (knits) {
            path.rewind();
            path.moveTo(Yard.PORCH_X - 7, Yard.PORCH_Y - 12);
            path.quadTo(Yard.PORCH_X - 8, 1, x, y - 1);
            line.setColor(M.alpha(thread, a));
            line.setStrokeWidth(.4f);
            c.drawPath(path, line);
        }
        oval(c, x, y + .2f, 2.1f, .6f, M.alpha(M.mix(s.p[4], 0, .3f), o));
        dot(c, x, y - 1.7f, 1.9f, ball);
        for (int i = 0; i < 3; i++) {
            float q = turn + i * 1.05f;
            seg(c, .35f, thread, x - M.cos(q) * 1.6f, y - 1.7f - M.sin(q) * 1.6f, x + M.cos(q + .5) * 1.6f, y - 1.7f + M.sin(q + .5) * 1.6f);
        }
    }

    /** 0 to 1: a pat sends the ball off, and it rolls back. */
    private float batted() {
        float f = (float) M.frac(s.t / 3.2);
        return f < .15f ? M.sm(f / .15f) : 1 - M.sm((f - .3f) / .6f);
    }

    /** Nobody has a treat before it was brought. */
    private static boolean ready(Yard y) {
        return y.carrier < 0 && y.act[0] == Yard.TREAT && y.act[1] == Yard.TREAT;
    }

    /** An ice lolly on a mild day, a biscuit on a cool one. */
    private void treat(Canvas c, boolean cool, int i, float x, float y, float size, float o) {
        if (cool) {
            dot(c, x, y - .8f, .8f + 1.1f * size, M.alpha(yard(0xffc98a4a), o));
            dot(c, x + .5f, y - 1.2f, .4f, M.alpha(yard(0xff5c3826), o));
        } else {
            seg(c, .7f, M.alpha(yard(0xffe8d2a4), o), x, y + .8f, x, y - 1.4f);
            limb(c, 2, M.alpha(yard(ICE[i]), o), x, y - 1.8f, x, y - 1.8f - 2.8f * size);
        }
    }

    /** 1 while this child is putting a block on the tower; they take turns. */
    private static float handing(float game, int i) {
        int n = (int) (game / Yard.EACH) + 1;
        if (n >= Yard.TOWER || (n & 1) == (i == Yard.TODDLER ? 0 : 1)) return 0;
        float f = game % Yard.EACH / Yard.EACH;
        return M.sm((f - .3f) / .25f) * (1 - M.sm((f - .85f) / .15f));
    }

    private void toys(Canvas c, Yard y, float o) {
        float side = 2.7f, g = y.game;
        for (int i = 0; i < Yard.TOWER; i++) {
            float high = 0, lift = 0, turn = 0;
            if (g >= 0 && g < Yard.FALL) {
                // the first block is the foot of the tower; each next one is carried up in its turn
                float f = i == 0 ? 0 : (g - (i - 1) * Yard.EACH) / Yard.EACH;
                high = M.sm((f - .4f) / .4f);
                lift = M.sin(Math.PI * M.cl((f - .4f) / .4f)) * 2;
            } else if (g >= Yard.FALL) {
                float f = M.cl((g - Yard.FALL) / .75f);
                high = 1 - f * f;
                turn = f * 90 * (i % 2 == 0 ? 1 : -1);
            }
            float sideways = g >= Yard.FALL ? 1 - M.sm((g - Yard.FALL) / .7f) : high;
            float x = Yard.TOWER_X + LIE_X[i] * (1 - sideways) + M.sin(i * 2.4) * .3f * high, ground = Yard.MAT_Y + .8f + LIE_Y[i] * (1 - sideways);
            c.save();
            c.translate(x, ground - side / 2 - i * side * high - lift);
            c.rotate(turn);
            rect(c, -side / 2, -side / 2, side, side, M.alpha(yard(BLOCK_C[i]), o));
            rect(c, -side / 2, side * .25f, side, side * .25f, M.alpha(yard(M.mix(BLOCK_C[i], 0x281e32, .18f)), o));
            c.restore();
        }
        // the toddler pushes it from the right, a sister from the left
        float hand = 0;
        for (int i = 0; i < Yard.KIDS; i++) if (y.act[i] == Yard.CARS && y.age[i] >= 0) hand += (i == Yard.TODDLER ? -1 : 1) * M.sm(y.age[i] / .6f) * M.sm(y.left[i] / .4f);
        car(c, -56 + hand * (.4f + 1.5f * M.sin(s.t * 1.6)), Yard.MAT_Y + 1, 0xffd8483a, o);
        car(c, -61, Yard.MAT_Y + 4.4f, 0xff3f78c0, o);
    }

    // ---- two small dogs, blonde and black, and a ginger cat: Pets says what they are up to

    private static final int GINGER = 0xffeab676, GINGER_DARK = 0xffcc8b48;
    private static final int[] COAT = {0xffe8c98a, 0xff35323c}, EAR = {0xffcfa45e, 0xff211f27}, COLLAR = {0xffd0506a, 0xffe0b040};

    /** Outdoors on the days the family is; the near ones are drawn over the children, the far ones under. */
    private void pets(Canvas c, boolean close) {
        float o = M.sm(Math.max(s.out, s.play)), roofs = close ? 0 : (1 - o) * (1 - wet());
        if (o < .02f && roofs < .02f) return;
        c.save();
        c.translate(CX * W, H * (Land.LEVEL + .024f));
        c.scale(U, U);
        if (roofs > .02f) { // a dry night, or a dry day with nobody out
            c.save();
            c.translate(Pets.ROOF_X, Pets.ROOF_Y);
            c.scale(.84f, .84f);
            curl(c, 1, roofs);
            c.restore();
        }
        if (o > .02f) for (int i = 0; i < Pets.COUNT; i++) {
            float a = o * pets.show[i];
            boolean roof = pets.y[i] < -2;
            if (pets.y[i] > Yard.MAT_Y != close || a < .01f) continue;
            float size = nearer(Math.max(0, pets.y[i])) * (i == Pets.CAT ? .84f : i == Pets.BLACK ? .7f : .88f);
            c.save();
            c.translate(pets.x[i], pets.y[i]);
            if (!roof) oval(c, 0, .4f, 6.4f * size, 1.1f * size, M.alpha(M.mix(s.p[4], 0, .3f), a));
            c.scale(size * pets.face[i], size);
            if (i == Pets.CAT) cat(c, a);
            else dog(c, i, a);
            c.restore();
        }
        c.restore();
    }

    /** How far into lying, sitting or bowing: in gently, and up again before leaving. */
    private float pose(int i, int act) {
        return pets.act[i] != act || pets.age[i] < 0 ? 0 : M.sm(pets.age[i] / .9f) * M.sm(pets.left[i] / .7f);
    }

    private void dog(Canvas c, int i, float o) {
        float lie = pose(i, Pets.SLEEP), sit = pose(i, Pets.SIT), bow = pose(i, Pets.BOW), sniff = pose(i, Pets.SNIFF);
        int coat = M.alpha(yard(COAT[i]), o), ear = M.alpha(yard(EAR[i]), o);
        boolean chase = pets.act[i] == Pets.CHASE && !(pets.age[i] < 0);
        float gait = (float) s.t * (chase ? 15 : 10) + i, go = pets.moves(i) && lie + sit + bow + sniff == 0 ? 1 : 0, hop = go * Math.abs(M.sin(gait * .5)) * (chase ? 1.6f : .4f);
        hop += bow * Math.max(0, M.sin(s.t * 5 + i * 1.5)) * .8f;
        float breath = lie * .22f * M.sin(s.t * 1.5 + i);
        float sy = -5.2f + 3 * lie - 1.2f * sit + 2.6f * bow - hop, hy = -5.2f + 3 * lie + 2.6f * sit - .6f * bow - hop, hx = -3.6f + 1.2f * sit;
        float headX = 6.6f - 1 * sit + .6f * bow - .2f * lie, headY = sy - 3.8f + 3.9f * lie - .6f * sit + sniff * (6 + .5f * M.sin(s.t * 6)) + bow * 1.2f;
        float wag = M.sin(s.t * (bow > 0 ? 17 : 9) + i) * (1 - lie) * (1.5f + bow);
        limb(c, 1.5f, coat, hx - 1.9f, hy - .4f, hx - 4.4f - lie * .8f, hy - 3.4f * (1 - lie) + 1.5f * lie + wag);
        float stand = 1 - lie;
        for (int e = -1; e <= 1; e += 2) {
            float step = go * M.sin(gait + (e > 0 ? 0 : 2.6)) * 2;
            limb(c, 1.5f, coat, hx + e * .7f, hy, hx + e * .7f - step * stand + 1.6f * sit + 2 * lie, -.7f);
            limb(c, 1.5f, coat, 3.4f + e * .7f, sy, 3.4f + e * .7f + step * stand + (2.6f + e * .5f) * bow + 2.8f * lie, -.7f);
        }
        limb(c, 4.5f + breath, coat, hx, hy, 3.4f, sy);
        limb(c, 3, coat, 3.9f, sy - .4f, headX - .6f, headY + .8f);
        limb(c, .8f, M.alpha(yard(COLLAR[i]), o), headX - 2.6f, headY + 1.2f, headX - .9f, headY + 2.5f);
        dot(c, headX, headY, 2.3f, coat);
        limb(c, 1.9f, coat, headX + 1, headY + .6f, headX + 2.3f, headY + .9f);
        dot(c, headX + 3.1f, headY + .5f, .6f, M.alpha(yard(0xff1c1a20), o));
        if (lie < .5f) dot(c, headX + .9f, headY - .5f, .4f, M.alpha(yard(i == Pets.BLACK ? 0xffd8c8a8 : 0xff2a2226), o));
        limb(c, 1.7f, ear, headX - 1, headY - 1, headX - 1.6f - hop * .5f, headY + 1.3f - hop * .6f);
    }

    private float wet() {
        return M.sm(s.rain * 4);
    }

    private void curl(Canvas c, float in, float o) {
        yardPaint.setAlpha(Math.round(o * 255));
        c.save();
        c.scale(1.06f - .06f * in, 1.25f - .25f * in + .03f * M.sin(s.t * 1.6));
        sprites.draw(c, Sprites.CAT_CURL, yardPaint);
        c.restore();
    }

    private void cat(Canvas c, float o) {
        int i = Pets.CAT;
        float lie = pose(i, Pets.SLEEP), sit = Math.max(pose(i, Pets.SIT), pose(i, Pets.WASH)), stalk = pose(i, Pets.STALK), play = pose(i, Pets.WOOL);
        float wash = pose(i, Pets.WASH) * M.sm(M.sin(s.t * .5) * 3);
        yardPaint.setAlpha(Math.round(o * 255));
        int coat = M.alpha(yard(GINGER), o), dark = M.alpha(yard(GINGER_DARK), o), paw = M.alpha(yard(0xfffbf1de), o);
        if (lie > .5f) { // curled up, breathing
            curl(c, M.sm(lie * 2 - 1), o);
            return;
        }
        float look = M.sin(s.t * .6) * .5f;
        if (sit > .5f) {
            float up = 1.2f - .2f * M.sm(sit * 2 - 1), tip = M.sin(s.t * 1.6);
            tail(c, 1.15f, coat, dark, -3, -.8f, -6, -.2f, -7.4f, -1.4f - tip, -7 + tip * .5f, -3.4f - tip);
            c.save();
            c.scale(1, up);
            sprites.draw(c, Sprites.CAT_SIT, yardPaint);
            c.restore();
            if (wash > .02f) limb(c, 1.1f, coat, 1.8f, -4, M.lerp(2, 2.9f, wash), M.lerp(-1, -7 + M.sin(s.t * 7) * .7f, wash));
            c.save();
            c.translate(1.2f + look * .4f, -8.6f * up + wash * .7f);
            c.rotate(wash * 14);
            sprites.draw(c, Sprites.CAT_HEAD, yardPaint);
            c.restore();
            return;
        }
        float leap = stalk > 0 ? M.cl((pets.age[i] - Pets.LEAP) / .6f) : 0, pat = play * M.sm(1 - Math.abs((float) M.frac(s.t / 3.2) - .04f) / .1f);
        float air = M.sin(Math.PI * leap) * 6 + pets.lift;
        boolean flies = air > .1f;
        // low in the grass, a wiggle, then the jump
        float crouch = Math.max(stalk * (leap > 0 ? 1 - M.sm(leap * 4) : 1), play * .6f), ready = Math.max(stalk * (leap > 0 ? 0 : 1) * M.sm((pets.age[i] - Pets.LEAP + 3) / .5f), play * .4f * (1 - pat));
        float go = pets.moves(i) && !flies ? 1 : 0, gait = (float) s.t * 8.5f, drop = 2 * crouch - air + go * Math.abs(M.sin(gait)) * .3f, rump = -ready * Math.abs(M.sin(s.t * 13)) * .5f;
        float sway = M.sin(s.t * 1.9) * .8f;
        if (crouch > .5f || flies) tail(c, 1.15f, coat, dark, -4.4f, -5 + drop, -6.6f, -5 + drop, -8.4f, -4.4f + drop + sway * .4f, -10.4f, -4.8f + drop + sway);
        else tail(c, 1.15f, coat, dark, -4.4f, -5.2f + drop, -7, -6 + drop, -7 + sway * .4f, -9 + drop, -5.6f + sway, -11.4f + drop);
        for (int e = -1; e <= 1; e += 2) {
            float back = go * M.sin(gait + (e > 0 ? 0 : 2.8)) * 2, front = go * M.sin(gait + (e > 0 ? 1.5 : 4.4)) * 2, ground = -.4f - air;
            float hx = -3.4f + e * .5f - back - (flies ? 2.6f : 0), px = 3.2f + e * .5f + front + (flies ? 2.8f : 0), py = ground;
            if (e > 0) {
                px += pat * 3.4f;
                py -= pat * 1.8f;
            }
            limb(c, 1.25f, coat, -3.4f + e * .5f, -4 + drop, hx, ground);
            limb(c, 1.15f, coat, 3.2f + e * .5f, -4.2f + drop, px, py);
            dot(c, hx + .25f, ground, .7f, paw);
            dot(c, px + .25f, py, .7f, paw);
        }
        c.save();
        c.translate(0, drop + rump);
        sprites.draw(c, Sprites.CAT_BODY, yardPaint);
        c.restore();
        c.save();
        c.translate(5.6f, -7.6f + drop + crouch * .8f);
        c.scale(.94f, .94f);
        sprites.draw(c, Sprites.CAT_HEAD, yardPaint);
        c.restore();
    }

    /** A long tail through four points, darker at the tip. */
    private void tail(Canvas c, float w, int coat, int dark, float x0, float y0, float x1, float y1, float x2, float y2, float x3, float y3) {
        float x = x0, y = y0;
        for (int i = 1; i <= 6; i++) {
            float f = i / 6f, m = 1 - f, a = m * m * m, b = 3 * f * m * m, d = 3 * f * f * m, e = f * f * f;
            float nx = a * x0 + b * x1 + d * x2 + e * x3, ny = a * y0 + b * y1 + d * y2 + e * y3;
            limb(c, w, i > 4 ? dark : coat, x, y, nx, ny);
            x = nx;
            y = ny;
        }
    }

    /** Sitting on the sill, behind the bars of the window. In the rain it stays there; on dry nights it sleeps on the roof. */
    private void cats(Canvas c) {
        float outdoors = M.sm(Math.max(s.out, s.play)), wet = wet();
        for (int w = 0; w < 2; w++) {
            float o = pets.sill[w] * Math.max(outdoors, wet);
            // on a day indoors it sits there also while it would have been outside
            if (w == 0) o = Math.max(o, (1 - outdoors) * wet * (1 - Math.max(pets.sill[1], pets.away)));
            if (o < .02f) continue;
            float gloom = .12f + .55f * s.night * (1 - s.light), x = w == 0 ? -37 : 21, y = -13.2f;
            sillKey = tintTowards(sillPaint, 0xff1a1c30, gloom, sillKey);
            sillPaint.setAlpha(Math.round(o * 255));
            int coat = M.alpha(M.mix(GINGER, 0xff1a1c30, gloom), o), dark = M.alpha(M.mix(GINGER_DARK, 0xff1a1c30, gloom), o);
            // it follows something outside with its head, and the tail keeps time
            float look = M.sm(M.sin(s.t * .37) * 2 + .5f) * 2 - 1, tip = M.sm(M.sin(s.t * 1.3));
            c.save();
            c.translate(x, y);
            c.scale(.8f, .8f);
            tail(c, 1.15f, coat, dark, -3, -.8f, -5, -.4f, -5.6f, -1.4f - tip, -5.2f, -3 - tip * 1.4f);
            sprites.draw(c, Sprites.CAT_SIT, sillPaint);
            c.translate(1 + look * .5f, -8.6f);
            c.scale(look < 0 ? -1 : 1, 1);
            sprites.draw(c, Sprites.CAT_HEAD, sillPaint);
            c.restore();
        }
    }

    private void car(Canvas c, float x, float y, int k, float o) {
        int body = M.alpha(yard(k), o), wheel = M.alpha(yard(0xff2c2a34), o);
        rect(c, x - 2.7f, y - 2.3f, 5.4f, 1.6f, body);
        rect(c, x - 1.4f, y - 3.6f, 2.9f, 1.4f, body);
        rect(c, x - .9f, y - 3.2f, 1.9f, .9f, M.alpha(yard(0xffcfe6ee), o));
        dot(c, x - 1.6f, y - .7f, .8f, wheel);
        dot(c, x + 1.6f, y - .7f, .8f, wheel);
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
