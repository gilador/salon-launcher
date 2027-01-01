package il.home.salon;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;

/** Checks the drawings in docs/places the way the TV will, and writes the list the TV reads. Run by places.sh. */
final class Publish {
    private Publish() {}

    /** The text of index.json. Throws Wrong, naming the file, when a drawing is not good. */
    static String list(File folder) throws IOException {
        File[] files = folder.listFiles((d, n) -> n.endsWith(Shelf.ENDING));
        if (files == null) throw new IOException("no folder " + folder);
        Arrays.sort(files);
        StringBuilder s = new StringBuilder("{\"places\": [");
        String gap = "\n";
        for (File f : files) {
            String key = f.getName().substring(0, f.getName().length() - Shelf.ENDING.length());
            if (!Sheet.goodKey(key) || Arrays.asList(Tour.KEYS).contains(key)) throw new IOException(f.getName() + ": a name is 2 to 24 small letters and digits, and not one of the app's own places");
            byte[] b = Files.readAllBytes(f.toPath());
            if (b.length > Sheet.LONGEST) throw new IOException(f.getName() + ": longer than 64 KB");
            try {
                Sheet.read(key, new String(b, StandardCharsets.UTF_8)).compile();
            } catch (Sheet.Wrong w) {
                throw new IOException(f.getName() + ", " + w.getMessage());
            }
            s.append(gap).append("  {\"key\": \"").append(key).append("\", \"format\": ").append(Sheet.FORMAT).append(", \"sha256\": \"").append(Shelf.sha(b)).append("\"}");
            gap = ",\n";
        }
        return s.append("\n]}\n").toString();
    }

    public static void main(String[] args) throws IOException {
        File folder = new File(args[0]);
        try {
            String s = list(folder);
            Files.write(new File(folder, Shelf.LIST).toPath(), s.getBytes(StandardCharsets.UTF_8));
            System.out.print(s);
        } catch (IOException e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }
}
