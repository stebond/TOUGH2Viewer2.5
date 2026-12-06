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
     * Returns the path of a program file, to be used wherever a file name was used.
     */
    public static String path(String name) {
        if (APP_DIR == null) {
            return name;
        }
        return new File(APP_DIR, name).getPath();
    }
}
