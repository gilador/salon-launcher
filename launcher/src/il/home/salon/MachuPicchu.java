package il.home.salon;

/** Terraces and roofless houses under the green peak. Moving: mist, a llama. */
final class MachuPicchu extends Place {
    MachuPicchu() {
        super("machu", Cloths.PE, 470, 274, 17);
    }

    @Override void paint(Brush b) {
        int green = c(92, 136, 80), far = c(118, 150, 136);
        b.peak(60, 226, 372, 190, 190, 501, .62, -1, .8, 1, .18, 9, far);
        b.peak(520, 214, 372, 190, 190, 509, .62, -1, .8, 1, .18, 9, far);
        b.peak(760, 262, 372, 190, 190, 515, .62, -1, .8, 1, .18, 9, far);
        b.peak(940, 280, 372, 180, 180, 521, .62, -1, .8, 1, .18, 9, far);
        b.veil(420, 290, 220, 22, .5);
        b.rock(238, 222, 372, 58, 533, .34, c(132, 134, 116), green, .9, .8, 0);
        b.rock(336, 124, 376, 102, 541, .24, c(138, 138, 120), green, 1.25, .9, -12);
        b.veil(300, 262, 120, 11, .25);
        // terraces stepping down, each with its stone wall
        for (int k = 0; k < 6; k++) {
            double y = 318 + k * 7, x0 = 130 - k * 18, x1 = 500 + k * 22;
            edge(b.begin(), k, y, x0, x1).line(x1 + 30, 392).line(x0 - 30, 392).close().fill(b.lit(mix(c(124, 166, 84), c(96, 142, 76), k / 5.0), .16));
            edge(b.begin(), k, y, x0, x1).stroke(b.lit(c(188, 180, 162), .12), 2.4);
            for (int i = 0; x0 + i * 10 <= x1; i++) b.rect(b.lit(c(136, 128, 114), .12, .6), x0 + i * 10 + rnd(i + k) * 6, terrace(x0 + i * 10, k, y, x0, x1) - 1, .7, 2);
        }
        for (int i = 0; i < 13; i++) {
            double x = 196 + i % 7 * 36 + rnd(i + 3) * 12, y = (i < 7 ? 320 : 337) - 6 * sin((x - 120) / 400 * PI), w = 17 + 6 * rnd(i + 4);
            b.two(c(198, 190, 170), x, y - 9, w, 10, .12, .7);
            b.poly(b.lit(c(206, 198, 178), .12), x, y - 8.6, x + w * .35, y - 16.5, x + w * .7, y - 8.6);
            for (int n = 0; n < 2; n++) {
                double q = n == 0 ? 3.6 : w * .62;
                b.poly(b.lit(c(84, 80, 74), .12), x + q - .4, y, x + q, y - 5.4, x + q + 2.6, y - 5.4, x + q + 3, y);
            }
        }
        for (int i = 0; i < 5; i++) b.shine(214 + i * 60, 332, 18, c(255, 180, 96), .26 * b.e.lamp);
        b.pole(470, 274, 17, 346);
    }

    private static double terrace(double x, int k, double y, double x0, double x1) {
        return y + 3.4 * sin(x * .016 + k * .5) - 7 * sin((x - x0) / (x1 - x0) * PI);
    }

    private static Brush edge(Brush b, int k, double y, double x0, double x1) {
        for (double x = x0; x <= x1; x += 10) b.line(x, terrace(x, k, y, x0, x1));
        return b;
    }

    @Override void live(Live v) {
        v.veil(300 - M.sin(v.t * .028) * 26, 262, 120, 11, .4);
        v.veil(440 + M.sin(v.t * .04) * 24, 296, 130, 12, .45);
        // grazing, and now and then looking up
        double x = 410 + M.sin(v.t * .02) * 14, y = 340, n = M.sm(M.sin(v.t * .22) * 2 + .4f), hx = x - 6.4 - 2 * (1 - n), hy = lerp(y - 3, y - 17, n);
        int k = v.e.lit(0xfff4ead6, .05);
        v.seg(k, 1.2, x - 4, y - 6, x - 4, y);
        v.seg(k, 1.2, x - 2.6, y - 6, x - 2.6, y);
        v.seg(k, 1.2, x + 2.6, y - 6, x + 2.6, y);
        v.seg(k, 1.2, x + 4, y - 6, x + 4, y);
        v.disc(k, x, y - 7.6, 5.8, 3.1);
        v.seg(k, 2.2, x - 4.6, y - 9, hx + .6, hy);
        v.disc(k, hx - .8, hy - .6, 2.1, 1.4);
        v.seg(k, .8, hx, hy - 1, hx + .4, hy - 3.6);
        v.rect(v.e.lit(0xffc43e48, .05), x - 2, y - 10.8, 5, 3);
    }
}
