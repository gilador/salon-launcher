package il.home.salon;

/** The Eiffel Tower over the rooftops. By day it flies the flag; at night it is gold, with a turning beam, and sparkles as each hour begins. */
final class Paris extends Place {
    private static final double X = 322, Y = 352, T = 212;
    /** Half the tower's width at each height, both as fractions of its height. */
    private static final double[] AT = {0, .06, .12, .175, .25, .35, .45, .56, .7, .84, .9, .93, 1};
    private static final double[] WIDE = {.19, .158, .13, .108, .081, .057, .041, .03, .021, .0145, .011, .006, .0015};

    private final float[] sx = new float[120], sy = new float[120], sv = new float[120];

    Paris() {
        super("paris", Cloths.FR, X + .4, Y - 1.03 * T, 13, box(-10, -10, 10, 14));
        for (int i = 0; i < 120; i++) {
            double f = pow(rnd(i + 2100), 1.5) * .95, u = rnd(i + 2300);
            sx[i] = (float) (X + (rnd(i + 2200) < .5 ? -1 : 1) * half(f) * (f < .34 ? .55 + .45 * u : u));
            sy[i] = (float) up(f);
            sv[i] = (float) (2.2 + 2 * rnd(i + 2400));
        }
    }

    private static double half(double f) {
        for (int i = 1; i < AT.length; i++) if (f <= AT[i]) return T * lerp(WIDE[i - 1], WIDE[i], (f - AT[i - 1]) / (AT[i] - AT[i - 1]));
        return 0;
    }

    private static double up(double f) {
        return Y - f * T;
    }

    @Override float flagAlpha(Light e) {
        return M.sm((e.day - .35f) / .35f);
    }

    @Override void paint(Brush b) {
        b.ground(b.lit(c(134, 152, 150), .6), 326, 9, 4);
        montmartre(b);
        roofs(b, 344, 3, .72, .46, 0, 1000);
        tower(b);
        // trees of the Champ de Mars, then the nearer roofs either side
        for (int i = 0; i < 34; i++) b.disc(b.lit(mix(c(84, 118, 84), c(106, 136, 92), rnd(i + 4)), .22), 214 + i * 6.8, 354 + rnd(i) * 3, 5.5 + 2 * rnd(i + 9), 5);
        roofs(b, 363, 41, 1.1, .24, 0, 236);
        roofs(b, 363, 57, 1.1, .24, 418, 1000);
        for (int i = 0; i < 90; i++) {
            double x = i * 11.4 + rnd(i + 70) * 6;
            if (x < 226 || x > 424) b.disc(b.lit(mix(c(78, 112, 82), c(100, 130, 90), rnd(i + 71)), .16), x, 374 + rnd(i + 72) * 4, 9 + 3 * rnd(i + 73), 8);
        }
        b.ground(b.lit(c(82, 114, 84), .16), 377, 2, 1);
    }

    /** Pale stone, zinc mansards, chimney pots. */
    private static void roofs(Brush b, double y, int sd, double sc, double d, double x0, double x1) {
        double x = x0;
        for (int i = 0; x < x1; i++) {
            double w = (15 + 13 * rnd(sd + i)) * sc, h = (13 + 9 * rnd(sd + i + 50)) * sc, r = 6.5 * sc, e = y + 3 * sin(x * .013 + sd), top = e - h;
            b.rect(b.lit(mix(c(232, 220, 198), c(206, 190, 168), rnd(sd + i + 20)), d), x, top, w + .4, h + 60);
            b.poly(b.lit(mix(c(104, 118, 140), c(130, 140, 156), rnd(sd + i + 30)), d), x - .4, top, x + w * .09, top - r, x + w * .91, top - r, x + w + .6, top);
            int pot = b.lit(c(176, 112, 88), d);
            b.rect(pot, x + w * .2, top - r - 2.6 * sc, 2.6 * sc, 3 * sc);
            b.rect(pot, x + w * .72, top - r - 2.6 * sc, 2.6 * sc, 3 * sc);
            int n = (int) (w / (4.4 * sc));
            for (int a = 0; a < n; a++) {
                for (int l = 0; l < 3; l++) {
                    int dark = b.lit(c(96, 104, 122), d, .65);
                    b.rect(rnd(sd + i * 31 + a * 7 + l * 3) < .55 ? Light.over(dark, warm(b.e.lamp * (1 - d * .6))) : dark, x + (a + .5) * w / n - .75 * sc, top + (1.8 + l * 4.4) * sc, 1.4 * sc, 2.5 * sc);
                }
            }
            x += w;
        }
    }

    /** Sacre-Coeur on its hill. */
    private static void montmartre(Brush b) {
        double d = .42, x = 165, y = 316;
        int w = b.lit(c(246, 242, 234), d), sh = b.lit(c(206, 206, 212), d);
        b.poly(b.lit(c(128, 146, 130), .5), 70, 350, 115, 326, 165, 314, 215, 326, 262, 350);
        b.rect(w, x - 15, y - 14, 30, 16);
        b.rect(sh, x + 4, y - 14, 11, 16);
        b.rect(w, x - 6.5, y - 21, 13, 8);
        dome(b, w, x, y - 20, 7, 19);
        dome(b, w, x - 11.5, y - 13, 3.6, 10);
        dome(b, w, x + 11.5, y - 13, 3.6, 10);
        b.shine(x, y - 16, 40, c(255, 206, 140), .42 * b.e.lamp);
    }

    private static void dome(Brush b, int k, double x, double y, double r, double h) {
        b.begin().move(x - r, y).cubic(x - r, y - h * .75, x - r * .3, y - h * .9, x, y - h).cubic(x + r * .3, y - h * .9, x + r, y - h * .75, x + r, y).close().fill(k);
        b.rect(k, x - .6, y - h - 3, 1.2, 4);
    }

