package il.home.salon;

/** Domes, the bell tower and the Doge's Palace on the lagoon. Moving: gondolas, lamplight in the water. */
final class Venice extends Place {
    private static final double B = 341;

    Venice() {
        super("venice", Cloths.IT, 446, 274, 17, box(-21, -19, 23, 3));
    }

    private static void house(Brush b, double x, double w, double h, int i, double d) {
        int[] hues = {c(222, 150, 120), c(236, 196, 140), c(206, 116, 96), c(240, 222, 190), c(226, 170, 150)};
        b.two(hues[i % 5], x, B - h, w, h + 2, d, .8);
        b.poly(b.lit(c(176, 96, 74), d), x - .8, B - h, x + w * .2, B - h - 4, x + w * .8, B - h - 4, x + w + .8, B - h);
        int n = Math.max(2, (int) (w / 5));
        for (int a = 0; a < n; a++) {
            for (int l = 0; l < (int) (h / 9); l++) b.door(b.glass(rnd(i * 17 + a * 3 + l * 7) < .55, c(84, 82, 100), d, .8), x + (a + .5) * w / n - 1.2, B - h + 4.2 + l * 9, 2.4, 4);
        }
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(150, 160, 176), .66), 328, 3, 1);
        b.sea(334, c(70, 140, 146), .24);
        double x = -4;
        int i = 0;
        for (; x < 205; i++) {
            double w = 16 + 12 * rnd(i + 2);
            house(b, x, w, 24 + 20 * rnd(i + 3), i, .24);
            x += w;
        }
        for (x = 560; x < 1000; i++) {
            double w = 15 + 12 * rnd(i + 2);
            house(b, x, w, 14 + 13 * rnd(i + 3), i, .5);
            x += w;
        }
        basilica(b);
        campanile(b);
        palace(b);
        salute(b);
        b.pole(446, 274, 17, B + 4);
        for (int p : new int[] {186, 196, 452, 462}) {
            for (int k = 0; k < 6; k++) b.rect(b.lit(k % 2 == 1 ? c(250, 248, 242) : c(60, 104, 160), .06), p, B - 9 + k * 3.4, 1.9, 3.5);
            b.disc(b.lit(c(236, 196, 96), .04), p + .95, B - 10, 1.4);
        }
    }

    private static void basilica(Brush b) {
        int w = c(238, 232, 222), gold = c(226, 186, 96);
        double d = .16;
        b.two(w, 206, B - 24, 74, 26, d);
        for (int k = 0; k < 5; k++) {
            double x = 214 + k * 14.5;
            b.door(b.lit(c(124, 92, 72), d), x - 4, B - 10, 8, 12);
            b.cap(b.lit(gold, d), x, B - 20.5, 5, 5);
            if (b.lamps()) b.door(alpha(c(255, 196, 96), b.e.lamp * .8), x - 3, B - 9, 6, 11);
            b.poly(b.lit(w, d), x - 6, B - 24, x, B - 31, x + 6, B - 24);
        }
        double[][] domes = {{218, 8}, {268, 8}, {243, 11}};
        for (double[] q : domes) {
            b.onion(q[0], B - 27, q[1], q[1] * 1.75, c(150, 164, 170), d);
            b.seg(b.lit(gold, d), .8, q[0], B - 27 - q[1] * 1.7, q[0], B - 34 - q[1] * 1.8);
            b.disc(b.lit(gold, d), q[0], B - 34 - q[1] * 1.8, .9);
        }
        b.shine(243, B - 20, 50, c(255, 190, 100), .3 * b.e.lamp);
    }

    private static void campanile(Brush b) {
        double x = 300;
        int k = c(190, 96, 70);
        b.two(k, x - 10, B - 122, 20, 124, .12);
        for (int q = -6; q <= 6; q += 4) b.seg(b.lit(c(150, 70, 54), .14, .6), .8, x + q, B - 118, x + q, B);
        b.two(c(240, 234, 222), x - 11.5, B - 140, 23, 19, .1);
        for (int q = 0; q < 3; q++) b.door(b.glass(true, c(92, 84, 90), .1, 1), x - 7 + q * 4.7, B - 134, 4.4, 11);
        b.two(k, x - 9.5, B - 152, 19, 12, .12);
        b.poly(b.lit(c(112, 150, 132), .12), x - 10.5, B - 152, x, B - 190, x + .5, B - 152);
        b.poly(b.lit(c(84, 122, 108), .12), x + 10.5, B - 152, x, B - 190, x, B - 152);
        b.seg(b.lit(c(244, 204, 96), .05), 1.6, x, B - 190, x, B - 198);
        b.shine(x, B - 134, 44, c(255, 204, 120), .4 * b.e.lamp);
    }

    private static void palace(Brush b) {
        double x0 = 318, w = 112, d = .12;
        b.two(c(238, 200, 186), x0, B - 46, w, 28, d, .9);
        for (int r = 0; r < 4; r++) for (int k = 0; k < 18; k++) if ((r + k) % 2 == 1) b.rect(b.lit(c(222, 170, 158), d, .7), x0 + k * w / 18, B - 45 + r * 6.6, w / 18, 6.6);
        for (int k = 0; k < 7; k++) {
            double x = x0 + 10 + k * 15.4;
            b.begin().move(x - 3.4, B - 24).line(x - 3.4, B - 33).quad(x - 3, B - 38, x, B - 41).quad(x + 3, B - 38, x + 3.4, B - 33).line(x + 3.4, B - 24).close().fill(b.glass(rnd(k + 4) < .7, c(92, 78, 92), d, 1));
        }
        b.rect(b.lit(c(246, 240, 230), d), x0, B - 19, w, 21);
        for (int k = 0; k < 20; k++) b.door(b.lamps() ? alpha(c(255, 190, 100), b.e.lamp * .85) : b.lit(c(110, 96, 108), d), x0 + 1.4 + k * 5.6, B - 15, 3, 5);
        for (int k = 0; k < 13; k++) b.door(b.lamps() ? alpha(c(255, 180, 90), b.e.lamp * .85) : b.lit(c(96, 82, 96), d), x0 + 1.8 + k * 8.6, B - 5, 5, 7);
        for (int k = 0; k < 22; k++) b.poly(b.lit(c(250, 246, 238), d), x0 + k * 5.1, B - 46, x0 + 2.5 + k * 5.1, B - 51, x0 + 5.1 + k * 5.1, B - 46);
    }

    /** Santa Maria della Salute, across the canal. */
    private static void salute(Brush b) {
        double x = 490, d = .24;
        int w = c(240, 238, 234), lead = c(178, 190, 198);
        b.two(w, x - 26, B - 24, 52, 26, d);
        b.poly(b.lit(w, d), x - 13, B - 24, x, B - 34, x + 13, B - 24);
        b.door(b.lamps() ? warm(b.e.lamp * .8) : b.lit(c(110, 104, 118), d), x - 5, B - 14, 10, 16);
        b.two(w, x - 17, B - 42, 34, 18, d);
        b.dome(x, B - 42, 17.5, 23, lead, d);
        b.two(w, x - 3.4, B - 72, 6.8, 9, d);
        b.dome(x, B - 72, 3.6, 6, lead, d);
        b.dome(x + 25, B - 30, 8, 11, lead, d);
        b.two(w, x + 17, B - 31, 16, 10, d);
        b.shine(x, B - 44, 44, c(255, 210, 150), .26 * b.e.lamp);
    }

    /** A gondola and its gondolier; the oar is live. */
    @Override void part(Brush b, int n) {
        b.begin().move(-20, -6).quad(-14, 1.6, 0, 1.6).quad(14, 1.6, 20, -8).line(21.4, -8).quad(18, -1, 14, -1.6).line(-13, -1.6).close().fill(b.lit(c(28, 28, 38), .06));
        b.rect(b.lit(c(186, 42, 48), .05), -4, -3.4, 9, 2);
        b.seg(b.lit(c(28, 28, 38), .06), 1.6, -12, -2, -11.6, -8);
        b.seg(b.lit(c(246, 244, 238), .05), 2.6, -11.6, -8, -11, -13);
        b.disc(b.lit(c(222, 170, 134), .05), -10.8, -16, 1.7);
        b.rect(b.lit(c(236, 204, 120), .05), -13.6, -17.8, 5.6, 1.1);
        b.lamp(18, -9, 1);
    }

    private static void gondola(Live v, double speed, double y, double s, double from) {
        double w = M.sin(v.t * 1.1 + from);
        v.push(v.cross(speed, from, 640), y, M.sin(v.t * .8 + from) * 1.7, speed < 0 ? -s : s, s);
        v.part(0, 0, 0);
        v.seg(v.e.lit(0xff966e4c, .05), .7, -9 + w, -14, -17 - w * 2, 2);
        v.pop();
    }

    @Override void live(Live v) {
        v.glints(B, 0, 1000);
        v.glitter(B, 10, 560, 80, Light.WARMTH);
        v.flush();
        gondola(v, 1.5, 344, 1, 300);
        gondola(v, -1.1, 341, .8, 560);
        v.birds(400, 220, 3);
    }
}
