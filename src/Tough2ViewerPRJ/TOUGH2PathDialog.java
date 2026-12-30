package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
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
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;

/**
 * Pathline computation with TOUGH2Path. The window collects the input files of the TOUGH2 simulation (MESH, tough2viewer.dat,
 * output file with the velocities between the blocks), the seed points and the parameters; every run is made in a new sub-folder of
 * the folder of the model (yyyy_MM_dd_HH_mm_ss_Tough2Path) where the input files, the parameters (TOUGH2Path.par), the log and the
 * results stay. At the end the pathlines (VTP file) are loaded in the 3D views.
 * With a BOAST model loaded the window asks for the inter-block flow file (.FLO) written by BOAST3_UNIBO (TOUGH2Path 2.1, Grid_Type=4);
 * the lengths are kept in feet (boast_units=1) so that the seed points and the pathlines are in the coordinates of the BOAST model.
 */
public final class TOUGH2PathDialog extends JDialog {

    private static final Font FONT = new Font("Dialog", Font.PLAIN, 12);
    private static final String KIND = "TOUGH2PATH";

    private final JTextField tfFolder = new JTextField(46);
    private final JTextField tfMesh = new JTextField(46);
    private final JTextField tfDat = new JTextField(46);
    private final JTextField tfOut = new JTextField(46);
    private final JTextField tfGener = new JTextField(46);
    private final JTextField tfExe = new JTextField(46);
    private final JComboBox<String> cmbVel = new JComboBox<String>();
    private final JLabel lbOut = new JLabel(" ");
    private final JTextArea taSeeds = new JTextArea(7, 40);
    private final JComboBox<String> cmbGener = new JComboBox<String>(new String[]{
        "Only the points above", "Points above + centre of each GENER block", "Points above + each face of the GENER blocks"});
    private final JCheckBox cbEnding = new JCheckBox("Stop the paths at ending points (file with x y z r, one line per seed point)");
    private final JTextField tfEnding = new JTextField(34);
    private final JSpinner spCircleN = new JSpinner(new SpinnerNumberModel(12, 3, 10000, 1));
    private final JCheckBox cbCircleAuto = new JCheckBox("block side", true);
    private final JTextField tfCircleR = new JTextField(7);
    private final JSpinner spSphereN = new JSpinner(new SpinnerNumberModel(40, 4, 100000, 1));
    private final JCheckBox cbSphereAuto = new JCheckBox("largest block side", true);
    private final JTextField tfSphereR = new JTextField(7);
    private SeedGenerator geometry;
    private String geometryKey = "";
    private String velocityKey = "";

    private final JTextField tfDx = new JTextField("0.1", 9);
    private final JTextField tfDxRed = new JTextField("10", 9);
    private final JCheckBox cbAuto = new JCheckBox("Step adapted to the size of each block", true);
    private final JSpinner spIter = new JSpinner(new SpinnerNumberModel(20000, 100, 100000000, 1000));
    private final JTextField tfVmin = new JTextField("1e-30", 9);
    private final JTextField tfTmax = new JTextField("1e55", 9);
    private final JTextField tfT0 = new JTextField("0", 9);
    /** BOAST: slider with the output time steps of the .FLO file; it sets the starting time (the beginning of the step). */
    private final javax.swing.JSlider slStep = new javax.swing.JSlider(1, 1, 1);
    private final JLabel lbStep = new JLabel(" ");
    private final JLabel lbT0 = new JLabel("starting_time (s)");
    private final JLabel lbTmax = new JLabel("time_max (s)");
    private java.util.List<Double> stepTimes = new java.util.ArrayList<Double>();
    private boolean stepAdjusting = false;
    private final JComboBox<String> cmbMethod = new JComboBox<String>(new String[]{"Heun", "Runge-Kutta"});
    private final JTextField tfToler1 = new JTextField("0.01", 9);
    private final JTextField tfTolerArea = new JTextField("0.02", 9);
    private final JTextField tfTolerDom = new JTextField("0.01", 9);
    private final JTextField tfSpacing = new JTextField("1.0", 9);
    private final JCheckBox cbDat = new JCheckBox("Write path<N>.dat for every pathline", false);
    private final JCheckBox cbCsv = new JCheckBox("Write paths_log.csv (start and end of each path)", false);
    private final JCheckBox cbSteps = new JCheckBox("Write a VTP file for every time step of the output", false);
    private final JCheckBox cbNodeVel = new JCheckBox("Write the velocity of the blocks (Node_vel files)", false);

    private final JTextArea log = new JTextArea(9, 80);
    private final JButton btRun = new JButton("Compute pathlines");
    private final JButton btWrite = new JButton("Write the input files only");
    private final JButton btCheck = new JButton("Check output file");
    private final JButton btClose = new JButton("Close");
    //MODFLOW 6 model loaded in the viewer: the window asks for the MODFLOW files instead of the TOUGH2 ones
    private final boolean modflowMode;
    private final JComboBox<String> cmbMfType = new JComboBox<String>(new String[]{"2D", "2.5D", "Full Voronoi 3D"});
    private final JLabel lbMfType = new JLabel(" ");
    private final JTextField tfGrb = new JTextField(46);
    private final JTextField tfCbc = new JTextField(46);
    private final JTextField tfV3d = new JTextField(46);
    private final JTextField tfPorosity = new JTextField("0.3", 9);
    private final JTextField tfEndPk = new JTextField("WEL,DRN,CHD,GHB,RIV", 20);
    private final JTextField tfTopPk = new JTextField("RCH,EVT", 14);
    private final JTextField tfPlaneZ = new JTextField(9);
    private final JTextField tfWel = new JTextField(46);
    //BOAST model loaded in the viewer: the window asks for the .FLO file of BOAST3_UNIBO instead of the TOUGH2 ones
    private final boolean boastMode;
    private final JTextField tfFlo = new JTextField(46);
    private final JComboBox<String> cmbBoastPhase = new JComboBox<String>(new String[]{"Oil", "Water", "Free gas"});
    private final JComboBox<String> cmbBoastVel = new JComboBox<String>(new String[]{
        "Pore velocity: Darcy / (porosity x saturation), as VEL of TOUGH2", "Darcy velocity / constant porosity (below)", "Darcy velocity (no porosity)"});
    private final JTextField tfBoastPor = new JTextField("0.2", 9);
    private final JCheckBox cbBoastLast = new JCheckBox("Use only the last output time of the flows (default: all the output times)", false);
    private final List<Component> grpBoast = new ArrayList<Component>();//only for BOAST models
    private JPanel centresPanel;
    private final JCheckBox cbCentresFlow = new JCheckBox("only the blocks where the phase flows at the time step of the starting time", true);
    private final JLabel lbAround2d = new JLabel();
    private final JLabel lbUnit2d = new JLabel("m");
    private final JLabel lbUnit3d = new JLabel("m");
    private final JLabel lbAround3d = new JLabel();
    private JPanel around2dPanel;
    private JPanel around3dPanel;
    private final JCheckBox cbLastStep = new JCheckBox("Use only the last time step of the flows (default: all the time steps)", false);
    private final List<Component> grpT2 = new ArrayList<Component>();//only for TOUGH2 models
    private final List<Component> grpMesh = new ArrayList<Component>();//MESH + tough2viewer.dat: TOUGH2, MODFLOW 2D and 2.5D
    private final List<Component> grpMf = new ArrayList<Component>();//only for MODFLOW models
    private final List<Component> grpV3d = new ArrayList<Component>();//MODFLOW full 3D
    private final List<Component> grpMf2d = new ArrayList<Component>();//MODFLOW 2D
    private volatile Process process;
    private T2OutScan scanResult;

    private TOUGH2PathDialog(Window owner) {
        super(owner, "Pathline computation (TOUGH2Path)", ModalityType.MODELESS);
        modflowMode = Tough2Viewer.dataobj != null && Tough2Viewer.dataobj.modflow_model;
        boastMode = !modflowMode && Tough2Viewer.dataobj != null && Tough2Viewer.dataobj.boastInput != null;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        buildGui();
        fillDefaults();
        applyMode();
        pack();
        setMinimumSize(new Dimension(780, 680));
        setLocationRelativeTo(owner);
    }

    /** Opens the window. */
    public static void open(Component parent) {
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (w == null && parent instanceof Window) {
            w = (Window) parent;
        }
        new TOUGH2PathDialog(w).setVisible(true);
    }

    // ------------------------------------------------------------------ interface

    private void buildGui() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(FONT);

