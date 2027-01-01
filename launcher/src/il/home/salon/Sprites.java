package il.home.salon;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;

/**
 * One ARGB atlas with every still part: the house, the people, the flower heads, the butterfly wings.
 *
 * Everything is baked in its daylight colours, once. The prototype darkens each colour with
 * mix(colour, hill, m), which is exactly what a SRC_ATOP colour filter does, so hour and weather
 * change only the filter and the atlas is never redrawn.
 */
final class Sprites {
    static final int CABIN = 0, SWING = 1, CHAIR = 2, ROCKER = 3, CAT_HEAD = 4, BALL = 5, GRANDMA = 6, MUG = 7,
            CAT_SIT = 8, CAT_BODY = 9, CAT_CURL = 10, BODY = 11, HEAD = BODY + 2 * Yard.PEOPLE, WING = HEAD + 2 * Yard.PEOPLE, FLOWER = WING + 3; // a body and a head for everybody, in light clothes and then in coats
    static final int WOOD = 0xff80583c, SKIN = 0xffdeaa86;
    /** In Yard's order: the sisters, the toddler, father, mother, grandmother. */
    static final int SHAWL = 0xffb25468, WOOL = 0xff5c7a96, CREAM = 0xfff4eee0;
    static final int[] SHIRT = {0xfff0ba46, 0xffe26e8c, 0xff3f86cf, 0xffc45c50, 0xff8f6ab4, SHAWL}, HAIR = {0xff683e2a, 0xff965c30, 0xffa98058, 0xff462c24, 0xff54342a, 0xffe4e2de};
    static final int[] COAT = {0xffd64e3e, 0xff3e8096, 0xffe9b23c, 0xff44587e, 0xff9a4f74, SHAWL}, HAT = {0xff466e96, 0xffde7860, 0, 0xff6a5a4c}, SCARF = {0xfff4ce68, 0xffec96a0, 0xff6fb0c4, 0xffd8a050, 0xfff0dcc0, WOOL};
    private static final int GINGER = 0xffeab676, STRIPE = 0xffcc8b48, BELLY = 0xfffbf1de;
    static final int[] WINGS = {0xfff09234, 0xff96beec, 0xfffaecaa};
    /** Window glass, left as holes in the baked house: x, y, w, h. The first one covers the skewed side window. */
    static final float[][] GLASS = {{-69, -31.2f, 11, 14.9f}, {-42, -27, 17, 14}, {16, -27, 14, 14}, {-3.4f, -54, 8.8f, 8.5f}};

    private final int n;
    private final float[] l, t, w, h, scale;
    private final Rect[] src;
    private final Plants plants;
    private final float[] wing;
    private final int atlasW;
    private int atlasH;
    private Bitmap atlas;

    private final RectF box = new RectF();
    private Canvas c;
    private Paint fill, stroke;
    private Path path;

    /** u: pixels per cabin unit, uk: pixels per unit in the ball game, wing: butterfly sizes in pixels. */
    Sprites(Plants plants, float u, float uk, float[] wing, int screenW) {
        this.plants = plants;
        this.wing = wing;
        n = FLOWER + plants.all.length;
        l = new float[n];
        t = new float[n];
        w = new float[n];
        h = new float[n];
        scale = new float[n];
        src = new Rect[n];
        atlasW = Math.max(512, (int) (512L * screenW / 1920));
        add(CABIN, -83, -83, 76, 4, u);
        add(SWING, -16, -35, 47, 1.5f, u);
        add(CHAIR, 39, -15, 52, 2, u);
        add(ROCKER, 37, -17, 55, 2, u);
        add(CAT_HEAD, -4, -5, 4.5f, 3, uk);
        add(CAT_SIT, -6, -9, 4, 1, uk);
        add(CAT_BODY, -6, -8, 6, -2, uk);
        add(CAT_CURL, -7, -6, 7, 1, uk);
        for (int i = 0; i < 2 * Yard.PEOPLE; i++) {
            float fine = i % Yard.PEOPLE < Yard.KIDS ? uk : uk * 1.25f;
            add(BODY + i, -6, -10, 6, 4, fine);
            add(HEAD + i, -5, -18, 5, -7, fine);
        }
        add(BALL, -3, -3, 3, 3, uk);
        add(GRANDMA, 37, -26, 55, 2, u);
        add(MUG, -2, -2.5f, 4, 2.5f, u);
        for (int i = 0; i < 3; i++) {
            float g = wing[i];
            add(WING + i, -.25f * g, -1.25f * g, 1.7f * g, 1.05f * g, 1);
        }
        for (int i = 0; i < plants.all.length; i++) {
            Plants.Plant f = plants.all[i];
            float r = f.head;
            if (f.kind == Plants.LUPIN) add(FLOWER + i, -1.15f * r, -3.2f * r, 1.15f * r, 2.3f * r, 1);
            else if (!f.grass()) add(FLOWER + i, -1.4f * r, -1.4f * r, 1.4f * r, 1.4f * r, 1);
        }
        pack();
    }

