package Tough2ViewerPRJ;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.axis.NumberTickUnit;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.chart.title.LegendTitle;
import org.jfree.ui.RectangleEdge;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Window with the relative permeability and capillary pressure curves of the
 * BOAST rock regions. The tables are read from the BOAST input file (.SIM) or
 * from the tables printed in the output file (.OUT).
 */
public class BoastCurvesFrame extends JFrame {

    private final List<BoastInput.RockTable> tables;
    private final JComboBox regionBox = new JComboBox();
    private final JCheckBox cbKro = new JCheckBox("kro (oil, water-oil)", true);
    private final JCheckBox cbKrw = new JCheckBox("krw (water)", true);
    private final JCheckBox cbKrg = new JCheckBox("krg (gas)", true);
    private final JCheckBox cbKrog = new JCheckBox("krog (oil, gas-oil)", true);
    private final JCheckBox cbPcow = new JCheckBox("Pcow (water-oil)", true);
    private final JCheckBox cbPcgo = new JCheckBox("Pcgo (gas-oil)", true);
    private final JCheckBox cbAll = new JCheckBox("All regions", false);
    private final JPanel chartArea = new JPanel(new GridLayout(2, 1, 0, 6));
    private JFreeChart chartKr;
    private JFreeChart chartPc;

    /** Colour-blind safe palette (Okabe and Ito). */
    private static final Color[] PALETTE = {new Color(0, 114, 178), new Color(213, 94, 0), new Color(0, 158, 115), new Color(204, 121, 167),
        new Color(230, 159, 0), new Color(86, 180, 233), new Color(240, 228, 66), new Color(0, 0, 0)};
    private static final int KRO = 0, KRW = 1, KRG = 2, KROG = 3, PCOW = 4, PCGO = 5;

