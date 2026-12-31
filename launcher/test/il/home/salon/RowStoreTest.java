package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

final class RowStoreTest {
    private static final List<String> ALL = Arrays.asList("a", "b", "c", "d", "e", "f", "g");

    private static String shown(RowStore s, Collection<String> installed) {
        ArrayList<String> out = new ArrayList<String>();
        s.visible(installed, out);
        return String.join("", out);
    }

    private static RowStore of(String letters) {
        return new RowStore(String.join("\n", letters.split("")));
    }

    static void run() {
        RowStore s = new RowStore(null);
        ArrayList<String> out = new ArrayList<String>();
        s.visible(Arrays.asList(RowStore.DEFAULT), out);
        eq("default row", Arrays.asList("com.google.android.youtube.tv", "com.netflix.ninja", "com.applicaster.il.ch1", "com.applicaster.iReshet",
                "com.disney.disneyplus", "com.spotify.tv.android"), out);

        s = of("abc");
        ok("add", s.add("d", ALL));
        eq("added last", "abcd", shown(s, ALL));
        ok("add twice", s.add("d", ALL));
        eq("still once", "abcd", shown(s, ALL));
        s.remove("b");
        eq("remove", "acd", shown(s, ALL));
        s.remove("zz");
        eq("remove a stranger", "acd", shown(s, ALL));
        ok("move on", s.move("a", 1, ALL));
        eq("moved on", "cad", shown(s, ALL));
        ok("move back", s.move("a", -1, ALL));
        ok("not past the start", !s.move("a", -1, ALL));
        ok("not past the end", !s.move("d", 1, ALL));
        ok("not a stranger", !s.move("zz", 1, ALL));
        eq("moves kept order", "acd", shown(s, ALL));

        s = of("abcdef");
        ok("full", !s.add("g", ALL));
        eq("full row unchanged", "abcdef", shown(s, ALL));

        List<String> gone = Arrays.asList("a", "c", "d", "e", "f", "g");
        eq("missing app is hidden", "acdef", shown(s, gone));
        eq("and returns to its place", "abcdef", shown(s, ALL));
        ok("move steps over a missing app", s.move("a", 1, gone));
        eq("neighbours swapped", "cadef", shown(s, gone));
        ok("a missing app gives up its place when needed", s.add("g", gone));
        eq("six again", "cadefg", shown(s, ALL));

        s = of("a");
        s.remove("a");
        eq("emptied", "", shown(s, ALL));
        eq("empty is remembered, not reset to the default", "", shown(new RowStore(s.saved()), ALL));
        ok("add to empty", s.add("e", ALL));
        eq("back again", "e", shown(s, ALL));

        s = of("fbd");
        s.move("d", -1, ALL);
        eq("order survives a restart", "fdb", shown(new RowStore(s.saved()), ALL));
        eq("damaged text", "ab", shown(new RowStore("a\n\n a \nb\na\n"), ALL));
        eq("never more than six", "abcdef", shown(of("abcdefg"), ALL));
    }
}
