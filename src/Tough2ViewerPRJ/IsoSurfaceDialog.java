package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/**
 * Settings window of the isosurfaces of a 3D model window (legacy and beta): only the number of surfaces. The levels themselves
 * are computed by IsoSurfaceLayer from the range of the variable shown, so they change when the variable changes.
 */
final class IsoSurfaceDialog extends JDialog {

    private static final int DEFAULT_COUNT = 5;
    private final IsoSurfaceLayer layer;
    private final JSpinner count;
    private final JLabel status = new JLabel(" ");
    private final Runnable statusUpdater = new Runnable() {
        public void run() {
            status.setText("<html>" + layer.getStatus() + "</html>");
        }
    };

    private static final java.util.Map<IsoSurfaceLayer, IsoSurfaceDialog> OPEN = new java.util.HashMap<IsoSurfaceLayer, IsoSurfaceDialog>();

    /** Opens (or brings to the front) the settings window of the isosurfaces of a layer. */
    static void open(Component parent, IsoSurfaceLayer layer) {
        if (layer == null) {
            return;
        }
        IsoSurfaceDialog d = OPEN.get(layer);
        if (d == null || !d.isDisplayable()) {
            d = new IsoSurfaceDialog(parent, layer);
            OPEN.put(layer, d);
        }
        d.statusUpdater.run();
        d.setVisible(true);
        d.toFront();
    }

    private IsoSurfaceDialog(Component parent, IsoSurfaceLayer layer) {
        super(parent == null ? null : SwingUtilities.getWindowAncestor(parent), "Isosurfaces", ModalityType.MODELESS);
        this.layer = layer;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(14, 16, 12, 16));

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        row.add(new JLabel("Number of isosurfaces:"));
        count = new JSpinner(new SpinnerNumberModel(layer.getCount() > 0 ? layer.getCount() : DEFAULT_COUNT, 0, IsoSurfaceLayer.MAX_LEVELS, 1));
        ((JSpinner.DefaultEditor) count.getEditor()).getTextField().setColumns(4);
        row.add(count);
        content.add(row, BorderLayout.NORTH);

        JLabel help = new JLabel("<html><body style='width:330px'>The surfaces are evenly spaced between the minimum and the maximum of "
                + "the variable shown in the 3D window, so they change when you choose another variable (a variable with a constant "
                + "value has none). 0 removes them. To see the inner surfaces, hide the blocks.</body></html>");
        help.setForeground(new java.awt.Color(90, 90, 90));
        JPanel center = new JPanel(new BorderLayout(0, 8));
        center.add(help, BorderLayout.NORTH);
        status.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        center.add(status, BorderLayout.CENTER);
        content.add(center, BorderLayout.CENTER);

        JButton apply = new JButton("Apply");
        JButton close = new JButton("Close");
        apply.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                apply();
            }
        });
        close.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.add(apply);
        buttons.add(close);
        content.add(buttons, BorderLayout.SOUTH);
        getRootPane().setDefaultButton(apply);
        setContentPane(content);

        layer.addListener(new Runnable() {
            public void run() {
                statusUpdater.run();
            }
        });
        pack();
        setLocationRelativeTo(parent);
    }

    private void apply() {
        try {
            count.commitEdit();
        } catch (java.text.ParseException ex) {
            //the last valid value is used
        }
        int n = ((Number) count.getValue()).intValue();
        if (n > 0) {
            IsoSurfaceLayer.applyVisibilityAll(true);//adding surfaces shows them
        }
        layer.setCount(n);
        statusUpdater.run();
    }
}
