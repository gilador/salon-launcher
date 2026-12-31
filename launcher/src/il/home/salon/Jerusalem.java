package il.home.salon;

import java.util.Arrays;
import java.util.Comparator;

/** The Old City: the golden dome over the walls, lit in amber after dark. Moving: birds. */
final class Jerusalem extends Place {
    Jerusalem() {
        super("jerusalem", Cloths.IL, 158, 240, 18);
    }

    private static final int STONE = 0xffecd6ac;

    @Override void paint(Brush b) {
        // the Mount of Olives behind
        b.ground(b.lit(c(190, 184, 146), .52), 300, 12, .2);
        for (int i = 0; i < 60; i++) {
            double x = i * 17 + rnd(i) * 9;
            b.disc(b.lit(c(112, 130, 96), .5), x, 312 - 6 * sin(x * .011 + .2) + rnd(i + 1) * 12, 3.4 + 2 * rnd(i + 2), 2.6);
        }
        b.two(STONE, 442.4, 254, 7.2, 52, .44);
        b.poly(b.lit(c(150, 140, 130), .44), 441.4, 254, 446, 234, 450.6, 254);
        b.shine(446, 262, 20, c(255, 200, 120), .3 * b.e.lamp);

        double[][] h = new double[150][];
        for (int i = 0; i < 150; i++) h[i] = new double[] {rnd(i + 800) * 1000, 314 + rnd(i + 801) * 30, 13 + 12 * rnd(i + 802), 13 + 10 * rnd(i + 803), i};
        Arrays.sort(h, new Comparator<double[]>() {
            @Override public int compare(double[] p, double[] q) {
                return Double.compare(p[1], q[1]);
            }
        });
        homes(b, h, 300, 328);
        dome(b, 318, 318);
        homes(b, h, 328, 346);
        citadel(b, 168);
        b.pole(158, 240, 18, 293);
        walls(b);
        double[][] cypress = {{222, 1}, {230, 1.3}, {388, 1.1}, {520, 1}, {528, .8}};
        for (double[] q : cypress) {
            double x = q[0], s = q[1];
            b.begin().move(x - 4 * s, 346).quad(x - 5 * s, 326, x + b.bend(x / 1000) * 5, 346 - 36 * s).quad(x + 5 * s, 326, x + 4 * s, 346).close().fill(b.lit(c(66, 96, 72), .1));
        }
    }

    private static void homes(Brush b, double[][] all, double from, double to) {
        for (double[] q : all) {
            double x = q[0], y = q[1], w = q[2], h = q[3], d = .44 - (y - 314) * .009;
            if (y < from || y >= to) continue;
            int i = (int) q[4], k = mix(STONE, c(214, 184, 140), rnd(i + 805));
            b.two(k, x, y - h, w, h + 6, d, .66);
            if (rnd(i + 806) < .35) b.dome(x + w * .45, y - h, w * .3, w * .26, mix(k, c(250, 244, 228), .4), d);
            else if (rnd(i + 806) < .5) b.poly(b.lit(c(196, 112, 82), d), x - .6, y - h, x + w * .3, y - h - 4, x + w * .8, y - h - 4, x + w + .6, y - h);
            for (int n = 0; n < 2; n++) b.door(b.glass(rnd(i * 3 + n) < .6, c(104, 92, 92), d * .5, 1), x + 2.4 + n * 5, y - h + 4, 2, 3.4);
        }
    }

