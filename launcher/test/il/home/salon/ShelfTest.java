package il.home.salon;

import static il.home.salon.All.eq;
import static il.home.salon.All.ok;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class ShelfTest {
    /** Stands in for the web; a file that is null cannot be read. */
    private static final class Shop implements Shelf.Source {
        final Map<String, String> files = new HashMap<String, String>();
        final List<String> read = new ArrayList<String>(), lines = new ArrayList<String>();

        void put(String key, String text, int format) {
            files.put(key + ".place", text);
            line(key, Shelf.sha(text.getBytes(StandardCharsets.UTF_8)), format);
        }

        void line(String key, String sha, int format) {
            for (int i = lines.size() - 1; i >= 0; i--) if (lines.get(i).contains("\"" + key + "\"")) lines.remove(i);
            lines.add("{\"key\":\"" + key + "\",\"format\":" + format + ",\"sha256\":\"" + sha + "\"}");
            files.put("index.json", "{\"places\":[" + String.join(",", lines) + "]}");
        }

        @Override public String read(String name, int longest) throws IOException {
            read.add(name);
            if (files.get(name) == null) throw new IOException("no network");
            return files.get(name);
        }

        String took() {
            String s = String.join(" ", read);
            read.clear();
            return s;
        }
    }

    private ShelfTest() {}

    private static String place(String name) {
        return "name en " + name + "\ncaption en " + name + ", Italy\n" + SheetTest.FLAG + "paint\nend\n";
    }

    private static String keys(List<Sheet> l) {
        StringBuilder s = new StringBuilder();
        for (Sheet x : l) s.append(x.name("en")).append(' ');
        return s.toString().trim();
    }

    static void run() {
        try {
            File folder = Files.createTempDirectory("shelf").toFile();
            visits(new File(folder, "places"));
        } catch (IOException e) {
            ok("stopped by " + e, false);
        }
        atlas();
        ok("the first look", Rules.newPlacesDue(0, 1798800000000L));
        ok("not twice a day", !Rules.newPlacesDue(1798800000000L, 1798800000000L + 23 * Rules.HOUR));
        ok("the next day", Rules.newPlacesDue(1798800000000L, 1798800000000L + 24 * Rules.HOUR));
        ok("after the clock went back", Rules.newPlacesDue(1798800000000L, 1798700000000L));
    }

    private static void visits(File folder) throws IOException {
        Shop shop = new Shop();
        Shelf shelf = new Shelf(folder);
        eq("empty at first", "", keys(shelf.load()));

        shop.put("rome", place("Rome"), 1);
        shop.put("pisa", place("Pisa"), 1);
        eq("both come", "Rome Pisa", keys(shelf.visit(shop).sheets));
        eq("after the list", "index.json rome.place pisa.place", shop.took());
        eq("and stay, in order", "Rome Pisa", keys(new Shelf(folder).load()));
        eq("nothing new", "", keys(shelf.visit(shop).sheets));
        eq("so only the list is read", "index.json", shop.took());

        shop.put("rome", place("Roma"), 1);
        eq("a better drawing", "Roma", keys(shelf.visit(shop).sheets));
        shop.took();

        shop.files.put("rome.place", place("Rome") + "\n");
        shop.line("rome", "0" + String.join("", java.util.Collections.nCopies(63, "1")), 1);
        Shelf.News n = shelf.visit(shop);
        eq("not what the list says", "0 1", n.sheets.size() + " " + n.refused);
        eq("the old one stays", "Roma Pisa", sorted(shelf));
        shop.put("rome", "name en X\ncaption en X\npaint\nnonsense\nend", 1);
        eq("nor one that cannot be drawn", 1, shelf.visit(shop).refused);
        eq("the old one stays", "Roma Pisa", sorted(shelf));
        shop.took();
        shop.put("rome", "from the future", 2);
        eq("one for a newer app is not even read", "0 index.json", shelf.visit(shop).refused + " " + shop.took());
        eq("the old one stays", "Roma Pisa", sorted(shelf));

        String list = shop.files.get("index.json");
        for (String bad : new String[] {null, "", "<html>", "[]", "{\"places\":3}"}) {
            shop.files.put("index.json", bad);
            boolean thrown = false;
            try {
                shelf.visit(shop);
            } catch (IOException e) {
                thrown = true;
            }
            ok("no list: " + bad, thrown);
        }
        eq("changes nothing", "Roma Pisa", sorted(shelf));
        shop.files.put("index.json", list);

        Files.write(new File(folder, "pisa.place").toPath(), "half".getBytes(StandardCharsets.UTF_8));
        eq("a damaged file is left out", "Roma", keys(shelf.load()));
        eq("and comes again", "Pisa", keys(shelf.visit(shop).sheets));

        shop.lines.clear();
        shop.put("lucca", place("Lucca"), 1);
        shelf.visit(shop);
        eq("one that was taken off the list goes", "Lucca", keys(shelf.load()));
        eq("with its file", 2, folder.list().length);

        String sha = String.join("", java.util.Collections.nCopies(64, "a"));
        shop.lines.clear();
        for (String k : new String[] {"../x", "UPPER", "", "paris", "a", "ok", "ok"}) shop.lines.add("{\"key\":\"" + k + "\",\"format\":1,\"sha256\":\"" + sha + "\"}");
        eq("only good names, once, and none of the app's own", 1, Shelf.parse("{\"places\":[" + String.join(",", shop.lines) + ",7,{}]}").size());
    }

    private static String sorted(Shelf shelf) {
        List<Sheet> l = shelf.load();
        l.sort((a, b) -> b.key.compareTo(a.key));
        return keys(l);
    }

    private static void atlas() {
        int n = Tour.KEYS.length;
        Tour t = new Tour("rome\nalps", 10);
        eq("one hidden that is not here", n - 1, t.chosen());
        Atlas.add(java.util.Arrays.asList(Sheet.read("rome", SheetTest.NAMES), Sheet.read("pisa", place("Pisa"))));
        eq("two more", n + 2, Atlas.count());
        ok("still hidden when it comes", !t.has(n) && t.has(n + 1));
        ok("chosen again", t.toggle(n) && t.has(n));
        eq("in the settings", "רומא", Ui.choices(Ui.PLACES)[n]);
        eq("under the row", "Pisa, Italy", Atlas.caption(n + 1));
        boolean seen = false;
        for (int i = 0; i < 200; i++) seen |= t.at(i * 600000L) == n + 1;
        ok("comes round", seen);
        Atlas.add(java.util.Arrays.asList(Sheet.read("pisa", place("PISA"))));
        eq("a newer drawing keeps its number", "PISA", Atlas.names()[n + 1]);
        eq("and adds none", n + 2, Atlas.names().length);
        Atlas.clear();
    }
}
