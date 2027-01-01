package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Random;

final class SheetTest {
    static final File FOLDER = new File("../docs/places");
    static final String NAMES = "name en Rome\ncaption en Rome, Italy\nname he רומא\ncaption he רומא, איטליה\n", FLAG = "flag 100, 200, 17\ncloth it\n";
    private static final StringBuilder drawn = new StringBuilder();
    private static int count;

    private static final Machine.Pen PEN = new Machine.Pen() {
        @Override public void draw(Op op, double[] a, int n) {
            count++;
            for (int i = 0; i < n; i++) if (Double.isNaN(a[i]) || Double.isInfinite(a[i])) throw new IllegalStateException("not a number for " + op);
            if (drawn.length() > 2000) return;
            drawn.append(op.name().toLowerCase(java.util.Locale.ROOT));
            for (int i = 0; i < n; i++) drawn.append(' ').append(a[i] == Math.rint(a[i]) ? "" + (long) a[i] : "" + Math.round(a[i] * 1000) / 1000.0);
            drawn.append(';');
        }
    };

    private SheetTest() {}

    static void run() {
        Sheet s = Sheet.read("rome", NAMES);
        eq("its name", "רומא", s.name("he"));
        eq("in English when it has none of its own", "Rome, Italy", s.caption("fr"));

        eq("sums", "disc 0 7 -6 0.5;", painted("disc 0, 1 + 2 * 3, -(1 + 2) * 2, 1 / 2"));
        eq("never below 0", "move 2 1;", painted("move -1 % 3, 7 % 3"));
        eq("nothing divided by 0", "move 0 0;", painted("move 1 / 0, 5 % 0"));
        eq("a loop", "move 0 0;move 1 2;move 2 4;", painted("for i 3\nmove i, i * 2\nend"));
        eq("one in another", "move 0 0;move 0 1;move 1 0;move 1 1;", painted("for i 2\nfor j 2\nmove i, j\nend\nend"));
        eq("a table", "move 1 2;move 3 -4;", painted("each x, y in 1, 2,\n  3, -4\nmove x, y\nend"));
        eq("if", "move 1 0;move 2 9;", painted("for i 3\nif i == 1\nmove 1, 0\nelse\nif i > 1\nmove 2, 9\nend\nend\nend"));
        eq("names", "move 3 4;", painted("x = 2\nx = x + 1\nmove x, x + 1 // a note"));
        eq("what opens also closes", "push 1 2 0 1 1;close;pop;", painted("push 1, 2, 0, 1, 1\nclose\nend"));
        eq("a colour", "fill " + 0xff102030 + ";", painted("fill #102030"));
        eq("fixed names", "move 8 0;", run(NAMES + FLAG + "A = 4\nB = A * 2\npaint\nmove B, 0\nend"));
        eq("defs, each with names of its own", "move 5 1;move 6 2;move 1 0;", run(NAMES + FLAG
                + "def dot x\ny = x + 4\nmove y, x\nend\ndef pair x\ndot x\ndot x + 1\nend\npaint\nx = 1\npair x\nmove x, 0\nend"));
        ok("a flag of its own", compiled(NAMES + "flag 1, 2, 17, day\ncloth\nrect #ffffff, 0, 0, 60, 40\nend\npaint\nend").cloth != null);

        refused("line 8", "paint\nwalk 1\nend");
        refused("no such name", "paint\nmove z, 1\nend");
        refused("too many numbers", "paint\nmove 1, 2, 3\nend");
        refused("a number is missing", "paint\nmove 1\nend");
        refused("is missing", "paint\nfor i 3\nmove 1, 2");
        refused("already has a meaning", "sin = 3\npaint\nend");
        refused("cannot be changed", "paint\nfor i 3\ni = 0\nend\nend");
        refused("known beforehand", "paint\nx = 3\nfor i x\nend\nend");
        refused("known beforehand", "paint\nfor i lamp\nend\nend");
        refused("5000", "paint\nfor i 1000000\nend\nend");
        refused("too much work", "paint\nfor i 5000\nfor j 5000\nx = i\nend\nend\nend");
        refused("too much work for one frame", "paint\nend\nlive\nfor i 5000\nx = i * 2 + 1\nend\nend");
        refused("too many shapes for one frame", "paint\nend\nlive\nfor i 1000\nrect 0, 1, 1, 1, 1\nend\nend");
        refused("has to come before", "def a x\na x\nend\npaint\na 1\nend");
        refused("cannot move", "paint\nend\nlive\npeak 1, 2, 3, 4, 5, 6, 7, 8, 9\nend");
        refused("belongs in live", "paint\nmove t, 1\nend");
        refused("too many brackets", "paint\nmove " + String.join("", java.util.Collections.nCopies(5000, "(")) + ", 1\nend");
        refused("too much inside", String.join("", java.util.Collections.nCopies(60, "if 1\n")).replaceFirst("^", "paint\n"));
        refused("too long", "def a x\n" + String.join("", java.util.Collections.nCopies(60, "move x, x + 1 * x\n")) + "end\npaint\n"
                + String.join("", java.util.Collections.nCopies(200, "a 1\n")) + "end");
        refused("no such part", "paint\nend\nlive\npart boat, 1, 2\nend");
        refused("nothing to paint", "");
        bare("needs both", "paint\nend");
        bare("needs a flag", NAMES + "paint\nend");

        published();
    }