    private void add(int id, float x0, float y0, float x1, float y1, float s) {
        scale[id] = s;
        l[id] = x0 - 1 / s;
        t[id] = y0 - 1 / s;
        src[id] = new Rect(0, 0, (int) Math.ceil((x1 - x0) * s) + 2, (int) Math.ceil((y1 - y0) * s) + 2);
        w[id] = src[id].width() / s;
        h[id] = src[id].height() / s;
    }

    /** Shelf packing, tallest first. */
    private void pack() {
        boolean[] done = new boolean[n];
        int x = 0, y = 0, shelf = 0;
        while (true) {
            int best = -1;
            for (int i = 0; i < n; i++) {
                if (src[i] != null && !done[i] && (best < 0 || src[i].height() > src[best].height())) best = i;
            }
            if (best < 0) break;
            done[best] = true;
            Rect r = src[best];
            if (x + r.width() > atlasW) {
                x = 0;
                y += shelf + 1;
                shelf = 0;
            }
            shelf = Math.max(shelf, r.height());
            r.offsetTo(x, y);
            x += r.width() + 1;
        }
        atlasH = y + shelf;
    }

    int bytes() {
        return atlas == null ? 0 : atlas.getByteCount();
    }

    void draw(Canvas canvas, int id, Paint paint) {
        box.set(l[id], t[id], l[id] + w[id], t[id] + h[id]);
        canvas.drawBitmap(atlas, src[id], box, paint);
    }

    void release() {
        if (atlas != null) atlas.recycle();
        atlas = null;
    }

    void bake() {
        atlas = Bitmap.createBitmap(atlasW, atlasH, Bitmap.Config.ARGB_8888);
        c = new Canvas(atlas);
        fill = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeCap(Paint.Cap.ROUND);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        path = new Path();
        for (int i = 0; i < n; i++) {
            if (src[i] == null) continue;
            c.save();
            c.clipRect(src[i]);
            c.translate(src[i].left, src[i].top);
            c.scale(scale[i], scale[i]);
            c.translate(-l[i], -t[i]);
            if (i >= FLOWER) flower(plants.all[i - FLOWER]);
            else if (i >= WING) wing(i - WING);
            else if (i >= HEAD) head((i - HEAD) % Yard.PEOPLE, i >= HEAD + Yard.PEOPLE);
            else if (i >= BODY) body((i - BODY) % Yard.PEOPLE, i >= BODY + Yard.PEOPLE);
            else paint(i);
            c.restore();
        }
        c = null;
        fill = stroke = null;
        path = null;
    }

    // ---- small drawing vocabulary, used only while baking

    private void rect(float x, float y, float rw, float rh, int k) {
        fill.setColor(k);
        c.drawRect(x, y, x + rw, y + rh, fill);
    }

    private void dot(float x, float y, float r, int k) {
        fill.setColor(k);
        c.drawCircle(x, y, r, fill);
    }

    private void oval(float x, float y, float rx, float ry, float rot, int k) {
        fill.setColor(k);
        c.save();
        c.translate(x, y);
        c.rotate(rot * M.DEG);
        box.set(-rx, -ry, rx, ry);
        c.drawOval(box, fill);
        c.restore();
    }

    /** Filled arc closed by its chord, or a stroked arc; angles in radians as in the prototype. */
    private void arc(float x, float y, float r, float a, float b, int k, float width) {
        Paint p = width > 0 ? stroke : fill;
        p.setColor(k);
        if (width > 0) p.setStrokeWidth(width);
        box.set(x - r, y - r, x + r, y + r);
        c.drawArc(box, a * M.DEG, (b - a) * M.DEG, false, p);
    }

