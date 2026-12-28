package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.StringTokenizer;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Relative permeability and capillary pressure curves printed in the output of TOUGH2/TOUGH3 (and of the TOUGH
 * family codes that print the same tables). In the output file every rock domain has a table:
 *
 *   rock properties of domain # =           1
 *       SW          REPW         REPG          PCW          SS         PERMRED        FV
 *    0.000000E+00 0.000000E+00 0.100000E+01 -.500000E+06 0.000000E+00 0.100000E+01 0.100000E+01
 *    ...
 *
 * The tables are before the first "OUTPUT DATA AFTER" block, so the file is read only up to there.
 */
public class OutputCurvesFrame extends JFrame {

    /** The table of one rock domain. */
    public static class DomainTable {
        public final int domain;
        public final List<double[]> rows = new ArrayList<double[]>();//sw, repw, repg, pcw, ss, permred, fv
        public String[] header = new String[0];

        DomainTable(int domain) {
            this.domain = domain;
        }
    }

    private static final long MAX_LINES = 3000000L;
    private static final Color[] COLORS = {
        new Color(0, 114, 178), new Color(213, 94, 0), new Color(0, 158, 115), new Color(204, 121, 167),
        new Color(86, 180, 233), new Color(230, 159, 0), new Color(120, 120, 120), new Color(0, 0, 0)};

    private final List<DomainTable> tables;
    private final File file;
    private final JComboBox domainBox = new JComboBox();
    private final XYSeriesCollection dsKr = new XYSeriesCollection();
    private final XYSeriesCollection dsPc = new XYSeriesCollection();
    private final XYSeriesCollection dsOther = new XYSeriesCollection();

