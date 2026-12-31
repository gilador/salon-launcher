package il.home.salon;

/**
 * One distant place, in units where the screen is 1000 wide and 562.5 high.
 *
 * paint() draws what stands still. It runs on a worker thread, now and then, so it may allocate.
 * part() draws the small pieces that move, each once, around its own origin. live() runs every
 * frame on top of the still picture and only moves those pieces about: it must not allocate.
 */
abstract class Place {
    final String key;
    final int flag;
    /** Top of the flag's hoist, and its height. */
    final double flagX, flagY, flagH;
    /** Left, top, right, bottom of every moving piece. */
    final float[][] parts;

    Place(String key, int flag, double flagX, double flagY, double flagH, float[]... parts) {
        this.key = key;
        this.flag = flag;
        this.flagX = flagX;
        this.flagY = flagY;
        this.flagH = flagH;
        this.parts = parts;
    }

    abstract void paint(Brush b);

    void part(Brush b, int i) {}

    /** Drawn before the still picture, straight onto the sky. */
    void behind(Live v) {}

    void live(Live v) {}

    float flagAlpha(Light e) {
        return 1;
    }

    // ---- shorthand for the painters

    static final double PI = Math.PI, TAU = Math.PI * 2;

    static float[] box(double l, double t, double r, double b) {
        return new float[] {(float) l, (float) t, (float) r, (float) b};
    }

    static int c(int r, int g, int b) {
        return M.rgb(r, g, b);
    }

    static int dim(int k, double f) {
        return M.rgb((int) Math.min(255, Math.round((k >> 16 & 255) * f)), (int) Math.min(255, Math.round((k >> 8 & 255) * f)), (int) Math.min(255, Math.round((k & 255) * f)));
    }

    static int mix(int a, int b, double t) {
        return M.mix(a, b, (float) t);
    }

    static int warm(double a) {
        return M.alpha(Light.WARMTH, (float) a);
    }

    static int alpha(int k, double a) {
        return M.alpha(k, (float) a);
    }

    static double lerp(double a, double b, double t) {
        return a + (b - a) * t;
    }

    static double rnd(double n) {
        return M.rnd(n);
    }

    static double sin(double x) {
        return Math.sin(x);
    }

    static double cos(double x) {
        return Math.cos(x);
    }

    static double pow(double x, double y) {
        return Math.pow(x, y);
    }

    static double bell(double x) {
        return Math.exp(-x * x);
    }
}
