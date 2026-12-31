package il.home.salon;

/** White marble at the end of its long pool, pale in the moonlight. Moving: the reflection, birds. */
final class TajMahal extends Place {
    private static final double Y = 324, X = 320, D = .1;
    private static final int W = 0xfffaf6f0;

    TajMahal() {
        super("taj", Cloths.IN, 452, 272, 17);
    }

    private static void arch(Brush b, double x, double y, double a, double h, double on) {
        pointed(b, x, y, a, h, 1).fill(b.lit(c(186, 184, 196), D));
        pointed(b, x, y, a, h, .72).fill(b.lit(c(134, 132, 152), D));
        if (b.lamps()) pointed(b, x, y, a, h, .72).fill(alpha(c(255, 206, 132), b.e.lamp * on));
    }

    private static Brush pointed(Brush b, double x, double y, double a, double h, double q) {
        return b.begin().move(x - a * q, y).line(x - a * q, y - h * .62 * q).quad(x - a * q * .9, y - h * .88 * q, x, y - h * q)
                .quad(x + a * q * .9, y - h * .88 * q, x + a * q, y - h * .62 * q).line(x + a * q, y).close();
    }

    @Override void paint(Brush b) {
        int w = b.lit(W, D), brass = b.lit(c(214, 180, 92), .05);
        b.ground(b.lit(c(150, 172, 150), .56), 316, 5, 2);
        for (int i = 0; i < 90; i++) b.disc(b.lit(c(104, 136, 100), .46), i * 11.4 + rnd(i) * 6, 322 + rnd(i + 1) * 3, 7 + 4 * rnd(i + 2), 6);
        // the red gate-houses either side
        for (int s = -1; s <= 1; s += 2) {
            double x = X + s * 182;
            b.two(c(196, 108, 84), x - 20, Y - 30, 40, 32, .32);
            b.onion(x, Y - 30, 8, 12.8, W, .32);
            b.onion(x - 14, Y - 30, 4.6, 7.4, W, .32);
            b.onion(x + 14, Y - 30, 4.6, 7.4, W, .32);
            b.door(b.lit(c(124, 60, 54), .32), x - 5, Y - 15, 10, 17);
        }
        b.shine(X, Y - 70, 150, c(206, 216, 255), .2 * b.e.night * (1 - b.e.grey));
        b.two(W, X - 108, Y - 7, 216, 12, D, .8);
        for (int s = -1; s <= 1; s += 2) {
            minaret(b, X + s * 98, 108, 1);
            minaret(b, X + s * 74, 92, .84);
        }
        // the tomb
        for (int s = -1; s <= 1; s += 2) b.poly(b.lit(dim(W, s < 0 ? .72 + .28 * b.e.side : 1 - .28 * b.e.side), D), X + s * 40, Y - 6, X + s * 40, Y - 56, X + s * 56, Y - 54, X + s * 56, Y - 6);
        b.rect(w, X - 40.3, Y - 56, 80.6, 50);
        b.rect(b.lit(W, D * .6), X - 16, Y - 64, 32, 58);
        arch(b, X, Y - 6, 11.5, 47, .85);
        for (int s = -1; s <= 1; s += 2) {
            arch(b, X + s * 29, Y - 6, 7, 21, .5);
            arch(b, X + s * 29, Y - 31, 7, 20, .5);
            arch(b, X + s * 48.5, Y - 6, 4, 20, .5);
            arch(b, X + s * 48.5, Y - 31, 4, 19, .5);
        }
        for (int q : new int[] {-40, -16, 16, 40}) {
            b.seg(w, 1.4, X + q, Y - 6, X + q, Y - 68);
            b.disc(w, X + q, Y - 69, 1.2);
        }
        b.two(W, X - 20, Y - 80, 40, 20, D);
        b.onion(X, Y - 79, 22.5, 60, W, .06);
        b.seg(brass, 1.1, X, Y - 137, X, Y - 150);
        for (int s = -1; s <= 1; s += 2) {
            double x = X + s * 32;
            b.rect(w, x - 6, Y - 68, 2.2, 12);
            b.rect(w, x - 1.6, Y - 68, 2.2, 12);
            b.rect(w, x + 2.8, Y - 68, 2.2, 12);
            b.onion(x, Y - 68, 9, 17, W, D);
            b.seg(brass, .8, x, Y - 84, x, Y - 90);
        }
        garden(b);
        b.pole(452, 272, 17, 356);
    }

    private static void minaret(Brush b, double x, double h, double f) {
        b.poly(b.lit(dim(W, .8 + .2 * b.e.side), D + .04), x - 4 * f, Y - 6, x - 2.7 * f, Y - h, x + .3, Y - h, x + .3, Y - 6);
        b.poly(b.lit(dim(W, 1 - .2 * b.e.side), D + .04), x, Y - 6, x, Y - h, x + 2.7 * f, Y - h, x + 4 * f, Y - 6);
        for (double t : new double[] {.36, .68, 1}) b.rect(b.lit(c(222, 218, 216), D), x - 4.4 * f, Y - h * t, 8.8 * f, 2);
        b.rect(b.lit(W, D), x - 2.4 * f, Y - h - 6, 1.2, 6);
        b.rect(b.lit(W, D), x + 1.4 * f, Y - h - 6, 1.2, 6);
        b.onion(x, Y - h - 6, 3.6 * f, 7, W, D);
    }

    private static void garden(Brush b) {
        b.rect(b.lit(c(112, 152, 92), .14), 0, Y + 4, 1000, 72);
        b.poly(b.lit(c(226, 206, 180), .12), X - 13, Y + 5, X + 13, Y + 5, X + 40, 366, X - 40, 366);
        b.poly(b.lit(c(112, 164, 196), .2), X - 9, Y + 6, X + 9, Y + 6, X + 29, 366, X - 29, 366);
        for (int s = -1; s <= 1; s += 2) {
            for (int k = 0; k < 6; k++) {
                double f = k / 5.0, x = X + s * lerp(21, 64, f), y = Y + 9 + f * 26, z = lerp(9, 22, f);
                b.begin().move(x - z * .2, y).quad(x - z * .28, y - z * .6, x + b.bend(x / 1000) * z * .12, y - z).quad(x + z * .28, y - z * .6, x + z * .2, y).close().fill(b.lit(c(62, 104, 70), .12));
            }
        }
        for (int i = 0; i < 30; i++) {
            double x = i * 36 + rnd(i) * 20;
            if (Math.abs(x - X) > 90) b.disc(b.lit(c(84, 128, 82), .18), x, 350 + rnd(i + 1) * 8, 11 + 6 * rnd(i + 2), 9);
        }
    }

    @Override void live(Live v) {
        int k = v.e.lit(W, .12);
        for (int i = 0; i < 13; i++) {
            double q = (7 + i * 1.1) * (.8 + .2 * M.sin(v.t * 1.1 + i));
            v.spark(k, .4, X - q + M.sin(v.t * .9 + i * 1.7) * 1.4, Y + 7 + i * 2.2, 2 * q, .9);
        }
        v.birds(430, 190, 5);
    }
}
