package il.home.salon;

import static il.home.salon.All.ok;

final class YardTest {
    static void run() {
        for (int mode = 0; mode < 2; mode++) {
            String m = mode == Yard.MILD ? "mild " : "cool ";
            Yard y = new Yard(mode);
            int len = Yard.ROUND[mode];
            boolean[][] did = new boolean[Yard.KIDS][10];
            boolean[] carried = new boolean[Yard.KIDS];
            float[] px = new float[Yard.KIDS], py = new float[Yard.KIDS], ps = new float[Yard.KIDS];
            float fastest = 0, blink = 0, step = .05f;
            boolean seats = true, arrives = true, unseen = true, tower = false, played = false, off = true;
            int[] was = {-1, -1, -1};
            float[] lastAge = new float[Yard.KIDS];
            for (int n = 0; n * step < 2 * len; n++) {
                y.at(n * step);
                for (int i = 0; i < Yard.KIDS; i++) {
                    if (n > 0) {
                        fastest = Math.max(fastest, (float) Math.hypot(y.x[i] - px[i], y.y[i] - py[i]) / step);
                        blink = Math.max(blink, Math.abs(y.show[i] - ps[i]));
                        if (was[i] != y.act[i]) arrives &= lastAge[i] > 1.5f;
                    }
                    px[i] = y.x[i];
                    py[i] = y.y[i];
                    ps[i] = y.show[i];
                    was[i] = y.act[i];
                    lastAge[i] = y.age[i];
                    if (y.age[i] >= 0) did[i][y.act[i]] = true;
                    if (y.act[i] == Yard.INSIDE && y.age[i] > 1) unseen &= y.show[i] == 0;
                    for (int j = 0; j < i; j++) seats &= y.act[i] > Yard.SWING_B || y.act[i] != y.act[j] || y.age[i] < 0 || y.age[j] < 0;
                    off &= mode == Yard.MILD || y.act[i] > Yard.SWING_B;
                }
                if (y.carrier >= 0) carried[y.carrier] = true;
                tower |= y.game > Yard.FALL;
                played |= y.ball == 1;
            }
            ok(m + "nobody jumps from place to place: " + fastest, fastest < 48);
            ok(m + "nobody blinks in or out: " + blink, blink < .12f);
            ok(m + "everybody gets there before leaving again", arrives);
            ok(m + "one child to a swing", seats);
            ok(m + "indoors is out of sight", unseen);
            ok(m + "a tower is built and falls", tower);
            ok(m + "the sisters pass the ball", played);
            ok(m + "each sister fetches treats in her turn, the toddler never", carried[0] && carried[1] && !carried[2]);
            ok(m + "swings only on mild days", off && did[2][Yard.SWING_A] == (mode == Yard.MILD));
            for (int i = 0; i < Yard.KIDS; i++) ok(m + "child " + i + " plays tag and has a treat", did[i][Yard.TAG] && did[i][Yard.TREAT]);
            ok(m + "the toddler has cars and blocks", did[2][Yard.CARS] && did[2][Yard.BLOCKS]);
        }
    }
}
