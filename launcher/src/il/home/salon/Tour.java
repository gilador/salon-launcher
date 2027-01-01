package il.home.salon;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;

/** The distant places on offer, in the order they come round and before the downloaded ones in Atlas, which of them were chosen, and how often they change. Words has their names. */
final class Tour {
    static final String[] KEYS = {"alps", "giza", "paris", "fuji", "santorini", "newyork", "norway", "venice", "london", "jerusalem",
            "machu", "taj", "wall", "kilimanjaro", "rio", "sydney", "monument", "halong", "holland"};
    /** Each divides a day, so that places change on round minutes. */
    static final int[] MINUTES = {5, 10, 15, 30, 60, 180};
    static final int DEFAULT_MINUTES = 10;

    /** Their keys, also of places that are not here now but may come back. */
    private final Set<String> hidden = new TreeSet<String>();
    /** Index into MINUTES. */
    int pace;

    /** Text from saved(), or null for every place. Hidden ones are what is saved, so a place added later shows up by itself. */
    Tour(String saved, int minutes) {
        for (String key : (saved == null ? "" : saved).split("\n")) if (!key.isEmpty()) hidden.add(key);
        if (chosen() == 0) hidden.clear();
        pace = Math.max(0, Arrays.binarySearch(MINUTES, DEFAULT_MINUTES));
        for (int i = 0; i < MINUTES.length; i++) if (MINUTES[i] == minutes) pace = i;
    }

    String saved() {
        StringBuilder s = new StringBuilder();
        for (String key : hidden) s.append(s.length() == 0 ? "" : "\n").append(key);
        return s.toString();
    }

    boolean has(int i) {
        return !hidden.contains(Atlas.key(i));
    }

    int chosen() {
        int n = 0;
        for (int i = 0; i < Atlas.count(); i++) if (has(i)) n++;
        return n;
    }

    /** False when it is the last one left, which stays. */
    boolean toggle(int i) {
        if (!has(i)) hidden.remove(Atlas.key(i));
        else if (chosen() == 1) return false;
        else hidden.add(Atlas.key(i));
        return true;
    }

    /** The place to show at a moment of the local clock. */
    int at(long localMs) {
        int left = Rules.place(localMs, MINUTES[pace] * 60000L, chosen());
        for (int i = 0; ; i++) if (has(i) && left-- == 0) return i;
    }

    /** For the settings: how many are chosen, and how often they change. Words has their names. */
    String summary() {
        return chosen() == Atlas.count() ? Words.now.all : String.format(Locale.ROOT, Words.now.some, chosen(), Atlas.count());
    }

    String every() {
        return String.format(Locale.ROOT, Words.now.every, Words.now.paces[pace]);
    }
}
