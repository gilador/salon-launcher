package il.home.salon;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * A place that comes as a drawing file rather than as part of the app. docs/places/README.md describes the format.
 *
 * read() takes only the names. compile() makes the drawing ready for Machine and refuses a file that is wrong in any way,
 * or that would take too long to draw. Every loop has a fixed length, so how long that is can be counted without drawing.
 */
final class Sheet {
    /** Goes up when a file can say something that older versions of the app would not understand. */
    static final int FORMAT = 1;
    static final int LONGEST = 64 * 1024;
    /** Flags the app can already draw, as Cloths counts them. */
    static final String[] COUNTRIES = {"ch", "eg", "fr", "jp", "gr", "us", "no", "it", "gb", "il", "pe", "in", "cn", "tz", "br", "au", "vn", "nl"};
    private static final int CODE = 60000, DEPTH = 40;
    /** The most steps and shapes for a still picture, and for one frame of what moves. */
    private static final double STILL_STEPS = 3e6, STILL_SHAPES = 40000, MOVING_STEPS = 40000, MOVING_SHAPES = 900;

    static final class Wrong extends RuntimeException {
        private static final long serialVersionUID = 1;

        Wrong(int line, String what) {
            super("line " + line + ": " + what);
        }
    }

    /** All that is needed to draw it. */
    static final class Plan {
        double flagX, flagY, flagH;
        /** A country from Cloths, or null when the file draws its own. */
        String country;
        Machine.Block cloth, flagAlpha, still, behind = Machine.Block.EMPTY, moving = Machine.Block.EMPTY;
        float[][] boxes;
        Machine.Block[] parts;
    }

    final String key, text;
    private final Map<String, String> names = new HashMap<String, String>(), captions = new HashMap<String, String>();

    private Sheet(String key, String text) {
        this.key = key;
        this.text = text;
    }

    static boolean goodKey(Object key) {
        return key instanceof String && ((String) key).matches("[a-z][a-z0-9]{1,23}");
    }

    /** Its names only, which is quick. Throws Wrong without an English one. */
    static Sheet read(String key, String text) {
        Sheet s = new Sheet(key, text);
        int from = 0;
        for (int line = 1; from < text.length(); line++) {
            int to = text.indexOf('\n', from);
            if (to < 0) to = text.length();
            boolean name = text.startsWith("name ", from);
            if (name || text.startsWith("caption ", from)) {
                String said = text.substring(from, to);
                int note = said.indexOf("//");
                String[] w = (note < 0 ? said : said.substring(0, note)).trim().split("\\s+", 3);
                if (w.length < 3 || w[2].length() > 60) throw new Wrong(line, "wanted a language and then up to 60 letters");
                if ((name ? s.names : s.captions).put(w[1], w[2]) != null) throw new Wrong(line, "said twice: " + w[0] + " " + w[1]);
            }
            from = to + 1;
        }
        if (!s.names.containsKey("en") || !s.captions.containsKey("en")) throw new Wrong(1, "needs both \"name en\" and \"caption en\"");
        return s;
    }

    private static String in(Map<String, String> m, String language) {
        String s = m.get(language);
        return s == null ? m.get("en") : s;
    }

    String name(String language) {
        return in(names, language);
    }

    String caption(String language) {
        return in(captions, language);
    }

    Set<String> languages() {
        HashSet<String> both = new HashSet<String>(names.keySet());
        both.retainAll(captions.keySet());
        return both;
    }

    Plan compile() {
        return new Compiler(text).plan();
    }

    // ---- the compiler

    private static final class Def {
        int line, number;
        String[] takes;
        int from, to;
    }

    private static final class Compiler {
        private final List<String> lines = new ArrayList<String>();
        private final List<Integer> numbers = new ArrayList<Integer>();
        private final Map<String, Double> fixed = new HashMap<String, Double>();
        private final Map<String, Def> defs = new HashMap<String, Def>();
        private final List<String> partNames = new ArrayList<String>();
        private final Machine pocket = new Machine();
        /** Which statement is being read. */
        private int at;

