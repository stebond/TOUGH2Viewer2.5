package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * "Edit all the isosurfaces" (right button on the folder of the tree of the beta 3D window): the list of the isosurfaces, each
 * with its own visibility, color and opacity, and the resolution used to compute them (smoothing and grid points).
 */
final class IsoSurfaceListDialog extends JDialog {

    private static final Map<IsoSurfaceLayer, IsoSurfaceListDialog> OPEN = new HashMap<IsoSurfaceLayer, IsoSurfaceListDialog>();
    private static final int[] SMOOTH = {1, 2, 4, 8};

    private final IsoSurfaceLayer layer;
    private final JPanel rows = new JPanel(new GridBagLayout());
    private final JComboBox<String> smoothCombo = new JComboBox<String>(new String[]{"x1 (none)", "x2", "x4", "x8"});
    private final JSpinner gridSpinner;
    private boolean loading = false;
    private final Runnable levelsListener = new Runnable() {
        public void run() {
            fillRows();
        }
    };

    static void open(Component parent, IsoSurfaceLayer layer) {
        if (layer == null) {
            return;
        }
        IsoSurfaceListDialog d = OPEN.get(layer);
        if (d == null || !d.isDisplayable()) {
            d = new IsoSurfaceListDialog(parent, layer);
            OPEN.put(layer, d);
        }
        d.setVisible(true);
        d.toFront();
    }

    private IsoSurfaceListDialog(Component parent, IsoSurfaceLayer layer) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), "Isosurfaces", ModalityType.MODELESS);
        this.layer = layer;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel res = new JPanel(new GridBagLayout());
        res.setBorder(new TitledBorder("Resolution"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        res.add(new JLabel("Smoothing"), c);
        c.gridx = 1;
        smoothCombo.setToolTipText("The surfaces are computed on a grid with x times more points than the base grid: smoother and more detailed (slower)");
        res.add(smoothCombo, c);
        c.gridx = 0;
        c.gridy = 1;
        res.add(new JLabel("Grid points"), c);
        gridSpinner = new JSpinner(new SpinnerNumberModel(layer.getGridMax(), 5, IsoSurfaceLayer.MAX_GRID, 1));
        gridSpinner.setToolTipText("Points of the grid on which the values are interpolated, along the longest side of the model "
                + "(models that are not regular grids only; the time grows quickly with the number of points)");
        c.gridx = 1;
        res.add(gridSpinner, c);
        JButton applyRes = new JButton("Apply");
        c.gridx = 2;
        c.gridy = 0;
        c.gridheight = 2;
        res.add(applyRes, c);

        JScrollPane scroll = new JScrollPane(rows);
        scroll.setBorder(new TitledBorder("Isosurfaces"));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setPreferredSize(new Dimension(520, 280));

        JButton reset = new JButton("Reset all");
        reset.setToolTipText("Colors of the color scale and automatic opacity for all the isosurfaces");
        JButton close = new JButton("Close");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttons.add(reset);
        buttons.add(close);

        JPanel content = new JPanel(new BorderLayout(0, 6));
        content.setBorder(new EmptyBorder(8, 10, 4, 10));
        content.add(res, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);

        for (int i = 0; i < SMOOTH.length; i++) {
            if (SMOOTH[i] == layer.getSmooth()) {
                smoothCombo.setSelectedIndex(i);
            }
        }
        boolean regular = layer.isRegularGrid();
        gridSpinner.setEnabled(!regular);
        if (regular) {
            gridSpinner.setToolTipText("The model is a regular grid: the surfaces use its blocks");
        }
        applyRes.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                applyResolution();
            }
        });
        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (int i = 0; i < IsoSurfaceListDialog.this.layer.levelCount(); i++) {
                    IsoSurfaceListDialog.this.layer.resetLevel(i);
                }
                fillRows();
            }
        });
        close.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        layer.addListener(levelsListener);//the levels change with the variable
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                IsoSurfaceListDialog.this.layer.removeListener(levelsListener);
            }
        });
        fillRows();
        pack();
        setLocationRelativeTo(parent);
    }

    private void applyResolution() {
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            layer.setSmooth(SMOOTH[Math.max(0, smoothCombo.getSelectedIndex())]);
            if (gridSpinner.isEnabled()) {
                layer.setGridMax(((Number) gridSpinner.getValue()).intValue());
            }
        } finally {
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    /** One row for every isosurface: eye, name, color, opacity. */
    private void fillRows() {
        rows.removeAll();
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        int n = layer.levelCount();
        for (int i = 0; i < n; i++) {
            final int index = i;
            c.gridy = i;
            final JCheckBox show = new JCheckBox();
            show.setSelected(layer.isLevelVisible(i));
            show.setToolTipText("Show or hide");
            show.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    layer.setLevelVisible(index, show.isSelected());
                }
            });
            c.gridx = 0;
            rows.add(show, c);
            c.gridx = 1;
            JLabel name = new JLabel(layer.levelLabel(i));
            name.setPreferredSize(new Dimension(170, 20));
            rows.add(name, c);
            final JButton color = new JButton();
            color.setFocusable(false);
            color.setToolTipText("Click to choose the color");
            color.setIcon(swatch(layer.levelColor(i)));
            color.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    Color chosen = JColorChooser.showDialog(IsoSurfaceListDialog.this, "Color of the isosurface", layer.levelColor(index));
                    if (chosen != null) {
                        layer.setLevelColor(index, chosen);
                        color.setIcon(swatch(chosen));
                    }
                }
            });
            c.gridx = 2;
            rows.add(color, c);
            final JSlider op = new JSlider(5, 100, (int) Math.round(layer.getLevelOpacity(i) * 100));
            op.setPreferredSize(new Dimension(130, 24));
            final JLabel pct = new JLabel(op.getValue() + " %");
            pct.setPreferredSize(new Dimension(40, 20));
            op.addChangeListener(new ChangeListener() {
                public void stateChanged(ChangeEvent e) {
                    pct.setText(op.getValue() + " %");
                    if (!op.getValueIsAdjusting()) {
                        layer.setLevelOpacity(index, op.getValue() / 100.0);
                    }
                }
            });
            c.gridx = 3;
            rows.add(op, c);
            c.gridx = 4;
            rows.add(pct, c);
        }
        if (n == 0) {
            c.gridx = 0;
            c.gridy = 0;
            rows.add(new JLabel("<html>" + layer.getStatus() + "</html>"), c);
        }
        c.gridx = 0;
        c.gridy = n + 1;
        c.weighty = 1;
        c.fill = GridBagConstraints.VERTICAL;
        rows.add(new JLabel(), c);
        rows.revalidate();
        rows.repaint();
    }

    private static Icon swatch(final Color color) {
        return new Icon() {
            public int getIconWidth() {
                return 50;
            }

            public int getIconHeight() {
                return 14;
            }

            public void paintIcon(Component comp, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y, 50, 14);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, 49, 13);
            }
        };
    }
}
