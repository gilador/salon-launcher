package il.home.salon;

import static il.home.salon.All.ok;

final class PetsTest {
    static void run() {
        Pets p = new Pets();
        float step = .05f, fastest = 0, near = 0, twice = 0, blink = 0;
        float[] px = new float[Pets.COUNT], py = new float[Pets.COUNT], ps = new float[Pets.COUNT], last = new float[Pets.COUNT];
        int[] was = {-1, -1, -1};
        int asleep = 0, naps = 0, window = 0, apart = 0, all = 0;
        boolean high = false, low = false, arrives = true, sill0 = false, sill1 = false;
        boolean[] did = new boolean[10];
        for (int n = 0; n * step < Pets.CATS * 2; n++, all++) {
            p.at(n * step);
            for (int i = 0; i < Pets.COUNT; i++) {
                if (n > 0) {
                    fastest = Math.max(fastest, (float) Math.hypot(p.x[i] - px[i], p.y[i] - py[i]) / step);
                    blink = Math.max(blink, Math.abs(p.show[i] - ps[i]));
                    if (was[i] != p.act[i]) arrives &= last[i] > 1.5f;
                }
                px[i] = p.x[i];
                py[i] = p.y[i];
                ps[i] = p.show[i];
                was[i] = p.act[i];
                last[i] = p.age[i];
            }
            if (p.age[Pets.CAT] >= 0) did[p.act[Pets.CAT]] = true;
            if (p.act[Pets.CAT] == Pets.SLEEP && p.age[Pets.CAT] > 0) {
                naps++;
                high |= p.y[Pets.CAT] == Pets.ROOF_Y;
                low |= p.y[Pets.CAT] < -30 && p.y[Pets.CAT] > -40;
            }
            if (p.act[Pets.BLONDE] == Pets.SLEEP && p.age[Pets.BLONDE] >= 0) asleep++;
            if (Math.abs(p.x[Pets.BLACK] - p.x[Pets.BLONDE]) > 45) apart++;
            if (p.sill[0] + p.sill[1] > 0) window++;
            twice = Math.max(twice, Math.min(p.show[Pets.CAT], Math.max(p.sill[0], p.sill[1])));
            sill0 |= p.sill[0] == 1;
            sill1 |= p.sill[1] == 1;
        }
        ok("nobody jumps from place to place: " + fastest, fastest < 62);
        ok("nobody blinks in or out: " + blink, blink < .12f);
        ok("they get there before leaving again", arrives);
        ok("the dogs sleep most of the time: " + asleep + " of " + all, asleep > all * .5f);
        ok("the black dog stays with the blonde one: " + apart + " of " + all, apart < all * .05f);
        ok("one cat only, at the window or outside: " + twice, twice == 0);
        ok("the cat visits both windows", sill0 && sill1);
        ok("the cat washes, stalks, sleeps and sits", did[Pets.WASH] && did[Pets.STALK] && did[Pets.SLEEP] && did[Pets.SIT] && did[Pets.HOME] && did[Pets.WOOL]);
        ok("the cat sleeps on both roofs", high && low);
        ok("the cat sleeps more than half the time: " + naps + " of " + all, naps > all * .5f);
        ok("the cat is seldom at the window: " + window + " of " + all, window < all * .15f);
    }
}
