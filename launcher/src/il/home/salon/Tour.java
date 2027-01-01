package il.home.salon;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

/** The distant places on offer, in the order they come round, which of them were chosen, and how often they change. Words has their names. */
final class Tour {
    static final String[] KEYS = {"alps", "giza", "paris", "fuji", "santorini", "newyork", "norway", "venice", "london", "jerusalem",
            "machu", "taj", "wall", "kilimanjaro", "rio", "sydney", "monument", "halong", "holland"};
    /** Each divides a day, so that places change on round minutes. */
    static final int[] MINUTES = {5, 10, 15, 30, 60, 180};
    static final int DEFAULT_MINUTES = 10;

    private final boolean[] hidden = new boolean[KEYS.length];
    /** Index into MINUTES. */
    int pace;

    /** Text from saved(), or null for every place. Hidden ones are what is saved, so a place added later shows up by itself. */
    Tour(String saved, int minutes) {
        List<String> off = Arrays.asList((saved == null ? "" : saved).split("\n"));
        for (int i = 0; i < KEYS.length; i++) hidden[i] = off.contains(KEYS[i]);
        if (chosen() == 0) Arrays.fill(hidden, false);
        pace = Math.max(0, Arrays.binarySearch(MINUTES, DEFAULT_MINUTES));
        for (int i = 0; i < MINUTES.length; i++) if (MINUTES[i] == minutes) pace = i;
    }

    String saved() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < KEYS.length; i++) if (hidden[i]) s.append(s.length() == 0 ? "" : "\n").append(KEYS[i]);
        return s.toString();
    }

    boolean has(int i) {
        return !hidden[i];
    }

    int chosen() {
        int n = 0;
        for (boolean h : hidden) if (!h) n++;
        return n;
    }

    /** False when it is the last one left, which stays. */
    boolean toggle(int i) {
        if (!hidden[i] && chosen() == 1) return false;
        hidden[i] = !hidden[i];
        return true;
    }

    /** The place to show at a moment of the local clock. */
    int at(long localMs) {
        int left = Rules.place(localMs, MINUTES[pace] * 60000L, chosen());
        for (int i = 0; ; i++) if (!hidden[i] && left-- == 0) return i;
    }

    /** For the settings: how many are chosen, and how often they change. Words has their names. */
    String summary() {
        return chosen() == KEYS.length ? Words.now.all : String.format(Locale.ROOT, Words.now.some, chosen(), KEYS.length);
    }

    String every() {
        return String.format(Locale.ROOT, Words.now.every, Words.now.paces[pace]);
    }
}
