package Tough2ViewerPRJ;

import java.awt.*;
import java.awt.event.*;
import java.util.List;
import javax.swing.*;

/**
 * Settings window for the pathlines imported from TOUGH2Path (VTP files).
 * One instance is shared by the Legacy and the Beta 3D Block Model windows;
 * every change is applied to both of them.
 */
public class PathLinesDialog extends JDialog {

    private static PathLinesDialog instance;

    private static final String SOLID = "Solid colour (one per file)";

    private final JCheckBox visible = new JCheckBox("Show pathlines");
    private final JComboBox<String> colorBy = new JComboBox<String>();
    private final JCheckBox autoRange = new JCheckBox("Automatic range", true);
    private final JTextField minField = new JTextField(9);
    private final JTextField maxField = new JTextField(9);
    private final JSpinner width = new JSpinner(new SpinnerNumberModel(1.5, 0.5, 10.0, 0.5));
    private final JLabel info = new JLabel(" ");
    private final JCheckBox vectors = new JCheckBox("Show vectors (cones along the pathlines)", true);
    private final JCheckBox coneAuto = new JCheckBox("Automatic size and distance", true);
    private final JTextField coneLength = new JTextField(9);
    private final JTextField coneRadius = new JTextField(9);
    private final JTextField coneSpacing = new JTextField(9);
    private final JCheckBox coneSame = new JCheckBox("Same colour as the pathline", true);
    private final JButton coneColor = new JButton("      ");
    private final JLabel legend = new JLabel(" ");
    private boolean updating = false;

    /** Closes the shared window (the model has been closed): the next call of open creates a new one. */
    public static void closeShared() {
        if (instance != null) {
            instance.dispose();
            instance = null;
        }
    }

