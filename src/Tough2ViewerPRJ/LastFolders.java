package Tough2ViewerPRJ;

import java.io.File;
import javax.swing.JFileChooser;

/**
 * Remembers the last folder used to open files, separately for every kind of
 * model (BOAST, structured grid, Voronoi, MODFLOW). The folders are saved in the .ini
 * file (lines "LastFolder_KIND=path") and restored at the next start.
 */
final class LastFolders {

    static final String BOAST = "BOAST";
    static final String STRUCTURED = "STRUCTURED";
    static final String VORONOI = "VORONOI";
    static final String MODFLOW = "MODFLOW";

    private LastFolders() {
    }

    /** Folder to start from: the last one used for this kind if it still exists, otherwise null. */
    static File last(String kind) {
        try {
            String s = Tough2Viewer.dataobj.lastFolders.get(kind);
            if (s != null && !s.trim().isEmpty()) {
                File f = new File(s.trim());
                if (f.isDirectory()) {
                    return f;
                }
            }
        } catch (RuntimeException ex) {
            // no data object yet: use the default folder
        }
        return null;
    }

    /** File chooser that starts in the last folder of this kind, or in the given default folder. */
    static JFileChooser chooser(String kind, String defaultFolder) {
        File f = last(kind);
        if (f != null) {
            return new JFileChooser(f);
        }
        return new JFileChooser(defaultFolder);
    }

    static JFileChooser chooser(String kind, File defaultFolder) {
        File f = last(kind);
        return new JFileChooser(f != null ? f : defaultFolder);
    }

    /** Returns the selected file of the chooser and remembers its folder for this kind. */
    static File selected(String kind, JFileChooser fc) {
        File file = fc.getSelectedFile();
        remember(kind, file);
        return file;
    }

    /** Remembers the folder of a file (or the folder itself) and saves it in the .ini file. Never throws. */
    static void remember(String kind, File file) {
        try {
            if (file == null) {
                return;
            }
            File dir = file.isDirectory() ? file : file.getAbsoluteFile().getParentFile();
            if (dir == null) {
                return;
            }
            String path = dir.getPath();
            String old = Tough2Viewer.dataobj.lastFolders.put(kind, path);
            if (!path.equals(old)) {
                Tough2Viewer.dataobj.write_tough2viewer_settings();
            }
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("LastFolders.remember: " + ex);
        }
    }
}
