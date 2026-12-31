package il.home.salon;

/** Big Ben, telling the living room's time, and the Thames. Moving: the wheel, buses on the bridge, a boat. */
final class London extends Place {
    private static final double B = 340, CLOCK = 304;
    private static final int WHEEL = 0, BUS = 1, BOAT = 2;

    London() {
        super("london", Cloths.GB, 491.5, B - 146, 17, box(-72, -72, 72, 72), box(-1, -19, 24, -4), box(-15, -6, 17, 3));
    }

    @Override void paint(Brush b) {
        int st = c(214, 184, 132);
        for (int i = 0; i < 64; i++) {
            double x = i * 16 + rnd(i) * 8, h = 12 + 18 * rnd(i + 3);
            b.two(c(170, 168, 172), x, B - h, 12 + 7 * rnd(i + 4), h + 2, .56);
            for (int k = 0; k < 3; k++) b.pane(rnd(i * 5 + k) < .6, x + 2 + k * 4, B - h + 4 + 5 * rnd(k + i), 1.5, 2, .5);
        }
        // the Shard, far off
        b.poly(b.lit(c(176, 200, 218), .5), 552, B, 563, B - 92, 574, B);
        b.poly(b.lit(c(140, 164, 190), .5), 563, B, 563, B - 92, 574, B);
        int steel = b.lit(c(236, 240, 246), .2);
        b.seg(steel, 2, 186, 258, 160, B + 2);
        b.seg(steel, 2, 186, 258, 212, B + 2);
        b.shine(186, 258, 99, c(255, 90, 150), .14 * b.e.lamp);
        b.sea(B, c(104, 128, 132), .24);
        parliament(b, st);
        bigBen(b, st);
        b.pole(491.5, B - 146, 17, B - 104);
        // the bridge
        for (int i = 0; i < 7; i++) {
            double x = i * 41 - 8;
            b.begin().move(x, B - 5).line(x + 41, B - 5).line(x + 41, B + 13).line(x + 36, B + 13);
            for (int k = 1; k <= 12; k++) b.line(x + 20.5 + 15.5 * cos(k * PI / 12), B + 13 - 13 * sin(k * PI / 12));
            b.line(x, B + 13).close().fill(b.lit(c(112, 140, 118), .1));
        }
        b.rect(b.lit(c(140, 166, 146), .08), -5, B - 7, 287, 2.6);
        for (int i = 0; i < 8; i++) {
            double x = i * 41 - 8;
            b.seg(b.lit(c(80, 100, 86), .08), .9, x, B - 6, x, B - 16);
            b.lamp(x, B - 17, 1.5);
            b.shine(x, B - 17, 9, c(255, 220, 150), .4 * b.e.lamp);
        }
    }

    private static void spire(Brush b, double x, double w, double y, double h, double d) {
        b.poly(b.lit(c(150, 136, 120), d), x - w, y, x, y - h, x + w, y);
    }

    private static void parliament(Brush b, int st) {
        double d = .16;
        b.two(st, 322, B - 38, 176, 40, d, .9);
        for (int i = 0; i < 30; i++) {
            double x = 324 + i * 5.8;
            b.seg(b.lit(c(170, 138, 96), d, .8), .8, x, B - 38, x, B);
            b.poly(b.lit(st, d), x - 1, B - 37, x, B - 45, x + 1, B - 37);
            for (int l = 0; l < 3; l++) b.pane(rnd(i * 3 + l) < .6, x + 1.8, B - 33 + l * 11, 2.2, 6, .12);
        }
        b.two(st, 392, B - 62, 15, 26, d);
        spire(b, 399.5, 8.5, B - 62, 30, d);
        for (int x = 350; x <= 442; x += 92) {
            b.two(st, x, B - 56, 10, 20, d);
            spire(b, x + 5, 6, B - 56, 16, d);
        }
        b.two(st, 478, B - 104, 27, 106, d);
        for (int l = 0; l < 7; l++) for (int i = 0; i < 3; i++) b.pane(rnd(l * 5 + i) < .45, 481.6 + i * 7.4, B - 98 + l * 13.6, 4, 8.6, .12);
        for (int x = 478; x <= 505; x += 27) {
            b.two(st, x - 2.4, B - 112, 4.8, 114, d);
            spire(b, x, 2.8, B - 112, 10, d);
        }
    }

