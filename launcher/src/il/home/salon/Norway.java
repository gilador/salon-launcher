package il.home.salon;

/** A fjord with red cabins, under the northern lights. Moving: the lights, a waterfall, a small ship. */
final class Norway extends Place {
    private static final int COLS = 52, CURTAINS = 3;
    private static final int[] GLOW = {0x5affaa, 0x60ffb0, 0x46d2be, 0xaa5ae6};
    private static final float[] AT = {0, .16f, .55f, 1}, STRONG = {0, 1, .5f, 0};
    private final float[] v0 = new float[(COLS + 1) * 8];
    private final int[] k0 = new int[(COLS + 1) * 4];

    Norway() {
        super("norway", Cloths.NO, 338, 278, 17, box(-16, -14, 18, 3));
    }

    @Override void behind(Live v) {
        float a = v.e.night * M.cl(1 - v.e.grey * 1.35f) * v.all();
        if (a < .02f) return;
        double t = v.t;
        for (int k = 0; k < CURTAINS; k++) {
            for (int i = 0; i <= COLS; i++) {
                double x = -20 + i * 14.2, u = x / 1000;
                float base = 205 - k * 38 + 26 * M.sin(u * 7 + k * 2 + t * .05) + 11 * M.sin(u * 19 - t * .09 + k), h = 70 + 34 * M.sin(u * 11 + t * .07 + k * 3);
                float q = a * (.32f + .26f * M.sin(u * 31 + t * .21 + k * 4) * M.sin(u * 13 - t * .12)) * M.sm((float) (720 - x) / 300);
                for (int r = 0; r < 4; r++) {
                    int o = r * (COLS + 1) + i;
                    v0[o * 2] = (float) x;
                    v0[o * 2 + 1] = base - h * AT[r];
                    k0[o] = M.alpha(GLOW[r], q * STRONG[r]);
                }
            }
            v.sheet(COLS, 3, v0, k0);
        }
    }

    @Override void paint(Brush b) {
        int rock = c(104, 120, 124);
        b.peak(318, 238, 346, 110, 120, 301, .62, .6, .8, 1, .18, 9, rock);
        b.peak(870, 296, 372, 150, 170, 307, .6, .4, 1, 1, .18, 9, rock);
        b.peak(690, 276, 372, 140, 150, 311, .56, .5, 1, 1, .18, 9, rock);
        b.peak(148, 160, 376, 190, 128, 320, .3, .34, 1, .8, .24, 9, rock);
        b.peak(462, 186, 376, 96, 176, 333, .34, .34, 1, .8, -.1, 9, rock);
        for (int i = 0; i < 90; i++) {
            double x = i % 2 == 1 ? rnd(i + 5) * 270 : 404 + rnd(i + 5) * 230, y = 318 + rnd(i + 6) * 30;
            b.pine(x, y + 8, 8 + rnd(i) * 5, b.lit(mix(c(52, 92, 78), c(84, 120, 84), rnd(i + 7)), .3));
        }
        b.seg(b.lit(c(236, 244, 250), .2, .85), 2.6, 186, 252, 189, 280, 185, 306, 190, 336);
        b.seg(b.lit(0xffffffff, .1, .9), 1, 186, 252, 189, 280, 185, 306, 190, 336);
        b.veil(190, 334, 20, 8, .6);
        b.sea(338, c(64, 112, 130), .22);
        for (int i = 0; i < 8; i++) cabin(b, i);
        b.pole(338, 278, 17, 352);
    }

    /** Red, on stilts over the water. */
    private static void cabin(Brush b, int i) {
        double x = 356 + i * 19 + rnd(i) * 5, y = 345 + i % 2;
        int k = i == 3 ? c(236, 190, 96) : i == 6 ? c(240, 238, 230) : c(182, 54, 46), stilt = b.lit(c(92, 78, 70), .12);
        b.seg(stilt, 1, x - 5, y, x - 5, y + 6);
        b.seg(stilt, 1, x + 5, y, x + 5, y + 6);
        b.two(k, x - 7, y - 9, 14, 9.5, .1);
        b.poly(b.lit(c(84, 92, 104), .12), x - 8.6, y - 8.6, x - 3, y - 15.5, x + 3, y - 15.5, x + 8.6, y - 8.6);
        for (int n = 0; n < 2; n++) {
            double q = n == 0 ? -4.2 : 1.6;
            b.rect(b.lit(c(246, 246, 242), .08), x + q - .5, y - 7.5, 3.6, 4.4);
            b.pane(rnd(i + q) < .85, x + q, y - 7, 2.6, 3.4, .12);
        }
        b.shine(x, y - 3, 14, c(255, 180, 90), .2 * b.e.lamp);
    }

    @Override void part(Brush b, int n) {
        b.poly(b.lit(c(36, 46, 64), .1), -15, -3, 17, -3, 13, 2, -13, 2);
        b.rect(b.lit(c(250, 250, 248), .08), -10, -7, 19, 4);
        b.rect(b.lit(c(250, 250, 248), .08), -5, -10, 10, 3);
        b.rect(b.lit(c(200, 50, 44), .08), -2, -13, 4, 3);
        for (int i = 0; i < 6; i++) b.pane(true, -8.6 + i * 3, -6, 1.6, 1.6, .12);
    }

    @Override void live(Live v) {
        int foam = v.e.lit(0xffffffff, .05);
        for (int i = 0; i < 12; i++) {
            double f = (v.t * .32 + i / 12.0) % 1;
            v.spark(foam, .8, 186 + 2.5 * M.sin(f * 7), 252 + 80 * f, 2.4, 5);
        }
        v.glints(338, 0, 1000);
        v.glitter(338, 340, 520, 30, Light.WARMTH);
        v.flush();
        v.part(0, v.cross(1.6, 250, 620), 343);
    }
}
