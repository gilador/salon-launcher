package il.home.salon;

import java.util.Arrays;
import java.util.Comparator;

/** White houses and blue domes on the cliff, lit over the sea at night. Moving: a windmill, sails, gulls. */
final class Santorini extends Place {
    Santorini() {
        super("santorini", Cloths.GR, 279, 236, 17, box(-8, -19, 11, 3), box(-17.5, -17.5, 17.5, 17.5));
    }

    private static double top(double x) {
        return 262 + x * .055 + 7 * sin(x * .021 + 1) + (x > 330 ? pow((x - 330) / 90, 2) * 46 : 0);
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(122, 138, 160), .6), 309, 7, 2, 560, 1000);
        b.sea(316, c(52, 124, 176), .2);
        cliff(b);
        houses(b);
        dome(b, 142, 1.25);
        dome(b, 236, 1.6);
        dome(b, 318, 1.1);
        b.pole(279, 236, 17, top(279) + 6);
        double x = 374, y = top(374) + 4;
        b.poly(b.lit(c(252, 250, 246), .06), x - 8, y + 4, x - 6.4, y - 17, x + 6.4, y - 17, x + 8, y + 4);
        b.poly(b.lit(c(186, 200, 222), .06), x + 2.5, y + 4, x + 2, y - 17, x + 6.4, y - 17, x + 8, y + 4);
        b.poly(b.lit(c(146, 104, 74), .08), x - 8, y - 16.6, x, y - 26, x + 8, y - 16.6);
        b.rect(b.glass(true, c(70, 112, 160), .1, 1), x - 1.4, y - 10, 2.6, 4);
    }

    /** Bands of volcanic rock. */
    private static void cliff(Brush b) {
        int[] k = {c(188, 128, 102), c(150, 92, 80), c(176, 122, 98), c(124, 82, 78), c(158, 110, 92)}, o = {0, 16, 30, 46, 62};
        for (int n = 0; n < 5; n++) {
            b.begin();
            for (int i = 0; i * 8 - 5 <= 432; i++) {
                double x = i * 8 - 5;
                b.line(x + o[n] * .12, Math.min(400, top(x) + (rnd(x + 9) - .5) * 3 + o[n] + (n > 0 ? (rnd(i + n * 50) - .5) * 7 : 0)));
            }
            b.line(436 + o[n] * .1, 400).line(-5, 400).close().fill(b.lit(k[n], .24));
        }
        for (int i = 0; i < 40; i++) {
            double x = rnd(i + 31) * 400, y = top(x) + 18 + rnd(i + 32) * 50;
            b.seg(b.lit(c(96, 60, 62), .24, .4), .7, x, y, x + 3, y + 7 + 8 * rnd(i));
        }
    }

    private static void houses(Brush b) {
        final double[][] h = new double[120][];
        for (int i = 0; i < 120; i++) {
            double x = 4 + rnd(i + 300) * 372;
            h[i] = new double[] {x, top(x) + 2 + i % 4 * 8.5 + rnd(i + 301) * 3, 9 + 8 * rnd(i + 302), 8 + 6 * rnd(i + 303), i};
        }
        Arrays.sort(h, new Comparator<double[]>() {
            @Override public int compare(double[] p, double[] q) {
                return Double.compare(p[1], q[1]);
            }
        });
        for (double[] q : h) {
            double x = q[0], y = q[1], w = q[2], t = q[3];
            int i = (int) q[4], tone = rnd(i + 304) < .14 ? (i % 2 == 1 ? c(244, 206, 190) : c(250, 226, 176)) : c(252, 250, 246);
            b.rect(b.lit(tone, .1), x, y - t, w * .64, t);
            b.rect(b.lit(mix(tone, c(150, 170, 206), .42 - .2 * (1 - b.e.side)), .1), x + w * .64, y - t, w * .36, t);
            if (rnd(i + 305) < .3) b.cap(b.lit(tone, .1), x + w * .32, y - t, w * .32, w * .26);
            int glass = b.glass(rnd(i + 306) < .62, c(70, 112, 160), .1, 1);
            b.rect(glass, x + w * .2, y - t * .62, 1.9, 3);
            if (w > 13) b.rect(glass, x + w * .43, y - t * .62, 1.9, 3);
        }
    }

    private static void dome(Brush b, double x, double s) {
        double y = top(x) + 6;
        int white = b.lit(c(252, 250, 246), .08);
        b.rect(white, x - 10 * s, y - 11 * s, 20 * s, 14 * s);
        b.rect(b.lit(c(190, 204, 226), .08), x + 4 * s, y - 11 * s, 6 * s, 14 * s);
        b.cap(b.lit(c(44, 104, 186), .06), x, y - 11 * s, 8.4 * s, 9 * s);
        b.push(x - 3 * s, y - 14.5 * s, 28, 1, 1);
        b.disc(b.lit(c(120, 168, 226), .06, .7), 0, 0, 1.6 * s, 3 * s);
        b.pop();
        b.seg(white, .9, x, y - 20 * s, x, y - 25 * s);
        b.seg(white, .9, x - 1.6 * s, y - 23.2 * s, x + 1.6 * s, y - 23.2 * s);
        b.rect(b.glass(true, c(60, 90, 140), .1, 1), x - 1.4 * s, y - 6 * s, 2.8 * s, 6 * s);
        b.shine(x, y - 8 * s, 30 * s, c(255, 190, 110), .3 * b.e.lamp);
        if (s < 1.5) return;
        // a small belfry
        double q = x + 15 * s;
        b.rect(white, q - 4, y - 24, 3, 27);
        b.rect(white, q + 2, y - 24, 3, 27);
        b.cap(white, q + .5, y - 24, 4.5, 4.5);
        b.rect(white, q - 4, y - 13, 9, 16);
        b.disc(b.lit(c(140, 110, 70), .08), q + .5, y - 20, 1.5, 2);
    }

    @Override void part(Brush b, int i) {
        if (i == 0) {
            b.poly(b.lit(c(250, 248, 242), .08), 0, -1, 0, -17, 9, -1.6);
            b.poly(b.lit(c(232, 232, 232), .1), -1, -1.6, -1, -14, -6, -1.6);
            b.poly(b.lit(c(70, 64, 78), .1), -7, -.6, 9.5, -.6, 7, 2, -5, 2);
            b.lamp(0, -17, .8);
            return;
        }
        for (int n = 0; n < 10; n++) {
            double a = n * TAU / 10, X = cos(a) * 16, Y = sin(a) * 16;
            b.seg(b.lit(c(110, 82, 66), .08), .6, 0, 0, X, Y);
            b.poly(b.lit(c(250, 244, 232), .04, .92), X, Y, cos(a) * 6, sin(a) * 6, cos(a + .34) * 14, sin(a + .34) * 14);
        }
    }

    @Override void live(Live v) {
        v.glints(316, 425, 1000);
        v.flush();
        // the boats come out from behind the cliff
        v.clip(408, 280, 1000, 360);
        sail(v, 1.5, 328, 1, 430);
        sail(v, -.9, 323, .7, 860);
        v.pop();
        v.part(1, 374, top374 - 18, v.air * .42 * M.DEG % 360, 1, 1, 1);
        if (v.e.day <= .3f || v.e.rain >= .2f) return;
        int k = v.e.lit(0xfffafafa, .05, v.e.day);
        for (int i = 0; i < 4; i++) v.bird(k, v.t * .11 + i * 1.9, 470, 262 + i * 8, 46 + i * 13, 12, i);
    }

    private static final double top374 = top(374) + 4;

    private static void sail(Live v, double speed, double y, double s, double from) {
        double x = (from + v.t * speed) % 1100;
        if (x < 0) x += 1100;
        v.part(0, x - 40, y, M.sin(v.t * .7 + from) * 3, speed < 0 ? -s : s, s, 1);
    }
}
