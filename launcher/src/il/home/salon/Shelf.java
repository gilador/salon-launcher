package il.home.salon;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The downloaded drawings, kept in a folder of the app's own so that they are there without a network too. */
final class Shelf {
    static final String LIST = "index.json", ENDING = ".place";
    private static final int MOST = 60;

    /** Where new drawings come from: the web, or a test. */
    interface Source {
        String read(String name, int longest) throws IOException;
    }

    /** One line of the published list. */
    static final class Entry {
        final String key, sha;
        final int format;

        Entry(String key, String sha, int format) {
            this.key = key;
            this.sha = sha;
            this.format = format;
        }
    }

    /** What a visit to the source brought. */
    static final class News {
        final List<Sheet> sheets = new ArrayList<Sheet>();
        /** Drawings that did not match the list or could not be used; the list may have been newer than the file. */
        int refused;
    }

    private final File folder;

    Shelf(File folder) {
        this.folder = folder;
    }

    /** The published list, without lines this version cannot use. Null when it is not a list at all. */
    static List<Entry> parse(String json) {
        Object all = Json.parse(json), places = all instanceof Map ? ((Map<?, ?>) all).get("places") : null;
        if (!(places instanceof List)) return null;
        ArrayList<Entry> l = new ArrayList<Entry>();
        Set<String> seen = new HashSet<String>();
        for (Object o : (List<?>) places) {
            if (!(o instanceof Map) || l.size() == MOST) continue;
            Map<?, ?> m = (Map<?, ?>) o;
            Object key = m.get("key"), sha = m.get("sha256"), format = m.get("format");
            if (!Sheet.goodKey(key) || !(sha instanceof String) || !((String) sha).matches("[0-9a-f]{64}") || !(format instanceof Double)) continue;
            if (java.util.Arrays.asList(Tour.KEYS).contains(key) || !seen.add((String) key)) continue;
            l.add(new Entry((String) key, (String) sha, ((Double) format).intValue()));
        }
        return l;
    }

    static String sha(byte[] b) {
        try {
            StringBuilder s = new StringBuilder();
            for (byte x : MessageDigest.getInstance("SHA-256").digest(b)) s.append(Character.forDigit(x >> 4 & 15, 16)).append(Character.forDigit(x & 15, 16));
            return s.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // every Android has it
        }
    }

    /** What was kept, in order. Files that are missing or damaged are left out, and will be downloaded again. */
    List<Sheet> load() {
        ArrayList<Sheet> l = new ArrayList<Sheet>();
        for (Entry e : kept()) {
            try {
                byte[] b = bytes(file(e.key));
                if (sha(b).equals(e.sha)) l.add(Sheet.read(e.key, new String(b, "UTF-8")));
            } catch (IOException | RuntimeException x) {
                continue; // as good as missing
            }
        }
        return l;
    }

    private List<Entry> kept() {
        try {
            List<Entry> l = parse(new String(bytes(new File(folder, LIST)), "UTF-8"));
            if (l != null) return l;
        } catch (IOException e) {
            // nothing kept yet
        }
        return new ArrayList<Entry>();
    }

    private boolean has(Entry e) {
        try {
            return sha(bytes(file(e.key))).equals(e.sha);
        } catch (IOException x) {
            return false;
        }
    }

    /** Brings the folder up to date. Throws when the source cannot be read; what came until then is kept for the next try. */
    synchronized News visit(Source source) throws IOException {
        List<Entry> wanted = parse(source.read(LIST, Sheet.LONGEST));
        if (wanted == null) throw new IOException("the list of places is not usable");
        if (!folder.isDirectory() && !folder.mkdirs()) throw new IOException("no folder for places");
        Map<String, Entry> had = new LinkedHashMap<String, Entry>(), keep = new LinkedHashMap<String, Entry>();
        for (Entry e : kept()) had.put(e.key, e);
        News news = new News();
        for (Entry e : wanted) {
            Entry old = had.get(e.key);
            boolean mine = old != null && old.sha.equals(e.sha);
            if (mine && has(e)) {
                keep.put(e.key, e);
                continue;
            }
            Sheet sheet = e.format == Sheet.FORMAT ? fetch(source, e) : null;
            if (sheet != null) {
                news.sheets.add(sheet);
                keep.put(e.key, e);
            } else {
                if (e.format == Sheet.FORMAT) news.refused++;
                if (old != null && has(old)) keep.put(e.key, old); // the older drawing is better than none
            }
        }
        StringBuilder s = new StringBuilder("{\"places\":[");
        for (Entry e : keep.values()) s.append(s.charAt(s.length() - 1) == '[' ? "" : ",").append("{\"key\":\"").append(e.key).append("\",\"format\":").append(e.format).append(",\"sha256\":\"").append(e.sha).append("\"}");
        write(new File(folder, LIST), s.append("]}").toString().getBytes("UTF-8"));
        File[] files = folder.listFiles();
        if (files != null) {
            for (File f : files) {
                String n = f.getName();
                if (!n.equals(LIST) && !(n.endsWith(ENDING) && keep.containsKey(n.substring(0, n.length() - ENDING.length())))) f.delete();
            }
        }
        return news;
    }

    /** Null when it is not what the list promised, or not a good drawing. */
    private Sheet fetch(Source source, Entry e) throws IOException {
        String text = source.read(e.key + ENDING, Sheet.LONGEST);
        byte[] b = text.getBytes("UTF-8");
        if (!sha(b).equals(e.sha)) return null;
        Sheet sheet;
        try {
            sheet = Sheet.read(e.key, text);
            sheet.compile();
        } catch (Sheet.Wrong w) {
            return null;
        }
        write(file(e.key), b);
        return sheet;
    }

    private File file(String key) {
        return new File(folder, key + ENDING);
    }

    /** All or nothing, also when the TV is unplugged halfway. */
    private static void write(File f, byte[] b) throws IOException {
        File fresh = new File(f.getPath() + ".new");
        try (FileOutputStream out = new FileOutputStream(fresh)) {
            out.write(b);
            out.getFD().sync();
        }
        if (!fresh.renameTo(f)) throw new IOException("could not keep " + f.getName());
    }

    private static byte[] bytes(File f) throws IOException {
        try (InputStream in = new FileInputStream(f)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] part = new byte[4096];
            for (int n; (n = in.read(part)) >= 0; ) {
                out.write(part, 0, n);
                if (out.size() > Sheet.LONGEST) throw new IOException("too long");
            }
            return out.toByteArray();
        }
    }
}