        JPanel in = new JPanel(new GridBagLayout());
        in.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        int r = 0;
        addRow(in, r++, "Model folder", tfFolder, browseFolder(tfFolder, "Folder of the model (the results are made in a sub-folder)"));
        addRow(in, r++, "MODFLOW grid", cmbMfType, lbMfType, grpMf);
        addRow(in, r++, "Grid file (.grb)", tfGrb, browseFile(tfGrb, "MODFLOW 6 binary grid file (.grb)"), grpMf);
        addRow(in, r++, "Flows file (.cbc)", tfCbc, browseFile(tfCbc, "MODFLOW 6 cell-by-cell budget file (.cbc, with FLOW-JA-FACE)"), grpMf);
        addRow(in, r++, "Cell geometry (.v3d)", tfV3d, browseFile(tfV3d, "Geometry of the polyhedra (.v3d) written by VORO2MESH"), grpV3d);
        addRow(in, r++, "BOAST flow file (.FLO)", tfFlo, browseFile(tfFlo, "Inter-block flow file (.FLO) written by BOAST3_UNIBO"), grpBoast);
        addRow(in, r++, "Phase", cmbBoastPhase, new JLabel("boast_phase: the paths follow the flow of this phase"), grpBoast);
        addRow(in, r++, "Velocity", cmbBoastVel, null, grpBoast);
        addRow(in, r++, "Porosity", tfBoastPor, new JLabel("boast_porosity (only for the constant porosity)"), grpBoast);
        addRow(in, r++, "", cbBoastLast, null, grpBoast);
        addRow(in, r++, "MESH file", tfMesh, browseFile(tfMesh, "MESH file of the simulation"), grpT2);//not needed by MODFLOW 6
        addRow(in, r++, "tough2viewer.dat", tfDat, browseFile(tfDat, "tough2viewer.dat (geometry of the blocks)"), grpMesh);
        JPanel outButtons = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        outButtons.add(browseFile(tfOut, "TOUGH2 output file (with the velocities between the blocks)"));
        outButtons.add(btCheck);
        addRow(in, r++, "TOUGH2 output file", tfOut, outButtons, grpT2);
        addRow(in, r++, "Velocity to use", cmbVel, lbOut, grpT2);
        addRow(in, r++, "GENER file (optional)", tfGener, browseFile(tfGener, "GENER file of the simulation"), grpT2);
        addRow(in, r++, "Porosity", tfPorosity, new JLabel("modflow_porosity: seepage velocity = Darcy flux / porosity"), grpMf);
        addRow(in, r++, "Packages ending the paths", tfEndPk, new JLabel("modflow_ending_packages: cells with net extraction end the paths, cells with net inflow are the injection cells of the Add menu"), grpMf);
        addRow(in, r++, "Packages on the upward faces", tfTopPk, new JLabel("modflow_top_packages"), grpMf);
        addRow(in, r++, "", cbLastStep, null, grpMf);
        addRow(in, r++, "Injection file (.wel)", tfWel, browseFile(tfWel, "MODFLOW 6 well file (.wel): the cells with a positive rate inject"), grpMf);
        addRow(in, r++, "Height of the plane (z)", tfPlaneZ, new JLabel("2D: z of the seed points written with x y only"), grpMf2d);
        addRow(in, r++, "TOUGH2Path program", tfExe, browseFile(tfExe, "TOUGH2path program"));

