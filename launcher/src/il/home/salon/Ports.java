package il.home.salon;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Names the TV's HDMI inputs. */
final class Ports {
    private static final Pattern PLAIN = Pattern.compile("(?i)\\s*HDMI[\\s-]*(\\d?)\\s*(?:\\(?(e?ARC)\\)?)?\\s*"), LAST = Pattern.compile("(\\d{1,8})\\D*$");

    static final class Port {
        String id, name, note;
        private int order;
    }

    private Ports() {}

    /** The TV's own numbers when every label has one, otherwise 1, 2, 3 by hardware order. A label that says more is kept as a note. */
    static List<Port> list(String[] ids, String[] labels) {
        ArrayList<Port> l = new ArrayList<Port>();
        HashSet<Integer> numbers = new HashSet<Integer>();
        for (int i = 0; i < ids.length; i++) {
            int n = number(PLAIN, labels[i]);
            if (n > 0) numbers.add(n);
        }
        boolean own = numbers.size() == ids.length;
        for (int i = 0; i < ids.length; i++) {
            Port p = new Port();
            p.id = ids[i];
            p.note = note(labels[i]);
            p.order = own ? number(PLAIN, labels[i]) : number(LAST, ids[i]);
            l.add(p);
        }
        Collections.sort(l, new Comparator<Port>() {
            @Override public int compare(Port a, Port b) {
                return a.order != b.order ? Integer.compare(a.order, b.order) : a.id.compareTo(b.id);
            }
        });
        for (int i = 0; i < l.size(); i++) l.get(i).name = "HDMI " + (own ? l.get(i).order : i + 1);
        return l;
    }

    private static String note(String label) {
        if (label == null) return "";
        Matcher m = PLAIN.matcher(label);
        return !m.matches() ? label.trim() : m.group(2) == null ? "" : m.group(2);
    }

    private static int number(Pattern p, String s) {
        if (s == null) return -1;
        Matcher m = p.matcher(s);
        boolean found = p == PLAIN ? m.matches() : m.find();
        return found && !m.group(1).isEmpty() ? Integer.parseInt(m.group(1)) : -1;
    }
}
