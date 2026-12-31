package il.home.salon;

/** Savanna and acacias under the snowy summit, with a campfire after dark. Moving: a family of elephants. */
final class Kilimanjaro extends Place {
    private static final int ELEPHANT = 0, FLAME = 1;

    Kilimanjaro() {
        super("kilimanjaro", Cloths.TZ, 404, 282, 17, box(-13, -21, 20, -5), box(-4, -12, 4, 0));
    }

    private static double ridge(double x) {
        double u = Math.abs(x - 330) / (x < 330 ? 330 : 400);
        return 356 - 160 * pow(M.cl((float) (1 - pow(u, 1.25))), 1.55) - 14 * Math.exp(-pow((x - 330) / 70, 4)) + (rnd(Math.round(x / 9) + 5) - .5) * 2.4;
    }

    @Override void paint(Brush b) {
        mountain(b);
        b.veil(180, 288, 220, 12, .5);
        b.veil(560, 280, 200, 12, .5);
        b.ground(b.lit(c(176, 178, 128), .48), 324, 4, 1.2);
        for (int i = 0; i < 70; i++) b.disc(b.lit(c(104, 128, 92), .4), i * 15 + rnd(i) * 9, 328 + rnd(i + 1) * 4, 4 + 3 * rnd(i + 2), 2);
        b.ground(b.lit(c(226, 190, 106), .24), 336, 5, 3);
        acacia(b, 176, 350, 1.25);
        acacia(b, 214, 346, .7);
        acacia(b, 456, 346, 1);
        acacia(b, 508, 344, .6);
        acacia(b, 880, 352, .8);
        for (int i = 0; i < 110; i++) {
            double x = rnd(i + 20) * 1000, y = 344 + rnd(i + 21) * 24;
            b.seg(b.lit(c(206, 166, 84), .12), .8, x, y, x + b.bend(x / 1000) * 6 + rnd(i) * 2 - 1, y - 5 - 3 * rnd(i + 22));
        }
        if (b.lamps()) {
            b.seg(b.lit(c(92, 62, 48), 0), 1.6, 248, 350, 256, 348.6);
            b.poly(b.lit(c(206, 176, 130), .05), 268, 350, 279, 336, 290, 350);
            b.poly(alpha(c(255, 196, 110), b.e.lamp * .7), 276, 350, 279, 341, 282, 350);
        }
        b.pole(404, 282, 17, 352);
    }

    private static void mountain(Brush b) {
        int rock = c(112, 122, 150), white = c(250, 251, 255);
        b.poly(b.lit(c(128, 136, 160), .52), 560, 340, 612, 286, 624, 290, 640, 270, 652, 276, 664, 266, 690, 292, 760, 340);
        b.begin();
        for (int i = 0; i <= 95; i++) b.line(i * 9 - 60, ridge(i * 9 - 60));
        b.line(800, 400).line(-60, 400).close().fade(130, 0, 540, 0, new int[] {b.lit(dim(rock, .76 + .3 * b.e.side), .42), b.lit(dim(rock, 1.06 - .3 * b.e.side), .42)}, null);
        for (int i = 0; i < 26; i++) {
            double x = 90 + i * 19 + rnd(i) * 8, y = ridge(x) + 24 + rnd(i + 1) * 24, dx = (x - 330) * .16;
            b.seg(b.lit(dim(rock, .78), .42, .5), 1.4, x, y, x + dx * .5, y + 14, x + dx, y + 36 + 20 * rnd(i + 2));
        }
        // the ice: its upper edge is the ridge, its lower one ragged. Points 32 to 55 lie between x 226 and 436
        b.begin();
        for (int i = 32; i <= 55; i++) b.line(i * 9 - 60, ridge(i * 9 - 60));
        for (int i = 55; i >= 32; i--) {
            double x = i * 9 - 60, m = 1 - Math.abs(x - 331) / 106;
            b.line(x, ridge(x) + 3 + m * 13 + (-4 + 22 * pow(rnd(i - 32 + 640), 1.6) + 5 * sin((i - 32) * 1.9)) * Math.sqrt(Math.max(0, m)));
        }
        b.close().fade(226, 0, 436, 0, new int[] {b.lit(dim(white, .78 + .22 * b.e.side), .26), b.lit(dim(white, 1 - .22 * b.e.side), .26)}, null);
    }