        // the block being made
        private int[] code = new int[256];
        private int size;
        private final ArrayList<Double> data = new ArrayList<Double>();
        private int vars, depth, where, total;
        private double times, steps, shapes;
        private boolean moves;
        /** True once a sum has used something that is not known beforehand. */
        private boolean loose;
        private Map<String, Integer> names = new HashMap<String, Integer>();
        private Set<String> counters = new HashSet<String>();
        private int allowed;

        // the statement being read
        private String s;
        private int p, nested;

        /** Takes the comments out, and joins a line that ends with a comma to the next one. */
        Compiler(String text) {
            StringBuilder b = new StringBuilder();
            int number = 0, first = 0;
            for (String line : text.split("\n", -1)) {
                number++;
                int note = line.indexOf("//");
                line = (note < 0 ? line : line.substring(0, note)).trim();
                if (line.isEmpty()) continue;
                if (b.length() == 0) first = number;
                b.append(line);
                if (line.endsWith(",")) continue;
                lines.add(b.toString());
                numbers.add(first);
                b.setLength(0);
            }
            if (b.length() > 0) {
                lines.add(b.toString());
                numbers.add(first);
            }
        }

        private Wrong wrong(String what) {
            return new Wrong(numbers.isEmpty() ? 1 : numbers.get(Math.min(at, numbers.size() - 1)), what);
        }

        // ---- the file

        Plan plan() {
            Plan plan = new Plan();
            List<float[]> boxes = new ArrayList<float[]>();
            List<Machine.Block> parts = new ArrayList<Machine.Block>();
            double area = 0;
            boolean flag = false, behind = false, live = false;
            fixed.put("pi", Math.PI);
            fixed.put("tau", Math.PI * 2);
            for (at = 0; at < lines.size(); at++) {
                open(lines.get(at));
                String w = word();
                if (w == null) throw wrong("not understood");
                if (w.equals("name") || w.equals("caption")) continue;
                if (take('=')) {
                    fix(w, number());
                    finish();
                } else if (w.equals("flag")) {
                    if (flag) throw wrong("a second flag");
                    flag = true;
                    plan.flagX = number();
                    comma();
                    plan.flagY = number();
                    comma();
                    plan.flagH = number();
                    if (!(plan.flagH >= 4 && plan.flagH <= 60)) throw wrong("a flag is 4 to 60 high");
                    begin(Op.MOVING);
                    if (take(',')) sum();
                    else push(Machine.CONST, constant(1));
                    plan.flagAlpha = ready();
                    finish();
                } else if (w.equals("cloth")) {
                    if (plan.cloth != null || plan.country != null) throw wrong("a second cloth");
                    if (rest()) plan.cloth = block(Op.STILL);
                    else if (!Arrays.asList(COUNTRIES).contains(plan.country = word())) throw wrong("no such country; draw the cloth instead");
                    else finish();
                } else if (w.equals("def")) {
                    define();
                } else if (w.equals("part")) {
                    String name = word();
                    if (name == null || partNames.contains(name)) throw wrong("a part needs a name of its own");
                    float[] box = new float[4];
                    for (int i = 0; i < 4; i++) {
                        if (i > 0) comma();
                        box[i] = (float) number();
                    }
                    float wide = box[2] - box[0], high = box[3] - box[1];
                    if (!(wide > 0 && high > 0 && wide <= 320 && high <= 200)) throw wrong("a part is up to 320 by 200: left, top, right, bottom");
                    area += wide * high;
                    if (area > 50000) throw wrong("the parts together are too big");
                    finish();
                    partNames.add(name);
                    boxes.add(box);
                    parts.add(block(Op.STILL));
                } else if (w.equals("paint") && plan.still == null) {
                    plan.still = block(Op.STILL);
                } else if (w.equals("behind") && !behind) {
                    behind = true;
                    plan.behind = block(Op.MOVING);
                } else if (w.equals("live") && !live) {
                    live = true;
                    plan.moving = block(Op.MOVING);
                } else {
                    throw wrong("not understood here: " + w);
                }
            }
            at = lines.size() - 1;
            if (plan.still == null) throw wrong("nothing to paint");
            if (!flag || plan.cloth == null && plan.country == null) throw wrong("needs a flag and its cloth");
            plan.boxes = boxes.toArray(new float[0][]);
            plan.parts = parts.toArray(new Machine.Block[0]);
            return plan;
        }

