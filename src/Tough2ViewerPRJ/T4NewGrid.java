package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * "Model > New grid...": form to create a grid, with three alternatives: regular 3D (Cartesian) grid,
 * radial (R-Z) grid, or Voronoi grid made with VORO2MESH. The Cartesian and radial grids are written
 * in a mesh file (ELEME and CONNE blocks of TOUGH4), that can be loaded in memory as the grid of the current
 * model and shown with the 3D views.
 */
public final class T4NewGrid {

    private static final String RULER = "----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8";
    private static final int FONT = 14;

    private T4NewGrid() {
    }

    public static void start(Component parent) {
        final JDialog d = new JDialog(SwingUtilities.getWindowAncestor(parent), "New grid", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        final Component owner = parent;
        JPanel cards = new JPanel(new GridLayout(0, 1, 0, 8));
        cards.setBorder(BorderFactory.createEmptyBorder(10, 10, 6, 10));
        cards.add(card("Regular 3D grid (Cartesian)",
                "Rectilinear grid of nx x ny x nz elements: the size of the elements can be constant or can change from one element to the next.",
                "Create the grid...", new Runnable() {
            public void run() {
                T4MeshGenerator.Result r = T4MeshDialog.grid3D(d, FONT, "ROCK1");
                if (r != null) {
                    save(d, r, false);
                }
            }
        }));
        cards.add(card("Radial grid (R-Z)",
                "Two-dimensional radial grid around a well or a point: rings that can grow with a constant ratio, and horizontal layers.",
                "Create the grid...", new Runnable() {
            public void run() {
                T4MeshGenerator.Result r = T4MeshDialog.radial(d, FONT, "ROCK1");
                if (r != null) {
                    save(d, r, true);
                }
            }
        }));
        cards.add(card("Voronoi grid (VORO2MESH)",
                "Unstructured Voronoi grid made with VORO2MESH: from a file of seed points (with optional CVT optimisation) or from a number of points and "
                + "geological surfaces, optionally inside a convex volume. The grid is loaded as the grid of the model (ELEME and CONNE).",
                "Open the Voronoi grid interface", new Runnable() {
            public void run() {
                d.dispose();
                try {
                    Voro2MeshDialog.open(owner);
                } catch (Exception | Error e) {
                    JOptionPane.showMessageDialog(owner, "The Voronoi grid interface cannot be opened:\n" + e, "New grid", JOptionPane.ERROR_MESSAGE);
                }
            }
        }));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton close = new JButton("Close");
        close.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                d.dispose();
            }
        });
        bottom.add(close);
        d.getContentPane().add(cards, BorderLayout.CENTER);
        d.getContentPane().add(bottom, BorderLayout.SOUTH);
        d.getRootPane().setDefaultButton(close);
        d.pack();
        d.setMinimumSize(new Dimension(640, d.getHeight()));
        d.setLocationRelativeTo(parent);
        d.setVisible(true);
    }

    private static JPanel card(String title, String text, String button, final Runnable action) {
        JPanel p = new JPanel(new BorderLayout(10, 0));
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(170, 178, 192)), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        JLabel t = new JLabel(title);
        t.setFont(new Font(Font.SANS_SERIF, Font.BOLD, FONT + 1));
        JTextArea n = new JTextArea(text);
        n.setEditable(false);
        n.setOpaque(false);
        n.setLineWrap(true);
        n.setWrapStyleWord(true);
        n.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, FONT - 1));
        n.setRows(3);
        JPanel c = new JPanel(new BorderLayout(0, 4));
        c.setOpaque(false);
        c.add(t, BorderLayout.NORTH);
        c.add(n, BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        JButton b = new JButton(button);
        b.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, FONT));
        b.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                action.run();
            }
        });
        JPanel east = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 18));
        east.setOpaque(false);
        east.add(b);
        east.setPreferredSize(new Dimension(230, 10));
        p.add(east, BorderLayout.EAST);
        return p;
    }

    /** Writes the grid in a mesh file (ELEME and CONNE) and offers to open it in the TOUGH4 input editor. */
    private static void save(JDialog d, T4MeshGenerator.Result r, boolean radial) {
        File start = Tough2Viewer.dataobj == null || Tough2Viewer.dataobj.t4InputFile == null || Tough2Viewer.dataobj.t4InputFile.getParentFile() == null
                ? new File(System.getProperty("user.dir")) : Tough2Viewer.dataobj.t4InputFile.getParentFile();
        JFileChooser fc = new JFileChooser(start);
        fc.setDialogTitle("Save the grid as a mesh file (ELEME and CONNE)");
        fc.setSelectedFile(new File(start, "MESH"));
        File f = null;
        while (f == null && fc.showSaveDialog(d) == JFileChooser.APPROVE_OPTION) {
            File c = fc.getSelectedFile();
            if (!c.exists() || JOptionPane.showConfirmDialog(d, "The file " + c.getName() + " already exists. Replace it?", "New grid",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                f = c;
            }
        }
        if (f == null) {
            return;
        }
        T4Input in = new T4Input();
        T4Input.Block e = new T4Input.Block("ELEME", "ELEME" + RULER);
        e.lines.addAll(r.eleme);
        T4Input.Block c = new T4Input.Block("CONNE", "CONNE" + RULER);
        c.lines.addAll(r.conne);
        in.blocks.add(e);
        in.blocks.add(c);
        try {
            in.write(f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(d, "The file cannot be written:\n" + f.getAbsolutePath() + "\n" + ex.getMessage(), "New grid", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int ne = Math.max(0, countRecords(r.eleme)), nc = Math.max(0, countRecords(r.conne));
        Object[] opts = {"Load and show in 3D", "Load in memory", "Do not load"};
        File t4 = Tough2Viewer.dataobj == null ? null : Tough2Viewer.dataobj.t4InputFile;
        boolean haveT4 = t4 != null && t4.isFile();
        javax.swing.JCheckBox insert = new javax.swing.JCheckBox(haveT4
                ? "Insert the grid in the ELEME and CONNE blocks of the TOUGH4 input " + t4.getName()
                : "Insert the grid in a TOUGH4 input (no TOUGH4 input file is loaded: use Model > New T4 Model first)", haveT4);
        insert.setEnabled(haveT4);
        javax.swing.JCheckBox wedge = new javax.swing.JCheckBox("Show the radial grid as wedges (slices of a cylinder) in the 3D view", false);
        wedge.setToolTipText("Same view as Structured Grid > Export_radial: every ring is drawn as a slice of a cylinder instead of a rectangle.");
        wedge.setVisible(radial);
        JPanel options = new JPanel(new GridLayout(0, 1, 0, 2));
        options.add(wedge);
        options.add(insert);
        JTextArea msg = new JTextArea("Grid saved: " + f.getAbsolutePath() + "\n" + r.description + ": " + ne + " elements, " + nc + " connections.\n\n"
                + "Load it now as the grid of the current model? It can be shown with the 3D views.");
        msg.setEditable(false);
        msg.setOpaque(false);
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.add(msg, BorderLayout.CENTER);
        body.add(options, BorderLayout.SOUTH);
        int k = JOptionPane.showOptionDialog(d, body, "New grid", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opts, opts[0]);
        if (k == 0 || k == 1) {
            boolean asWedge = radial && wedge.isSelected();
            boolean loaded = T4ModelLoader.loadMesh(d, f, k == 0 && !asWedge);
            if (loaded && asWedge) {
                RadialWedge.show(d, f, k == 0);
            }
        }
        if (k >= 0 && haveT4 && insert.isSelected()) {
            T4GridSync.insertMesh(d, t4, r.eleme, r.conne, r.description);
        }
        d.dispose();
    }

    private static int countRecords(java.util.List<String> lines) {
        int n = 0;
        for (String l : new ArrayList<String>(lines)) {
            if (!l.trim().isEmpty()) {
                n++;
            }
        }
        return n;
    }
}
