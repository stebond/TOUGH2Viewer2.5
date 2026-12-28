package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Live monitor of a running (or finished) simulation, from its text log: TMsimulation.log of TOUGH4, or the output of
 * TOUGH2/TOUGH3 (out.dat, *.out). The file is read as it grows: only the new lines are read at every update. It shows
 * the residual of the Newton-Raphson iterations, the time step against the simulated time, and the number of iterations
 * of every time step.
 *
 * Lines that are used (TOUGH4 needs MOP(1)=1 to print the lines of the iterations):
 *   TOUGH4:  ...ITERATING:  At [ kcyc, iter]: TimeStep = ...   MAX{Residual} = ... at element "A1  1", equation of CO2
 *   TOUGH2:  ...ITERATING...  AT [ kcyc, iter] --- DELTEX = ...   MAX. RES. = ...  AT ELEMENT A11 1  EQUATION   2
 *   both:    ELEM(  kcyc, iter) ST = total time DT = time step ...   (end of a time step)
 */
public class SimulationLogMonitor extends JFrame {

    private static final Pattern IT4 = Pattern.compile(
            "ITERATING:\\s*At\\s*\\[\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\]:\\s*TimeStep\\s*=\\s*(\\S+)\\s+MAX\\{Residual\\}\\s*=\\s*(\\S+)\\s+at element\\s*\"([^\"]*)\"");
    private static final Pattern IT2 = Pattern.compile(
            "ITERATING\\.\\.\\.\\s*AT\\s*\\[\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\]\\s*---\\s*DELTEX\\s*=\\s*(\\S+)\\s+MAX\\. RES\\.\\s*=\\s*(\\S+)\\s+AT ELEMENT\\s*(.{0,5})");
    private static final Pattern STEP = Pattern.compile(
            "\\(\\s*(\\d+)\\s*,\\s*(\\d+)\\s*\\)\\s+ST\\s*=\\s*(\\S+)\\s+DT\\s*=\\s*(\\S+)");

    /** Names of the files that may be the log of a simulation, in the order of preference. */
    private static final String[] LOG_NAMES = {"TMsimulation.log", "out.dat", "OUTPUT", "out.out", "T2.out"};

    private static final int MAX_RESIDUAL_POINTS = 3000;
    private static final int MAX_STEP_POINTS = 100000;

    // ---- state of the reader (only the thread of the monitor touches it)
    private File file;
    private long offset;
    private String partial = "";
    private long iterationCounter;
    private int curCycle = -1;
    private int curMaxIter = 0;

    // ---- data shown (only the event thread touches it)
    private final XYSeries sRes = new XYSeries("max residual (last iterations)", false, true);
    private final XYSeries sDt = new XYSeries("time step", false, true);
    private final XYSeries sIt = new XYSeries("NR iterations", false, true);
    private int lastCycle;
    private double lastTime;
    private double lastDt;
    private int lastIterations;
    private int cuts;
    private double lastResidual;
    private String lastResidualElement = "";
    private long linesRead;
    private boolean finished;
    private boolean sawIterations;

    // ---- controls
    private final JComboBox fileBox = new JComboBox();
    private final JCheckBox auto = new JCheckBox("Auto-update every", true);
    private final JSpinner every = new JSpinner(new SpinnerNumberModel(3, 1, 120, 1));
    private final JLabel status = new JLabel(" ");
    private final JLabel info = new JLabel(" ");
    private final Object lock = new Object();
    private volatile boolean running = true;
    private volatile boolean pollNow = false;
    private volatile boolean restart = false;
    private volatile long lastBytes;
    private volatile long fileModified;
    private volatile String readingText = "";

    /** One update of the data, produced by the thread of the reader. */
    private static class Batch {
        final List<double[]> res = new ArrayList<double[]>();//x = iteration number, y = residual
        final List<double[]> dt = new ArrayList<double[]>();//x = total time, y = time step
        final List<double[]> its = new ArrayList<double[]>();//x = cycle, y = iterations
        int cycle = -1;
        double time = Double.NaN;
        double dtLast = Double.NaN;
        int iterations = -1;
        int cuts = 0;
        double residual = Double.NaN;
        String element = "";
        long lines;
        boolean finished;
        boolean sawIterations;
        boolean reset;
    }

    /** Opens the monitor for the folder of a model; null if the user cancels. */
    public static SimulationLogMonitor open(File folder, File loadedOutput) {
        List<File> cand = candidates(folder, loadedOutput);
        SimulationLogMonitor w = new SimulationLogMonitor(folder, cand);
        w.setVisible(true);
        return w;
    }

