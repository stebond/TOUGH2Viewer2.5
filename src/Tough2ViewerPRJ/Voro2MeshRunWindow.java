package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Window that runs voro2mesh in a folder where in.dat and voro.par are already written, shows its messages while it
 * runs, and at the end offers to load the grid (as the VORO2MESH window does).
 */
public final class Voro2MeshRunWindow extends JDialog {

    /** Output files of voro2mesh that are made again at every run. */
    private static final String[] RESULTS = {"MESH", "MESH.csv", "INCON", "GENER", "tough2viewer.dat", "voronoi2.vtu", "Voronoi3_0.vtu",
        "statistic.log", "log.log", "voro2mesh.log", "in.CVT.dat", "in.CVT_Lloyd_weighted.dat", "in.conforming.dat", "conforming_report.txt",
        "WallsList_as_read.dat", "in.CVT.SAVE"};

    private final File dir;
    private final JTextArea log = new JTextArea(24, 100);
    private final JButton btStop = new JButton("Stop");
    private final JButton btClose = new JButton("Close");
    private final JProgressBar bar = new JProgressBar();
    private final JLabel lbTime = new JLabel("Starting...");
    private volatile Process process;
    private long t0;
    private Timer clock;
    private int lastIter = -1;
    private int[] wellRocks;

    /** Opens the window and starts voro2mesh in dir. */
    public static void run(Component parent, File dir) {
        run(parent, dir, null);
    }

    /** Same, and when the run is over checks the cells of the well (the rocktypes of the well seeds) in the new MESH. */
    public static void run(Component parent, File dir, int[] wellRocks) {
        Voro2MeshRunWindow w = new Voro2MeshRunWindow(parent, dir);
        w.wellRocks = wellRocks;
        w.setVisible(true);
        w.start();
    }