    private static void acacia(Brush b, double x, double y, double s) {
        double l = b.bend(x / 1000) * 4 * s;
        int k = b.lit(c(92, 70, 56), .1);
        b.seg(k, 2.2 * s, x, y, x + s, y - 14 * s);
        for (int q : new int[] {-13, -5, 6, 14}) b.seg(k, 1.1 * s, x + s, y - 13 * s, x + q * s + l, y - 27 * s);
        double[][] crown = {{-10, 28, 14}, {9, 29, 15}, {0, 33, 17}, {-17, 26, 8}, {19, 26, 8}};
        for (double[] q : crown) b.disc(b.lit(mix(c(92, 122, 66), c(132, 152, 84), q[1] / 60), .1), x + q[0] * s + l, y - q[1] * s, q[2] * s, 3.6 * s);
    }

    /** An elephant facing right without legs and trunk, or a flame. */
    @Override void part(Brush b, int i) {
        if (i == FLAME) {
            b.poly(c(255, 140, 48), -3, 0, 0, -11, 3, 0);
            b.poly(c(255, 226, 130), -1.5, 0, 0, -6, 1.5, 0);
            return;
        }
        int k = b.lit(c(126, 120, 126), .08), dark = b.lit(c(98, 94, 102), .08);
        b.disc(k, .4, -12.4, 10.6, 7);
        b.disc(k, 11.4, -15.4, 4.8, 4.9);
        b.disc(dark, 8.6, -15, 3.4, 4.6);
        b.seg(dark, .8, -10, -14, -11.6, -7);
        b.seg(b.lit(c(250, 244, 226), .04), 1.1, 14.4, -11.6, 18.4, -9.4);
    }

    private static void elephant(Live v, double x, double y, double s, double o) {
        int k = v.e.lit(0xff7e787e, .08), dark = v.e.lit(0xff625e66, .08);
        double st = M.sin(v.t * 1.1 + o) * 1.5, tr = M.sin(v.t * .7 + o) * 1.6;
        v.push(x, y, 0, -s, s);
        v.seg(dark, 3.2, -6, -8, -6 + st, -1.6);
        v.seg(dark, 3.2, 4.4, -8, 4.4 - st, -1.6);
        v.seg(k, 3.4, -3.4, -8, -3.4 - st, -1.6);
        v.seg(k, 3.4, 7, -8, 7 + st, -1.6);
        v.seg(k, 2.4, 14.6, -14, 16.8, -8.8);
        v.seg(k, 2.1, 16.8, -8.8, 16.6 + tr, -2.8);
        v.part(ELEPHANT, 0, 0);
        v.pop();
    }

    @Override void live(Live v) {
        v.veil(330 + M.sin(v.t * .03) * 18, 264, 300, 14, .55);
        double x = (250 - v.t * .8) % 460;
        if (x < 0) x += 460;
        x += 110;
        elephant(v, x, 349, 1, 0);
        elephant(v, x + 27, 349, .86, 1.4);
        elephant(v, x + 48, 349.5, .52, 2.6);
        elephant(v, x + 70, 349, .94, 3.9);
        float lamp = v.e.lamp;
        if (lamp < .03f) return;
        double f = .8 + .2 * M.sin(v.t * 7) * M.sin(v.t * 4.3);
        v.part(FLAME, 252, 349, M.sin(v.t * 5) * 5, 1, f, lamp);
        v.shine(252, 346, 54 * f, 0xffff8c3c, .6 * lamp);
    }
}
