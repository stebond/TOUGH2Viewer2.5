/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import Tough2ViewerPRJ.MeshGen.MeshGenerator3D;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.rmi.RemoteException;
import javax.swing.JOptionPane;
import visad.VisADException;

/**
 *
 * @author stebond
 */
public class TOUGH2ViewerGUI extends javax.swing.JFrame {

    private AboutBoxFrame aboutBox;
    private InputBoxStructured inputBoxRegular;
    private InputBoxBOAST inputBoxBOAST;
    private InputBoxVoronoi inputBoxVoronoi;
    public VoronoiBlockModel3D VoronoiModel3D;
    public BlockModel3D_BETA VoronoiModel3D_beta;
    public FluxModel3DArrow FluxModel3DWindowArrow;
    public OptionFrame1 OptionBoxWindow;
    public IsoSurface3D IsoSurface3D;
    public JContourFrm CountourPlot;
    public TestCube TestCubeFRM;
    public ImportShapeFrame importShape;
    public IsoSurfaceControlFrame myIsoFrame;
    public ScaleFrame ScaleFramewindow;
    public GetStatistics getStatisticWindow;
    public FlowVector2D flow2d;
    public BallaFrm balla;
    public InputBoxVoroPlusPlus voroplusplus;
    public VoroPlusPlus3D voro3D;
    
    public InputWellsFrm inputWellsBox;
    public InputMODFLOW6 inputMODFLOW6;
    private static final int MEGABYTE = (1024 * 1024);
    public INCON_Generator INCON_Generator_frm;
    public PlotXYvari plotVAR;
    public PlotXYvari1 plotVAR2;
    public CONNE_Editor conneeditor;
    public TimeStepInfo_frm timestep_info;
    public GENER_frm gener;
    public MonitoringLINEQFile myMonitoringLINEQFile;
    /**
     * Creates new form TOUGH2ViewerGUI
     */
    /** Enables the Edit T4 item only if a TOUGH4 input file has been read. */
    public void updateEditT4Menu() {
        boolean on = Tough2Viewer.dataobj != null && Tough2Viewer.dataobj.t4InputFile != null;
        jMenuItemEditT4.setEnabled(on);
    }

    /** "BOAST" submenu of Analysis: plots of the run and curves of the saturation tables, enabled only while a BOAST model is loaded. */
    private javax.swing.JMenu jMenuBoast;
    private javax.swing.JMenuItem jMenuItemBoastCurves;

