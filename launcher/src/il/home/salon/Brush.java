package il.home.salon;

import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/** Paints the still pictures of places, on the worker thread only. Everything is in a place's own units. */
final class Brush {
    final Canvas c;
    final Light e;
    private final float wind;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.DITHER_FLAG), line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint add = new Paint(Paint.DITHER_FLAG), cut = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF box = new RectF();

    Brush(Canvas c, Light e, float wind) {
        this.c = c;
        this.e = e;
        this.wind = wind;
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        add.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.ADD));
        cut.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    int lit(int k, double d) {
        return e.lit(k, d);
    }

    int lit(int k, double d, double a) {
        return e.lit(k, d, a);
    }

    boolean lamps() {
        return e.lamp > .03f;
    }

    /** How far trees lean; a still picture holds one moment of the wind. */
    double bend(double x) {
        return wind * wind * .055 + .02 + .05 * Math.sin(x * 17) * wind;
    }

    // ---- outlines

    Brush begin() {
        path.rewind();
        path.setFillType(Path.FillType.WINDING);
        return this;
    }

    Brush move(double x, double y) {
        path.moveTo((float) x, (float) y);
        return this;
    }

    Brush line(double x, double y) {
        if (path.isEmpty()) path.moveTo((float) x, (float) y);
        else path.lineTo((float) x, (float) y);
        return this;
    }

    Brush quad(double a, double b, double x, double y) {
        path.quadTo((float) a, (float) b, (float) x, (float) y);
        return this;
    }

    Brush cubic(double a, double b, double p, double q, double x, double y) {
        path.cubicTo((float) a, (float) b, (float) p, (float) q, (float) x, (float) y);
        return this;
    }

    /** Radians, clockwise from the right. */
    Brush arc(double x, double y, double rx, double ry, double from, double to) {
        box.set((float) (x - rx), (float) (y - ry), (float) (x + rx), (float) (y + ry));
        path.arcTo(box, (float) Math.toDegrees(from), (float) Math.toDegrees(to - from));
        return this;
    }

    Brush close() {
        path.close();
        return this;
    }

    void fill(int k) {
        fill.setColor(k);
        c.drawPath(path, fill);
    }

    /** Fills with the holes cut out where outlines overlap. */
    void fillHoles(int k) {
        evenOdd().fill(k);
    }

    Brush evenOdd() {
        path.setFillType(Path.FillType.EVEN_ODD);
        return this;
    }

    void stroke(int k, double w) {
        line.setColor(k);
        line.setStrokeWidth((float) w);
        c.drawPath(path, line);
    }

    /** Fills the outline with colours that change along a line. */
    void fade(double x0, double y0, double x1, double y1, int[] k, float[] at) {
        fill.setColor(0xff000000);
        fill.setShader(new LinearGradient((float) x0, (float) y0, (float) x1, (float) y1, k, at, Shader.TileMode.CLAMP));
        c.drawPath(path, fill);
        fill.setShader(null);
    }

    void clip() {
        c.save();
        c.clipPath(path);
    }

    /** Rubs out everything inside the outline. */
    void erase() {
        c.drawPath(path, cut);
    }

    // ---- shapes

    void shape(Path p, int k) {
        fill.setColor(k);
        c.drawPath(p, fill);
    }

    void poly(int k, double... q) {
        begin();
        for (int i = 0; i < q.length; i += 2) line(q[i], q[i + 1]);
        close().fill(k);
    }

    void rect(int k, double x, double y, double w, double h) {
        fill.setColor(k);
        c.drawRect((float) x, (float) y, (float) (x + w), (float) (y + h), fill);
    }

    void disc(int k, double x, double y, double r) {
        disc(k, x, y, r, r);
    }

    void disc(int k, double x, double y, double rx, double ry) {
        fill.setColor(k);
        box.set((float) (x - rx), (float) (y - ry), (float) (x + rx), (float) (y + ry));
        c.drawOval(box, fill);
    }

    void ring(int k, double w, double x, double y, double r) {
        line.setColor(k);
        line.setStrokeWidth((float) w);
        c.drawCircle((float) x, (float) y, (float) r, line);
    }

    void seg(int k, double w, double... q) {
        begin();
        for (int i = 0; i < q.length; i += 2) line(q[i], q[i + 1]);
        stroke(k, w);
    }

    /** The upper half of an oval, standing on y. */
    void cap(int k, double x, double y, double rx, double ry) {
        begin().arc(x, y, rx, ry, Math.PI, Math.PI * 2).close().fill(k);
    }

    /** A window or a door with a round top above y. */
    void door(int k, double x, double y, double w, double h) {
        begin().move(x, y + h).line(x, y).arc(x + w / 2, y, w / 2, w / 2, Math.PI, Math.PI * 2).line(x + w, y + h).close().fill(k);
    }

    void shine(double x, double y, double r, int k, double a) {
        if (a < .01) return;
        float fa = (float) a;
        add.setShader(new RadialGradient((float) x, (float) y, (float) r, new int[] {M.alpha(k, fa), M.alpha(k, fa * .35f), M.alpha(k, 0)}, new float[] {0, .4f, 1}, Shader.TileMode.CLAMP));
        c.drawCircle((float) x, (float) y, (float) r, add);
    }

    /** A bank of mist or cloud. */
    void veil(double x, double y, double w, double h, double a) {
        int k = Live.mist(e);
        c.save();
        c.translate((float) x, (float) y);
        c.scale(1, (float) (h / w));
        fill.setColor(0xff000000);
        fill.setShader(new RadialGradient(0, 0, (float) w, M.alpha(k, (float) a), M.alpha(k, 0), Shader.TileMode.CLAMP));
        c.drawCircle(0, 0, (float) w, fill);
        fill.setShader(null);
        c.restore();
    }

    void lamp(double x, double y, double r) {
        if (lamps()) disc(Place.warm(e.lamp), x, y, r);
    }

    void pane(boolean on, double x, double y, double w, double h, double d) {
        rect(glass(on, Place.c(74, 88, 112), d, .8), x, y, w, h);
    }

    /** A window's colour: lamplight if someone is in, otherwise the dark of the glass. */
    int glass(boolean on, int k, double d, double a) {
        return on ? Light.over(lit(k, d, a), Place.warm(e.lamp * (1 - d))) : lit(k, d, a);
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

    // ---- things several places share

    /** A wall seen at its corner: f of its width on the left face, the rest on the right one. */
    void two(int k, double x, double y, double w, double h, double d, double f) {
        rect(lit(Place.dim(k, .74 + .26 * e.side), d), x, y, w * f + .3, h);
        rect(lit(Place.dim(k, 1 - .26 * e.side), d), x + w * f, y, w * (1 - f), h);
    }

    void two(int k, double x, double y, double w, double h, double d) {
        two(k, x, y, w, h, d, .5);
    }

    void onion(double x, double y, double r, double h, int k, double d) {
        for (int s = -1; s <= 1; s += 2) {
            begin().move(x, y).line(x + s * r * .86, y).cubic(x + s * r * 1.3, y - h * .42, x + s * r * .72, y - h * .72, x, y - h).close()
                    .fill(lit(Place.dim(k, s < 0 ? .78 + .22 * e.side : 1 - .22 * e.side), d));
        }
    }

    void dome(double x, double y, double r, double h, int k, double d) {
        begin().move(x, y).arc(x, y, r, h, Math.PI, Math.PI * 1.5).close().fill(lit(Place.dim(k, .76 + .24 * e.side), d));
        begin().move(x, y).arc(x, y, r, h, Math.PI * 1.5, Math.PI * 2).close().fill(lit(Place.dim(k, 1 - .24 * e.side), d));
    }

    void ground(int k, double y, double amp, double s) {
        ground(k, y, amp, s, 0, 1000);
    }

    void ground(int k, double y, double amp, double s, double x0, double x1) {
        begin().move(x0, 420);
        for (double x = x0; x <= x1; x += 10) line(x, y + amp * (Math.sin(x * .011 + s) * .6 + Math.sin(x * .027 + s * 2) * .3 + Math.sin(x * .06 + s) * .1));
        line(x1, 420).close().fill(k);
    }

    void sea(double y, int k, double d) {
        begin().move(0, y).line(1000, y).line(1000, y + 130).line(0, y + 130).close()
                .fade(0, y, 0, y + 60, new int[] {lit(k, d + .22), lit(k, d - .08)}, null);
    }

    void pine(double x, double y, double s, int k) {
        for (int i = 0; i < 3; i++) poly(k, x - s * (.2 + .1 * i), y - s * (.75 - .35 * i), x, y - s * (1.35 - .33 * i), x + s * (.2 + .1 * i), y - s * (.75 - .35 * i));
    }

    /** A flagpole from the ground to just above the top of the flag, and the lamp that lights it. */
    void pole(double x, double y, double h, double base) {
        int p = lit(Place.c(226, 228, 232), .08);
        seg(p, 1.15, x, base, x, y - 1.5);
        disc(lit(Place.c(226, 190, 96), .04), x, y - 2.2, 1.4);
        shine(x + h * .75, y + h * .5, h * 1.7, Place.c(255, 214, 150), .2 * e.lamp);
    }

    static final int ROCK = 0xff707686;

    void peak(double sx, double sy, double by, double wl, double wr, int seed, double d, double snow, double jag) {
        peak(sx, sy, by, wl, wr, seed, d, snow, jag, 1, .18, 9, ROCK);
    }

    private static final int N = 15;

    private static double at(double[] q, int o, double t) {
        double f = Math.max(0, Math.min(1, t)) * N;
        int i = Math.min(N - 1, (int) f);
        return Place.lerp(q[i * 2 + o], q[i * 2 + 2 + o], f - i);
    }

    /** A mountain with a sunny and a shaded face and a ragged snowline. Snow below 0: bare rock. */
    void peak(double sx, double sy, double by, double wl, double wr, int seed, double d, double snow, double jag, double pow, double turn, int teeth, int rock) {
        double[] lf = new double[N * 2 + 2], rt = new double[N * 2 + 2], md = new double[N * 2 + 2];
        for (int i = 0; i <= N; i++) {
            double t = i / (double) N, w = Math.pow(t, pow), y = Place.lerp(sy, by, t);
            double jl = i == 0 ? 0 : (M.rnd(seed + i) - .5) * 13 * jag, jr = i == 0 ? 0 : (M.rnd(seed + i + 20) - .5) * 13 * jag;
            lf[i * 2] = sx - wl * w + jl;
            lf[i * 2 + 1] = y + (i > 0 && i < N ? (M.rnd(seed + i + 40) - .5) * 7 * jag : 0);
            rt[i * 2] = sx + wr * w + jr;
            rt[i * 2 + 1] = y;
            md[i * 2] = sx + wr * turn * w + (i > 0 ? (i % 2 == 1 ? 1 : -1) * (3 + 5 * M.rnd(seed + i + 60)) * jag * Math.min(1, t * 3) : 0);
            md[i * 2 + 1] = y;
        }
        int white = Place.c(246, 249, 255), shade = Place.c(142, 164, 204);
        for (int n = 0; n < 2; n++) {
            double[] edge = n == 0 ? lf : rt;
            double sun = .3 + .7 * (n == 0 ? e.side : 1 - e.side);
            int face = Place.mix(Place.dim(rock, .62), rock, sun);
            begin();
            for (int i = 0; i <= N; i++) line(edge[i * 2], edge[i * 2 + 1]);
            for (int i = N; i >= 0; i--) line(md[i * 2], md[i * 2 + 1]);
            close().fill(lit(face, d));
            if (snow < 0) continue;
            // snow, then a few gullies of it running further down
            begin();
            for (int i = 0; i <= N * snow; i++) line(edge[i * 2], edge[i * 2 + 1]);
            for (int j = 0; j <= teeth; j++) {
                double tt = snow + (j % 2 == 1 ? .2 : -.06) * (.5 + .8 * M.rnd(seed + j + 80 + n * 20)), u = j / (double) teeth;
                line(Place.lerp(at(edge, 0, tt), at(md, 0, tt), u), Place.lerp(at(edge, 1, tt), at(md, 1, tt), u));
            }
            for (int i = (int) (N * snow); i >= 0; i--) line(md[i * 2], md[i * 2 + 1]);
            close().fill(lit(Place.mix(shade, white, sun), d * .8));
            if (jag <= .4) continue;
            for (int j = 0; j < 6; j++) {
                double t = .16 + .1 * j + .06 * M.rnd(seed + j + 130 + n * 9), u = .2 + .6 * M.rnd(seed + j + 150 + n * 9);
                double x = Place.lerp(at(edge, 0, t), at(md, 0, t), u), y = Place.lerp(at(edge, 1, t), at(md, 1, t), u);
                double s = (4 + 13 * t) * (.7 + .6 * M.rnd(seed + j + 170)), dir = n == 1 ? 1 : -1;
                poly(lit(face, d, .8), x, y, x + dir * s * .55, y + s * 1.1, x + dir * s * .2, y + s * .85, x - dir * s * .12, y + s * 1.35);
            }
        }
    }

    private int sunny(int k, double s, double d) {
        return lit(Place.dim(k, .62 + .38 * (s < 0 ? e.side : 1 - e.side)), d);
    }

    /** A steep rounded rock, green where anything can hold on. */
    void rock(double x, double top, double by, double w, int seed, double d, int rock, int green, double moss, double sharp, double lean) {
        int n = 16;
        double[][] side = new double[2][n * 2 + 2];
        double[] hw = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n, m = 1 - t;
            hw[i] = w * Math.pow(Math.sin(t * Math.PI / 2), sharp);
            for (int s = 0; s < 2; s++) {
                int dir = s == 0 ? -1 : 1;
                side[s][i * 2] = x + lean * m * m + dir * hw[i] * (1 + (i > 0 ? (M.rnd(seed + i * 3 + dir) - .5) * .13 : 0));
                side[s][i * 2 + 1] = Place.lerp(top, by, t);
            }
        }
        for (int s = 0; s < 2; s++) {
            int dir = s == 0 ? -1 : 1;
            begin();
            for (int i = 0; i <= n; i++) line(side[s][i * 2], side[s][i * 2 + 1]);
            for (int i = n; i >= 0; i--) {
                double t = i / (double) n, m = 1 - t;
                line(x + lean * m * m + w * .16 * t + (i % 2 == 1 ? 1 : -1) * w * .05 * M.rnd(seed + i), Place.lerp(top, by, t));
            }
            close().fill(sunny(rock, dir, d));
            for (int i = 0; i < 7; i++) {
                double t = .25 + .6 * M.rnd(seed + i + 20), X = x + dir * (.15 + .65 * M.rnd(seed + i + 30)) * w * Math.pow(Math.sin(t * Math.PI / 2), sharp);
                seg(sunny(Place.dim(rock, .72), dir, d), .8, X, Place.lerp(top, by, t), X + dir * 1.5, Place.lerp(top, by, t + .12 + .1 * M.rnd(seed + i)));
            }
        }
        begin();
        for (int i = 0; i <= n; i++) line(side[0][i * 2] - w * .03, side[0][i * 2 + 1] - 2);
        for (int i = n; i >= 0; i--) line(side[1][i * 2] + w * .03, side[1][i * 2 + 1] - 2);
        close().clip();
        int count = (int) Math.round(120 * moss);
        for (int i = 0; i < count; i++) {
            double t = i < count * .3 ? .13 * M.rnd(seed + i + 40) : .1 + .9 * M.rnd(seed + i + 40), u = M.rnd(seed + i + 70) * 2 - 1, m = 1 - t;
            double X = x + lean * m * m + u * w * Math.pow(Math.sin(Math.min(1, t) * Math.PI / 2), sharp), q = 3 + w * .05 * (.5 + M.rnd(seed + i + 90));
            int k = Place.mix(green, Place.c(132, 160, 98), M.rnd(seed + i + 95) * .35);
            disc(lit(Place.dim(k, .7 + .3 * (u < .1 ? e.side : 1 - e.side)), d), X, Place.lerp(top, by, t) + q * .2, q * 1.25, q * .7);
        }
        pop();
    }
}
