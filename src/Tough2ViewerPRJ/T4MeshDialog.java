package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ButtonGroup;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/**
 * Dialog that asks where the ELEME and CONNE blocks come from: the mesh of the current model, a mesh file or TOUGH4 input,
 * a small example or an empty block. The grid generators (3D, radial, Voronoi) are kept for a separate menu.
 */
public final class T4MeshDialog {

    private T4MeshDialog() {
    }

    private static Font sans(int size) {
        return new Font(Font.SANS_SERIF, Font.PLAIN, size);
    }

    private static JTextArea note(String text, int size) {
        JTextArea t = new JTextArea(text);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setEditable(false);
        t.setOpaque(false);
        t.setFocusable(false);
        t.setBorder(null);
        t.setName("note");
        t.setFont(sans(size));
        return t;
    }

    private static JTextField field(String text, int cols, int size) {
        JTextField f = new JTextField(text, cols);
        f.setFont(new Font(Font.MONOSPACED, Font.PLAIN, size));
        return f;
    }

    private static void row(JPanel p, int r, String label, Component f, String tip, int size) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 6, 3, 6);
        c.anchor = GridBagConstraints.WEST;
        c.gridy = r;
        c.gridx = 0;
        JLabel l = new JLabel(label);
        l.setFont(sans(size));
        p.add(l, c);
        c.gridx = 1;
        p.add(f, c);
        c.gridx = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        JLabel t = new JLabel("<html>" + tip + "</html>");
        t.setFont(sans(size - 2));
        p.add(t, c);
    }

    /**
     * Asks the user where the grid comes from.
     *
     * @return the lines of ELEME and CONNE (mode "data"), or a result with mode "example" or "empty"; null if the user cancels
     */
    public static T4MeshGenerator.Result show(Component parent, File inputFile, int size, String defaultMaterial) {
        List<String> cur = currentMeshLines();
        String[] texts = {
            "Use the ELEME and CONNE of the current model" + (cur == null ? " (no mesh loaded)" : " (" + Tough2Viewer.dataobj.t4MeshSource + ")"),
            "Take ELEME and CONNE from another mesh file or TOUGH4 input (a file selector follows)",
            "Small example of the block",
            "Empty block"};
        final JRadioButton[] rb = new JRadioButton[texts.length];
        ButtonGroup g = new ButtonGroup();
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 8, 4, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        c.gridx = 0;
        c.gridy = 0;
        JTextArea head = note("Where do the elements (ELEME) and the connections (CONNE) come from? Both blocks are filled together.", size);
        head.setColumns(48);
        p.add(head, c);
        for (int i = 0; i < texts.length; i++) {
            rb[i] = new JRadioButton(texts[i]);
            rb[i].setFont(sans(size));
            g.add(rb[i]);
            c.gridy = i + 1;
            p.add(rb[i], c);
        }
        rb[0].setEnabled(cur != null);
        rb[cur != null ? 0 : 1].setSelected(true);
        c.gridy = texts.length + 1;
        JTextArea foot = note("Materials, boundary elements and volumes of the outer blocks must be checked afterwards.", size - 2);
        foot.setColumns(48);
        p.add(foot, c);

        final javax.swing.JDialog d = new javax.swing.JDialog(parent == null ? null : javax.swing.SwingUtilities.getWindowAncestor(parent), "ELEME and CONNE",
                java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        final boolean[] ok = {false};
        javax.swing.JButton bOk = new javax.swing.JButton("OK");
        javax.swing.JButton bCancel = new javax.swing.JButton("Cancel");
        bOk.setFont(sans(size));
        bCancel.setFont(sans(size));
        bOk.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                ok[0] = true;
                d.dispose();
            }
        });
        bCancel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                d.dispose();
            }
        });
        JPanel buttons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 8, 8));
        buttons.add(bOk);
        buttons.add(bCancel);
        d.getContentPane().setLayout(new BorderLayout());
        d.getContentPane().add(p, BorderLayout.CENTER);
        d.getContentPane().add(buttons, BorderLayout.SOUTH);
        d.getRootPane().setDefaultButton(bOk);
        d.pack();
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
        if (!ok[0]) {
            return null;
        }
        int k = 0;
        for (int i = 0; i < rb.length; i++) {
            if (rb[i].isSelected()) {
                k = i;
            }
        }
        switch (k) {
            case 0:
                return fromLines(cur, "current model (" + Tough2Viewer.dataobj.t4MeshSource + ")");
            case 1:
                return fromFile(parent, inputFile);
            case 2:
                return new T4MeshGenerator.Result("example", null, null, "example");
            default:
                return new T4MeshGenerator.Result("empty", null, null, "empty");
        }
    }

    // ------------------------------------------------------------------ current model
    /** Lines (ELEME keyword line included, up to the end of CONNE) of the mesh of the current model, or null. */
    @SuppressWarnings("unchecked")
    private static List<String> currentMeshLines() {
        try {
            if (Tough2Viewer.dataobj == null || Tough2Viewer.dataobj.t4MeshLines == null || Tough2Viewer.dataobj.t4MeshLines.size() < 3) {
                return null;
            }
            List<String> l = new ArrayList<String>();
            for (Object o : Tough2Viewer.dataobj.t4MeshLines) {
                l.add(String.valueOf(o));
            }
            return l;
        } catch (RuntimeException e) {
            return null;
        }
    }

    /** Splits the lines of a mesh (ELEME ... CONNE ...) in the data of the two blocks. */
    static T4MeshGenerator.Result fromLines(List<String> all, String description) {
        int conne = -1;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).trim().toUpperCase().startsWith("CONNE")) {
                conne = i;
                break;
            }
        }
        if (conne < 0) {
            JOptionPane.showMessageDialog(null, "The CONNE keyword was not found in the mesh.", "ELEME and CONNE", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        int start = all.get(0).trim().toUpperCase().startsWith("ELEME") ? 1 : 0;
        List<String> el = new ArrayList<String>(all.subList(start, conne));
        List<String> co = new ArrayList<String>(all.subList(conne + 1, all.size()));
        closeBlock(el);
        closeBlock(co);
        return new T4MeshGenerator.Result("data", el, co, description);
    }

    private static void closeBlock(List<String> l) {
        while (!l.isEmpty() && l.get(l.size() - 1).trim().isEmpty()) {
            l.remove(l.size() - 1);
        }
        l.add("");
    }

    // ------------------------------------------------------------------ generated grids
    private static javax.swing.JCheckBox check(String text, boolean on, int size) {
        javax.swing.JCheckBox c = new javax.swing.JCheckBox(text, on);
        c.setFont(sans(size));
        return c;
    }

    static T4MeshGenerator.Result grid3D(Component parent, int size, String mat) {
        JTextField nx = field("10", 8, size), ny = field("10", 8, size), nz = field("5", 8, size);
        JTextField dx = field("10", 18, size), dy = field("10", 18, size), dz = field("10", 18, size);
        JTextField x0 = field("0", 8, size), y0 = field("0", 8, size), zt = field("0", 8, size), m = field(mat, 8, size), tilt = field("0", 8, size);
        javax.swing.JCheckBox mm = check("MeshMaker names and order of the elements", true, size);
        javax.swing.JCheckBox ah = check("AHTX in the top and bottom layers (heat exchange with the confining beds)", true, size);
        JPanel p = new JPanel(new GridBagLayout());
        row(p, 0, "Elements along X (nx)", nx, "", size);
        row(p, 1, "Elements along Y (ny)", ny, "", size);
        row(p, 2, "Elements along Z (nz)", nz, "layers, from the top downwards", size);
        row(p, 3, "Size along X, dx (m)", dx, "one value, or one value for every element (separated by commas)", size);
        row(p, 4, "Size along Y, dy (m)", dy, "one value, or one value for every element", size);
        row(p, 5, "Thickness, dz (m)", dz, "one value, or one value for every layer", size);
        row(p, 6, "X of the first face (m)", x0, "", size);
        row(p, 7, "Y of the first face (m)", y0, "", size);
        row(p, 8, "Z of the top (m)", zt, "elevation of the top of the first layer", size);
        row(p, 9, "Tilt of the Y axis (degrees)", tilt, "angle between the Y axis and the horizontal plane (0 = horizontal layers): sets BETAX", size);
        row(p, 10, "Material", m, "name of the material of all the elements (5 characters at most): it must be in ROCKS", size);
        row(p, 11, "Options", mm, "", size);
        row(p, 12, "", ah, "", size);
        while (true) {
            int r = JOptionPane.showConfirmDialog(parent, p, "Regular 3D grid", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                int a = Integer.parseInt(nx.getText().trim());
                int b = Integer.parseInt(ny.getText().trim());
                int c = Integer.parseInt(nz.getText().trim());
                T4MeshGenerator.Options o = new T4MeshGenerator.Options();
                o.meshMaker = mm.isSelected();
                o.ahtx = ah.isSelected();
                o.tiltDeg = Double.parseDouble(tilt.getText().trim());
                return T4MeshGenerator.grid3D(a, b, c, T4MeshGenerator.parseList(dx.getText(), a, "dx"), T4MeshGenerator.parseList(dy.getText(), b, "dy"),
                        T4MeshGenerator.parseList(dz.getText(), c, "dz"), Double.parseDouble(x0.getText().trim()), Double.parseDouble(y0.getText().trim()),
                        Double.parseDouble(zt.getText().trim()), m.getText(), o);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parent, "A value is not a valid number.", "Regular 3D grid", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(parent, e.getMessage(), "Regular 3D grid", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    static T4MeshGenerator.Result radial(Component parent, int size, String mat) {
        JTextArea radii = new JTextArea("RADII 0 1\nLOGAR 19 200", 3, 24);
        radii.setFont(new Font(Font.MONOSPACED, Font.PLAIN, size));
        JTextField nz = field("1", 8, size), dz = field("10", 18, size), zt = field("0", 8, size), m = field(mat, 8, size);
        javax.swing.JComboBox<String> order = new javax.swing.JComboBox<String>(new String[]{"By columns (MeshMaker RZ2D)", "By layers (MeshMaker RZ2DL)"});
        order.setFont(sans(size));
        javax.swing.JCheckBox mm = check("MeshMaker names and order of the elements", true, size);
        javax.swing.JCheckBox ah = check("AHTX in the top and bottom layers (heat exchange with the confining beds)", true, size);
        JPanel p = new JPanel(new GridBagLayout());
        row(p, 0, "Radii of the interfaces (m)", new javax.swing.JScrollPane(radii),
                "lines as in MeshMaker: RADII r1 r2 ... | EQUID n dr (n equal rings) | LOGAR n rlast [dr] (n rings, thickness growing by a constant factor up to the radius rlast; "
                + "dr = thickness of the ring before, if omitted)", size);
        row(p, 1, "Number of layers (nz)", nz, "layers, from the top downwards", size);
        row(p, 2, "Thickness, dz (m)", dz, "one value, or one value for every layer (0 = as the previous layer, negative = layer of zero thickness)", size);
        row(p, 3, "Z of the top (m)", zt, "elevation of the top of the first layer", size);
        row(p, 4, "Material", m, "name of the material of all the elements (5 characters at most): it must be in ROCKS", size);
        row(p, 5, "Order of the elements", order, "", size);
        row(p, 6, "Options", mm, "", size);
        row(p, 7, "", ah, "", size);
        while (true) {
            int r = JOptionPane.showConfirmDialog(parent, p, "Radial 2D grid (R-Z)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                int c = Integer.parseInt(nz.getText().trim());
                T4MeshGenerator.Options o = new T4MeshGenerator.Options();
                o.meshMaker = mm.isSelected();
                o.ahtx = ah.isSelected();
                o.byColumns = order.getSelectedIndex() == 0;
                return T4MeshGenerator.radial(T4MeshGenerator.radii(radii.getText()), c, T4MeshGenerator.parseLayers(dz.getText(), c),
                        Double.parseDouble(zt.getText().trim()), m.getText(), o);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(parent, "A value is not a valid number.", "Radial 2D grid", JOptionPane.ERROR_MESSAGE);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(parent, e.getMessage(), "Radial 2D grid", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // ------------------------------------------------------------------ Voronoi and files
    static T4MeshGenerator.Result voronoi(Component parent, File inputFile, int size) {
        String msg = "A Voronoi grid needs its own input (the points of the cells, the boundaries of the model and the rock types):\n"
                + "it is prepared with the Voronoi mesh generator of TOUGH2Viewer, which writes a mesh file.\n\n"
                + "1. Open the generator and make the grid.\n"
                + "2. When the mesh file is ready, come back here, choose Add block (or Insert example) for ELEME\n"
                + "    and select 'Take ELEME and CONNE from a mesh file'.";
        Object[] opts = {"Open the Voronoi mesh generator", "Take the mesh from a file", "Cancel"};
        int r = JOptionPane.showOptionDialog(parent, msg, "Voronoi grid", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opts, opts[0]);
        if (r == 0) {
            try {
                new Tough2ViewerPRJ.MeshGen.MeshGenerator3D().setVisible(true);
            } catch (Exception | Error e) {
                JOptionPane.showMessageDialog(parent, "The Voronoi mesh generator cannot be opened:\n" + e, "Voronoi grid", JOptionPane.ERROR_MESSAGE);
            }
            return null;
        }
        if (r == 1) {
            return fromFile(parent, inputFile);
        }
        return null;
    }

    private static T4MeshGenerator.Result fromFile(Component parent, File inputFile) {
        JFileChooser fc = new JFileChooser(inputFile == null ? null : inputFile.getParentFile());
        fc.setDialogTitle("Mesh file or TOUGH4 input that contains the ELEME and CONNE blocks");
        if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        try {
            T4Input in = T4Input.read(f);
            T4Input.Block e = in.find("ELEME");
            T4Input.Block c = in.find("CONNE");
            if (e == null || c == null) {
                JOptionPane.showMessageDialog(parent, "The file " + f.getName() + " does not contain both the ELEME and the CONNE blocks.", "ELEME and CONNE", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            List<String> el = new ArrayList<String>(e.lines);
            List<String> co = new ArrayList<String>(c.lines);
            closeBlock(el);
            closeBlock(co);
            return new T4MeshGenerator.Result("data", el, co, "file " + f.getName());
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "The file cannot be read:\n" + ex.getMessage(), "ELEME and CONNE", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
