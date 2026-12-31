package il.home.salon;

import android.graphics.Path;

/** The Opera House, its shells in slow colours at night, and the Harbour Bridge. Moving: a ferry, traffic. */
final class Sydney extends Place {
    private static final double B = 336, X = 440, SHELF = B - 7;
    /** Where each shell stands, its width, height and the way it faces, back to front. */
    private static final double[][] SHELL = {{X + 4, 27, 30, 1}, {X - 8, 36, 48, 1}, {X - 28, 38, 40, 1}, {X - 44, 32, 27, 1}, {X - 34, 20, 22, -1}, {X + 46, 15, 17, -1}};
    private static final int[] HUE = {5, 4, 3, 2, 1, 6};
    private final Path[] sail = new Path[SHELL.length], mouth = new Path[SHELL.length];

    Sydney() {
        super("sydney", Cloths.AU, 217, B - 131, 17, box(-21, -15, 21, 3));
        for (int i = 0; i < SHELL.length; i++) {
            float x = (float) SHELL[i][0], y = (float) SHELF, h = (float) SHELL[i][2], w = (float) (SHELL[i][1] * SHELL[i][3]);
            sail[i] = new Path();
            sail[i].moveTo(x, y);
            sail[i].quadTo(x + w * .12f, y - h * .72f, x + w, y - h);
            sail[i].quadTo(x + w * .98f, y - h * .4f, x + w * .62f, y);
            sail[i].close();
            mouth[i] = new Path();
            mouth[i].moveTo(x + w * .62f, y);
            mouth[i].quadTo(x + w * .98f, y - h * .4f, x + w, y - h);
            mouth[i].quadTo(x + w * 1.12f, y - h * .35f, x + w * .86f, y);
            mouth[i].close();
        }
    }

    @Override void paint(Brush b) {
        int[] tones = {c(176, 190, 204), c(204, 196, 186), c(150, 170, 192)};
        for (int i = 0; i < 46; i++) {
            double x = i * 22 + rnd(i) * 8, h = 8 + 70 * bell((x - 250) / 110) * (.4 + .7 * rnd(i + 3)) + 8 * rnd(i + 2);
            b.two(tones[i % 3], x, B - h, 13 + 6 * rnd(i + 4), h + 2, .52);
            for (int a = 0; a < 4; a++) for (int l = 0; l < h / 6 - 1; l++) b.pane(rnd(i * 7 + a + l * 3) < .45, x + 1.6 + a * 3.4, B - h + 3 + l * 6, 1.6, 2.4, .45);
        }
        // Sydney Tower
        b.two(c(214, 190, 120), 290.4, B - 112, 3.2, 112, .44);
        b.two(c(232, 196, 96), 286, B - 122, 12, 9, .44);
        b.seg(b.lit(c(200, 200, 206), .44), .8, 292, B - 122, 292, B - 144);
        b.ground(b.lit(c(108, 140, 108), .42), 334, 3, 2);
        b.sea(B, c(36, 110, 158), .2);
        bridge(b);
        b.pole(217, B - 131, 17, B - 107);

        double y = B + 7;
        b.two(c(206, 180, 156), X - 62, y - 9, 124, 14, .1, .9);
        b.two(c(222, 200, 178), X - 52, y - 14, 104, 6, .1, .9);
        for (int i = 0; i < SHELL.length; i++) {
            double x = SHELL[i][0], w = SHELL[i][1] * SHELL[i][3], h = SHELL[i][2];
            b.shape(sail[i], b.lit(mix(c(250, 248, 242), c(196, 206, 222), (w > 0 ? b.e.side : 1 - b.e.side) * .5), .05));
            b.shape(mouth[i], b.lit(c(134, 110, 96), .08));
            b.seg(b.lit(c(210, 214, 222), .05, .7), .5, x + w * .2, SHELF - h * .2, x + w * .8, SHELF - h * .74);
        }
    }

    private static double high(double t) {
        return B - 46 - 62 * sin(PI * t);
    }

    private static double low(double t) {
        return B - 20 - 72 * pow(Math.max(0, sin(PI * t)), .9);
    }

