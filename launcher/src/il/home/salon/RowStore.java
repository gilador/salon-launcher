package il.home.salon;

import java.util.ArrayList;
import java.util.Collection;

/** The home row: an ordered list of packages, at most six. One that is not installed keeps its place, unseen. */
final class RowStore {
    static final int MAX = 6;
    static final String[] DEFAULT = {"com.google.android.youtube.tv", "com.netflix.ninja", "com.applicaster.il.ch1",
            "com.applicaster.iReshet", "com.disney.disneyplus", "com.spotify.tv.android"};

    private final ArrayList<String> all = new ArrayList<String>();

    /** Text from saved(), or null for the default row. Empty text is a row the user emptied. */
    RowStore(String saved) {
        for (String p : saved == null ? DEFAULT : saved.split("\n")) {
            p = p.trim();
            if (!p.isEmpty() && !all.contains(p) && all.size() < MAX) all.add(p);
        }
    }

    String saved() {
        return String.join("\n", all);
    }

    boolean has(String pkg) {
        return all.contains(pkg);
    }

    /** Fills out with the packages to show, in order, and returns it. */
    ArrayList<String> visible(Collection<String> installed, ArrayList<String> out) {
        out.clear();
        for (String p : all) if (installed.contains(p)) out.add(p);
        return out;
    }

    /** False when the row is full. */
    boolean add(String pkg, Collection<String> installed) {
        if (all.contains(pkg)) return true;
        if (all.size() >= MAX) {
            int missing = all.size() - 1;
            while (missing >= 0 && installed.contains(all.get(missing))) missing--;
            if (missing < 0) return false;
            all.remove(missing);
        }
        all.add(pkg);
        return true;
    }

    void remove(String pkg) {
        all.remove(pkg);
    }

    /** Swaps with the next (1) or previous (-1) app on screen. False at the end of the row. */
    boolean move(String pkg, int d, Collection<String> installed) {
        int from = all.indexOf(pkg);
        if (from < 0) return false;
        int to = from + d;
        while (to >= 0 && to < all.size() && !installed.contains(all.get(to))) to += d;
        if (to < 0 || to >= all.size()) return false;
        all.set(from, all.get(to));
        all.set(to, pkg);
        return true;
    }
}