    private void initBoastPlotsMenu() {
        jMenuItem17.setText("Plots (run summary and wells)");
        jMenuItem17.setToolTipText("Plots of the run summary (.TAB) and of the wells (.WEL) of the loaded BOAST model");
        jMenuItem17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BoastPlotsFrame.openLoaded();
            }
        });
        jMenuItemBoastCurves = new javax.swing.JMenuItem("Curves (relative permeability and capillary pressure)");
        jMenuItemBoastCurves.setToolTipText("Relative permeability (kro, krw, krg, krog) and capillary pressure (Pcow, Pcgo) curves of the saturation tables of the loaded BOAST model");
        jMenuItemBoastCurves.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                BoastCurvesFrame.openLoaded();
            }
        });
        //the item "BOAST Plots" of the Analysis menu becomes a submenu (same position)
        int pos = jMenuStatistic.getMenuComponentCount();
        for (int i = 0; i < jMenuStatistic.getMenuComponentCount(); i++) {
            if (jMenuStatistic.getMenuComponent(i) == jMenuItem17) {
                pos = i;
                break;
            }
        }
        jMenuStatistic.remove(jMenuItem17);
        jMenuBoast = new javax.swing.JMenu("BOAST");
        jMenuBoast.add(jMenuItem17);
        jMenuBoast.add(jMenuItemBoastCurves);
        jMenuStatistic.insert(jMenuBoast, pos);
        jMenuBoast.setEnabled(false);
        jMenuItem17.setEnabled(false);
        jMenuItemBoastCurves.setEnabled(false);
    }


    /** "TOUGH" submenu of Analysis: time series (FOFT, COFT, GOFT, ...) found in the folder of the loaded model. */
    private javax.swing.JMenu jMenuTough;
    private javax.swing.JMenuItem jMenuItemToughSeries;
    private javax.swing.JMenuItem jMenuItemToughLive;
    private javax.swing.JMenuItem jMenuItemToughCurves;

    private void initToughMenu() {
        jMenuToughInit();
    }

    private void jMenuToughInit() {
        jMenuItemToughSeries = new javax.swing.JMenuItem("Time series and solver monitoring (FOFT, COFT, GOFT, LINEQ, T2Well)");
        jMenuItemToughSeries.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                File folder = toughFolder();
                if (folder == null) return;
                myMonitoringLINEQFile = MonitoringLINEQFile.openForFolder(folder);
            }
        });
        jMenuItemToughLive = new javax.swing.JMenuItem("Live monitor of the simulation log (residuals, time steps)");
        jMenuItemToughLive.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                SimulationLogMonitor.open(toughFolder(), toughOutputFile());
            }
        });
        jMenuTough = new javax.swing.JMenu("TOUGH");
        jMenuItemToughCurves = new javax.swing.JMenuItem("Curves (relative permeability and capillary pressure, from the output file)");
        jMenuItemToughCurves.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                OutputCurvesFrame.open(toughOutputFile(), toughFolder());
            }
        });
        jMenuTough.add(jMenuItemToughCurves);
        jMenuTough.add(jMenuItemToughSeries);
        jMenuTough.add(jMenuItemToughLive);
        int pos = jMenuStatistic.getMenuComponentCount();
        for (int i = 0; i < jMenuStatistic.getMenuComponentCount(); i++) {
            if (jMenuStatistic.getMenuComponent(i) == jMenuBoast) {
                pos = i;
                break;
            }
        }
        jMenuStatistic.insert(jMenuTough, pos);
        jMenuTough.addMenuListener(new javax.swing.event.MenuListener() {
            public void menuSelected(javax.swing.event.MenuEvent e) {
                updateToughMenu();
            }
            public void menuDeselected(javax.swing.event.MenuEvent e) {
            }
            public void menuCanceled(javax.swing.event.MenuEvent e) {
            }
        });
        updateToughMenu();
    }

    /** Folder of the loaded TOUGH model (where the output and the time series files are), or null. */
    /** The output file of the simulation loaded in the program (null if none or if it is not there any more). */
    private File toughOutputFile() {
        if (Tough2Viewer.dataobj == null) return null;
        File f = Tough2Viewer.dataobj.loadedOutputFile;
        return (f != null && f.isFile()) ? f : null;
    }

    /** Folder of the loaded output file; if no output file is loaded, the folder of the model (MESH). */
    private File toughFolder() {
        File out = toughOutputFile();
        if (out != null) {
            File parent = out.getAbsoluteFile().getParentFile();
            if (parent != null && parent.isDirectory()) return parent;
        }
        if (Tough2Viewer.dataobj == null) return null;
        String p = Tough2Viewer.dataobj.get_WorkingPath();
        if (p == null || p.trim().isEmpty()) return null;
        File f = new File(p);
        return f.isDirectory() ? f : null;
    }

    /** Enables the TOUGH items according to the files that the folder of the loaded model has. */
    public void updateToughMenu() {
        if (jMenuItemToughSeries == null) return;
        File folder = toughFolder();
        java.util.List<File> logs = SimulationLogMonitor.candidates(folder, toughOutputFile());
        jMenuItemToughLive.setEnabled(folder != null);
        jMenuItemToughCurves.setToolTipText(toughOutputFile() == null
                ? "Load an output file of TOUGH2/TOUGH3, or choose one: the tables are printed after \"rock properties of domain #\""
                : "Tables of " + toughOutputFile().getName() + " (one per rock domain)");
        if (folder == null) {
            jMenuItemToughLive.setToolTipText("Load a model first");
        } else if (logs.isEmpty()) {
            jMenuItemToughLive.setToolTipText("No log file found in the folder of the model: you can choose it in the window");
        } else {
            StringBuilder lb = new StringBuilder("Log of the simulation: ");
            for (int i = 0; i < logs.size() && i < 5; i++) {
                lb.append(i > 0 ? ", " : "").append(logs.get(i).getName());
            }
            jMenuItemToughLive.setToolTipText(lb.toString());
        }
        java.util.List<File> found = folder == null ? new java.util.ArrayList<File>() : MonitoringLINEQFile.findSeriesFiles(folder);
        boolean on = !found.isEmpty();
        jMenuItemToughSeries.setEnabled(on);
        if (on) {
            StringBuilder sb = new StringBuilder("Found in the folder of the model: ");
            for (int i = 0; i < found.size(); i++) {
                sb.append(i > 0 ? ", " : "").append(found.get(i).getName());
            }
            jMenuItemToughSeries.setToolTipText(sb.toString());
        } else {
            jMenuItemToughSeries.setToolTipText(folder == null ? "Load a model first"
                    : "No LINEQ, FOFT, COFT, GOFT or T2Well file with data in the folder of the model");
        }
    }

    public void updateBoastPlotsMenu() {
        boolean on = Tough2Viewer.dataobj != null && Tough2Viewer.dataobj.boastInput != null;
        jMenuItem17.setEnabled(on);
        jMenuItemBoastCurves.setEnabled(on);
        jMenuBoast.setEnabled(on);
    }

    public TOUGH2ViewerGUI() {
      
        initComponents();
        initBoastPlotsMenu();
        initToughMenu();
        javax.swing.JMenuItem miWellRefine = new javax.swing.JMenuItem("Well refinement of a regular grid (Voronoi)...");
        miWellRefine.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                WellRefineDialog.open(TOUGH2ViewerGUI.this);
            }
        });
        jMenu3.add(miWellRefine);
        jMenuItem18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                showIsoSurfaceViewer();
            }
        });

        jLabel12.setText("          ");
        jLabel13.setText("          ");
        jLabel14.setText("          ");
        jLabel15.setText("          ");
        jLabel16.setText("          ");
        jLabel17.setText("          ");
        jLabel18.setText("          ");
        jLabel21.setText("          ");
        jLabel22.setText("          ");
        jLabel24.setText("          ");
        jLabel26.setText("          ");
        jLabelInfo.setText("      ");
        File file = new File(Tough2ViewerPRJ.AppFiles.path("path.ini"));
        boolean exists = (file).exists();
        if (exists) {
            //ok, already launched
        } else {
            LicenseFrame a = new LicenseFrame(this);
            this.setEnabled(false);
        }
        Tough2Viewer.dataobj.read_tough2viewer_settings();
        Tough2Viewer.dataobj.CreteColorArray3f();
        Tough2Viewer.dataobj.read_color_maps();
        Tough2Viewer.dataobj.readINIPathFile();
        
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        jLabel27 = new javax.swing.JLabel();
        jLabelInfo = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jMenuBar1 = new javax.swing.JMenuBar();
        jMenuFile = new javax.swing.JMenu();
        jMenuItemOpenStructuredGrid = new javax.swing.JMenuItem();
        jMenuItemOpenUnstructuredGrid = new javax.swing.JMenuItem();
        jMenuItemUnsctructuredVplusplus = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenuItem13 = new javax.swing.JMenuItem();
        jMenuItemImportSurphaceFile = new javax.swing.JMenuItem();
        jMenuItemImportWells = new javax.swing.JMenuItem();
        jMenuItem11 = new javax.swing.JMenuItem();
        jMenuItem9 = new javax.swing.JMenuItem();
        jMenuItemExit = new javax.swing.JMenuItem();
        jMenu3 = new javax.swing.JMenu();
        jMenuItem14 = new javax.swing.JMenuItem();
        jMenuItemEditT4 = new javax.swing.JMenuItem();
        jMenuItem15 = new javax.swing.JMenuItem();
        jMenuMeshGenerator = new javax.swing.JMenuItem();
        jMenuView = new javax.swing.JMenu();
        jMenuItem3DBlocModel = new javax.swing.JMenuItem();
        jMenuItem3DFlowVector = new javax.swing.JMenuItem();
        jMenuItem3DIsoSurface = new javax.swing.JMenuItem();
        jMenuItem2DCountourPlot = new javax.swing.JMenuItem();
        jMenuItem2DFlowVector = new javax.swing.JMenuItem();
        jMenuItem10 = new javax.swing.JMenuItem();
        jMenuItem18 = new javax.swing.JMenuItem();
        jMenuStatistic = new javax.swing.JMenu();
        jMenuItemStatistic = new javax.swing.JMenuItem();
        jMenuBalla = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem16 = new javax.swing.JMenuItem();
        jMenuItem17 = new javax.swing.JMenuItem();
        jMenuTool = new javax.swing.JMenu();
        jMenuItemOption = new javax.swing.JMenuItem();
        jMenuItemColorScale = new javax.swing.JMenuItem();
        jMenuItemTestJava = new javax.swing.JMenuItem();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();
        jMenuGeostat = new javax.swing.JMenuItem();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenu1 = new javax.swing.JMenu();
        jMenuItemAbout = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("TOUGH2Viewer 2.5");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("File Information"));

        jLabel3.setText("n blocks=");

        jLabel4.setText("xmin=");

        jLabel5.setText("xmax=");

        jLabel6.setText("ymin=");

        jLabel7.setText("ymax=");

        jLabel8.setText("zmin=");

        jLabel9.setText("zmax=");

        jLabel12.setText("jLabel12");

        jLabel13.setText("jLabel13");

        jLabel14.setText("jLabel14");

        jLabel15.setText("jLabel15");

        jLabel16.setText("jLabel16");

        jLabel17.setText("jLabel17");

        jLabel18.setText("jLabel18");

        jLabel19.setText("FileName=");

        jLabel20.setText("Number of time steps=");

        jLabel21.setText("jLabel21");

        jLabel22.setText("jLabel22");

        jLabel23.setText("Grid type=");

        jLabel24.setText("jLabel24");

        jLabel25.setText("FilePath=");

        jLabel26.setText("jLabel26");

        jLabel27.setText("Nodes coordinates:");

        jLabelInfo.setText("Info:");
        jLabelInfo.setAutoscrolls(true);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel19)
                            .addComponent(jLabel23)
                            .addComponent(jLabel25)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(10, 10, 10)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(157, 157, 157)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel24)
                                    .addComponent(jLabel22)
                                    .addComponent(jLabel26)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel3)
                                .addGap(65, 65, 65)
                                .addComponent(jLabel12))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel8))
                                .addGap(25, 25, 25)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addComponent(jLabel13)
                                    .addComponent(jLabel14)
                                    .addComponent(jLabel15))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel9)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jLabel18))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jLabel7)
                                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.TRAILING))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel17)
                                            .addComponent(jLabel16)))))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel20)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel21))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel27))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabelInfo)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(jLabel24))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jLabel22))
                .addGap(10, 10, 10)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel25)
                    .addComponent(jLabel26))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel12))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel27)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel13)
                            .addComponent(jLabel16))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(jLabel17)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jLabel14))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel8, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel15, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel18, javax.swing.GroupLayout.Alignment.TRAILING))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20)
                    .addComponent(jLabel21))
                .addGap(6, 6, 6)
                .addComponent(jLabelInfo))
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createEtchedBorder());

        jLabel1.setFont(new java.awt.Font("Tahoma", 0, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(153, 153, 153));
        jLabel1.setText("University of Bologna");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(408, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, 26, Short.MAX_VALUE)
        );

        jMenuFile.setText("File");
        jMenuFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuFileActionPerformed(evt);
            }
        });

        jMenuItemOpenStructuredGrid.setText("Open structured grid...");
        jMenuItemOpenStructuredGrid.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemOpenStructuredGridActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItemOpenStructuredGrid);

        jMenuItemOpenUnstructuredGrid.setText("Open unstructured grid...");
        jMenuItemOpenUnstructuredGrid.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemOpenUnstructuredGridActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItemOpenUnstructuredGrid);

        jMenuItemUnsctructuredVplusplus.setText("Open unstructured V++ grid...");
        jMenuItemUnsctructuredVplusplus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemUnsctructuredVplusplusActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItemUnsctructuredVplusplus);

        jMenuItem3.setText("Open MODFLOW V++ grid...");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItem3);

        jMenuItem8.setText("Open BOAST grid ...");
        jMenuItem8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem8ActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItem8);

        jMenuItem13.setText("Import Pathlines (vtp)...");
        jMenuItem13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem13ActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItem13);

        jMenuItemImportSurphaceFile.setText("Import Surface File...");
        jMenuItemImportSurphaceFile.setEnabled(false);
        jMenuItemImportSurphaceFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemImportSurphaceFileActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItemImportSurphaceFile);

        jMenuItemImportWells.setText("Import wells...");
        jMenuItemImportWells.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemImportWellsActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItemImportWells);

        jMenuItem11.setText("MonitoringLINEQ_folder");
        jMenuItem11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem11ActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItem11);

        jMenuItem9.setText("Close model");
        jMenuItem9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem9ActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItem9);

        jMenuItemExit.setText("Exit");
        jMenuItemExit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemExitActionPerformed(evt);
            }
        });
        jMenuFile.add(jMenuItemExit);

        jMenuBar1.add(jMenuFile);

        jMenu3.setText("Model");

        jMenuItem14.setText("New T4 Model...");
        jMenuItem14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem14ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem14);

        jMenuItemEditT4.setText("Edit T4...");
        jMenuItemEditT4.setEnabled(false);
        jMenuItemEditT4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemEditT4ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItemEditT4);

        jMenuItem15.setText("New grid...");
        jMenuItem15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem15ActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuItem15);

        jMenuMeshGenerator.setText("Well Mesh Generator...");
        jMenuMeshGenerator.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuMeshGeneratorActionPerformed(evt);
            }
        });
        jMenu3.add(jMenuMeshGenerator);

        jMenuBar1.add(jMenu3);

        jMenuView.setText("View");

        jMenuItem3DBlocModel.setText("3D Block model");
        jMenuItem3DBlocModel.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3DBlocModelActionPerformed(evt);
            }
        });
        jMenuView.add(jMenuItem3DBlocModel);

        jMenuItem3DFlowVector.setText("3D Flow vector");
        jMenuItem3DFlowVector.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3DFlowVectorActionPerformed(evt);
            }
        });
        jMenuView.add(jMenuItem3DFlowVector);

        jMenuItem3DIsoSurface.setText("3D Iso Surface");
        jMenuItem3DIsoSurface.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3DIsoSurfaceActionPerformed(evt);
            }
        });
        jMenuView.add(jMenuItem3DIsoSurface);

        jMenuItem2DCountourPlot.setText("2D Contour plot");
        jMenuItem2DCountourPlot.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2DCountourPlotActionPerformed(evt);
            }
        });
        jMenuView.add(jMenuItem2DCountourPlot);

        jMenuItem2DFlowVector.setText("2D Flow Vector");
        jMenuItem2DFlowVector.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2DFlowVectorActionPerformed(evt);
            }
        });
        jMenuView.add(jMenuItem2DFlowVector);

        jMenuItem10.setText("3D Block model beta");
        jMenuItem10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem10ActionPerformed(evt);
            }
        });
        jMenuView.add(jMenuItem10);

        jMenuItem18.setText("3DIsoSurfaceV2");
        jMenuView.add(jMenuItem18);

        jMenuBar1.add(jMenuView);

        jMenuStatistic.setText("Analysis");

        jMenuItemStatistic.setText("Statistics");
        jMenuItemStatistic.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemStatisticActionPerformed(evt);
            }
        });
        jMenuStatistic.add(jMenuItemStatistic);

        jMenuBalla.setText("Heat and Mass Balance");
        jMenuBalla.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuBallaActionPerformed(evt);
            }
        });
        jMenuStatistic.add(jMenuBalla);

        jMenuItem2.setText("Plot variables");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenuStatistic.add(jMenuItem2);

        jMenuItem4.setText("Plot variables (with scroll bars)");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenuStatistic.add(jMenuItem4);

        jMenuItem6.setText("Simulation time step info");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jMenuStatistic.add(jMenuItem6);

        jMenuItem16.setText("Pathline computation");
        jMenuItem16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem16ActionPerformed(evt);
            }
        });
        jMenuStatistic.add(jMenuItem16);

        jMenuItem17.setText("BOAST Plots");
        jMenuStatistic.add(jMenuItem17);

        jMenuBar1.add(jMenuStatistic);

        jMenuTool.setText("Tools");

        jMenuItemOption.setText("Options");
        jMenuItemOption.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemOptionActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItemOption);

        jMenuItemColorScale.setText("Color scale");
        jMenuItemColorScale.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemColorScaleActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItemColorScale);

        jMenuItemTestJava.setText("Test Java3D");
        jMenuItemTestJava.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemTestJavaActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItemTestJava);

        jMenuItem1.setText("Create INCON");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItem1);

        jMenuItem5.setText("edit CONNE");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItem5);

        jMenuItem7.setText("edit GENER");
        jMenuItem7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem7ActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItem7);

        jMenuGeostat.setText("GeoStatTool");
        jMenuGeostat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuGeostatActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuGeostat);

        jMenuItem12.setText("MultiSimulations");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        jMenuTool.add(jMenuItem12);

        jMenuBar1.add(jMenuTool);

        jMenu1.setText("?");

        jMenuItemAbout.setText("About");
        jMenuItemAbout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItemAboutActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItemAbout);

        jMenuBar1.add(jMenu1);

        setJMenuBar(jMenuBar1);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 66, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
    //my code:

    public void showAboutBox() {
        if (aboutBox == null) {

            aboutBox = new AboutBoxFrame();

        }
        aboutBox.setVisible(true);
    }

    public void showInputBoxWells() {
        if (inputWellsBox == null) {

            inputWellsBox = new InputWellsFrm();

        }
        inputWellsBox.setVisible(true);
    }

    /** Opens the 3D block model; a floating progress indicator is shown until the first image has been drawn. */
    public void showModel3DVoronoi() {
        if (!Tough2Viewer.dataobj.get_dataLoaded()) {
            return;
        }
        if (VoronoiModel3D == null) {
            LoadingIndicator.runWithIndicator(this, "Building the 3D view of the model...", new Runnable() {
                public void run() {
                    showModel3DVoronoiNow();
                    if (VoronoiModel3D == null) {
                        LoadingIndicator.closeCurrent();//the window could not be built
                    }
                }
            });
        } else {
            VoronoiModel3D.setVisible(true);
        }
    }

    private void showModel3DVoronoiNow() {
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            if (VoronoiModel3D == null) {
                MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

                try {
                    VoronoiModel3D = new VoronoiBlockModel3D();
                    VoronoiModel3D.setVisible(true);
                } catch (Exception ex) {
                    String error = "VoronoiBlockModel3D error!!";
                    JOptionPane.showMessageDialog(null, error);
                    // Show the stack trace to locate the failing call
                    java.io.StringWriter sw = new java.io.StringWriter();
                    ex.printStackTrace(new java.io.PrintWriter(sw));
                    ex.printStackTrace();
                    error = sw.toString();
                    if (error.length() > 1800) {
                        error = error.substring(0, 1800);
                    }
                    JOptionPane.showMessageDialog(null, error);
                } catch (OutOfMemoryError ex) {
                    MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
                    long maxMemory = heapUsage.getMax() / MEGABYTE;
                    long usedMemory = heapUsage.getUsed() / MEGABYTE;
                    String error = "VoronoiBlockModel3D view error!!";
                    JOptionPane.showMessageDialog(null, error);
                    error = ex.toString();
                    JOptionPane.showMessageDialog(null, error);
                    error = "Memory Use :" + usedMemory + "M/" + maxMemory + "M";
                    JOptionPane.showMessageDialog(null, error);
                }

            } else {
                VoronoiModel3D.setVisible(true);
            }
        }
    }