        private void fix(String name, double v) {
            if (taken(name) || fixed.containsKey(name)) throw wrong("already has a meaning: " + name);
            fixed.put(name, v);
        }

        private static boolean taken(String name) {
            return Arrays.asList(Machine.GIVEN).contains(name) || Arrays.asList(Machine.FUNCTIONS).contains(name) || Op.of(name) != null
                    || name.equals("for") || name.equals("each") || name.equals("if") || name.equals("else") || name.equals("end") || name.equals("in");
        }

        private void define() {
            Def d = new Def();
            String name = word();
            if (name == null || taken(name) || defs.containsKey(name)) throw wrong("a def needs a name of its own");
            d.line = at;
            d.number = defs.size();
            d.takes = names();
            finish();
            d.from = at + 1;
            skip();
            d.to = at;
            defs.put(name, d);
        }

        /** Names with commas between them, up to the end of the line or "in". */
        private String[] names() {
            ArrayList<String> l = new ArrayList<String>();
            while (!rest()) {
                if (!l.isEmpty()) comma();
                String n = word();
                if (n == null || taken(n) || fixed.containsKey(n) || l.contains(n)) throw wrong("wanted a new name");
                l.add(n);
                space();
                if (s.startsWith("in ", p)) break;
            }
            return l.toArray(new String[0]);
        }

        /** From the line that opens something to its "end". */
        private void skip() {
            for (int open = 1; open > 0; ) {
                if (++at >= lines.size()) throw wrong("an \"end\" is missing");
                String w = lines.get(at).split("[^a-z]", 2)[0];
                Op o = Op.of(w);
                if (w.equals("end")) open--;
                else if (w.equals("for") || w.equals("each") || w.equals("if") || o != null && o.opens()) open++;
            }
        }

        // ---- a block

        private void begin(int where) {
            size = vars = depth = 0;
            data.clear();
            times = 1;
            steps = shapes = 0;
            this.where = where;
            moves = where == Op.MOVING;
            names = new HashMap<String, Integer>();
            counters = new HashSet<String>();
            allowed = defs.size();
        }

        private Machine.Block ready() {
            emit(Machine.HALT);
            double[] d = new double[data.size()];
            for (int i = 0; i < d.length; i++) d[i] = data.get(i);
            return new Machine.Block(Arrays.copyOf(code, size), d);
        }

        private Machine.Block block(int where) {
            finish();
            begin(where);
            at++;
            body(0);
            return ready();
        }

        /** Statements up to an "end", which at is left on. True when it stopped at an "else" instead. */
        private boolean body(int deep) {
            if (deep > DEPTH) throw wrong("too much inside one another");
            for (; at < lines.size(); at++) {
                open(lines.get(at));
                String w = word();
                if (w == null) throw wrong("not understood");
                if (w.equals("end")) {
                    finish();
                    return false;
                }
                if (w.equals("else")) {
                    finish();
                    return true;
                }
                statement(w, deep);
            }
            at = lines.size() - 1;
            throw wrong("an \"end\" is missing");
        }

        private void inner(int deep) {
            at++;
            if (body(deep + 1)) throw wrong("an \"else\" without its \"if\"");
        }