    private void line(float width, int k, float... q) {
        path.rewind();
        path.moveTo(q[0], q[1]);
        for (int i = 2; i < q.length; i += 2) path.lineTo(q[i], q[i + 1]);
        stroke.setColor(k);
        stroke.setStrokeWidth(width);
        c.drawPath(path, stroke);
    }

    private void poly(int k, float... q) {
        path.rewind();
        path.moveTo(q[0], q[1]);
        for (int i = 2; i < q.length; i += 2) path.lineTo(q[i], q[i + 1]);
        path.close();
        fill.setColor(k);
        c.drawPath(path, fill);
    }

    private void quads(int k, float... q) {
        path.rewind();
        path.moveTo(q[0], q[1]);
        for (int i = 2; i < q.length; i += 4) path.quadTo(q[i], q[i + 1], q[i + 2], q[i + 3]);
        path.close();
        fill.setColor(k);
        c.drawPath(path, fill);
    }

    // ---- the pictures

    private void paint(int id) {
        switch (id) {
            case CABIN: cabin(); break;
            case SWING:
                line(1.7f, WOOD, -14, 0, -9, -33, 40, -33, 45, 0);
                line(1.7f, WOOD, -4, -1.5f, -9, -33);
                line(1.7f, WOOD, 35, -1.5f, 40, -33);
                break;
            case CHAIR:
                line(1.6f, 0xff684430, 41, -6, 50, -6);
                line(1.2f, 0xff684430, 41.4f, -6, 41, -13);
                line(1.2f, 0xff684430, 42.4f, -6, 42.4f, 0);
                line(1.2f, 0xff684430, 49, -6, 49, 0);
                break;
            case ROCKER:
                arc(45.5f, -15, 15.2f, 1.12f, 2.02f, 0xff684430, 1.2f);
                line(1.2f, 0xff684430, 41.4f, -1, 40.6f, -14);
                line(1.2f, 0xff684430, 49.4f, -1, 49.4f, -6);
                line(1.5f, 0xff684430, 41, -6, 50, -6);
                break;
            case CAT_HEAD: catHead(); break;
            case CAT_SIT:
                quads(GINGER, -.6f, -7.4f, -4.4f, -5.6f, -4.5f, -1.8f, -4.4f, .2f, -1.6f, 0, 2.6f, 0, 2.6f, -.6f, 2.9f, -4.4f, 2, -7.4f);
                quads(BELLY, 1, -6.8f, .2f, -4, 1.1f, -2, 2.8f, -2.4f, 2.3f, -6.2f);
                line(.5f, STRIPE, -3.3f, -5, -1.9f, -4.6f);
                line(.5f, STRIPE, -4, -3.5f, -2.2f, -3.3f);
                line(.5f, STRIPE, -4, -2, -2.3f, -2.1f);
                line(.45f, STRIPE, .5f, -2.4f, .6f, -.6f);
                oval(2.1f, -.4f, 1, .5f, 0, BELLY);
                break;
            case CAT_BODY:
                // high shoulders and rump, a slim belly
                quads(GINGER, -4.9f, -5, -4.4f, -6.9f, -1, -6, 1.5f, -5.6f, 3.4f, -6.7f, 5, -6.4f, 4.7f, -4.4f, 4, -2.9f, 2, -3.3f, -.6f, -4, -2.6f, -3.1f, -4.9f, -2.9f, -4.9f, -5);
                for (int i = 0; i < 5; i++) line(.5f, STRIPE, -3.6f + i * 1.5f, -6, -3.9f + i * 1.5f, -4.4f);
                break;
            case CAT_CURL:
                oval(-.6f, -2.5f, 4.8f, 2.9f, 0, GINGER);
                for (int i = 0; i < 4; i++) line(.5f, STRIPE, -3.4f + i * 1.4f, -4.7f, -3.1f + i * 1.4f, -3);
                poly(GINGER, 1.7f, -3, 2, -5, 3.3f, -3.6f);
                poly(GINGER, 3.5f, -3.6f, 5, -4.7f, 5, -2.6f);
                oval(3.4f, -1.9f, 2.1f, 1.7f, 0, GINGER);
                oval(3.9f, -1.3f, 1.1f, .8f, 0, BELLY);
                line(.3f, 0xff5c3c28, 2.5f, -1.9f, 3.2f, -1.8f);
                line(.3f, 0xff5c3c28, 4.3f, -1.9f, 4.9f, -2.1f);
                line(1.3f, STRIPE, -4.8f, -1, -2, -.1f, 1.6f, -.1f);
                oval(2, -.2f, .9f, .6f, 0, BELLY);
                break;
            case BALL:
                dot(0, 0, 2.6f, 0xfff6f2e8);
                fill.setColor(0xffde5442);
                box.set(-2.6f, -2.6f, 2.6f, 2.6f);
                for (int i = 0; i < 3; i++) c.drawArc(box, i * 120, 60, true, fill);
                break;
            case GRANDMA: grandma(); break;
            case MUG:
                rect(-1.1f, -1.5f, 2.7f, 2.9f, CREAM);
                arc(1.8f, 0, .85f, -1.4f, 1.4f, CREAM, .55f);
                break;
        }
    }