    private static void dome(Brush b, double x, double y) {
        double d = .1, w = 39, h = 27, top = y - h, by = y - h - 13;
        int tile = c(64, 122, 158), tile2 = c(72, 134, 170), trim = b.lit(c(236, 208, 128), d), gold = c(250, 196, 62);
        b.two(c(240, 228, 196), x - 60, y - 2, 120, 14, d + .06, .9);
        for (int k = 0; k < 4; k++) for (int o = -54; o <= 40; o += 94) b.door(b.lit(c(150, 130, 110), d + .06), x + o + k * 4.4, y + 2, 2.8, 6);
        b.rect(b.lit(dim(tile, .76 + .24 * b.e.side), d), x - w, top, w - 17, h);
        b.rect(b.lit(tile2, d), x - 17, top, 34, h);
        b.rect(b.lit(dim(tile, 1 - .24 * b.e.side), d), x + 17, top, w - 17, h);
        b.rect(b.lit(c(244, 236, 214), d), x - w, y - 9, 2 * w, 9);
        b.rect(trim, x - w, top - 1.4, 2 * w, 2);
        for (int k = 0; k < 9; k++) b.door(b.lamps() ? alpha(mix(c(90, 120, 150), Light.WARMTH, .8), b.e.lamp) : b.lit(c(226, 232, 226), d), x - 34.6 + k * 8.1, y - 19, 4, 8);
        b.two(tile2, x - 22, by, 44, 12, d);
        for (int k = 0; k < 8; k++) b.rect(trim, x - 20.4 + k * 5.4, by + 2, 2.4, 7);
        for (int s = -1; s <= 1; s += 2) {
            b.begin().move(x, by).line(x + s * 22.6, by).cubic(x + s * 25, by - 20, x + s * 11, by - 31, x, by - 34).close().fill(b.lit(dim(gold, s < 0 ? .72 + .32 * b.e.side : 1.04 - .32 * b.e.side), .04));
        }
        for (double q : new double[] {-.66, -.34, 0, .34, .66}) b.begin().move(x + q * 22, by).quad(x + q * 23, by - 22, x, by - 34).stroke(b.lit(c(206, 146, 40), .05, .5), .6);
        b.disc(b.lit(c(255, 244, 206), .02, .75), x + (b.e.side > .5 ? -9 : 9), by - 17, 3.2, 7);
        b.seg(b.lit(gold, .04), 1, x, by - 33, x, by - 41);
        b.ring(b.lit(gold, .04), .8, x, by - 43.4, 2.2);
        if (!b.lamps()) return;
        b.begin().move(x - 22.6, by).cubic(x - 25, by - 20, x - 11, by - 31, x, by - 34).cubic(x + 11, by - 31, x + 25, by - 20, x + 22.6, by).close().fill(alpha(c(255, 190, 70), b.e.lamp * .62));
        b.shine(x, by - 14, 84, c(255, 190, 84), .42 * b.e.lamp);
    }

    /** The Tower of David. */
    private static void citadel(Brush b, double x) {
        b.two(STONE, x - 24, 296, 30, 56, .12);
        for (int k = 0; k < 6; k++) b.rect(b.lit(STONE, .12), x - 24 + k * 5.2, 292.4, 3.2, 4);
        b.two(STONE, x + 10, 262, 10, 88, .12);
        b.rect(b.lit(c(214, 190, 146), .12), x + 7.6, 268, 14.8, 3);
        b.dome(x + 15, 262, 5, 7, c(236, 226, 200), .12);
        b.pane(true, x + 13.8, 276, 2.2, 5, .12);
        b.pane(true, x + 13.8, 290, 2.2, 5, .12);
        b.pane(true, x - 14, 308, 3, 6, .12);
    }

    private static double wall(double x) {
        return 338 + 4 * sin(x * .012 + 1);
    }

    private static void walls(Brush b) {
        int k = c(230, 204, 156);
        b.begin().move(0, 400);
        for (int i = 0; i <= 125; i++) {
            double x = i * 8, y = wall(x) - (i % 2 == 1 ? 3.6 : 0);
            b.line(x, y).line(x + 7.9, y);
        }
        b.line(1000, 400).close().fill(b.lit(k, .1));
        for (int i = 0; i < 260; i++) {
            double x = rnd(i + 900) * 1000;
            b.rect(b.lit(c(196, 166, 120), .1, .55), x, wall(x) + 3 + rnd(i + 901) * 28, 5 + 4 * rnd(i + 902), .7);
        }
        for (int x : new int[] {236, 404, 470, 820, 930}) {
            b.two(k, x, wall(x) - 11, 24, 60, .08);
            for (int n = 0; n < 4; n++) b.rect(b.lit(k, .08), x + n * 6.8, wall(x) - 14.6, 3.8, 4);
        }
        for (int i = 0; b.lamps() && i < 24; i++) b.shine(i * 43 + 10, wall(i * 43 + 10) + 13, 30, c(255, 170, 74), .34 * b.e.lamp);
    }

    @Override void live(Live v) {
        v.birds(400, 216, 5);
    }
}
