package Tough2ViewerPRJ;

import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;

/**
 * Small helpers that hide the differences between Windows, Linux and macOS
 * (script files, executable names, opening a text editor).
 */
public final class OsUtil {

    private static final String OS = System.getProperty("os.name", "").toLowerCase();

    private OsUtil() {
    }

    public static boolean isWindows() {
        return OS.contains("win");
    }

    public static boolean isMac() {
        return OS.contains("mac");
    }

    /** "T2V_RUN" -> "T2V_RUN.bat" on Windows, "T2V_RUN.sh" elsewhere. */
    public static String scriptName(String baseName) {
        return baseName + (isWindows() ? ".bat" : ".sh");
    }

    /** "voro2mesh" -> "voro2mesh.exe" on Windows, "voro2mesh" elsewhere. */
    public static String executableName(String baseName) {
        return isWindows() ? baseName + ".exe" : baseName;
    }

    /**
     * Returns the full path of the executable if it exists in the given folder,
     * otherwise just its (platform specific) name so that it is searched in the PATH.
     */
    public static String resolveExecutable(String folder, String baseName) {
        String name = executableName(baseName);
        if (folder != null) {
            File f = new File(folder, name);
            if (f.isFile()) {
                if (!f.canExecute()) {
                    f.setExecutable(true, false);
                }
                return f.getAbsolutePath();
            }
        }
        return name;
    }

    /** Writes a one-command batch file (Windows) or shell script (Linux/macOS). */
    public static void writeScript(File script, String command) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(script, false);
                PrintStream ps = new PrintStream(fos)) {
            if (!isWindows()) {
                ps.print("#!/bin/sh\n");
                ps.print(command + "\n");
            } else {
                ps.println(command);
            }
        }
        if (!isWindows()) {
            script.setExecutable(true, false);
        }
    }

    /** Builds the process that runs a script written by {@link #writeScript}. */
    public static ProcessBuilder scriptProcess(File script) {
        if (isWindows()) {
            return new ProcessBuilder(script.getName(), "", "");
        }
        return new ProcessBuilder("/bin/sh", script.getAbsolutePath());
    }

    /** Opens a text file with the default editor of the operating system. */
    public static void openInTextEditor(File file) throws IOException {
        if (Desktop.isDesktopSupported()) {
            Desktop d = Desktop.getDesktop();
            if (d.isSupported(Desktop.Action.EDIT)) {
                d.edit(file);
                return;
            }
            if (d.isSupported(Desktop.Action.OPEN)) {
                d.open(file);
                return;
            }
        }
        if (isWindows()) {
            new ProcessBuilder("notepad.exe", file.getAbsolutePath()).start();
        } else if (isMac()) {
            new ProcessBuilder("open", "-t", file.getAbsolutePath()).start();
        } else {
            new ProcessBuilder("xdg-open", file.getAbsolutePath()).start();
        }
    }
}
