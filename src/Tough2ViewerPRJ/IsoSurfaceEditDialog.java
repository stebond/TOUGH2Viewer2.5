package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * Color and opacity of one isosurface (or of all of them), opened with the right button on the tree of the beta 3D window.
 * The changes are applied at once.
 */
final class IsoSurfaceEditDialog extends JDialog {

    private final IsoSurfaceLayer layer;
    private final int index;//-1: all the isosurfaces
    private final JButton colorButton = new JButton();
    private final JSlider opacity = new JSlider(5, 100, 100);
    private final JLabel opacityLabel = new JLabel();
    private boolean adjusting = false;
    private Color current = Color.GRAY;

    /** @param index isosurface to edit, or -1 for all of them */
    static void open(Component parent, IsoSurfaceLayer layer, int index) {
        if (layer == null || layer.levelCount() == 0 || index >= layer.levelCount()) {
            return;
        }
        IsoSurfaceEditDialog d = new IsoSurfaceEditDialog(parent, layer, index);
        d.setVisible(true);
    }

    private IsoSurfaceEditDialog(Component parent, IsoSurfaceLayer layer, int index) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent),
                index < 0 ? "All the isosurfaces" : layer.levelLabel(index), ModalityType.MODELESS);
        this.layer = layer;
        this.index = index;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(new EmptyBorder(14, 16, 6, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 4, 5, 8);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        form.add(new JLabel("Color"), c);
        colorButton.setPreferredSize(new Dimension(90, 26));
        colorButton.setFocusable(false);
        colorButton.setToolTipText("Click to choose the color");
        c.gridx = 1;
        form.add(colorButton, c);
        c.gridx = 0;
        c.gridy = 1;
        form.add(new JLabel("Opacity"), c);
        opacity.setPreferredSize(new Dimension(190, 26));
        c.gridx = 1;
        form.add(opacity, c);
        c.gridx = 2;
        opacityLabel.setPreferredSize(new Dimension(40, 20));
        form.add(opacityLabel, c);

        JButton reset = new JButton("Reset");
        reset.setToolTipText("Color of the color scale and automatic opacity");
        JButton close = new JButton("Close");
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        buttons.setBorder(new EmptyBorder(0, 8, 6, 8));
        buttons.add(reset);
        buttons.add(close);
        JPanel content = new JPanel(new BorderLayout());
        content.add(form, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        setContentPane(content);

        showCurrent();
        colorButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                Color now = current;
                Color chosen = JColorChooser.showDialog(IsoSurfaceEditDialog.this, "Color of the isosurface", now);
                if (chosen != null) {
                    for (int i : targets()) {
                        IsoSurfaceEditDialog.this.layer.setLevelColor(i, chosen);
                    }
                    showCurrent();
                }
            }
        });
        opacity.addChangeListener(new ChangeListener() {
            public void stateChanged(ChangeEvent e) {
                opacityLabel.setText(opacity.getValue() + " %");
                if (!adjusting && !opacity.getValueIsAdjusting()) {
                    for (int i : targets()) {
                        IsoSurfaceEditDialog.this.layer.setLevelOpacity(i, opacity.getValue() / 100.0);
                    }
                }
            }
        });
        reset.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                for (int i : targets()) {
                    IsoSurfaceEditDialog.this.layer.resetLevel(i);
                }
                showCurrent();
            }
        });
        close.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        pack();
        setLocationRelativeTo(parent);
    }

    private int[] targets() {
        if (index >= 0) {
            return new int[]{Math.min(index, layer.levelCount() - 1)};
        }
        int[] all = new int[layer.levelCount()];
        for (int i = 0; i < all.length; i++) {
            all[i] = i;
        }
        return all;
    }

    private void showCurrent() {
        if (layer.levelCount() == 0) {
            dispose();
            return;
        }
        int i = index >= 0 ? Math.min(index, layer.levelCount() - 1) : 0;
        adjusting = true;
        current = layer.levelColor(i);
        colorButton.setIcon(new javax.swing.Icon() {//a swatch: the background of a button is ignored by some looks and feels
            public int getIconWidth() {
                return 60;
            }

            public int getIconHeight() {
                return 14;
            }

            public void paintIcon(Component comp, java.awt.Graphics g, int x, int y) {
                g.setColor(current);
                g.fillRect(x, y, 60, 14);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(x, y, 59, 13);
            }
        });
        opacity.setValue((int) Math.round(layer.getLevelOpacity(i) * 100));
        opacityLabel.setText(opacity.getValue() + " %");
        adjusting = false;
    }
}