        JPanel seeds = new JPanel(new BorderLayout(4, 4));
        seeds.setBorder(javax.swing.BorderFactory.createTitledBorder("Seed points (x y z, one per line)"));
        taSeeds.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        seeds.add(new JScrollPane(taSeeds), BorderLayout.CENTER);
        JPanel sb = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        JButton loadSeeds = new JButton("Load from file...");
        loadSeeds.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                loadSeedsFile();
            }
        });
        sb.add(loadSeeds);
        sb.add(new JLabel("Add:"));
        sb.add(cmbGener);
        JPanel seedsSouth = new JPanel(new GridBagLayout());
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridx = 0;
        sc.anchor = GridBagConstraints.WEST;
        sc.gridy = 0;
        seedsSouth.add(sb, sc);
        sc.gridy = 1;
        JPanel around2d = seedsAround(false);
        JPanel around3d = seedsAround(true);
        around2dPanel = around2d;
        around3dPanel = around3d;
        seedsSouth.add(around2d, sc);
        sc.gridy = 2;
        seedsSouth.add(around3d, sc);
        sc.gridy = 3;
        centresPanel = seedsCentres();
        seedsSouth.add(centresPanel, sc);
        seeds.add(seedsSouth, BorderLayout.SOUTH);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r++;
        c.gridwidth = 3;
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 1;
        c.insets = new Insets(6, 2, 2, 2);
        in.add(seeds, c);

        JPanel end = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        end.add(cbEnding);
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r++;
        c.gridwidth = 3;
        c.anchor = GridBagConstraints.WEST;
        in.add(end, c);
        JPanel endFile = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        endFile.add(new JLabel("Ending points file"));
        endFile.add(tfEnding);
        endFile.add(browseFile(tfEnding, "Ending points (x y z r)"));
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r++;
        c.gridwidth = 3;
        c.anchor = GridBagConstraints.WEST;
        in.add(endFile, c);
        cbEnding.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                tfEnding.setEnabled(cbEnding.isSelected());
            }
        });
        tfEnding.setEnabled(false);
        cmbMfType.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                applyMode();
            }
        });
        tabs.addTab("Input", in);

        JPanel pa = new JPanel(new GridBagLayout());
        pa.setBorder(javax.swing.BorderFactory.createEmptyBorder(8, 8, 8, 8));
        r = 0;
        addRow(pa, r++, "Integration method", cmbMethod, null);
        addRow(pa, r++, "Integration step (dx_min)", tfDx, new JLabel("model units"));
        addRow(pa, r++, "Step reduction near faces", tfDxRed, new JLabel("dx_min_reduction"));
        addRow(pa, r++, "", cbAuto, new JLabel("auto_adapt_dx_min"));
        addRow(pa, r++, "Maximum iterations", spIter, new JLabel("max_iter"));
        addRow(pa, r++, "Minimum velocity", tfVmin, new JLabel("v_min (m/s): the path ends below it"));
        addRow(pa, r++, "Maximum time", tfTmax, lbTmax);
        JPanel t0p = new JPanel(new BorderLayout(6, 0));
        t0p.add(tfT0, BorderLayout.WEST);
        t0p.add(slStep, BorderLayout.CENTER);
        t0p.add(lbStep, BorderLayout.EAST);
        slStep.setToolTipText("Output time step of the BOAST flow file: sets the starting time to the beginning of the step, so the first flow used is the one of the step");
        slStep.setSnapToTicks(true);
        slStep.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                if (stepAdjusting || stepTimes.isEmpty()) {
                    return;
                }
                int k = slStep.getValue();
                stepAdjusting = true;
                tfT0.setText(plain(k <= 1 ? Math.min(0.0, stepTimes.get(0)) : stepTimes.get(k - 2)));
                stepAdjusting = false;
                updateStepLabel();
            }
        });
        tfT0.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                syncSliderFromStart();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                syncSliderFromStart();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                syncSliderFromStart();
            }
        });
        tfFlo.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                loadStepTimes();
            }

            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                loadStepTimes();
            }

            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                loadStepTimes();
            }
        });
        cbBoastLast.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                slStep.setEnabled(stepTimes.size() > 1 && !cbBoastLast.isSelected());
                updateStepLabel();
            }
        });
        addRow(pa, r++, "Starting time", t0p, lbT0);
        addRow(pa, r++, "Tolerance on directions", tfToler1, new JLabel("toler1"));
        addRow(pa, r++, "Tolerance on face areas", tfTolerArea, new JLabel("toler_area_face"));
        addRow(pa, r++, "Distance from the domain", tfTolerDom, new JLabel("toler_distance_domain"));
        addRow(pa, r++, "Spacing of the VTP points", tfSpacing, new JLabel("vtp_output_spacing (0 = all the computed points)"));
        addRow(pa, r++, "", cbDat, null);
        addRow(pa, r++, "", cbCsv, null);
        addRow(pa, r++, "", cbSteps, null);
        addRow(pa, r++, "", cbNodeVel, null, grpT2);
        c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = r;
        c.weighty = 1;
        pa.add(new JLabel(), c);
        tabs.addTab("Parameters", pa);

        log.setEditable(false);
        log.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
        JPanel south = new JPanel(new BorderLayout(4, 4));
        south.add(new JScrollPane(log), BorderLayout.CENTER);
        JPanel bt = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 2));
        bt.add(btWrite);
        bt.add(btRun);
        bt.add(btClose);
        south.add(bt, BorderLayout.SOUTH);
        south.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 8, 6, 8));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(tabs, BorderLayout.CENTER);
        getContentPane().add(south, BorderLayout.SOUTH);

        btClose.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });
        btCheck.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                checkOutput(true);
            }
        });
        btWrite.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                start(false);
            }
        });
        btRun.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (process != null) {
                    process.destroy();
                } else {
                    start(true);
                }
            }
        });
        tfFolder.setToolTipText("The sub-folder yyyy_MM_dd_HH_mm_ss_Tough2Path is created here: it keeps the input files, the parameters and the results of the run.");
        tfDx.setToolTipText("Minimum integration step; with the adapted step, each block uses its diameter divided by the step reduction.");
        tfSpacing.setToolTipText("The points of the VTP file are at least this distance apart along the path (the accuracy of the computation is not affected).");
    }

    /** Adds a row and records its components in a group, to show or hide the whole row. */
    private static void addRow(JPanel p, int row, String label, Component field, Component extra, List<Component> group) {
        int n = p.getComponentCount();
        addRow(p, row, label, field, extra);
        for (int i = n; i < p.getComponentCount(); i++) {
            group.add(p.getComponent(i));
        }
    }

    /** Shows the rows of the model type: TOUGH2, or MODFLOW 2D / 2.5D / full Voronoi 3D. */
    private void applyMode() {
        int t = cmbMfType.getSelectedIndex();
        boolean mf = modflowMode;
        setVisibleAll(grpT2, !mf && !boastMode);
        setVisibleAll(grpMf, mf);
        setVisibleAll(grpBoast, boastMode);
        setVisibleAll(grpMesh, (!mf || t != 2) && !boastMode);
        setVisibleAll(grpV3d, mf && t == 2);
        setVisibleAll(grpMf2d, mf && t == 0);
        if (mf) {
            setTitle("Pathline computation (TOUGH2Path, MODFLOW 6 " + cmbMfType.getSelectedItem() + ")");
            cmbGener.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{
                "Only the points above", "Points above + centre of each injection cell (WEL, q > 0)", "Points above + each face of the injection cells"}));
            lbMfType.setText(t == 2 ? "geometry: .grb + .v3d" : "geometry: tough2viewer.dat (VORO2MESH), no MESH needed");
            cbEnding.setText("Stop the paths at ending points (file with x y z r, one line per seed point)");
            lbAround2d.setText("WEL rate > 0, circle in plan: points");
            lbAround3d.setText("WEL rate > 0, sphere: points");
        }
        if (boastMode) {
            setTitle("Pathline computation (TOUGH2Path, BOAST3, lengths in ft, times in days)");
            cmbGener.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[]{
                "Only the points above", "Points above + centre of each injection block of the phase (WELLS of the .FLO file)"}));
            cbEnding.setText("Stop the paths at ending points (file with x y z r in ft, one line per seed point)");
            lbAround2d.setText("Injection blocks of the phase (WELLS), circle in plan: points");
            lbAround3d.setText("Injection blocks of the phase (WELLS), sphere: points");
        }
        String lu = boastMode ? "ft" : "m";
        lbUnit2d.setText(lu);
        lbUnit3d.setText(lu);
        centresPanel.setVisible(boastMode);
        slStep.setVisible(boastMode);
        lbStep.setVisible(boastMode);
        lbT0.setText(boastMode ? "starting_time (days)" : "starting_time (s)");
        lbTmax.setText(boastMode ? "time_max (days)" : "time_max (s)");
        if (boastMode) {
            loadStepTimes();
        }
        around2dPanel.setVisible(true);
        around3dPanel.setVisible(boastMode || !mf || t != 0);//a 2D model has one layer: no sphere
        revalidate();
        repaint();
    }

    private static void setVisibleAll(List<Component> g, boolean v) {
        for (Component c : g) {
            c.setVisible(v);
        }
    }

    private static void addRow(JPanel p, int row, String label, Component field, Component extra) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row;
        c.insets = new Insets(2, 2, 2, 2);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        JLabel l = new JLabel(label);
        l.setFont(FONT);
        p.add(l, c);
        c.gridx = 1;
        c.fill = field instanceof JTextField || field instanceof JComboBox ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        c.weightx = 1;
        p.add(field, c);
        if (extra != null) {
            c.gridx = 2;
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            p.add(extra, c);
        }
    }

    private JButton browseFolder(final JTextField tf, final String title) {
        JButton b = new JButton("...");
        b.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                JFileChooser fc = LastFolders.chooser(KIND, tf.getText().trim().isEmpty() ? null : new File(tf.getText().trim()));
                fc.setDialogTitle(title);
                fc.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
                if (fc.showOpenDialog(TOUGH2PathDialog.this) == JFileChooser.APPROVE_OPTION) {
                    File f = LastFolders.selected(KIND, fc);
                    tf.setText(f.getAbsolutePath());
                    LastFolders.remember(KIND, f);
                    fillFromFolder(f);
                }
            }
        });
        return b;
    }

    private JButton browseFile(final JTextField tf, final String title) {
        JButton b = new JButton("...");
        b.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String t = tf.getText().trim();
                File start = t.isEmpty() ? (tfFolder.getText().trim().isEmpty() ? null : new File(tfFolder.getText().trim())) : new File(t).getParentFile();
                JFileChooser fc = LastFolders.chooser(KIND, start);
                fc.setDialogTitle(title);
                if (fc.showOpenDialog(TOUGH2PathDialog.this) == JFileChooser.APPROVE_OPTION) {
                    File f = LastFolders.selected(KIND, fc);
                    tf.setText(f.getAbsolutePath());
                    LastFolders.remember(KIND, f);
                    if (tf == tfOut) {
                        checkOutput(false);
                    }
                }
            }
        });
        return b;
    }

    // ------------------------------------------------------------------ defaults

    private void fillDefaults() {
        GlobalVariables gv = Tough2Viewer.dataobj;
        boolean hasModel = gv != null && gv.get_dataLoaded();
        //the folder is the one of the model in memory (its MESH or its output file); the last folder used in this window belongs to
        //an older model and is proposed only when no model is loaded
        File folder = null;
        if (hasModel && !modflowMode) {
            File ref = gv.loadedMeshFile != null && gv.loadedMeshFile.isFile() ? gv.loadedMeshFile
                    : (gv.loadedOutputFile != null && gv.loadedOutputFile.isFile() ? gv.loadedOutputFile : null);
            if (ref != null && ref.getAbsoluteFile().getParentFile() != null) {
                folder = ref.getAbsoluteFile().getParentFile();
            }
        }
        if (folder == null) {
            String wp = gv == null ? null : gv.get_WorkingPath();
            folder = wp != null && !wp.isEmpty() ? new File(wp) : (hasModel ? null : LastFolders.last(KIND));
        }
        if (modflowMode && (folder == null || firstWithExtension(folder, ".grb") == null)) {
            File mf = LastFolders.last("MODFLOW");
            if (mf != null && mf.isDirectory()) {
                folder = mf;
            }
        }
        if (folder != null && folder.isDirectory()) {
            tfFolder.setText(folder.getAbsolutePath());
            fillFromFolder(folder);
        }
        if (hasModel && !modflowMode) {//the files really loaded in the model win over the ones found in the folder
            if (gv.loadedMeshFile != null && gv.loadedMeshFile.isFile()) {
                tfMesh.setText(gv.loadedMeshFile.getAbsolutePath());
            }
            if (gv.loadedDatFile != null && gv.loadedDatFile.isFile()) {
                tfDat.setText(gv.loadedDatFile.getAbsolutePath());
            }
        }
        //the output file already loaded in the model is the default one (the user can choose another file)
        File loaded = Tough2Viewer.dataobj == null || modflowMode ? null : Tough2Viewer.dataobj.loadedOutputFile;
        if (loaded != null && loaded.isFile()) {
            tfOut.setText(loaded.getAbsolutePath());
            //the velocity columns of the file are read when the window is shown, as if the file had been chosen with "..."
            javax.swing.SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    checkOutput(false);
                }
            });
        }
        tfExe.setText(OsUtil.resolveExecutable(tfFolder.getText().trim().isEmpty() ? null : tfFolder.getText().trim(), "TOUGH2path"));
        if (boastMode) {
            fillFromBoastFolder(folder != null ? folder : (gv.boastInputFile != null ? gv.boastInputFile.getAbsoluteFile().getParentFile() : null));
        }
    }

    /**
     * BOAST: proposes the .FLO file of the run of the model loaded in the viewer: same name as the output file that is loaded
     * (CASE_UNIBO.OUT gives CASE_UNIBO.FLO), otherwise the first .FLO file of the folder.
     */
    private void fillFromBoastFolder(File dir) {
        if (dir == null || !dir.isDirectory()) {
            return;
        }
        GlobalVariables gv = Tough2Viewer.dataobj;
        if (gv != null && gv.boastOutputFile != null) {
            String n = gv.boastOutputFile.getName();
            int dot = n.lastIndexOf('.');
            File same = new File(gv.boastOutputFile.getAbsoluteFile().getParentFile(), (dot > 0 ? n.substring(0, dot) : n) + ".FLO");
            if (same.isFile()) {
                tfFlo.setText(same.getAbsolutePath());
                return;
            }
        }
        File first = firstWithExtension(dir, ".flo");
        if (first != null) {
            tfFlo.setText(first.getAbsolutePath());
        }
    }

    /**
     * Writes the MESH file used by TOUGH2Path. A file that starts with ELEME is a MESH file and is copied as it is.
     * Otherwise it is a complete TOUGH2 input file (the model was loaded from the input file that contains the mesh):
     * only its ELEME and CONNE sections are extracted, because TOUGH2Path reads a MESH file that starts with ELEME.
     *
     * @return true if the sections have been extracted from a complete input file, false if the file was copied
     */
    static boolean writeMeshFile(File src, File dest) throws IOException {
        List<String> in = Files.readAllLines(src.toPath(), StandardCharsets.ISO_8859_1);
        int first = 0;
        while (first < in.size() && in.get(first).trim().isEmpty()) {
            first++;
        }
        if (first < in.size() && in.get(first).startsWith("ELEME")) {
            Files.copy(src.toPath(), dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return false;
        }
        int iEleme = -1;
        int iConne = -1;
        for (int i = 0; i < in.size(); i++) {
            String l = in.get(i);
            if (iEleme < 0 && l.startsWith("ELEME")) {
                iEleme = i;
            } else if (iEleme >= 0 && l.startsWith("CONNE")) {
                iConne = i;
                break;
            }
        }
        if (iEleme < 0) {
            throw new IOException("The file " + src.getName() + " has no ELEME section: it is neither a MESH file nor a TOUGH2 input file with the mesh.");
        }
        if (iConne < 0) {
            throw new IOException("The file " + src.getName() + " has an ELEME section but no CONNE section after it.");
        }
        List<String> out = new ArrayList<String>();
        out.add("ELEME");
        for (int i = iEleme + 1; i < iConne; i++) {
            String l = in.get(i);
            if (l.trim().isEmpty()) {
                break;//end of the ELEME block
            }
            StringBuilder sb = new StringBuilder(l);
            while (sb.length() < 80) {
                sb.append(' ');//TOUGH2Path needs the 80 columns of the element line
            }
            out.add(sb.toString());
        }
        out.add("     ");
        out.add("CONNE");
        for (int i = iConne + 1; i < in.size(); i++) {
            String l = in.get(i);
            if (l.startsWith("+++") || l.length() < 70) {
                break;//end of the CONNE block (blank line or next keyword)
            }
            out.add(l);
        }
        out.add("     ");
        Files.write(dest.toPath(), (String.join("\r\n", out) + "\r\n").getBytes(StandardCharsets.ISO_8859_1));
        return true;
    }

    /** Proposes the files of the model folder. */
    private void fillFromFolder(File dir) {
        if (boastMode) {
            fillFromBoastFolder(dir);
        }
        if (modflowMode) {
            fillFromModflowFolder(dir);
        }
        if (!modflowMode) {
            setIfFile(tfMesh, new File(dir, "MESH"));
        }
        setIfFile(tfDat, new File(dir, "tough2viewer.dat"));
        setIfFile(tfGener, new File(dir, "GENER"));
        File[] outs = {new File(dir, "T2.out"), new File(dir, "t2.out"), new File(dir, "OUTPUT"), new File(dir, "output.out")};
        for (File f : outs) {
            if (f.isFile()) {
                tfOut.setText(f.getAbsolutePath());
                break;
            }
        }
        tfExe.setText(OsUtil.resolveExecutable(dir.getAbsolutePath(), "TOUGH2path"));
        File seeds = new File(dir, "seed_points.dat");
        if (seeds.isFile() && taSeeds.getText().trim().isEmpty()) {
            readSeeds(seeds);
        }
    }

    private static File firstWithExtension(File dir, final String ext) {
        File[] l = dir.listFiles(new java.io.FilenameFilter() {
            public boolean accept(File d, String n) {
                return n.toLowerCase().endsWith(ext);
            }
        });
        if (l == null || l.length == 0) {
            return null;
        }
        java.util.Arrays.sort(l);
        return l[0];
    }

    /** Proposes the MODFLOW files of the folder and the type of grid (full 3D if there is a .v3d file, 2D if there is one layer). */
    private void fillFromModflowFolder(File dir) {
        File grb = firstWithExtension(dir, ".grb");
        File cbc = firstWithExtension(dir, ".cbc");
        File v3d = firstWithExtension(dir, ".v3d");
        if (grb != null) {
            tfGrb.setText(grb.getAbsolutePath());
        }
        if (cbc != null) {
            tfCbc.setText(cbc.getAbsolutePath());
        }
        if (v3d != null) {
            tfV3d.setText(v3d.getAbsolutePath());
        }
        int type = 1;
        if (v3d != null) {
            type = 2;
        } else {
            double[] top = Tough2Viewer.dataobj.modflow_grid.top;
            double[] bot = Tough2Viewer.dataobj.modflow_grid.bottom;
            if (top != null && bot != null && top.length > 0 && top.length == bot.length) {
                java.util.Set<String> layers = new java.util.HashSet<String>();
                for (int i = 0; i < top.length; i++) {
                    layers.add(top[i] + "|" + bot[i]);
                }
                type = layers.size() == 1 ? 0 : 1;
            }
        }
        cmbMfType.setSelectedIndex(type);
        for (java.util.Map.Entry<ModflowFiles.Type, List<File>> e : ModflowFiles.scan(dir).entrySet()) {
            if (e.getKey().key.equals("wel") && !e.getValue().isEmpty() && tfWel.getText().trim().isEmpty()) {
                tfWel.setText(e.getValue().get(0).getAbsolutePath());
            }
        }
        File sp = new File(dir, "seed_points.dat");
        if (tfPlaneZ.getText().trim().isEmpty() && sp.isFile()) {
            try {
                String[] first = new String(Files.readAllBytes(sp.toPath()), StandardCharsets.UTF_8).trim().split("\\s+");
                if (first.length >= 3) {
                    tfPlaneZ.setText(first[2]);
                }
            } catch (IOException ex) {
                //the height is typed by the user
            }
        }
    }

    private static void setIfFile(JTextField tf, File f) {
        if (f.isFile()) {
            tf.setText(f.getAbsolutePath());
        }
    }

    private void loadSeedsFile() {
        JFileChooser fc = LastFolders.chooser(KIND, tfFolder.getText().trim().isEmpty() ? null : new File(tfFolder.getText().trim()));
        fc.setDialogTitle("Seed points (x y z per line)");
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = LastFolders.selected(KIND, fc);
            LastFolders.remember(KIND, f);
            readSeeds(f);
        }
    }

    private void readSeeds(File f) {
        try {
            taSeeds.setText(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8).trim() + "\n");
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be read: " + ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ seed points around the injection blocks

    /** Row with the number of points, the radius and the button that adds the points around the GENER blocks with a positive rate. */
    private JPanel seedsAround(final boolean sphere) {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        final JCheckBox auto = sphere ? cbSphereAuto : cbCircleAuto;
        final JTextField tf = sphere ? tfSphereR : tfCircleR;
        tf.setEnabled(false);
        auto.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                tf.setEnabled(!auto.isSelected());
            }
        });
        JButton bt = new JButton(sphere ? "Add sphere (3D)" : "Add circle (2D)");
        bt.setToolTipText(sphere ? "Points on a sphere around the centre of every block with a GENER rate > 0; the points outside the domain are not added"
                : "Points on a circle in plan around the centre of every block with a GENER rate > 0; the points outside the domain are not added");
        bt.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addSeedsAround(sphere);
            }
        });
        JLabel lb = sphere ? lbAround3d : lbAround2d;
        lb.setText(sphere ? "GENER rate > 0, sphere: points" : "GENER rate > 0, circle in plan: points");
        p.add(lb);
        p.add(sphere ? spSphereN : spCircleN);
        p.add(new JLabel("radius ="));
        p.add(auto);
        p.add(new JLabel("or"));
        p.add(tf);
        p.add(sphere ? lbUnit3d : lbUnit2d);
        p.add(bt);
        return p;
    }

    private SeedGenerator geometry() throws IOException {
        if (modflowMode) {
            return modflowGeometry();
        }
        if (boastMode) {
            return boastGeometry();
        }
        File mesh = needFile(tfMesh.getText(), "The MESH file");
        File dat = needFile(tfDat.getText(), "tough2viewer.dat");
        String key = mesh.getAbsolutePath() + "|" + mesh.lastModified() + "|" + dat.getAbsolutePath() + "|" + dat.lastModified();
        if (geometry == null || !key.equals(geometryKey)) {
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
            try {
                geometry = SeedGenerator.read(mesh, dat);
                geometryKey = key;
            } finally {
                setCursor(java.awt.Cursor.getDefaultCursor());
            }
        }
        return geometry;
    }

    /** Step (from 1) of the .FLO file whose flow is the first one used from the starting time; -1 if the starting time is after the last step. */
    private int stepFromStart() {
        int n = stepTimes.size();
        if (n == 0) {
            return -1;
        }
        if (cbBoastLast.isSelected()) {
            return n;//only the last output time is used
        }
        double t0 = 0;
        try {
            t0 = Double.parseDouble(tfT0.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            return 1;
        }
        for (int k = 1; k <= n; k++) {
            double lo = k == 1 ? Math.min(0.0, stepTimes.get(0)) : stepTimes.get(k - 2);
            if (t0 < lo) {
                return 1;
            }
            if (t0 >= lo && t0 < stepTimes.get(k - 1)) {
                return k;
            }
        }
        return -1;
    }

    private void updateStepLabel() {
        int n = stepTimes.size();
        if (n == 0) {
            lbStep.setText("no time steps");
            return;
        }
        int k = stepFromStart();
        lbStep.setText(k > 0 ? "step " + k + "/" + n + ", flow of t = " + plain(stepTimes.get(k - 1)) + " d" : "after the last time step");
    }

    /** The slider follows the starting time typed by hand. */
    private void syncSliderFromStart() {
        if (stepAdjusting || stepTimes.isEmpty()) {
            return;
        }
        int k = stepFromStart();
        if (k > 0 && k != slStep.getValue()) {
            stepAdjusting = true;
            slStep.setValue(k);
            stepAdjusting = false;
        }
        updateStepLabel();
    }

    /** Reads the output times of the .FLO file (in the background: the file can be large) and sets the range of the slider. */
    private void loadStepTimes() {
        if (!boastMode) {
            return;
        }
        final File f = new File(tfFlo.getText().trim());
        if (tfFlo.getText().trim().isEmpty() || !f.isFile()) {
            stepTimes = new java.util.ArrayList<Double>();
            slStep.setEnabled(false);
            updateStepLabel();
            return;
        }
        new Thread() {
            public void run() {
                java.util.List<Double> t;
                try {
                    t = SeedGenerator.boastTimes(f);
                } catch (IOException ex) {
                    t = new java.util.ArrayList<Double>();
                }
                final java.util.List<Double> times = t;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        if (!f.equals(new File(tfFlo.getText().trim()))) {
                            return;//the file was changed meanwhile
                        }
                        stepTimes = times;
                        stepAdjusting = true;
                        slStep.setMaximum(Math.max(1, times.size()));
                        slStep.setEnabled(times.size() > 1 && !cbBoastLast.isSelected());
                        stepAdjusting = false;
                        syncSliderFromStart();
                        updateStepLabel();
                    }
                });
            }
        }.start();
    }

    /** BOAST: row with the button that adds one seed point at the centre of every block of the model. */
    private JPanel seedsCentres() {
        JPanel p = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 4, 0));
        JButton bt = new JButton("Add the centre of every block");
        bt.setToolTipText("One seed point at the centre of every block of the BOAST grid (GRID section of the .FLO file)");
        bt.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                addSeedsCentres();
            }
        });
        p.add(new JLabel("BOAST grid, one point per block:"));
        p.add(cbCentresFlow);
        p.add(bt);
        return p;
    }

    /** Adds to the seed points the centre of every block of the BOAST model (ft). */
    private void addSeedsCentres() {
        try {
            SeedGenerator g = geometry();
            if (stepTimes.isEmpty()) {
                stepTimes = SeedGenerator.boastTimes(new File(tfFlo.getText().trim()));
            }
            int step = stepFromStart();//the blocks with flow are the ones of the time step of the starting time
            List<double[]> pts = g.centres(cbCentresFlow.isSelected(), step > 0 ? step - 1 : g.boastSteps());
            if (pts.isEmpty()) {
                JOptionPane.showMessageDialog(this, step > 0 ? "No block where the phase " + cmbBoastPhase.getSelectedItem() + " flows at the time step " + step
                        + " (starting time " + tfT0.getText().trim() + ")." : "The starting time is after the last output time of the .FLO file.", "TOUGH2Path", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            if (pts.size() > 5000 && JOptionPane.showConfirmDialog(this, pts.size() + " seed points: the computation can be long. Add them?", "TOUGH2Path",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            java.util.Set<String> present = new java.util.HashSet<String>();
            for (String l : taSeeds.getText().split("\\r?\\n")) {
                present.add(l.trim());
            }
            StringBuilder text = new StringBuilder("# centre of every block (" + pts.size() + " blocks), ft\n");
            int added = 0;
            for (double[] p : pts) {
                String line = plain(Math.round(p[0] * 1e4) / 1e4) + " " + plain(Math.round(p[1] * 1e4) / 1e4) + " " + plain(Math.round(p[2] * 1e4) / 1e4);
                if (present.add(line)) {
                    text.append(line).append('\n');
                    added++;
                }
            }
            String old = taSeeds.getText();
            taSeeds.setText(old + (old.isEmpty() || old.endsWith("\n") ? "" : "\n") + text);
            append("Centre of the blocks: " + added + " seed points added (" + pts.size() + " blocks"
                    + (cbCentresFlow.isSelected() ? " with flow of " + cmbBoastPhase.getSelectedItem() + " at step " + step + "/" + stepTimes.size() : "") + ").\n");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** BOAST: blocks (boxes, ft) from the GRID section of the .FLO file; the faces where the chosen phase never flows are avoided. */
    private SeedGenerator boastGeometry() throws IOException {
        File flo = needFile(tfFlo.getText(), "The BOAST flow file (.FLO)");
        String key = "BO|" + flo.getAbsolutePath() + "|" + flo.lastModified() + "|" + cmbBoastPhase.getSelectedIndex();
        if (geometry == null || !key.equals(geometryKey)) {
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
            try {
                geometry = SeedGenerator.readBoast(flo, cmbBoastPhase.getSelectedIndex() + 1);
                geometryKey = key;
            } finally {
                setCursor(java.awt.Cursor.getDefaultCursor());
            }
        }
        return geometry;
    }

    /** MODFLOW: geometry of the cells from tough2viewer.dat (the one of the model folder if the field is empty), without MESH. */
    private SeedGenerator modflowGeometry() throws IOException {
        File dat = new File(tfDat.getText().trim());
        if (tfDat.getText().trim().isEmpty() || !dat.isFile()) {
            dat = new File(tfFolder.getText().trim(), "tough2viewer.dat");
        }
        if (!dat.isFile()) {
            throw new IllegalArgumentException("The seed points around the cells need tough2viewer.dat of the model (geometry of the cells).");
        }
        String key = "MF|" + dat.getAbsolutePath() + "|" + dat.lastModified();
        if (geometry == null || !key.equals(geometryKey)) {
            setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
            try {
                geometry = SeedGenerator.readGeometryOnly(dat);
                geometryKey = key;
            } finally {
                setCursor(java.awt.Cursor.getDefaultCursor());
            }
        }
        return geometry;
    }

    /** MODFLOW: cells (named by their number from 1) with a positive total rate in the well file. */
    private java.util.Map<String, Double> modflowInjectors(File wel, int nCells) throws IOException {
        ModflowBoundary.Data d = ModflowBoundary.parse(wel, ModflowBoundary.spec("wel"), nCells);
        java.util.Map<String, Double> out = new java.util.LinkedHashMap<String, Double>();
        if (d.values != null) {
            for (int i = 0; i < nCells; i++) {
                if (d.values[0][i] > 0) {
                    out.put(String.valueOf(i + 1), d.values[0][i]);
                }
            }
        }
        if (d.skipped > 0 && out.isEmpty()) {
            throw new IllegalArgumentException(wel.getName() + ": " + d.skipped + " lines skipped (cell number out of range, or a grid that is not DISU).");
        }
        return out;
    }

    /** Loads the velocities of the connections (output file and velocity column chosen above) to avoid the faces without flow. */
    private String loadVelocities(SeedGenerator g) {
        File out = new File(tfOut.getText().trim());
        if (tfOut.getText().trim().isEmpty() || !out.isFile()) {
            return "Faces without flow not checked (no TOUGH2 output file): only the outer faces of the domain are avoided.";
        }
        if (scanResult == null && !checkOutput(false)) {
            return "Faces without flow not checked (the output file has no velocities): only the outer faces of the domain are avoided.";
        }
        if (scanResult == null || scanResult.error != null || cmbVel.getSelectedIndex() < 0) {
            return "Faces without flow not checked (no velocity column): only the outer faces of the domain are avoided.";
        }
        double vmin = 0;
        try {
            vmin = Double.parseDouble(tfVmin.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            vmin = 0;
        }
        String key = out.getAbsolutePath() + "|" + out.lastModified() + "|" + cmbVel.getSelectedIndex() + "|" + vmin + "|" + geometryKey;
        try {
            if (!key.equals(velocityKey)) {
                setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
                try {
                    g.loadVelocities(out, scanResult, cmbVel.getSelectedIndex(), vmin);
                } finally {
                    setCursor(java.awt.Cursor.getDefaultCursor());
                }
                velocityKey = key;
            }
        } catch (IOException ex) {
            return "Faces without flow not checked (" + ex.getMessage() + ").";
        }
        return "Faces without flow avoided (" + g.connectionsWithoutFlow() + " connections with " + cmbVel.getSelectedItem() + " = 0 in all the printouts).";
    }

    /** Adds to the seed points the circle (2D) or the sphere (3D) around every block with a positive GENER rate. */
    private void addSeedsAround(boolean sphere) {
        try {
            File gener = boastMode ? needFile(tfFlo.getText(), "The BOAST flow file (.FLO)")
                    : needFile(modflowMode ? tfWel.getText() : tfGener.getText(), modflowMode ? "The injection file (.wel)" : "The GENER file");
            SeedGenerator g = geometry();
            String velInfo = modflowMode || boastMode ? "" : loadVelocities(g);
            java.util.Map<String, Double> inj = boastMode ? SeedGenerator.boastInjectors(gener, cmbBoastPhase.getSelectedIndex() + 1)
                    : modflowMode ? modflowInjectors(gener, g.size()) : SeedGenerator.injectors(gener);
            String unit = boastMode ? "ft" : "m";
            if (inj.isEmpty()) {
                JOptionPane.showMessageDialog(this, boastMode ? "No block injects the phase " + cmbBoastPhase.getSelectedItem() + " in " + gener.getName() + "."
                        : (modflowMode ? "No cell with a positive rate in " : "No GENER block with a positive rate in ") + gener.getName() + ".", "TOUGH2Path", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            int n = ((Number) (sphere ? spSphereN : spCircleN).getValue()).intValue();
            boolean auto = (sphere ? cbSphereAuto : cbCircleAuto).isSelected();
            double fixed = auto ? 0 : num(sphere ? tfSphereR : tfCircleR, "The radius");
            if (!auto && fixed <= 0) {
                throw new IllegalArgumentException("The radius must be positive.");
            }
            StringBuilder text = new StringBuilder();
            StringBuilder report = new StringBuilder();
            int total = 0;
            java.util.Set<String> present = new java.util.HashSet<String>();
            for (String l : taSeeds.getText().split("\\r?\\n")) {
                present.add(l.trim());
            }
            for (String name : inj.keySet()) {
                int b = g.indexOf(name);
                if (b < 0) {
                    report.append(modflowMode ? "Cell " : "Block ").append(name).append(boastMode ? " of WELLS is not in the GRID section.\n" : modflowMode ? " of the well file is not in tough2viewer.dat.\n" : " of GENER is not in the MESH file.\n");
                    continue;
                }
                double radius = auto ? (sphere ? (boastMode ? g.sides(b)[2] : g.maxSide(b)) : g.planSide(b)) : fixed;//BOAST: layers are thin, the sphere radius is the thickness of the block
                List<double[]> pts = sphere ? g.sphere(b, n, radius) : g.circle(b, n, radius);
                text.append("# ").append(sphere ? "sphere" : "circle").append(" around ").append(name).append(": radius ").append(plain(Math.round(radius * 1e4) / 1e4))
                        .append(" ").append(unit).append(", ").append(pts.size()).append(" of ").append(n).append(" points inside the domain\n");
                int added = 0;
                for (double[] p : pts) {
                    String line = plain(Math.round(p[0] * 1e4) / 1e4) + " " + plain(Math.round(p[1] * 1e4) / 1e4) + " " + plain(Math.round(p[2] * 1e4) / 1e4);
                    if (present.add(line)) {//the points already in the list are not repeated
                        text.append(line).append('\n');
                        added++;
                    }
                }
                total += added;
                report.append("Block ").append(name).append(": ").append(pts.size()).append(" of ").append(n).append(" points inside the domain (radius ")
                        .append(plain(Math.round(radius * 1e4) / 1e4)).append(" ").append(unit).append(").\n");
            }
            if (total > 0) {
                String old = taSeeds.getText();
                taSeeds.setText(old + (old.isEmpty() || old.endsWith("\n") ? "" : "\n") + text);
            }
            append(report.toString() + velInfo + "\n");
            if (total == 0) {
                JOptionPane.showMessageDialog(this, "No point inside the domain.\n" + report, "TOUGH2Path", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
        }
    }

    // ------------------------------------------------------------------ the output file

    /**
     * Looks at the connection table of the output file. When it cannot be used the problem and the way to correct the input of the
     * simulation are shown. Returns true if the file is usable.
     */
    private boolean checkOutput(boolean verbose) {
        File f = new File(tfOut.getText().trim());
        if (!f.isFile()) {
            if (verbose) {
                JOptionPane.showMessageDialog(this, "Choose the TOUGH2 output file.", "TOUGH2Path", JOptionPane.INFORMATION_MESSAGE);
            }
            return false;
        }
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            scanResult = T2OutScan.scan(f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "The output file cannot be read: " + ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
            return false;
        } finally {
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
        cmbVel.removeAllItems();
        if (scanResult.error != null) {
            lbOut.setText("No velocities in the file");
            showOutputProblem(scanResult);
            return false;
        }
        for (String n : scanResult.velocityNames()) {
            cmbVel.addItem(n);
        }
        cmbVel.setSelectedIndex(cmbVel.getItemCount() - 1);//usually VEL(LIQ.), the last one
        lbOut.setText(scanResult.velocityColumns.size() + " velocity column(s) found");
        if (verbose) {
            JOptionPane.showMessageDialog(this, "The output file has the connection table with the velocities: "
                    + String.join(", ", scanResult.velocityNames()) + ".", "TOUGH2Path", JOptionPane.INFORMATION_MESSAGE);
        }
        return true;
    }

    private void showOutputProblem(T2OutScan s) {
        JTextArea ta = new JTextArea(s.error + "\n\n" + s.howToFix);
        ta.setEditable(false);
        ta.setOpaque(false);
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        ta.setColumns(80);
        ta.setRows(14);
        JOptionPane.showMessageDialog(this, new JScrollPane(ta), "TOUGH2Path: the output file cannot be used", JOptionPane.ERROR_MESSAGE);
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

    private static double num(JTextField tf, String name) {
        try {
            return Double.parseDouble(tf.getText().trim().replace(',', '.'));
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(name + " must be a number.");
        }
    }

    private static String plain(double v) {
        String s = Double.toString(v);
        return s.endsWith(".0") ? s.substring(0, s.length() - 2) : s;
    }

    /** Cleans the seed points: x y z per line, comments and empty lines removed. */
    private List<String> seedLines() {
        List<String> out = new ArrayList<String>();
        for (String l : taSeeds.getText().split("\\r?\\n")) {
            String t = l.replace(',', ' ').trim();
            if (t.isEmpty() || t.startsWith("#") || t.startsWith("!")) {
                continue;
            }
            String[] p = t.split("\\s+");
            if (modflowMode && cmbMfType.getSelectedIndex() == 0 && p.length == 2) {
                //2D model: the point is in the plane of the cells
                try {
                    out.add(plain(Double.parseDouble(p[0])) + " " + plain(Double.parseDouble(p[1])) + " " + plain(num(tfPlaneZ, "The height of the plane (z)")));
                } catch (NumberFormatException ex) {
                    throw new IllegalArgumentException("Seed point not valid: " + l);
                }
                continue;
            }
            if (p.length < 3) {
                throw new IllegalArgumentException("Seed point with less than 3 coordinates: " + l);
            }
            try {
                out.add(plain(Double.parseDouble(p[0])) + " " + plain(Double.parseDouble(p[1])) + " " + plain(Double.parseDouble(p[2])));
            } catch (NumberFormatException ex) {
                throw new IllegalArgumentException("Seed point not valid: " + l);
            }
        }
        return out;
    }

    private String parameters(String vtpFile) {
        StringBuilder b = new StringBuilder();
        b.append("! TOUGH2Path parameters written by TOUGH2Viewer on ").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))).append("\n");
        if (modflowMode) {
            boolean d3 = cmbMfType.getSelectedIndex() == 2;
            b.append("Grid_Type=3\n");
            b.append("modflow_grb_file=").append(new File(tfGrb.getText().trim()).getName()).append("\n");
            b.append("modflow_cbc_file=").append(new File(tfCbc.getText().trim()).getName()).append("\n");
            if (d3) {
                b.append("modflow_geometry_source=0\n");
                b.append("modflow_v3d_file=").append(new File(tfV3d.getText().trim()).getName()).append("\n");
            } else {
                b.append("modflow_geometry_source=1\n");
            }
            double por = num(tfPorosity, "The porosity");
            if (por <= 0) {
                throw new IllegalArgumentException("The porosity must be greater than 0.");
            }
            b.append("modflow_porosity=").append(por).append("\n");
            b.append("porosity=").append(por).append("\n");
            b.append("modflow_ending_packages=").append(tfEndPk.getText().trim()).append("\n");
            b.append("modflow_top_packages=").append(tfTopPk.getText().trim()).append("\n");
            b.append("modflow_time_steps=").append(cbLastStep.isSelected() ? 1 : 0).append("\n");
        } else if (boastMode) {
            double por = num(tfBoastPor, "The porosity");
            if (cmbBoastVel.getSelectedIndex() == 1 && por <= 0) {
                throw new IllegalArgumentException("The porosity must be greater than 0.");
            }
            b.append("Grid_Type=4\n");
            b.append("boast_flo_file=").append(new File(tfFlo.getText().trim()).getName()).append("\n");
            b.append("boast_phase=").append(cmbBoastPhase.getSelectedIndex() + 1).append("\n");
            b.append("boast_velocity=").append(cmbBoastVel.getSelectedIndex()).append("\n");
            b.append("boast_porosity=").append(por).append("\n");
            b.append("boast_time_steps=").append(cbBoastLast.isSelected() ? 1 : 0).append("\n");
            b.append("boast_units=1\n");//feet: the coordinates of the BOAST model of the viewer
        } else {
            b.append("Grid_Type=0\n");
        }
        //BOAST: the files are named after the phase (Oil_T2Path.vtp, Water_T2Path.vtp, Gas_T2Path.vtp) and so is the entry of the scene tree.
        //TOUGH2Path adds one "_" to title_work, so the VTP suffix has no leading underscore here.
        b.append("title_work=").append(boastMode ? new String[]{"Oil", "Water", "Gas"}[cmbBoastPhase.getSelectedIndex()] : "pathlines").append("\n");
        b.append("t2path_vtp_file=").append(vtpFile).append("\n");
        b.append("integration_method=").append(cmbMethod.getSelectedIndex()).append("\n");
        b.append("dx_min=").append(num(tfDx, "The integration step")).append("\n");
        b.append("dx_min_reduction=").append(num(tfDxRed, "The step reduction")).append("\n");
        b.append("auto_adapt_dx_min=").append(cbAuto.isSelected() ? 1 : 0).append("\n");
        b.append("max_iter=").append(spIter.getValue()).append("\n");
        b.append("v_min=").append(tfVmin.getText().trim().replace(',', '.')).append("\n");
        num(tfVmin, "The minimum velocity");
        b.append("time_max=").append(tfTmax.getText().trim().replace(',', '.')).append("\n");
        num(tfTmax, "The maximum time");
        b.append("starting_time=").append(tfT0.getText().trim().replace(',', '.')).append("\n");
        num(tfT0, "The starting time");
        b.append("toler1=").append(num(tfToler1, "The tolerance on directions")).append("\n");
        b.append("toler_area_face=").append(num(tfTolerArea, "The tolerance on face areas")).append("\n");
        b.append("toler_distance_domain=").append(num(tfTolerDom, "The distance from the domain")).append("\n");
        b.append("vtp_output_spacing=").append(num(tfSpacing, "The spacing of the VTP points")).append("\n");
        b.append("gener_seeds=").append(cmbGener.getSelectedIndex()).append("\n");
        b.append("use_ending_seed_points=").append(cbEnding.isSelected() ? 1 : 0).append("\n");
        if (!modflowMode && !boastMode) {
            b.append("number_of_line_to_skip_after_measurement_units=").append(scanResult.linesToSkip).append("\n");
        }
        b.append("int_compute_analytical_path=0\n");
        b.append("print_analytical_dat=0\nprint_analytical_vtp=0\n");
        b.append("print_t2path_vtp=1\n");
        b.append("print_t2path_dat=").append(cbDat.isSelected() ? 1 : 0).append("\n");
        b.append("print_paths_log_csv=").append(cbCsv.isSelected() ? 1 : 0).append("\n");
        b.append("print_t2path_vtp_time_steps=").append(cbSteps.isSelected() ? 1 : 0).append("\n");
        b.append("print_node_vel=").append(cbNodeVel.isSelected() ? 1 : 0).append("\n");
        b.append("verbose=1\n");
        return b.toString();
    }

    private static File needFile(String path, String what) {
        File f = new File(path.trim());
        if (path.trim().isEmpty() || !f.isFile()) {
            throw new IllegalArgumentException(what + " not found: " + path);
        }
        return f;
    }

    private static File newRunFolder(File base) {
        LocalDateTime t = LocalDateTime.now();
        String name = String.format(Locale.US, "%04d_%02d_%02d_%02d_%02d_%02d_Tough2Path", t.getYear(), t.getMonthValue(), t.getDayOfMonth(), t.getHour(), t.getMinute(), t.getSecond());
        File d = new File(base, name);
        int k = 1;
        while (d.exists()) {
            d = new File(base, name + "_" + k++);
        }
        return d;
    }

    private void start(final boolean run) {
        final File base;
        final File mesh, dat, out, gener, ending, grb, cbc, v3d, flo;
        final List<String> seeds;
        final String headerDat;
        final String par;
        final String vtpFile = boastMode ? "T2Path.vtp" : "_T2Path.vtp";
        try {
            if (tfFolder.getText().trim().isEmpty() || !new File(tfFolder.getText().trim()).isDirectory()) {
                throw new IllegalArgumentException("Choose the folder of the model.");
            }
            base = new File(tfFolder.getText().trim());
            boolean d3 = modflowMode && cmbMfType.getSelectedIndex() == 2;
            grb = modflowMode ? needFile(tfGrb.getText(), "The grid file (.grb)") : null;
            cbc = modflowMode ? needFile(tfCbc.getText(), "The flows file (.cbc)") : null;
            v3d = d3 ? needFile(tfV3d.getText(), "The cell geometry file (.v3d)") : null;
            flo = boastMode ? needFile(tfFlo.getText(), "The BOAST flow file (.FLO)") : null;
            mesh = modflowMode || boastMode ? null : needFile(tfMesh.getText(), "The MESH file");
            dat = d3 || boastMode ? null : needFile(tfDat.getText(), "tough2viewer.dat");
            out = modflowMode || boastMode ? null : needFile(tfOut.getText(), "The TOUGH2 output file");
            gener = modflowMode || boastMode || tfGener.getText().trim().isEmpty() ? null : needFile(tfGener.getText(), "The GENER file");
            ending = cbEnding.isSelected() ? needFile(tfEnding.getText(), "The ending points file") : null;
            seeds = seedLines();
            if (seeds.isEmpty() && cmbGener.getSelectedIndex() == 0) {
                throw new IllegalArgumentException(modflowMode || boastMode ? "Give at least one seed point, or add the injection cells." : "Give at least one seed point, or add the points of the GENER blocks.");
            }
            if (!modflowMode && !boastMode && cmbGener.getSelectedIndex() > 0 && gener == null) {
                throw new IllegalArgumentException("The seed points of the GENER blocks need the GENER file.");
            }
            if (modflowMode || boastMode) {
                headerDat = null;
            } else {
                if (!checkOutput(false) || cmbVel.getSelectedIndex() < 0) {
                    return;
                }
                headerDat = scanResult.headerDat(cmbVel.getSelectedIndex());
            }
            par = parameters(vtpFile);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
            return;
        }
        final String exe = tfExe.getText().trim().isEmpty() ? OsUtil.resolveExecutable(base.getAbsolutePath(), "TOUGH2path") : tfExe.getText().trim();
        LastFolders.remember(KIND, base);
        final File dir = newRunFolder(base);
        log.setText("");
        btRun.setEnabled(false);
        btWrite.setEnabled(false);
        final long t0 = System.currentTimeMillis();
        Thread th = new Thread(new Runnable() {
            public void run() {
                int code = -1;
                String err = null;
                String errorLine = null;
                try {
                    if (!dir.mkdirs()) {
                        throw new IOException("The folder cannot be created: " + dir);
                    }
                    append("Run folder: " + dir.getAbsolutePath() + "\n");
                    append("Copying the input files...\n");
                    if (mesh != null) {
                        if (writeMeshFile(mesh, new File(dir, "MESH"))) {
                            append("The file " + mesh.getName() + " is a complete TOUGH2 input: its ELEME and CONNE sections have been written to MESH.\n");
                        }
                    }
                    if (dat != null) {
                        Files.copy(dat.toPath(), new File(dir, "tough2viewer.dat").toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (out != null) {
                        Files.copy(out.toPath(), new File(dir, "T2.out").toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (grb != null) {
                        Files.copy(grb.toPath(), new File(dir, grb.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                        Files.copy(cbc.toPath(), new File(dir, cbc.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (flo != null) {
                        Files.copy(flo.toPath(), new File(dir, flo.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (v3d != null) {
                        Files.copy(v3d.toPath(), new File(dir, v3d.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (gener != null) {
                        Files.copy(gener.toPath(), new File(dir, "GENER").toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (ending != null) {
                        Files.copy(ending.toPath(), new File(dir, "ending_points.dat").toPath(), StandardCopyOption.REPLACE_EXISTING);
                    }
                    if (headerDat != null) {
                        Files.write(new File(dir, "header.dat").toPath(), headerDat.getBytes(StandardCharsets.UTF_8));
                    }
                    Files.write(new File(dir, "seed_points.dat").toPath(), (String.join("\n", seeds) + (seeds.isEmpty() ? "" : "\n")).getBytes(StandardCharsets.UTF_8));
                    Files.write(new File(dir, "TOUGH2Path.par").toPath(), par.getBytes(StandardCharsets.UTF_8));
                    append("Written: " + (headerDat != null ? "header.dat, " : "") + "seed_points.dat, TOUGH2Path.par\n");
                    if (!run) {
                        append("Input files written (TOUGH2Path not run).\n");
                    } else {
                        ProcessBuilder pb = new ProcessBuilder(exe, dir.getAbsolutePath());
                        pb.directory(dir);
                        pb.redirectErrorStream(true);
                        append("Running " + exe + "\n");
                        Process p = pb.start();
                        process = p;
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                btRun.setText("Stop");
                                btRun.setEnabled(true);
                            }
                        });
                        p.getOutputStream().close();
                        BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()));
                        String l;
                        int n = 0;
                        while ((l = r.readLine()) != null) {
                            if (l.contains("ERROR")) {
                                errorLine = l;
                            }
                            if (n++ < 5000) {
                                append(l + "\n");
                            }
                        }
                        code = p.waitFor();
                    }
                } catch (Exception ex) {
                    err = ex.toString();
                }
                process = null;
                final int exit = code;
                final String error = err;
                final String errLine = errorLine;
                final double secs = (System.currentTimeMillis() - t0) / 1000.0;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        btRun.setText("Compute pathlines");
                        btRun.setEnabled(true);
                        btWrite.setEnabled(true);
                        if (run) {
                            finished(dir, exit, error, errLine, secs, t0);
                        } else if (error != null) {
                            JOptionPane.showMessageDialog(TOUGH2PathDialog.this, error, "TOUGH2Path", JOptionPane.ERROR_MESSAGE);
                        }
                    }
                });
            }
        }, "tough2path");
        th.setDaemon(true);
        th.start();
    }

    /** Meaning of the exit codes that depend on the input of the simulation (see EXIT_CODES.md of TOUGH2Path). */
    private static String hint(int code) {
        switch (code) {
            case 100:
                return "The grid file (.grb) and the flows file (.cbc) must be given.";
            case 101:
            case 102:
            case 114:
            case 115:
                return "The grid file (.grb) cannot be used: it must be the one written by MODFLOW 6 for this simulation.";
            case 103:
                return "The grid has no vertices: use a 2D or 2.5D model with tough2viewer.dat, or the full 3D model with the .v3d file.";
            case 104:
            case 105:
            case 106:
            case 107:
                return "The .v3d file is missing or not valid: write it again with VORO2MESH.";
            case 108:
            case 109:
                return "The geometry (.v3d or tough2viewer.dat) does not have the same number of cells as the grid file: they come from different grids.";
            case 110:
            case 111:
                return "The flows file (.cbc) is missing or has no FLOW-JA-FACE: use SAVE_FLOWS in the GWF model and BUDGET SAVE in the OC package.";
            case 112:
                return "The flows file (.cbc) does not match the grid file: they come from different simulations, or there are inactive cells.";
            case 113:
                return "The porosity must be greater than 0.";
            case 120:
                return "The BOAST flow file (.FLO) must be given.";
            case 121:
                return "The BOAST flow file (.FLO) cannot be opened.";
            case 122:
            case 123:
            case 124:
                return "The flow file (.FLO) is not valid or is from an old BOAST3_UNIBO: run BOAST3_UNIBO again with the version that writes the GRID, WELLS and porosity columns (2026-12-29 or later).";
            case 125:
            case 126:
                return "Phase or velocity option not valid, or porosity not greater than 0.";
            case 4:
                return "The ending points file is missing or its number of points differs from the number of seed points (or switch off the ending points).";
            case 6:
                return "No seed point available: give seed points or add the GENER blocks.";
            case 10:
            case 11:
                return "header.dat is not valid: check the output file (the table ELEM1 ELEM2 ... must have the same width for the two names).";
            case 12:
            case 13:
                return "The MESH file cannot be read (missing or without the CONNE block).";
            case 14:
                return "tough2viewer.dat not found.";
            case 15:
                return "tough2viewer.dat and MESH do not have the same number of blocks: they come from different grids.";
            case 20:
            case 21:
                return "The connection table of the output file does not match the CONNE block of the MESH file (a different grid, or an output file that was cut).\n"
                        + "Use the output of the simulation that was run with this MESH and with all the connections printed.";
            case 22:
            case 23:
                return "The output file has element names that are not in the MESH: the output and the MESH come from different simulations.";
            case 24:
            case 25:
                return "A connection of the output does not match a face of the blocks: check that tough2viewer.dat has the same grid as the MESH, or increase the tolerances.";
            default:
                return null;
        }
    }

    private void finished(File dir, int exit, String error, String errorLine, double secs, long t0) {
        if (error != null) {
            append("\nTOUGH2Path could not be run: " + error + "\n");
            JOptionPane.showMessageDialog(this, "TOUGH2Path could not be run:\n" + error
                    + "\n\nChoose the program with 'TOUGH2Path program' or put TOUGH2path in the model folder or in the PATH.", "TOUGH2Path", JOptionPane.ERROR_MESSAGE);
            return;
        }
        append(String.format(Locale.US, "\nTOUGH2Path finished (exit code %d, %.1f s).\n", exit, secs));
        File[] vtps = dir.listFiles(new java.io.FilenameFilter() {
            public boolean accept(File d, String n) {
                return n.toLowerCase().endsWith("_t2path.vtp");
            }
        });
        File vtp = vtps != null && vtps.length > 0 ? vtps[0] : null;
        if (exit != 0 || vtp == null) {
            String h = hint(exit);
            JOptionPane.showMessageDialog(this, "TOUGH2Path did not complete (exit code " + exit + ").\n"
                    + (errorLine != null ? errorLine.trim() + "\n" : "") + (h != null ? "\n" + h + "\n" : "")
                    + "\nThe log is in " + new File(dir, "TOUGH2Path.log").getAbsolutePath(), "TOUGH2Path", JOptionPane.WARNING_MESSAGE);
            if (vtp == null || exit != 0) {
                return;
            }
        }
        if (Tough2Viewer.dataobj != null && Tough2Viewer.dataobj.get_dataLoaded()) {
            append("Loading the pathlines: " + vtp.getName() + "\n");
            PathLinesImporter.load(this, new File[]{vtp});
        } else {
            JOptionPane.showMessageDialog(this, "Pathlines written in " + vtp.getAbsolutePath()
                    + "\nLoad the model and use the menu File > Import Pathlines to see them.", "TOUGH2Path", JOptionPane.INFORMATION_MESSAGE);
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