        private void statement(String w, int deep) {
            if (take('=')) {
                if (taken(w) || fixed.containsKey(w) || counters.contains(w)) throw wrong("cannot be changed: " + w);
                sum();
                finish();
                drop(Machine.STORE, variable(w));
            } else if (w.equals("if")) {
                sum();
                finish();
                drop(Machine.UNLESS, 0);
                int no = size - 1;
                at++;
                if (body(deep + 1)) {
                    emit(Machine.JUMP, 0);
                    int out = size - 1;
                    code[no] = size;
                    inner(deep);
                    code[out] = size;
                } else {
                    code[no] = size;
                }
            } else if (w.equals("for")) {
                String name = word();
                if (name == null || taken(name) || fixed.containsKey(name) || counters.contains(name)) throw wrong("wanted a new name to count with");
                double n = number();
                finish();
                loop(name, null, n, deep);
            } else if (w.equals("each")) {
                String[] name = names();
                if (name.length == 0 || !"in".equals(word())) throw wrong("wanted: each x, y in 1, 2, 3, 4");
                int from = data.size(), n = 0;
                do {
                    data.add(number());
                    n++;
                } while (take(','));
                finish();
                if (n % name.length != 0) throw wrong(n + " numbers do not fill " + name.length + " names");
                for (String k : name) if (counters.contains(k)) throw wrong("already counting with " + k);
                loop(null, name, n / name.length, deep, from);
            } else if (defs.containsKey(w)) {
                call(defs.get(w), w, deep);
            } else {
                Op o = Op.of(w);
                if (o == null) throw wrong("not understood: " + w);
                draw(o);
                if (!o.opens()) return;
                inner(deep);
                emit(Machine.DRAW, Op.POP.ordinal(), 0);
            }
        }

        private void loop(String counter, String[] row, double n, int deep, int... from) {
            if (!(n >= 0 && n <= 5000)) throw wrong("a loop runs 0 to 5000 times");
            n = Math.floor(n);
            int slot = fresh();
            push(Machine.CONST, constant(0));
            drop(Machine.STORE, slot);
            double outside = times;
            times *= n + 1;
            int top = size;
            push(Machine.LOAD, slot);
            push(Machine.CONST, constant(n));
            operate(Machine.LESS);
            drop(Machine.UNLESS, 0);
            int out = size - 1;
            Integer was = null;
            if (counter != null) {
                was = names.put(counter, slot);
                counters.add(counter);
            } else {
                for (int j = 0; j < row.length; j++) {
                    push(Machine.LOAD, slot);
                    push(Machine.CONST, constant(row.length));
                    operate(Machine.MUL);
                    emit(Machine.TABLE, from[0] + j);
                    drop(Machine.STORE, variable(row[j]));
                }
            }
            inner(deep);
            emit(Machine.COUNT, slot);
            emit(Machine.JUMP, top);
            code[out] = size;
            times = outside;
            if (counter != null) {
                counters.remove(counter);
                if (was == null) names.remove(counter);
                else names.put(counter, was);
            }
        }

        /** Writes the def's lines out in place, with variables of their own. Only earlier defs can be used, so it always ends. */
        private void call(Def d, String name, int deep) {
            if (d.number >= allowed) throw wrong(name + " has to come before what uses it");
            Map<String, Integer> inside = new HashMap<String, Integer>();
            for (int i = 0; i < d.takes.length; i++) {
                if (i > 0) comma();
                sum();
                int slot = fresh();
                drop(Machine.STORE, slot);
                inside.put(d.takes[i], slot);
            }
            finish();
            Map<String, Integer> names = this.names;
            Set<String> counters = this.counters;
            int at = this.at, allowed = this.allowed;
            this.names = inside;
            this.counters = new HashSet<String>();
            this.allowed = d.number;
            this.at = d.from;
            if (body(deep + 1)) throw wrong("an \"else\" without its \"if\"");
            this.names = names;
            this.counters = counters;
            this.allowed = allowed;
            this.at = at;
        }

