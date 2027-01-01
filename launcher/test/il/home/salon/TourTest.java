package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;

import java.util.HashSet;
import java.util.Set;

final class TourTest {
    private static final long MINUTE = 60000L, NOON = (20818L * 24 + 12) * 60 * MINUTE;

    private TourTest() {}

    static void run() {
        int n = Tour.KEYS.length;
        eq("a name for each", n, Tour.NAMES.length);
        eq("a caption for each", n, Tour.CAPTIONS.length);
        eq("no place twice", n, new HashSet<String>(java.util.Arrays.asList(Tour.KEYS)).size());
        eq("a name for each pace", Tour.MINUTES.length, Tour.PACES.length);
        for (int m : Tour.MINUTES) eq(m + " minutes divide a day", 0, 24 * 60 % m);

        Tour t = new Tour(null, Tour.DEFAULT_MINUTES);
        eq("all at first", n, t.chosen());
        eq("ten minutes at first", 10, Tour.MINUTES[t.pace]);
        eq("an unknown pace is the default", 10, Tour.MINUTES[new Tour(null, 7).pace]);
        eq("one place for ten minutes", t.at(NOON), t.at(NOON + 10 * MINUTE - 1));
        ok("then another", t.at(NOON) != t.at(NOON + 10 * MINUTE));
        eq("every one comes round", n, seen(t, 10).size());

        for (int i = 0; i < n; i++) if (i != 2 && i != 5) ok("hide", t.toggle(i));
        eq("two left", "[2, 5]", seen(t, 10).toString());
        ok("hide", t.toggle(2));
        ok("the last one stays", !t.toggle(5) && t.has(5));
        eq("and is always there", "[5]", seen(t, 10).toString());

        Tour again = new Tour(t.saved(), 60);
        eq("kept after a restart", "[5]", seen(again, 60).toString());
        eq("with its pace", 60, Tour.MINUTES[again.pace]);
        eq("a place that is gone is ignored", n, new Tour("atlantis", 10).chosen());
        eq("none at all means all", n, new Tour(String.join("\n", Tour.KEYS), 10).chosen());
    }

    private static Set<Integer> seen(Tour t, int minutes) {
        Set<Integer> s = new java.util.TreeSet<Integer>();
        for (int i = 0; i < 50; i++) s.add(t.at(NOON + i * minutes * MINUTE));
        return s;
    }
}
