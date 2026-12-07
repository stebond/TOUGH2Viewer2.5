package Tough2ViewerPRJ;

import java.awt.BorderLayout;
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
import org.jfree.chart.plot.PlotOrientation;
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
    private final JPanel chartArea = new JPanel(new GridLayout(2, 1));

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
        int sel = regionBox.getSelectedIndex();
        for (int r = 0; r < tables.size(); r++) {
            if (!cbAll.isSelected() && r != sel) {
                continue;
            }
            BoastInput.RockTable t = tables.get(r);
            String suffix = cbAll.isSelected() ? " (region " + t.region + ")" : "";
            add(kr, cbKro, "kro" + suffix, t.sat, t.kro);
            add(kr, cbKrw, "krw" + suffix, t.sat, t.krw);
            add(kr, cbKrg, "krg" + suffix, t.sat, t.krg);
            add(kr, cbKrog, "krog" + suffix, t.sat, t.krog);
            add(pc, cbPcow, "Pcow" + suffix, t.sat, t.pcow);
            add(pc, cbPcgo, "Pcgo" + suffix, t.sat, t.pcgo);
        }
        chartArea.add(panel("Relative permeability", "Saturation of the phase (fraction)", "kr", kr));
        chartArea.add(panel("Capillary pressure", "Saturation of the phase (fraction)", "Pc (psi)", pc));
        chartArea.revalidate();
        chartArea.repaint();
    }

    private static void add(XYSeriesCollection c, JCheckBox on, String name, double[] x, double[] y) {
        if (!on.isSelected()) {
            return;
        }
        XYSeries s = new XYSeries(name);
        for (int i = 0; i < x.length; i++) {
            s.add(x[i], y[i]);
        }
        c.addSeries(s);
    }

    private static T2VChartPanel panel(String title, String xl, String yl, XYSeriesCollection data) {
        JFreeChart chart = ChartFactory.createXYLineChart(title, xl, yl, data, PlotOrientation.VERTICAL, true, true, false);
        return new T2VChartPanel(chart);
    }
}