    private static Brush outline(Brush b) {
        b.begin();
        for (int i = 0; i <= 40; i++) b.line(X - half(i / 40.0), up(i / 40.0));
        for (int i = 40; i >= 0; i--) b.line(X + half(i / 40.0), up(i / 40.0));
        return b.close();
    }

    private static Brush body(Brush b) {
        outline(b);
        // the arch between the legs, then the gaps above the first and second floors
        double a = T * .098;
        b.move(X - a, Y + 1).cubic(X - a * .92, up(.1), X - a * .5, up(.143), X, up(.143)).cubic(X + a * .5, up(.143), X + a * .92, up(.1), X + a, Y + 1).close();
        b.move(X - half(.2) * .46, up(.2)).line(X - half(.325) * .3, up(.325)).line(X + half(.325) * .3, up(.325)).line(X + half(.2) * .46, up(.2)).close();
        return b.move(X - half(.385) * .34, up(.385)).line(X, up(.6)).line(X + half(.385) * .34, up(.385)).close();
    }

    private static void tower(Brush b) {
        double gold = b.e.lamp;
        b.shine(X, up(.3), 150, c(255, 168, 72), .3 * gold);
        b.shine(X, up(.75), 70, c(255, 176, 84), .2 * gold);
        body(b).fillHoles(b.lit(c(136, 100, 73), .13));
        if (gold > .02) {
            body(b).evenOdd().fade(0, Y, 0, up(1), new int[] {alpha(c(255, 178, 74), gold), alpha(c(255, 190, 92), gold), alpha(c(255, 214, 140), gold)}, null);
        }
        // the lattice
        int lattice = gold > .4 ? alpha(c(150, 78, 22), .62 * gold) : b.lit(c(82, 58, 46), .1);
        outline(b).clip();
        b.begin();
        double st = .026;
        for (int s = -1; s <= 1; s += 2) {
            for (double f = 0; f < .36; f += st) {
                double o = s * half(f), o2 = s * half(f + st), n = f < .16 ? lerp(.52, .62, f / .16) : f < .19 ? .2 : f < .34 ? .44 : .2;
                b.move(X + o, up(f)).line(X + o2 * n, up(f + st)).move(X + o * n, up(f)).line(X + o2, up(f + st)).move(X + o * n, up(f)).line(X + o, up(f));
            }
        }
        for (double f = .37; f < .9; f += st) {
            st = Math.max(.012, half(f) / T * .72);
            b.move(X - half(f), up(f)).line(X + half(f + st), up(f + st)).move(X + half(f), up(f)).line(X - half(f + st), up(f + st));
        }
        b.stroke(lattice, .55);
        b.pop();
        // the three floors
        int floor = gold > .4 ? c(255, 216, 140) : b.lit(c(104, 74, 56), .1);
        double[][] floors = {{.17, 4.4, 2.5}, {.342, 3.2, 1.8}, {.838, 2.6, 1.6}};
        for (double[] q : floors) {
            double w = half(q[0]) + q[2], y = up(q[0]);
            b.rect(floor, X - w, y - q[1], 2 * w, q[1]);
            b.seg(lattice, .4, X - w, y - q[1] * .45, X + w, y - q[1] * .45);
        }
        for (int s = -1; s <= 1; s += 2) b.rect(b.lit(c(190, 176, 156), .14), X + s * T * .145 - T * .055, Y - 4, T * .11, 8);
        b.seg(floor, .8, X, up(.93), X, up(1.03));
    }

    /** The tethered balloon in the park. */
    @Override void part(Brush b, int i) {
        b.disc(b.lit(c(240, 236, 224), .3), 0, 0, 9);
        b.begin().arc(0, 0, 9, 9, 0, PI * 1.999).close().clip();
        for (int q = -1; q <= 1; q++) b.disc(b.lit(c(206, 86, 64), .3), q * 6, 0, 1.5, 9);
        b.pop();
        b.rect(b.lit(c(110, 80, 60), .25), -1.6, 11, 3.2, 2);
    }

    @Override void live(Live v) {
        float lamp = v.e.lamp, beam = lamp * M.sm((v.e.night - .35f) / .3f);
        if (beam > .05f) {
            double y = up(.955);
            for (int k = 0; k < 2; k++) {
                double a = v.t * .42 + k * PI, l = M.cos(a) * 400, dep = .5 + .5 * M.sin(a);
                v.beam(X, y, .6, X + l, y - 15 - 7 * dep, y + 5 + 7 * dep, 0xfffff4d6, beam * (.4 + .2 * dep));
            }
            v.disc(alpha(0xfffffae6, lamp), X, y, 1.7);
            v.shine(X, y, 16, 0xfffff0c8, .6 * lamp);
            if (v.e.hour % 1 < 5 / 60f) sparkle(v, lamp);
        }
        double x = 452 + M.sin(v.t * .1) * 3, y = 262 + M.sin(v.t * .06) * 12;
        v.seg(v.e.lit(0xff5a5a64, .4, .6), .3, x, y + 12, 452, 340);
        v.part(0, x, y);
        v.shine(x, y, 18, 0xffffd696, .32 * lamp);
    }

    /** For the first five minutes of every hour of the night. */
    private void sparkle(Live v, float lamp) {
        for (int i = 0; i < 120; i++) {
            float k = M.sin(v.t * sv[i] + i * 2.4);
            if (k < .72f) continue;
            float q = k * k * k;
            q *= q * q * lamp;
            v.disc(alpha(0xfffffffa, q), sx[i], sy[i], .95);
            if (i % 3 == 0) v.shine(sx[i], sy[i], 5.5, 0xfffffaeb, .7 * q);
        }
    }
}
