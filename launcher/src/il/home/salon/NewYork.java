package il.home.salon;

/** Manhattan across the river, with the Statue of Liberty on its island. Moving: the torch, an orange ferry, light on the water, red lamps on the masts. */
final class NewYork extends Place {
    private static final double B = 338;

    NewYork() {
        super("newyork", Cloths.US, 474, 272, 17, box(-2, -13, 36, 3), box(-4, -12, 4, 1), box(-3, -8, 3, 1));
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
        liberty(b);
        b.pole(474, 272, 17, B + 3);
    }

    /** Where the statue stands: its feet, and how much larger than its own units it is drawn. */
    private static final double LX = 196, LY = 305, LS = 1.13;

    /** Copper gone green. Floodlights keep it bright after dark. */
    private static int patina(Brush b, double f) {
        int k = dim(c(132, 192, 170), f);
        return mix(b.lit(k, .04), k, .78 * b.e.lamp);
    }

    private static int granite(Brush b, double f) {
        int k = dim(c(206, 188, 160), f);
        return mix(b.lit(k, .08), k, .34 * b.e.lamp);
    }

    private static void liberty(Brush b) {
        boolean left = b.e.side > .5;
        int sun = patina(b, 1), shade = patina(b, .76), fold = patina(b, .6);
        b.push(LX, LY, 0, LS, LS);
        b.shine(0, -22, 58, c(196, 236, 214), .34 * b.e.lamp);
        // the island, its trees and the old star fort
        b.begin().move(-38, 37.5).quad(-34, 32, -22, 31.5).line(24, 31.5).quad(36, 32, 40, 37.5).close().fill(b.lit(c(96, 136, 88), .12));
        for (int i = 0; i < 12; i++) {
            double x = i < 6 ? -34 + i * 2.8 : 20 + (i - 6) * 2.9;
            b.disc(b.lit(dim(c(84, 128, 82), .8 + .3 * rnd(i + 9)), .12), x, 31 - rnd(i + 4) * 1.5, 2.6, 2.4 + rnd(i + 2));
        }
        b.poly(granite(b, .74), -21, 36.5, -18.5, 28.5, 18.5, 28.5, 21, 36.5);
        b.poly(granite(b, .88), -7, 36.5, -5, 28.5, 5, 28.5, 7, 36.5);
        b.rect(b.lit(c(150, 146, 140), .12), -38.5, 36.5, 79, 1.6);
        // the pedestal
        b.poly(granite(b, .94), -12, 29, -11, 24.5, 11, 24.5, 12, 29);
        b.poly(granite(b, 1), -9.8, 25, -8, 2, 8, 2, 9.8, 25);
        b.poly(granite(b, .78), left ? 3 : -9.8, 25, left ? 3 : -8, 2, left ? 8 : -3, 2, left ? 9.8 : -3, 25);
        b.rect(granite(b, 1.08), -9.6, 0, 19.2, 2.4);
        b.rect(granite(b, 1.04), -9.6, 15.6, 19.2, 1.2);
        for (int i = -1; i <= 1; i++) b.rect(b.glass(true, c(96, 84, 78), .1, 1), i * 4 - 1.1, 6, 2.2, 7.6);
        // the arm with the torch, behind the shoulder
        b.poly(left ? sun : shade, -2.6, -39.6, -9.4, -54.4, -11.9, -53.6, -7.6, -33.6, -3, -32);
        // the robe
        b.begin().move(-9.4, 0).cubic(-9, -14, -7.4, -22, -6.8, -30).line(-6.4, -37).quad(-4, -40.4, 0, -40.8).quad(4.6, -40.4, 6.4, -37).cubic(7.4, -28, 8.8, -14, 9.6, 0).close().fill(sun);
        if (left) b.begin().move(2.4, 0).cubic(3.4, -14, 1.4, -26, 1.6, -40.6).quad(5, -40, 6.4, -37).cubic(7.4, -28, 8.8, -14, 9.6, 0).close().fill(shade);
        else b.begin().move(-2.4, 0).cubic(-3, -14, -1.8, -26, -1.8, -40.6).quad(-5, -39.6, -6.4, -37).line(-6.8, -30).cubic(-7.4, -22, -9, -14, -9.4, 0).close().fill(shade);
        b.seg(fold, .7, -5.8, -36, 6.2, -23);
        b.seg(fold, .7, -6.4, -30, 6.8, -18.5);
        b.seg(fold, .6, -5.4, -24, -6.6, -1);
        b.seg(fold, .6, -1.6, -22.5, -2.4, -1);
        b.seg(fold, .6, 2.4, -19, 2.2, -1);
        b.seg(fold, .6, 5.6, -16, 6.4, -1);
        // the tablet on the other arm
        b.poly(patina(b, .9), 6.6, -36.6, 12, -34.8, 9.8, -23.8, 4.6, -25.6);
        b.seg(fold, .5, 6.6, -36.6, 4.6, -25.6, 9.8, -23.8);
        b.seg(sun, 2.4, 6, -35.4, 5.6, -28.6, 8.4, -26.6);
        // head and crown
        b.rect(shade, -1.7, -42.6, 3.4, 3.4);
        b.disc(patina(b, .7), 0, -45.2, 3.5, 3.9);
        b.disc(sun, 0, -44.8, 2.7, 3.5);
        for (int i = 0; i < 7; i++) {
            double a = PI * (1.1 + .8 * i / 6), p = cos(a), q = sin(a);
            b.poly(sun, p * 3.2 - q * .7, -47 + q * 2.6 + p * .7, p * 8.8, -47 + q * 8.2, p * 3.2 + q * .7, -47 + q * 2.6 - p * .7);
        }
        b.cap(patina(b, .88), 0, -46.4, 4, 3);
        // the torch
        b.seg(shade, 1.6, -10.6, -53.6, -11, -58);
        b.poly(sun, -14, -60, -8, -60, -9.2, -57.6, -12.8, -57.6);
        b.pop();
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
        if (n > 0) {
            // the torch's flame and its bright heart, standing on the origin
            double w = n == 1 ? 2.9 : 1.6, h = n == 1 ? 10.6 : 6.4;
            int day = n == 1 ? c(250, 176, 62) : c(255, 232, 150), night = n == 1 ? c(255, 190, 84) : c(255, 246, 206);
            b.begin().move(0, .5).cubic(-w * 1.1, .3, -w * 1.15, -h * .42, -w * .1, -h).cubic(w * .1, -h * .7, w * 1.5, -h * .3, 0, .5).close().fill(mix(b.lit(day, 0), night, b.e.lamp));
            return;
        }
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

    /** It leans, stretches and throws a spark; the waves never line up, so it never looks like a loop. */
    private static void flame(Live v, double x, double y) {
        double a = M.sin(v.t * 5.3), b = M.sin(v.t * 8.9 + 1), c = M.sin(v.t * 2.1 + 2);
        double tall = 1 + .13 * a + .09 * b, lean = 7 * c + 5 * M.sin(v.t * 6.7);
        v.shine(x, y - 5, 16 + a + b, 0xffffd68c, (.16 + .5 * v.e.lamp) * (.86 + .1 * a + .06 * b));
        v.part(1, x, y, lean, 1.04 - .1 * a, tall, 1);
        v.part(2, x, y, lean * .6 - 3 * b, 1 + .1 * b, 1 + .16 * M.sin(v.t * 7.3 + 3), 1);
        for (int i = 0; i < 2; i++) {
            double f = (v.t * .55 + i * .5) % 1;
            v.disc(alpha(0xffffc264, (1 - f) * .8), x + 2.6 * M.sin(f * 5 + i * 3 + c), y - 9 - 9 * f, .55);
        }
    }

    @Override void live(Live v) {
        // nothing glints on the island
        v.glints(B, 0, LX - 46);
        v.glints(B, LX + 47, 1000);
        v.glitter(B, 20, LX - 46, 22, Light.WARMTH);
        v.glitter(B, LX + 47, 580, 48, Light.WARMTH);
        v.flush();
        mast(v, 122, B - 184, 0);
        mast(v, 334, B - 190, 1.7);
        mast(v, 262, B - 143, 3);
        flame(v, LX - 11 * LS, LY - 60 * LS);
        v.part(0, v.t * 2.2 % 700 - 60, B + 13);
    }
}
