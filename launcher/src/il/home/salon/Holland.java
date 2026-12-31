package il.home.salon;

/** Windmills by a canal, among rows of tulips. Moving: the sails, a cyclist, light on the water. */
final class Holland extends Place {
    private static final double Y = 322;
    /** x, y, size, first angle, distance; back to front. */
    private static final double[][] MILL = {{452, Y + 8, .46, 2, .36}, {190, Y + 12, .78, 1.2, .24}, {320, 350, 1.5, .4, .08}};
    private static final int BIKE = 3;

    Holland() {
        super("holland", Cloths.NL, 404, 284, 17, sails(0), sails(1), sails(2), box(-10, -21, 10, 1));
    }

    private static float[] sails(int i) {
        double r = 56 * MILL[i][2];
        return box(-r, -r, r, r);
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(140, 168, 140), .56), 318, 2, 1);
        for (int i = 0; i < 70; i++) b.disc(b.lit(c(104, 140, 108), .5), i * 15 + rnd(i) * 8, 319 + rnd(i + 1) * 2, 5 + 4 * rnd(i + 2), 4);
        // a village and its church, far off
        b.two(c(196, 140, 112), 516, Y - 34, 8, 34, .46);
        b.poly(b.lit(c(110, 118, 134), .46), 515, Y - 34, 520, Y - 58, 525, Y - 34);
        for (int i = 0; i < 9; i++) {
            double x = 536 + i * 17;
            b.two(c(206, 150, 120), x, Y - 9, 13, 10, .44);
            b.poly(b.lit(c(176, 92, 70), .44), x - 1, Y - 9, x + 6.5, Y - 17, x + 14, Y - 9);
            b.pane(rnd(i) < .8, x + 5, Y - 6, 2.4, 3, .3);
        }
        b.rect(b.lit(c(124, 170, 92), .2), 0, Y, 1000, 78);
        // tulips in rows that meet at the horizon
        int[] tulip = {c(226, 52, 60), c(250, 206, 66), c(240, 120, 160), c(250, 244, 236), c(238, 132, 50), c(150, 70, 150)};
        for (int i = 0; i < 34; i++) {
            double x0 = -900 + i * 62, x1 = x0 + 40;
            if (row(x1, 346) < 395) continue;
            b.poly(b.lit(tulip[i % 6], .12), row(x0, Y + 2), Y + 2, row(x1, Y + 2), Y + 2, row(x1, 372), 372, row(x0, 372), 372);
        }
        b.poly(b.lit(c(104, 158, 190), .18), 388, Y + 1, 402, Y + 1, 330, 400, 40, 400);
        for (double[] q : MILL) mill(b, q[0], q[1], q[2], q[3] < 1, q[4]);
        b.pole(404, 284, 17, 352);
    }

    private static double row(double x, double y) {
        return 560 + (x - 560) * ((y - Y + 2) / 50);
    }

    private static void mill(Brush b, double x, double y, double s, boolean near, double d) {
        int thatch = c(124, 92, 70), white = b.lit(c(240, 236, 224), d);
        b.push(x, y, 0, s, s);
        b.two(c(184, 96, 72), -15, -20, 30, 22, d);
        b.pane(true, -9, -14, 5, 7, d);
        b.pane(true, 5, -14, 5, 7, d);
        b.rect(b.lit(c(70, 104, 84), d), -2.4, -12, 5, 14);
        for (int q = -1; q <= 1; q += 2) b.poly(b.lit(dim(thatch, q < 0 ? .72 + .34 * b.e.side : 1.06 - .34 * b.e.side), d), 0, -20, q * 15, -20, q * 8, -78, 0, -78);
        b.rect(white, -22, -24, 44, 2);
        for (int i = 0; i < 9; i++) b.seg(white, .7, -21 + i * 5.2, -24, -21 + i * 5.2, -29);
        b.seg(white, .9, -22, -29, 22, -29);
        b.pane(near, -1.6, -44, 3.4, 5, d);
        b.pane(near, -1.6, -62, 3.4, 5, d);
        b.begin().move(-9.6, -77).quad(-8, -92, 1, -92).quad(10, -91, 9.6, -77).close().fill(b.lit(c(90, 66, 56), d));
        b.pop();
        b.shine(x, y - 10 * s, 34 * s, c(255, 190, 110), .26 * b.e.lamp);
    }

    @Override void part(Brush b, int n) {
        if (n == BIKE) {
            int k = b.lit(c(44, 48, 62), .06), coat = b.lit(c(214, 82, 62), .05);
            b.ring(k, .8, -5, -3.6, 3.6);
            b.ring(k, .8, 5, -3.6, 3.6);
            b.seg(k, .9, -5, -3.6, -1.4, -8.6, 3.6, -8.6, 5, -3.6);
            b.seg(k, .9, 3.6, -8.6, 3.4, -11);
            b.seg(coat, 2.7, -1.4, -10.4, .4, -15.4);
            b.seg(coat, 1.1, .4, -14.6, 3.4, -11.4);
            b.disc(b.lit(c(222, 170, 134), .05), 1.2, -18.4, 1.9);
            b.lamp(5.6, -8, 1);
            return;
        }
        double s = MILL[n][2], d = MILL[n][4];
        for (int i = 0; i < 4; i++) {
            b.push(0, 0, i * 90, s, s);
            b.seg(b.lit(c(96, 70, 56), d), 1.6, 0, 0, 0, -54);
            b.rect(b.lit(c(250, 244, 230), d, .86), 1, -53, 9, 42);
            b.begin();
            for (int k = 0; k < 8; k++) b.move(0, -53 + k * 6).line(10, -53 + k * 6);
            b.move(10, -53).line(10, -11).move(5.5, -53).line(5.5, -11).stroke(b.lit(c(120, 88, 68), d), .6);
            b.pop();
        }
        b.disc(b.lit(c(196, 62, 52), d), 0, 0, 2.6 * s);
    }

    @Override void live(Live v) {
        float shine = .12f + .2f * v.e.day + .2f * v.e.night * (1 - v.e.grey);
        for (int i = 0; i < 26; i++) {
            float f = Live.rnd(i + 3);
            double y = Y + 3 + f * 40, u = (y - Y) / 56, l = lerp(388, 130, u), r = lerp(402, 350, u);
            v.spark(0xfffffaec, shine * (.6 + .4 * M.sin(v.t * .9 + i)), lerp(l, r - 14, Live.rnd(i + 4)), y, 5 + 8 * f, .8);
        }
        v.flush();
        for (int i = 0; i < 3; i++) v.part(i, MILL[i][0], MILL[i][1] - 83 * MILL[i][2], (v.air * .26 + MILL[i][3]) * M.DEG % 360, 1, 1, 1);
        // someone cycling home along the dyke
        double x = v.cross(5, 430, 640), r = v.t * 3;
        int leg = v.e.lit(0xff3c4c78, .06);
        v.seg(leg, 1.5, x - 1.6, 339, x + 1.6, 342);
        v.seg(leg, 1.5, x + 1.6, 342, x + M.cos(r) * 1.6, 345.4 + M.sin(r) * 1.6);
        v.part(BIKE, x, 349);
        v.shine(x + 7, 341, 10, 0xfffff0c8, .5 * v.e.lamp);
    }
}
