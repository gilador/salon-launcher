package il.home.salon;

/**
 * Runs a block of a drawing file. Only arithmetic, and drawing through a Pen: there is nothing here
 * that could reach a file, the network or the rest of the app. Allocates nothing after the constructor.
 */
final class Machine {
    interface Pen {
        /** The first n of a are the values; all of them are real numbers. */
        void draw(Op op, double[] a, int n);
    }

    /** A block made ready by Sheet, which has checked that it ends, and that it fits in STACK and VARS. */
    static final class Block {
        static final Block EMPTY = new Block(new int[] {HALT}, new double[0]);
        final int[] code;
        final double[] data;

        Block(int[] code, double[] data) {
            this.code = code;
            this.data = data;
        }
    }

    static final int STACK = 96, VARS = 240;
    // each but HALT, GET and the operators is followed by a number
    static final int HALT = 0, CONST = 1, LOAD = 2, STORE = 3, TABLE = 4, JUMP = 5, UNLESS = 6, DRAW = 7, COUNT = 8, CALL = 9, GET = 10;
    static final int ADD = 20, SUB = 21, MUL = 22, DIV = 23, MOD = 24, LESS = 25, MORE = 26, LESSEQ = 27, MOREEQ = 28, EQ = 29, NE = 30, NEG = 31;

    /** What a file can read. The last three move, so the still picture has no use for them. */
    static final String[] GIVEN = {"night", "day", "grey", "dark", "rain", "gold", "lamp", "side", "hour", "wind", "t", "air", "drift"};
    static final int STILL_GIVEN = 10;
    static final String[] FUNCTIONS = {"sin", "cos", "abs", "floor", "sqrt", "exp", "rnd", "smooth", "bend", "warm", "min", "max", "pow", "dim", "alpha", "over",
            "lerp", "clamp", "mix", "lit", "litup", "glass", "cross", "pick"};
    static final int[] TAKES = {1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 2, 2, 2, 2,
            3, 3, 3, 2, 3, 4, 3, 3};
    private static final Op[] OPS = Op.values();

    Light light;
    double wind, t, air, drift;
    private final double[] stack = new double[STACK], vars = new double[VARS], args = new double[STACK];

    /** What the block leaves on the stack, for one that is a single sum; otherwise 0. */
    double run(Block b, Pen pen) {
        int[] code = b.code;
        double[] s = stack, v = vars;
        int n = 0, i = 0;
        while (true) {
            int op = code[i++];
            switch (op) {
                case HALT: return n > 0 ? s[n - 1] : 0;
                case CONST: s[n++] = b.data[code[i++]]; break;
                case LOAD: s[n++] = v[code[i++]]; break;
                case STORE: v[code[i++]] = s[--n]; break;
                case TABLE: s[n - 1] = b.data[code[i++] + (int) s[n - 1]]; break;
                case JUMP: i = code[i]; break;
                case UNLESS: i = s[--n] != 0 ? i + 1 : code[i]; break;
                case COUNT: v[code[i++]]++; break;
                case GET: s[n++] = given(code[i++]); break;
                case CALL: {
                    int f = code[i++];
                    n -= TAKES[f] - 1;
                    s[n - 1] = call(f, s, n - 1);
                    break;
                }
                case DRAW: {
                    Op what = OPS[code[i++]];
                    int count = code[i++];
                    n -= count;
                    for (int j = 0; j < count; j++) {
                        double x = s[n + j];
                        args[j] = x != x ? 0 : Math.max(-4e9, Math.min(4e9, x));
                    }
                    pen.draw(what, args, count);
                    break;
                }
                case NEG: s[n - 1] = -s[n - 1]; break;
                default:
                    n--;
                    s[n - 1] = sum(op, s[n - 1], s[n]);
            }
        }
    }

    static double sum(int op, double a, double b) {
        switch (op) {
            case ADD: return a + b;
            case SUB: return a - b;
            case MUL: return a * b;
            case DIV: return b == 0 ? 0 : a / b;
            case MOD: return b == 0 ? 0 : a - Math.floor(a / b) * b; // never below 0, so that things come round both ways
            case LESS: return a < b ? 1 : 0;
            case MORE: return a > b ? 1 : 0;
            case LESSEQ: return a <= b ? 1 : 0;
            case MOREEQ: return a >= b ? 1 : 0;
            case EQ: return a == b ? 1 : 0;
            default: return a != b ? 1 : 0;
        }
    }

    private double given(int i) {
        switch (i) {
            case 0: return light.night;
            case 1: return light.day;
            case 2: return light.grey;
            case 3: return light.dark;
            case 4: return light.rain;
            case 5: return light.gold;
            case 6: return light.lamp;
            case 7: return light.side;
            case 8: return light.hour;
            case 9: return wind;
            case 10: return t;
            case 11: return air;
            default: return drift;
        }
    }

    static int colour(double v) {
        return (int) (long) v;
    }

    private double call(int f, double[] s, int at) {
        double a = s[at], b = s[at + 1], c = s[at + 2];
        switch (f) {
            case 0: return M.sin(a);
            case 1: return M.cos(a);
            case 2: return Math.abs(a);
            case 3: return Math.floor(a);
            case 4: return Math.sqrt(Math.max(0, a));
            case 5: return Math.exp(Math.min(50, a));
            case 6: return M.rnd(a);
            case 7: return M.sm((float) a);
            case 8: return wind * wind * .055 + .02 + .05 * M.sin(a * 17) * wind;
            case 9: return M.alpha(Light.WARMTH, (float) a);
            case 10: return Math.min(a, b);
            case 11: return Math.max(a, b);
            case 12: return Math.pow(a, b);
            case 13: return M.dim(colour(a), b);
            case 14: return M.alpha(colour(a), (float) b);
            case 15: return Light.over(colour(a), colour(b));
            case 16: return a + (b - a) * c;
            case 17: return Math.max(b, Math.min(c, a));
            case 18: return M.mix(colour(a), colour(b), M.cl((float) c));
            case 19: return light.lit(colour(a), b);
            case 20: return light.lit(colour(a), b, c);
            case 21: { // a window: lamplight when someone is in, otherwise the dark of the glass
                int k = light.lit(colour(b), c, s[at + 3]);
                return a != 0 ? Light.over(k, M.alpha(Light.WARMTH, (float) (light.lamp * (1 - c)))) : k;
            }
            case 22: { // speed, where from, and the width to cross: as Live.cross
                double w = Math.max(1, c) + 120;
                return sum(MOD, b + t * a, w) - 60;
            }
            default: return a != 0 ? b : c;
        }
    }
}
