package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Window to define the slice planes of a 3D model window (legacy: Action > Add planes; beta: toolbar button) and to manage the
 * planes already made: show or hide, opacity, edit, remove. The same window serves both 3D windows.
 */
final class SlicePlaneDialog extends JDialog {

    private static final String[] TYPES = {"Horizontal (Z = constant)", "Vertical along X (Y = constant)",
        "Vertical along Y (X = constant)", "User defined (point and normal vector)"};

    private final SlicePlaneLayer layer;
    private final JComboBox type = new JComboBox(TYPES);
    private final JLabel positionLabel = new JLabel("Z =");
    private final JTextField position = new JTextField(10);
    private final JTextField[] point = {new JTextField(8), new JTextField(8), new JTextField(8)};
    private final JTextField[] normal = {new JTextField(8), new JTextField(8), new JTextField(8)};
    private final JSpinner resolution = new JSpinner(new SpinnerNumberModel(120, SlicePlaneLayer.MIN_RESOLUTION, SlicePlaneLayer.MAX_RESOLUTION, 10));
    private final JSpinner resolution2 = new JSpinner(new SpinnerNumberModel(120, SlicePlaneLayer.MIN_RESOLUTION, SlicePlaneLayer.MAX_RESOLUTION, 10));
    private final JLabel resolutionLabel = new JLabel("Samples along X:");
    private final JLabel resolution2Label = new JLabel("Samples along Y:");
    private final JSlider opacity = new JSlider(5, 100, 100);
    private final JLabel opacityText = new JLabel("100 %");
    private final JCheckBox smooth = new JCheckBox("Smooth colors (interpolate between the blocks)");
    private final JButton add = new JButton("Add plane");
    private final JButton cancelEdit = new JButton("Cancel edit");
    private final JPanel list = new JPanel();
    private final JLabel status = new JLabel(" ");
    private int editIndex = -1;
    private boolean loading = false;

    private static final java.util.Map<SlicePlaneLayer, SlicePlaneDialog> OPEN = new java.util.HashMap<SlicePlaneLayer, SlicePlaneDialog>();

    /** Opens (or brings to the front) the window of the planes of a layer. */
    static void open(Component parent, SlicePlaneLayer layer) {
        open(parent, layer, -1);
    }

    /** As open, with the plane index loaded in the form to be edited (-1: a new plane). */
    static void open(Component parent, SlicePlaneLayer layer, int index) {
        if (layer == null) {
            return;
        }
        SlicePlaneDialog d = OPEN.get(layer);
        if (d == null || !d.isDisplayable()) {
            d = new SlicePlaneDialog(parent, layer);
            OPEN.put(layer, d);
        }
        if (index >= 0 && index < layer.planeCount()) {
            d.startEdit(index);
        }
        d.setVisible(true);
        d.toFront();
    }

