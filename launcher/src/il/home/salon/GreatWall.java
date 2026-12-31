package il.home.salon;

/** The Great Wall winding over the ridges, its watchtowers lit after dark. Moving: mist, birds. */
final class GreatWall extends Place {
    GreatWall() {
        super("wall", Cloths.CN, 306, 164, 17);
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(124, 152, 150), .66), 268, 30, .9);
        b.veil(300, 296, 260, 16, .55);
        b.ground(b.lit(c(112, 148, 124), .5), 292, 28, 2.7);
        b.veil(560, 314, 240, 14, .5);
        double[] far = {640, 330, 570, 296, 520, 308, 470, 262, 420, 272, 380, 226, 340, 238};
        run(b, far, 2, 4, .44);
        b.veil(400, 306, 190, 12, .45);
        b.poly(b.lit(c(92, 134, 86), .24), 540, 410, 470, 330, 340, 238, 306, 206, 284, 226, 262, 244, 244, 240, 226, 232, 204, 254, 180, 282, 140, 312, 80, 340, -10, 352, -10, 410);
        for (int i = 0; i < 90; i++) {
            double x = 20 + rnd(i + 71) * 430, y = x < 180 ? lerp(352, 284, x / 180) : x < 306 ? lerp(284, 212, (x - 180) / 126) : lerp(212, 330, (x - 306) / 164);
            b.disc(b.lit(leaf(i + 73), .22), x, y + 10 + rnd(i + 75) * (360 - y), 3 + 3 * rnd(i + 76), 2.8);
        }
        double[] near = {340, 238, 306, 206, 262, 244, 226, 232, 180, 282, 236, 304, 320, 298, 392, 322, 470, 336, 560, 352};
        run(b, near, 4.4, 9.5, .2);
        b.pole(306, 164, 17, 196);
        for (int i = 0; i < 60; i++) {
            double x = i * 17 + rnd(i) * 9;
            b.disc(b.lit(mix(c(70, 112, 72), c(206, 128, 60), rnd(i + 3) < .3 ? .75 : .1), .14), x, 358 + rnd(i + 4) * 8, 7 + 5 * rnd(i + 5), 7);
        }
    }

    /** Green, or here and there an autumn red. */
    private static int leaf(int i) {
        return mix(c(74, 118, 74), c(206, 132, 66), rnd(i) < .24 ? .8 : rnd(i + 1) * .2);
    }

    /** The wall along a line of points, growing from s0 to s1, with a tower at every second point. */
    private static void run(Brush b, double[] pts, double s0, double s1, double d) {
        int legs = pts.length / 2 - 1, n = legs * 10 + 1;
        double[] px = new double[n], py = new double[n], s = new double[n];
        for (int i = 0; i < n; i++) {
            int j = Math.min(i / 10, legs - 1);
            double t = (i - j * 10) / 10.0;
            px[i] = lerp(pts[j * 2], pts[j * 2 + 2], t);
            py[i] = lerp(pts[j * 2 + 1], pts[j * 2 + 3], t * t * (3 - 2 * t));
            s[i] = lerp(s0, s1, i / (double) n);
        }
        b.begin();
        for (int i = 0; i < n; i++) b.line(px[i], py[i] + s[i] * .4);
        b.line(px[n - 1] + 60, 410).line(px[0] - 60, 410).close().fill(b.lit(c(92, 134, 86), d + .04));
        for (int i = 0; i < 150; i++) {
            int j = (int) (rnd(i + s0 * 9) * n);
            b.disc(b.lit(leaf(i + 33), d), px[j] + rnd(i + 35) * 24 - 12, py[j] + s[j] + rnd(i + 31) * (372 - py[j]), 3 + 3 * rnd(i + 36), 2.8);
        }
        for (int i = 0; i < n - 1; i++) {
            double q = s[i], x = px[i], y = py[i], x1 = px[i + 1], y1 = py[i + 1];
            b.poly(b.lit(c(200, 184, 154), d), x, y - q * .55, x1, y1 - q * .55, x1, y1 + q * .7, x, y + q * .7);
            b.poly(b.lit(c(232, 218, 190), d), x, y - q * .75, x1, y1 - q * .75, x1, y1 - q * .2, x, y - q * .2);
            if (i % 2 == 0) b.rect(b.lit(c(226, 210, 180), d), x, y - q * 1.15, q * .36, q * .5);
            if (b.lamps() && i % 5 == 2) b.disc(warm(b.e.lamp * (1 - d)), x, y - q * .5, .9);
        }
        for (int j = 1; j < legs; j += 2) {
            double x = pts[j * 2], y = pts[j * 2 + 1], q = s[j * 10] * 1.35;
            b.two(c(216, 198, 164), x - q * 1.1, y - q * 2.5, q * 2.2, q * 3.4, d);
            for (int k = 0; k < 4; k++) b.rect(b.lit(c(226, 210, 180), d), x - q * 1.25 + k * q * .7, y - q * 2.95, q * .42, q * .55);
            b.rect(b.lit(c(190, 170, 136), d), x - q * 1.25, y - q * 2.5, q * 2.5, q * .24);
            for (int k = -1; k <= 1; k++) b.door(b.glass(true, c(84, 72, 64), d, 1), x + k * .66 * q - q * .15, y - q * 1.5, q * .3, q * .55);
            b.shine(x, y - q, q * 4, c(255, 184, 96), .32 * b.e.lamp);
        }
    }

    @Override void live(Live v) {
        v.veil(640 - M.sin(v.t * .026) * 30, 300, 170, 13, .5);
        v.veil(60 + M.sin(v.t * .03) * 24, 300, 130, 12, .35);
        v.birds(480, 190, 3);
    }
}