    private void cabin() {
        int log = 0xff865638, trim = 0xffe8decc, dark = 0xff66302c;
        stroke.setStrokeCap(Paint.Cap.BUTT);
        stroke.setStrokeJoin(Paint.Join.MITER);
        rect(-34, -78, 10, 30, 0xff8e867e);
        rect(-35.5f, -80, 13, 3.4f, 0xff706862);
        rect(-34, -68, 5, 2.4f, 0xff78706a);
        rect(-28, -60, 4, 2.4f, 0xff78706a);
        rect(-50, -36, 86, 36, 0xffa8704a);
        for (int y = -31; y < -5; y += 5) line(.8f, log, -50, y, 36, y);
        rect(-51, -5, 88, 6, 0xff868078);
        poly(0xff88583c, -50, 1, -50, -36, -63, -64, -77, -41, -77, -6);
        for (int j = 1; j < 7; j++) line(.8f, 0xff6e4630, -50, -j * 5.4f, -77, -6 - j * 5);
        poly(0xff706a64, -50, 1, -50, -5, -77.5f, -11, -77.5f, -6);
        // porch
        rect(36, -5, 34, 5, 0xff80543a);
        rect(66, -30, 2.4f, 26, 0xff926242);
        line(1.1f, 0xff926242, 56, -12, 67, -12);
        for (int x = 57; x < 67; x += 3) line(1.1f, 0xff926242, x, -12, x, -5);
        // roof and dormer
        poly(0xff7c3e36, -53, -32, -65, -65, 27, -63, 41, -37, 73, -30, 73, -27.4f, 40, -33, 40, -34);
        for (int j = 1; j < 5; j++) {
            float y = -63 + j * 5.9f;
            line(.9f, dark, -65 + j * 2.3f, y, 27 + j * 3, y);
        }
        poly(0xffb07850, -9, -42, -9, -54, 1, -63, 11, -54, 11, -42);
        stroke.setStrokeJoin(Paint.Join.ROUND);
        line(2.4f, dark, -12, -52, 1, -64.5f, 14, -52);
        line(2.6f, 0xff5c2c28, -53, -32, -65, -65, -81, -39.5f);
        // windows: frame, a hole for the live glass, then the bars
        c.save();
        c.skew(0, .2f);
        window(-69, -17, 11, 12, trim);
        c.restore();
        for (int i = 1; i < 4; i++) window(GLASS[i][0], GLASS[i][1], GLASS[i][2], GLASS[i][3], trim);
        // flower box
        rect(-44.5f, -11.6f, 22, 3, 0xff7a4c34);
        for (int i = 0; i < 7; i++) dot(-42.6f + i * 3, -12.6f, 1.5f, i % 2 == 1 ? 0xffd65048 : 0xffeec45c);
        rect(-11, -28, 16, 28, trim);
        stroke.setStrokeCap(Paint.Cap.ROUND);
    }

    private void window(float x, float y, float ww, float wh, int trim) {
        rect(x - 1.6f, y - 1.6f, ww + 3.2f, wh + 3.2f, trim);
        fill.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        rect(x, y, ww, wh, 0);
        fill.setXfermode(null);
        rect(x + ww / 2 - .5f, y, 1, wh, trim);
        rect(x, y + wh / 2 - .5f, ww, 1, trim);
    }

