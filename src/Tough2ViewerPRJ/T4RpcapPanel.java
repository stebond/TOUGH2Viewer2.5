package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

/**
 * Guided editor of the RPCAP block: the functions of relative permeability (IRP) and capillary pressure (ICP)
 * available for the EOS module, their parameters and the curves as a function of the liquid and of the gas saturation.
 */
public class T4RpcapPanel implements EditT4Frame.GuidedEditor {

    private static final int NPOINTS = 201;
    /** Size of the text of the charts: set by the editor window. */
    static int chartFont = 14;

    private final String eos;
    private final Runnable changed;
    private final JPanel root = new JPanel(new BorderLayout());
    private final JComboBox<T4Curves.Func> irpBox = new JComboBox<T4Curves.Func>();
    private final JComboBox<T4Curves.Func> icpBox = new JComboBox<T4Curves.Func>();
    private final JLabel irpDesc = new JLabel(" ");
    private final JLabel icpDesc = new JLabel(" ");
    private final JPanel irpParams = new JPanel(new GridBagLayout());
    private final JPanel icpParams = new JPanel(new GridBagLayout());
    private final Map<Integer, String> irpValues = new HashMap<Integer, String>();
    private final Map<Integer, String> icpValues = new HashMap<Integer, String>();
    private final List<JTextField> irpFields = new ArrayList<JTextField>();
    private final List<JTextField> icpFields = new ArrayList<JTextField>();
    private final ChartPanel[] charts = new ChartPanel[4];
    private T4Curves.Func irpShown = null;
    private T4Curves.Func icpShown = null;
    private boolean loading = false;
    private String origState = "";

