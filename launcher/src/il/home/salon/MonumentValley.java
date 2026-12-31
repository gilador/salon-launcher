package il.home.salon;

/** Red sandstone buttes, silhouettes under the stars. Moving: cloud shadows, a tumbleweed. */
final class MonumentValley extends Place {
    MonumentValley() {
        super("monument", Cloths.US, 428, 254, 17, box(-5, -5, 5, 5));
    }

    private static final int RED = 0xffce6c46, WALL = 0xffde7a4e;

    @Override void paint(Brush b) {
        b.ground(b.lit(c(190, 132, 120), .6), 318, 5, 2);
        double[][] far = {{620, 70, 36}, {800, 120, 26}, {930, 60, 40}, {30, 60, 42}};
        for (double[] q : far) {
            double x = q[0], w = q[1], h = q[2];
            b.poly(b.lit(RED, .58), x - w, 330, x - w * .6, 322 - h * .4, x - w * .52, 322 - h, x + w * .5, 322 - h, x + w * .6, 322 - h * .4, x + w, 330);
        }
        b.ground(b.lit(c(216, 142, 96), .42), 328, 4, 1);
        butte(b, 494, 340, 36, 84, 811, .34, 0);
        butte(b, 196, 346, 46, 132, 823, .22, 1);
        butte(b, 362, 350, 58, 156, 839, .16, -1);
        b.ground(b.lit(c(222, 142, 92), .18), 345, 4, 2.4);
        b.begin();
        for (int i = 0; i <= 14; i++) b.line(lerp(300, 420, i / 14.0) + 14 * sin(i * 6 / 14.0), 340 + i * 26 / 14.0);
        b.stroke(b.lit(c(240, 190, 146), .12), 2);
        for (int i = 0; i < 70; i++) b.disc(b.lit(c(124, 132, 96), .14), rnd(i + 40) * 1000, 346 + rnd(i + 41) * 20, 3 + 2 * rnd(i + 42), 1.9);
        b.pole(428, 254, 17, 356);
    }

    private static int face(Brush b, int k, double sun, double d) {
        return b.lit(dim(k, .6 + .42 * sun), d);
    }

    /** A banded skirt of fallen rock under sheer walls; thumb puts a spire on one side. */
    private static void butte(Brush b, double x, double by, double w, double h, int s, double d, int thumb) {
        double ty = by - h * .42, top = by - h, m = x + w * .16, l = b.e.side, r = 1 - b.e.side;
        if (thumb != 0) {
            double q = x + thumb * w * 1.17;
            b.poly(face(b, WALL, l, d), q - w * .15, by - h * .2, q - w * .12, by - h * .8, q - w * .03, by - h * .85, q + w * .08, by - h * .82, q + w * .15, by - h * .2);
            b.poly(face(b, WALL, r, d), q + w * .02, by - h * .2, q + w * .02, by - h * .84, q + w * .08, by - h * .82, q + w * .15, by - h * .2);
        }
        b.poly(face(b, RED, l, d), x - w * 1.55, by, x - w * .98, ty, m, ty, m + w * .2, by);
        b.poly(face(b, RED, r, d), m + w * .2, by, m, ty, x + w * .98, ty, x + w * 1.5, by);
        for (int i = 1; i < 5; i++) {
            double q = lerp(.98, 1.5, i / 5.0), y = lerp(ty, by, i / 5.0);
            b.seg(b.lit(c(158, 76, 56), d, .55), 1.1, x - w * q, y, x + w * q * .98, y + 1);
        }
        double[] rim = new double[20];
        for (int i = 0; i < 10; i++) {
            rim[i * 2] = lerp(x - w * .9, x + w * .9, i / 9.0);
            rim[i * 2 + 1] = top + (rnd(s + i) - .5) * 4 + (i == 0 || i == 9 ? 5 : 0);
        }
        b.begin().move(x - w * .96, ty + 1);
        for (int i = 0; i < 6; i++) b.line(rim[i * 2], rim[i * 2 + 1]);
        b.line(m, ty + 1).close().fill(face(b, WALL, l, d));
        b.begin().move(m, ty + 1);
        for (int i = 5; i < 10; i++) b.line(rim[i * 2], rim[i * 2 + 1]);
        b.line(x + w * .96, ty + 1).close().fill(face(b, WALL, r, d));
        for (int i = 0; i < 16; i++) {
            double q = x - w * .88 + rnd(s + i + 20) * w * 1.76;
            b.seg(b.lit(c(146, 66, 50), d, .6), 1, q, top + 4 + rnd(s + i) * 8, q + 1, ty - rnd(s + i + 40) * 6);
        }
        b.seg(b.lit(c(240, 164, 112), d, .7), 1.4, rim);
    }

    @Override void part(Brush b, int n) {
        for (int i = 0; i < 4; i++) {
            b.push(0, 0, i * .8 * M.DEG, 1, 1);
            b.begin().arc(0, 0, 4, 2 + i * .5, 0, PI * 1.999).close().stroke(b.lit(c(150, 104, 64), .06), .7);
            b.pop();
        }
    }

    @Override void live(Live v) {
        if (v.e.day > .2f) {
            int k = alpha(0xff461e3c, .15 * v.e.day);
            for (int i = 0; i < 4; i++) v.disc(k, (i * 310 + v.drift * 5) % 1300 - 150, 351 + i % 2 * 4, 80, 4);
        }
        double f = (v.drift * .02 + .3) % 1;
        v.part(0, 100 + f * 460, 351 - Math.abs(M.sin(f * 40)) * 7, f * 70 * M.DEG % 360, 1, 1, Math.min(1, Math.min(f, 1 - f) * 20));
    }
}
