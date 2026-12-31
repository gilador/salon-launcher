package il.home.salon;

/** Hill outlines, as fractions of the screen. */
final class Land {
    static final float LEVEL = .618f; // the shelf the cabin stands on
    static final int FAR = 0, MID = 1, NEAR = 2;
    private static final float[] Y = {.57f, .655f, .745f}, AMP = {.06f, .05f, .03f}, S = {1.2f, 3.4f, 5.1f};

    private Land() {}

    static float y(float u, int hill) {
        float s = S[hill];
        float v = Y[hill] + AMP[hill] * (M.sin(u * 4.1 + s) * .6f + M.sin(u * 9.3 + s * 2.1) * .28f + M.sin(u * 17 + s * .7) * .1f);
        if (hill != MID) return v;
        return v + (LEVEL - v) * M.sm((u - .4f) / .15f) * M.sm((.93f - u) / .15f);
    }
}
