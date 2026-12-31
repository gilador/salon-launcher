package il.home.salon;

/** The light a distant place stands in, worked out from the living room's own hour and weather. No drawing here. */
final class Light {
    static final int WARMTH = 0xffffc870;

    float night, day, grey, dark, rain, hour;
    /** How golden the hour is, how brightly lamps burn, and 0 for sun from the right to 1 from the left. */
    float gold, lamp, side;
    /** The sky at the horizon, and what far things fade into. */
    int horizon, haze;
    private float r, g, b;

    private static float near(float x) {
        return (float) Math.exp(-x * x / .8f);
    }

    void set(World s) {
        night = s.night;
        day = 1 - night;
        grey = s.grey;
        dark = s.dark;
        rain = s.rain;
        hour = s.hour;
        gold = M.cl(near(s.sun - World.RISE - .35f) + near(s.sun - World.SET + .35f)) * (1 - grey) * day;
        // late at night only some of the lamps stay on
        lamp = Math.max(M.sm(night * 1.5f - .25f), dark * .55f) * (hour > 23.4f || hour < 5 ? .6f : 1);
        side = M.sm((s.sun - 9.2f) / 5);
        horizon = s.p[2];
        haze = M.mix(s.p[2], s.p[1], .35f);
        float dim = 1 - .2f * grey * day - .14f * dark * day, warm = gold * .75f;
        r = M.lerp(M.lerp(1, 1.08f, warm), .2f, night) * dim;
        g = M.lerp(M.lerp(1, .8f, warm), .25f, night) * dim;
        b = M.lerp(M.lerp(1, .66f, warm), .44f, night) * dim;
    }

    void copy(Light o) {
        night = o.night;
        day = o.day;
        grey = o.grey;
        dark = o.dark;
        rain = o.rain;
        hour = o.hour;
        gold = o.gold;
        lamp = o.lamp;
        side = o.side;
        horizon = o.horizon;
        haze = o.haze;
        r = o.r;
        g = o.g;
        b = o.b;
    }

    /** A daylight colour as it looks now, d of the way into the distance. */
    int lit(int k, double d) {
        int lit = M.rgb(Math.min(255, Math.round((k >> 16 & 255) * r)), Math.min(255, Math.round((k >> 8 & 255) * g)), Math.min(255, Math.round((k & 255) * b)));
        return M.mix(lit, haze, M.cl(((float) d + .2f * grey + .12f * rain) * (1 - .3f * night)));
    }

    int lit(int k, double d, double a) {
        return M.alpha(lit(k, d), (float) a);
    }

    /** Light laid over glass or stone: the lamp's alpha says how strongly it burns, and what lies under it stays solid. */
    static int over(int under, int lamp) {
        float l = (lamp >>> 24) / 255f, a = l + (under >>> 24) / 255f * (1 - l);
        return a <= 0 ? 0 : M.alpha(M.mix(under, lamp, l / a), a);
    }

    private static float apart(int a, int b) {
        return (Math.abs((a >> 16 & 255) - (b >> 16 & 255)) + Math.abs((a >> 8 & 255) - (b >> 8 & 255)) + Math.abs((a & 255) - (b & 255))) / 255f;
    }

    /** How far a picture painted in the other light is from the truth: under .03 nobody can tell. */
    float differs(Light o) {
        float d = Math.max(apart(haze, o.haze), Math.max(Math.abs(lamp - o.lamp), Math.abs(side - o.side) * .5f));
        return Math.max(d, Math.max(Math.abs(r - o.r), Math.max(Math.abs(b - o.b), Math.abs(rain - o.rain) * .3f)));
    }
}
