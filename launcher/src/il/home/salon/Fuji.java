package il.home.salon;

/** Mount Fuji over a lake, a pagoda and cherry trees. Moving: petals, the cap of cloud. */
final class Fuji extends Place {
    Fuji() {
        super("fuji", Cloths.JP, 274, 290, 17);
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(134, 156, 176), .62), 322, 12, .4);
        b.peak(330, 131, 362, 335, 335, 83, .3, .36, .16, 1.42, .1, 19, c(96, 112, 150));
        // the crater: the point of the cone is rubbed out
        b.begin().move(290, 120).line(370, 120).line(370, 157).line(345, 156).line(338, 158.5).line(329, 157.5).line(321, 159.5).line(314, 156.5).line(290, 157).close().erase();
        b.veil(200, 282, 170, 12, .5);
        b.veil(480, 294, 190, 13, .5);
        b.ground(b.lit(c(104, 132, 142), .46), 336, 10, 3);
        b.sea(341, c(126, 168, 196), .34);
        for (int i = 0; i < 34; i++) {
            double x = 300 + i * 7.5 + rnd(i + 6) * 5;
            if (rnd(i + 66) < .45) continue;
            b.rect(b.lit(c(196, 198, 200), .4), x, 337.5 - rnd(i) * 2, 2.6 + 2 * rnd(i + 8), 3.4);
            if (i % 2 == 1) b.lamp(x + 1.6, 338.5, .8);
        }
        b.ground(b.lit(c(72, 108, 92), .22), 362, 9, 1.9);
        b.poly(b.lit(c(64, 100, 84), .2), 90, 380, 126, 360, 170, 350, 215, 350, 256, 362, 290, 380);
        pagoda(b, 192, 354);
        b.pole(274, 290, 17, 366);
        double[][] trees = {{122, 352, 13}, {150, 344, 12}, {236, 346, 13}, {262, 354, 14}, {292, 362, 11}, {96, 362, 12}};
        for (double[] q : trees) cherry(b, q[0], q[1], q[2]);
    }

    private static void pagoda(Brush b, double x, double by) {
        int red = b.lit(c(196, 62, 48), .08), roof = b.lit(c(64, 74, 90), .08), wall = b.lit(c(244, 234, 214), .08);
        double[] posts = {-.62, -.22, .14, .54};
        for (int i = 0; i < 5; i++) {
            double w = 17 - i * 1.9, y = by - i * 16.4;
            b.rect(wall, x - w * .62, y - 12, w * 1.24, 12);
            for (double q : posts) b.rect(red, x + w * q, y - 12, w * .09, 12);
            b.rect(red, x - w * .76, y - 3, w * 1.52, 1.3);
            if (b.lamps()) {
                b.rect(alpha(c(255, 190, 100), b.e.lamp), x - w * .5, y - 9.4, w * .25, 6);
                b.rect(alpha(c(255, 190, 100), b.e.lamp), x + w * .26, y - 9.4, w * .25, 6);
            }
            b.begin().move(x - w * 1.42, y - 12.2).quad(x - w * .8, y - 13.6, x - w * .5, y - 18).line(x + w * .5, y - 18)
                    .quad(x + w * .8, y - 13.6, x + w * 1.42, y - 12.2).line(x + w * 1.3, y - 10.8).line(x - w * 1.3, y - 10.8).close().fill(roof);
            b.rect(red, x - w * 1.2, y - 11, w * 2.4, .9);
        }
        b.seg(roof, 1.1, x, by - 83, x, by - 105);
        for (int i = 0; i < 5; i++) b.seg(roof, .7, x - 2.2 + i * .25, by - 88 - i * 3, x + 2.2 - i * .25, by - 88 - i * 3);
        b.shine(x, by - 40, 70, c(255, 150, 80), .34 * b.e.lamp);
    }

    private static void cherry(Brush b, double x, double y, double s) {
        b.seg(b.lit(c(86, 62, 58), .1), 1.6, x, y + 18, x + 1, y + 3);
        for (int i = 0; i < 26; i++) {
            double a = rnd(i * 3 + x) * TAU, r = Math.sqrt(rnd(i * 5 + x)) * s;
            b.disc(b.lit(mix(c(240, 176, 196), c(255, 224, 232), rnd(i + x)), .06, .95), x + cos(a) * r * 1.5 + b.bend(x / 1000) * 3, y + sin(a) * r * .72, s * .36);
        }
    }

    @Override void live(Live v) {
        v.veil(332 + M.sin(v.t * .03) * 8, 149, 74, 7, .55 * (1 - v.e.grey * .5));
        for (int i = 0; i < 26; i++) {
            double f = (Live.rnd(i + 90) + v.drift * .012 * (.6 + Live.rnd(i + 91))) % 1;
            double x = 110 + f * 460, y = 332 + Live.rnd(i + 92) * 20 - M.sin(f * PI) * 44 + M.sin(v.air + i) * 5;
            v.push(x, y, (v.air * 1.3 + i) * M.DEG % 360, 1, 1);
            v.disc(v.e.lit(0xffffcedc, .03, .9 * M.sin(PI * f)), 0, 0, 1.25, .65);
            v.pop();
        }
    }
}
