package Tough2ViewerPRJ;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.RectangleEdge;

/**
 * Plots of the BOAST results: the total run summary (.TAB file) and the well
 * results (.WEL file) found in the folder of the model that is loaded. When the
 * folder holds the files of more than one run (for example the output of the
 * original and of the corrected executable) all of them are read and the user
 * chooses the run to show.
 */
public class BoastPlotsFrame extends JFrame {

    /** Variables of the total run summary (.TAB), in the order of the columns after the time. */
    private static final String[] SUM_NAMES = {"Oil production rate (STB/D)", "Gas production rate (MSCF/D)",
        "Water production rate (STB/D)", "Gas-oil ratio (SCF/STB)", "Water-oil ratio (STB/STB)",
        "Gas injection rate (MSCF/D)", "Water injection rate (STB/D)", "Average reservoir pressure (psia)",
        "Aquifer influx rate (MSTB/D)", "Aquifer cumulative influx (MMSTB)", "Cumulative oil production (MSTB)",
        "Cumulative gas production (MMSCF)", "Cumulative water production (MSTB)",
        "Cumulative gas injection (MMSCF)", "Cumulative water injection (MSTB)"};
    /** Variables of the well results (.WEL), in the order of the columns after the well location. */
    private static final String[] WEL_NAMES = {"Computed flowing pressure (psia)", "Specified flowing pressure (psia)",
        "Oil rate (STB/D)", "Gas rate (MCF/D)", "Water rate (STB/D)", "Cumulative oil (MSTB)", "Cumulative gas (MMCF)",
        "Cumulative water (MSTB)", "Oil saturation (fraction)", "Gas saturation (fraction)", "Water saturation (fraction)"};
    private static final int SUM_COLS = 16;//days + 15 variables (the time step number is not stored)
    private static final int WEL_COLS = 11;
    private static final Pattern NUMBER = Pattern.compile("-?\\d*\\.\\d*|\\*+");
    private static final Color[] PALETTE = {new Color(0, 114, 178), new Color(213, 94, 0), new Color(0, 158, 115), new Color(204, 121, 167),
        new Color(230, 159, 0), new Color(86, 180, 233), new Color(240, 228, 66), new Color(0, 0, 0)};

    /** The results of one run: files with the same name but different extension. */
    private static final class Run {

        String stem;
        File tab;
        File wel;
        /** Rows: time (days) followed by the 15 variables of the summary. */
        final List<double[]> summary = new ArrayList<double[]>();
        /** For every well: rows with the time followed by the 11 variables of the well file. */
        final Map<String, List<double[]>> wells = new LinkedHashMap<String, List<double[]>>();

        @Override
        public String toString() {
            return stem;
        }
    }

    private final JComboBox runBox = new JComboBox();
    private final JLabel info = new JLabel(" ");
    private final JTabbedPane tabs = new JTabbedPane();
    private final DefaultListModel<String> sumModel = new DefaultListModel<String>();
    private final JList<String> sumList = new JList<String>(sumModel);
    private final DefaultListModel<String> wellModel = new DefaultListModel<String>();
    private final JList<String> wellList = new JList<String>(wellModel);
    private final DefaultListModel<String> welVarModel = new DefaultListModel<String>();
    private final JList<String> welVarList = new JList<String>(welVarModel);
    private final JPanel sumCharts = new JPanel();
    private final JPanel welCharts = new JPanel();
    private final List<JFreeChart> sumChartList = new ArrayList<JFreeChart>();
    private final List<JFreeChart> welChartList = new ArrayList<JFreeChart>();
    private boolean updating = false;

