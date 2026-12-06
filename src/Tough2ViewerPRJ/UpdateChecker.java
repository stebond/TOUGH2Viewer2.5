package Tough2ViewerPRJ;

import java.awt.Component;
import java.awt.Desktop;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Checks at startup whether a newer version has been published on GitHub.
 * <p>
 * The latest GitHub release carries a small file (buildnumber.dat) with the build
 * number of the published version. The check runs in a background thread, never
 * blocks the program and stays silent unless a newer version exists.
 * <p>
 * It is skipped when the program runs from compiled classes (IDE) and can be
 * disabled with the JVM option -Dtough2viewer.noupdatecheck=true
 */
public final class UpdateChecker {

    private static final String BUILD_NUMBER_URL
            = "https://github.com/stebond/TOUGH2Viewer2.5/releases/latest/download/buildnumber.dat";
    private static final String RELEASES_URL
            = "https://github.com/stebond/TOUGH2Viewer2.5/releases/latest";
    private static final String KEY = "Application.buildnumber=";
    private static final int TIMEOUT_MS = 5000;

    private UpdateChecker() {
    }

    /**
     * Starts the check in a background thread.
     */
    public static void checkInBackground(final Component parent) {
        if (Boolean.getBoolean("tough2viewer.noupdatecheck") || !AppFiles.isPackaged()) {
            return;
        }
        Thread thread = new Thread(new Runnable() {
            @Override
            public void run() {
                check(parent);
            }
        }, "update-check");
        thread.setDaemon(true);
        thread.start();
    }

    private static void check(final Component parent) {
        try {
            int local = Tough2Viewer.dataobj.T2V_version_build;
            if (local <= 0) {
                return; // unknown local build number
            }
            int remote = readRemoteBuild(BUILD_NUMBER_URL);
            if (remote > local) {
                SwingUtilities.invokeLater(new Runnable() {
                    @Override
                    public void run() {
                        showUpdateDialog(parent);
                    }
                });
            }
        } catch (Exception e) {
            // No connection, no published release, or unexpected content: stay silent
        }
    }

    private static void showUpdateDialog(Component parent) {
        Object[] options = {"Download", "Later"};
        int choice = JOptionPane.showOptionDialog(parent,
                "A newer version of TOUGH2Viewer has been published.\n"
                + "Do you want to open the download page?",
                "Update available", JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);
        if (choice == 0) {
            try {
                Desktop.getDesktop().browse(new URI(RELEASES_URL));
            } catch (Exception e) {
                JOptionPane.showMessageDialog(parent, "Please open " + RELEASES_URL);
            }
        }
    }

    /**
     * Reads the build number published at the given address.
     */
    static int readRemoteBuild(String address) throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(address).openConnection();
        connection.setConnectTimeout(TIMEOUT_MS);
        connection.setReadTimeout(TIMEOUT_MS);
        connection.setInstanceFollowRedirects(true);
        try (InputStream in = connection.getInputStream()) {
            return parseBuildNumber(in);
        } finally {
            connection.disconnect();
        }
    }

    static int parseBuildNumber(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            int index = line.indexOf(KEY);
            if (index >= 0) {
                return (int) Double.parseDouble(line.substring(index + KEY.length()).trim());
            }
        }
        throw new IOException("Build number not found");
    }
}
