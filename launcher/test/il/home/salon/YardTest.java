package il.home.salon;

import static il.home.salon.All.ok;

final class YardTest {
    static void run() {
        for (int mode = 0; mode < 2; mode++) {
            String m = mode == Yard.MILD ? "mild " : "cool ";
            Yard y = new Yard(mode);
            int len = Yard.ROUND[mode];
            boolean[][] did = new boolean[Yard.PEOPLE][18];
            boolean[] carried = new boolean[Yard.PEOPLE];
            float[] px = new float[Yard.PEOPLE], py = new float[Yard.PEOPLE], ps = new float[Yard.PEOPLE];
            float fastest = 0, blink = 0, step = .05f;
            boolean seats = true, arrives = true, unseen = true, tower = false, played = false, off = true, pushed = true, twice = false, washing = false, clear = true, under = true;
            int away = 0, all = 0;
            float snap = 0;
            float[] hung = new float[4];
            int[] was = {-1, -1, -1, -1, -1, -1};
            float[] lastAge = new float[Yard.PEOPLE];
            for (int n = 0; n * step < 2 * len; n++) {
                y.at(n * step);
                for (int i = 0; i < Yard.PEOPLE; i++) {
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
                if (y.act[2] == Yard.SWING_A && y.age[2] > 0) pushed &= y.act[Yard.FATHER] == Yard.PUSH && y.age[Yard.FATHER] > 0;
                int job = y.act[Yard.FATHER];
                if ((job == Yard.WATER || job == Yard.RAKE) && y.age[Yard.FATHER] > 2.5f) {
                    clear &= y.rider(Yard.SWING_A) < 0 && y.rider(Yard.SWING_B) < 0;
                    under &= mode == Yard.COOL || y.x[Yard.FATHER] < -85 && y.x[Yard.FATHER] > -130;
                }
                for (int i = 0; i < Yard.PEOPLE; i++) twice |= y.indoors(i) > 0 && y.show[i] > 0;
                if (y.show[Yard.GRANDMA] == 0) away++;
                for (int i = 0; i < 4; i++) {
                    if (n > 0) snap = Math.max(snap, Math.abs(y.hung[i] - hung[i]));
                    hung[i] = y.hung[i];
                    washing |= y.hung[i] == 1;
                }
                all++;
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
            ok(m + "mother brings sandwiches and stays to play", carried[Yard.MOTHER] && did[Yard.MOTHER][Yard.LUNCH] && did[Yard.MOTHER][Yard.BLOCKS]);
            ok(m + "father has a garden to look after", did[Yard.FATHER][Yard.RAKE] && did[Yard.FATHER][Yard.WATER] == (mode == Yard.MILD) && did[Yard.FATHER][Yard.PUSH] == (mode == Yard.MILD));
            ok(m + "grandmother knits, has coffee and goes in", did[Yard.GRANDMA][Yard.KNIT] && did[Yard.GRANDMA][Yard.PORCH] && did[Yard.GRANDMA][Yard.INSIDE]);
            ok(m + "nobody is at the window and in the yard at once", !twice);
            ok(m + "grandmother is away some of the time: " + away + " of " + all, away > all * .2f && away < all * .5f);
            ok(m + "washing on mild days only", washing == (mode == Yard.MILD) && did[Yard.GRANDMA][Yard.HANG] == washing && did[Yard.GRANDMA][Yard.TAKE] == washing);
            ok(m + "washing does not pop on or off the line: " + snap, snap < .1f);
            ok(m + "father rakes and waters by the swings, when nobody swings", clear && under);
            ok(m + "father pushes the toddler", mode == Yard.COOL || pushed);
            ok(m + "the toddler has cars and blocks", did[2][Yard.CARS] && did[2][Yard.BLOCKS]);
        }
    }
}