    /**
     * Opens the window for a .SIM or .OUT file. Returns false (after telling the
     * user why) when the file has no saturation tables.
     */
    public static boolean open(File file) {
        List<BoastInput.RockTable> list;
        try {
            if (file.getName().toUpperCase().endsWith(".SIM")) {
                list = BoastInput.read(file).tables;
            } else {
                list = BoastInput.readTablesFromOutput(file);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "The file could not be read.\n" + e.getMessage(),
                    "TOUGH2Viewer - BOAST curves", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return show(list, file.getName());
    }

    /** Opens the window for the BOAST model that is currently loaded. */
    public static boolean openLoaded() {
        BoastInput in = Tough2Viewer.dataobj.boastInput;
        if (in == null) {
            JOptionPane.showMessageDialog(null,
                    "No BOAST model is loaded.\nRead an input file (.SIM) first, or use \"From file...\".",
                    "TOUGH2Viewer - BOAST curves", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }
        return show(in.tables, "loaded model");
    }

    private static boolean show(List<BoastInput.RockTable> list, String source) {
        if (list == null || list.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "No relative permeability / capillary pressure tables were found in " + source + ".",
                    "TOUGH2Viewer - BOAST curves", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        BoastCurvesFrame f = new BoastCurvesFrame(list, source);
        f.setVisible(true);
        return true;
    }

    private BoastCurvesFrame(List<BoastInput.RockTable> tables, String source) {
        super("BOAST relative permeability and capillary pressure - " + source);
        this.tables = tables;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        for (BoastInput.RockTable t : tables) {
            regionBox.addItem("Rock region " + t.region);
        }
        regionBox.setToolTipText("Rock region whose curves are shown");
        cbAll.setToolTipText("Draw the curves of every rock region in the same plots");
        cbKro.setToolTipText("Oil relative permeability in the water-oil system, versus oil saturation");
        cbKrw.setToolTipText("Water relative permeability, versus water saturation");
        cbKrg.setToolTipText("Gas relative permeability, versus gas saturation");
        cbKrog.setToolTipText("Oil relative permeability in the gas-oil system, versus oil saturation");
        cbPcow.setToolTipText("Water-oil capillary pressure (psi), versus water saturation");
        cbPcgo.setToolTipText("Gas-oil capillary pressure (psi), versus gas saturation");

        JPanel top = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT));
        top.add(new JLabel("Region:"));
        top.add(regionBox);
        top.add(cbAll);
        top.add(cbKro);
        top.add(cbKrw);
        top.add(cbKrg);
        top.add(cbKrog);
        top.add(cbPcow);
        top.add(cbPcgo);
        JButton open = new JButton("Open file...");
        open.setToolTipText("Read the curves from another BOAST input (.SIM) or output (.OUT) file");
        open.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                chooseFile();
            }
        });
        top.add(open);
        JButton save = new JButton("Save figure...");
        save.setToolTipText("Save the two plots in one high-resolution PNG image");
        save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                saveFigure();
            }
        });
        top.add(save);
        java.awt.event.ActionListener refresh = new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                rebuild();
            }
        };
        regionBox.addActionListener(refresh);
        for (JCheckBox c : new JCheckBox[]{cbAll, cbKro, cbKrw, cbKrg, cbKrog, cbPcow, cbPcgo}) {
            c.addActionListener(refresh);
        }
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(chartArea, BorderLayout.CENTER);
        rebuild();
        setPreferredSize(new Dimension(1000, 760));
        pack();
        setLocationRelativeTo(null);
    }

    private void chooseFile() {
        JFileChooser fc = new JFileChooser(Tough2Viewer.dataobj.get_WorkingPath());
        fc.setDialogTitle("Open a BOAST input (.SIM) or output (.OUT) file");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            if (open(fc.getSelectedFile())) {
                dispose();
            }
        }
    }

    private void rebuild() {
        chartArea.removeAll();
        XYSeriesCollection kr = new XYSeriesCollection();
        XYSeriesCollection pc = new XYSeriesCollection();
        List<int[]> krInfo = new ArrayList<int[]>();
        List<int[]> pcInfo = new ArrayList<int[]>();
        int sel = regionBox.getSelectedIndex();
        int npoints = 0;
        for (int r = 0; r < tables.size(); r++) {
            if (!cbAll.isSelected() && r != sel) {
                continue;
            }
            BoastInput.RockTable t = tables.get(r);
            npoints = Math.max(npoints, t.sat.length);
            String suffix = cbAll.isSelected() ? " (region " + t.region + ")" : "";
            add(kr, krInfo, cbKro, "kro" + suffix, t.sat, t.kro, KRO, r);
            add(kr, krInfo, cbKrw, "krw" + suffix, t.sat, t.krw, KRW, r);
            add(kr, krInfo, cbKrg, "krg" + suffix, t.sat, t.krg, KRG, r);
            add(kr, krInfo, cbKrog, "krog" + suffix, t.sat, t.krog, KROG, r);
            add(pc, pcInfo, cbPcow, "Pcow" + suffix, t.sat, t.pcow, PCOW, r);
            add(pc, pcInfo, cbPcgo, "Pcgo" + suffix, t.sat, t.pcgo, PCGO, r);
        }
        boolean markers = npoints <= 30;
        chartKr = style(ChartFactory.createXYLineChart("Relative permeability", "Phase saturation, S (fraction)", "Relative permeability, k_r (-)",
                kr, PlotOrientation.VERTICAL, true, true, false), krInfo, true, markers);
        chartPc = style(ChartFactory.createXYLineChart("Capillary pressure", "Phase saturation, S (fraction)", "Capillary pressure, P_c (psi)",
                pc, PlotOrientation.VERTICAL, true, true, false), pcInfo, false, markers);
        chartArea.add(new T2VChartPanel(chartKr));
        chartArea.add(new T2VChartPanel(chartPc));
        chartArea.revalidate();
        chartArea.repaint();
    }

    private static void add(XYSeriesCollection c, List<int[]> info, JCheckBox on, String name, double[] x, double[] y, int type, int region) {
        if (!on.isSelected()) {
            return;
        }
        XYSeries s = new XYSeries(name);
        for (int i = 0; i < x.length; i++) {
            s.add(x[i], y[i]);
        }
        c.addSeries(s);
        info.add(new int[]{type, region});
    }

    private static Shape marker(int type) {
        double d = 7;
        switch (type % 4) {
            case 0:
                return new Ellipse2D.Double(-d / 2, -d / 2, d, d);
            case 1:
                return new Rectangle2D.Double(-d / 2, -d / 2, d, d);
            case 2: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(0, -d / 2 - 0.5);
                p.lineTo(d / 2 + 0.5, d / 2);
                p.lineTo(-d / 2 - 0.5, d / 2);
                p.closePath();
                return p;
            }
            default: {
                Path2D.Double p = new Path2D.Double();
                p.moveTo(0, -d / 2 - 1);
                p.lineTo(d / 2 + 1, 0);
                p.lineTo(0, d / 2 + 1);
                p.lineTo(-d / 2 - 1, 0);
                p.closePath();
                return p;
            }
        }
    }

    private Color colourOf(int type, int region) {
        if (cbAll.isSelected()) {
            return PALETTE[region % PALETTE.length];//one colour for each region
        }
        switch (type) {//one colour for each phase: water blue, oil green, gas orange
            case KRW:
            case PCOW:
                return PALETTE[0];
            case KRG:
            case PCGO:
                return PALETTE[1];
            default:
                return PALETTE[2];
        }
    }

    private static float[] dashOf(int type) {
        switch (type) {
            case KROG:
            case PCGO:
                return new float[]{9f, 5f};
            case KRW:
                return cbAllDash;
            case KRG:
                return new float[]{2f, 4f};
            default:
                return null;
        }
    }
    private static final float[] cbAllDash = null;

    /** Scientific style: white background, light grid, colour-blind safe colours, line styles and markers that tell the curves apart. */
    private JFreeChart style(JFreeChart chart, List<int[]> info, boolean kr, boolean markers) {
        Font titleFont = new Font(Font.SANS_SERIF, Font.BOLD, 16);
        Font labelFont = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        Font tickFont = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
        chart.setBackgroundPaint(Color.WHITE);
        chart.setAntiAlias(true);
        chart.getTitle().setFont(titleFont);
        chart.getTitle().setPaint(Color.BLACK);
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlinePaint(Color.BLACK);
        plot.setOutlineStroke(new BasicStroke(1.2f));
        plot.setDomainGridlinePaint(new Color(205, 205, 205));
        plot.setRangeGridlinePaint(new Color(205, 205, 205));
        BasicStroke grid = new BasicStroke(0.7f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{3f, 3f}, 0f);
        plot.setDomainGridlineStroke(grid);
        plot.setRangeGridlineStroke(grid);
        NumberAxis x = (NumberAxis) plot.getDomainAxis();
        NumberAxis y = (NumberAxis) plot.getRangeAxis();
        for (NumberAxis a : new NumberAxis[]{x, y}) {
            a.setLabelFont(labelFont);
            a.setTickLabelFont(tickFont);
            a.setAxisLinePaint(Color.BLACK);
            a.setAxisLineStroke(new BasicStroke(1.2f));
            a.setTickMarkPaint(Color.BLACK);
            a.setTickMarkStroke(new BasicStroke(1.2f));
            a.setLabelPaint(Color.BLACK);
            a.setTickLabelPaint(Color.BLACK);
        }
        x.setRange(0.0, 1.0);
        x.setTickUnit(new NumberTickUnit(0.1, new java.text.DecimalFormat("0.0")));
        if (kr) {
            y.setRange(-0.02, 1.02);
            y.setTickUnit(new NumberTickUnit(0.1, new java.text.DecimalFormat("0.0")));
        } else {
            double max = 0;
            XYSeriesCollection ds = (XYSeriesCollection) plot.getDataset();
            for (int i = 0; i < ds.getSeriesCount(); i++) {
                for (int j = 0; j < ds.getItemCount(i); j++) {
                    max = Math.max(max, Math.abs(ds.getYValue(i, j)));
                }
            }
            plot.addRangeMarker(new ValueMarker(0.0, Color.GRAY, new BasicStroke(1.0f)));
            if (max == 0) {//no capillary pressure: a readable empty plot instead of an axis with a single tick
                y.setRange(-1.0, 1.0);
                y.setTickUnit(new NumberTickUnit(0.5, new java.text.DecimalFormat("0.0")));
                org.jfree.chart.annotations.XYTextAnnotation note = new org.jfree.chart.annotations.XYTextAnnotation(
                        "Capillary pressure is zero in the plotted curves", 0.5, 0.5);
                note.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 14));
                note.setPaint(new Color(90, 90, 90));
                plot.addAnnotation(note);
            } else {
                y.setAutoRangeIncludesZero(true);
                y.setAutoRangeMinimumSize(1e-9);
                y.setNumberFormatOverride(new java.text.DecimalFormat(max >= 1e5 || max < 1e-2 ? "0.0##E0" : "#,##0.0##"));
                y.setUpperMargin(0.06);
                y.setLowerMargin(0.06);
            }
        }
        XYLineAndShapeRenderer rd = new XYLineAndShapeRenderer(true, markers);
        for (int i = 0; i < info.size(); i++) {
            int type = info.get(i)[0];
            int region = info.get(i)[1];
            float[] dash = dashOf(type);
            if (cbAll.isSelected()) {//the colour is the region: the line style is the curve
                dash = type == KRW ? new float[]{6f, 3f} : dash;
            }
            rd.setSeriesPaint(i, colourOf(type, region));
            rd.setSeriesStroke(i, new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
            rd.setSeriesShape(i, marker(type));
            rd.setSeriesShapesFilled(i, false);
            rd.setSeriesShapesVisible(i, markers);
        }
        plot.setRenderer(rd);
        LegendTitle lg = chart.getLegend();
        if (lg != null) {
            lg.setItemFont(tickFont);
            lg.setPosition(RectangleEdge.BOTTOM);
            lg.setFrame(new org.jfree.chart.block.LineBorder(new Color(160, 160, 160), new BasicStroke(0.8f), new org.jfree.ui.RectangleInsets(2, 4, 2, 4)));
            lg.setBackgroundPaint(Color.WHITE);
        }
        return chart;
    }

    private void saveFigure() {
        if (chartKr == null || chartPc == null) {
            return;
        }
        JFileChooser fc = new JFileChooser(Tough2Viewer.dataobj == null ? null : new File(Tough2Viewer.dataobj.get_WorkingPath()));
        fc.setDialogTitle("Save the figure");
        fc.setSelectedFile(new File("BOAST_curves.png"));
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
            int w = 2000;
            int h = 1100;
            BufferedImage a = chartKr.createBufferedImage(w, h);
            BufferedImage b = chartPc.createBufferedImage(w, h);
            BufferedImage all = new BufferedImage(w, 2 * h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = all.createGraphics();
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, w, 2 * h);
            g.drawImage(a, 0, 0, null);
            g.drawImage(b, 0, h, null);
            g.dispose();
            javax.imageio.ImageIO.write(all, "png", f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The figure could not be saved.\n" + ex.getMessage(), "Save the figure", JOptionPane.ERROR_MESSAGE);
        }
    }
}
