package il.home.salon;

/**
 * What the family does in the yard: a pure function of time, so nothing has to be remembered. No drawing here.
 *
 * Two sisters and their little brother follow a script a few minutes long. The sisters trade parts
 * every round, which happens in the middle of a game of tag, where nobody's place depends on a part.
 * Places are in cabin units: x from the middle of the house, y down the lawn from its foot.
 * The grown-ups have lists of their own: father pushes the swing, waters and rakes, mother brings
 * sandwiches and sits down to play, grandmother has her coffee and knits.
 */
final class Yard {
    static final int KIDS = 3, PEOPLE = 6, BIG = 0, SMALL = 1, TODDLER = 2, FATHER = 3, MOTHER = 4, GRANDMA = 5;
    static final int SWING_A = 0, SWING_B = 1, CARS = 2, BLOCKS = 3, BALL_LEFT = 4, BALL_RIGHT = 5, TREAT = 6, SNACK = 7, INSIDE = 8, TAG = 9, LUNCH = 10, PUSH = 11, WATER = 12, RAKE = 13, PORCH = 14, KNIT = 15, HANG = 16, TAKE = 17;
    static final int MILD = 0, COOL = 1;

    /** One building game: a block every 3.6s, then the tower comes down and everybody cheers. */
    static final int TOWER = 6;
    static final float GAME = 30, EACH = 3.6f, FALL = 24.5f, CHEER = 3;
    static final float TOWER_X = -41, MAT_Y = 10, SWING_Y = 3.6f, PORCH_X = 59, PORCH_Y = -1.6f;
    /** The washing line, and where along it each of the four pieces hangs. */
    static final float LINE_X = 68, LINE = 45;
    static final float[] PEG = {.16f, .4f, .62f, .82f};
    private static final float HANGING = 10, TAKING = 6;
    private static final float DOOR = .7f, TAG_X = -76, TAG_Y = 13;
    private static final float[] BEHIND = {1.3f, .7f, 0};
    private static final float[] SPEED = {21, 19, 14, 17, 17, 11};

    /** Start second and activity, in turn: the sister who fetches, the other sister, the toddler, father, mother, grandmother. */
    private static final int[][][] SCRIPT = {
        {{18, SWING_A, 62, CARS, 106, INSIDE, 121, TREAT, 152, BALL_LEFT, 202, SWING_A, 272, LUNCH, 300, BALL_LEFT, 332, TAG},
         {18, SWING_B, 62, BLOCKS, 126, TREAT, 152, BALL_RIGHT, 202, SWING_B, 272, LUNCH, 300, BALL_RIGHT, 332, TAG},
         {18, CARS, 66, BLOCKS, 126, TREAT, 154, SWING_A, 200, INSIDE, 214, SNACK, 238, CARS, 272, LUNCH, 300, BLOCKS, 332, TAG},
         {64, RAKE, 108, WATER, 152, PUSH, 272, RAKE, 300, INSIDE, 338, PUSH},
         {274, LUNCH, 300, BLOCKS, 332, INSIDE},
         {20, INSIDE, 62, HANG, 112, KNIT, 200, INSIDE, 268, TAKE, 300, PORCH}},
        {{18, BALL_LEFT, 100, INSIDE, 115, TREAT, 146, BLOCKS, 182, BALL_LEFT, 252, LUNCH, 280, BALL_LEFT, 314, TAG},
         {18, BALL_RIGHT, 100, BLOCKS, 120, TREAT, 146, INSIDE, 178, BALL_RIGHT, 252, LUNCH, 280, BALL_RIGHT, 314, TAG},
         {18, CARS, 60, BLOCKS, 120, TREAT, 146, BLOCKS, 182, CARS, 252, LUNCH, 280, BLOCKS, 314, TAG},
         {18, RAKE, 130, INSIDE, 190, RAKE},
         {254, LUNCH, 280, BLOCKS, 314, INSIDE},
         {20, INSIDE, 70, KNIT, 180, INSIDE, 262, PORCH}}};
    static final int[] ROUND = {350, 332};

    final int mode;
    final int[] act = new int[PEOPLE];
    final float[] x = new float[PEOPLE], y = new float[PEOPLE], face = new float[PEOPLE];
    /** Seconds since they arrived, below 0 on the way; seconds until they leave; 0 to 1 for out of sight to in full view. */
    final float[] age = new float[PEOPLE], left = new float[PEOPLE], show = new float[PEOPLE];
    /** Whoever is carrying treats for everybody, or -1. */
    int carrier;
    /** How far somebody going through holds the door open. */
    float door;
    /** Seconds into a building game, or -1 while the blocks lie about. */
    float game;
    /** Where the ball is, its height, how near it is to each sister's foot; ball is 0 when it is put away. */
    float ball, ballX, ballUp;
    final float[] kick = new float[2];

