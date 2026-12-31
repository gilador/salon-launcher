package il.home.salon;

/** The Matterhorn above a village; lit chalets at night. Moving: a cable car, snow off the summit, mist. */
final class Alps extends Place {
    Alps() {
        super("alps", Cloths.CH, 350, 292, 20);
    }

    @Override void paint(Brush b) {
        int rock = Brush.ROCK;
        b.peak(70, 232, 372, 150, 130, 11, .55, .62, .8);
        b.peak(520, 246, 372, 130, 150, 23, .55, .62, .8);
        b.peak(700, 276, 372, 130, 140, 31, .62, .62, .8);
        b.peak(900, 286, 372, 150, 160, 37, .62, .62, .8);
        b.peak(185, 206, 376, 130, 140, 47, .38, .6, 1);
        b.peak(432, 222, 376, 120, 130, 53, .38, .6, 1);
        // the one you recognise: a tall leaning horn
        b.peak(312, 136, 380, 118, 136, 64, .22, .66, 1, 1.16, .3, 11, rock);
        // wooded foothills with a dusting of snow
        b.ground(b.lit(c(92, 124, 122), .42), 334, 16, 2.2);
        for (int i = 0; i < 80; i++) {
            b.pine(i * 12.6 + rnd(i) * 8, 345 + 7 * sin(i * .34) + rnd(i + 9) * 4, 9 + rnd(i + 5) * 6, b.lit(mix(c(58, 96, 92), c(214, 228, 234), i % 4 > 0 ? .06 : .35), .36));
        }
        b.ground(b.lit(c(222, 232, 240), .24), 352, 9, .6);
        for (int i = 0; i < 13; i++) {
            double x = 214 + i * 17 + rnd(i + 3) * 8, y = 355 + 4 * sin(i * 1.3), s = .8 + .35 * rnd(i + 8);
            b.rect(b.lit(c(150, 104, 74), .16), x - 4 * s, y - 6 * s, 8 * s, 7 * s);
            b.poly(b.lit(c(244, 247, 252), .12), x - 6 * s, y - 5.4 * s, x, y - 10.5 * s, x + 6 * s, y - 5.4 * s);
            if (!b.lamps()) continue;
            b.rect(warm(b.e.lamp), x - 2.2 * s, y - 4 * s, 1.5 * s, 2 * s);
            b.rect(warm(b.e.lamp), x + .8 * s, y - 4 * s, 1.5 * s, 2 * s);
            b.shine(x, y - 2, 11, c(255, 176, 90), .22 * b.e.lamp);
        }
        // the church
        b.rect(b.lit(c(236, 232, 226), .14), 306, 339, 6, 18);
        b.poly(b.lit(c(120, 66, 58), .12), 305, 339.5, 309, 325, 313, 339.5);
        b.lamp(309, 344, 1.1);
        b.pole(350, 292, 20, 360);
        b.begin();
        for (int i = 0; i <= 10; i++) b.line(cableX(i / 10.0), cableY(i / 10.0));
        b.stroke(b.lit(c(60, 66, 84), .3, .8), .45);
    }

    private static double cableX(double f) {
        return lerp(404, 466, f);
    }

    private static double cableY(double f) {
        return lerp(350, 262, f) + M.sin(PI * f) * 7;
    }

    @Override void live(Live v) {
        for (int i = 0; i < 9; i++) {
            double f = (v.t * .05 + i / 9.0) % 1;
            v.disc(v.e.lit(0xffffffff, .2, .26 * M.sin(PI * f) * (1 - .5 * v.e.night)), 314 + f * (26 + v.s.wind * 22), 137 - f * 5 + M.sin(f * 6 + i) * 1.5, 2 + f * 6, 1 + f * 2.4);
        }
        double dr = M.sin(v.t * .035);
        v.veil(250 + dr * 26, 268, 120, 13, .5);
        v.veil(430 - dr * 30, 286, 150, 14, .45);
        int steel = v.e.lit(0xff3c4254, .2), red = v.e.lit(0xffce4236, .12), glass = v.e.lamp > .1f ? warm(v.e.lamp) : v.e.lit(0xffd2e6f0, .1);
        for (int k = 0; k < 2; k++) {
            double f = .5 - .5 * M.cos((v.t / 70 + k * .5) * TAU), x = cableX(f), y = cableY(f);
            v.seg(steel, .5, x, y, x, y + 3);
            v.rect(red, x - 2.6, y + 3, 5.2, 4);
            v.rect(glass, x - 2, y + 3.8, 4, 1.5);
        }
    }
}