    /** Opens the window for the BOAST model that is currently loaded. */
    public static boolean openLoaded() {
        GlobalVariables g = Tough2Viewer.dataobj;
        File ref = g == null ? null : (g.boastOutputFile != null ? g.boastOutputFile : g.boastInputFile);
        if (ref == null) {
            JOptionPane.showMessageDialog(null, "No BOAST model is loaded.\nRead an input file (.SIM) first.",
                    "TOUGH2Viewer - BOAST plots", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return open(ref);
    }

    /**
     * Reads the .TAB and .WEL files that are in the folder of "ref" (a BOAST input
     * or output file) and opens the window. The run whose name is the closest to
     * that of "ref" is shown first.
     */
    public static boolean open(File ref) {
        File dir = ref.getAbsoluteFile().getParentFile();
        File[] files = dir == null ? null : dir.listFiles();
        Map<String, Run> map = new LinkedHashMap<String, Run>();
        if (files != null) {
            java.util.Arrays.sort(files);
            for (File f : files) {
                String n = f.getName();
                int dot = n.lastIndexOf('.');
                if (dot <= 0 || !f.isFile()) {
                    continue;
                }
                String ext = n.substring(dot + 1).toUpperCase();
                if (!ext.equals("TAB") && !ext.equals("WEL")) {
                    continue;
                }
                String stem = n.substring(0, dot);
                Run r = map.get(stem.toUpperCase());
                if (r == null) {
                    r = new Run();
                    r.stem = stem;
                    map.put(stem.toUpperCase(), r);
                }
                if (ext.equals("TAB")) {
                    r.tab = f;
                } else {
                    r.wel = f;
                }
            }
        }
        List<Run> list = new ArrayList<Run>();
        StringBuilder problems = new StringBuilder();
        for (Run r : map.values()) {
            try {
                if (r.tab != null) {
                    readSummary(r.tab, r.summary);
                }
                if (r.wel != null) {
                    readWells(r.wel, r.wells);
                }
            } catch (IOException e) {
                problems.append(r.stem).append(": ").append(e.getMessage()).append('\n');
            }
            if (!r.summary.isEmpty() || !r.wells.isEmpty()) {
                list.add(r);
            }
        }
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(null, "No BOAST summary (.TAB) or well (.WEL) results with data were found in\n"
                    + (dir == null ? "" : dir.getAbsolutePath()) + "\n" + problems,
                    "TOUGH2Viewer - BOAST plots", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        String refStem = ref.getName();
        int dot = refStem.lastIndexOf('.');
        if (dot > 0) {
            refStem = refStem.substring(0, dot);
        }
        int first = 0;
        boolean exact = false;
        for (int i = 0; i < list.size() && !exact; i++) {
            String st = list.get(i).stem;
            if (st.equalsIgnoreCase(refStem)) {
                first = i;
                exact = true;
            } else if (first == 0 && st.toUpperCase().startsWith(refStem.toUpperCase())) {
                first = i;
            }
        }
        BoastPlotsFrame f = new BoastPlotsFrame(list, first, dir == null ? "" : dir.getAbsolutePath());
        f.setVisible(true);
        return true;
    }

    // ---------------------------------------------------------------- file readers
    private static double toDouble(String s) {
        try {
            return Double.parseDouble(s);
        } catch (NumberFormatException e) {
            return Double.NaN;//overflow of the fixed format (*****) or an empty field
        }
    }

    private static List<Double> numbers(String s) {
        List<Double> v = new ArrayList<Double>();
        Matcher m = NUMBER.matcher(s);
        while (m.find()) {
            v.add(toDouble(m.group()));//numbers can touch each other (0.-360896.): a match ends at the decimal point
        }
        return v;
    }

    /** Total run summary: one row per time step, "step days v1 ... v15". */
    private static void readSummary(File file, List<double[]> rows) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(file));
        try {
            String s;
            while ((s = br.readLine()) != null) {
                String t = s.trim();
                int sp = t.indexOf(' ');
                if (sp <= 0) {
                    continue;
                }
                try {
                    Integer.parseInt(t.substring(0, sp));//time step number: only the lines of the table start with it
                } catch (NumberFormatException e) {
                    continue;
                }
                List<Double> v = numbers(t.substring(sp));
                if (v.size() < SUM_COLS) {
                    continue;
                }
                double[] row = new double[SUM_COLS];
                for (int i = 0; i < SUM_COLS; i++) {
                    row[i] = v.get(i);
                }
                rows.add(row);
            }
        } finally {
            br.close();
        }
    }

    /** Well results: fixed columns for the time, node, name and location, then 11 numbers. */
    private static void readWells(File file, Map<String, List<double[]>> wells) throws IOException {
        BufferedReader br = new BufferedReader(new FileReader(file));
        try {
            String s;
            while ((s = br.readLine()) != null) {
                if (s.length() < 60) {
                    continue;
                }
                double time;
                String key;
                try {
                    time = Double.parseDouble(s.substring(0, 12).trim());
                    Integer.parseInt(s.substring(12, 17).trim());
                    String name = s.substring(17, 23).trim();
                    int i = Integer.parseInt(s.substring(23, 28).trim());
                    int j = Integer.parseInt(s.substring(28, 31).trim());
                    int k = Integer.parseInt(s.substring(31, 34).trim());
                    key = name + " (" + i + "," + j + "," + k + ")";
                } catch (NumberFormatException e) {
                    continue;
                }
                List<Double> v = numbers(s.substring(34));
                if (v.size() < WEL_COLS) {
                    continue;
                }
                double[] row = new double[WEL_COLS + 1];
                row[0] = time;
                for (int i = 0; i < WEL_COLS; i++) {
                    row[i + 1] = v.get(i);
                }
                List<double[]> w = wells.get(key);
                if (w == null) {
                    w = new ArrayList<double[]>();
                    wells.put(key, w);
                }
                w.add(row);
            }
        } finally {
            br.close();
        }
    }

    // ---------------------------------------------------------------- window
    private BoastPlotsFrame(List<Run> runs, int first, String folder) {
        super("BOAST plots - " + folder);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        for (Run r : runs) {
            runBox.addItem(r);
        }
        runBox.setSelectedIndex(first);
        runBox.setEnabled(runs.size() > 1);
        runBox.setToolTipText("Run (name of the .TAB and .WEL files) whose results are shown");
        for (String n : SUM_NAMES) {
            sumModel.addElement(n);
        }
        for (String n : WEL_NAMES) {
            welVarModel.addElement(n);
        }
        sumList.setToolTipText("Variables of the total run summary. Select one or more: each one is drawn in its own plot");
        wellList.setToolTipText("Wells to draw. Select one or more");
        welVarList.setToolTipText("Variables of the well results. Select one or more: each one is drawn in its own plot");
        sumList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        wellList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        welVarList.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);

        JPanel top = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        top.add(new JLabel("Run:"));
        top.add(runBox);
        top.add(info);
        JButton save = new JButton("Save figure...");
        save.setToolTipText("Save the plots of the visible tab in one PNG image");
        save.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveFigure();
            }
        });
        top.add(save);

        JPanel sumPanel = new JPanel(new BorderLayout());
        JScrollPane sp = new JScrollPane(sumList);
        sp.setBorder(BorderFactory.createTitledBorder("Variables"));
        sp.setPreferredSize(new Dimension(270, 300));
        sumPanel.add(sp, BorderLayout.WEST);
        sumPanel.add(sumCharts, BorderLayout.CENTER);

        JPanel welPanel = new JPanel(new BorderLayout());
        JScrollPane wp = new JScrollPane(wellList);
        wp.setBorder(BorderFactory.createTitledBorder("Wells"));
        JScrollPane vp = new JScrollPane(welVarList);
        vp.setBorder(BorderFactory.createTitledBorder("Variables"));
        JPanel left = new JPanel(new GridLayout(2, 1));
        left.add(wp);
        left.add(vp);
        left.setPreferredSize(new Dimension(270, 400));
        welPanel.add(left, BorderLayout.WEST);
        welPanel.add(welCharts, BorderLayout.CENTER);

        tabs.addTab("Run summary (.TAB)", sumPanel);
        tabs.addTab("Wells (.WEL)", welPanel);

        ListSelectionListener rebuild = new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !updating) {
                    rebuild();
                }
            }
        };
        sumList.addListSelectionListener(rebuild);
        wellList.addListSelectionListener(rebuild);
        welVarList.addListSelectionListener(rebuild);
        runBox.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                runChanged();
            }
        });

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(tabs, BorderLayout.CENTER);
        updating = true;
        sumList.setSelectedIndices(new int[]{0, 7});//oil rate and average reservoir pressure
        welVarList.setSelectedIndex(2);//oil rate
        updating = false;
        runChanged();
        setPreferredSize(new Dimension(1100, 760));
        pack();
        setLocationRelativeTo(null);
    }

    private Run current() {
        return (Run) runBox.getSelectedItem();
    }

    private void runChanged() {
        Run r = current();
        if (r == null) {
            return;
        }
        updating = true;
        wellList.clearSelection();
        wellModel.clear();
        for (String w : r.wells.keySet()) {
            wellModel.addElement(w);
        }
        if (!wellModel.isEmpty()) {
            wellList.setSelectionInterval(0, wellModel.size() - 1);
        }
        updating = false;
        tabs.setEnabledAt(0, !r.summary.isEmpty());
        tabs.setEnabledAt(1, !r.wells.isEmpty());
        if (!tabs.isEnabledAt(tabs.getSelectedIndex())) {
            tabs.setSelectedIndex(r.summary.isEmpty() ? 1 : 0);
        }
        info.setText("Summary: " + (r.tab == null ? "none" : r.tab.getName()) + "   Wells: " + (r.wel == null ? "none" : r.wel.getName()));
        rebuild();
    }

    private void rebuild() {
        Run r = current();
        if (r == null) {
            return;
        }
        fill(sumCharts, sumChartList, buildSummary(r));
        fill(welCharts, welChartList, buildWells(r));
    }

    private static void fill(JPanel area, List<JFreeChart> store, List<JFreeChart> charts) {
        area.removeAll();
        store.clear();
        store.addAll(charts);
        int n = charts.size();
        if (n == 0) {
            area.setLayout(new BorderLayout());
            area.add(new JLabel("Select at least one variable (and one well)", JLabel.CENTER), BorderLayout.CENTER);
        } else {
            area.setLayout(new GridLayout(n > 3 ? (n + 1) / 2 : n, n > 3 ? 2 : 1, 4, 4));
            for (JFreeChart c : charts) {
                area.add(new T2VChartPanel(c));
            }
        }
        area.revalidate();
        area.repaint();
    }

    private List<JFreeChart> buildSummary(Run r) {
        List<JFreeChart> out = new ArrayList<JFreeChart>();
        for (int v : sumList.getSelectedIndices()) {
            XYSeriesCollection ds = new XYSeriesCollection();
            XYSeries s = new XYSeries(SUM_NAMES[v]);
            for (double[] row : r.summary) {
                if (!Double.isNaN(row[0]) && !Double.isNaN(row[v + 1])) {
                    s.add(row[0], row[v + 1]);
                }
            }
            ds.addSeries(s);
            out.add(chart(SUM_NAMES[v], ds, SUM_NAMES[v].toLowerCase().contains("pressure")));
        }
        return out;
    }

    private List<JFreeChart> buildWells(Run r) {
        List<JFreeChart> out = new ArrayList<JFreeChart>();
        List<String> sel = wellList.getSelectedValuesList();
        if (sel.isEmpty()) {
            return out;
        }
        for (int v : welVarList.getSelectedIndices()) {
            XYSeriesCollection ds = new XYSeriesCollection();
            for (String w : sel) {
                List<double[]> rows = r.wells.get(w);
                if (rows == null) {
                    continue;
                }
                XYSeries s = new XYSeries(w);
                for (double[] row : rows) {
                    if (!Double.isNaN(row[0]) && !Double.isNaN(row[v + 1])) {
                        s.add(row[0], row[v + 1]);
                    }
                }
                ds.addSeries(s);
            }
            String n = WEL_NAMES[v].toLowerCase();
            out.add(chart(WEL_NAMES[v], ds, n.contains("pressure") || n.contains("saturation")));
        }
        return out;
    }

    private JFreeChart chart(String title, XYSeriesCollection ds, boolean noZero) {
        JFreeChart chart = ChartFactory.createXYLineChart(title, "Time (days)", title, ds, PlotOrientation.VERTICAL,
                ds.getSeriesCount() > 1, true, false);
        chart.setBackgroundPaint(Color.WHITE);
        chart.getTitle().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(new Color(210, 210, 210));
        plot.setRangeGridlinePaint(new Color(210, 210, 210));
        Font tick = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        Font label = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
        plot.getDomainAxis().setTickLabelFont(tick);
        plot.getDomainAxis().setLabelFont(label);
        plot.getRangeAxis().setTickLabelFont(tick);
        plot.getRangeAxis().setLabelFont(label);
        ((NumberAxis) plot.getRangeAxis()).setAutoRangeIncludesZero(!noZero);
        ((NumberAxis) plot.getDomainAxis()).setAutoRangeIncludesZero(true);
        int npoints = 0;
        for (int i = 0; i < ds.getSeriesCount(); i++) {
            npoints = Math.max(npoints, ds.getItemCount(i));
        }
        XYLineAndShapeRenderer rd = new XYLineAndShapeRenderer(true, npoints <= 40);
        for (int i = 0; i < ds.getSeriesCount(); i++) {
            rd.setSeriesPaint(i, PALETTE[i % PALETTE.length]);
            rd.setSeriesStroke(i, new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            rd.setSeriesShapesFilled(i, false);
        }
        plot.setRenderer(rd);
        LegendTitle lg = chart.getLegend();
        if (lg != null) {
            lg.setItemFont(tick);
            lg.setPosition(RectangleEdge.BOTTOM);
        }
        return chart;
    }

    private void saveFigure() {
        List<JFreeChart> charts = tabs.getSelectedIndex() == 0 ? sumChartList : welChartList;
        if (charts.isEmpty()) {
            return;
        }
        JFileChooser fc = new JFileChooser(Tough2Viewer.dataobj == null ? null : new File(Tough2Viewer.dataobj.get_WorkingPath()));
        fc.setDialogTitle("Save the figure");
        fc.setSelectedFile(new File("BOAST_" + (tabs.getSelectedIndex() == 0 ? "summary" : "wells") + ".png"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File f = fc.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith(".png")) {
            f = new File(f.getParentFile(), f.getName() + ".png");
        }
        if (f.exists() && JOptionPane.showConfirmDialog(this, "The file already exists. Overwrite it?", "Save the figure", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            int w = 1800;
            int h = 900;
            BufferedImage all = new BufferedImage(w, h * charts.size(), BufferedImage.TYPE_INT_RGB);
            Graphics2D g = all.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, all.getWidth(), all.getHeight());
            for (int i = 0; i < charts.size(); i++) {
                g.drawImage(charts.get(i).createBufferedImage(w, h), 0, i * h, null);
            }
            g.dispose();
            javax.imageio.ImageIO.write(all, "png", f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The figure could not be saved.\n" + ex.getMessage(), "Save the figure", JOptionPane.ERROR_MESSAGE);
        }
    }
}