    /** From the hip up, facing right; arms and legs are live. */
    private void body(int i, boolean cool) {
        if (cool && i != Yard.GRANDMA) {
            int coat = COAT[i], seam = M.mix(coat, 0x281e32, .25f);
            quads(coat, -2.8f, -8.4f, -5, -3, -4.5f, 1.6f, 0, 2.6f, 4.5f, 1.6f, 5, -3, 2.8f, -8.4f);
            line(.6f, seam, -4.3f, -1.8f, 4.3f, -1.8f);
            line(.6f, seam, -3.9f, -5, 3.9f, -5);
        } else if (i == Yard.FATHER) {
            quads(SHIRT[i], -2.4f, -8.5f, -3.5f, -4, -2.9f, .6f, 0, 1.2f, 2.9f, .6f, 3.5f, -4, 2.4f, -8.5f);
            line(.5f, M.mix(SHIRT[i], 0x281e32, .25f), .6f, -7.6f, .6f, 0);
        } else if (i == Yard.TODDLER) {
            quads(0xff4a5a86, -3, -2, -3.8f, 1, -2.8f, 1.8f, 0, 2.2f, 2.8f, 1.8f, 3.8f, 1, 3, -2);
            quads(SHIRT[i], -2.4f, -8.2f, -4.2f, -4, -3.4f, -.6f, 0, 0, 3.4f, -.6f, 4.2f, -4, 2.4f, -8.2f);
            line(.9f, 0xfff4eee0, -3.1f, -4.6f, 3.1f, -4.6f);
            line(.9f, 0xfff4eee0, -3.3f, -2.2f, 3.3f, -2.2f);
        } else if (i == Yard.GRANDMA) {
            quads(WOOL, -2.6f, -3, -4.4f, 2, -4, 5.4f, 0, 6, 4, 5.4f, 4.4f, 2, 2.6f, -3);
            quads(SHAWL, -2, -8.6f, -4.6f, -5, -3.6f, -1, 0, 0, 3.6f, -1, 4.6f, -5, 2, -8.6f);
        } else {
            quads(SHIRT[i], -1.9f, -8.4f, -2.6f, -5, -2.2f, -4, -3.4f, -1, -4.6f, 2, 0, 3.2f, 4.6f, 2, 3.4f, -1, 2.2f, -4, 2.6f, -5, 1.9f, -8.4f);
            line(.9f, M.mix(SHIRT[i], 0xffffff, .45f), -2.2f, -4, 2.2f, -4);
        }
    }

    private void head(int i, boolean cool) {
        float r = i == Yard.TODDLER ? 3.7f : i < Yard.KIDS ? 3.1f : 2.65f, y = -11.4f, pi = (float) Math.PI;
        dot(.3f, y, r, SKIN);
        if (!cool || i == Yard.TODDLER || i > Yard.FATHER) { // the toddler never keeps a hat on
            if (cool && i != Yard.GRANDMA) line(1.9f, SCARF[i], -2.4f, -8.3f, 2.4f, -8.3f);
            arc(-.2f, y - .6f, r + .2f, 2.5f, 6.1f, HAIR[i], 0);
            if (i > Yard.FATHER) dot(-2.6f, y - (i == Yard.GRANDMA ? 2.6f : .6f), i == Yard.GRANDMA ? 1.5f : 1.7f, HAIR[i]);
            if (i == Yard.GRANDMA) arc(1.7f, y, .8f, 0, pi * 2, 0xff463c40, .35f);
            if (i == Yard.TODDLER) line(1.3f, HAIR[i], -.4f, y - r - .2f, .6f, y - r - 1.1f);
            return;
        }
        line(1.5f, HAIR[i], -r + .5f, y + .4f, -r + .9f, y + 1.6f);
        line(1.9f, SCARF[i], -2.4f, -8.5f, 2.4f, -8.5f);
        arc(.2f, y - .6f, r + .25f, pi, pi * 2, HAT[i], 0);
        line(1.1f, HAIR[i], .8f, y, r, y + .1f);
        line(1.4f, M.mix(HAT[i], 0xffffff, .35f), -r + .3f, y - .6f, r + .1f, y - .6f);
        dot(.2f, y - r - 1.4f, 1.3f, 0xfff4eee4);
    }

