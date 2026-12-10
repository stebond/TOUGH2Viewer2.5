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
 * in a mesh file (ELEME and CONNE blocks of TOUGH4) that can be used in any TOUGH4 model
 * ("Take ELEME and CONNE from a mesh file" of the TOUGH4 input editor).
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
                    save(d, r);
                }
            }
        }));
        cards.add(card("Radial grid (R-Z)",
                "Two-dimensional radial grid around a well or a point: rings that can grow with a constant ratio, and horizontal layers.",
                "Create the grid...", new Runnable() {
            public void run() {
                T4MeshGenerator.Result r = T4MeshDialog.radial(d, FONT, "ROCK1");
                if (r != null) {
                    save(d, r);
                }
            }
        }));
        cards.add(card("Voronoi grid (VORO2MESH)",
                "Unstructured Voronoi grid made with VORO2MESH, with the boundaries, the rock types and the refinements of the model. "
                + "The generator writes a mesh file that is then used in the model (ELEME and CONNE).",
                "Open the Voronoi mesh generator", new Runnable() {
            public void run() {
                d.dispose();
                try {
                    new Tough2ViewerPRJ.MeshGen.MeshGenerator3D().setVisible(true);
                } catch (Exception | Error e) {
                    JOptionPane.showMessageDialog(owner, "The Voronoi mesh generator cannot be opened:\n" + e, "New grid", JOptionPane.ERROR_MESSAGE);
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
    private static void save(JDialog d, T4MeshGenerator.Result r) {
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
        Object[] opts = {"Open in the TOUGH4 editor", "Close"};
        int k = JOptionPane.showOptionDialog(d, "Grid saved: " + f.getAbsolutePath() + "\n" + r.description + ": " + ne + " elements, " + nc + " connections.\n\n"
                + "To use it in a model: in the TOUGH4 input editor choose ELEME (or CONNE), Add block / Insert example,\n"
                + "and select 'Take ELEME and CONNE from another mesh file'.", "New grid", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, opts, opts[1]);
        d.dispose();
        if (k == 0) {
            EditT4Frame.open(f);
        }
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
