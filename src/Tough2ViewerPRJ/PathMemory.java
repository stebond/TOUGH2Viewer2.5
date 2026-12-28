package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.util.Map;
import java.util.TreeMap;

/**
 * The last folders and files that the windows of the program have used, all in one file (paths.ini), each one with
 * a keyword that tells which window or which kind of file it is for, for example:
 *
 *   well_path.points_file = C:\data\well_path.txt
 *   boast.input_file = C:\models\boast\MODEL.SIM
 *
 * Use one keyword for every different use, "window.what" (lower case, no spaces). A window that asks for a path
 * that nobody has saved gets null and opens the chooser in its default folder.
 */
public final class PathMemory {

    private static final String FILE_NAME = "paths.ini";
    private static final Map<String, String> VALUES = new TreeMap<String, String>();
    private static boolean loaded = false;

    private PathMemory() {
    }

    /** The path saved for the keyword, or null if there is none. */
    public static synchronized String get(String keyword) {
        load();
        return VALUES.get(clean(keyword));
    }

    /** Saves the path for the keyword (a null or empty path removes it) and writes the file. */
    public static synchronized void put(String keyword, String path) {
        load();
        String k = clean(keyword);
        if (path == null || path.trim().isEmpty()) {
            VALUES.remove(k);
        } else {
            VALUES.put(k, path.trim());
        }
        save();
    }

    /**
     * Directory and file for a file chooser: {directory, file}; the file is null if the saved path is a folder or does
     * not exist any more, both null if there is nothing usable.
     */
    public static synchronized File[] forChooser(String keyword) {
        String p = get(keyword);
        if (p == null) return new File[]{null, null};
        File f = new File(p);
        File dir = f.isDirectory() ? f : f.getAbsoluteFile().getParentFile();
        if (dir == null || !dir.isDirectory()) return new File[]{null, null};
        return new File[]{dir, f.isFile() ? f : null};
    }

    private static String clean(String keyword) {
        return keyword == null ? "" : keyword.trim().toLowerCase();
    }

    private static File file() {
        return new File(AppFiles.path(FILE_NAME));
    }

    private static void load() {
        if (loaded) return;
        loaded = true;
        File f = file();
        if (!f.isFile()) return;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            try {
                String line;
                while ((line = br.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) continue;
                    int eq = line.indexOf('=');
                    if (eq <= 0) continue;
                    String v = line.substring(eq + 1).trim();
                    if (!v.isEmpty()) VALUES.put(clean(line.substring(0, eq)), v);
                }
            } finally {
                br.close();
            }
        } catch (IOException e) {
            Tough2Viewer.toLogFile("Unable to read " + FILE_NAME + ": " + e.getMessage());
        }
    }

    private static void save() {
        try {
            Writer w = new OutputStreamWriter(new FileOutputStream(file(), false), "UTF-8");
            try {
                w.write("# Last paths used by the windows of the program: keyword = path\n");
                for (Map.Entry<String, String> e : VALUES.entrySet()) {
                    w.write(e.getKey() + " = " + e.getValue() + "\n");
                }
            } finally {
                w.close();
            }
        } catch (IOException e) {
            Tough2Viewer.toLogFile("Unable to write " + FILE_NAME + ": " + e.getMessage());
        }
    }
}
