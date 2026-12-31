package il.home.salon;

/**
 * Decides when the ordinary home screen has failed too often to be tried again. Counts, not times: the
 * TV's clock can be wrong after a power cut. No Android here, so all of it is tested.
 */
final class Guard {
    static final int LIMIT = 3;
    /** On screen this long, the home screen counts as working. */
    static final long STEADY = 2 * 60000L, WORKED = 20000L;

    /** Failures since it last worked. */
    int failures;
    /** On screen now. Still true at the next start when the process ended with no goodbye: a native crash, a freeze, a power cut. */
    boolean open;
    /** When this version was installed. A new version gets a new chance. */
    long version;

    /** The app is being created. */
    void load(long installed) {
        if (installed != version) {
            version = installed;
            failures = 0;
        } else if (open) {
            failures++;
        }
        open = false;
    }

    boolean tripped() {
        return failures >= LIMIT;
    }

    void shown() {
        open = true;
    }

    void hidden(long shownFor) {
        open = false;
        if (shownFor >= WORKED) failures = 0;
    }

    void steady() {
        failures = 0;
    }

    void crashed() {
        failures++;
        open = false; // already counted
    }

    void retry() {
        failures = 0;
        open = false;
    }
}
