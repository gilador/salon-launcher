package il.home.salon;

/** Manhattan across the river. Moving: an orange ferry, light on the water, red lamps on the masts. */
final class NewYork extends Place {
    private static final double B = 338;

    NewYork() {
        super("newyork", Cloths.US, 474, 272, 17, box(-2, -13, 36, 3));
    }

    private static void tower(Brush b, double x, double w, double h, int k, double d, int sd) {
        double y = B - h;
        b.rect(b.lit(k, d), x - w / 2, y, w, h + 2);
        b.rect(b.lit(dim(k, .72), d), b.e.side > .5 ? x + w * .16 : x - w / 2, y, w * .34, h + 2);
        int nx = Math.max(2, (int) (w / 3.1)), ny = (int) ((h - 5) / 4.4), dark = b.lit(dim(k, .55), d, .45);
        for (int a = 0; a < nx; a++) {
            for (int n = 0; n < ny; n++) {
                int glass = dark;
                if (rnd(sd + a * 17 + n * 5.3) < .46) glass = Light.over(dark, alpha(rnd(sd + a * 3 + n) < .25 ? c(220, 232, 255) : c(255, 206, 124), b.e.lamp * (1 - d)));
                b.rect(glass, x - w / 2 + (a + .32) * w / nx, y + 3 + n * 4.4, w / nx * .42, 2.1);
            }
        }
    }

    @Override void paint(Brush b) {
        int[] tones = {c(176, 168, 166), c(150, 160, 178), c(196, 176, 156), c(126, 144, 168), c(168, 142, 128)};
        for (int i = 0; i < 78; i++) {
            double x = i * 13 + rnd(i + 1) * 8, m = bell((x - 300) / 190);
            tower(b, x, 9 + 8 * rnd(i + 3), 14 + 46 * m + 26 * rnd(i + 2) * (.3 + m), tones[i % 5], .56, i * 9);
        }
        for (int i = 0; i < 44; i++) {
            double x = 20 + i * 12.6 + rnd(i + 11) * 7, m = bell((x - 330) / 120) + .8 * bell((x - 130) / 60);
            tower(b, x, 10 + 8 * rnd(i + 13), 16 + 58 * m * (.55 + .6 * rnd(i + 12)), tones[i * 3 % 5], .34, i * 11 + 400);
        }
        worldTrade(b);
        // two thin ones by the park
        tower(b, 262, 7.5, 142, c(214, 214, 216), .3, 1000);
        tower(b, 432, 8, 132, c(170, 190, 208), .32, 1100);
        chrysler(b);
        empireState(b);
        b.sea(B, c(84, 124, 156), .24);
        b.pole(474, 272, 17, B + 3);
    }

    private static void worldTrade(Brush b) {
        double x = 122, h = 150, y = B - h;
        tower(b, x, 21, h, c(140, 172, 204), .24, 900);
        b.poly(b.lit(c(190, 214, 236), .2, .85), x - 10.5, B - 8, x, y, x + 10.5, B - 8);
        b.poly(b.lit(c(112, 142, 178), .22), x - 10.5, y, x, y, x - 10.5, B - 8);
        b.poly(b.lit(c(112, 142, 178), .22), x + 10.5, y, x, y, x + 10.5, B - 8);
        if (b.lamps()) {
            for (int a = 0; a < 6; a++) for (int n = 0; n < 30; n++) if (rnd(a * 13 + n * 7 + 3) < .42) b.rect(alpha(c(236, 240, 255), b.e.lamp * .75), x - 9.4 + a * 3.3, y + 4 + n * 4.6, 1.5, 1.9);
        }
        b.seg(b.lit(c(170, 186, 204), .2), 1.1, x, y, x, y - 34);
    }

    private static void chrysler(Brush b) {
        double x = 396, h = 104, y = B - h;
        tower(b, x, 17, h, c(190, 184, 178), .22, 1200);
        for (int i = 0; i < 5; i++) {
            b.cap(b.lit(i % 2 == 1 ? c(150, 160, 172) : c(222, 228, 236), .14), x, y - i * 4.4, 8.4 - i * 1.6, 9 - i * .7);
            if (b.lamps()) b.begin().arc(x, y - i * 4.4, 7.6 - i * 1.6, 8 - i * .7, PI * 1.08, PI * 1.92).stroke(alpha(c(255, 244, 214), b.e.lamp), .6);
        }
        b.seg(b.lit(c(214, 222, 232), .14), 1.2, x, y - 24, x, y - 48);
        b.shine(x, y - 12, 30, c(255, 240, 206), .35 * b.e.lamp);
    }

    /** Its crown changes colour from hour to hour. */
    private static void empireState(Brush b) {
        double x = 334, y = B - 140;
        int k = c(208, 192, 172), steel = b.lit(c(190, 196, 204), .14);
        tower(b, x, 38, 52, k, .2, 1300);
        tower(b, x, 29, 88, k, .2, 1400);
        tower(b, x, 21, 140, k, .18, 1500);
        b.rect(b.lit(k, .16), x - 7.5, y - 8, 15, 9);
        b.rect(b.lit(dim(k, .86), .16), x - 5, y - 15, 10, 8);
        b.poly(steel, x - 3.4, y - 15, x - 1.6, y - 28, x + 1.6, y - 28, x + 3.4, y - 15);
        b.seg(steel, 1.1, x, y - 28, x, y - 50);
        if (!b.lamps()) return;
        float lamp = b.e.lamp;
        int hue = new int[] {c(110, 160, 255), c(255, 255, 255), c(255, 150, 190)}[(int) b.e.hour % 3];
        b.rect(alpha(hue, .8 * lamp), x - 7.5, y - 8, 15, 9);
        b.rect(alpha(hue, .9 * lamp), x - 5, y - 15, 10, 8);
        b.poly(alpha(mix(hue, 0xffffff, .4), lamp), x - 3.4, y - 15, x - 1.6, y - 28, x + 1.6, y - 28, x + 3.4, y - 15);
        b.shine(x, y - 14, 54, hue, .5 * lamp);
    }

    @Override void part(Brush b, int n) {
        b.rect(b.lit(c(232, 128, 48), .08), 0, -5, 34, 5);
        b.rect(b.lit(c(240, 152, 70), .08), 3, -9, 28, 4.4);
        b.rect(b.lit(c(232, 128, 48), .08), 8, -12, 18, 3);
        for (int i = 0; i < 8; i++) b.rect(b.glass(true, c(60, 66, 84), .1, 1), 5 + i * 3.2, -7.8, 1.8, 1.8);
        b.poly(b.lit(c(60, 66, 84), .08), -1, -.4, 35, -.4, 33, 2, 1, 2);
    }

    private static void mast(Live v, double x, double y, double o) {
        double q = .5 + .5 * M.sin(v.t * 1.5 + o), a = v.e.lamp * q * q * q;
        v.disc(alpha(0xffff463c, a), x, y, 1.4);
        v.shine(x, y, 9, 0xffff463c, .6 * a);
    }

    @Override void live(Live v) {
        v.glints(B, 0, 1000);
        v.glitter(B, 20, 580, 70, Light.WARMTH);
        v.flush();
        mast(v, 122, B - 184, 0);
        mast(v, 334, B - 190, 1.7);
        mast(v, 262, B - 143, 3);
        v.part(0, v.t * 2.2 % 700 - 60, B + 13);
    }
}