    /** Opens (or brings to front) the shared window. */
    public static void open(Component parent) {
        if (!Tough2Viewer.dataobj.get_dataLoaded()) {
            JOptionPane.showMessageDialog(parent, "Load a model first.", "Pathlines", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (instance == null) {
            Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
            if (w == null && parent instanceof Window) {
                w = (Window) parent;
            }
            instance = new PathLinesDialog(w);
        }
        instance.reload();
        instance.setVisible(true);
        instance.toFront();
    }

    private PathLinesDialog(Window owner) {
        super(owner);
        setTitle("Pathlines");
        setDefaultCloseOperation(HIDE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        int r = 0;

        c.gridx = 0; c.gridy = r++; c.gridwidth = 3;
        p.add(visible, c);

        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Colour by"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(colorBy, c); r++;

        c.gridwidth = 3; c.gridx = 0; c.gridy = r++; p.add(autoRange, c);

        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Minimum"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(minField, c); r++;
        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Maximum"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(maxField, c); r++;

        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Line width (pixels)"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(width, c); r++;

        c.gridwidth = 3; c.gridx = 0; c.gridy = r++; p.add(new JSeparator(), c);
        c.gridy = r++; p.add(vectors, c);
        c.gridy = r++; p.add(coneAuto, c);
        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Cone length"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(coneLength, c); r++;
        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Cone radius"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(coneRadius, c); r++;
        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(new JLabel("Distance between cones"), c);
        c.gridx = 1; c.gridwidth = 2; p.add(coneSpacing, c); r++;
        c.gridwidth = 1; c.gridy = r; c.gridx = 0; p.add(coneSame, c);
        c.gridx = 1; c.gridwidth = 2; p.add(coneColor, c); r++;
        c.gridwidth = 3; c.gridx = 0; c.gridy = r++; p.add(new JLabel("Lengths in the units of the model; the cones point where the flow goes"), c);

        c.gridwidth = 3; c.gridx = 0; c.gridy = r++; p.add(legend, c);
        c.gridy = r++; p.add(info, c);

        JButton apply = new JButton("Apply");
        JButton add = new JButton("Add files...");
        JButton clear = new JButton("Remove all pathlines");
        JButton close = new JButton("Close");
        JPanel b = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        b.add(add);
        b.add(clear);
        b.add(apply);
        b.add(close);
        c.gridy = r++; p.add(b, c);

        setContentPane(p);

        apply.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { apply(); }
        });
        close.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { setVisible(false); }
        });
        add.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                PathLinesImporter.importFiles(PathLinesDialog.this);
                reload();
            }
        });
        clear.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Tough2Viewer.dataobj.pathLines.clear();
                Tough2Viewer.dataobj.pathColorKey = null;
                Tough2Viewer.dataobj.pathRange = null;
                PathLinesImporter.refresh3D();
                reload();
            }
        });
        // changes of the main controls are applied immediately
        ActionListener live = new ActionListener() {
            public void actionPerformed(ActionEvent e) { if (!updating) apply(); }
        };
        visible.addActionListener(live);
        colorBy.addActionListener(live);
        autoRange.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!updating) { enableRange(); apply(); }
            }
        });
        vectors.addActionListener(live);
        coneAuto.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!updating) { showCone(Tough2Viewer.dataobj); enableCone(); apply(); }
            }
        });
        coneSame.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!updating) { enableCone(); apply(); }
            }
        });
        coneColor.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                java.awt.Color col = JColorChooser.showDialog(PathLinesDialog.this, "Colour of the cones", Tough2Viewer.dataobj.pathConeColor);
                if (col != null) {
                    Tough2Viewer.dataobj.pathConeColor = col;
                    coneColor.setBackground(col);
                    if (!updating) apply();
                }
            }
        });
        width.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) { if (!updating) apply(); }
        });
        pack();
        setLocationRelativeTo(owner);
    }

    private void enableCone() {
        boolean manual = !coneAuto.isSelected();
        coneLength.setEnabled(manual);
        coneRadius.setEnabled(manual);
        coneSpacing.setEnabled(manual);
        coneColor.setEnabled(!coneSame.isSelected());
    }

    /** Shows the sizes of the cones: the automatic ones, or the ones typed by the user. */
    private void showCone(GlobalVariables gv) {
        double[] a = PathLines3D.autoCone();
        boolean auto = coneAuto.isSelected();
        coneLength.setText(num(auto || gv.pathConeLength <= 0 ? a[0] : gv.pathConeLength));
        coneRadius.setText(num(auto || gv.pathConeRadius <= 0 ? a[1] : gv.pathConeRadius));
        coneSpacing.setText(num(auto || gv.pathConeSpacing <= 0 ? a[2] : gv.pathConeSpacing));
    }

    private static String num(double v) {
        return Double.toString(Math.round(v * 1e4) / 1e4);
    }

    private void enableRange() {
        boolean manual = !autoRange.isSelected() && colorBy.getSelectedIndex() > 0;
        minField.setEnabled(manual);
        maxField.setEnabled(manual);
        autoRange.setEnabled(colorBy.getSelectedIndex() > 0);
    }

    /** Fills the controls from the current state of the global data. */
    private void reload() {
        GlobalVariables gv = Tough2Viewer.dataobj;
        updating = true;
        try {
            List<PathLineData> files = gv.pathLines;
            colorBy.removeAllItems();
            colorBy.addItem(SOLID);
            if (!files.isEmpty()) {
                for (String n : PathLineData.commonColorNames(files)) {
                    colorBy.addItem(n);
                }
            }
            colorBy.setSelectedItem(gv.pathColorKey == null ? SOLID : gv.pathColorKey);
            if (colorBy.getSelectedItem() == null) colorBy.setSelectedIndex(0);
            visible.setSelected(gv.pathVisible);
            width.setValue((double) gv.pathLineWidth);
            autoRange.setSelected(gv.pathRange == null);
            showRange(gv);
            vectors.setSelected(gv.pathVectorsVisible);
            coneAuto.setSelected(gv.pathConeAuto);
            coneSame.setSelected(gv.pathConeSameColor);
            coneColor.setBackground(gv.pathConeColor);
            showCone(gv);
            enableCone();
            int nl = 0, np = 0;
            for (PathLineData f : files) { nl += f.nLines(); np += f.nPoints; }
            info.setText(files.isEmpty() ? "No pathlines loaded (use \"Add files...\")"
                    : files.size() + " file(s), " + nl + " lines, " + np + " points");
            enableRange();
        } finally {
            updating = false;
        }
    }

    private void showRange(GlobalVariables gv) {
        double[] rg = gv.pathRange;
        if (rg == null && gv.pathColorKey != null && !gv.pathLines.isEmpty()) {
            rg = PathLineData.range(gv.pathLines, gv.pathColorKey);
        }
        if (rg != null) {
            minField.setText(Double.toString(rg[0]));
            maxField.setText(Double.toString(rg[1]));
            legend.setText("Colours: blue (minimum) - cyan - green - yellow - red (maximum)");
        } else {
            minField.setText("");
            maxField.setText("");
            legend.setText(gv.pathColorKey == null ? "Each file is drawn in its own colour" : " ");
        }
    }

    /** Copies the controls to the global data and redraws both 3D windows. */
    private void apply() {
        GlobalVariables gv = Tough2Viewer.dataobj;
        Object sel = colorBy.getSelectedItem();
        gv.pathColorKey = (sel == null || SOLID.equals(sel)) ? null : sel.toString();
        gv.pathVisible = visible.isSelected();
        gv.pathLineWidth = ((Number) width.getValue()).floatValue();
        gv.pathVectorsVisible = vectors.isSelected();
        gv.pathConeAuto = coneAuto.isSelected();
        gv.pathConeSameColor = coneSame.isSelected();
        if (!coneAuto.isSelected()) {
            try {
                double l = Double.parseDouble(coneLength.getText().trim().replace(',', '.'));
                double rr = Double.parseDouble(coneRadius.getText().trim().replace(',', '.'));
                double sp = Double.parseDouble(coneSpacing.getText().trim().replace(',', '.'));
                if (l > 0 && rr > 0 && sp > 0) {
                    gv.pathConeLength = l;
                    gv.pathConeRadius = rr;
                    gv.pathConeSpacing = sp;
                } else {
                    JOptionPane.showMessageDialog(this, "Length, radius and distance of the cones must be greater than zero.", "Pathlines", JOptionPane.WARNING_MESSAGE);
                    gv.pathConeAuto = true;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Length, radius and distance of the cones must be numbers.", "Pathlines", JOptionPane.WARNING_MESSAGE);
                gv.pathConeAuto = true;
            }
        }
        gv.pathRange = null;
        if (gv.pathColorKey != null && !autoRange.isSelected()) {
            try {
                double lo = Double.parseDouble(minField.getText().trim().replace(',', '.'));
                double hi = Double.parseDouble(maxField.getText().trim().replace(',', '.'));
                if (hi > lo) {
                    gv.pathRange = new double[]{lo, hi};
                } else {
                    JOptionPane.showMessageDialog(this, "The maximum must be greater than the minimum.", "Pathlines", JOptionPane.WARNING_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Minimum and maximum must be numbers.", "Pathlines", JOptionPane.WARNING_MESSAGE);
            }
        }
        updating = true;
        try {
            if (gv.pathRange == null) autoRange.setSelected(true);
            coneAuto.setSelected(gv.pathConeAuto);
            showCone(gv);
            enableCone();
            showRange(gv);
            enableRange();
        } finally {
            updating = false;
        }
        PathLinesImporter.refresh3D();
    }
}