    private static void bridge(Brush b) {
        double x0 = 92, x1 = 342;
        int n = 26, k = b.lit(c(96, 110, 126), .2), stone = c(214, 196, 164);
        b.begin();
        for (int i = 0; i <= n; i++) b.line(lerp(x0, x1, i / (double) n), high(i / (double) n));
        b.stroke(k, 2.4);
        if (b.lamps()) b.stroke(warm(b.e.lamp * .5), 1);
        b.begin();
        for (int i = 0; i <= n; i++) b.line(lerp(x0, x1, i / (double) n), low(i / (double) n));
        b.stroke(k, 2.8);
        for (int i = 0; i < n; i++) {
            double t = i / (double) n, u = (i + 1) / (double) n, x = lerp(x0, x1, t);
            b.seg(k, .9, x, high(t), x, low(t));
            b.seg(k, .7, x, low(t), lerp(x0, x1, u), high(u));
            if (low(t) < B - 36) b.seg(k, .7, x, low(t), x, B - 34);
        }
        b.rect(k, 20, B - 35, 390, 4.6);
        b.rect(b.lit(c(130, 142, 156), .2), 20, B - 37, 390, 1.6);
        for (int i = 0; i < 4; i++) {
            b.rect(b.lit(c(150, 150, 152), .24), 30 + i * 18, B - 31, 2.6, 32);
            b.rect(b.lit(c(150, 150, 152), .24), 358 + i * 16, B - 31, 2.6, 32);
        }
        for (double x : new double[] {x0 - 14, x0 - 5, x1, x1 + 9}) {
            b.two(stone, x, B - 66, 8, 68, .18);
            b.rect(b.lit(c(230, 214, 184), .18), x - .8, B - 68, 9.6, 3);
        }
        for (int i = 0; i < 30; i++) b.lamp(24 + i * 13, B - 38.4, .8);
    }

    @Override void part(Brush b, int n) {
        b.poly(b.lit(c(36, 112, 78), .05), -20, -3.4, 20, -3.4, 17, 1.6, -17, 1.6);
        b.rect(b.lit(c(248, 220, 120), .05), -16, -7.6, 32, 4.2);
        b.rect(b.lit(c(248, 232, 170), .05), -10, -11, 20, 3.4);
        b.rect(b.lit(c(36, 112, 78), .05), -3, -14.6, 6, 3.6);
        for (int i = 0; i < 9; i++) b.pane(true, -14.4 + i * 3.3, -6.6, 2, 2, .12);
    }

    private static int hue(double t, int i) {
        double q = (t * .03 + i * .13) * TAU;
        return M.rgb((int) (150 + 105 * M.cos(q)), (int) (150 + 105 * M.cos(q - TAU / 3)), (int) (150 + 105 * M.cos(q - TAU * 2 / 3)));
    }

    @Override void live(Live v) {
        float lamp = v.e.lamp;
        int day = v.e.lit(0xffe6e8ec, .1);
        for (int way = -1; way <= 1; way += 2) {
            int k = lamp > .03f ? alpha(way > 0 ? 0xfffff0ce : 0xffff5a46, lamp) : day;
            for (int i = 0; i < 5; i++) {
                double x = (v.t * 7 * way + i * 83 + (way > 0 ? 30 : 0)) % 390;
                v.rect(k, (x < 0 ? x + 390 : x) + 20, B - 39, 2.6, 1.4);
            }
        }
        if (lamp > .03f) {
            int warm = alpha(0xffdaaa61, lamp);
            for (int i = 0; i < SHELL.length; i++) {
                v.shape(sail[i], alpha(hue(v.t, HUE[i]), lamp * .78));
                v.shape(mouth[i], warm);
            }
            v.shine(X, B - 23, 80, hue(v.t, 2), .22 * lamp);
        }
        v.glints(B + 6, 0, 1000);
        v.glitter(B + 12, 60, 560, 70, Light.WARMTH);
        v.flush();
        v.part(0, v.cross(2, 300, 620), B + 13);
        v.birds(400, 220, 4);
    }
}
