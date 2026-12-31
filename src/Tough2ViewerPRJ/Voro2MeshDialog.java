package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Window;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

/**
 * Interface of VORO2MESH to make the grid of a model. Two ways to make the seed points of the Voronoi cells:
 * <ul>
 * <li>tab "Seed points file": the seeds are read from a file (in.dat format) and can be optimised (CVT);</li>
 * <li>tab "Number of points and surfaces": the seeds are made by the conforming mode, so that the faces of the cells follow the
 * given surfaces (PLY); every region between the surfaces gets its own rock type.</li>
 * </ul>
 * Both can be limited by a convex volume (file of points or of planes) that is written as wallsList.dat. The dialog writes voro.par,
 * in.dat and the lists in the working folder, runs voro2mesh and loads the MESH file as the grid of the current model.
 * The generator of grids with explicit wells (MeshGen.MeshGenerator3D, "well mesh generator") is a different tool.
 */
public final class Voro2MeshDialog extends JDialog {

    private static final Font FONT = new Font("Dialog", Font.PLAIN, 12);
    private static final String KIND = LastFolders.VORONOI;

    private final JTextField tfFolder = new JTextField(40);
    private final JTextField tfExe = new JTextField(40);
    private final JTextField[] tfLim = new JTextField[6];//xmin xmax ymin ymax zmin zmax
    private final JCheckBox cbHull = new JCheckBox("Limit the grid to a convex volume (bounding box)");
    private final JTextField tfHull = new JTextField(34);
    private final JComboBox<String> cmbHull = new JComboBox<String>(new String[]{"Points x y z", "Points id x y z", "Planes A B C D (keeps Ax+By+Cz < D)"});
    private final JLabel lbHull = new JLabel(" ");

    //output
    private final JComboBox<String> cmbNames = new JComboBox<String>(new String[]{"Letters and number (A3I)", "Number only (I)"});
    private final JSpinner spLen = new JSpinner(new SpinnerNumberModel(5, 5, 9, 1));
    private final JCheckBox cbTwoDigit = new JCheckBox("2-digit exponents", true);
    private final JCheckBox cbVtu = new JCheckBox("Write VTK files (voronoi2.vtu, Voronoi3_0.vtu)", false);
    private final JCheckBox cbBoundInfo = new JCheckBox("Write the boundary flags and face areas", false);
    private final JCheckBox cbInfVol = new JCheckBox("Infinite volume to the blocks on the boundary", false);
    private final JSpinner spBoundOffset = new JSpinner(new SpinnerNumberModel(0, 0, 1000, 1));
    private final JCheckBox cbPflotran = new JCheckBox("PFLOTRAN grid", false);
    private final JCheckBox cbModflow = new JCheckBox("MODFLOW 6 fully unstructured 3D grid (DISU)", false);
    private final JTextArea taExtra = new JTextArea(3, 40);

    //tab 1
    private final JTextField tfSeeds = new JTextField(34);
    private final JCheckBox cbRock = new JCheckBox("The file has the rock type in the 5th column", false);
    private final JCheckBox cbDup = new JCheckBox("Remove duplicate seeds", true);
    private final JCheckBox cbRandSeeds = new JCheckBox("Random seed points (no file needed)", false);
    private final JSpinner spRandN = new JSpinner(new SpinnerNumberModel(1000, 1, 100000000, 100));
    private final JSpinner spRandSeed = new JSpinner(new SpinnerNumberModel(1, 0, 1000000, 1));
    private final JButton btSeeds = new JButton("...");
    private final JComboBox<String> cmbCvt = new JComboBox<String>(new String[]{
        "None: use the seeds as they are",
        "Classical CVT, Lloyd (CVT=1)",
        "Weighted CVT, Lloyd with a density function (CVT=11)",
        "CVT by L-BFGS minimisation (CVT=12)",
        "Lp energy, experimental (CVT=13)",
        "Weighted CVT with a density map, several solutions (CVT=14)"});
    private static final int[] CVT_CODE = {0, 1, 11, 12, 13, 14};
    private final JSpinner spIter = new JSpinner(new SpinnerNumberModel(100, 0, 100000, 10));
    private final JTextField tfStop = new JTextField("-1", 8);
    private final JSpinner spDensity = new JSpinner(new SpinnerNumberModel(1, 1, 22, 1));
    private final JTextField tfAlfa = new JTextField("1.0", 8);
    private final JTextField tfMinDens = new JTextField("0.35", 8);
    private final JTextField tfMap = new JTextField(24);
    private final JButton btMap = new JButton("...");
    private final JSpinner spLp = new JSpinner(new SpinnerNumberModel(2, 2, 20, 2));
    private final JSpinner spSol = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
    private final JSpinner spLap = new JSpinner(new SpinnerNumberModel(2000, 1, 1000000, 100));
    private final JTextField tfRefRatio = new JTextField("1.0", 8);
    private final JTextField tfRefRadius = new JTextField("0", 8);
    private final JCheckBox cbPly = new JCheckBox("Assign the rock types from closed surfaces (the seeds inside a surface get its rock type)", false);
    private final DefaultTableModel plyModel = new DefaultTableModel(new Object[]{"Closed surface (PLY)"}, 0) {
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable plyTable = new JTable(plyModel);
    private final JCheckBox cbCut = new JCheckBox("Do not write the blocks of the seeds outside every surface", false);

    //tab 2
    private final JSpinner spN = new JSpinner(new SpinnerNumberModel(1000, 10, 100000000, 100));
    private final DefaultTableModel surfModel = new DefaultTableModel(new Object[]{"#", "Surface (PLY)", "Limited by surface #", "Side (+1 or -1)"}, 0) {
        public boolean isCellEditable(int r, int c) {
            return c >= 2;
        }
    };
    private final JTable surfTable = new JTable(surfModel);
    private final JSpinner spOffset = new JSpinner(new SpinnerNumberModel(1, 0, 1000, 1));
    private final JTextField tfStart = new JTextField(30);
    private final JSpinner spCIter = new JSpinner(new SpinnerNumberModel(80, 1, 100000, 10));
    private final JTextField tfCTol = new JTextField("1e-13", 8);
    private final JCheckBox cbAuto = new JCheckBox("Detect the surfaces that end on other surfaces", true);
    private final JTextField tfLambda = new JTextField("10", 6);
    private final JTextField tfMu = new JTextField("100", 6);
    private final JTextField tfNu = new JTextField("30", 6);
    private final JTextField tfTau = new JTextField("0.4", 6);
    private final JSpinner spLloyd = new JSpinner(new SpinnerNumberModel(40, 0, 10000, 5));
    private final JSpinner spSamples = new JSpinner(new SpinnerNumberModel(30000, 100, 100000000, 5000));
    private final JSpinner spRandom = new JSpinner(new SpinnerNumberModel(1, 0, 1000000, 1));
    private final JSpinner spThreads = new JSpinner(new SpinnerNumberModel(0, 0, 1024, 1));
    private final JCheckBox cbPairs = new JCheckBox("Frozen pairs of seeds on the surfaces", true);

    private final JTabbedPane tabs = new JTabbedPane();
    private final JTextArea log = new JTextArea(10, 80);
    private final JButton btRun = new JButton("Make the grid");
    private final JButton btWrite = new JButton("Write the input files only");
    private final JButton btClose = new JButton("Close");
    private final JButton btImport = new JButton("Import voro.par...");
    private volatile Process process;

    private Voro2MeshDialog(Window owner) {
        super(owner, "Voronoi grid (VORO2MESH)", ModalityType.MODELESS);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        String[] names = {"xmin", "xmax", "ymin", "ymax", "zmin", "zmax"};
        for (int i = 0; i < 6; i++) {
            tfLim[i] = new JTextField(i % 2 == 0 ? "0" : "1000", 9);
            tfLim[i].setName(names[i]);
        }
        buildGui();
        pack();
        setMinimumSize(new Dimension(760, 640));
        setLocationRelativeTo(owner);
        updateEnabled();
    }

    /** Opens the dialog. */
    public static void open(Component parent) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (w == null && parent instanceof Window) {
            w = (Window) parent;
        }
        new Voro2MeshDialog(w).setVisible(true);
    }