    /** Reads the tables of the file. The list is empty if the file has none. */
    public static List<DomainTable> readTables(File f) throws IOException {
        List<DomainTable> out = new ArrayList<DomainTable>();
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(f), "ISO-8859-1"), 1 << 16);
        try {
            String line;
            long n = 0;
            DomainTable cur = null;
            boolean needHeader = false;
            while ((line = br.readLine()) != null && n++ < MAX_LINES) {
                String low = line.toLowerCase(Locale.ROOT);
                int k = low.indexOf("rock properties of domain");
                if (k >= 0) {
                    int eq = line.indexOf('=', k);
                    int dom = out.size() + 1;
                    if (eq >= 0) {
                        try {
                            dom = Integer.parseInt(line.substring(eq + 1).trim());
                        } catch (NumberFormatException e) {
                            //the order of the tables is used
                        }
                    }
                    cur = new DomainTable(dom);
                    out.add(cur);
                    needHeader = true;
                    continue;
                }
                if (cur != null && needHeader) {
                    String t = line.trim();
                    if (t.length() == 0) continue;
                    if (t.toUpperCase(Locale.ROOT).startsWith("SW")) {
                        cur.header = t.split("\\s+");
                        needHeader = false;
                    } else {
                        out.remove(out.size() - 1);//not a table of curves
                        cur = null;
                        needHeader = false;
                    }
                    continue;
                }
                if (cur != null) {
                    double[] r = parseRow(line);
                    if (r != null) {
                        cur.rows.add(r);
                    } else if (line.trim().length() > 0) {
                        cur = null;//the table is over
                    }
                    continue;
                }
                if (!out.isEmpty() && line.indexOf("OUTPUT DATA AFTER") >= 0) break;
            }
        } finally {
            br.close();
        }
        for (int i = out.size() - 1; i >= 0; i--) {
            if (out.get(i).rows.size() < 2) out.remove(i);
        }
        return out;
    }

    private static double[] parseRow(String line) {
        StringTokenizer st = new StringTokenizer(line);
        int n = st.countTokens();
        if (n < 3 || n > 12) return null;
        double[] r = new double[7];
        try {
            for (int i = 0; i < n; i++) {
                double v = Double.parseDouble(st.nextToken());
                if (i < 7) r[i] = v;
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return r;
    }

    /**
     * Opens the window for the output file; if it is null, asks for the file in the folder. Reads in the
     * background and shows a message if the file has no tables.
     */
    public static void open(final File outputFile, final File folder) {
        File f = outputFile;
        if (f == null || !f.isFile()) {
            JFileChooser fc = new JFileChooser(folder);
            fc.setDialogTitle("Output file of TOUGH2/TOUGH3 with the tables of relative permeability and capillary pressure");
            if (fc.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
            f = fc.getSelectedFile();
        }
        final File file = f;
        Thread t = new Thread(new Runnable() {
            public void run() {
                try {
                    final List<DomainTable> tabs = readTables(file);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (tabs.isEmpty()) {
                                JOptionPane.showMessageDialog(null,
                                        "No tables of relative permeability and capillary pressure found in " + file.getName()
                                        + ".\nThey are printed by TOUGH2/TOUGH3 after \"rock properties of domain #\" "
                                        + "(columns SW, REPW, REPG, PCW...).",
                                        "Curves from the output", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                new OutputCurvesFrame(file, tabs).setVisible(true);
                            }
                        }
                    });
                } catch (final IOException e) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            JOptionPane.showMessageDialog(null, "Unable to read " + file.getName() + ": " + e.getMessage(),
                                    "Curves from the output", JOptionPane.ERROR_MESSAGE);
                        }
                    });
                }
            }
        }, "OutputCurvesReader");
        t.setDaemon(true);
        t.start();
    }

    /** True if the file has the tables (looks only at the part before the first output block). */
    public static boolean hasTables(File f) {
        try {
            return !readTables(f).isEmpty();
        } catch (IOException e) {
            return false;
        }
    }

    private OutputCurvesFrame(File file, List<DomainTable> tables) {
        super("Relative permeability and capillary pressure - " + file.getName());
        this.file = file;
        this.tables = tables;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        domainBox.addItem("All rock domains");
        for (int i = 0; i < tables.size(); i++) domainBox.addItem("Rock domain " + tables.get(i).domain);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        top.add(new JLabel("Show:"));
        top.add(domainBox);
        top.add(new JLabel("   Source: " + file.getName() + " (" + tables.size() + " domain tables, "
                + tables.get(0).rows.size() + " points each)"));

        JPanel charts = new JPanel(new GridLayout(3, 1, 0, 4));
        charts.add(new ChartPanel(makeChart("Relative permeability", "liquid saturation SW", "relative permeability", dsKr)));
        charts.add(new ChartPanel(makeChart("Capillary pressure", "liquid saturation SW", "PCW (Pa)", dsPc)));
        charts.add(new ChartPanel(makeChart("Effective saturation, permeability reduction and flow factor", "liquid saturation SW", "value", dsOther)));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(charts, BorderLayout.CENTER);
        setSize(900, 860);
        setLocationByPlatform(true);

        domainBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                fill();
            }
        });
        fill();
    }

    private static JFreeChart makeChart(String title, String x, String y, XYSeriesCollection ds) {
        JFreeChart c = ChartFactory.createXYLineChart(title, x, y, ds, PlotOrientation.VERTICAL, true, true, false);
        XYPlot plot = c.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        plot.setRenderer(new XYLineAndShapeRenderer(true, false));
        return c;
    }

    private void fill() {
        dsKr.removeAllSeries();
        dsPc.removeAllSeries();
        dsOther.removeAllSeries();
        int sel = domainBox.getSelectedIndex();//0 = all
        boolean all = sel <= 0;
        int ci = 0;
        for (int d = 0; d < tables.size(); d++) {
            if (!all && d != sel - 1) continue;
            DomainTable t = tables.get(d);
            String tag = " (domain " + t.domain + ")";
            XYSeries w = new XYSeries("krw (REPW)" + tag, false, true);
            XYSeries g = new XYSeries("krg (REPG)" + tag, false, true);
            XYSeries pc = new XYSeries("PCW" + tag, false, true);
            XYSeries ss = new XYSeries("SS" + tag, false, true);
            XYSeries pr = new XYSeries("PERMRED" + tag, false, true);
            XYSeries fv = new XYSeries("FV" + tag, false, true);
            for (int i = 0; i < t.rows.size(); i++) {
                double[] r = t.rows.get(i);
                w.add(r[0], r[1]);
                g.add(r[0], r[2]);
                pc.add(r[0], r[3]);
                ss.add(r[0], r[4]);
                pr.add(r[0], r[5]);
                fv.add(r[0], r[6]);
            }
            dsKr.addSeries(w);
            dsKr.addSeries(g);
            dsPc.addSeries(pc);
            dsOther.addSeries(ss);
            dsOther.addSeries(pr);
            dsOther.addSeries(fv);
            ci++;
        }
        colour(dsKr, 2);
        colour(dsPc, 1);
        colour(dsOther, 3);
    }

    /** Same colour for the same domain, different dash for the different curves of the domain. */
    private void colour(XYSeriesCollection ds, int perDomain) {
        JFreeChart chart = null;
        for (java.awt.Component c : ((JPanel) getContentPane().getComponent(1)).getComponents()) {
            if (c instanceof ChartPanel && ((ChartPanel) c).getChart().getXYPlot().getDataset() == ds) {
                chart = ((ChartPanel) c).getChart();
            }
        }
        if (chart == null) return;
        XYLineAndShapeRenderer r = (XYLineAndShapeRenderer) chart.getXYPlot().getRenderer();
        float[][] dash = {null, {6f, 4f}, {2f, 3f}};
        for (int i = 0; i < ds.getSeriesCount(); i++) {
            int dom = i / perDomain;
            int k = i % perDomain;
            r.setSeriesPaint(i, COLORS[dom % COLORS.length]);
            r.setSeriesStroke(i, new java.awt.BasicStroke(1.6f, java.awt.BasicStroke.CAP_BUTT, java.awt.BasicStroke.JOIN_MITER,
                    10f, dash[k % dash.length], 0f));
        }
    }
}