    /** The activity before this one. */
    final int[] was = new int[PEOPLE];
    /** How much of each piece of washing is on the line. */
    final float[] hung = new float[PEG.length];

    private float peg;
    private final float[] spot = new float[2];

    Yard(int mode) {
        this.mode = mode;
    }

    private int[] script(int kid, long round) {
        return SCRIPT[mode][kid >= TODDLER ? kid : (kid + round & 1) == 0 ? 0 : 1];
    }

    /** Where an activity takes place, with the movement that belongs to it once it is under way. */
    private void spot(int kid, int act, double t, float on) {
        float px, py = MAT_Y;
        switch (act) {
            case SWING_A: px = -129; py = SWING_Y; break;
            case SWING_B: px = -104; py = SWING_Y; break;
            case BALL_LEFT: px = -116 + on * wander(t, 1.7, 0); py = 21; break;
            case BALL_RIGHT: px = -74 + on * wander(t, 2.3, 1); py = 21; break;
            case INSIDE: px = -.6f; py = .8f; break;
            case TAG: {
                double a = t * .72 - BEHIND[kid];
                px = TAG_X + M.lerp((kid - 1) * 20, 32 * M.cos(a), on);
                py = TAG_Y + on * 6 * M.sin(a);
                break;
            }
            case PUSH: px = -150; py = SWING_Y; break;
            // under the swings, while nobody is on them
            case WATER: px = -93 + on * 5 * M.sin(t * .2); py = 9; break;
            case RAKE: px = mode == MILD ? -110 + on * 9 * M.sin(t * .2) : -136 + on * 5 * M.sin(t * .11); py = 9; break;
            case PORCH: case KNIT: px = PORCH_X; py = PORCH_Y; break;
            case HANG: case TAKE: {
                // along the line, from one piece of washing to the next
                float q = act == HANG ? (float) (on * peg) : 3 - on * peg;
                int n = (int) Math.min(2, q);
                px = LINE_X + LINE * M.lerp(PEG[n], PEG[n + 1], M.cl(q - n)) - 2.5f;
                py = -3;
                break;
            }
            default: px = kid == MOTHER && act == LUNCH ? -17 : kid == TODDLER ? -50 : act == BLOCKS || kid == helper ? -32 : -63;
        }
        spot[0] = px;
        spot[1] = py;
    }

    /** The sister who sits by the blocks at treat time; the other one comes from the house to the far side. */
    private int helper;

    /** Between kicks each sister moves to where the next pass will find her. */
    private static float wander(double t, double step, double shift) {
        double q = t / 1.9;
        long n = (long) Math.floor(q);
        return 4.5f * M.lerp(M.sin(n * step + shift), M.sin((n + 1) * step + shift), M.sm((float) (q - n)));
    }