    public T4RpcapPanel(Runnable changed, String eos) {
        this.changed = changed;
        this.eos = eos;
        for (T4Curves.Func f : T4Curves.available(T4Curves.IRP, eos)) {
            irpBox.addItem(f);
        }
        for (T4Curves.Func f : T4Curves.available(T4Curves.ICP, eos)) {
            icpBox.addItem(f);
        }
        JPanel top = new JPanel(new GridLayout(1, 2, 8, 0));
        JButton irpDef = new JButton("Load typical values");
        irpDef.setToolTipText("Replace the parameters with typical values of this function");
        irpDef.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                applyDefaults(true);
                rebuild(true);
                changed.run();
            }
        });
        JButton icpDef = new JButton("Load typical values");
        icpDef.setToolTipText("Replace the parameters with typical values of this function");
        icpDef.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                applyDefaults(false);
                rebuild(false);
                changed.run();
            }
        });
        top.add(section("Relative permeability function (IRP) - record RPCAP.1", irpBox, irpDesc, irpParams, irpDef));
        top.add(section("Capillary pressure function (ICP) - record RPCAP.2", icpBox, icpDesc, icpParams, icpDef));
        JPanel grid = new JPanel(new GridLayout(2, 2, 6, 6));
        for (int i = 0; i < 4; i++) {
            charts[i] = new ChartPanel(emptyChart());
            grid.add(charts[i]);
        }
        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(top), grid);
        sp.setResizeWeight(0.4);
        sp.setDividerLocation(300);
        root.add(sp, BorderLayout.CENTER);
        irpBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!loading) {
                    rememberValues();
                    applyDefaults(true);
                    rebuild(true);
                    changed.run();
                }
            }
        });
        icpBox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (!loading) {
                    rememberValues();
                    applyDefaults(false);
                    rebuild(false);
                    changed.run();
                }
            }
        });
    }

    /** Puts the typical values of the selected function in the parameters (the old ones belong to another function). */
    private void applyDefaults(boolean rp) {
        T4Curves.Func f = rp ? currentIrp() : currentIcp();
        Map<Integer, String> vals = rp ? irpValues : icpValues;
        if (f == null) {
            return;
        }
        for (int k = 0; k < f.index.size(); k++) {
            vals.put(f.index.get(k), k < f.defaults.size() ? f.defaults.get(k) : "");
        }
    }

    private JPanel section(String title, JComboBox<T4Curves.Func> box, JLabel desc, JPanel params, JButton def) {
        JPanel p = new JPanel(new BorderLayout(4, 4));
        p.setBorder(BorderFactory.createTitledBorder(title));
        JPanel n = new JPanel(new BorderLayout(4, 4));
        n.add(box, BorderLayout.NORTH);
        n.add(desc, BorderLayout.CENTER);
        n.add(def, BorderLayout.SOUTH);
        p.add(n, BorderLayout.NORTH);
        p.add(params, BorderLayout.CENTER);
        return p;
    }

    private static JFreeChart emptyChart() {
        return ChartFactory.createXYLineChart("", "", "", new XYSeriesCollection(), PlotOrientation.VERTICAL, false, false, false);
    }

    public JComponent component() {
        return root;
    }

    // ------------------------------------------------------------------ loading and saving
    public boolean load(T4Input.Block b) {
        if (b.lines.size() < 2 || b.lines.get(0).contains(",") || b.lines.get(1).contains(",")
                || b.lines.get(0).contains("//") || b.lines.get(1).contains("//")) {
            return false;
        }
        int irp, icp;
        try {
            irp = Integer.parseInt(EditT4Frame.get(b.lines.get(0), 0, 5));
            icp = Integer.parseInt(EditT4Frame.get(b.lines.get(1), 0, 5));
        } catch (NumberFormatException e) {
            return false;
        }
        loading = true;
        irpValues.clear();
        icpValues.clear();
        for (int i = 0; i < 11; i++) {
            irpValues.put(i, EditT4Frame.get(b.lines.get(0), 10 + 10 * i, 20 + 10 * i));
        }
        for (int i = 0; i < 14; i++) {
            icpValues.put(i, EditT4Frame.get(b.lines.get(1), 10 + 10 * i, 20 + 10 * i));
        }
        if (!select(irpBox, T4Curves.IRP, irp) || !select(icpBox, T4Curves.ICP, icp)) {
            loading = false;
            return false;
        }
        rebuild(true);
        rebuild(false);
        loading = false;
        updateCharts();
        origState = state();
        return true;
    }

    private boolean select(JComboBox<T4Curves.Func> box, Map<Integer, T4Curves.Func> all, int id) {
        T4Curves.Func f = all.get(id);
        if (f == null) {
            return false;
        }
        boolean found = false;
        for (int i = 0; i < box.getItemCount(); i++) {
            if (box.getItemAt(i).id == id) {
                found = true;
            }
        }
        if (!found) {
            box.addItem(f);//the file uses a function that is not listed for this EOS: it is kept
        }
        box.setSelectedItem(f);
        return true;
    }

    private void rememberValues() {
        //the fields belong to the function shown before the change of the selection
        for (int k = 0; irpShown != null && k < irpFields.size() && k < irpShown.index.size(); k++) {
            irpValues.put(irpShown.index.get(k), irpFields.get(k).getText().trim());
        }
        for (int k = 0; icpShown != null && k < icpFields.size() && k < icpShown.index.size(); k++) {
            icpValues.put(icpShown.index.get(k), icpFields.get(k).getText().trim());
        }
    }

    T4Curves.Func currentIrp() {
        return (T4Curves.Func) irpBox.getSelectedItem();
    }

    T4Curves.Func currentIcp() {
        return (T4Curves.Func) icpBox.getSelectedItem();
    }

    private void rebuild(boolean rp) {
        T4Curves.Func f = rp ? currentIrp() : currentIcp();
        JPanel p = rp ? irpParams : icpParams;
        List<JTextField> fields = rp ? irpFields : icpFields;
        Map<Integer, String> vals = rp ? irpValues : icpValues;
        p.removeAll();
        fields.clear();
        if (rp) {
            irpShown = f;
        } else {
            icpShown = f;
        }
        if (f == null) {
            return;
        }
        (rp ? irpDesc : icpDesc).setText("<html>" + f.desc + (f.drawable ? "" : "<br><b>The curves of this function are not drawn.</b>") + "</html>");
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        DocumentListener dl = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                edited();
            }

            public void removeUpdate(DocumentEvent e) {
                edited();
            }

            public void changedUpdate(DocumentEvent e) {
                edited();
            }
        };
        if (f.index.isEmpty()) {
            c.gridy = 0;
            p.add(new JLabel("This function has no parameters."), c);
        }
        for (int k = 0; k < f.index.size(); k++) {
            JTextField tf = new JTextField(9);
            String v = vals.get(f.index.get(k));
            tf.setText(v == null ? "" : v);
            tf.setToolTipText(f.pdesc.get(k));
            tf.getDocument().addDocumentListener(dl);
            fields.add(tf);
            c.gridy = k;
            c.gridx = 0;
            c.weightx = 0;
            p.add(new JLabel(f.pname.get(k)), c);
            c.gridx = 1;
            p.add(tf, c);
            c.gridx = 2;
            c.weightx = 1;
            p.add(new JLabel("<html>" + f.pdesc.get(k) + "</html>"), c);
        }
        p.revalidate();
        p.repaint();
        if (!loading) {
            updateCharts();
        }
    }

    private void edited() {
        if (loading) {
            return;
        }
        updateCharts();
        changed.run();
    }

    private String state() {
        StringBuilder sb = new StringBuilder();
        sb.append(currentIrp().id);
        for (JTextField t : irpFields) {
            sb.append('|').append(t.getText().trim());
        }
        sb.append('#').append(currentIcp().id);
        for (JTextField t : icpFields) {
            sb.append('|').append(t.getText().trim());
        }
        return sb.toString();
    }

    public void commit(T4Input.Block b) {
        if (state().equals(origState)) {
            return;
        }
        b.lines.set(0, build(b.lines.get(0), currentIrp(), irpFields));
        b.lines.set(1, build(b.lines.get(1), currentIcp(), icpFields));
        origState = state();
    }

    private String build(String old, T4Curves.Func f, List<JTextField> fields) {
        int oldId = 0;
        try {
            oldId = Integer.parseInt(EditT4Frame.get(old, 0, 5));
        } catch (NumberFormatException e) {
        }
        String line = oldId == f.id ? old : "";//if the function changed the old parameters are not valid
        line = EditT4Frame.put(line, 0, 5, String.valueOf(f.id), true, "function number");
        for (int k = 0; k < fields.size(); k++) {
            String v = fields.get(k).getText().trim();
            int idx = f.index.get(k);
            EditT4Frame.check(v, 'd', f.pname.get(k));
            line = EditT4Frame.put(line, 10 + 10 * idx, 20 + 10 * idx, v, true, f.pname.get(k));
        }
        return line;
    }

    // ------------------------------------------------------------------ curves
    private static double[] values(List<JTextField> fields, T4Curves.Func f, int n) {
        double[] a = new double[n];
        for (int k = 0; k < fields.size(); k++) {
            String t = fields.get(k).getText().trim();
            double x = 0;
            if (!t.isEmpty()) {
                try {
                    x = Double.parseDouble(t.replace('d', 'e').replace('D', 'E'));
                } catch (NumberFormatException e) {
                    x = 0;
                }
            }
            int idx = f.index.get(k);
            if (idx < n) {
                a[idx] = x;
            }
        }
        return a;
    }

    private void updateCharts() {
        T4Curves.Func fi = currentIrp();
        T4Curves.Func fc = currentIcp();
        if (fi == null || fc == null) {
            return;
        }
        double[] rp = values(irpFields, fi, 11);
        double[] cp = values(icpFields, fc, 14);
        XYSeries krlSl = new XYSeries("krl (liquid)");
        XYSeries krgSl = new XYSeries("krg (gas)");
        XYSeries krlSg = new XYSeries("krl (liquid)");
        XYSeries krgSg = new XYSeries("krg (gas)");
        XYSeries pcSl = new XYSeries("Pc");
        XYSeries pcSg = new XYSeries("Pc");
        for (int i = 0; i < NPOINTS; i++) {
            double sl = (double) i / (NPOINTS - 1);
            if (fi.drawable) {
                double[] k = T4Curves.kr(fi.id, rp, cp, sl);
                if (k != null) {
                    krlSl.add(sl, k[0]);
                    krgSl.add(sl, k[1]);
                    krlSg.add(1 - sl, k[0]);
                    krgSg.add(1 - sl, k[1]);
                }
            }
            if (fc.drawable) {
                double p = T4Curves.pc(fc.id, cp, rp, sl);
                if (!Double.isNaN(p) && !Double.isInfinite(p) && Math.abs(p) < 1e30) {
                    pcSl.add(sl, p);
                    pcSg.add(1 - sl, p);
                }
            }
        }
        setChart(0, "kr as a function of the liquid saturation", "Sliq", "kr", krlSl, krgSl, fi.drawable);
        setChart(1, "kr as a function of the gas saturation", "Sgas", "kr", krlSg, krgSg, fi.drawable);
        setChart(2, "Pc as a function of the liquid saturation", "Sliq", "Pc (Pa)", pcSl, null, fc.drawable);
        setChart(3, "Pc as a function of the gas saturation", "Sgas", "Pc (Pa)", pcSg, null, fc.drawable);
    }

    private void setChart(int i, String title, String x, String y, XYSeries s1, XYSeries s2, boolean drawable) {
        XYSeriesCollection ds = new XYSeriesCollection();
        ds.addSeries(s1);
        if (s2 != null) {
            ds.addSeries(s2);
        }
        String ttl = !drawable ? title + " (not drawn)" : (s1.getItemCount() == 0 ? title + " (check the parameters)" : title);
        JFreeChart ch = ChartFactory.createXYLineChart(ttl, x, y, ds, PlotOrientation.VERTICAL, s2 != null, false, false);
        ch.getXYPlot().getDomainAxis().setRange(0, 1);
        if (s2 != null) {
            ch.getXYPlot().getRangeAxis().setRange(-0.02, 1.02);
        }
        java.awt.Font tf = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.BOLD, chartFont);
        java.awt.Font af = new java.awt.Font(java.awt.Font.SANS_SERIF, java.awt.Font.PLAIN, chartFont);
        ch.getTitle().setFont(tf);
        ch.getXYPlot().getDomainAxis().setLabelFont(af);
        ch.getXYPlot().getDomainAxis().setTickLabelFont(af);
        ch.getXYPlot().getRangeAxis().setLabelFont(af);
        ch.getXYPlot().getRangeAxis().setTickLabelFont(af);
        if (ch.getLegend() != null) {
            ch.getLegend().setItemFont(af);
        }
        ch.getXYPlot().getRenderer().setSeriesStroke(0, new java.awt.BasicStroke(2.5f));
        if (s2 != null) {
            ch.getXYPlot().getRenderer().setSeriesStroke(1, new java.awt.BasicStroke(2.5f));
        }
        charts[i].setChart(ch);
    }

    /** Draws again the charts (for instance after a change of the size of the text). */
    public void refreshCharts() {
        updateCharts();
    }
}