    private Voro2MeshRunWindow(Component parent, File dir) {
        super(SwingUtilities.getWindowAncestor(parent), "VORO2MESH - " + dir.getAbsolutePath(), ModalityType.MODELESS);
        this.dir = dir;
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        JPanel top = new JPanel(new BorderLayout(8, 0));
        bar.setIndeterminate(true);
        top.add(bar, BorderLayout.CENTER);
        top.add(lbTime, BorderLayout.EAST);
        top.setBorder(javax.swing.BorderFactory.createEmptyBorder(6, 6, 6, 6));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btStop);
        bottom.add(btClose);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(log), BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
        btStop.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Process p = process;
                if (p != null) {
                    append("\nStopped by the user.\n");
                    p.destroy();
                }
            }
        });
        btClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                dispose();
            }
        });
        pack();
        setMinimumSize(new Dimension(500, 300));
        setLocationRelativeTo(parent);
    }

    /**
     * voro2mesh writes its messages in blocks when its output is a pipe, so the window can stay empty for a long time. The Lloyd iterations
     * are followed in the first line of in.CVT.SAVE ("iter=65 of 100"), which the program rewrites during the run.
     */
    private String lloydText() {
        File f = new File(dir, "in.CVT.SAVE");
        if (!f.isFile() || f.lastModified() < t0 - 2000) {
            return "";
        }
        try (BufferedReader r = new BufferedReader(new java.io.FileReader(f))) {
            String l = r.readLine();
            if (l == null) {
                return "";
            }
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("iter=(\\d+) of (\\d+)").matcher(l);
            if (m.find()) {
                int it = Integer.parseInt(m.group(1));
                int n = Integer.parseInt(m.group(2));
                if (n > 0) {
                    bar.setIndeterminate(false);
                    bar.setMaximum(n);
                    bar.setValue(Math.min(it, n));
                    if (it != lastIter) {
                        lastIter = it;
                        append("Lloyd iteration " + it + " of " + n + "\n");
                    }
                    return "Lloyd " + it + "/" + n + "  ";
                }
            }
        } catch (Exception ex) {
            // the file is being written: it is read again at the next tick
        }
        return "";
    }

    private void append(final String s) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                log.append(s);
                log.setCaretPosition(log.getDocument().getLength());
            }
        });
    }

    private void start() {
        StringBuilder bad = new StringBuilder();
        for (String n : RESULTS) {
            File f = new File(dir, n);
            if (f.exists() && !f.delete()) {
                bad.append("  ").append(n).append("\n");
            }
        }
        if (bad.length() > 0) {
            append("These results of a previous run cannot be replaced because another program is using them:\n" + bad
                    + "Close them (viewers, editors, a loaded model that uses the folder) and try again.\n");
            bar.setIndeterminate(false);
            btStop.setEnabled(false);
            lbTime.setText("Not started");
            return;
        }
        final String exe = OsUtil.resolveExecutable(dir.getAbsolutePath(), "voro2mesh");
        t0 = System.currentTimeMillis();
        clock = new Timer(500, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                String secs = String.format(Locale.US, "%.0f s", (System.currentTimeMillis() - t0) / 1000.0);
                lbTime.setText(lloydText() + secs);
            }
        });
        clock.start();
        Thread th = new Thread(new Runnable() {
            public void run() {
                int code = -1;
                String err = null;
                try {
                    ProcessBuilder pb = new ProcessBuilder(exe);
                    pb.directory(dir);
                    pb.redirectErrorStream(true);
                    append("Running " + exe + " in " + dir.getAbsolutePath() + "\n");
                    Process p = pb.start();
                    process = p;
                    p.getOutputStream().close();
                    BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String l;
                    int n = 0;
                    while ((l = r.readLine()) != null) {
                        if (n++ < 20000) {
                            append(l + "\n");
                        }
                    }
                    code = p.waitFor();
                } catch (Exception ex) {
                    err = ex.toString();
                }
                process = null;
                final int exit = code;
                final String error = err;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        finished(exit, error);
                    }
                });
            }
        }, "voro2mesh");
        th.setDaemon(true);
        th.start();
    }

    private void finished(int exit, String error) {
        if (clock != null) {
            clock.stop();
        }
        double secs = (System.currentTimeMillis() - t0) / 1000.0;
        bar.setIndeterminate(false);
        btStop.setEnabled(false);
        lbTime.setText(String.format(Locale.US, "%.1f s", secs));
        if (error != null) {
            append("\nvoro2mesh could not be started: " + error + "\n");
            JOptionPane.showMessageDialog(this, "voro2mesh could not be started:\n" + error
                    + "\n\nPut voro2mesh in the working folder or in the PATH.", "VORO2MESH", JOptionPane.ERROR_MESSAGE);
            return;
        }
        append(String.format(Locale.US, "\nvoro2mesh finished (exit code %d, %.1f s).\n", exit, secs));
        File mesh = new File(dir, "MESH");
        File dat = new File(dir, "tough2viewer.dat");
        if (!mesh.isFile() || mesh.lastModified() < t0 - 2000) {
            JOptionPane.showMessageDialog(this, "voro2mesh did not write a new MESH file (exit code " + exit
                    + ").\nSee the messages in this window and voro2mesh.log in the folder.", "VORO2MESH", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String checkText = "";
        boolean checkOk = true;
        if (wellRocks != null && wellRocks.length > 0) {
            WellMeshCheck.Result wc = WellMeshCheck.check(dir, wellRocks);
            checkText = "\n\n" + wc.text();
            checkOk = wc.ok();
            append("\n" + wc.text() + "\n");
            Tough2Viewer.toLogFile(WellMeshCheck.forLog(wc));
        }
        Object[] opts = {"Load and show in 3D", "Load in memory", "Do not load"};
        int k = JOptionPane.showOptionDialog(this, "Grid ready: " + mesh.getAbsolutePath() + checkText + "\n\nLoad it now as the grid of the current model?",
                "VORO2MESH", JOptionPane.DEFAULT_OPTION, checkOk ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE, null, opts, opts[0]);
        if (k == 0 || k == 1) {
            if (!dat.isFile() || dat.lastModified() < t0 - 2000) {
                append("tough2viewer.dat was not written by this run: the grid cannot be shown.\n");
                JOptionPane.showMessageDialog(this, "voro2mesh did not write a new tough2viewer.dat: the Voronoi cells cannot be loaded.", "VORO2MESH", JOptionPane.WARNING_MESSAGE);
            } else if (!(Tough2Viewer.dataobj.get_dataLoaded() && JOptionPane.showConfirmDialog(this,
                    "A model is already loaded: the new grid will replace its grid and its data.\nContinue?",
                    "Load the grid", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)) {
                RadialWedge.loadVoronoi(this, mesh, dat, k == 0);
            }
        }
    }

    @Override
    public void dispose() {
        Process p = process;
        if (p != null) {
            p.destroy();//the program started by this window
        }
        if (clock != null) {
            clock.stop();
        }
        super.dispose();
    }
}
