package Tough2ViewerPRJ;

import java.io.File;

/**
 * Resolves the program's own files (license, splash image, ini files, color maps...)
 * relative to the application folder instead of the current working directory.
 * <p>
 * When the program runs from a jar (packaged application), the folder that contains
 * the jar is used. When it runs from compiled classes (IDE), the current working
 * directory is used, as before.
 */
public final class AppFiles {

    private static final File APP_DIR = findAppDir();

    private AppFiles() {
    }

    private static File findAppDir() {
        try {
            File source = new File(AppFiles.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            if (source.isFile()) {
                return source.getParentFile();
            }
        } catch (Exception e) {
            // Fall back to the working directory
        }
        return null;
    }

    /**
     * True when the program runs from a jar (packaged application), false when it
     * runs from compiled classes (IDE).
     */
    public static boolean isPackaged() {
        return APP_DIR != null;
    }

    /**
     * Folder where the program may write its own files when the application folder
     * cannot be used (Linux and macOS): a "TOUGH2Viewer" folder in the user's home.
     */
    private static File dataDir() {
        File dir = new File(System.getProperty("user.home"), "TOUGH2Viewer");
        if (!dir.isDirectory() && !dir.mkdirs()) {
            return new File(System.getProperty("java.io.tmpdir"));
        }
        return dir;
    }

    /**
     * Returns the path of a program file (license, splash, ini files...), to be used
     * wherever a file name was used. Files shipped with the application are read from
     * the application folder; files that the program creates and updates (ini files,
     * log) go to the user's folder on Linux and macOS, where the application folder
     * (for example an app bundle) should not be modified.
     */
    public static String path(String name) {
        if (APP_DIR == null) {
            return name;
        }
        File f = new File(APP_DIR, name);
        if (OsUtil.isWindows() || f.exists()) {
            return f.getPath();
        }
        return new File(dataDir(), name).getPath();
    }

    /**
     * Returns the path of a working or output file that was written with a bare file
     * name (relative to the current directory). On Windows and in the IDE the name is
     * left unchanged; on Linux and macOS a packaged application may have an unusable
     * current directory (for example "/" for a macOS app), so the user's folder is used.
     */
    public static String work(String name) {
        if (APP_DIR == null || OsUtil.isWindows()) {
            return name;
        }
        return new File(dataDir(), name).getPath();
    }
}
