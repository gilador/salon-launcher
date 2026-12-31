package il.home.salon;

/** Rock chimneys and hot-air balloons, which land and glow after dark and in the rain. */
final class Cappadocia extends Place {
    private static final int[][] DYE = {{0xffce3a32, 0xfffad66e}, {0xff3470b0, 0xfff6f2e6}, {0xfff09634, 0xffb02e3c}, {0xff609860, 0xfff8e28c}, {0xff84549e, 0xfff4b8c4}};
    /** x, y, size, colours. */
    private static final double[][] BALLOON = {{318, 150, 19, 0}, {212, 196, 14, 1}, {424, 196, 15, 2}, {266, 246, 9.5, 3}, {486, 250, 9, 4}, {160, 262, 7.5, 2}, {372, 262, 8, 1}, {560, 212, 8, 0}, {118, 206, 9, 3}, {640, 300, 5, 4}};

    Cappadocia() {
        super("cappadocia", Cloths.TR, 300, 282, 17, boxes());
    }

    private static float[][] boxes() {
        float[][] q = new float[BALLOON.length][];
        for (int i = 0; i < q.length; i++) {
            double r = BALLOON[i][2];
            q[i] = box(-r, -r, r, r * 1.82);
        }
        return q;
    }

    /** 1 when they fly, 0 when they are moored. */
    private static float up(Light e) {
        return M.sm((e.day - .28f) * 1.8f) * (1 - M.cl(e.rain * 3));
    }

    private static double moored(int i) {
        return 334 - BALLOON[i][2] * 1.75 + i % 3 * 4;
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(214, 176, 150), .6), 306, 12, 1.4);
        b.peak(700, 268, 372, 170, 190, 401, .62, .3, .3, 1, .18, 9, c(170, 150, 150));
        b.ground(b.lit(c(222, 186, 146), .46), 322, 10, 3.4);
        for (int i = 0; i < 17; i++) chimney(b, 24 + i * 34 + rnd(i + 3) * 16, 342, 22 + 24 * rnd(i + 4), 9 + 5 * rnd(i + 5), i * 7, .42);
        if (up(b.e) <= 0) {
            for (int i = 0; i < BALLOON.length; i++) {
                b.push(BALLOON[i][0], moored(i), 0, 1, 1);
                part(b, i);
                b.pop();
            }
        }
        b.ground(b.lit(c(226, 190, 146), .3), 346, 5, .8);
        double[][] near = {{158, 62, 17}, {200, 88, 22}, {246, 54, 17}, {352, 50, 16}, {392, 76, 21}, {436, 60, 18}, {476, 46, 15}};
        for (double[] q : near) chimney(b, q[0], 360, q[1], q[2], (int) q[0], .2);
        b.pole(300, 282, 17, 360);
        for (int i = 0; i < 22; i++) b.disc(b.lit(c(128, 140, 92), .2), 150 + i * 18 + rnd(i) * 9, 356 + rnd(i + 1) * 3, 3.4 + 2 * rnd(i + 2), 2.6);
    }

    private static void chimney(Brush b, double x, double y, double h, double w, int s, double d) {
        int stone = c(232, 196, 152);
        for (int n = -1; n <= 1; n += 2) {
            b.begin();
            for (int i = 0; i <= 8; i++) {
                double t = i / 8.0;
                b.line(x + n * w * (.4 + .6 * pow(t, 1.35)) * (1 + .1 * (rnd(s + i) - .5)), y - h * (1 - t));
            }
            b.line(x + w * .15, y).line(x + w * .05, y - h).close().fill(b.lit(dim(stone, n < 0 ? .68 + .32 * b.e.side : 1 - .32 * b.e.side), d));
        }
        for (int i = 1; i < 4; i++) b.seg(b.lit(c(188, 140, 108), d, .6), .7, x - w * (.3 + .18 * i), y - h * (.86 - .22 * i), x + w * (.3 + .16 * i), y - h * (.84 - .22 * i));
        b.poly(b.lit(c(128, 98, 86), d), x - w * .66, y - h * .96, x - w * .5, y - h * 1.04, x - w * .12, y - h - w * .62, x + w * .16, y - h - w * .58, x + w * .52, y - h * 1.03, x + w * .64, y - h * .95);
        if (w <= 9) return;
        double[][] windows = {{-.22, .5}, {.16, .36}, {-.3, .22}, {.3, .62}};
        for (double[] q : windows) b.disc(b.glass(rnd(s + q[0] * 9) < .75, c(96, 66, 58), d, 1), x + q[0] * w, y - h * q[1], 1.5, 2.4);
    }

    @Override void part(Brush b, int i) {
        double r = BALLOON[i][2], d = .06 + (20 - r) * .022;
        int[] dye = DYE[(int) BALLOON[i][3]];
        b.begin().move(-r * .24, r * 1.28).cubic(-r * .6, r * .8, -r, r * .5, -r, 0).arc(0, 0, r, r, PI, TAU).cubic(r, r * .5, r * .6, r * .8, r * .24, r * 1.28).close();
        b.fill(b.lit(dye[0], d));
        b.clip();
        for (int q = -1; q <= 1; q++) b.disc(b.lit(dye[1], d), q * .66 * r, r * .1, r * .17, r * 1.25);
        double far = b.e.side > .5 ? r : -r;
        b.begin().move(-r, -r).line(r, -r).line(r, r * 1.4).line(-r, r * 1.4).close().fade(far, 0, far * -.1, 0, new int[] {0x421e143c, 0x1e143c}, null);
        b.pop();
        for (int q = -1; q <= 1; q += 2) b.seg(b.lit(c(90, 70, 60), d), .35, q * r * .22, r * 1.28, q * r * .13, r * 1.56);
        b.rect(b.lit(c(126, 84, 56), d), -r * .17, r * 1.55, r * .34, r * .24);
    }

    @Override void live(Live v) {
        // moored balloons belong to the still picture, behind the nearest rocks, until it is painted again
        boolean moored = up(v.painted()) <= 0;
        float up = moored ? 0 : up(v.e), lamp = v.e.lamp;
        for (int i = 0; i < BALLOON.length; i++) {
            double[] q = BALLOON[i];
            double r = q[2], x = q[0] + up * (M.sin(v.t * .03 + i * 2) * 16 + M.sin(v.t * .011 + i) * 10), y = lerp(moored(i), q[1] + M.sin(v.t * .05 + i * 1.7) * 7, up);
            if (!moored) v.part(i, x, y);
            if (lamp < .03f) continue;
            double p = .5 + .5 * M.sin(v.t * .9 + i * 2.3), fire = lamp * (.55 + .45 * p * p * p);
            v.shine(x, y + r * .55, r * 1.15, 0xffffd28c, .9 * fire);
            v.shine(x, y + r * .4, r * 2.6, 0xffffaa50, .34 * fire);
        }
    }
}