    private SlicePlaneDialog(Component parent, SlicePlaneLayer layer) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), "Slice planes", ModalityType.MODELESS);
        this.layer = layer;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(12, 14, 10, 14));
        content.add(buildForm(), BorderLayout.NORTH);

        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        JPanel listHolder = new JPanel(new BorderLayout());
        listHolder.add(list, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(listHolder);
        scroll.setBorder(BorderFactory.createTitledBorder("Planes of the model"));
        scroll.setPreferredSize(new Dimension(560, 200));
        content.add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel(new BorderLayout(0, 6));
        status.setForeground(new java.awt.Color(90, 90, 90));
        south.add(status, BorderLayout.NORTH);
        JButton removeAll = new JButton("Remove all");
        removeAll.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                SlicePlaneDialog.this.layer.removeAll();
                cancelEdit();
            }
        });
        JButton close = new JButton("Close");
        close.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(removeAll);
        buttons.add(close);
        south.add(buttons, BorderLayout.SOUTH);
        content.add(south, BorderLayout.SOUTH);
        setContentPane(content);

        final Runnable follow = new Runnable() {
            public void run() {
                rebuildList();
            }
        };
        layer.addListener(follow);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                SlicePlaneDialog.this.layer.removeListener(follow);
            }
        });
        resetForm(SlicePlaneLayer.HORIZONTAL);
        rebuildList();
        pack();
        setLocationRelativeTo(parent);
    }

    // ------------------------------------------------------------------ form
    private JPanel buildForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("New plane"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 4, 3, 4);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Type:"), c);
        c.gridx = 1;
        c.gridwidth = 3;
        form.add(type, c);

        c.gridwidth = 1;
        c.gridx = 0;
        c.gridy = 1;
        form.add(positionLabel, c);
        c.gridx = 1;
        form.add(position, c);

        c.gridx = 0;
        c.gridy = 2;
        form.add(new JLabel("Point (x, y, z):"), c);
        for (int i = 0; i < 3; i++) {
            c.gridx = 1 + i;
            form.add(point[i], c);
        }
        c.gridx = 0;
        c.gridy = 3;
        form.add(new JLabel("Normal vector (nx, ny, nz):"), c);
        for (int i = 0; i < 3; i++) {
            c.gridx = 1 + i;
            form.add(normal[i], c);
        }

        c.gridx = 0;
        c.gridy = 4;
        form.add(resolutionLabel, c);
        c.gridx = 1;
        form.add(resolution, c);

        c.gridx = 0;
        c.gridy = 5;
        form.add(resolution2Label, c);
        c.gridx = 1;
        form.add(resolution2, c);

        c.gridx = 0;
        c.gridy = 6;
        form.add(new JLabel("Opacity:"), c);
        JPanel op = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        op.add(opacity);
        op.add(opacityText);
        c.gridx = 1;
        c.gridwidth = 3;
        form.add(op, c);

        c.gridx = 0;
        c.gridy = 7;
        c.gridwidth = 4;
        form.add(smooth, c);

        JPanel bt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bt.add(cancelEdit);
        bt.add(add);
        c.gridy = 8;
        c.fill = GridBagConstraints.HORIZONTAL;
        form.add(bt, c);

        //the labels change with the type of plane: they keep the width of the longest one, and the fields never get smaller than
        //their natural size, so the form does not change its shape (the fields disappeared when a label became longer than the window)
        String[] longest = {"Samples along the strike (horizontal):", "Samples along the dip (up the plane):", "Normal vector (nx, ny, nz):"};
        int w = 0;
        for (String t : longest) {
            resolutionLabel.setText(t);
            w = Math.max(w, resolutionLabel.getPreferredSize().width);
        }
        resolutionLabel.setText("Samples along X:");
        Dimension ld = new Dimension(w, resolutionLabel.getPreferredSize().height);
        resolutionLabel.setPreferredSize(ld);
        resolution2Label.setPreferredSize(ld);
        for (JTextField f : new JTextField[]{position, point[0], point[1], point[2], normal[0], normal[1], normal[2]}) {
            f.setMinimumSize(f.getPreferredSize());
        }
        resolution.setMinimumSize(resolution.getPreferredSize());
        resolution2.setMinimumSize(resolution2.getPreferredSize());
        type.setMinimumSize(type.getPreferredSize());

        type.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!loading) {
                    resetForm(type.getSelectedIndex());
                }
            }
        });
        opacity.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                opacityText.setText(opacity.getValue() + " %");
            }
        });
        add.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                apply();
            }
        });
        cancelEdit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                cancelEdit();
            }
        });
        getRootPane().setDefaultButton(add);
        return form;
    }

    private static String fmt(double v) {
        return new java.math.BigDecimal(v).round(new java.math.MathContext(8)).stripTrailingZeros().toPlainString();
    }

    private static double parse(JTextField f, String name) {
        try {
            double v = Double.parseDouble(f.getText().trim().replace(',', '.'));
            if (Double.isNaN(v) || Double.isInfinite(v)) {
                throw new NumberFormatException();
            }
            return v;
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " is not a number.");
        }
    }

    /** Fields for a plane type, with the plane through the middle of the model. */
    private void resetForm(int t) {
        loading = true;
        SlicePlaneLayer.Plane p = SlicePlaneLayer.defaultPlane(t);
        type.setSelectedIndex(t);
        fill(p);
        loading = false;
    }

    private void fill(SlicePlaneLayer.Plane p) {
        loading = true;
        type.setSelectedIndex(p.type);
        boolean user = p.type == SlicePlaneLayer.USER;
        positionLabel.setText(p.type == SlicePlaneLayer.HORIZONTAL ? "Z =" : p.type == SlicePlaneLayer.VERTICAL_ALONG_X ? "Y =" : "X =");
        position.setText(fmt(p.type == SlicePlaneLayer.HORIZONTAL ? p.point[2] : p.type == SlicePlaneLayer.VERTICAL_ALONG_X ? p.point[1] : p.point[0]));
        position.setEnabled(!user);
        positionLabel.setEnabled(!user);
        for (int i = 0; i < 3; i++) {
            point[i].setText(fmt(p.point[i]));
            normal[i].setText(fmt(p.normal[i]));
            point[i].setEnabled(user);
            normal[i].setEnabled(user);
        }
        resolution.setValue(p.resolution);
        resolution2.setValue(p.resolution2);
        resolutionLabel.setText(p.type == SlicePlaneLayer.HORIZONTAL || p.type == SlicePlaneLayer.VERTICAL_ALONG_X ? "Samples along X:"
                : p.type == SlicePlaneLayer.VERTICAL_ALONG_Y ? "Samples along Y:" : "Samples along the strike (horizontal):");
        resolution2Label.setText(p.type == SlicePlaneLayer.HORIZONTAL ? "Samples along Y:"
                : p.type == SlicePlaneLayer.USER ? "Samples along the dip (up the plane):" : "Samples vertically (Z):");
        opacity.setValue((int) Math.round(p.opacity * 100));
        smooth.setSelected(p.smooth);
        loading = false;
    }

    private void startEdit(int index) {
        editIndex = index;
        fill(layer.getPlane(index));
        add.setText("Update plane " + (index + 1));
        cancelEdit.setEnabled(true);
        status.setText("Editing plane " + (index + 1) + ".");
    }

    private void cancelEdit() {
        editIndex = -1;
        add.setText("Add plane");
        cancelEdit.setEnabled(false);
        resetForm(type.getSelectedIndex());
    }

    private void apply() {
        SlicePlaneLayer.Plane p = SlicePlaneLayer.defaultPlane(type.getSelectedIndex());
        try {
            switch (p.type) {
                case SlicePlaneLayer.HORIZONTAL:
                    p.point[2] = parse(position, "Z");
                    break;
                case SlicePlaneLayer.VERTICAL_ALONG_X:
                    p.point[1] = parse(position, "Y");
                    break;
                case SlicePlaneLayer.VERTICAL_ALONG_Y:
                    p.point[0] = parse(position, "X");
                    break;
                default:
                    String[] ax = {"x", "y", "z"};
                    for (int i = 0; i < 3; i++) {
                        p.point[i] = parse(point[i], "The point (" + ax[i] + ")");
                        p.normal[i] = parse(normal[i], "The normal vector (n" + ax[i] + ")");
                    }
                    if (p.normal[0] * p.normal[0] + p.normal[1] * p.normal[1] + p.normal[2] * p.normal[2] < 1e-24) {
                        throw new IllegalArgumentException("The normal vector cannot be zero.");
                    }
            }
        } catch (IllegalArgumentException ex) {
            status.setText(ex.getMessage());
            return;
        }
        try {
            ((JSpinner.DefaultEditor) resolution.getEditor()).commitEdit();
        } catch (java.text.ParseException ex) {
            //the last valid value is used
        }
        try {
            ((JSpinner.DefaultEditor) resolution2.getEditor()).commitEdit();
        } catch (java.text.ParseException ex) {
            //the last valid value is used
        }
        p.resolution = ((Number) resolution.getValue()).intValue();
        p.resolution2 = ((Number) resolution2.getValue()).intValue();
        p.opacity = opacity.getValue() / 100.0;
        p.smooth = smooth.isSelected();
        SlicePlaneLayer.applyVisibilityAll(true);//a new plane is shown
        if (editIndex >= 0 && editIndex < layer.planeCount()) {
            layer.updatePlane(editIndex, p);
            status.setText("Plane " + (editIndex + 1) + " updated.");
            cancelEdit();
        } else if (layer.addPlane(p) < 0) {
            status.setText("At most " + SlicePlaneLayer.MAX_PLANES + " planes.");
        } else {
            status.setText("Plane added.");
        }
    }

    // ------------------------------------------------------------------ list of the planes
    private void rebuildList() {
        list.removeAll();
        if (layer.planeCount() == 0) {
            JLabel none = new JLabel("No planes yet: define one above. To see the planes inside the model, hide the blocks.");
            none.setForeground(new java.awt.Color(110, 110, 110));
            none.setBorder(new EmptyBorder(6, 6, 6, 6));
            list.add(none);
        }
        for (int i = 0; i < layer.planeCount(); i++) {
            list.add(row(i));
        }
        if (editIndex >= layer.planeCount()) {
            editIndex = -1;
            add.setText("Add plane");
            cancelEdit.setEnabled(false);
        }
        String s = layer.getStatus();
        if (status.getText().trim().isEmpty() || editIndex < 0) {
            status.setText(s);
        }
        list.revalidate();
        list.repaint();
    }

    private JPanel row(final int index) {
        JPanel r = new JPanel(new BorderLayout(6, 0));
        r.setBorder(new EmptyBorder(2, 4, 2, 4));
        final JCheckBox visible = new JCheckBox(layer.planeLabel(index), layer.isPlaneVisible(index) && Tough2Viewer.dataobj.slicesVisible3D);
        visible.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (visible.isSelected()) {
                    SlicePlaneLayer.applyVisibilityAll(true);
                }
                layer.setPlaneVisible(index, visible.isSelected());
            }
        });
        r.add(visible, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        final JLabel pct = new JLabel(Math.round(layer.getPlaneOpacity(index) * 100) + " %");
        pct.setPreferredSize(new Dimension(40, 16));
        final JSlider op = new JSlider(5, 100, (int) Math.round(layer.getPlaneOpacity(index) * 100));
        op.setPreferredSize(new Dimension(90, 20));
        op.setToolTipText("Opacity of the plane: 100 % opaque, less is transparent");
        op.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                pct.setText(op.getValue() + " %");
                layer.setPlaneOpacity(index, op.getValue() / 100.0);
            }
        });
        right.add(op);
        right.add(pct);
        JButton edit = new JButton("Edit");
        edit.setMargin(new Insets(1, 6, 1, 6));
        edit.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startEdit(index);
            }
        });
        JButton remove = new JButton("Remove");
        remove.setMargin(new Insets(1, 6, 1, 6));
        remove.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (editIndex == index) {
                    cancelEdit();
                }
                layer.removePlane(index);
            }
        });
        right.add(edit);
        right.add(remove);
        r.add(right, BorderLayout.EAST);
        return r;
    }
}