    /** Three quarters towards us: big ears, a white muzzle, green eyes, whiskers. */
    private void catHead() {
        for (int e = -1; e <= 1; e += 2) {
            float x = .1f + e * 1.45f;
            poly(GINGER, x - 1.1f, -1, x + e * .75f, -4.1f, x + 1.1f, -1);
            poly(0xffe9a594, x - .5f, -1.3f, x + e * .6f, -3.2f, x + .55f, -1.3f);
        }
        oval(.1f, 0, 2.65f, 2.15f, 0, GINGER);
        line(.4f, STRIPE, .1f, -2, .1f, -1.1f);
        line(.4f, STRIPE, -.8f, -1.9f, -.65f, -1.2f);
        line(.4f, STRIPE, 1, -1.9f, .85f, -1.2f);
        oval(.55f, .9f, 1.35f, .95f, 0, BELLY);
        for (int e = -1; e <= 1; e += 2) {
            float x = .35f + e * 1.05f;
            oval(x, -.25f, .5f, .55f, 0, 0xff8fb85a);
            oval(x + .08f, -.25f, .2f, .48f, 0, 0xff1e2418);
            line(.18f, 0xfffffaf0, .55f + e, .8f, .55f + e * 3.3f, .45f);
            line(.18f, 0xfffffaf0, .55f + e, 1, .55f + e * 3.2f, 1.3f);
        }
        oval(.55f, .45f, .38f, .28f, 0, 0xffd07a72);
    }

    /** Seated, in shawl and blanket; the chair is apart, the arms and what she holds are live. */
    private void grandma() {
        int hair = 0xffe4e2de, thread = M.mix(WOOL, 0xf0ece2, .5f);
        quads(WOOL, 41.6f, -9.4f, 47, -10.6f, 51.6f, -8.4f, 53, -4, 52.4f, -1.2f, 50, -.4f, 47.8f, -1.4f, 47.6f, -5, 41.6f, -5.4f);
        line(.6f, thread, 44.4f, -9.4f, 46.6f, -5);
        line(.6f, thread, 48, -9.4f, 49.6f, -1.4f);
        dot(50.6f, -.7f, 1.2f, 0xff5c3c30);
        quads(SHAWL, 41, -8.6f, 39.8f, -14.4f, 43.4f, -17, 46.6f, -17.2f, 48.2f, -12.6f, 48.8f, -9.4f, 46.6f, -8.4f, 43.6f, -7.6f, 41, -8.6f);
        dot(44.8f, -20, 3, 0xffe2b492);
        arc(44.4f, -20.6f, 3.2f, 2.4f, 6.15f, hair, 0);
        dot(42.4f, -23.3f, 1.6f, hair);
        arc(46.7f, -20, .85f, 0, (float) Math.PI * 2, 0xff463c40, .4f);
    }

    private void wing(int i) {
        float g = wing[i];
        oval(g * .72f, -g * .42f, g * .82f, g * .58f, -.6f, WINGS[i]);
        oval(g * .55f, g * .42f, g * .56f, g * .44f, .6f, M.mix(WINGS[i], 0x783c28, .22f));
    }

    private void flower(Plants.Plant f) {
        float r = f.head, r1 = f.r1, tilt = .45f + .45f * f.r2;
        switch (f.kind) {
            case Plants.BUD:
                oval(0, -r * .2f, r * .42f, r * .75f, 0, f.r2 > .5f ? 0xffbe3c34 : 0xffcebe78);
                break;
            case Plants.LUPIN:
                for (int j = 0; j < 8; j++) {
                    float s = r * (.75f - .075f * j);
                    int k = M.mix(0x7054b0, 0xbca0de, j / 8f + .2f * (r1 - .5f));
                    for (int e = -1; e <= 1; e += 2) oval(e * s * .55f, r * 1.7f - j * r * .62f, s * .62f, r * .4f, e * .5f, k);
                }
                break;
            case Plants.POPPY: {
                int k = M.mix(0xce2e28, 0xe85c42, r1);
                c.scale(1, tilt);
                for (int j = 0; j < 5; j++) {
                    float a = j * 1.257f + r1 * 6;
                    oval(M.cos(a) * r * .6f, M.sin(a) * r * .6f, r * .74f, r * .62f, a, M.mix(k, 0x781418, j % 2 * .22f));
                }
                dot(0, 0, r * .3f, 0xff261a22);
                break;
            }
            default:
                c.scale(1, tilt);
                for (int j = 0; j < 10; j++) {
                    float a = j * .628f + r1;
                    oval(M.cos(a) * r * .68f, M.sin(a) * r * .68f, r * .44f, r * .17f, a, 0xfff2eee2);
                }
                dot(0, 0, r * .34f, 0xfff0be3e);
        }
    }
}
