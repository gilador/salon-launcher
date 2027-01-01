package il.home.salon;

import java.util.Arrays;
import java.util.List;

/** The distant places on offer, in the order they come round, which of them were chosen, and how often they change. */
final class Tour {
    static final String[] KEYS = {"alps", "giza", "paris", "fuji", "santorini", "newyork", "norway", "venice", "london", "jerusalem",
            "machu", "taj", "wall", "kilimanjaro", "rio", "sydney", "monument", "halong", "holland"};
    static final String[] NAMES = {"האלפים", "הפירמידות", "פריז", "הר פוג'י", "סנטוריני", "ניו יורק", "נורווגיה", "ונציה", "לונדון", "ירושלים",
            "מאצ'ו פיצ'ו", "טאג' מהאל", "החומה בסין", "קילימנג'רו", "ריו", "סידני", "מוניומנט ואלי", "הא לונג", "הולנד"};
    /** What the small line on the home screen says. */
    static final String[] CAPTIONS = {"האלפים, שווייץ", "הפירמידות בגיזה, מצרים", "פריז, צרפת", "הר פוג'י, יפן", "סנטוריני, יוון", "ניו יורק, ארצות הברית",
            "הפיורדים, נורווגיה", "ונציה, איטליה", "לונדון, בריטניה", "ירושלים, ישראל", "מאצ'ו פיצ'ו, פרו", "טאג' מהאל, הודו", "החומה הגדולה, סין",
            "קילימנג'רו, טנזניה", "ריו דה ז'ניירו, ברזיל", "סידני, אוסטרליה", "מוניומנט ואלי, ארצות הברית", "מפרץ הא לונג, וייטנאם", "טחנות הרוח, הולנד"};
    /** Each divides a day, so that places change on round minutes. */
    static final int[] MINUTES = {5, 10, 15, 30, 60, 180};
    static final String[] PACES = {"5 דקות", "10 דקות", "15 דקות", "חצי שעה", "שעה", "3 שעות"};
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

    /** For the settings: how many are chosen, and how often they change. */
    String summary() {
        return chosen() == KEYS.length ? "כולם" : chosen() + " מתוך " + KEYS.length;
    }

    String every() {
        return "כל " + PACES[pace];
    }
}
