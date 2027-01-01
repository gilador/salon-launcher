package il.home.salon;

/** Scene state: hour, weather easing, palette, and who is out at the cabin. No drawing here. */
final class World {
    /** The day the scene was painted for, Israel at the end of December: sun is measured on this clock. */
    static final float RISE = 6.65f, SET = 16.75f;
    static final int CLEAR = 0, CLOUDY = 1, RAIN = 2, STORM = 3;
    static final String[] KEYS = {"clear", "cloudy", "rain", "storm"};
    static final int CLOUDS = 34;

    private static final float[] GREY = {0, .4f, .66f, .84f};
    private static final int[] TINT = {0x808080, 0x7d8794, 0x56626f, 0x38424f};
    private static final int[] COUNT = {5, 25, 29, 34};
    private static final float[] DARK = {0, .12f, .6f, .92f};
    private static final float[] WET = {0, 0, .4f, 1};
    private static final float[] WIND = {.45f, .8f, 1.25f, 3};

    // hour, then sky top, sky mid, horizon, far hill, middle hill, near hill
    private static final float[] KH = {0, 5.4f, 6.7f, 8.6f, 12, 15, 16.7f, 17.6f, 19, 24};
    private static final int[][] KC = {
        {0x0a1130, 0x121b44, 0x25305e, 0x1c2650, 0x141c3c, 0x0a0f22},
        {0x0f1840, 0x2b2f63, 0x5a4a76, 0x2b2f58, 0x1c2145, 0x0d1228},
        {0x34588c, 0xc08a8c, 0xf3bd8c, 0x8d7590, 0x5a5674, 0x2c3048},
        {0x2f74b0, 0x6fa6cc, 0xcfe0dc, 0x7ea3a8, 0x4f8078, 0x28524a},
        {0x2069ad, 0x5a9ccb, 0xb5d6df, 0x75a2a6, 0x47806f, 0x235045},
        {0x2d6ba6, 0x7fa6bd, 0xecd3a4, 0x8a9c98, 0x567a68, 0x2b4d42},
        {0x34457c, 0xbd6a68, 0xf5a25e, 0x87597a, 0x533e60, 0x2a2440},
        {0x1a2354, 0x54417a, 0xb0647a, 0x4b3b68, 0x2e2a50, 0x161a34},
        {0x0a1130, 0x121b44, 0x25305e, 0x1c2650, 0x141c3c, 0x0a0f22},
        {0x0a1130, 0x121b44, 0x25305e, 0x1c2650, 0x141c3c, 0x0a0f22}};
    private static final float[] MUTE = {1, 1, .9f, .75f, .5f, .35f};

    int weather;
    /** Which of the distant places is behind the hills. */
    int place;
    private Rules.Family family = Rules.Family.INSIDE;
    private float temp = Float.NaN;
    private float rise = RISE, set = SET, riseTo = RISE, setTo = SET;
    float hour, hourTarget;
    /** The hour in the scene's own December day: RISE at today's sunrise, SET at today's sunset. */
    float sun;
    float grey, clouds, dark, rain, wind, storm;
    float out, flies, play, light, smoke;
    /** After the lamps go out: the television with a bedside lamp in the next room, then one nightlight. */
    float tv, nightlight;
    double t = 40, air = 40, drift = 40, fall = 40;
    final float[] cloudAlpha = new float[CLOUDS];
    private final float[] cloudRate = new float[CLOUDS];
    private float tr, tg, tb;
    private float hOut, hFlies, hPlay, hLight, hSmoke, hTv, hNightlight;

    /** The six palette colours for this frame, and how much of a night it is. */
    final int[] p = new int[6];
    float night;

    World() {
        for (int i = 0; i < CLOUDS; i++) cloudRate[i] = 1 / (4 + 2.5f * M.rnd(i + 77));
    }

    /** New facts; step() eases towards them. Temperature is NaN when it was never known. */
    void set(int condition, Rules.Family family, float temp, float rise, float set) {
        weather = condition;
        this.family = family;
        this.temp = temp;
        riseTo = rise;
        setTo = set;
    }

    /** Jump straight to where step() is heading. */
    void settle(float h) {
        int w = weather;
        hour = hourTarget = h;
        rise = riseTo;
        set = setTo;
        grey = GREY[w];
        clouds = COUNT[w];
        dark = DARK[w];
        rain = WET[w];
        wind = WIND[w];
        storm = w == STORM ? 1 : 0;
        tr = TINT[w] >> 16 & 255;
        tg = TINT[w] >> 8 & 255;
        tb = TINT[w] & 255;
        for (int i = 0; i < CLOUDS; i++) cloudAlpha[i] = i < COUNT[w] ? 1 : 0;
        home();
        out = hOut;
        flies = hFlies;
        play = hPlay;
        light = hLight;
        smoke = hSmoke;
        tv = hTv;
        nightlight = hNightlight;
        palette();
    }

    /** Twilight keeps its length; the daylight between is stretched to fit, and midnight stays midnight. */
    private static float sun(float h, float rise, float set) {
        float dawn = rise - 1.25f, night = set + 2.25f;
        if (h < dawn) return h / dawn * 5.4f;
        if (h < rise) return RISE - (rise - h);
        if (h <= set) return RISE + (h - rise) / (set - rise) * (SET - RISE);
        if (h < night) return SET + (h - set);
        return 19 + (h - night) / (24 - night) * 5;
    }