public void showModel3DVoronoi_beta() {
        if (!Tough2Viewer.dataobj.get_dataLoaded()) {
            return;
        }
        if (VoronoiModel3D_beta == null) {
            LoadingIndicator.runWithIndicator(this, "Building the 3D view of the model...", new Runnable() {
                public void run() {
                    showModel3DVoronoi_betaNow();
                    if (VoronoiModel3D_beta == null) {
                        LoadingIndicator.closeCurrent();
                    }
                }
            });
        } else {
            VoronoiModel3D_beta.setVisible(true);
        }
    }

    private void showModel3DVoronoi_betaNow() {
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            if (VoronoiModel3D_beta == null) {
                MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();

                try {
                    VoronoiModel3D_beta = new BlockModel3D_BETA();
                    VoronoiModel3D_beta.setVisible(true);
                } catch (Exception ex) {
                    String error = "VoronoiBlockModel3D error!!";
                    JOptionPane.showMessageDialog(null, error);
                    // Show the stack trace to locate the failing call
                    java.io.StringWriter sw = new java.io.StringWriter();
                    ex.printStackTrace(new java.io.PrintWriter(sw));
                    ex.printStackTrace();
                    error = sw.toString();
                    if (error.length() > 1800) {
                        error = error.substring(0, 1800);
                    }
                    JOptionPane.showMessageDialog(null, error);
                } catch (OutOfMemoryError ex) {
                    MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
                    long maxMemory = heapUsage.getMax() / MEGABYTE;
                    long usedMemory = heapUsage.getUsed() / MEGABYTE;
                    String error = "VoronoiBlockModel3D view error!!";
                    JOptionPane.showMessageDialog(null, error);
                    error = ex.toString();
                    JOptionPane.showMessageDialog(null, error);
                    error = "Memory Use :" + usedMemory + "M/" + maxMemory + "M";
                    JOptionPane.showMessageDialog(null, error);
                }

            } else {
                VoronoiModel3D_beta.setVisible(true);
            }
        }
    }
    public void ReBuild3DVoronoi() {
        VoronoiModel3D = new VoronoiBlockModel3D();
        VoronoiModel3D.setVisible(true);
    }

    public void showOptionBox() {
        //the options can be opened also without a model (the model data are then empty); the window made without a model is
        //built again when a model has been loaded
        boolean loaded = Tough2Viewer.dataobj.get_dataLoaded();
        if (OptionBoxWindow != null && loaded && !OptionBoxWindow.builtWithModel) {
            OptionBoxWindow.dispose();
            OptionBoxWindow = null;
        }
        if (OptionBoxWindow == null) {
            OptionBoxWindow = new OptionFrame1();
        }
        OptionBoxWindow.setVisible(true);
    }

    public void showTestJava3D() {
        if (TestCubeFRM == null) {

            TestCubeFRM = new TestCube();

        }
        TestCubeFRM.setVisible(true);
    }

    public void showFluxModel3DArrow() {
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            if (FluxModel3DWindowArrow == null) {
                LoadingIndicator.runWithIndicator(this, "Building the 3D flow view...", new Runnable() {
                    public void run() {
                        try {
                            FluxModel3DWindowArrow = new FluxModel3DArrow();
                            FluxModel3DWindowArrow.setVisible(true);
                        } catch (RuntimeException ex) {
                            LoadingIndicator.closeCurrent();
                            throw ex;
                        }
                    }
                });
            } else {
                FluxModel3DWindowArrow.setVisible(true);
            }
        }
    }

    public void showInputBoxRegular() {
        if (inputBoxRegular == null) {

            inputBoxRegular = new InputBoxStructured();

        }
        inputBoxRegular.setVisible(true);
    }