    private static void bigBen(Brush b, int st) {
        double x = CLOCK, d = .08, y = B - 130.5, tip = B - 196;
        int line = b.lit(c(172, 138, 94), d, .7), slate = c(92, 104, 110);
        b.two(st, x - 11, B - 118, 22, 120, d);
        for (int q = -2; q <= 2; q++) b.seg(line, .8, x + q * 3.5, B - 114, x + q * 3.5, B - 2);
        for (int l = 0; l < 9; l++) b.seg(line, .6, x - 11, B - 110 + l * 12, x + 11, B - 110 + l * 12);
        b.two(dim(st, 1.05), x - 13, B - 144, 26, 27, d);
        b.disc(b.lit(c(54, 72, 104), .05), x, y, 11);
        b.disc(b.lamps() ? mix(c(244, 240, 226), c(255, 246, 206), b.e.lamp) : b.lit(c(248, 244, 232), .03), x, y, 9.4);
        b.shine(x, y, 38, c(255, 236, 180), .5 * b.e.lamp);
        for (int i = 0; i < 12; i++) {
            double a = i * TAU / 12;
            b.seg(c(60, 64, 84), .7, x + sin(a) * 7.8, y - cos(a) * 7.8, x + sin(a) * 9, y - cos(a) * 9);
        }
        b.poly(b.lit(slate, d), x - 13.6, B - 144, x - 8, B - 158, x + 8, B - 158, x + 13.6, B - 144);
        b.two(st, x - 8, B - 166, 16, 8.4, d);
        for (int q = -6; q <= 2; q += 4) b.rect(b.lamps() ? alpha(c(255, 226, 150), b.e.lamp) : b.lit(c(80, 80, 90), d), x + q, B - 164.5, 3.2, 6);
        b.poly(b.lit(slate, d), x - 9, B - 166, x, tip, x + 9, B - 166);
        b.poly(b.lit(dim(slate, .75), d), x, B - 166, x, tip, x + 9, B - 166);
        b.seg(b.lit(c(232, 196, 96), .05), 1.1, x, tip + 2, x, tip - 8);
        for (int q = -12; q <= 12; q += 24) b.poly(b.lit(st, d), x + q - 1.6, B - 144, x + q, B - 153, x + q + 1.6, B - 144);
    }

    @Override void part(Brush b, int n) {
        if (n == WHEEL) {
            int k = b.lit(c(236, 240, 246), .2), thin = b.lit(c(236, 240, 246), .2, .6);
            double r = 66;
            b.ring(k, 1.5, 0, 0, r);
            b.ring(thin, .6, 0, 0, r - 4);
            for (int i = 0; i < 32; i++) b.seg(thin, .6, 0, 0, cos(i * TAU / 32) * r, sin(i * TAU / 32) * r);
            b.disc(k, 0, 0, 3.4);
            for (int i = 0; i < 32; i++) {
                double x = cos(i * TAU / 32) * (r + 3), y = sin(i * TAU / 32) * (r + 3);
                b.disc(b.lit(c(206, 224, 240), .14), x, y, 2.2);
                if (b.lamps()) b.disc(alpha(c(255, 130, 170), b.e.lamp * .9), x, y, 1.5);
            }
            if (b.lamps()) b.ring(alpha(c(255, 96, 150), b.e.lamp * .75), 1.7, 0, 0, r);
        } else if (n == BUS) {
            b.rect(b.lit(c(206, 38, 40), .04), 0, -18.5, 23, 11.5);
            b.rect(b.lit(c(240, 236, 226), .05), 0, -13.4, 23, .8);
            for (int i = 0; i < 5; i++) {
                b.pane(true, 1.6 + i * 4.3, -17.4, 3.2, 3, .12);
                b.pane(true, 1.6 + i * 4.3, -12, 3.2, 3, .12);
            }
            b.disc(b.lit(c(30, 30, 38), .04), 5, -7, 1.8);
            b.disc(b.lit(c(30, 30, 38), .04), 18, -7, 1.8);
        } else {
            b.poly(b.lit(c(40, 56, 88), .06), -14, -2, 16, -2, 13, 2, -12, 2);
            b.rect(b.lit(c(248, 248, 246), .06), -10, -5.6, 21, 3.6);
            for (int i = 0; i < 6; i++) b.pane(true, -8.6 + i * 3.2, -4.8, 1.9, 1.8, .12);
        }
    }

    private static void hand(Live v, double turn, double l, double w) {
        double y = B - 130.5, a = turn * TAU;
        v.seg(0xff1e2234, w, CLOCK, y, CLOCK + M.sin(a) * l, y - M.cos(a) * l);
    }

    @Override void live(Live v) {
        v.part(WHEEL, 186, 258, v.t * .02 * M.DEG % 360, 1, 1, 1);
        hand(v, v.e.hour % 12 / 12, 5, 1.4);
        hand(v, v.e.hour % 1, 7.8, .9);
        // buses pass behind the parapet and the clock tower
        v.clip(-10, B - 30, 290, B - 6.8);
        double x = (60 + v.t * 3.4) % 330;
        v.part(BUS, x - 40, B);
        x = (210 - v.t * 2.8) % 330;
        v.part(BUS, (x < 0 ? x + 330 : x) - 40, B);
        v.pop();
        v.glints(B + 6, 290, 1000);
        v.glitter(B, 290, 560, 50, Light.WARMTH);
        v.flush();
        x = v.cross(1.8, 420, 600);
        if (x > 300) v.part(BOAT, x, B + 5, 0, 1, 1, M.sm((float) (x - 300) / 14));
    }
}
