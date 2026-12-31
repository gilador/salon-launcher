package il.home.salon;

/** Three pyramids, floodlit after dark. Moving: a caravan of camels, dust. */
final class Giza extends Place {
    Giza() {
        super("giza", Cloths.EG, 402, 264, 17, box(-9, -15, 5, -2), box(-9, -15, 5, -2), box(-9, -15, 5, -2));
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(226, 192, 140), .5), 322, 7, 1.1);
        pyramid(b, 470, 334, 92, 112, false, .36, 5);
        pyramid(b, 318, 340, 122, 166, true, .26, 17);
        pyramid(b, 168, 346, 74, 80, false, .2, 29);
        for (int i = 0; i < 3; i++) pyramid(b, 66 + i * 34, 350, 15, 18 - i * 2, false, .2, 60 + i * 7);
        b.ground(b.lit(c(232, 196, 140), .24), 343, 6, 3.4);
        palm(b, 392, 1);
        palm(b, 404, 1.3);
        palm(b, 417, .9);
        palm(b, 232, .9);
        palm(b, 245, 1.15);
        b.pole(402, 264, 17, 356);
        b.ground(b.lit(c(214, 176, 122), .16), 359, 5, 5);
    }

    private static void pyramid(Brush b, double x, double y, double w, double ht, boolean cap, double d, int s) {
        double top = y - ht, mx = x + w * .24, my = y + 3;
        for (int n = 0; n < 2; n++) {
            double sun = n == 0 ? b.e.side : 1 - b.e.side;
            b.poly(b.lit(mix(c(140, 102, 78), c(240, 204, 146), .12 + .88 * sun), d), x, top, n == 0 ? x - w : x + w, y, mx, my);
        }
        b.begin().move(x, top).line(x - w, y).line(mx, my).line(x + w, y).close().clip();
        // courses of stone, worn unevenly
        b.begin();
        for (int i = 1; i < ht / 3.4; i++) {
            double yy = top + i * 3.4, hw = w * i * 3.4 / ht;
            for (int j = 0; j < 12; j++) {
                if (rnd(s + i * 13 + j) < .3) continue;
                double x0 = x - hw + j * hw / 6;
                b.move(x0, yy).line(x0 + hw / 6.4, yy + (x0 > x + hw * .24 ? -.3 : .3));
            }
        }
        b.stroke(b.lit(c(110, 78, 58), d, .3), .45);
        for (int n = 0; cap && n < 2; n++) { // what is left of the smooth casing
            double sun = n == 0 ? b.e.side : 1 - b.e.side, qx = n == 0 ? x - w : x + w;
            b.begin().move(x, top);
            for (int j = 0; j <= 5; j++) {
                double t = .21 + .035 * (rnd(s + j) * 2 - 1) * (j % 2 == 1 ? 1.4 : .8);
                b.line(lerp(lerp(x, qx, t), lerp(x, mx, t), j / 5.0), lerp(lerp(top, y, t), lerp(top, my, t), j / 5.0));
            }
            b.close().fill(b.lit(mix(c(176, 150, 126), c(252, 234, 200), .15 + .85 * sun), d));
        }
        if (b.lamps()) {
            float l = b.e.lamp;
            b.begin().move(x - w, top).line(x + w, top).line(x + w, y + 4).line(x - w, y + 4).close()
                    .fade(0, y + 3, 0, top, new int[] {alpha(c(255, 176, 84), .78 * l), alpha(c(255, 150, 72), .36 * l), alpha(c(255, 140, 80), .1 * l)}, new float[] {0, .55f, 1});
            b.poly(alpha(c(14, 10, 34), .34 * l), x, top, x + w, y, mx, my);
        }
        b.pop();
    }

    private static void palm(Brush b, double x, double s) {
        double y = 352, l = b.bend(x / 1000) * 9, tx = x + l * .5, ty = y - 20 * s, r = 9.5 * s;
        b.seg(b.lit(c(96, 74, 58), .12), 1.2, x - 1, y + 4, x + l * .1, y - 10 * s, tx, ty);
        for (int i = 0; i < 7; i++) {
            double a = -PI * (.02 + .16 * i) + l * .03;
            b.begin().move(tx, ty).quad(tx + cos(a) * r * .7, ty + sin(a) * r * .8 - 2, tx + cos(a) * r + l * .4, ty + sin(a) * r * .45 + 3).stroke(b.lit(c(76, 108, 70), .12), 1.1);
        }
    }

    /** A camel without its legs: riderless, red saddle, blue saddle. */
    @Override void part(Brush b, int i) {
        int k = b.lit(c(112, 76, 56), .08);
        b.disc(k, 0, -5.2, 3.6, 1.7);
        b.disc(k, .2, -6.9, 1.4, 1.5);
        b.seg(k, 1, -3, -5.4, -5, -6, -5.4, -9);
        b.disc(k, -6.2, -9.2, 1.3, .7);
        if (i == 0) return;
        b.poly(b.lit(i == 2 ? c(70, 110, 140) : c(196, 70, 56), .08), -1.4, -7.6, .2, -12, 1.8, -7.6);
        b.disc(b.lit(c(240, 232, 216), .05), .2, -12.4, 1);
    }

    @Override void live(Live v) {
        int k = v.e.lit(0xff704c38, .08);
        for (int i = 0; i < 5; i++) {
            double x = (560 - v.t * 1.3 - i * 13) % 520;
            if (x < 0) x += 520;
            x += 20;
            double y = 350 + 3 * M.sin(x * .02), st = M.sin(v.t * 2 + i * 1.4) * .9;
            v.seg(k, .65, x - 2.4, y - 4, x - 2.4 + st, y);
            v.seg(k, .65, x - 1.6, y - 4, x - 1.6 - st, y);
            v.seg(k, .65, x + 2, y - 4, x + 2 - st, y);
            v.seg(k, .65, x + 2.8, y - 4, x + 2.8 + st, y);
            v.part(i % 2 == 1 ? 0 : i == 0 ? 1 : 2, x, y);
        }
        for (int i = 0; i < 3; i++) v.veil((i * 400 + v.drift * 6) % 1300 - 150, 344, 150, 7, .2 + .1 * v.s.wind);
    }
}
