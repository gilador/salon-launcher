package il.home.salon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

/** The planting plan: fixed positions, sizes and wind coefficients, sorted far to near. */
final class Plants {
    static final int BLADE = 0, LEAF = 1, BUD = 2, POPPY = 3, LUPIN = 4, DAISY = 5;
    static final float[] PATCH_X = {.215f, .497f, .893f};
    private static final float[] SPREAD = {.062f, .027f, .04f};
    private static final int[] KIND = {POPPY, LUPIN, DAISY}, COUNT = {12, 8, 12};

    static final class Plant {
        float x, q, d, r1, r2;
        double s;
        int kind;
        // pixels
        float px, base, h, fan, head;
        final float[] g = new float[6];

        boolean grass() {
            return kind <= LEAF;
        }
    }

    final Plant[] all;
    /** Global wind terms for this frame: six factors, then the gust gain and the steady lean. */
    private final float[] w = new float[8];

    private static float bell(double n) {
        return (M.rnd(n) + M.rnd(n + .37) + M.rnd(n + .71) - 1.5f) / 1.1f;
    }

    Plants(int W, int H) {
        ArrayList<Plant> l = new ArrayList<Plant>();
        for (int k = 0; k < 3; k++) {
            int n = COUNT[k];
            for (int i = 0; i < n * 6; i++) {
                l.add(make(PATCH_X[k] + bell(k * 100 + i * 3.1) * SPREAD[k] * 1.75f,
                        .012f + .034f * M.rnd(k * 77 + i) * M.rnd(k * 78 + i), i % 3 != 0 ? BLADE : LEAF, M.rnd(k * 31 + i), k * 200 + i));
            }
            for (int i = 0; i < n; i++) {
                float o = bell(k * 300 + i * 7.3);
                l.add(make(PATCH_X[k] + o * SPREAD[k],
                        (KIND[k] == LUPIN ? .062f : .045f) * (1.1f - .35f * Math.abs(o)) * (.6f + .85f * M.rnd(k * 50 + i)),
                        i % 6 == 5 ? BUD : KIND[k], M.rnd(k * 61 + i), k * 400 + i));
            }
        }
        float[] ex = {.3f, .36f, .982f, .02f};
        int[] ek = {DAISY, POPPY, LUPIN, POPPY};
        for (int i = 0; i < 4; i++) l.add(make(ex[i], .026f + (.008f * i) % .012f, ek[i], .2f, 900 + i));
        Collections.sort(l, new Comparator<Plant>() {
            @Override public int compare(Plant a, Plant b) {
                return Float.compare(a.d, b.d);
            }
        });
        all = l.toArray(new Plant[0]);
        for (Plant f : all) {
            f.r1 = M.rnd(f.s + .5);
            f.r2 = M.rnd(f.s + 7.5);
            f.px = f.x * W;
            f.base = (Land.y(f.x, Land.NEAR) + .004f + .022f * f.d) * H;
            f.h = f.q * H;
            f.fan = (f.r1 - .5f) * f.h * .7f;
            f.head = H * .0092f * (.75f + .5f * f.r1) * (.8f + .35f * f.d);
            windAt(f.x + f.r2 * .05f, f.g);
        }
    }

    private static Plant make(float x, float q, int kind, float d, double s) {
        Plant f = new Plant();
        f.x = x;
        f.q = q;
        f.kind = kind;
        f.d = d;
        f.s = s;
        return f;
    }

    /** Splits World.bend into a per-plant part (here) and a per-frame part, so a plant costs no sines. */
    static void windAt(float x, float[] g) {
        g[0] = .6f * M.cos(x * 7);
        g[1] = -.6f * M.sin(x * 7);
        g[2] = .25f * M.cos(x * 13);
        g[3] = -.25f * M.sin(x * 13);
        g[4] = .35f * M.cos(x * 3);
        g[5] = .35f * M.sin(x * 3);
    }

    void frame(World s) {
        w[0] = M.sin(s.air * 1.15);
        w[1] = M.cos(s.air * 1.15);
        w[2] = M.sin(s.air * 2.3);
        w[3] = M.cos(s.air * 2.3);
        w[4] = M.sin(s.air * .41);
        w[5] = M.cos(s.air * .41);
        w[6] = .05f + s.wind * .075f;
        w[7] = s.wind * s.wind * .055f + .02f;
    }

    float bend(float[] g) {
        return w[7] + w[6] * (g[0] * w[0] + g[1] * w[1] + g[2] * w[2] + g[3] * w[3] + g[4] * w[4] + g[5] * w[5]);
    }
}
