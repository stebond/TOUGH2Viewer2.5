package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.KeyStroke;
import javax.swing.Scrollable;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/**
 * Window to refine a regular grid around horizontal wells before making a Voronoi grid with VORO2MESH. It makes the wells (points of
 * the well and rings of the pipe) and the refinement points from the parameters, shows the points around the wells in 2D, and writes
 * in.dat (rock type in the 5th column) in a run folder. The file of the grid is not changed. See {@link WellRefine}.
 */
public final class WellRefineDialog extends JFrame {

    private static final String KIND = LastFolders.VORONOI;
    private static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 11);

    private final JTextField tfIn = new JTextField(34);
    private final JTextField tfRun = new JTextField(34);
    private final JLabel lbGrid = new JLabel(" ");
    private final JComboBox<String> cmbDir = new JComboBox<String>(new String[]{"Parallel to Y", "Parallel to X"});
    private final JTextField tfN = new JTextField("7", 6);
    private final JTextField tfCentre = new JTextField("0", 8);
    private final JTextField tfSpacing = new JTextField("800", 8);
    private final JTextField tfList = new JTextField(22);
    private final JTextField tfStart = new JTextField("-800", 8);
    private final JTextField tfEnd = new JTextField("800", 8);
    private final JTextField tfSec = new JTextField("100", 8);
    private final JTextField tfZ = new JTextField("-2820", 8);
    private final JTextField tfR0 = new JTextField("0.2", 8);
    private final JTextField tfQ = new JTextField("2.154435", 8);
    private final JTextField tfRmax = new JTextField("10", 8);
    private final JTextField tfPts = new JTextField("6", 8);
    private final JTextField tfPipe = new JTextField("3", 8);
    private final JTextField tfWellRock = new JTextField("101", 8);
    private final JTextField tfPipeRock = new JTextField("110", 8);
    private final JTextField tfCol = new JTextField("1.73", 8);
    private final JTextField tfEndFr = new JTextField("0.2, 0.4, 0.7", 14);
    private final JCheckBox cbRepeat = new JCheckBox("Repeat the well sections at every grid position", true);
    private final JCheckBox cbFiles = new JCheckBox("Write the well files (1_well.txt, ...)", true);

    private final WellRefinePreview preview = new WellRefinePreview();
    private final JComboBox<String> cmbView = new JComboBox<String>(WellRefinePreview.VIEWS);
    private final JTextField tfSlab = new JTextField("0", 8);
    private final JTextField tfTol = new JTextField("1", 6);
    private final JTextField tfCu = new JTextField("0", 8);
    private final JTextField tfCv = new JTextField("0", 8);
    private final JTextField tfHalf = new JTextField("20", 8);
    private final JCheckBox cbShowGrid = new JCheckBox("Grid", true);
    private final JCheckBox cbShowAdded = new JCheckBox("Added points", true);
    private final JCheckBox cbShowRings = new JCheckBox("Circles of the rings", true);
    private final JLabel lbPos = new JLabel(" ");
    private final JTextArea log = new JTextArea(7, 60);
    private final JButton btPreview = new JButton("Preview");
    private final JButton btWrite = new JButton("Write in.dat");
    private final JButton btVoro = new JButton("Open the Voronoi grid interface");
    private final JButton btClose = new JButton("Close");
    private final JButton btFull = new JButton("Full screen");
    private final JButton btHide = new JButton("Hide parameters");
    private JSplitPane splitPane;
    private JScrollPane leftPane;
    private int dividerBefore = 500;

    private WellRefine.Model model;
    private double gridStepAcross = 500;

    private WellRefineDialog(Window owner) {
        super("Well refinement of a regular grid (before VORO2MESH)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        if (owner != null) {
            setIconImages(owner.getIconImages());
        }
        buildGui();
        setMinimumSize(new Dimension(900, 620));
        setSize(1240, 820);
        setLocationRelativeTo(owner);
    }

    /** Opens the window. */
    public static void open(Component parent) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (w == null && parent instanceof Window) {
            w = (Window) parent;
        }
        new WellRefineDialog(w).setVisible(true);
    }

    // ------------------------------------------------------------------ interface

    private void buildGui() {
        JPanel p = new ScrollPanel();
        int r = 0;
        JLabel info = new JLabel("<html><body style='width:400px'>Points to add to the regular grid of the seeds before the Voronoi grid: wells with rings of points and "
                + "refinement columns around them. The grid file (in.dat with the rock type in the 5th column) is not changed.</body></html>");
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r++;
        c.gridwidth = 3;
        c.insets = new Insets(4, 4, 6, 4);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        p.add(info, c);

        JButton bi = new JButton("...");
        bi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("Grid points file (in.dat: id x y z rock type)", false);
                if (f != null) {
                    tfIn.setText(f.getAbsolutePath());
                    if (tfRun.getText().trim().isEmpty()) {
                        tfRun.setText(new File(f.getParentFile(), "Run_well_refined").getAbsolutePath());
                    }
                    readGrid();
                }
            }
        });
        r = wideRow(p, r, "Grid points file", tfIn, bi);
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r++;
        c.gridwidth = 3;
        c.insets = new Insets(0, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;
        lbGrid.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        p.add(lbGrid, c);
        JButton br = new JButton("...");
        br.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("Run folder: in.dat and the well files are written here", true);
                if (f != null) {
                    tfRun.setText(f.getAbsolutePath());
                }
            }
        });
        r = wideRow(p, r, "Run folder (in.dat and the well files are written here)", tfRun, br);
        r = section(p, r, "Wells");
        row(p, r++, "Direction of the wells", cmbDir, null);
        row(p, r++, "Number of wells", tfN, null);
        row(p, r++, "Position of the centre across the wells (m)", tfCentre, null);
        row(p, r++, "Distance between the wells (m)", tfSpacing, null);
        r = wideRow(p, r, "Or the positions of the wells (m, separated by commas)", tfList, null);
        row(p, r++, "Start of the wells along their axis (m)", tfStart, null);
        row(p, r++, "End of the wells along their axis (m)", tfEnd, null);
        row(p, r++, "Length of a section of the well (m)", tfSec, null);
        row(p, r++, "Elevation z of the axis (m)", tfZ, null);
        row(p, r++, "Rock type of the well points", tfWellRock, null);
        r = section(p, r, "Points around a well (rings)");
        row(p, r++, "Radius of the first ring: the well pipe (m)", tfR0, null);
        row(p, r++, "Ratio between the radii of the rings", tfQ, null);
        row(p, r++, "Largest radius: thickness of the layer (m)", tfRmax, null);
        row(p, r++, "Points of every ring", tfPts, null);
        row(p, r++, "Inner rings that are pipe", tfPipe, null);
        row(p, r++, "Rock type of the pipe points", tfPipeRock, null);
        r = section(p, r, "Columns around the wells");
        row(p, r++, "Ratio between the distances of the columns", tfCol, null);
        r = wideRow(p, r, "Beyond the well ends (fractions of the gap to the grid)", tfEndFr, null);
        r = fullRow(p, r, cbRepeat);
        r = fullRow(p, r, cbFiles);
        tfQ.setToolTipText("2.154435 = 10^(1/3): three rings every decade of radius, as in the well mesh generator.");
        tfList.setToolTipText("If it is not empty it replaces the number, the centre and the distance.");
        tfRmax.setToolTipText("The rings must stay inside the layer of the well (about 10 m).");
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r;
        c.weighty = 1;
        p.add(new JLabel(" "), c);
        JScrollPane left = new JScrollPane(p);
        left.setBorder(null);
        left.getVerticalScrollBar().setUnitIncrement(16);
        left.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        left.setPreferredSize(new Dimension(500, 600));
        left.setMinimumSize(new Dimension(300, 200));

        // preview
        JPanel pv = new JPanel(new BorderLayout(0, 4));
        JPanel ctl = new JPanel();
        ctl.setLayout(new javax.swing.BoxLayout(ctl, javax.swing.BoxLayout.Y_AXIS));
        JButton bApply = new JButton("Apply");
        JButton bFit = new JButton("Fit");
        JButton bDef = new JButton("Around the first well");
        cmbView.setMaximumSize(new Dimension(Integer.MAX_VALUE, cmbView.getPreferredSize().height));
        JPanel r0 = new JPanel(new BorderLayout());
        r0.add(cmbView, BorderLayout.CENTER);
        JPanel r1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        r1.add(new JLabel("Slice at (the third coordinate)"));
        r1.add(tfSlab);
        r1.add(new JLabel("+/-"));
        r1.add(tfTol);
        r1.add(new JLabel("m"));
        JPanel r2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        r2.add(new JLabel("Window: centre"));
        r2.add(tfCu);
        r2.add(tfCv);
        r2.add(new JLabel("half width (m)"));
        r2.add(tfHalf);
        r2.add(bApply);
        JPanel r3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        r3.add(cbShowGrid);
        r3.add(cbShowAdded);
        r3.add(cbShowRings);
        JPanel r4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        r4.add(bDef);
        r4.add(bFit);
        for (JPanel q : new JPanel[]{r0, r1, r2, r3, r4}) {
            q.setAlignmentX(Component.LEFT_ALIGNMENT);
            ctl.add(q);
        }
        tfSlab.setColumns(9);
        tfTol.setColumns(5);
        tfCu.setColumns(9);
        tfCv.setColumns(9);
        tfHalf.setColumns(8);
        pv.add(ctl, BorderLayout.NORTH);
        pv.add(preview, BorderLayout.CENTER);
        pv.add(lbPos, BorderLayout.SOUTH);
        preview.setStatus(new WellRefinePreview.Status() {
            public void text(String s) {
                lbPos.setText(s);
            }
        });

        java.awt.event.ActionListener redraw = new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                applyView();
            }
        };
        bApply.addActionListener(redraw);
        tfSlab.addActionListener(redraw);
        tfTol.addActionListener(redraw);
        tfCu.addActionListener(redraw);
        tfCv.addActionListener(redraw);
        tfHalf.addActionListener(redraw);
        cbShowGrid.addActionListener(redraw);
        cbShowAdded.addActionListener(redraw);
        cbShowRings.addActionListener(redraw);
        bFit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                applyView();
                preview.fit();
                showWindow();
            }
        });
        bDef.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                defaultView();
            }
        });
        cmbView.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                defaultView();
            }
        });
        preview.addMouseWheelListener(new java.awt.event.MouseWheelListener() {
            public void mouseWheelMoved(java.awt.event.MouseWheelEvent e) {
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        showWindow();
                    }
                });
            }
        });
        preview.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                showWindow();
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, left, pv);
        split.setResizeWeight(0.0);
        split.setOneTouchExpandable(true);
        split.setDividerLocation(500);
        splitPane = split;
        leftPane = left;

        log.setEditable(false);
        log.setFont(MONO);
        JScrollPane lsp = new JScrollPane(log);
        lsp.setBorder(BorderFactory.createTitledBorder("Messages"));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btPreview.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                make(false);
            }
        });
        btWrite.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                make(true);
            }
        });
        btVoro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                Voro2MeshDialog.open(WellRefineDialog.this);
            }
        });
        btClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
        btVoro.setToolTipText("In its first tab choose the new in.dat as the seed points file (the box 'rock type in the 5th column' must be on).");
        btFull.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                toggleFull();
            }
        });
        btHide.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                toggleParameters();
            }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("F11"), "fullScreen");
        getRootPane().getActionMap().put("fullScreen", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                toggleFull();
            }
        });
        btFull.setToolTipText("Maximise the window (or restore it): F11");
        btHide.setToolTipText("Hide the parameters to give all the room to the preview");
        bottom.add(btHide);
        bottom.add(btFull);
        bottom.add(btPreview);
        bottom.add(btWrite);
        bottom.add(btVoro);
        bottom.add(btClose);
        JPanel south = new JPanel(new BorderLayout());
        south.add(lsp, BorderLayout.CENTER);
        south.add(bottom, BorderLayout.SOUTH);
        getContentPane().setLayout(new BorderLayout(4, 4));
        getContentPane().add(split, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);
        File last = LastFolders.last(KIND);
        if (last != null) {
            File d = last.isDirectory() ? last : last.getParentFile();
            if (d != null && new File(d, "in.dat").isFile()) {
                tfIn.setText(new File(d, "in.dat").getAbsolutePath());
                tfRun.setText(new File(d, "Run_well_refined").getAbsolutePath());
            }
        }
    }

    private void toggleFull() {
        boolean max = (getExtendedState() & JFrame.MAXIMIZED_BOTH) == JFrame.MAXIMIZED_BOTH;
        setExtendedState(max ? JFrame.NORMAL : JFrame.MAXIMIZED_BOTH);
        btFull.setText(max ? "Full screen" : "Restore size");
    }

    private void toggleParameters() {
        boolean hidden = !leftPane.isVisible();
        if (hidden) {
            leftPane.setVisible(true);
            splitPane.setDividerLocation(dividerBefore);
        } else {
            dividerBefore = splitPane.getDividerLocation();
            leftPane.setVisible(false);
        }
        btHide.setText(hidden ? "Hide parameters" : "Show parameters");
        splitPane.revalidate();
    }

    /** Panel of the parameters: as wide as the window (no horizontal bar). */
    private static final class ScrollPanel extends JPanel implements Scrollable {
        ScrollPanel() {
            super(new GridBagLayout());
        }

        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        public int getScrollableUnitIncrement(java.awt.Rectangle r, int o, int d) {
            return 16;
        }

        public int getScrollableBlockIncrement(java.awt.Rectangle r, int o, int d) {
            return 80;
        }

        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    /** A component (a check box) on a row of its own, as wide as the panel. */
    private static int fullRow(JPanel p, int r, Component comp) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r;
        c.gridwidth = 3;
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        p.add(comp, c);
        return r + 1;
    }

    /** Label on one row, the field (and the button) on the next one, as wide as the panel. */
    private static int wideRow(JPanel p, int r, String label, JTextField field, Component button) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r;
        c.gridwidth = 3;
        c.insets = new Insets(4, 4, 0, 4);
        c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r + 1;
        c.gridwidth = button == null ? 3 : 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(1, 4, 3, 4);
        field.setColumns(10);
        p.add(field, c);
        if (button != null) {
            c = new GridBagConstraints();
            c.gridx = 2;
            c.gridy = r + 1;
            c.insets = new Insets(1, 0, 3, 4);
            p.add(button, c);
        }
        return r + 2;
    }

    private static int section(JPanel p, int r, String title) {
        JLabel l = new JLabel(title);
        l.setFont(l.getFont().deriveFont(Font.BOLD));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r;
        c.gridwidth = 3;
        c.insets = new Insets(10, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        p.add(l, c);
        return r + 1;
    }

    private static void row(JPanel p, int row, String label, Component field, Component extra) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = field instanceof JComboBox ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        field.setMinimumSize(field.getPreferredSize());//never squeezed by a long row
        p.add(field, c);
        if (extra != null) {
            c.gridx = 2;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(extra, c);
        }
    }

    private File choose(String title, boolean dirs) {
        String start = tfIn.getText().trim();
        JFileChooser fc = LastFolders.chooser(KIND, start.isEmpty() ? null : new File(start));
        fc.setDialogTitle(title);
        fc.setFileSelectionMode(dirs ? JFileChooser.DIRECTORIES_ONLY : JFileChooser.FILES_ONLY);
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return LastFolders.selected(KIND, fc);
    }

    private void append(final String s) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                log.append(s);
                log.setCaretPosition(log.getDocument().getLength());
            }
        });
    }

    // ------------------------------------------------------------------ parameters

    private static double[] numbers(String s) {
        String t = s.trim();
        if (t.isEmpty()) {
            return new double[0];
        }
        String[] a = t.split("[\\s,;]+");
        double[] r = new double[a.length];
        for (int i = 0; i < a.length; i++) {
            r[i] = Double.parseDouble(a[i]);
        }
        return r;
    }

    private static double num(JTextField f) {
        return Double.parseDouble(f.getText().trim());
    }

    private static int integer(JTextField f) {
        return Integer.parseInt(f.getText().trim());
    }

    private WellRefine.Params params() throws NumberFormatException {
        WellRefine.Params par = new WellRefine.Params();
        par.alongX = cmbDir.getSelectedIndex() == 1;
        double[] list = numbers(tfList.getText());
        par.positions = list.length > 0 ? list : WellRefine.positions(integer(tfN), num(tfCentre), num(tfSpacing));
        if (par.positions.length == 0) {
            throw new NumberFormatException("number of wells");
        }
        par.wellStart = num(tfStart);
        par.wellEnd = num(tfEnd);
        par.sectionLength = num(tfSec);
        par.z = num(tfZ);
        par.wellRock = integer(tfWellRock);
        par.pipeRock = integer(tfPipeRock);
        par.ringFirst = num(tfR0);
        par.ringRatio = num(tfQ);
        par.ringMax = num(tfRmax);
        par.pointsPerRing = integer(tfPts);
        par.pipeRings = integer(tfPipe);
        par.columnRatio = num(tfCol);
        par.endFractions = numbers(tfEndFr.getText());
        par.repeatAtGrid = cbRepeat.isSelected();
        if (par.columnRatio <= 1.05 || par.endFractions.length == 0 || par.pointsPerRing < 3) {
            throw new NumberFormatException("columns");
        }
        return par;
    }

    private void readGrid() {
        File f = new File(tfIn.getText().trim());
        if (!f.isFile()) {
            return;
        }
        try {
            WellRefine.Params par = new WellRefine.Params();
            par.wellRock = 101;
            par.pipeRock = 110;
            try {
                par.wellRock = integer(tfWellRock);
                par.pipeRock = integer(tfPipeRock);
            } catch (NumberFormatException ex) {
                //defaults
            }
            WellRefine.GridInfo g = WellRefine.scan(f, par);
            lbGrid.setText(String.format(Locale.ROOT, "<html><body style='width:400px'>%d points (+%d of wells and pipes)<br>x %.6g ... %.6g<br>y %.6g ... %.6g<br>z %.6g ... %.6g</body></html>",
                    g.points, g.wellPoints, g.min[0], g.max[0], g.min[1], g.max[1], g.min[2], g.max[2]));
        } catch (IOException ex) {
            lbGrid.setText("Cannot read the file");
        } catch (NumberFormatException ex) {
            lbGrid.setText("Cannot read the file");
        }
    }

    // ------------------------------------------------------------------ making the points

    private void make(final boolean write) {
        final File in = new File(tfIn.getText().trim());
        if (!in.isFile()) {
            JOptionPane.showMessageDialog(this, "Choose the grid points file.", "Well refinement", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final WellRefine.Params par;
        try {
            par = params();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Check the numbers (" + ex.getMessage() + "): the values must be numbers; the ratios larger than 1, "
                    + "at least 3 points per ring and the fractions beyond the ends given.", "Well refinement", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final File run = new File(tfRun.getText().trim());
        if (write) {
            if (tfRun.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Choose the run folder.", "Well refinement", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            try {
                if (new File(run, "in.dat").getCanonicalFile().equals(in.getCanonicalFile())) {
                    JOptionPane.showMessageDialog(this, "The run folder has the same in.dat as the input: choose another run folder, the grid file is not changed.",
                            "Well refinement", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (IOException ex) {
                //checked again when writing
            }
            if (new File(run, "in.dat").exists() && JOptionPane.showConfirmDialog(this, "The run folder already has an in.dat: it will be overwritten.\nContinue?",
                    "Well refinement", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                return;
            }
        }
        btPreview.setEnabled(false);
        btWrite.setEnabled(false);
        append((write ? "Making and writing the points: " : "Making the points: ") + in.getAbsolutePath() + "\n");
        new Thread(new Runnable() {
            public void run() {
                String err = null;
                WellRefine.Model m = null;
                try {
                    long t0 = System.currentTimeMillis();
                    m = WellRefine.build(in, par, new WellRefine.Log() {
                        public void log(String s) {
                            append(s);
                        }
                    });
                    if (write) {
                        if (!run.isDirectory() && !run.mkdirs()) {
                            throw new IOException("The run folder cannot be created: " + run);
                        }
                        WellRefine.write(m, new File(run, "in.dat"));
                        if (cbFiles.isSelected()) {
                            WellRefine.writeWellFiles(m, run);
                        }
                        File vp = new File(in.getParentFile(), "voro.par");
                        File vd = new File(run, "voro.par");
                        if (vp.isFile() && !vd.exists()) {
                            Files.copy(vp.toPath(), vd.toPath(), StandardCopyOption.REPLACE_EXISTING);
                        }
                        LastFolders.remember(KIND, run);
                    }
                    append(String.format(Locale.ROOT, "Done in %.1f s\n", (System.currentTimeMillis() - t0) / 1000.0));
                } catch (IOException ex) {
                    err = ex.getMessage();
                } catch (RuntimeException ex) {
                    err = ex.toString();
                }
                final String fe = err;
                final WellRefine.Model fm = m;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        btPreview.setEnabled(true);
                        btWrite.setEnabled(true);
                        if (fe != null) {
                            append("ERROR: " + fe + "\n");
                            JOptionPane.showMessageDialog(WellRefineDialog.this, fe, "Well refinement", JOptionPane.WARNING_MESSAGE);
                            return;
                        }
                        model = fm;
                        preview.setModel(fm);
                        defaultView();
                        if (write) {
                            append("Written " + new File(run, "in.dat").getAbsolutePath() + " (" + fm.total() + " points, " + fm.par.positions.length
                                    + " wells). In the Voronoi grid interface choose it as the seed points file, with the rock types in the 5th column, "
                                    + "and press \"Make the grid\".\n");
                        }
                    }
                });
            }
        }, "WellRefine").start();
    }

    // ------------------------------------------------------------------ preview

    private void applyView() {
        if (model == null) {
            return;
        }
        try {
            preview.setView(cmbView.getSelectedIndex());
            preview.setSlab(num(tfSlab), num(tfTol));
            preview.setWindow(num(tfCu), num(tfCv), num(tfHalf));
            preview.setShow(cbShowGrid.isSelected(), cbShowAdded.isSelected(), cbShowRings.isSelected());
        } catch (NumberFormatException ex) {
            lbPos.setText("Check the numbers of the view");
        }
    }

    private void showWindow() {
        double[] w = preview.window();
        tfCu.setText(fmt(w[0]));
        tfCv.setText(fmt(w[1]));
        tfHalf.setText(fmt(w[2]));
    }

    private static String fmt(double v) {
        return String.format(Locale.ROOT, "%.5g", v);
    }

    /** The window of the view that shows the neighbourhood of the first well. */
    private void defaultView() {
        if (model == null) {
            return;
        }
        WellRefine.Params par = model.par;
        double a0 = par.positions[0];
        int v = cmbView.getSelectedIndex();
        double mid = model.sections[model.sections.length / 2];
        double rmax = model.radii.length == 0 ? 10 : model.radii[model.radii.length - 1];
        double step = across();
        preview.setView(v);
        switch (v) {
            case 0:
                tfSlab.setText(fmt(mid));
                tfTol.setText("1");
                tfCu.setText(fmt(a0));
                tfCv.setText(fmt(par.z));
                tfHalf.setText(fmt(Math.min(1.5 * rmax, 0.5 * step)));
                break;
            case 1:
                tfSlab.setText(fmt(par.z));
                tfTol.setText("1");
                tfCu.setText(fmt(a0));
                tfCv.setText(fmt(par.wellEnd));
                tfHalf.setText(fmt(step));
                break;
            default:
                tfSlab.setText(fmt(a0));
                tfTol.setText("1");
                tfCu.setText(fmt(par.wellEnd));
                tfCv.setText(fmt(par.z));
                tfHalf.setText(fmt(Math.max(4 * par.sectionLength, 1.0)));
                break;
        }
        applyView();
    }

    /** median distance between the grid positions across the wells (m) */
    private double across() {
        if (model == null) {
            return gridStepAcross;
        }
        boolean x = model.par.alongX;
        java.util.TreeSet<Double> s = new java.util.TreeSet<Double>();
        for (double[] p : model.grid) {
            s.add((double) Math.round(x ? p[1] : p[0]));
        }
        if (s.size() < 2) {
            return gridStepAcross;
        }
        double[] a = new double[s.size()];
        int i = 0;
        for (Double d : s) {
            a[i++] = d;
        }
        double[] d = new double[a.length - 1];
        for (int k = 0; k < d.length; k++) {
            d[k] = a[k + 1] - a[k];
        }
        java.util.Arrays.sort(d);
        gridStepAcross = d[d.length / 2];
        return gridStepAcross;
    }
}
