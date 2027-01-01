package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** Leaves Hebrew on, for the tests that follow. */
final class WordsTest {
    private WordsTest() {}

    static void run() {
        int[] sizes = {Ui.MENU, Ui.SETTINGS_LINES, 3, 5, Tour.MINUTES.length, Cities.AT.length, Tour.KEYS.length, Tour.KEYS.length, 5, 8, 5};
        for (String code : Words.CODES) {
            if (code.isEmpty()) continue;
            String[][] t = Words.table(code);
            for (int i = 0; i < sizes.length; i++) {
                eq(code + " line " + i, sizes[i], t[i].length);
                for (String s : t[i]) ok(code + " has no blanks: " + s, !s.isEmpty() && s.equals(s.trim()));
            }
            for (String s : t[7]) ok(code + " names the country: " + s, s.contains(", ") || s.contains("، "));
            Words.use(code, tv());
            Tour some = new Tour("alps", 60);
            ok(code + " counts", some.summary().contains("18") && some.summary().contains("19") && some.every().endsWith(t[4][4]));
            eq(code + " languages", Words.CODES.length, Words.now.languages().length);
        }
        eq("the TV's language", "fr", spoken("", "fr-CA"));
        eq("its own way of writing dates", "CA", Words.now.locale.getCountry());
        eq("the old name of Hebrew", "he", spoken("", "iw-IL"));
        ok("Hebrew starts at the right", Words.now.rtl);
        eq("the first one that is known", "es", spoken("", "ja-JP", "es-MX", "fr-FR"));
        ok("Spanish starts at the left", !Words.now.rtl);
        eq("none is known", "en", spoken("", "ja-JP"));
        eq("the one chosen", "de", spoken("de", "fr-FR", "iw-IL"));
        eq("with the TV's region for it", "GB", region("en", "iw-IL", "en-GB"));
        eq("a choice that is gone", "fr", spoken("xx", "fr-FR"));
        ok("no change", !Words.use("xx", tv("fr-FR")));
        ok("a change", Words.use("he", tv("fr-FR")));
    }

    private static String spoken(String chosen, String... tv) {
        Words.use(chosen, tv(tv));
        return Words.now.language;
    }

    private static String region(String chosen, String... tv) {
        Words.use(chosen, tv(tv));
        return Words.now.locale.getCountry();
    }

    private static List<Locale> tv(String... tags) {
        ArrayList<Locale> l = new ArrayList<Locale>();
        for (String t : Arrays.asList(tags)) l.add(new Locale(t.substring(0, 2), t.substring(3)));
        return l;
    }
}
