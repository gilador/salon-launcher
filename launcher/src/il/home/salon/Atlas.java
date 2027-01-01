package il.home.salon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * All the distant places by number: the ones in the app, then the downloaded ones. Used from the main thread.
 * A number keeps its place for as long as the app runs, so a picture on screen never turns into another.
 */
final class Atlas {
    private static final List<Sheet> sheets = new ArrayList<Sheet>();
    private static String[] names = {};
    private static Words namedIn;

    private Atlas() {}

    static int count() {
        return Tour.KEYS.length + sheets.size();
    }

    static String key(int i) {
        return i < Tour.KEYS.length ? Tour.KEYS[i] : sheets.get(i - Tour.KEYS.length).key;
    }

    /** Or -1. */
    static int find(String key) {
        for (int i = 0; i < count(); i++) if (key(i).equals(key)) return i;
        return -1;
    }

    /** Null for a place in the app. */
    static Sheet sheet(int i) {
        return i < Tour.KEYS.length ? null : sheets.get(i - Tour.KEYS.length);
    }

    /** New places join at the end; a newer drawing replaces the old one the next time it comes round. */
    static void add(List<Sheet> more) {
        for (Sheet s : more) {
            int i = find(s.key);
            if (i < 0) sheets.add(s);
            else if (i >= Tour.KEYS.length) sheets.set(i - Tour.KEYS.length, s);
        }
        namedIn = null;
    }

    /** For the tests. */
    static void clear() {
        sheets.clear();
        namedIn = null;
    }

    /** In the language spoken now. */
    static String[] names() {
        if (namedIn != Words.now) {
            namedIn = Words.now;
            names = Arrays.copyOf(Words.now.places, count());
            for (int i = Tour.KEYS.length; i < names.length; i++) names[i] = sheet(i).name(Words.now.language);
        }
        return names;
    }

    /** Place and country. */
    static String caption(int i) {
        return i < Tour.KEYS.length ? Words.now.captions[i] : sheet(i).caption(Words.now.language);
    }
}
