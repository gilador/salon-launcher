package il.home.salon;

/** What a forecast means here: the scene's weather, the word for it, and who is outside. */
final class Rules {
    enum Family {SWINGS, COATS, INSIDE}

    /** Its place in Words, after World's four. */
    private static final int SNOW = 4;
    static final long HOUR = 3600000L, DAY = 24 * HOUR;
    /** The lamps go out at 21:00 and the television comes on; the house sleeps from 23:00 until 5:18. */
    static final float TV = 21, BED = 23, WAKE = 5.3f;

    private Rules() {}

    static int condition(int wmo, float windKmh) {
        if (windKmh > 50 || wmo == 82 || wmo >= 95 && wmo <= 99) return World.STORM;
        if (wmo == 0 || wmo == 1) return World.CLEAR;
        if (wmo >= 51 && wmo <= 67 || wmo == 80 || wmo == 81 || snow(wmo)) return World.RAIN;
        return World.CLOUDY;
    }

    private static boolean snow(int wmo) {
        return wmo >= 71 && wmo <= 77 || wmo == 85 || wmo == 86;
    }

    static String label(int wmo, int condition) {
        return condition != World.STORM && snow(wmo) ? Words.now.weather[SNOW] : Words.now.weather[condition];
    }

    /** Dry and 15 degrees or more, as the number on screen says. An unknown temperature is not mild. */
    static boolean mild(int condition, float temp) {
        return dry(condition) && Math.round(temp) >= 15;
    }

    private static boolean dry(int condition) {
        return condition == World.CLEAR || condition == World.CLOUDY;
    }

    static Family family(int condition, float temp, float hour, float rise, float set) {
        if (hour < 8 || hour < rise || hour >= set || !dry(condition) || Float.isNaN(temp)) return Family.INSIDE;
        return mild(condition, temp) ? Family.SWINGS : Math.round(temp) >= 8 ? Family.COATS : Family.INSIDE;
    }

    /** A reading from the future means the clock was changed, so its age is unknown. */
    static boolean fresh(long fetchedMs, long nowMs) {
        return nowMs >= fetchedMs && nowMs - fetchedMs < 3 * HOUR;
    }

    static boolean due(long fetchedMs, long nowMs) {
        return nowMs < fetchedMs || nowMs - fetchedMs >= HOUR / 2;
    }

    /** Once a day, and after the clock was set back. */
    static boolean newPlacesDue(long lookedMs, long nowMs) {
        return nowMs < lookedMs || nowMs - lookedMs >= DAY;
    }

    /** A new distant place at every interval of the local clock. When a day is a whole number of rounds, each day starts one further on. */
    static int place(long localMs, long every, int count) {
        long turn = Math.floorDiv(localMs, every);
        if (24 * HOUR / every % count == 0) turn += Math.floorDiv(localMs, 24 * HOUR);
        return (int) Math.floorMod(turn, (long) count);
    }

    /** The view replaces the screensaver, but not for ever: long after the last key, the TV may do as it likes. */
    static boolean keepAwake(long sinceKeyMs) {
        return sinceKeyMs < 4 * HOUR;
    }

    /** The first failures are usually Wi-Fi still waking up, so those are tried again at the next minute. */
    static long retryAfter(int failures) {
        return failures < 4 ? 0 : 5 * 60000L;
    }
}