    // ------------------------------------------------------------------ interface

    private void buildGui() {
        JPanel top = new JPanel(new GridBagLayout());
        top.setBorder(BorderFactory.createTitledBorder("Working folder and program"));
        JButton bf = new JButton("Browse...");
        bf.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                JFileChooser fc = LastFolders.chooser(KIND, tfFolder.getText().trim().isEmpty() ? null : new File(tfFolder.getText().trim()));
                fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                fc.setDialogTitle("Working folder: voro.par, in.dat and the results are written here");
                if (fc.showOpenDialog(Voro2MeshDialog.this) == JFileChooser.APPROVE_OPTION) {
                    File f = fc.getSelectedFile();
                    tfFolder.setText(f.getAbsolutePath());
                    LastFolders.remember(KIND, f);
                }
            }
        });
        JButton be = new JButton("Browse...");
        be.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("voro2mesh program", false);
                if (f != null) {
                    tfExe.setText(f.getAbsolutePath());
                }
            }
        });
        tfExe.setToolTipText("Optional. Empty: voro2mesh is searched in the working folder, then in the PATH.");
        addRow(top, 0, "Working folder", tfFolder, bf);
        addRow(top, 1, "voro2mesh program", tfExe, be);

        JPanel dom = new JPanel(new GridBagLayout());
        dom.setBorder(BorderFactory.createTitledBorder("Domain"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < 6; i++) {
            c.gridx = (i % 2) * 2;
            c.gridy = i / 2;
            dom.add(new JLabel(tfLim[i].getName()), c);
            c.gridx++;
            dom.add(tfLim[i], c);
        }
        JButton fromSeeds = new JButton("From the seeds file");
        fromSeeds.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                limitsFromSeeds();
            }
        });
        JButton fromHull = new JButton("From the convex volume");
        fromHull.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                limitsFromHull();
            }
        });
        c.gridx = 4;
        c.gridy = 0;
        dom.add(fromSeeds, c);
        c.gridy = 1;
        dom.add(fromHull, c);
        c.gridx = 0;
        c.gridy = 3;
        c.gridwidth = 5;
        dom.add(cbHull, c);
        JPanel hp = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        JButton bh = new JButton("...");
        bh.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("File of the convex volume: points (x y z) or planes (A B C D)", false);
                if (f != null) {
                    tfHull.setText(f.getAbsolutePath());
                    cmbHull.setSelectedIndex(ConvexHullWalls.guessFormat(f));
                    cbHull.setSelected(true);
                    updateEnabled();
                }
            }
        });
        hp.add(tfHull);
        hp.add(bh);
        hp.add(cmbHull);
        c.gridy = 4;
        dom.add(hp, c);
        c.gridy = 5;
        lbHull.setFont(FONT);
        dom.add(lbHull, c);
        cbHull.setToolTipText("The coordinates are converted into the planes of wallsList.dat; the cells are cut by them and the seeds stay inside.");
        cbHull.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateEnabled();
            }
        });

        tabs.addTab("Seed points file", seedsTab());
        tabs.addTab("Number of points and surfaces", conformingTab());
        tabs.addTab("Output", outputTab());
        tabs.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                updateEnabled();
            }
        });

        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JScrollPane lsp = new JScrollPane(log);
        lsp.setBorder(BorderFactory.createTitledBorder("Messages of voro2mesh"));
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btRun.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                if (process != null) {
                    process.destroy();
                    return;
                }
                start(true);
            }
        });
        btWrite.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                start(false);
            }
        });
        btClose.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                dispose();
            }
        });
        btImport.setToolTipText("Read the voro.par of another run and fill the windows with its values (the other keys go to 'More voro.par lines' of the Output tab).");
        btImport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                importPar();
            }
        });
        bottom.add(btImport);
        bottom.add(btWrite);
        bottom.add(btRun);
        bottom.add(btClose);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(dom, BorderLayout.CENTER);
        JPanel center = new JPanel(new BorderLayout());
        center.add(tabs, BorderLayout.CENTER);
        center.add(lsp, BorderLayout.SOUTH);
        getContentPane().setLayout(new BorderLayout(4, 4));
        getContentPane().add(north, BorderLayout.NORTH);
        getContentPane().add(center, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
        File last = LastFolders.last(KIND);
        if (last != null) {
            tfFolder.setText(last.isDirectory() ? last.getAbsolutePath() : String.valueOf(last.getParent()));
        }
    }

    private JPanel seedsTab() {
        JPanel p = new JPanel(new GridBagLayout());
        JButton bs = btSeeds;
        bs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("Seed points file (in.dat format: a header line, then id x y z [rock type])", false);
                if (f != null) {
                    tfSeeds.setText(f.getAbsolutePath());
                }
            }
        });
        addRow(p, 0, "Seed points file", tfSeeds, bs);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = 1;
        c.anchor = GridBagConstraints.WEST;
        c.gridwidth = 2;
        JPanel o = new JPanel(new GridLayout(0, 1));
        JPanel rp = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        rp.add(cbRandSeeds);
        rp.add(new JLabel("Number of points"));
        rp.add(spRandN);
        rp.add(new JLabel("Random seed"));
        rp.add(spRandSeed);
        cbRandSeeds.setToolTipText("The seeds are drawn at random, uniformly, inside the domain limits (and inside the convex volume, if used) and written as in.dat. The seeds file is not needed; the CVT optimisation can still be applied.");
        cbRandSeeds.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateEnabled();
            }
        });
        o.add(rp);
        o.add(cbRock);
        o.add(cbDup);
        cbRock.setToolTipText("read_rocktype=1. Rock types below 100 are free seeds; 101 is fixed (refinement point); 102-107 move only along some axes; 108 is the centre of a local refinement.");
        p.add(o, c);

        JPanel cvt = new JPanel(new GridBagLayout());
        cvt.setBorder(BorderFactory.createTitledBorder("Seed optimisation (centroidal Voronoi tessellation)"));
        int r = 0;
        addRow(cvt, r++, "Method", cmbCvt, null);
        addRow(cvt, r++, "Maximum iterations (CVT_max_iter)", spIter, null);
        addRow(cvt, r++, "Stop criterion (CVT_Lloyd_stop_criteria)", tfStop, null);
        spDensityTip();
        addRow(cvt, r++, "Density function (i_CVT_example, 1-22)", spDensity, null);
        addRow(cvt, r++, "Exponent (cvtw_alfa, functions 20-22)", tfAlfa, null);
        addRow(cvt, r++, "Density threshold (min_density_value, function 22)", tfMinDens, null);
        btMap.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("Density map (density_map.dat)", false);
                if (f != null) {
                    tfMap.setText(f.getAbsolutePath());
                }
            }
        });
        addRow(cvt, r++, "Density map (functions 21 and 22)", tfMap, btMap);
        addRow(cvt, r++, "Lp degree (CVT=13, even)", spLp, null);
        addRow(cvt, r++, "Number of solutions (CVT=14)", spSol, null);
        addRow(cvt, r++, "Laplacian iterations (CVT=14)", spLap, null);
        addRow(cvt, r++, "Local refinement ratio (CVT=1; 1 = none)", tfRefRatio, null);
        addRow(cvt, r++, "Local refinement radius (CVT=1)", tfRefRadius, null);
        tfRefRatio.setToolTipText("0 < ratio < 1: the blocks around the seeds with rock type 108 are smaller. Seeds 100, 101 and 108 do not move.");
        cmbCvt.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                updateEnabled();
            }
        });
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        p.add(cvt, c);

        JPanel ply = new JPanel(new BorderLayout(4, 4));
        ply.setBorder(BorderFactory.createTitledBorder("Rock types from closed surfaces"));
        JPanel pt = new JPanel(new GridLayout(0, 1));
        pt.add(cbPly);
        pt.add(cbCut);
        ply.add(pt, BorderLayout.NORTH);
        plyTable.setPreferredScrollableViewportSize(new Dimension(300, 50));
        ply.add(new JScrollPane(plyTable), BorderLayout.CENTER);
        JPanel pb = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add...");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                for (File f : chooseMany("Closed surfaces (PLY)")) {
                    plyModel.addRow(new Object[]{f.getAbsolutePath()});
                }
            }
        });
        JButton rem = new JButton("Remove");
        rem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int[] rows = plyTable.getSelectedRows();
                for (int i = rows.length - 1; i >= 0; i--) {
                    plyModel.removeRow(rows[i]);
                }
            }
        });
        pb.add(add);
        pb.add(rem);
        ply.add(pb, BorderLayout.SOUTH);
        cbPly.setToolTipText("assign_rocktye_by_ply_surfaces=1: rock type n+1 for the n-th surface of the list. Points inside several surfaces get the last one plus 10.");
        c.gridy = 3;
        p.add(ply, c);
        c.gridy = 4;
        c.weighty = 1;
        p.add(new JLabel(" "), c);
        return scroll(p);
    }

    private void spDensityTip() {
        spDensity.setToolTipText("<html>Functions of the weighted CVT (manual, section 7.2). 1 uniform; 11-12 refinement around the vertical axis;<br>"
                + "13-14 along a built-in plane (tests); 17-19 around the seeds with rock type 101;<br>"
                + "20 as 17-19 with exponent cvtw_alfa; 21 values of the density map; 22 around the high values of the map.</html>");
    }

    private JPanel conformingTab() {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        JPanel n = new JPanel(new GridBagLayout());
        addRow(n, 0, "Number of points (cells), including the seeds on the surfaces", spN, null);
        p.add(n, c);

        JPanel sp = new JPanel(new BorderLayout(4, 4));
        sp.setBorder(BorderFactory.createTitledBorder("Surfaces: the faces of the cells follow them (triangulated PLY files)"));
        surfTable.setPreferredScrollableViewportSize(new Dimension(400, 90));
        surfTable.getColumnModel().getColumn(0).setMaxWidth(40);
        surfTable.setToolTipText("The surface numbers are the positions in this list (the first is 0).");
        sp.add(new JScrollPane(surfTable), BorderLayout.CENTER);
        JPanel sb = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add...");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                for (File f : chooseMany("Surfaces (PLY)")) {
                    surfModel.addRow(new Object[]{surfModel.getRowCount(), f.getAbsolutePath(), "", ""});
                }
                renumber();
            }
        });
        JButton rem = new JButton("Remove");
        rem.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int[] rows = surfTable.getSelectedRows();
                for (int i = rows.length - 1; i >= 0; i--) {
                    surfModel.removeRow(rows[i]);
                }
                renumber();
            }
        });
        JButton up = new JButton("Up");
        up.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int r = surfTable.getSelectedRow();
                if (r > 0) {
                    surfModel.moveRow(r, r, r - 1);
                    surfTable.setRowSelectionInterval(r - 1, r - 1);
                    renumber();
                }
            }
        });
        JButton down = new JButton("Down");
        down.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int r = surfTable.getSelectedRow();
                if (r >= 0 && r < surfModel.getRowCount() - 1) {
                    surfModel.moveRow(r, r, r + 1);
                    surfTable.setRowSelectionInterval(r + 1, r + 1);
                    renumber();
                }
            }
        });
        sb.add(add);
        sb.add(rem);
        sb.add(up);
        sb.add(down);
        sp.add(sb, BorderLayout.SOUTH);
        JLabel hint = new JLabel("<html>Optional: a surface can exist only where another one has the given side (a horizon that ends on a fault). "
                + "Leave empty to detect it automatically.</html>");
        hint.setFont(FONT);
        sp.add(hint, BorderLayout.NORTH);
        c.gridy = 1;
        p.add(sp, c);

        JPanel rt = new JPanel(new GridBagLayout());
        rt.setBorder(BorderFactory.createTitledBorder("Rock types"));
        addRow(rt, 0, "Rock type of the region k = offset + k (regions are found automatically from the surfaces)", spOffset, null);
        c.gridy = 2;
        p.add(rt, c);

        JPanel op = new JPanel(new GridBagLayout());
        op.setBorder(BorderFactory.createTitledBorder("Optimisation of the seeds"));
        int r = 0;
        addRow(op, r++, "Maximum L-BFGS iterations", spCIter, null);
        addRow(op, r++, "Convergence tolerance", tfCTol, null);
        addRow(op, r++, "Initial Lloyd iterations", spLloyd, null);
        addRow(op, r++, "Samples per surface", spSamples, null);
        addRow(op, r++, "Random seed", spRandom, null);
        addRow(op, r++, "Threads (0 = all)", spThreads, null);
        JPanel w = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        w.add(new JLabel("lambda"));
        w.add(tfLambda);
        w.add(new JLabel("mu"));
        w.add(tfMu);
        w.add(new JLabel("nu"));
        w.add(tfNu);
        w.add(new JLabel("tau"));
        w.add(tfTau);
        w.setToolTipText("Weights of the energy: cut volume (lambda), small faces (mu), different volumes (nu), tau");
        addRow(op, r++, "Energy weights", w, null);
        JPanel cb = new JPanel(new GridLayout(0, 1));
        cb.add(cbAuto);
        cb.add(cbPairs);
        addRow(op, r++, "Options", cb, null);
        JButton bs = new JButton("...");
        bs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                File f = choose("Starting seeds (in.dat format)", false);
                if (f != null) {
                    tfStart.setText(f.getAbsolutePath());
                }
            }
        });
        tfStart.setToolTipText("Optional: the points of this file are the starting free seeds (conforming_read_indat=1); the seeds on the surfaces are added.");
        addRow(op, r++, "Starting seeds (optional)", tfStart, bs);
        c.gridy = 3;
        p.add(op, c);
        c.gridy = 4;
        c.weighty = 1;
        p.add(new JLabel(" "), c);
        return scroll(p);
    }

    private JPanel outputTab() {
        JPanel p = new JPanel(new GridBagLayout());
        int r = 0;
        addRow(p, r++, "Block names", cmbNames, null);
        addRow(p, r++, "Length of the block names (5-9)", spLen, null);
        addRow(p, r++, "Numbers", cbTwoDigit, null);
        addRow(p, r++, "Boundary blocks: offset added to the rock type", spBoundOffset, null);
        addRow(p, r++, "", cbInfVol, null);
        addRow(p, r++, "", cbBoundInfo, null);
        addRow(p, r++, "", cbVtu, null);
        addRow(p, r++, "", cbPflotran, null);
        addRow(p, r++, "", cbModflow, null);
        taExtra.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        taExtra.setToolTipText("Lines key=value (no spaces, ! starts a comment) added to voro.par. They replace the value chosen in this window.");
        addRow(p, r++, "More voro.par lines", new JScrollPane(taExtra), null);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r;
        c.weighty = 1;
        p.add(new JLabel(" "), c);
        return scroll(p);
    }

    private static JPanel scroll(JPanel p) {
        JPanel w = new JPanel(new BorderLayout());
        JScrollPane sp = new JScrollPane(p);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        w.add(sp, BorderLayout.CENTER);
        w.setPreferredSize(new Dimension(740, 330));
        return w;
    }

    private static void addRow(JPanel p, int row, String label, Component field, Component extra) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.gridy = row;
        c.gridx = 0;
        c.anchor = GridBagConstraints.WEST;
        p.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = field instanceof JTextField || field instanceof JScrollPane || field instanceof JComboBox ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        p.add(field, c);
        if (extra != null) {
            c.gridx = 2;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(extra, c);
        }
    }

    private void renumber() {
        for (int i = 0; i < surfModel.getRowCount(); i++) {
            surfModel.setValueAt(i, i, 0);
        }
    }

    private void updateEnabled() {
        boolean hull = cbHull.isSelected();
        tfHull.setEnabled(hull);
        cmbHull.setEnabled(hull);
        int code = CVT_CODE[cmbCvt.getSelectedIndex()];
        spIter.setEnabled(code > 0);
        tfStop.setEnabled(code == 11);
        spDensity.setEnabled(code == 11 || code == 14);
        tfAlfa.setEnabled(code == 11 || code == 14);
        tfMinDens.setEnabled(code == 11 || code == 14);
        tfMap.setEnabled(code == 11 || code == 14);
        btMap.setEnabled(code == 11 || code == 14);
        spLp.setEnabled(code == 13);
        spSol.setEnabled(code == 14);
        spLap.setEnabled(code == 14);
        tfRefRatio.setEnabled(code == 1);
        tfRefRadius.setEnabled(code == 1);
        boolean cf = tabs.getSelectedIndex() == 1;
        boolean rnd = cbRandSeeds.isSelected();
        cbRock.setEnabled(!cf && !rnd);
        tfSeeds.setEnabled(!rnd);
        btSeeds.setEnabled(!rnd);
        spRandN.setEnabled(rnd);
        spRandSeed.setEnabled(rnd);
    }

    // ------------------------------------------------------------------ files

    private File choose(String title, boolean dirs) {
        JFileChooser fc = LastFolders.chooser(KIND, tfFolder.getText().trim().isEmpty() ? null : new File(tfFolder.getText().trim()));
        fc.setDialogTitle(title);
        if (dirs) {
            fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        }
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return LastFolders.selected(KIND, fc);
        }
        return null;
    }

    private List<File> chooseMany(String title) {
        List<File> out = new ArrayList<File>();
        JFileChooser fc = LastFolders.chooser(KIND, tfFolder.getText().trim().isEmpty() ? null : new File(tfFolder.getText().trim()));
        fc.setDialogTitle(title);
        fc.setMultiSelectionEnabled(true);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File[] fs = fc.getSelectedFiles();
            if (fs != null) {
                for (File f : fs) {
                    out.add(f);
                }
                if (fs.length > 0) {
                    LastFolders.remember(KIND, fs[0]);
                }
            }
        }
        return out;
    }

    private void limitsFromSeeds() {
        if (cbRandSeeds.isSelected() || tfSeeds.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "There is no seeds file: type the limits of the domain.", "Domain", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        try {
            File f = new File(tfSeeds.getText().trim());
            List<double[]> rows = ConvexHullWalls.readNumbers(f);
            List<double[]> pts = new ArrayList<double[]>();
            for (double[] v : rows) {
                if (v.length >= 4) {
                    pts.add(new double[]{v[1], v[2], v[3]});
                }
            }
            setLimits(pts);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The seeds file cannot be read:\n" + ex.getMessage(), "Domain", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void limitsFromHull() {
        try {
            File f = new File(tfHull.getText().trim());
            int fmt = cmbHull.getSelectedIndex();
            List<double[]> pts = fmt == ConvexHullWalls.PLANES ? null : ConvexHullWalls.points(f, fmt);
            if (pts == null) {
                JOptionPane.showMessageDialog(this, "The file holds planes: the limits of the box cannot be taken from them.", "Domain", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            setLimits(pts);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be read:\n" + ex.getMessage(), "Domain", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void setLimits(List<double[]> pts) {
        if (pts.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No point found in the file.", "Domain", JOptionPane.WARNING_MESSAGE);
            return;
        }
        double[] lo = {1e300, 1e300, 1e300}, hi = {-1e300, -1e300, -1e300};
        for (double[] p : pts) {
            for (int k = 0; k < 3; k++) {
                lo[k] = Math.min(lo[k], p[k]);
                hi[k] = Math.max(hi[k], p[k]);
            }
        }
        for (int k = 0; k < 3; k++) {
            tfLim[2 * k].setText(fmt(lo[k]));
            tfLim[2 * k + 1].setText(fmt(hi[k]));
        }
    }

    private static String fmt(double v) {
        return v == Math.rint(v) && Math.abs(v) < 1e12 ? String.valueOf((long) v) : String.format(Locale.US, "%.10g", v);
    }

    // ------------------------------------------------------------------ parameters and input files

    private static double num(JTextField t, String what) throws IOException {
        try {
            return Double.parseDouble(t.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IOException("The value of '" + what + "' is not a number: " + t.getText());
        }
    }

    private static String d(double v) {
        return ConvexHullWalls.plain(v, 12);
    }

    /** Copies a file to the working folder (if it is not already there) and returns the name to write in the lists. */
    private static String bring(File src, File dir, String forcedName) throws IOException {
        String name = forcedName != null ? forcedName : src.getName().replace(' ', '_');
        File dst = new File(dir, name);
        if (!dst.getCanonicalFile().equals(src.getCanonicalFile())) {
            Files.copy(src.toPath(), dst.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }
        return name;
    }

    private static boolean header_line(String t) {
        try {
            Double.parseDouble(t.split("\\s+")[0]);
            return false;
        } catch (NumberFormatException ex) {
            return true;
        }
    }

    /** Writes in.dat from a seeds file, adding the header line if the file has none. */
    private static void writeSeeds(File src, File dir, boolean padRock) throws IOException {
        List<String> lines = new ArrayList<String>();
        BufferedReader r = new BufferedReader(new FileReader(src));
        try {
            String l;
            while ((l = r.readLine()) != null) {
                lines.add(l);
            }
        } finally {
            r.close();
        }
        boolean header = true;
        for (String l : lines) {
            if (l.trim().isEmpty()) {
                continue;
            }
            try {
                Double.parseDouble(l.trim().split("[\\s,;]+")[0]);
                header = false;//the first line starts with a number: the header line is missing
            } catch (NumberFormatException ex) {
                header = true;
            }
            break;
        }
        File dst = new File(dir, "in.dat");
        if (header && !padRock && dst.getCanonicalFile().equals(src.getCanonicalFile())) {
            return;
        }
        PrintWriter w = new PrintWriter(dst, "US-ASCII");
        try {
            if (!header) {
                w.println("id x y z rocktype");
            }
            for (String l : lines) {
                if (!l.trim().isEmpty()) {
                    String t = l.trim().replaceAll("[,;]+", " ");
                    if (padRock && t.split("\\s+").length == 4 && !t.startsWith("#") && !header_line(t)) {
                        t = t + " 0";//rock type column needed when read_rocktype=1
                    }
                    w.println(t);
                }
            }
        } finally {
            w.close();
        }
    }

    /** Writes in.dat with n random seeds, uniform inside the box (and inside the planes Ax+By+Cz < D, if given). */
    private static void writeRandomSeeds(File dir, double[] lim, List<double[]> planes, int n, long seed, boolean rockColumn) throws IOException {
        java.util.Random rnd = new java.util.Random(seed);
        PrintWriter w = new PrintWriter(new File(dir, "in.dat"), "US-ASCII");
        try {
            w.println(rockColumn ? "id x y z rocktype" : "id x y z");
            long tries = 0;
            long maxTries = 1000L * n + 100000L;
            int made = 0;
            while (made < n) {
                if (++tries > maxTries) {
                    throw new IOException("Only " + made + " random seeds fall inside the convex volume: check the limits of the domain.");
                }
                double x = lim[0] + rnd.nextDouble() * (lim[1] - lim[0]);
                double y = lim[2] + rnd.nextDouble() * (lim[3] - lim[2]);
                double z = lim[4] + rnd.nextDouble() * (lim[5] - lim[4]);
                if (planes != null) {
                    boolean inside = true;
                    for (double[] pl : planes) {
                        if (pl[0] * x + pl[1] * y + pl[2] * z >= pl[3]) {
                            inside = false;
                            break;
                        }
                    }
                    if (!inside) {
                        continue;
                    }
                }
                made++;
                w.println(made + " " + d(x) + " " + d(y) + " " + d(z) + (rockColumn ? " 0" : ""));
            }
        } finally {
            w.close();
        }
    }

    /** Makes the input files in the folder and returns the list of what was written. */
    private String prepare(File dir) throws IOException {
        boolean conf = tabs.getSelectedIndex() == 1;
        Map<String, String> par = new LinkedHashMap<String, String>();
        StringBuilder done = new StringBuilder();
        String[] k = {"x_min", "x_max", "y_min", "y_max", "z_min", "z_max"};
        double[] lim = new double[6];
        for (int i = 0; i < 6; i++) {
            lim[i] = num(tfLim[i], tfLim[i].getName());
            par.put(k[i], d(lim[i]));
        }
        for (int a = 0; a < 6; a += 2) {
            if (lim[a] >= lim[a + 1]) {
                throw new IOException("The domain is empty: " + tfLim[a].getName() + " must be smaller than " + tfLim[a + 1].getName() + ".");
            }
        }
        par.put("verbose", "0");
        //walls
        List<double[]> hullPlanes = null;
        if (cbHull.isSelected()) {
            File hf = new File(tfHull.getText().trim());
            if (!hf.isFile()) {
                throw new IOException("The file of the convex volume does not exist: " + tfHull.getText());
            }
            List<double[]> planes = ConvexHullWalls.planes(hf, cmbHull.getSelectedIndex());
            hullPlanes = planes;
            ConvexHullWalls.write(planes, new File(dir, "wallsList.dat"));
            par.put("add_walls", "1");
            done.append("wallsList.dat (").append(planes.size()).append(" planes)\n");
        } else {
            par.put("add_walls", "0");
        }
        //seeds and method
        if (!conf) {
            boolean rnd = cbRandSeeds.isSelected();
            if (rnd) {
                int n = ((Number) spRandN.getValue()).intValue();
                writeRandomSeeds(dir, lim, hullPlanes, n, ((Number) spRandSeed.getValue()).longValue(), cbPly.isSelected());
                done.append("in.dat (").append(n).append(" random seeds)\n");
            } else {
                File sf = new File(tfSeeds.getText().trim());
                if (!sf.isFile()) {
                    throw new IOException("Choose the seed points file, or select the random seed points.");
                }
                writeSeeds(sf, dir, cbPly.isSelected() && !cbRock.isSelected());
                done.append("in.dat\n");
            }
            //VORO2MESH writes the rock types in MESH only with read_rocktype=1 (also needed by the assignment from the surfaces)
            par.put("read_rocktype", (cbRock.isSelected() && !rnd) || cbPly.isSelected() ? "1" : "0");
            par.put("check_4_duplicates", cbDup.isSelected() ? "1" : "0");
            int code = CVT_CODE[cmbCvt.getSelectedIndex()];
            par.put("CVT", String.valueOf(code));
            if (code > 0) {
                par.put("CVT_max_iter", String.valueOf(spIter.getValue()));
            }
            if (code == 11) {
                par.put("CVT_Lloyd_stop_criteria", d(num(tfStop, "stop criterion")));
            }
            if (code == 11 || code == 14) {
                int ex = ((Number) spDensity.getValue()).intValue();
                par.put("i_CVT_example", String.valueOf(ex));
                par.put("cvtw_alfa", d(num(tfAlfa, "exponent")));
                par.put("min_density_value", d(num(tfMinDens, "density threshold")));
                if (ex == 21 || ex == 22 || code == 14) {
                    String m = tfMap.getText().trim();
                    if (!m.isEmpty()) {
                        bring(new File(m), dir, "density_map.dat");
                        done.append("density_map.dat\n");
                    } else if (ex == 21 || ex == 22) {
                        throw new IOException("The density functions 21 and 22 need a density map.");
                    }
                }
            }
            if (code == 13) {
                par.put("Lp_energy_degree", String.valueOf(spLp.getValue()));
            }
            if (code == 14) {
                par.put("lloyd_optimization_n_solution", String.valueOf(spSol.getValue()));
                par.put("n_laplace_iterations", String.valueOf(spLap.getValue()));
            }
            if (code == 1) {
                double ratio = num(tfRefRatio, "refinement ratio");
                if (ratio < 1.0) {
                    if (ratio <= 0) {
                        throw new IOException("The refinement ratio must be between 0 and 1.");
                    }
                    par.put("CVT_refine_ratio", d(ratio));
                    par.put("CVT_refine_radius", d(num(tfRefRadius, "refinement radius")));
                }
            }
            if (cbPly.isSelected()) {
                if (plyModel.getRowCount() == 0) {
                    throw new IOException("Add the closed surfaces for the rock types, or clear the option.");
                }
                PrintWriter w = new PrintWriter(new File(dir, "PLY_FileList.dat"), "US-ASCII");
                try {
                    for (int i = 0; i < plyModel.getRowCount(); i++) {
                        w.println(bring(new File(String.valueOf(plyModel.getValueAt(i, 0))), dir, null));
                    }
                } finally {
                    w.close();
                }
                par.put("assign_rocktye_by_ply_surfaces", "1");
                par.put("cut_blocks_up_down", cbCut.isSelected() ? "1" : "0");
                done.append("PLY_FileList.dat (").append(plyModel.getRowCount()).append(" surfaces)\n");
            }
        } else {
            if (surfModel.getRowCount() == 0) {
                throw new IOException("Add at least one surface (PLY file).");
            }
            par.put("CVT", "0");
            par.put("conforming_voronoi", "1");
            par.put("read_rocktype", "1");//without it the rock types of the regions are not written in MESH
            par.put("conforming_surfaces_file", "ConformingSurfaces.dat");
            par.put("conforming_n_points", String.valueOf(spN.getValue()));
            PrintWriter w = new PrintWriter(new File(dir, "ConformingSurfaces.dat"), "US-ASCII");
            try {
                for (int i = 0; i < surfModel.getRowCount(); i++) {
                    String name = bring(new File(String.valueOf(surfModel.getValueAt(i, 1))), dir, null);
                    String vref = String.valueOf(surfModel.getValueAt(i, 2)).trim();
                    String vsign = String.valueOf(surfModel.getValueAt(i, 3)).trim();
                    if (!vref.isEmpty() || !vsign.isEmpty()) {
                        if (vref.isEmpty() || vsign.isEmpty()) {
                            throw new IOException("Surface " + i + ": give both the limiting surface number and the side, or none.");
                        }
                        try {
                            int ref = Integer.parseInt(vref), sg = Integer.parseInt(vsign);
                            if (ref < 0 || ref >= surfModel.getRowCount() || ref == i || (sg != 1 && sg != -1)) {
                                throw new NumberFormatException();
                            }
                        } catch (NumberFormatException ex) {
                            throw new IOException("Surface " + i + ": the limiting surface must be another surface of the list and the side +1 or -1.");
                        }
                        w.println(name + "," + vref + "," + vsign);
                    } else {
                        w.println(name);
                    }
                }
            } finally {
                w.close();
            }
            done.append("ConformingSurfaces.dat (").append(surfModel.getRowCount()).append(" surfaces)\n");
            String st = tfStart.getText().trim();
            if (!st.isEmpty()) {
                File sf = new File(st);
                if (!sf.isFile()) {
                    throw new IOException("The file of the starting seeds does not exist: " + st);
                }
                writeSeeds(sf, dir, true);
                par.put("conforming_read_indat", "1");
                done.append("in.dat\n");
            } else {
                par.put("conforming_read_indat", "0");
            }
            par.put("conforming_max_iter", String.valueOf(spCIter.getValue()));
            par.put("conforming_conv_tol", tfCTol.getText().trim());
            num(tfCTol, "convergence tolerance");
            par.put("conforming_auto_limits", cbAuto.isSelected() ? "1" : "0");
            par.put("conforming_lambda", d(num(tfLambda, "lambda")));
            par.put("conforming_mu", d(num(tfMu, "mu")));
            par.put("conforming_nu", d(num(tfNu, "nu")));
            par.put("conforming_tau", d(num(tfTau, "tau")));
            par.put("conforming_lloyd_iter", String.valueOf(spLloyd.getValue()));
            par.put("conforming_surface_samples", String.valueOf(spSamples.getValue()));
            par.put("conforming_seed", String.valueOf(spRandom.getValue()));
            par.put("conforming_threads", String.valueOf(spThreads.getValue()));
            par.put("conforming_surface_pairs", cbPairs.isSelected() ? "1" : "0");
            par.put("conforming_rocktype_offset", String.valueOf(spOffset.getValue()));
        }
        //output
        par.put("block_names_format", String.valueOf(cmbNames.getSelectedIndex()));
        par.put("len_char_eleme_name", String.valueOf(spLen.getValue()));
        par.put("two_digit", cbTwoDigit.isSelected() ? "1" : "0");
        par.put("write_tough2viewer_dat", "2");//needed to show the grid
        par.put("print_vtkXML_file", cbVtu.isSelected() ? "1" : "0");
        par.put("write_boundary_info", cbBoundInfo.isSelected() ? "1" : "0");
        par.put("write_boundary_surface", cbBoundInfo.isSelected() ? "1" : "0");
        par.put("assign_infinite_volume_to_boundary", cbInfVol.isSelected() ? "1" : "0");
        int off = ((Number) spBoundOffset.getValue()).intValue();
        if (off > 0) {
            par.put("offset_rocktype_boundary", String.valueOf(off));
        }
        par.put("write_pflotran_grid", cbPflotran.isSelected() ? "1" : "0");
        if (cbModflow.isSelected()) {
            par.put("generate_modflow6_full3d", "1");
            par.put("modflow6_prefix", "model");
        }
        for (String l : taExtra.getText().split("\\r?\\n")) {
            String t = l.trim();
            int c = t.indexOf('!');
            if (c >= 0) {
                t = t.substring(0, c).trim();
            }
            int e = t.indexOf('=');
            if (e > 0 && !t.startsWith("end")) {
                par.put(t.substring(0, e).trim(), t.substring(e + 1).trim());
            }
        }
        PrintWriter w = new PrintWriter(new File(dir, "voro.par"), "US-ASCII");
        try {
            w.println("!voro.par written by TOUGH2Viewer");
            for (Map.Entry<String, String> en : par.entrySet()) {
                w.println(en.getKey() + "=" + en.getValue());
            }
            w.println("end=end");
        } finally {
            w.close();
        }
        done.insert(0, "voro.par\n");
        return done.toString();
    }

    // ------------------------------------------------------------------ import of voro.par

    /** Values of a voro.par: the keys are not case sensitive; the keys that are read are marked. */
    private static final class ParValues {
        final Map<String, String> values = new LinkedHashMap<String, String>();
        final Map<String, String> original = new LinkedHashMap<String, String>();
        final java.util.Set<String> used = new java.util.HashSet<String>();

        String get(String key) {
            String k = key.toLowerCase(Locale.ROOT);
            used.add(k);
            return values.get(k);
        }

        boolean on(String key) {
            String v = get(key);
            return v != null && (v.equals("1") || v.equalsIgnoreCase(".true.") || v.equalsIgnoreCase("true"));
        }

        void ignore(String... keys) {
            for (String k : keys) {
                used.add(k.toLowerCase(Locale.ROOT));
            }
        }
    }

    private static String clean(String v) {
        String t = v.trim();
        if (t.length() >= 2 && (t.startsWith("'") && t.endsWith("'") || t.startsWith("\"") && t.endsWith("\""))) {
            t = t.substring(1, t.length() - 1).trim();
        }
        return t.replaceAll("(?<=[0-9.])[dD](?=[+-]?[0-9])", "e");//Fortran exponent
    }

    private static int toInt(String v) {
        return (int) Math.round(Double.parseDouble(clean(v)));
    }

    private void importPar() {
        File f = choose("voro.par of another run", false);
        if (f == null) {
            return;
        }
        try {
            importPar(f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Import voro.par", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Fills the windows with the values of a voro.par; the keys that the windows do not have go to "More voro.par lines". */
    private void importPar(File f) throws IOException {
        ParValues pv = new ParValues();
        BufferedReader r = new BufferedReader(new FileReader(f));
        try {
            String l;
            while ((l = r.readLine()) != null) {
                String t = l.trim();
                int c = t.indexOf('!');
                if (c >= 0) {
                    t = t.substring(0, c).trim();
                }
                int e = t.indexOf('=');
                if (e > 0) {
                    String key = t.substring(0, e).trim();
                    pv.values.put(key.toLowerCase(Locale.ROOT), t.substring(e + 1).trim());
                    pv.original.put(key.toLowerCase(Locale.ROOT), key);
                }
            }
        } finally {
            r.close();
        }
        if (pv.values.isEmpty()) {
            throw new IOException("No key=value line in " + f.getName() + ".");
        }
        File dir = f.getAbsoluteFile().getParentFile();
        StringBuilder said = new StringBuilder();
        StringBuilder warn = new StringBuilder();
        String[] lk = {"x_min", "x_max", "y_min", "y_max", "z_min", "z_max"};
        for (int i = 0; i < 6; i++) {
            String v = pv.get(lk[i]);
            if (v != null) {
                tfLim[i].setText(clean(v));
            }
        }
        //domain limited by planes
        if (pv.on("add_walls")) {
            File wl = new File(dir, "wallsList.dat");
            if (wl.isFile()) {
                cbHull.setSelected(true);
                cmbHull.setSelectedIndex(ConvexHullWalls.PLANES);
                tfHull.setText(wl.getAbsolutePath());
                said.append("convex volume: ").append(wl.getAbsolutePath()).append("\n");
            } else {
                warn.append("add_walls=1 but wallsList.dat is not in ").append(dir).append(" (the convex volume is not set)\n");
            }
        } else {
            cbHull.setSelected(false);
        }
        boolean conf = pv.on("conforming_voronoi");
        pv.ignore("verbose", "write_tough2viewer_dat", "write_boundary_surface", "modflow6_prefix", "end", "conforming_surfaces_file");
        try {
            if (!conf) {
                tabs.setSelectedIndex(0);
                String v = pv.get("read_rocktype");
                cbRock.setSelected(pv.on("read_rocktype"));
                if (pv.get("check_4_duplicates") != null) {
                    cbDup.setSelected(pv.on("check_4_duplicates"));
                }
                File in = new File(dir, "in.dat");
                if (in.isFile()) {
                    tfSeeds.setText(in.getAbsolutePath());
                    cbRandSeeds.setSelected(false);
                    said.append("seed points file: ").append(in.getAbsolutePath()).append("\n");
                } else {
                    warn.append("in.dat is not in ").append(dir).append(" (choose the seed points file)\n");
                }
                int code = 0;
                if (pv.get("CVT") != null) {
                    code = toInt(pv.get("CVT"));
                }
                int idx = -1;
                for (int i = 0; i < CVT_CODE.length; i++) {
                    if (CVT_CODE[i] == code) {
                        idx = i;
                    }
                }
                if (idx >= 0) {
                    cmbCvt.setSelectedIndex(idx);
                } else {
                    cmbCvt.setSelectedIndex(0);
                    pv.used.remove("cvt");//kept in the extra lines
                    warn.append("CVT=").append(code).append(" is not in the window: kept in 'More voro.par lines'\n");
                }
                if (pv.get("CVT_max_iter") != null) {
                    spIter.setValue(toInt(pv.get("CVT_max_iter")));
                }
                if (pv.get("CVT_Lloyd_stop_criteria") != null) {
                    tfStop.setText(clean(pv.get("CVT_Lloyd_stop_criteria")));
                }
                if (pv.get("i_CVT_example") != null) {
                    spDensity.setValue(toInt(pv.get("i_CVT_example")));
                }
                if (pv.get("cvtw_alfa") != null) {
                    tfAlfa.setText(clean(pv.get("cvtw_alfa")));
                }
                if (pv.get("min_density_value") != null) {
                    tfMinDens.setText(clean(pv.get("min_density_value")));
                }
                if (pv.get("Lp_energy_degree") != null) {
                    spLp.setValue(toInt(pv.get("Lp_energy_degree")));
                }
                if (pv.get("lloyd_optimization_n_solution") != null) {
                    spSol.setValue(toInt(pv.get("lloyd_optimization_n_solution")));
                }
                if (pv.get("n_laplace_iterations") != null) {
                    spLap.setValue(toInt(pv.get("n_laplace_iterations")));
                }
                if (pv.get("CVT_refine_ratio") != null) {
                    tfRefRatio.setText(clean(pv.get("CVT_refine_ratio")));
                }
                if (pv.get("CVT_refine_radius") != null) {
                    tfRefRadius.setText(clean(pv.get("CVT_refine_radius")));
                }
                File dm = new File(dir, "density_map.dat");
                if (dm.isFile() && (code == 14 || (pv.values.get("i_cvt_example") != null && toInt(pv.values.get("i_cvt_example")) >= 21))) {
                    tfMap.setText(dm.getAbsolutePath());
                }
                boolean ply = pv.on("assign_rocktye_by_ply_surfaces");
                cbPly.setSelected(ply);
                cbCut.setSelected(pv.on("cut_blocks_up_down"));
                plyModel.setRowCount(0);
                if (ply) {
                    File lf = new File(dir, "PLY_FileList.dat");
                    if (lf.isFile()) {
                        for (String n : readNames(lf)) {
                            plyModel.addRow(new Object[]{resolve(dir, n)});
                        }
                        said.append("closed surfaces for the rock types: ").append(plyModel.getRowCount()).append("\n");
                    } else {
                        warn.append("PLY_FileList.dat is not in ").append(dir).append("\n");
                    }
                }
            } else {
                tabs.setSelectedIndex(1);
                pv.ignore("CVT", "read_rocktype", "check_4_duplicates", "conforming_read_indat");
                if (pv.get("conforming_n_points") != null) {
                    spN.setValue(toInt(pv.get("conforming_n_points")));
                }
                if (pv.get("conforming_max_iter") != null) {
                    spCIter.setValue(toInt(pv.get("conforming_max_iter")));
                }
                if (pv.get("conforming_conv_tol") != null) {
                    tfCTol.setText(clean(pv.get("conforming_conv_tol")));
                }
                if (pv.get("conforming_auto_limits") != null) {
                    cbAuto.setSelected(pv.on("conforming_auto_limits"));
                }
                if (pv.get("conforming_lambda") != null) {
                    tfLambda.setText(clean(pv.get("conforming_lambda")));
                }
                if (pv.get("conforming_mu") != null) {
                    tfMu.setText(clean(pv.get("conforming_mu")));
                }
                if (pv.get("conforming_nu") != null) {
                    tfNu.setText(clean(pv.get("conforming_nu")));
                }
                if (pv.get("conforming_tau") != null) {
                    tfTau.setText(clean(pv.get("conforming_tau")));
                }
                if (pv.get("conforming_lloyd_iter") != null) {
                    spLloyd.setValue(toInt(pv.get("conforming_lloyd_iter")));
                }
                if (pv.get("conforming_surface_samples") != null) {
                    spSamples.setValue(toInt(pv.get("conforming_surface_samples")));
                }
                if (pv.get("conforming_seed") != null) {
                    spRandom.setValue(toInt(pv.get("conforming_seed")));
                }
                if (pv.get("conforming_threads") != null) {
                    spThreads.setValue(toInt(pv.get("conforming_threads")));
                }
                if (pv.get("conforming_surface_pairs") != null) {
                    cbPairs.setSelected(pv.on("conforming_surface_pairs"));
                }
                if (pv.get("conforming_rocktype_offset") != null) {
                    spOffset.setValue(toInt(pv.get("conforming_rocktype_offset")));
                }
                tfStart.setText("");
                if (pv.values.get("conforming_read_indat") != null && pv.values.get("conforming_read_indat").equals("1")) {
                    File in = new File(dir, "in.dat");
                    if (in.isFile()) {
                        tfStart.setText(in.getAbsolutePath());
                    } else {
                        warn.append("conforming_read_indat=1 but in.dat is not in ").append(dir).append("\n");
                    }
                }
                surfModel.setRowCount(0);
                String sf = pv.values.get("conforming_surfaces_file");
                File sl = new File(dir, sf == null ? "ConformingSurfaces.dat" : clean(sf));
                if (sl.isFile()) {
                    for (String n : readNames(sl)) {
                        String[] t = n.split(",");
                        surfModel.addRow(new Object[]{surfModel.getRowCount(), resolve(dir, t[0].trim()),
                            t.length > 2 ? t[1].trim() : "", t.length > 2 ? t[2].trim() : ""});
                    }
                    said.append("surfaces: ").append(surfModel.getRowCount()).append("\n");
                } else {
                    warn.append("The list of surfaces ").append(sl.getName()).append(" is not in ").append(dir).append("\n");
                }
            }
        } catch (NumberFormatException ex) {
            throw new IOException("A value of " + f.getName() + " is not a number: " + ex.getMessage());
        }
        //output
        if (pv.get("block_names_format") != null) {
            int v = toInt(pv.get("block_names_format"));
            cmbNames.setSelectedIndex(v == 1 ? 1 : 0);
        }
        try {
            if (pv.get("len_char_eleme_name") != null) {
                spLen.setValue(Math.max(5, Math.min(9, toInt(pv.get("len_char_eleme_name")))));
            }
            if (pv.get("offset_rocktype_boundary") != null) {
                spBoundOffset.setValue(Math.max(0, toInt(pv.get("offset_rocktype_boundary"))));
            }
        } catch (NumberFormatException ex) {
            warn.append("A numeric value of the output is not valid: ").append(ex.getMessage()).append("\n");
        }
        if (pv.get("two_digit") != null) {
            cbTwoDigit.setSelected(pv.on("two_digit"));
        }
        cbVtu.setSelected(pv.on("print_vtkXML_file"));
        cbBoundInfo.setSelected(pv.on("write_boundary_info"));
        cbInfVol.setSelected(pv.on("assign_infinite_volume_to_boundary"));
        cbPflotran.setSelected(pv.on("write_pflotran_grid"));
        cbModflow.setSelected(pv.on("generate_modflow6_full3d"));
        //what the windows do not have
        StringBuilder extra = new StringBuilder();
        int nExtra = 0;
        for (Map.Entry<String, String> en : pv.values.entrySet()) {
            if (!pv.used.contains(en.getKey())) {
                extra.append(pv.original.get(en.getKey())).append('=').append(en.getValue()).append('\n');
                nExtra++;
            }
        }
        taExtra.setText(extra.toString());
        updateEnabled();
        append("Imported " + f.getAbsolutePath() + ": " + (conf ? "number of points and surfaces" : "seed points file") + " mode, "
                + (pv.values.size() - nExtra) + " keys set in the windows, " + nExtra + " kept in 'More voro.par lines' (tab Output)\n" + said + warn);
        if (warn.length() > 0) {
            JOptionPane.showMessageDialog(this, "Imported with notes:\n" + warn, "Import voro.par", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /** Non-empty lines of a list file. */
    private static List<String> readNames(File f) throws IOException {
        List<String> out = new ArrayList<String>();
        BufferedReader r = new BufferedReader(new FileReader(f));
        try {
            String l;
            while ((l = r.readLine()) != null) {
                String t = l.trim();
                if (!t.isEmpty() && !t.startsWith("!") && !t.startsWith("#")) {
                    out.add(t);
                }
            }
        } finally {
            r.close();
        }
        return out;
    }

    /** Full path of a file named in a list: relative to the folder of the list if it is there. */
    private static String resolve(File dir, String name) {
        File a = new File(name);
        if (a.isAbsolute()) {
            return a.getPath();
        }
        File b = new File(dir, name);
        return b.isFile() ? b.getAbsolutePath() : name;
    }

    // ------------------------------------------------------------------ run

    private void append(final String s) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                log.append(s);
                log.setCaretPosition(log.getDocument().getLength());
            }
        });
    }

    private void start(final boolean run) {
        String fs = tfFolder.getText().trim();
        if (fs.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Choose the working folder.", "VORO2MESH", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        final File dir = new File(fs);
        if (!dir.isDirectory() && !dir.mkdirs()) {
            JOptionPane.showMessageDialog(this, "The working folder cannot be created:\n" + fs, "VORO2MESH", JOptionPane.ERROR_MESSAGE);
            return;
        }
        LastFolders.remember(KIND, dir);
        final String exe = tfExe.getText().trim().isEmpty() ? OsUtil.resolveExecutable(dir.getAbsolutePath(), "voro2mesh") : tfExe.getText().trim();
        if (run && new File(dir, "MESH").exists() && JOptionPane.showConfirmDialog(this,
                "The folder already has a MESH file and the results of a previous run: they will be deleted and made again.\nContinue?",
                "VORO2MESH", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        if (run) {
            String locked = removeOldResults(dir);
            if (locked != null) {
                JOptionPane.showMessageDialog(this, "These results of a previous run cannot be replaced because another program is using them:\n" + locked
                        + "\nClose them (viewers, editors, a loaded model that uses the folder) and try again.", "VORO2MESH", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        final String written;
        try {
            written = prepare(dir);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "VORO2MESH", JOptionPane.WARNING_MESSAGE);
            return;
        }
        log.setText("");
        append("Files written in " + dir.getAbsolutePath() + ":\n" + written);
        if (cbHull.isSelected()) {
            lbHull.setText("Planes written in wallsList.dat");
        }
        if (!run) {
            return;
        }
        final long t0 = System.currentTimeMillis();
        btRun.setText("Stop");
        btWrite.setEnabled(false);
        Thread th = new Thread(new Runnable() {
            public void run() {
                int code = -1;
                String err = null;
                try {
                    ProcessBuilder pb = new ProcessBuilder(exe);
                    pb.directory(dir);
                    pb.redirectErrorStream(true);
                    append("Running " + exe + "\n");
                    Process p = pb.start();
                    process = p;
                    p.getOutputStream().close();
                    BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                    String l;
                    int n = 0;
                    while ((l = r.readLine()) != null) {
                        if (n++ < 5000) {
                            append(l + "\n");
                        }
                    }
                    code = p.waitFor();
                } catch (Exception ex) {
                    err = ex.toString();
                }
                process = null;
                final int exit = code;
                final String error = err;
                final double secs = (System.currentTimeMillis() - t0) / 1000.0;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        btRun.setText("Make the grid");
                        btWrite.setEnabled(true);
                        finished(dir, exit, error, secs, t0);
                    }
                });
            }
        }, "voro2mesh");
        th.setDaemon(true);
        th.start();
    }

    /** Output files of voro2mesh that are made again at every run. */
    private static final String[] RESULTS = {"MESH", "MESH.csv", "INCON", "GENER", "tough2viewer.dat", "voronoi2.vtu", "Voronoi3_0.vtu",
        "statistic.log", "log.log", "voro2mesh.log", "in.CVT.dat", "in.CVT_Lloyd_weighted.dat", "in.conforming.dat", "conforming_report.txt",
        "WallsList_as_read.dat"};

    /** Deletes the results of a previous run (so a stale file can never be taken for a new one). Returns the names that cannot be deleted, or null. */
    private static String removeOldResults(File dir) {
        StringBuilder bad = new StringBuilder();
        for (String n : RESULTS) {
            File f = new File(dir, n);
            if (f.exists() && !f.delete()) {
                bad.append("  ").append(n).append("\n");
            }
        }
        return bad.length() == 0 ? null : bad.toString();
    }

    private void finished(File dir, int exit, String error, double secs, long t0) {
        if (error != null) {
            append("\nvoro2mesh could not be started: " + error + "\n");
            JOptionPane.showMessageDialog(this, "voro2mesh could not be started:\n" + error
                    + "\n\nPut voro2mesh in the working folder or in the PATH, or choose it with 'voro2mesh program'.", "VORO2MESH", JOptionPane.ERROR_MESSAGE);
            return;
        }
        File mesh = new File(dir, "MESH");
        for (String n : RESULTS) {
            File f = new File(dir, n);
            if (f.exists() && f.lastModified() < t0 - 2000) {
                append("Warning: " + n + " was not updated by this run.\n");
            }
        }
        append(String.format(Locale.US, "\nvoro2mesh finished (exit code %d, %.1f s).\n", exit, secs));
        if (!mesh.isFile() || mesh.lastModified() < t0 - 2000) {
            String[] ls = log.getText().trim().split("\\r?\\n");
            StringBuilder tail = new StringBuilder();
            for (int i = Math.max(0, ls.length - 8); i < ls.length; i++) {
                tail.append(ls[i].length() > 110 ? ls[i].substring(0, 110) : ls[i]).append("\n");
            }
            JOptionPane.showMessageDialog(this, "voro2mesh did not write a new MESH file (exit code " + exit + ").\nLast messages:\n\n" + tail
                    + "\nSee the messages in the window and voro2mesh.log in the folder.", "VORO2MESH", JOptionPane.WARNING_MESSAGE);
            return;
        }
        File dat = new File(dir, "tough2viewer.dat");
        File t4 = Tough2Viewer.dataobj == null ? null : Tough2Viewer.dataobj.t4InputFile;
        boolean haveT4 = t4 != null && t4.isFile();
        JCheckBox insert = new JCheckBox(haveT4 ? "Insert the grid in the ELEME and CONNE blocks of the TOUGH4 input " + t4.getName()
                : "Insert the grid in a TOUGH4 input (no TOUGH4 input file is loaded)", haveT4);
        insert.setEnabled(haveT4);
        JTextArea msg = new JTextArea("Grid ready: " + mesh.getAbsolutePath() + "\nLoad it now as the grid of the current model?");
        msg.setEditable(false);
        msg.setOpaque(false);
        JPanel body = new JPanel(new BorderLayout(0, 8));
        body.add(msg, BorderLayout.CENTER);
        body.add(insert, BorderLayout.SOUTH);
        Object[] opts = {"Load and show in 3D", "Load in memory", "Do not load"};
        int k = JOptionPane.showOptionDialog(this, body, "VORO2MESH", JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, opts, opts[0]);
        if (k == 0 || k == 1) {
            //a Voronoi grid is loaded as in the Voro++ mesh window (tough2viewer.dat, then the mesh, then the empty model):
            //the cartesian loader of New grid does not accept it
            if (!dat.isFile() || dat.lastModified() < t0 - 2000) {
                append("tough2viewer.dat was not written by this run: the grid cannot be shown.\n");
                JOptionPane.showMessageDialog(this, "voro2mesh did not write a new tough2viewer.dat: the Voronoi cells cannot be loaded.", "VORO2MESH", JOptionPane.WARNING_MESSAGE);
            } else if (!(Tough2Viewer.dataobj.get_dataLoaded() && JOptionPane.showConfirmDialog(this,
                    "A model is already loaded: the new grid will replace its grid and its data.\nContinue?",
                    "Load the grid", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION)) {
                RadialWedge.loadVoronoi(this, mesh, dat, k == 0);
            }
        }
        if (k >= 0 && haveT4 && insert.isSelected()) {
            try {
                T4Input in = T4Input.read(mesh);
                List<String> eleme = null, conne = null;
                for (T4Input.Block b : in.blocks) {
                    if ("ELEME".equals(b.keyword)) {
                        eleme = b.lines;
                    } else if ("CONNE".equals(b.keyword)) {
                        conne = b.lines;
                    }
                }
                if (eleme == null || conne == null) {
                    throw new IOException("the MESH file has no ELEME or CONNE block");
                }
                T4GridSync.insertMesh(this, t4, eleme, conne, "VORO2MESH grid");
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "The grid cannot be put in the TOUGH4 input:\n" + ex.getMessage(), "VORO2MESH", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    public void dispose() {
        Process p = process;
        if (p != null) {
            p.destroy();//the program started by this window
        }
        super.dispose();
    }
}