public void showInputBoxBOAST() {
        if (inputBoxBOAST == null) {

            inputBoxBOAST = new InputBoxBOAST();

        }
        inputBoxBOAST.setVisible(true);
    }
    public void showInputBoxVoroplusplus() {
        if (voroplusplus == null) {

            voroplusplus = new InputBoxVoroPlusPlus();

        }
        voroplusplus.setVisible(true);
    }

    public void showInputBoxVoronoi() {
        if (inputBoxVoronoi == null) {

            inputBoxVoronoi = new InputBoxVoronoi();

        }
        inputBoxVoronoi.setVisible(true);
    }

    public IsoSurfaceViewer isoViewer;

    /** Interactive isosurfaces (several surfaces, variable and time step changed on the fly). */
    public void showIsoSurfaceViewer() {
        if (Tough2Viewer.dataobj == null || !Tough2Viewer.dataobj.get_dataLoaded()) {
            return;
        }
        if (isoViewer != null) {
            isoViewer.dispose();
        }
        LoadingIndicator.runWithIndicator(this, "Building the isosurface view...", new Runnable() {
            public void run() {
                try {
                    isoViewer = new IsoSurfaceViewer();
                    isoViewer.setVisible(true);
                } catch (Throwable ex) {
                    LoadingIndicator.closeCurrent();
                    ErrorReporter.report(ex);
                }
            }
        });
    }

    public void showIsoSurface3D() throws RemoteException, VisADException {
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            if (myIsoFrame == null) {

                myIsoFrame = new IsoSurfaceControlFrame();

            }
            myIsoFrame.refreshState();
            myIsoFrame.setVisible(true);
        }
    }

    /** Data that the contour window was built for (a new file, even of the same model, needs a new window). */
    private String contourDataKey = "";

    public void showCountourPlot() {
        // the window reads the variables, the times and the extent of the model when it is created: a new one is
        // needed when other data have been loaded since (for instance a BOAST output file after the input file)
        String key = System.identityHashCode(Tough2Viewer.dataobj) + "|" + Tough2Viewer.dataobj.get_nxyz() + "|"
                + Tough2Viewer.dataobj.get_TimeSteps() + "|" + Tough2Viewer.dataobj.get_DataFileName() + "|"
                + Tough2Viewer.dataobj.get_xmin() + "|" + Tough2Viewer.dataobj.get_xmax() + "|"
                + Tough2Viewer.dataobj.get_zmin() + "|" + Tough2Viewer.dataobj.get_zmax();
        if (CountourPlot != null && !key.equals(contourDataKey)) {
            CountourPlot.dispose();
            CountourPlot = null;
        }
        if (CountourPlot == null) {

            CountourPlot = new JContourFrm();
            contourDataKey = key;

        }
        CountourPlot.setVisible(true);
    }

    public void show2DFlowVector() {
        if (flow2d == null) {

            flow2d = new FlowVector2D();

        }
        flow2d.setVisible(true);
    }

    public void showBalla() {
        if (balla == null) {

            balla = new BallaFrm();

        }
        balla.setVisible(true);
    }
    public void showMODFLOW6() {
        if (inputMODFLOW6 == null) {

            inputMODFLOW6 = new InputMODFLOW6();

        }
        inputMODFLOW6.setVisible(true);
    }
    /** True if the window belongs to (or is owned by) a T4 input editor: these are not closed with the model. */
    private static boolean belongsToT4Editor(java.awt.Window w) {
        for (java.awt.Window x = w; x != null; x = x.getOwner()) {
            if (x instanceof EditT4Frame) {
                return true;
            }
        }
        return false;
    }

    /**
     * "Close model": closes all the windows of the model (3D views, plots, input boxes, tools), deletes all the data in memory and
     * puts the main window in the state of a freshly started program, so that another model can be loaded. The settings of the
     * program (options, colour maps, folders) are kept. The T4 input editors are not touched.
     */
    public void closeModel() {
        boolean loaded = Tough2Viewer.dataobj != null && Tough2Viewer.dataobj.get_dataLoaded();
        String msg = loaded ? "Close the model? All the windows of the model are closed and the data in memory are deleted."
                : "Close all the windows of the model and delete the data in memory?";
        if (JOptionPane.showConfirmDialog(this, msg, "Close model", JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        try {
            //the settings of the program (options of the session) are saved, to be read again after the reset
            try {
                Tough2Viewer.dataobj.write_tough2viewer_settings();
            } catch (RuntimeException ex) {
                Tough2Viewer.toLogFile("Close model: settings not saved: " + ex);
            }
            //3D views: the universe is released
            try {
                if (VoronoiModel3D != null) {
                    VoronoiModel3D.destroy();
                }
            } catch (RuntimeException ex) {
                Tough2Viewer.toLogFile("Close model: " + ex);
            }
            try {
                if (FluxModel3DWindowArrow != null) {
                    FluxModel3DWindowArrow.destroy();
                }
            } catch (RuntimeException ex) {
                Tough2Viewer.toLogFile("Close model: " + ex);
            }
            PathLinesDialog.closeShared();
            for (java.awt.Window w : java.awt.Window.getWindows()) {
                if (w != this && w.isDisplayable() && !belongsToT4Editor(w)) {
                    w.dispose();
                }
            }
            //references to the windows
            aboutBox = null;
            inputBoxRegular = null;
            inputBoxBOAST = null;
            inputBoxVoronoi = null;
            VoronoiModel3D = null;
            VoronoiModel3D_beta = null;
            FluxModel3DWindowArrow = null;
            OptionBoxWindow = null;
            IsoSurface3D = null;
            CountourPlot = null;
            TestCubeFRM = null;
            importShape = null;
            myIsoFrame = null;
            ScaleFramewindow = null;
            getStatisticWindow = null;
            flow2d = null;
            balla = null;
            voroplusplus = null;
            voro3D = null;
            inputWellsBox = null;
            inputMODFLOW6 = null;
            INCON_Generator_frm = null;
            plotVAR = null;
            plotVAR2 = null;
            conneeditor = null;
            timestep_info = null;
            gener = null;
            myMonitoringLINEQFile = null;
            //data in memory: a new object, then the settings of the program as at the start
            Tough2Viewer.dataobj = new GlobalVariables();
            Tough2Viewer.dataobj.read_tough2viewer_buildnumber();
            Tough2Viewer.dataobj.read_tough2viewer_settings();
            Tough2Viewer.dataobj.CreteColorArray3f();
            Tough2Viewer.dataobj.read_color_maps();
            Tough2Viewer.dataobj.readINIPathFile();
            //main window as at the start
            javax.swing.JLabel[] labels = {jLabel12, jLabel13, jLabel14, jLabel15, jLabel16, jLabel17, jLabel18, jLabel21, jLabel22, jLabel24, jLabel26, jLabelInfo};
            for (javax.swing.JLabel l : labels) {
                l.setText("          ");
            }
            jMenuItemImportSurphaceFile.setEnabled(false);
            jMenuItem2DFlowVector.setEnabled(true);
            jMenuItem2DCountourPlot.setEnabled(true);
            jMenuItem3DIsoSurface.setEnabled(true);
            jMenuItem3DFlowVector.setEnabled(true);
            updateEditT4Menu();
            updateBoastPlotsMenu();
            System.gc();
            UpdateInfoLabel("model closed");
        } finally {
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    public void UpdateInfoLabel(String info) {
        info = "Info: " + info;
        jLabelInfo.setText(info);
    }

    public void UpdateFileInformation() {
        jLabel12.setText(Integer.toString(Tough2Viewer.dataobj.get_nxyz()));
        jLabel13.setText(Double.toString(Tough2Viewer.dataobj.get_xmin()));
        jLabel14.setText(Double.toString(Tough2Viewer.dataobj.get_ymin()));
        jLabel15.setText(Double.toString(Tough2Viewer.dataobj.get_zmin()));
        jLabel16.setText(Double.toString(Tough2Viewer.dataobj.get_xmax()));
        jLabel17.setText(Double.toString(Tough2Viewer.dataobj.get_ymax()));
        jLabel18.setText(Double.toString(Tough2Viewer.dataobj.get_zmax()));
        jLabel21.setText(Integer.toString(Tough2Viewer.dataobj.get_TimeSteps()));
        jLabel22.setText(Tough2Viewer.dataobj.get_DataFileName());
        jLabel22.setText(Tough2Viewer.dataobj.get_DataFileName());
        int i = Tough2Viewer.dataobj.ID_grid_type;
        String gridtype = Tough2Viewer.dataobj.getGridType();
        int dim = gridtype.length();
        gridtype = Integer.toString(dim) + "D - " + gridtype + " - " + Tough2Viewer.dataobj.grid_type[i];
        Tough2Viewer.tough2viewerGUI.jLabel24.setText(gridtype);
        Tough2Viewer.tough2viewerGUI.jLabel26.setText(Tough2Viewer.dataobj.get_DataFilePath());
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            Tough2Viewer.tough2viewerGUI.jMenuItemImportSurphaceFile.setEnabled(true);
            Tough2Viewer.tough2viewerGUI.jMenuItemImportSurphaceFile.setEnabled(true);
            Tough2Viewer.tough2viewerGUI.jMenuView.setEnabled(true);
        }

        if (Tough2Viewer.dataobj.gridType.contentEquals("xyz")) {
            Tough2Viewer.tough2viewerGUI.jMenuItem2DFlowVector.setEnabled(false);
        }
        if (Tough2Viewer.dataobj.gridType.length() < 3) {
            Tough2Viewer.tough2viewerGUI.jMenuItem3DIsoSurface.setEnabled(false);
        }
        if (Tough2Viewer.dataobj.gridType.length() < 2) {
            Tough2Viewer.tough2viewerGUI.jMenuItem2DCountourPlot.setEnabled(false);
            Tough2Viewer.tough2viewerGUI.jMenuItem2DFlowVector.setEnabled(false);
        }
        if (Tough2Viewer.dataobj.FluxFound) {
            Tough2Viewer.tough2viewerGUI.jMenuItem3DFlowVector.setEnabled(true);
        } else {
            Tough2Viewer.tough2viewerGUI.jMenuItem3DFlowVector.setEnabled(false);
        }

    }

    private void jMenuItemStatisticActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemStatisticActionPerformed
        if (Tough2Viewer.dataobj.get_dataLoaded()) {

            if (getStatisticWindow == null) {

                getStatisticWindow = new GetStatistics();

            }
            getStatisticWindow.setVisible(true);
        }
    }//GEN-LAST:event_jMenuItemStatisticActionPerformed

    private void jMenuItemOptionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemOptionActionPerformed
        showOptionBox();
    }//GEN-LAST:event_jMenuItemOptionActionPerformed

    private void jMenuItemAboutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemAboutActionPerformed
        showAboutBox();
    }//GEN-LAST:event_jMenuItemAboutActionPerformed

    private void jMenuItemTestJavaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemTestJavaActionPerformed
        showTestJava3D();
    }//GEN-LAST:event_jMenuItemTestJavaActionPerformed

    private void jMenuItem3DBlocModelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3DBlocModelActionPerformed
        showModel3DVoronoi();
    }//GEN-LAST:event_jMenuItem3DBlocModelActionPerformed

    private void jMenuItem3DIsoSurfaceActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3DIsoSurfaceActionPerformed
        try {
            showIsoSurface3D();
        } catch (Exception e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
    }//GEN-LAST:event_jMenuItem3DIsoSurfaceActionPerformed

    private void jMenuItem3DFlowVectorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3DFlowVectorActionPerformed
        showFluxModel3DArrow();
    }//GEN-LAST:event_jMenuItem3DFlowVectorActionPerformed

    private void jMenuItemColorScaleActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemColorScaleActionPerformed
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            if (ScaleFramewindow == null) {

                ScaleFramewindow = new ScaleFrame();

            }
            ScaleFramewindow.setVisible(true);
        }
    }//GEN-LAST:event_jMenuItemColorScaleActionPerformed

    private void jMenuItem2DCountourPlotActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2DCountourPlotActionPerformed

        showCountourPlot();
    }//GEN-LAST:event_jMenuItem2DCountourPlotActionPerformed

    private void jMenuItem2DFlowVectorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2DFlowVectorActionPerformed
        show2DFlowVector();
    }//GEN-LAST:event_jMenuItem2DFlowVectorActionPerformed

    private void jMenuBallaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuBallaActionPerformed
        showBalla();
    }//GEN-LAST:event_jMenuBallaActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            if (Tough2Viewer.tough2viewerGUI.INCON_Generator_frm != null) {
                Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.setVisible(true);
            } else {
                Tough2Viewer.tough2viewerGUI.INCON_Generator_frm = new INCON_Generator();
                Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.setVisible(true);
            }
        }
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        plotVAR = new PlotXYvari();
        plotVAR.setVisible(true);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        plotVAR2 = new PlotXYvari1();
        plotVAR2.setVisible(true);
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        conneeditor= new CONNE_Editor();
        conneeditor.setVisible(true);
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        timestep_info= new TimeStepInfo_frm();
        timestep_info.setVisible(true);
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem7ActionPerformed
        gener=new GENER_frm();
        gener.setVisible(true);
    }//GEN-LAST:event_jMenuItem7ActionPerformed

    private void jMenuItem10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem10ActionPerformed
        showModel3DVoronoi_beta();
    }//GEN-LAST:event_jMenuItem10ActionPerformed

    private void jMenuGeostatActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuGeostatActionPerformed
       GeoStatTool myGeostatTool=new GeoStatTool();
       myGeostatTool.setVisible(true);
    }//GEN-LAST:event_jMenuGeostatActionPerformed

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
       MultiSimulations myMultiSim=new MultiSimulations();
       myMultiSim.setVisible(true);
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void jMenuFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuFileActionPerformed

    }//GEN-LAST:event_jMenuFileActionPerformed

    private void jMenuItem15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem15ActionPerformed
        T4NewGrid.start(this);
    }//GEN-LAST:event_jMenuItem15ActionPerformed

    private void jMenuItem14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem14ActionPerformed
        T4NewModel.start(this);
    }//GEN-LAST:event_jMenuItem14ActionPerformed

    private void jMenuItemEditT4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemEditT4ActionPerformed
        File f = Tough2Viewer.dataobj == null ? null : Tough2Viewer.dataobj.t4InputFile;
        if (f != null) {
            EditT4Frame.open(f);
        }
    }//GEN-LAST:event_jMenuItemEditT4ActionPerformed

    private void jMenuItemExitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemExitActionPerformed
        System.exit(1);
    }//GEN-LAST:event_jMenuItemExitActionPerformed

    private void jMenuItem9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem9ActionPerformed
        closeModel();
    }//GEN-LAST:event_jMenuItem9ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
        myMonitoringLINEQFile=new MonitoringLINEQFile();
        myMonitoringLINEQFile.setVisible(true);
    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jMenuMeshGeneratorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuMeshGeneratorActionPerformed
        MeshGenerator3D pipppo = new MeshGenerator3D();
        pipppo.setVisible(true);
    }//GEN-LAST:event_jMenuMeshGeneratorActionPerformed

    private void jMenuItemImportWellsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemImportWellsActionPerformed
        showInputBoxWells();        // TODO add your handling code here:
    }//GEN-LAST:event_jMenuItemImportWellsActionPerformed

    private void jMenuItemImportSurphaceFileActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemImportSurphaceFileActionPerformed
        if (importShape == null) {

            importShape = new ImportShapeFrame();

        }
        importShape.setVisible(true);
    }//GEN-LAST:event_jMenuItemImportSurphaceFileActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
        showInputBoxBOAST();
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        showMODFLOW6() ;
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItemUnsctructuredVplusplusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemUnsctructuredVplusplusActionPerformed
        showInputBoxVoroplusplus();
    }//GEN-LAST:event_jMenuItemUnsctructuredVplusplusActionPerformed

    private void jMenuItemOpenUnstructuredGridActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemOpenUnstructuredGridActionPerformed
        showInputBoxVoronoi();
    }//GEN-LAST:event_jMenuItemOpenUnstructuredGridActionPerformed

    private void jMenuItemOpenStructuredGridActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItemOpenStructuredGridActionPerformed
        showInputBoxRegular();
    }//GEN-LAST:event_jMenuItemOpenStructuredGridActionPerformed

    private void jMenuItem16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem16ActionPerformed
        Tough2ViewerPRJ.TOUGH2PathDialog.open(this);
    }//GEN-LAST:event_jMenuItem16ActionPerformed

    private void jMenuItem13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem13ActionPerformed
        Tough2ViewerPRJ.PathLinesImporter.importFiles(this);
    }//GEN-LAST:event_jMenuItem13ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        FormIcons.install();//icon of every form
        /*
         * Set the Nimbus look and feel
         */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /*
         * If Nimbus (introduced in Java SE 6) is not available, stay with the
         * default look and feel. For details see
         * http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Windows".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(TOUGH2ViewerGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(TOUGH2ViewerGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(TOUGH2ViewerGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(TOUGH2ViewerGUI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /*
         * Create and display the form
         */
        java.awt.EventQueue.invokeLater(new Runnable() {

            public void run() {
                new TOUGH2ViewerGUI().setVisible(true);
            }
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    public javax.swing.JLabel jLabel1;
    public javax.swing.JLabel jLabel12;
    public javax.swing.JLabel jLabel13;
    public javax.swing.JLabel jLabel14;
    public javax.swing.JLabel jLabel15;
    public javax.swing.JLabel jLabel16;
    public javax.swing.JLabel jLabel17;
    public javax.swing.JLabel jLabel18;
    public javax.swing.JLabel jLabel19;
    public javax.swing.JLabel jLabel20;
    public javax.swing.JLabel jLabel21;
    public javax.swing.JLabel jLabel22;
    public javax.swing.JLabel jLabel23;
    public javax.swing.JLabel jLabel24;
    public javax.swing.JLabel jLabel25;
    public javax.swing.JLabel jLabel26;
    public javax.swing.JLabel jLabel27;
    public javax.swing.JLabel jLabel3;
    public javax.swing.JLabel jLabel4;
    public javax.swing.JLabel jLabel5;
    public javax.swing.JLabel jLabel6;
    public javax.swing.JLabel jLabel7;
    public javax.swing.JLabel jLabel8;
    public javax.swing.JLabel jLabel9;
    public javax.swing.JLabel jLabelInfo;
    public javax.swing.JMenu jMenu1;
    public javax.swing.JMenu jMenu3;
    public javax.swing.JMenuItem jMenuBalla;
    public javax.swing.JMenuBar jMenuBar1;
    public javax.swing.JMenu jMenuFile;
    public javax.swing.JMenuItem jMenuGeostat;
    public javax.swing.JMenuItem jMenuItem1;
    public javax.swing.JMenuItem jMenuItem10;
    public javax.swing.JMenuItem jMenuItem11;
    public javax.swing.JMenuItem jMenuItem12;
    public javax.swing.JMenuItem jMenuItem13;
    public javax.swing.JMenuItem jMenuItem14;
    public javax.swing.JMenuItem jMenuItem15;
    public javax.swing.JMenuItem jMenuItem16;
    public javax.swing.JMenuItem jMenuItem17;
    public javax.swing.JMenuItem jMenuItem18;
    public javax.swing.JMenuItem jMenuItem2;
    public javax.swing.JMenuItem jMenuItem2DCountourPlot;
    public javax.swing.JMenuItem jMenuItem2DFlowVector;
    public javax.swing.JMenuItem jMenuItem3;
    public javax.swing.JMenuItem jMenuItem3DBlocModel;
    public javax.swing.JMenuItem jMenuItem3DFlowVector;
    public javax.swing.JMenuItem jMenuItem3DIsoSurface;
    public javax.swing.JMenuItem jMenuItem4;
    public javax.swing.JMenuItem jMenuItem5;
    public javax.swing.JMenuItem jMenuItem6;
    public javax.swing.JMenuItem jMenuItem7;
    public javax.swing.JMenuItem jMenuItem8;
    public javax.swing.JMenuItem jMenuItem9;
    public javax.swing.JMenuItem jMenuItemAbout;
    public javax.swing.JMenuItem jMenuItemColorScale;
    public javax.swing.JMenuItem jMenuItemEditT4;
    public javax.swing.JMenuItem jMenuItemExit;
    public javax.swing.JMenuItem jMenuItemImportSurphaceFile;
    public javax.swing.JMenuItem jMenuItemImportWells;
    public javax.swing.JMenuItem jMenuItemOpenStructuredGrid;
    public javax.swing.JMenuItem jMenuItemOpenUnstructuredGrid;
    public javax.swing.JMenuItem jMenuItemOption;
    public javax.swing.JMenuItem jMenuItemStatistic;
    public javax.swing.JMenuItem jMenuItemTestJava;
    public javax.swing.JMenuItem jMenuItemUnsctructuredVplusplus;
    public javax.swing.JMenuItem jMenuMeshGenerator;
    public javax.swing.JMenu jMenuStatistic;
    public javax.swing.JMenu jMenuTool;
    public javax.swing.JMenu jMenuView;
    public javax.swing.JPanel jPanel1;
    public javax.swing.JPanel jPanel2;
    // End of variables declaration//GEN-END:variables
}
