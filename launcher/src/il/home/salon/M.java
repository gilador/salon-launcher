package il.home.salon;

/** Maths and colour helpers. Colours are packed ints so mixing allocates nothing. */
final class M {
    static final float DEG = (float) (180 / Math.PI);
    private static final int N = 4096;
    private static final double SCALE = N / (2 * Math.PI);
    private static final float[] SIN = new float[N + 1];

    static {
        for (int i = 0; i <= N; i++) SIN[i] = (float) Math.sin(i / SCALE);
    }

    private M() {}

    /** Table sine with interpolation; well below a hundredth of a pixel of error here. */
    static float sin(double x) {
        double p = x * SCALE;
        long i = (long) p;
        if (p < i) i--;
        float f = (float) (p - i);
        int k = (int) (i & (N - 1));
        return SIN[k] + (SIN[k + 1] - SIN[k]) * f;
    }

    static float cos(double x) {
        return sin(x + Math.PI / 2);
    }

    /** The prototype's hash: same seeds give the same scene. */
    static float rnd(double n) {
        double x = Math.sin(n * 127.1) * 43758.5;
        return (float) (x - Math.floor(x));
    }

    static float cl(float x) {
        return x < 0 ? 0 : x > 1 ? 1 : x;
    }

    static float sm(float x) {
        x = cl(x);
        return x * x * (3 - 2 * x);
    }

    static double frac(double x) {
        return x - Math.floor(x);
    }

    static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    private static int chan(int a, int b, float t) {
        int v = Math.round(a + (b - a) * t);
        return v < 0 ? 0 : v > 255 ? 255 : v;
    }

    static int rgb(int r, int g, int b) {
        return 0xff000000 | r << 16 | g << 8 | b;
    }

    /** Opaque mix of two colours. */
    static int mix(int a, int b, float t) {
        return 0xff000000
                | chan(a >> 16 & 255, b >> 16 & 255, t) << 16
                | chan(a >> 8 & 255, b >> 8 & 255, t) << 8
                | chan(a & 255, b & 255, t);
    }

    /** f times as bright, still opaque. */
    static int dim(int k, double f) {
        return rgb((int) Math.min(255, Math.round((k >> 16 & 255) * f)), (int) Math.min(255, Math.round((k >> 8 & 255) * f)), (int) Math.min(255, Math.round((k & 255) * f)));
    }

    static int alpha(int c, float a) {
        return Math.round(cl(a) * 255) << 24 | c & 0xffffff;
    }

    /** A quiet, dark colour out of a picture, for the space around it: its liveliest hue, or slate when it has none. */
    static int ground(int[] px) {
        double r = 0, g = 0, b = 0, sum = 1e-6;
        for (int p : px) {
            int x = p >> 16 & 255, y = p >> 8 & 255, z = p & 255, hi = Math.max(x, Math.max(y, z)), lo = Math.min(x, Math.min(y, z));
            double w = (p >>> 24) / 255.0 * (hi - lo) * (hi - lo);
            r += w * x;
            g += w * y;
            b += w * z;
            sum += w;
        }
        if (sum < px.length * 20) return 0xff2a3650;
        r /= sum;
        g /= sum;
        b /= sum;
        double k = Math.min(1, 62 / (.3 * r + .6 * g + .1 * b)); // dark enough for white text and for the icon to stand out
        return rgb((int) (r * k), (int) (g * k), (int) (b * k));
    }
}