        private void draw(Op o) {
            if ((o.where & where) == 0) throw wrong(o.name().toLowerCase(java.util.Locale.ROOT) + (moves ? " cannot move: paint it, or make it a part" : " belongs in live or behind"));
            int n = 0;
            if (o == Op.PART) {
                int i = partNames.indexOf(word());
                if (i < 0) throw wrong("no such part");
                push(Machine.CONST, constant(i));
                n++;
            }
            while (!rest()) {
                if (n++ > 0) comma();
                if (n > o.most) throw wrong("too many numbers");
                sum();
            }
            boolean pairs = o == Op.SEG && n % 2 != 0 || o == Op.POLY && n % 2 != 1;
            if (n < o.least || pairs || o == Op.PART && n > 3 && n < 7 || o == Op.PEAK && n > 9 && n < 13 || o == Op.GROUND && n == 5) throw wrong("a number is missing");
            emit(Machine.DRAW, o.ordinal(), n);
            depth -= n;
            shapes += times * o.weight;
            if (shapes > (moves ? MOVING_SHAPES : STILL_SHAPES)) throw wrong("too many shapes" + (moves ? " for one frame" : ""));
        }

        // ---- code

        private void emit(int... c) {
            total += c.length;
            if (total > CODE) throw wrong("the drawing is too long");
            if (size + c.length > code.length) code = Arrays.copyOf(code, code.length * 2);
            for (int k : c) code[size++] = k;
            steps += times;
            if (steps > (moves ? MOVING_STEPS : STILL_STEPS)) throw wrong("too much work" + (moves ? " for one frame" : ""));
        }

        private void push(int op, int arg) {
            emit(op, arg);
            if (++depth > Machine.STACK - 6) throw wrong("too much in one line");
        }

        private void drop(int op, int arg) {
            emit(op, arg);
            depth--;
        }

        private void operate(int op) {
            emit(op);
            depth--;
        }

        private int constant(double v) {
            int i = data.size() > 400 ? -1 : data.indexOf(v);
            if (i >= 0) return i;
            data.add(v);
            return data.size() - 1;
        }

        private int fresh() {
            if (vars == Machine.VARS) throw wrong("too many names in one block");
            return vars++;
        }

        private int variable(String name) {
            Integer i = names.get(name);
            if (i == null) names.put(name, i = fresh());
            return i;
        }

        // ---- a line

        private void open(String line) {
            s = line;
            p = nested = 0;
        }

        private void space() {
            while (p < s.length() && s.charAt(p) <= ' ') p++;
        }

        private boolean rest() {
            space();
            return p == s.length();
        }

        private void finish() {
            if (!rest()) throw wrong("not understood: " + s.substring(p));
        }

        private boolean take(char c) {
            space();
            if (p == s.length() || s.charAt(p) != c) return false;
            if (c == '=' && p + 1 < s.length() && s.charAt(p + 1) == '=') return false;
            p++;
            return true;
        }

        private void comma() {
            if (!take(',')) throw wrong("wanted a comma");
        }

        private static boolean letter(char c) {
            return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z' || c == '_';
        }

        private static boolean digit(char c) {
            return c >= '0' && c <= '9';
        }

        private String word() {
            space();
            int from = p;
            while (p < s.length() && (letter(s.charAt(p)) || p > from && digit(s.charAt(p)))) p++;
            return p == from ? null : s.substring(from, p);
        }

        /** A sum that can be worked out now, without touching the block being made. */
        private double number() {
            int size = this.size, depth = this.depth, where = this.where, data = this.data.size();
            double steps = this.steps, times = this.times;
            boolean loose = this.loose;
            this.loose = false;
            this.times = 1;
            sum();
            boolean known = !this.loose;
            this.loose = loose;
            int n = this.size - size;
            int[] c = new int[n + 1]; // HALT is 0
            System.arraycopy(code, size, c, 0, n);
            double[] d = new double[this.data.size()];
            for (int i = 0; i < d.length; i++) d[i] = this.data.get(i);
            while (this.data.size() > data) this.data.remove(this.data.size() - 1);
            this.size = size;
            this.depth = depth;
            this.where = where;
            this.steps = steps;
            this.times = times;
            if (!known) throw wrong("this number has to be known beforehand");
            double v = pocket.run(new Machine.Block(c, d), null);
            if (Double.isNaN(v) || Double.isInfinite(v)) throw wrong("not a number");
            return v;
        }