    private void home() {
        sun = sun(hour, rise, set);
        float dk = sun < 12 ? 1 - M.sm((sun - 6) / 1.4f) : M.sm((sun - 16.2f) / 1.2f);
        boolean cool = !Rules.mild(weather, temp);
        boolean late = hour >= Rules.BED || hour < Rules.WAKE;
        hOut = family == Rules.Family.SWINGS ? 1 : 0;
        hFlies = weather == CLEAR ? hOut : 0;
        hPlay = family == Rules.Family.COATS ? 1 : 0;
        hTv = !late && hour >= Rules.TV ? 1 : 0;
        hNightlight = late ? 1 : 0;
        hLight = late || hTv > 0 ? 0 : Math.max(dk, cool ? 1 : 0);
        hSmoke = cool || dk > .35f ? (late ? .45f : 1) : 0;
    }

    void step(float dt) {
        // the hour glides to a new target the short way round the clock
        float d = hourTarget - hour;
        if (d > 12) d -= 24;
        if (d < -12) d += 24;
        if (Math.abs(d) < .02f) {
            hour = hourTarget;
        } else {
            hour += d * (1 - (float) Math.exp(-dt / 1.6f));
            if (hour < 0) hour += 24;
            if (hour >= 24) hour -= 24;
        }
        float slow = 1 - (float) Math.exp(-dt / 2.6f);
        rise += (riseTo - rise) * slow;
        set += (setTo - set) * slow;
        home();
        float eh = 1 - (float) Math.exp(-dt / 1.3f), e = slow;
        out += (hOut - out) * eh;
        flies += (hFlies - flies) * eh;
        play += (hPlay - play) * eh;
        light += (hLight - light) * eh;
        smoke += (hSmoke - smoke) * eh;
        tv += (hTv - tv) * eh;
        nightlight += (hNightlight - nightlight) * eh;
        int w = weather, n = COUNT[w];
        grey += (GREY[w] - grey) * e;
        clouds += (n - clouds) * e;
        dark += (DARK[w] - dark) * e;
        rain += (WET[w] - rain) * e;
        wind += (WIND[w] - wind) * e;
        storm += ((w == STORM ? 1 : 0) - storm) * e;
        tr += ((TINT[w] >> 16 & 255) - tr) * e;
        tg += ((TINT[w] >> 8 & 255) - tg) * e;
        tb += ((TINT[w] & 255) - tb) * e;
        for (int i = 0; i < CLOUDS; i++) {
            boolean in = i < n, go = in ? i < clouds + 1 : i >= clouds - 1;
            if (go) cloudAlpha[i] = M.cl(cloudAlpha[i] + (in ? dt : -dt) * cloudRate[i]);
        }
        t += dt;
        air += dt * (.55 + wind * .6);
        drift += dt * (.5 + wind);
        fall += dt * (.8 + .7 * storm);
        palette();
    }

    private void palette() {
        int i = 0;
        while (i < KH.length - 2 && KH[i + 1] < sun) i++;
        float f = (sun - KH[i]) / (KH[i + 1] - KH[i]);
        int mid = M.mix(KC[i][1], KC[i + 1][1], f);
        float lum = ((mid >> 16 & 255) * .3f + (mid >> 8 & 255) * .6f + (mid & 255) * .1f) / 255;
        float k = .12f + .88f * M.cl((lum - .1f) * 2.2f);
        int g = M.rgb(Math.round(M.lerp(14, tr, k)), Math.round(M.lerp(18, tg, k)), Math.round(M.lerp(32, tb, k)));
        for (int j = 0; j < 6; j++) p[j] = M.mix(M.mix(KC[i][j], KC[i + 1][j], f), g, grey * MUTE[j]);
        // night is judged on the unmuted sky, so a storm at noon stays day
        night = M.cl(1 - lum * 3.2f);
    }

    /** Wind passes across the field as a wave, so things bend one after another. */
    float bend(double x) {
        float gust = M.sin(air * 1.15 - x * 7) * .6f + M.sin(air * 2.3 - x * 13) * .25f + M.sin(air * .41 + x * 3) * .35f;
        return wind * wind * .055f + .02f + gust * (.05f + wind * .075f);
    }

    /** How brightly the television lights the room: each shot of the film has its own level, and the cuts are quick but not abrupt. */
    static float flicker(double t) {
        double q = t / 2.3;
        long n = (long) Math.floor(q);
        float cut = .55f * M.rnd(n + 91), f = M.sm(((float) (q - n) - cut) / .12f);
        return .6f + .32f * M.lerp(M.rnd(n + 30), M.rnd(n + 31), f) + .04f * M.sin(t * 5.1) * M.sin(t * 1.3);
    }

    static double strike(long n) {
        return n * 8 + .5 + 5.5 * M.rnd(n + 41);
    }

    static int weatherOf(String key) {
        for (int i = 0; i < KEYS.length; i++) if (KEYS[i].equals(key)) return i;
        return CLEAR;
    }
}