    void at(double t) {
        int len = ROUND[mode];
        carrier = -1;
        door = ball = 0;
        game = -1;
        for (int i = 0; i < PEOPLE; i++) {
            long round = (long) Math.floor(t / len);
            int[] s = script(i, round);
            float in = (float) (t - round * (double) len);
            int k = s.length - 2;
            while (k >= 0 && s[k] > in) k -= 2;
            if (k < 0) {
                round--;
                s = script(i, round);
                k = s.length - 2;
            }
            double start = round * (double) len + s[k], end = k + 2 < s.length ? round * (double) len + s[k + 2] : (round + 1) * (double) len + script(i, round + 1)[0];
            long pr = k > 0 ? round : round - 1;
            int[] ps = script(i, pr);
            int from = k > 0 ? s[k - 1] : ps[ps.length - 1], to = s[k + 1];
            helper = (int) (round + 1 & 1);

            float since = (float) (t - start);
            act[i] = to;
            was[i] = from;
            peg = 3;
            left[i] = (float) (end - t);
            spot(i, from, start, 1);
            peg = 0;
            float x0 = spot[0], y0 = spot[1], wait = from == INSIDE ? DOOR : 0;
            spot(i, to, t, 0);
            float dx = spot[0] - x0, dy = spot[1] - y0, far = (float) Math.sqrt(dx * dx + dy * dy), walk = far / SPEED[i];
            age[i] = since - wait - walk;
            show[i] = from == INSIDE ? M.sm(since / DOOR) : 1;
            if (age[i] < 0) {
                float f = walk == 0 ? 1 : M.cl((since - wait) / walk);
                x[i] = x0 + dx * f;
                y[i] = y0 + dy * f;
                face[i] = dx < 0 ? -1 : 1;
                if ((to == TREAT || to == LUNCH) && from == INSIDE) carrier = i;
            } else {
                peg = pegAt(to, age[i]);
                spot(i, to, t, to == HANG || to == TAKE ? 1 : M.sm(age[i] / 2.5f));
                x[i] = spot[0];
                y[i] = spot[1];
                face[i] = to == BALL_RIGHT || to == CARS && i == TODDLER || to == RAKE || to == WATER || i != TODDLER && (to == BLOCKS || (to == TREAT || to == LUNCH) && (i == helper || i == MOTHER)) ? -1 : 1;
                if (to == LUNCH && from == INSIDE && age[i] < 2) carrier = i;
                if (to == TAG) {
                    float here = x[i];
                    spot(i, to, t + .05, M.sm((age[i] + .05f) / 2.5f));
                    face[i] = spot[0] < here ? -1 : 1;
                }
                if (to == INSIDE) show[i] = 1 - M.sm(age[i] / DOOR);
            }
            if (to == INSIDE) door = Math.max(door, M.sm((age[i] + 1.2f) / .8f) * (1 - M.sm((age[i] - DOOR - .2f) / .8f)));
            if (from == INSIDE) door = Math.max(door, 1 - M.sm((since - DOOR - .8f) / .8f));
            if (i == TODDLER && to == BLOCKS && age[i] >= 0) {
                float g = age[i] % GAME;
                if (left[i] + g > GAME - .01f) game = g;
            }
        }
        washing((float) (t - Math.floor(t / len) * len));
        ball(t);
    }

    /** From piece to piece: most of the time at one, then a few steps to the next. */
    private static float pegAt(int act, float age) {
        float q = age / (act == HANG ? HANGING : TAKING);
        int n = (int) q;
        return Math.min(3, n + M.sm((q - n - .8f) / .2f));
    }

    /** Grandmother hangs it out piece by piece, and takes it in when it is dry. */
    private void washing(float in) {
        int a = act[GRANDMA];
        int[] s = script(GRANDMA, 0);
        for (int n = 0; n < hung.length; n++) {
            if (mode == COOL) hung[n] = 0;
            else if (a == HANG) hung[n] = M.sm((age[GRANDMA] - n * HANGING - 3) / 2.5f);
            else if (a == TAKE) hung[n] = 1 - M.sm((age[GRANDMA] - (3 - n) * TAKING - 2) / 1.5f);
            else hung[n] = in >= s[4] && in < s[8] ? 1 : 0;
        }
    }

    /** 0 to 1: this one is in the house, and may be seen passing a window. */
    float indoors(int i) {
        return act[i] != INSIDE ? 0 : M.sm(age[i] - DOOR - .5f) * M.sm(left[i] - .5f);
    }

    private void ball(double t) {
        int l = act[BIG] == BALL_LEFT ? BIG : SMALL, r = 1 - l;
        kick[0] = kick[1] = 0;
        if (act[l] != BALL_LEFT || act[r] != BALL_RIGHT) return;
        ball = Math.min(M.sm(Math.min(age[l], age[r]) / .6f), M.sm(left[l] / .6f));
        // one pass takes 1.9s; every third one is lobbed
        double q = t / 1.9;
        long n = (long) Math.floor(q);
        float f = (float) (q - n);
        boolean right = (n & 1) == 0;
        float a = x[l] + 5, b = x[r] - 5, e = 1 - (float) Math.pow(1 - f, 1.5);
        ballX = right ? M.lerp(a, b, e) : M.lerp(b, a, e);
        ballUp = n % 3 == 0 ? M.sin(Math.PI * f) * 19 : Math.abs(M.sin(Math.PI * 2 * f)) * 3.6f * (1 - f * .5f);
        kick[l] = near(right ? f : 1 - f) * ball;
        kick[r] = near(right ? 1 - f : f) * ball;
    }

    private static float near(float x) {
        return M.sm(1 - Math.min(Math.abs(x), 1) / .28f);
    }

    /** How far a swing is pushed: it starts and stops gently. */
    float swinging(int i) {
        return act[i] > SWING_B || age[i] < 0 ? 0 : M.sm(age[i] / 4) * M.sm((left[i] - .2f) / 4);
    }

    /** Whoever sits on this swing, or -1. */
    int rider(int seat) {
        for (int i = 0; i < KIDS; i++) if (act[i] == seat && age[i] >= 0) return i;
        return -1;
    }
}
