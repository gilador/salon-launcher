package il.home.salon;

/** Sugarloaf, and the statue on its hill over the bay. Moving: cable cars, sails, city lights in the water. */
final class Rio extends Place {
    Rio() {
        super("rio", Cloths.BR, 274, 270, 18, box(-7, -16, 10, 3), box(-4, -1, 4, 8));
    }

    @Override void paint(Brush b) {
        int far = c(120, 140, 150), leaf = c(108, 142, 126);
        b.rock(40, 262, 372, 90, 701, .58, far, leaf, 1, .55, 0);
        b.rock(560, 280, 372, 90, 707, .58, far, leaf, 1, .55, 0);
        b.rock(680, 300, 372, 110, 709, .58, far, leaf, 1, .55, 0);
        b.rock(860, 304, 372, 130, 713, .58, far, leaf, 1, .55, 0);
        b.rock(980, 296, 372, 90, 719, .58, far, leaf, 1, .55, 0);
        b.rock(178, 206, 376, 112, 727, .3, c(124, 126, 116), c(72, 120, 80), 2.6, .95, 0);
        redeemer(b, 178, 208);
        b.sea(334, c(44, 130, 156), .2);
        b.rock(462, 274, 350, 62, 739, .2, c(136, 126, 118), c(76, 126, 80), 1.6, .7, 0);
        b.rock(356, 150, 352, 60, 751, .16, c(152, 138, 128), c(82, 130, 84), .55, .5, -4);
        // the stations and the cable between them
        b.rect(b.lit(c(236, 232, 224), .1), 355, 147, 13, 5);
        b.rect(b.lit(c(236, 232, 224), .1), 448, 272, 14, 5);
        b.pane(true, 358, 148, 8, 1.8, .12);
        b.pane(true, 451, 273, 8, 1.8, .12);
        b.begin();
        for (int i = 0; i <= 10; i++) b.line(cableX(i / 10.0), cableY(i / 10.0));
        b.stroke(b.lit(c(60, 66, 84), .2, .9), .5);
        city(b);
        b.pole(274, 270, 18, 352);
    }

    private static void redeemer(Brush b, double x, double y) {
        int k = c(240, 238, 230);
        double d = .08;
        b.two(c(200, 196, 186), x - 4, y - 6, 8, 8, d);
        b.poly(b.lit(dim(k, .84 + .16 * b.e.side), d), x - 3.6, y - 6, x - 2.6, y - 26, x + .2, y - 26, x + .2, y - 6);
        b.poly(b.lit(dim(k, 1 - .2 * b.e.side), d), x, y - 6, x, y - 26, x + 2.6, y - 26, x + 3.6, y - 6);
        b.poly(b.lit(k, d), x - 17, y - 24.6, x - 17, y - 22.4, x - 6, y - 20, x + 6, y - 20, x + 17, y - 22.4, x + 17, y - 24.6, x, y - 26.6);
        b.disc(b.lit(k, d), x, y - 28.6, 2.1, 2.7);
        if (!b.lamps()) return;
        b.poly(alpha(0xfffff8e6, b.e.lamp * .65), x - 3.6, y - 6, x - 2.6, y - 20, x - 17, y - 22.4, x - 17, y - 24.6, x - 2.6, y - 26.2, x - 1.9, y - 30.6, x + 1.9, y - 30.6, x + 2.6, y - 26.2, x + 17, y - 24.6, x + 17, y - 22.4, x + 2.6, y - 20, x + 3.6, y - 6);
        b.shine(x, y - 20, 46, c(255, 240, 206), .5 * b.e.lamp);
    }

    /** Along the bay, with the beach and its lamps. */
    private static void city(Brush b) {
        for (int i = 0; i < 64; i++) {
            double x = i < 44 ? 8 + i * 6.8 : 440 + (i - 44) * 7, h = 7 + 13 * rnd(i + 3);
            if (x > 298 && x < 440) continue;
            b.two(mix(c(246, 242, 232), c(232, 196, 166), rnd(i + 4)), x, 343 - h, 5.6, h + 4, .18);
            for (int l = 0; l < h / 4 - 1; l++) {
                b.pane(rnd(i * 3 + l + .8) < .62, x + .8, 345 - h + l * 4, 1.3, 1.8, .12);
                b.pane(rnd(i * 3 + l + 3) < .62, x + 3, 345 - h + l * 4, 1.3, 1.8, .12);
            }
        }
        b.begin();
        for (int x = 0; x <= 306; x += 10) b.line(x, 348 + 2 * sin(x * .02));
        b.stroke(b.lit(c(246, 228, 184), .08), 3.4);
        for (int i = 0; i < 34; i++) b.lamp(i * 9, 347 + 2 * sin(i * .18), 1);
        for (int i = 0; i < 9; i++) b.disc(b.lit(c(90, 134, 82), .12), 300 + i * 13, 349, 7, 4);
    }

    private static double cableX(double f) {
        return lerp(362, 452, f);
    }

    private static double cableY(double f) {
        return lerp(151, 275, f) + M.sin(PI * f) * 9;
    }

    @Override void part(Brush b, int i) {
        if (i == 0) {
            b.poly(b.lit(c(252, 250, 244), .05), 0, -1, 0, -15, 8, -1.6);
            b.poly(b.lit(c(240, 190, 70), .06), -1, -1.6, -1, -12, -5.4, -1.6);
            b.poly(b.lit(c(70, 64, 78), .06), -6, -.6, 9, -.6, 6.6, 1.6, -4.6, 1.6);
            return;
        }
        b.seg(b.lit(c(60, 66, 84), .1), .5, 0, 0, 0, 2.6);
        b.rect(b.lit(c(240, 196, 60), .06), -3.2, 2.6, 6.4, 4.2);
        b.pane(true, -2.5, 3.5, 5, 1.7, .12);
    }

    @Override void live(Live v) {
        for (int k = 0; k < 2; k++) {
            double f = .5 - .5 * M.cos((v.t / 60 + k * .5) * TAU);
            v.part(1, cableX(f), cableY(f));
        }
        v.glints(338, 440, 1000);
        v.glitter(340, 0, 600, 70, Light.WARMTH);
        v.flush();
        v.part(0, v.cross(1.2, 300, 620), 345);
        v.part(0, v.cross(-.8, 470, 620), 345, 0, -.7, .7, 1);
        v.birds(280, 170, 4);
    }
}
