package il.home.salon;

/**
 * Where the two dogs and the cat are and what they are up to: a pure function of time, as in Yard. No drawing here.
 *
 * The dogs mostly sleep and play a little, the black one a moment behind the blonde one. The cat does
 * as it likes: sits at a window, comes out by the door, washes, stalks something, sleeps, goes home.
 */
final class Pets {
    static final int COUNT = 3, BLONDE = 0, BLACK = 1, CAT = 2;
    static final int SLEEP = 0, SIT = 1, SNIFF = 2, BOW = 3, CHASE = 4, WASH = 5, STALK = 6, HOME = 7, WOOL = 8, HOP = 9;
    static final int DOGS = 340, CATS = 520;
    private static final float DOOR = .7f, LAG = 1.4f;

    /** Start second, activity, x, y. The black dog has the same list, later and a little to the side. */
    private static final float[][] DOG = {
        {0, SLEEP, 30, 9}, {98, SNIFF, 62, 13}, {106, BOW, 52, 14}, {113, CHASE, 52, 14}, {134, SIT, -10, 15},
        {154, SLEEP, 50, 17}, {258, SNIFF, 92, 15}, {266, CHASE, 52, 14}, {284, BOW, 40, 15}, {291, SLEEP, 30, 9}};
    /** Most of the day it sleeps: on the porch roof, and on the roof just below the warm chimney. */
    static final float ROOF_X = -27, ROOF_Y = -56;
    private static final float[][] CATTY = {
        {30, WASH, 14, 6}, {56, SIT, 70, 3}, {64, HOP, 62, -32.6f}, {68, SLEEP, 57, -33.8f},
        {150, SIT, 45, -36.6f}, {155, HOP, 24, -63.5f}, {160, SIT, -13, -64.3f}, {168, SLEEP, ROOF_X, ROOF_Y},
        {326, SIT, -13, -64.3f}, {333, SIT, 22, -63.6f}, {340, HOP, 45, -36.6f}, {344, HOP, 72, 5},
        {350, WOOL, 61, 6}, {386, STALK, 60, 17}, {412, SIT, 70, 3}, {420, HOP, 62, -32.6f}, {424, SLEEP, 57, -33.8f},
        {470, HOP, 72, 5}, {476, HOME, 0, 1}};
    /** At the living room window until STEP_OUT, and at the other one after coming home. */
    private static final float STEP_OUT = 24, BACK = 492, LEAVE = 512;
    /** When the cat leaps, seconds into the stalking. */
    static final float LEAP = 11, JUMP = 9;
    /** The ball of wool on the grass below the rocking chair. */
    static final float WOOL_X = 52, WOOL_Y = 5.5f;

    final int[] act = new int[COUNT];
    final float[] x = new float[COUNT], y = new float[COUNT], face = new float[COUNT], show = new float[COUNT];
    /** Seconds since arriving, below 0 on the way; seconds until leaving. */
    final float[] age = new float[COUNT], left = new float[COUNT];
    /** Height above the line of a jump. */
    float lift;
    /** 0 to 1: the cat at the living room window, and at the one right of the door. */
    final float[] sill = new float[2];
    float door;
    /** 1 for the moment in which the cat changes windows, when neither may show it. */
    float away;

    private final float[] spot = new float[2];

    private void spot(int i, float[] step, double t, float on) {
        float px = step[2], py = step[3];
        if (step[1] == CHASE) {
            // the black one is right behind, and now and then nearly catches up
            double a = t * 1.05 - (i == BLACK ? .55 + .2 * M.sin(t * .9) : 0);
            px += on * 34 * M.sin(a);
            py += on * 5 * M.cos(a * 2);
        } else if (i == BLACK) {
            px += step[1] == BOW ? 21 : step[1] == SIT ? -12 : 16;
            py += step[1] == BOW ? 0 : 2;
        }
        spot[0] = px;
        spot[1] = py;
    }

    void at(double t) {
        door = lift = 0;
        for (int i = 0; i < COUNT; i++) walk(i, t);
        float in = (float) (t - Math.floor(t / CATS) * CATS);
        sill[0] = M.sm((in - 2) / .8f) * (1 - M.sm((in - STEP_OUT) / .8f));
        away = Math.max(1 - M.sm((Math.abs(in - BACK) - 1) / .8f), Math.max(M.sm((in - LEAVE) / .8f), 1 - M.sm((in - 2) / .8f)));
        sill[1] = M.sm((in - BACK) / .8f) * (1 - M.sm((in - LEAVE) / .8f));
    }

    private void walk(int i, double now) {
        float[][] s = i == CAT ? CATTY : DOG;
        int len = i == CAT ? CATS : DOGS;
        double t = i == BLACK ? now - LAG : now;
        double round = Math.floor(t / len) * len;
        float in = (float) (t - round);
        int k = s.length - 1;
        while (k >= 0 && s[k][0] > in) k--;
        if (k < 0) {
            k = s.length - 1;
            round -= len;
        }
        float[] to = s[k], from = s[(k + s.length - 1) % s.length];
        double start = round + to[0], end = k + 1 < s.length ? round + s[k + 1][0] : round + len + s[0][0];
        float since = (float) (t - start);
        spot(i, from, start, 1);
        float x0 = spot[0] + (from[1] == STALK ? JUMP : 0), y0 = spot[1];
        spot(i, to, t, 0);
        float dx = spot[0] - x0, dy = spot[1] - y0, wait = from[1] == HOME ? DOOR : .8f;
        boolean hop = to[1] == HOP;
        float speed = hop ? 46 : to[1] == CHASE || from[1] == CHASE ? 30 : i == CAT ? 13 : 16, go = (float) Math.sqrt(dx * dx + dy * dy) / speed;
        act[i] = (int) to[1];
        left[i] = (float) (end - t);
        age[i] = since - wait - go;
        show[i] = from[1] == HOME ? M.sm(since / DOOR) : 1;
        if (age[i] < 0) {
            float f = go == 0 ? 1 : M.cl((since - wait) / go);
            x[i] = x0 + dx * f;
            y[i] = y0 + dy * f;
            face[i] = dx < 0 ? -1 : 1;
            if (hop) lift = f > 0 ? M.sin(Math.PI * f) * 5 : 0;
        } else {
            float on = M.sm(age[i] / 2.5f);
            spot(i, to, t, on);
            x[i] = spot[0];
            y[i] = spot[1];
            face[i] = to[1] == BOW ? i == BLACK ? -1 : 1 : to[1] == WOOL || to[1] == SIT || to[1] == SLEEP && i == BLACK ? -1 : 1;
            if (to[1] == CHASE) {
                spot(i, to, t + .05, M.sm((age[i] + .05f) / 2.5f));
                face[i] = spot[0] < x[i] ? -1 : 1;
            } else if (to[1] == STALK) {
                float leap = M.cl((age[i] - LEAP) / .6f);
                x[i] += JUMP * leap;
            }
            if (to[1] == HOME) show[i] = 1 - M.sm(age[i] / DOOR);
        }
        if (to[1] == HOME) door = Math.max(door, M.sm((age[i] + 1.2f) / .8f) * (1 - M.sm((age[i] - DOOR - .2f) / .8f)));
        if (from[1] == HOME) door = Math.max(door, 1 - M.sm((since - DOOR - .8f) / .8f));
    }

    boolean moves(int i) {
        return age[i] < 0 || act[i] == CHASE;
    }
}