    private static Sheet.Plan compiled(String text) {
        return Sheet.read("rome", text).compile();
    }

    private static Machine machine() {
        World w = new World();
        w.settle(21);
        Machine m = new Machine();
        m.light = new Light();
        m.light.set(w);
        m.t = 1234.5;
        m.air = m.drift = 700;
        return m;
    }

    private static String run(String text) {
        drawn.setLength(0);
        machine().run(compiled(text).still, PEN);
        return drawn.toString();
    }

    private static String painted(String body) {
        return run(NAMES + FLAG + "paint\n" + body + "\nend");
    }

    private static void refused(String why, String body) {
        bare(why, NAMES + FLAG + body);
    }

    private static void bare(String why, String text) {
        String got = "nothing wrong";
        try {
            compiled(text);
        } catch (Sheet.Wrong w) {
            got = w.getMessage();
        }
        ok("wanted \"" + why + "\", got \"" + got + "\"", got.contains(why));
    }

    /** What is in docs/places is what TVs download. */
    private static void published() {
        try {
            String guide = new String(Files.readAllBytes(new File(FOLDER, "README.md").toPath()), StandardCharsets.UTF_8);
            all(compiled(guide.split("```")[1])); // the example in the guide
            String list = Publish.list(FOLDER);
            eq("the list is up to date (run places.sh)", list, new String(Files.readAllBytes(new File(FOLDER, Shelf.LIST).toPath()), StandardCharsets.UTF_8));
            for (Shelf.Entry e : Shelf.parse(list)) {
                String text = new String(Files.readAllBytes(new File(FOLDER, e.key + Shelf.ENDING).toPath()), StandardCharsets.UTF_8);
                Sheet s = Sheet.read(e.key, text);
                for (String code : Words.CODES) ok(e.key + " has a name in " + code, code.isEmpty() || s.languages().contains(code));
                all(s.compile());
                damaged(text);
            }
        } catch (IOException e) {
            ok(e.getMessage(), false);
        }
    }

    private static void all(Sheet.Plan p) {
        Machine m = machine();
        m.run(p.still, PEN);
        m.run(p.behind, PEN);
        m.run(p.moving, PEN);
        m.run(p.flagAlpha, null);
        if (p.cloth != null) m.run(p.cloth, PEN);
        for (Machine.Block b : p.parts) m.run(b, PEN);
    }

    /** However a file is mangled, it is either refused or drawn: nothing else may come out. */
    private static void damaged(String text) {
        Random dice = new Random(7);
        String odd = "0123456789.,()+-*/%<>=# \nabcxyzend";
        int good = 0, bad = 0;
        String broken = null;
        for (int i = 0; i < 1500 && broken == null; i++) {
            StringBuilder s = new StringBuilder(text);
            for (int j = 1 + dice.nextInt(3); j > 0; j--) {
                int at = dice.nextInt(s.length()), n = dice.nextInt(3) == 0 ? dice.nextInt(200) : 1;
                if (dice.nextBoolean()) s.delete(at, Math.min(s.length(), at + n));
                else s.insert(at, odd.charAt(dice.nextInt(odd.length())));
            }
            try {
                all(Sheet.read("rome", s.toString()).compile());
                good++;
            } catch (Sheet.Wrong w) {
                bad++;
            } catch (RuntimeException | StackOverflowError e) {
                broken = e + " at " + Arrays.toString(Arrays.copyOf(e.getStackTrace(), 3));
            }
        }
        eq("damaged files", null, broken);
        ok("some of each: " + good + ", " + bad, good > 20 && bad > 100);
    }
}