        private void sum() {
            if (++nested > DEPTH) throw wrong("too many brackets");
            terms();
            space();
            int op = -1;
            if (s.startsWith("<=", p)) op = Machine.LESSEQ;
            else if (s.startsWith(">=", p)) op = Machine.MOREEQ;
            else if (s.startsWith("==", p)) op = Machine.EQ;
            else if (s.startsWith("!=", p)) op = Machine.NE;
            if (op >= 0) p += 2;
            else if (take('<')) op = Machine.LESS;
            else if (take('>')) op = Machine.MORE;
            if (op >= 0) {
                terms();
                operate(op);
            }
            nested--;
        }

        private void terms() {
            factors();
            while (true) {
                int op = take('+') ? Machine.ADD : take('-') ? Machine.SUB : -1;
                if (op < 0) return;
                factors();
                operate(op);
            }
        }

        private void factors() {
            one();
            while (true) {
                int op = take('*') ? Machine.MUL : take('/') ? Machine.DIV : take('%') ? Machine.MOD : -1;
                if (op < 0) return;
                one();
                operate(op);
            }
        }

        private void one() {
            if (take('-')) {
                if (++nested > DEPTH) throw wrong("too many brackets");
                one();
                nested--;
                emit(Machine.NEG);
            } else if (take('(')) {
                sum();
                if (!take(')')) throw wrong("a bracket is missing");
            } else if (take('#')) {
                if (p + 6 > s.length() || !s.substring(p, p + 6).matches("[0-9a-fA-F]{6}")) throw wrong("a colour is # and six digits");
                push(Machine.CONST, constant(0xff000000 | Integer.parseInt(s.substring(p, p + 6), 16)));
                p += 6;
            } else if (!rest() && (digit(s.charAt(p)) || s.charAt(p) == '.')) {
                int from = p;
                while (p < s.length() && (digit(s.charAt(p)) || s.charAt(p) == '.')) p++;
                try {
                    push(Machine.CONST, constant(Double.parseDouble(s.substring(from, p))));
                } catch (NumberFormatException e) {
                    throw wrong("not a number: " + s.substring(from, p));
                }
            } else {
                String w = word();
                if (w == null) throw wrong("a number is missing");
                named(w);
            }
        }

        private void named(String w) {
            if (take('(')) {
                int f = Arrays.asList(Machine.FUNCTIONS).indexOf(w), n = 0;
                if (f < 0) throw wrong("no such function: " + w);
                do {
                    sum();
                    n++;
                } while (take(','));
                if (!take(')')) throw wrong("a bracket is missing");
                if (w.equals("lit") && n == 3) f = Arrays.asList(Machine.FUNCTIONS).indexOf("litup");
                if (n != Machine.TAKES[f]) throw wrong(w + " takes " + Machine.TAKES[f]);
                if (w.startsWith("lit") || w.equals("glass") || w.equals("bend") || w.equals("cross")) loose = true;
                if (w.equals("cross") && !moves) throw wrong("cross belongs in live or behind");
                emit(Machine.CALL, f);
                depth -= n - 1;
                return;
            }
            Integer v = names.get(w);
            if (v != null) {
                loose = true;
                push(Machine.LOAD, v);
                return;
            }
            Double k = fixed.get(w);
            if (k != null) {
                push(Machine.CONST, constant(k));
                return;
            }
            int g = Arrays.asList(Machine.GIVEN).indexOf(w);
            if (g < 0) throw wrong("no such name: " + w);
            if (g >= Machine.STILL_GIVEN && !moves) throw wrong(w + " belongs in live or behind");
            loose = true;
            push(Machine.GET, g);
        }
    }
}
