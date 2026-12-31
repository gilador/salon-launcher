package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;

final class GuardTest {
    static void run() {
        Guard g = new Guard();
        g.load(7);
        ok("starts well", !g.tripped());
        for (int i = 1; i <= 3; i++) {
            g.shown();
            g.crashed();
            g.load(7);
            eq("after crash " + i, i >= 3, g.tripped());
        }
        eq("a crash is counted once", 3, g.failures);
        g.load(7);
        ok("stays tripped", g.tripped());
        g.retry();
        ok("retry", !g.tripped());

        for (int i = 0; i < 3; i++) {
            g.shown();
            g.load(7);
        }
        ok("ending with no goodbye counts", g.tripped());
        g.load(8);
        ok("a new version gets a new chance", !g.tripped());

        g.crashed();
        g.crashed();
        g.shown();
        g.hidden(19999);
        eq("a short visit proves nothing", 2, g.failures);
        g.shown();
        g.hidden(20000);
        eq("a working visit clears", 0, g.failures);
        g.crashed();
        g.shown();
        g.steady();
        eq("steady clears", 0, g.failures);
        g.load(8);
        eq("one power cut", 1, g.failures);
    }
}