    /** The files of a folder that may be the log of a simulation (not empty). */
    public static List<File> candidates(File folder, File loadedOutput) {
        List<File> out = new ArrayList<File>();
        //the output file loaded in the program comes first: it is the one that has to be followed
        if (loadedOutput != null && loadedOutput.isFile() && loadedOutput.length() > 0) {
            String ln = loadedOutput.getName().toLowerCase();
            if (!ln.endsWith(".csv") && !ln.endsWith(".vtu") && !ln.endsWith(".xlsx")) out.add(loadedOutput);
        }
        if (folder == null || !folder.isDirectory()) return out;
        for (int i = 0; i < LOG_NAMES.length; i++) {
            File f = new File(folder, LOG_NAMES[i]);
            if (f.isFile() && f.length() > 0 && !out.contains(f)) out.add(f);
        }
        File[] all = folder.listFiles();
        if (all != null) {
            java.util.Arrays.sort(all);
            for (int i = 0; i < all.length; i++) {
                String n = all[i].getName().toLowerCase();
                if (all[i].isFile() && all[i].length() > 0 && (n.endsWith(".log") || n.endsWith(".out")) && !out.contains(all[i])) {
                    out.add(all[i]);
                }
            }
        }
        return out;
    }

    private SimulationLogMonitor(File folder, List<File> cand) {
        super("Simulation log monitor" + (folder == null ? "" : " - " + folder.getName()));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        for (int i = 0; i < cand.size(); i++) fileBox.addItem(cand.get(i));
        fileBox.setEditable(false);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        top.add(new JLabel("Log file:"));
        top.add(fileBox);
        JButton choose = new JButton("Choose file...");
        JButton now = new JButton("Update now");
        JButton again = new JButton("Read again from the start");
        top.add(choose);
        top.add(auto);
        top.add(every);
        top.add(new JLabel("s"));
        top.add(now);
        top.add(again);

        JPanel charts = new JPanel(new GridLayout(3, 1, 0, 4));
        charts.add(new ChartPanel(makeChart("Maximum residual of the last iterations", "iteration number", "max residual", sRes, true, false)));
        charts.add(new ChartPanel(makeChart("Time step", "simulated time (s)", "time step (s)", sDt, true, false)));
        charts.add(new ChartPanel(makeChart("Newton-Raphson iterations per time step", "time step (cycle)", "iterations", sIt, false, true)));

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(status);
        bottom.add(info);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(charts, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
        setSize(980, 820);
        setLocationByPlatform(true);

        fileBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                restartReading();
            }
        });
        choose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                JFileChooser fc = new JFileChooser(file != null ? file.getParentFile() : null);
                fc.setDialogTitle("Log file of the simulation (TMsimulation.log, out.dat, *.out)");
                if (fc.showOpenDialog(SimulationLogMonitor.this) == JFileChooser.APPROVE_OPTION) {
                    File f = fc.getSelectedFile();
                    boolean known = false;
                    for (int i = 0; i < fileBox.getItemCount(); i++) {
                        if (f.equals(fileBox.getItemAt(i))) known = true;
                    }
                    if (!known) fileBox.addItem(f);
                    fileBox.setSelectedItem(f);
                    restartReading();
                }
            }
        });
        now.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                wake();
            }
        });
        again.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                restartReading();
            }
        });
        addWindowListener(new java.awt.event.WindowAdapter() {
            public void windowClosed(java.awt.event.WindowEvent e) {
                running = false;
                wake();
            }
        });

        Thread t = new Thread(new Runnable() {
            public void run() {
                loop();
            }
        }, "SimulationLogMonitor");
        t.setDaemon(true);
        t.start();
        restartReading();
        javax.swing.Timer clock = new javax.swing.Timer(1000, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                refreshStatus();
            }
        });
        clock.start();
    }

    private static JFreeChart makeChart(String title, String x, String y, XYSeries s, boolean logY, boolean points) {
        XYSeriesCollection ds = new XYSeriesCollection();
        ds.addSeries(s);
        JFreeChart c = ChartFactory.createXYLineChart(title, x, y, ds, PlotOrientation.VERTICAL, false, true, false);
        XYPlot plot = c.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        if (logY) {
            LogarithmicAxis ax = new LogarithmicAxis(y);
            ax.setAllowNegativesFlag(false);
            ax.setStrictValuesFlag(false);
            plot.setRangeAxis(ax);
        }
        if (title.startsWith("Time step")) {
            LogarithmicAxis dx = new LogarithmicAxis(x);
            dx.setAllowNegativesFlag(false);
            dx.setStrictValuesFlag(false);
            plot.setDomainAxis(dx);
        }
        XYLineAndShapeRenderer r = new XYLineAndShapeRenderer(true, points);
        r.setSeriesPaint(0, new Color(0, 114, 178));
        r.setSeriesShape(0, new java.awt.geom.Ellipse2D.Double(-1.5, -1.5, 3, 3));
        plot.setRenderer(r);
        return c;
    }

    private void wake() {
        synchronized (lock) {
            pollNow = true;
            lock.notifyAll();
        }
    }

    private void restartReading() {
        sRes.clear();
        sDt.clear();
        sIt.clear();
        lastCycle = 0;
        lastTime = 0.0;
        lastDt = 0.0;
        lastIterations = 0;
        cuts = 0;
        lastResidual = Double.NaN;
        lastResidualElement = "";
        linesRead = 0;
        finished = false;
        sawIterations = false;
        synchronized (lock) {
            restart = true;
            pollNow = true;
            lock.notifyAll();
        }
    }

    // ------------------------------------------------------------------ thread of the reader

    private void loop() {
        while (running) {
            try {
                boolean doRestart;
                synchronized (lock) {
                    doRestart = restart;
                    restart = false;
                }
                if (doRestart) {
                    final Object sel = fileBox.getSelectedItem();
                    file = sel instanceof File ? (File) sel : null;
                    offset = 0;
                    partial = "";
                    iterationCounter = 0;
                    curCycle = -1;
                    curMaxIter = 0;
                    Batch reset = new Batch();
                    reset.reset = true;
                    post(reset);
                }
                poll();
            } catch (Throwable t) {
                readingText = "Error: " + t;
            }
            synchronized (lock) {
                if (!pollNow && running) {
                    try {
                        long ms = auto.isSelected() ? 1000L * ((Number) every.getValue()).intValue() : 3600000L;
                        lock.wait(ms);
                    } catch (InterruptedException e) {
                        //the loop checks again
                    }
                }
                pollNow = false;
            }
        }
    }

    /** Reads what the file has written since the last call (up to a few MB at a time) and posts it. */
    private void poll() throws IOException {
        File f = file;
        if (f == null || !f.isFile()) {
            readingText = f == null ? "No log file selected." : "The file does not exist: " + f.getName();
            return;
        }
        long len = f.length();
        lastBytes = len;
        fileModified = f.lastModified();
        if (len < offset) {//the file has been written again from the start
            offset = 0;
            partial = "";
            iterationCounter = 0;
            curCycle = -1;
            curMaxIter = 0;
            Batch reset = new Batch();
            reset.reset = true;
            post(reset);
        }
        if (len == offset) {
            readingText = "";
            return;
        }
        RandomAccessFile raf = new RandomAccessFile(f, "r");
        try {
            byte[] buf = new byte[4 * 1024 * 1024];
            while (offset < len && running) {
                raf.seek(offset);
                int n = raf.read(buf, 0, (int) Math.min(buf.length, len - offset));
                if (n <= 0) break;
                offset += n;
                String text = partial + new String(buf, 0, n, "ISO-8859-1");
                int last = text.lastIndexOf('\n');
                if (last < 0) {
                    partial = text;
                    continue;
                }
                partial = text.substring(last + 1);
                post(parse(text.substring(0, last)));
                readingText = offset < len ? String.format(Locale.US, "Reading... %.0f%%", 100.0 * offset / len) : "";
            }
        } finally {
            raf.close();
        }
    }

    private Batch parse(String block) {
        Batch b = new Batch();
        int start = 0;
        int n = block.length();
        while (start < n) {
            int end = block.indexOf('\n', start);
            if (end < 0) end = n;
            String line = block.substring(start, end);
            start = end + 1;
            b.lines++;
            if (line.indexOf("ITERATING") >= 0) {
                Matcher m = IT4.matcher(line);
                if (!m.find()) {
                    m = IT2.matcher(line);
                    if (!m.find()) continue;
                }
                try {
                    int cyc = Integer.parseInt(m.group(1));
                    int it = Integer.parseInt(m.group(2));
                    double res = Double.parseDouble(m.group(4));
                    iterationCounter++;
                    if (cyc != curCycle) {
                        curCycle = cyc;
                        curMaxIter = 0;
                    }
                    curMaxIter = Math.max(curMaxIter, it);
                    b.sawIterations = true;
                    if (res > 0.0) b.res.add(new double[]{iterationCounter, res});
                    b.residual = res;
                    b.element = m.group(5).trim();
                } catch (NumberFormatException e) {
                    //line cut or with other format: ignored
                }
            } else if (line.indexOf(" ST =") >= 0 && line.indexOf(" DT =") >= 0) {
                Matcher m = STEP.matcher(line);
                if (m.find()) {
                    try {
                        int cyc = Integer.parseInt(m.group(1));
                        double st = Double.parseDouble(m.group(3));
                        double dt = Double.parseDouble(m.group(4));
                        int its = (cyc == curCycle) ? curMaxIter : Integer.parseInt(m.group(2));
                        if (st > 0.0 && dt > 0.0) b.dt.add(new double[]{st, dt});
                        b.its.add(new double[]{cyc, its});
                        b.cycle = cyc;
                        b.time = st;
                        b.dtLast = dt;
                        b.iterations = its;
                        curCycle = -1;
                        curMaxIter = 0;
                    } catch (NumberFormatException e) {
                        //ignored
                    }
                }
            } else if (line.indexOf("STEP") >= 0 && line.indexOf("REDUC") >= 0) {
                b.cuts++;
            } else if (line.indexOf("END OF TOUGH") >= 0) {
                b.finished = true;
            }
        }
        return b;
    }

    private void post(final Batch b) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                apply(b);
            }
        });
    }

    // ------------------------------------------------------------------ event thread

    private void apply(Batch b) {
        if (b.reset) {
            sRes.clear();
            sDt.clear();
            sIt.clear();
            lastCycle = 0;
            lastTime = 0.0;
            lastDt = 0.0;
            lastIterations = 0;
            cuts = 0;
            lastResidual = Double.NaN;
            linesRead = 0;
            finished = false;
            sawIterations = false;
            return;
        }
        sRes.setNotify(false);
        sDt.setNotify(false);
        sIt.setNotify(false);
        for (int i = 0; i < b.res.size(); i++) {
            double[] p = b.res.get(i);
            sRes.add(p[0], p[1]);
        }
        while (sRes.getItemCount() > MAX_RESIDUAL_POINTS) sRes.remove(0);
        for (int i = 0; i < b.dt.size(); i++) {
            double[] p = b.dt.get(i);
            sDt.add(p[0], p[1]);
        }
        for (int i = 0; i < b.its.size(); i++) {
            double[] p = b.its.get(i);
            sIt.add(p[0], p[1]);
        }
        while (sDt.getItemCount() > MAX_STEP_POINTS) sDt.remove(0);
        while (sIt.getItemCount() > MAX_STEP_POINTS) sIt.remove(0);
        sRes.setNotify(true);
        sDt.setNotify(true);
        sIt.setNotify(true);
        sRes.fireSeriesChanged();
        sDt.fireSeriesChanged();
        sIt.fireSeriesChanged();
        if (b.cycle >= 0) {
            lastCycle = b.cycle;
            lastTime = b.time;
            lastDt = b.dtLast;
            lastIterations = b.iterations;
        }
        if (!Double.isNaN(b.residual)) {
            lastResidual = b.residual;
            lastResidualElement = b.element;
        }
        cuts += b.cuts;
        linesRead += b.lines;
        if (b.finished) finished = true;
        if (b.sawIterations) sawIterations = true;
        refreshStatus();
    }

    private static String timeText(double s) {
        if (s < 86400.0) return String.format(Locale.US, "%.4g s", s);
        double days = s / 86400.0;
        if (days < 365.25 * 2) return String.format(Locale.US, "%.5g days", days);
        return String.format(Locale.US, "%.5g years", days / 365.25);
    }

    private void refreshStatus() {
        StringBuilder sb = new StringBuilder();
        if (lastCycle > 0) {
            sb.append("Cycle ").append(lastCycle).append("   simulated time ").append(timeText(lastTime))
              .append(" (").append(String.format(Locale.US, "%.4g", lastTime)).append(" s)   last time step ")
              .append(String.format(Locale.US, "%.4g", lastDt)).append(" s   iterations ").append(lastIterations)
              .append("   time step reductions ").append(cuts);
        } else {
            sb.append("No completed time step found yet.");
        }
        status.setText(sb.toString());
        StringBuilder s2 = new StringBuilder();
        if (!Double.isNaN(lastResidual)) {
            s2.append("Last residual ").append(String.format(Locale.US, "%.3g", lastResidual));
            if (!lastResidualElement.isEmpty()) s2.append(" at ").append(lastResidualElement);
            s2.append("   ");
        }
        if (file != null && file.isFile()) {
            long ago = (System.currentTimeMillis() - file.lastModified()) / 1000L;
            s2.append(finished ? "Simulation finished." : (ago <= Math.max(10, 3 * ((Number) every.getValue()).intValue())
                    ? "Running (the file is being written)." : "No new data for " + ago + " s."));
            s2.append("   ").append(String.format(Locale.US, "%.1f MB", file.length() / 1048576.0)).append(", ")
              .append(linesRead).append(" lines read");
        }
        String r = readingText;
        if (r != null && !r.isEmpty()) s2.append("   ").append(r);
        if (file != null && linesRead > 20000 && !sawIterations) {
            s2.append("   No iteration lines found (TOUGH4: set MOP(1)=1 to print them).");
        }
        info.setText(s2.toString());
    }
}
