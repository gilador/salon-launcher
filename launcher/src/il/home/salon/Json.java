package il.home.salon;

import java.util.ArrayList;
import java.util.HashMap;

/** A small strict JSON reader: Map, List, String, Double, Boolean or null. Android's own cannot run in our plain-Java tests. */
final class Json {
    private static final int DEEPEST = 32;
    private final String s;
    private int i;

    private Json(String s) {
        this.s = s;
    }

    /** Null for anything that is not one complete JSON value. */
    static Object parse(String text) {
        if (text == null) return null;
        Json j = new Json(text);
        try {
            Object v = j.value(0);
            j.space();
            return j.i == text.length() ? v : null;
        } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
            return null;
        }
    }

    private void space() {
        while (i < s.length() && " \t\r\n".indexOf(s.charAt(i)) >= 0) i++;
    }

    private boolean take(char c) {
        space();
        if (s.charAt(i) != c) return false;
        i++;
        return true;
    }

    private void need(char c) {
        if (!take(c)) throw new IllegalArgumentException("expected " + c + " at " + i);
    }

    private Object value(int depth) {
        if (depth > DEEPEST) throw new IllegalArgumentException("too deep");
        space();
        switch (s.charAt(i)) {
            case '{': {
                HashMap<String, Object> m = new HashMap<String, Object>();
                i++;
                if (take('}')) return m;
                do {
                    space();
                    String key = string();
                    need(':');
                    m.put(key, value(depth + 1));
                } while (take(','));
                need('}');
                return m;
            }
            case '[': {
                ArrayList<Object> l = new ArrayList<Object>();
                i++;
                if (take(']')) return l;
                do l.add(value(depth + 1)); while (take(','));
                need(']');
                return l;
            }
            case '"': return string();
            case 't': return word("true", Boolean.TRUE);
            case 'f': return word("false", Boolean.FALSE);
            case 'n': return word("null", null);
            default: {
                int from = i;
                while (i < s.length() && "+-.eE0123456789".indexOf(s.charAt(i)) >= 0) i++;
                return Double.valueOf(s.substring(from, i)); // refuses an empty or broken number
            }
        }
    }

    private Object word(String w, Object v) {
        if (!s.startsWith(w, i)) throw new IllegalArgumentException("unknown word at " + i);
        i += w.length();
        return v;
    }

    private String string() {
        if (s.charAt(i) != '"') throw new IllegalArgumentException("expected text at " + i);
        i++;
        StringBuilder b = new StringBuilder();
        while (true) {
            char c = s.charAt(i++);
            if (c == '"') return b.toString();
            if (c != '\\') {
                b.append(c);
                continue;
            }
            c = s.charAt(i++);
            int k = "nrtbf".indexOf(c);
            if (k >= 0) {
                b.append("\n\r\t\b\f".charAt(k));
            } else if (c == 'u') {
                b.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                i += 4;
            } else {
                b.append(c);
            }
        }
    }
}
