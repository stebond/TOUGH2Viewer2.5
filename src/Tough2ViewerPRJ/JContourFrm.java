/*
 * To change this template, choose Tools | Templates
 * and open the template in the editor.
 */

 /*
 * JGridFrm.java
 *
 * Created on 27-May-2010, 9.41.01
 */
package Tough2ViewerPRJ;

import gov.noaa.pmel.sgt.AbstractPane;
import gov.noaa.pmel.sgt.CartesianGraph;
import gov.noaa.pmel.sgt.CartesianRenderer;
import gov.noaa.pmel.sgt.ColorMap;
import gov.noaa.pmel.sgt.ContourLevels;
import gov.noaa.pmel.sgt.GridAttribute;
import gov.noaa.pmel.sgt.GridCartesianRenderer;
import gov.noaa.pmel.sgt.IndexedColorMap;
import gov.noaa.pmel.sgt.LinearTransform;
import gov.noaa.pmel.sgt.dm.SGTData;
import gov.noaa.pmel.sgt.swing.JClassTree;
import gov.noaa.pmel.sgt.swing.JPlotLayout;
import gov.noaa.pmel.sgt.swing.prop.GridAttributeDialog;
import gov.noaa.pmel.util.Dimension2D;
import gov.noaa.pmel.util.Range2D;
import gov.noaa.pmel.util.Rectangle2D;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.print.PageFormat;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.Hashtable;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.RepaintManager;

/**
 *
 * @author stebond
 */
public class JContourFrm extends javax.swing.JFrame {

    JPlotLayout rpl_;//here there was 'static' in front and there was JplotLayout2
    private GridAttribute gridAttr_;
    PageFormat pageFormat = PrinterJob.getPrinterJob().defaultPage();
    private boolean initcompleted = false;
    int nx = 20;
    int ny = 20;
    int nz = 20;
    int neighbors = 10;
    String[] UM;
    double[][] tableGRD;
    double Xmin_grd, Xmax_grd, Ymin_grd, Ymax_grd, Zmin_grd, Zmax_grd;
    int nx_grd, ny_grd;

    /**
     * Creates new form JGridFrm
     */
    public JContourFrm() {

        initComponents();
        jSlider1.setPaintTicks(true);
        jSlider1.setMinimum(0);
        jSlider1.setMaximum(Tough2Viewer.dataobj.get_TimeSteps() - 1);
        jSlider1.setMajorTickSpacing(1);
        jSlider1.setMinorTickSpacing(1);
        jSlider1.setValue(0);
        Font font = new Font("Serif", Font.ITALIC, 15);
        jSlider1.setFont(font);
        jSlider1.setSnapToTicks(true);
        String Tooltip = Float.toString(Tough2Viewer.dataobj.get_Times(0)) + Tough2Viewer.dataobj.time_UM;
        jSlider1.setToolTipText(SliderLabels.timeText(jSlider1.getValue()));
        SliderLabels.applyTime(jSlider1);//limited labels, first and last always shown
        jSlider1.setPaintLabels(true);
        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(Tough2Viewer.dataobj.getVariableName()));
        UM = Tough2Viewer.dataobj.getVariablesUM();
        String[] value = Tough2Viewer.dataobj.getGridType().length() == 3
                ? new String[]{"XY", "XZ", "YZ", "User defined"} : new String[]{"XY", "XZ", "YZ"};
        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(value));
        initcompleted = true;
        String mygridtype = Tough2Viewer.dataobj.getGridType();
        // 3D models: the first section is in the middle of the model (z=0 is outside of the models with depths, as BOAST)
        float xyz = (float) (0.5 * (Tough2Viewer.dataobj.get_zmin() + Tough2Viewer.dataobj.get_zmax()));
        if (mygridtype.contentEquals("xy")) {
            jComboBox2.setSelectedIndex(0);
            jComboBox2.setEnabled(false);
            xyz =(float) Tough2Viewer.dataobj.get_zmin();
            jTextField1.setText(Float.toString(xyz));
            jTextField1.setEnabled(false);
            jTextField4.setText(Integer.toString(1));
            jTextField4.setEnabled(false);
        }
        if (mygridtype.contentEquals("xz")) {
            jComboBox2.setSelectedIndex(1);
            jComboBox2.setEnabled(false);
            xyz = (float)Tough2Viewer.dataobj.get_ymin();
            jTextField1.setText(Float.toString(xyz));
            jTextField1.setEnabled(false);
            jTextField3.setText(Integer.toString(1));
            jTextField3.setEnabled(false);
        }
        if (mygridtype.contentEquals("yz")) {
            jComboBox2.setSelectedIndex(2);
            jComboBox2.setEnabled(false);
            xyz = (float)Tough2Viewer.dataobj.get_xmin();
            jTextField1.setText(Float.toString(xyz));
            jTextField1.setEnabled(false);
            jTextField2.setText(Integer.toString(1));
            jTextField2.setEnabled(false);
        }
        // Neighbors: 1 (the value of the block) in all the cases, so no averages of different blocks.
        jTextField5.setText("1");
        boolean regular = !Tough2Viewer.dataobj.contourBlockMode() && Tough2Viewer.dataobj.regularStructure();
        if (regular || Tough2Viewer.dataobj.contourBlockMode()) {
            // regular grid (no refinements): the section shows the values of the blocks; nothing to choose
            jTextField5.setEnabled(false);
        }
        if (Tough2Viewer.dataobj.contourBlockMode()) {
            // BOAST: one point of the section per block
            if (jTextField2.isEnabled()) {
                jTextField2.setText(Integer.toString(Tough2Viewer.dataobj.get_nx()));
            }
            if (jTextField3.isEnabled()) {
                jTextField3.setText(Integer.toString(Tough2Viewer.dataobj.get_ny()));
            }
            if (jTextField4.isEnabled()) {
                jTextField4.setText(Integer.toString(Tough2Viewer.dataobj.get_nz()));
            }
        }
        if (regular) {
            // the points of the section are the blocks of the model, and the first section is the top layer
            int nbx = Tough2Viewer.dataobj.structNx();
            int nby = Tough2Viewer.dataobj.structNy();
            int nbz = Tough2Viewer.dataobj.structNzTensor();
            // the fields are the numbers of points of the section: one per block
            if (jTextField2.isEnabled() && nbx > 1) {
                jTextField2.setText(Integer.toString(nbx));
            }
            if (jTextField3.isEnabled() && nby > 1) {
                jTextField3.setText(Integer.toString(nby));
            }
            if (jTextField4.isEnabled() && nbz > 1) {
                jTextField4.setText(Integer.toString(nbz));
            }
            if (mygridtype.length() == 3) {
                xyz = (float) Tough2Viewer.dataobj.get_zmax();
            }
        }
        int a = jComboBox2.getSelectedIndex();
        if (a == 0) {
            jLabel1.setText(Tough2Viewer.dataobj.contourBlockMode() ? "layer K=" : "z=");
        }
        if (a == 1) {
            jLabel1.setText("y=");
        }
        if (a == 2) {
            jLabel1.setText("x=");
        }
        jTextField1.setText(Float.toString(xyz));
        if (a == 0 && Tough2Viewer.dataobj.contourBlockMode()) {
            jTextField1.setText("1");//BOAST: the XY section is a layer of blocks
        }
        createLayerSlider();
        updatePositionControl();
        createPlaneControls();
        createSmoothBar();
        buildControlPanel();
        updateUserPlaneState();
        this.setExtendedState(this.getExtendedState() | JFrame.MAXIMIZED_BOTH);
    }

    private javax.swing.JPanel smoothBar;
    private javax.swing.JComboBox<String> smoothCombo;
    private javax.swing.JCheckBox autoUpdateCheck;
    private javax.swing.Timer autoUpdateTimer;

    /** With "Auto update" selected, redraws the plot (after a short pause, so that a sequence of changes gives one redraw). */
    private void autoUpdate() {
        if (initcompleted && autoUpdateCheck != null && autoUpdateCheck.isSelected()) {
            autoUpdateTimer.restart();
        }
    }

    /** Bar above the plot to choose how smooth the contour lines are (finer grid with a bicubic interpolation). */
    private void createSmoothBar() {
        smoothCombo = new javax.swing.JComboBox<String>(new String[]{"None", "x2", "x4", "x8"});
        smoothCombo.setSelectedIndex(0);
        smoothCombo.setToolTipText("Smooth contour lines: the grid of the section is refined with a bicubic interpolation");
        smoothBar = new javax.swing.JPanel();
        autoUpdateCheck = new javax.swing.JCheckBox("Auto update");
        autoUpdateCheck.setSelected(false);
        autoUpdateCheck.setToolTipText("When selected, the plot is redrawn at every change of the controls");
        autoUpdateTimer = new javax.swing.Timer(200, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                try {
                    redrawPlot();
                } catch (RuntimeException e) {
                    // values that are not complete yet (text being edited): the plot waits for the next change
                }
            }
        });
        autoUpdateTimer.setRepeats(false);
        autoUpdateCheck.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                autoUpdate();
            }
        });
        java.awt.event.ActionListener redraw = new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                autoUpdate();
            }
        };
        java.awt.event.FocusAdapter redrawOnFocus = new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                autoUpdate();
            }
        };
        javax.swing.JTextField[] fields = {jTextField1, jTextField2, jTextField3, jTextField4, jTextField5,
            planeX0, planeY0, planeZ0, planeStrike, planeDip};
        for (javax.swing.JTextField f : fields) {
            f.addActionListener(redraw);//Enter
            f.addFocusListener(redrawOnFocus);
        }
        jComboBox1.addActionListener(redraw);
        jComboBox2.addActionListener(redraw);
        jSlider1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                autoUpdate();
            }
        });
        jSliderK.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                autoUpdate();
            }
        });
        smoothCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                if (rpl_ != null) {
                    redrawPlot();
                }
            }
        });
    }

    /** Same steps as the Plot button (the new plot needs the resize to be laid out in the panel), but the window size stays the same. */
    private void redrawPlot() {
        // the variable and the time of the controls are the ones to plot
        Tough2Viewer.dataobj.set_actualVariableToPlot(jComboBox1.getSelectedIndex());
        Tough2Viewer.dataobj.set_actualTimeToPlot(jSlider1.getValue());
        plotGraph();
        if (rpl_ != null) {
            rpl_.setSize(jPanel1.getSize());
            rpl_.repaint();
        }
        Dimension d = this.getSize();
        this.setSize(d.width + 1, d.height + 1);
        this.setSize(d.width, d.height);
        this.repaint();
    }

    private int smoothFactorSelected() {
        int[] f = {1, 2, 4, 8};
        return smoothCombo == null ? 1 : f[Math.max(0, smoothCombo.getSelectedIndex())];
    }

    private javax.swing.JTextField planeX0, planeY0, planeZ0, planeStrike, planeDip;
    private javax.swing.JPanel groupPlane;

    /** Fields of the user defined plane: a point of the plane, the strike (azimuth from the Y axis, clockwise) and the dip. */
    private void createPlaneControls() {
        double cx = 0.5 * (Tough2Viewer.dataobj.get_xmin() + Tough2Viewer.dataobj.get_xmax());
        double cy = 0.5 * (Tough2Viewer.dataobj.get_ymin() + Tough2Viewer.dataobj.get_ymax());
        double cz = 0.5 * (Tough2Viewer.dataobj.get_zmin() + Tough2Viewer.dataobj.get_zmax());
        planeX0 = new javax.swing.JTextField(Float.toString((float) cx));
        planeY0 = new javax.swing.JTextField(Float.toString((float) cy));
        planeZ0 = new javax.swing.JTextField(Float.toString((float) cz));
        planeStrike = new javax.swing.JTextField("0");
        planeDip = new javax.swing.JTextField("90");
        planeStrike.setToolTipText("Azimuth of the horizontal direction of the plane, in degrees from the Y axis, clockwise (0-360)");
        planeDip.setToolTipText("Angle of the plane with the horizontal: 0 = horizontal plane, 90 = vertical plane");
        planeX0.setToolTipText("X of a point of the plane");
        planeY0.setToolTipText("Y of a point of the plane");
        planeZ0.setToolTipText("Z of a point of the plane");
    }

    /** Shows the fields of the plane only for "User defined", and sets the fields that depend on the type of section. */
    private void updateUserPlaneState() {
        if (Tough2Viewer.dataobj.getGridType().length() != 3) {
            return;//2D models: the controls of the section are fixed
        }
        boolean user = jComboBox2.getSelectedIndex() == 3;
        if (groupPlane != null) {
            groupPlane.setVisible(user);
        }
        jLabel1.setVisible(!user);
        if (jPanelPosition != null) {
            jPanelPosition.setVisible(!user);
        }
        boolean blocks = Tough2Viewer.dataobj.contourBlockMode() || Tough2Viewer.dataobj.regularStructure();
        if (user) {
            jTextField4.setEnabled(false);//nz is not used: the section has nx x ny points over the plane
            jTextField5.setEnabled(true);//the points of an oblique plane are interpolated: the user decides the neighbours
        } else if (blocks) {
            jTextField5.setText("1");
            jTextField5.setEnabled(false);
            jTextField4.setEnabled(true);
        } else {
            jTextField4.setEnabled(true);
        }
    }

    private javax.swing.JPanel titledGroup(String title) {
        javax.swing.JPanel g = new javax.swing.JPanel(new java.awt.GridBagLayout());
        g.setBorder(javax.swing.BorderFactory.createTitledBorder(title));
        return g;
    }

    private void addRow(javax.swing.JPanel g, int row, String label, java.awt.Component c) {
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.gridy = row;
        gc.insets = new java.awt.Insets(2, 6, 2, 6);
        gc.anchor = java.awt.GridBagConstraints.WEST;
        if (label == null) {
            gc.gridx = 0;
            gc.gridwidth = 2;
            gc.weightx = 1.0;
            gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
            g.add(c, gc);
            return;
        }
        gc.gridx = 0;
        g.add(new javax.swing.JLabel(label), gc);
        gc.gridx = 1;
        gc.weightx = 1.0;
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        g.add(c, gc);
    }

    /** Rebuilds the control panel: groups (grid, section, variable and time, display) with aligned labels, then the buttons. */
    private void buildControlPanel() {
        jPanel2.removeAll();
        jPanel2.setLayout(new java.awt.GridBagLayout());
        // grid of the section
        javax.swing.JPanel gGrid = titledGroup("Grid of the section");
        addRow(gGrid, 0, "nx =", jTextField2);
        addRow(gGrid, 1, "ny =", jTextField3);
        addRow(gGrid, 2, "nz =", jTextField4);
        addRow(gGrid, 3, "neigh. =", jTextField5);
        // section
        javax.swing.JPanel gSec = titledGroup("Section");
        addRow(gSec, 0, "Plane", jComboBox2);
        jLabel1.setPreferredSize(null);
        addRow(gSec, 1, null, jLabel1);
        addRow(gSec, 2, null, jPanelPosition);
        // plane defined by the user
        groupPlane = titledGroup("User defined plane");
        addRow(groupPlane, 0, "Point X", planeX0);
        addRow(groupPlane, 1, "Point Y", planeY0);
        addRow(groupPlane, 2, "Point Z", planeZ0);
        addRow(groupPlane, 3, "Strike (deg)", planeStrike);
        addRow(groupPlane, 4, "Dip (deg)", planeDip);
        groupPlane.setVisible(false);
        // variable and time
        javax.swing.JPanel gVar = titledGroup("Variable and time");
        addRow(gVar, 0, "Variable", jComboBox1);
        addRow(gVar, 1, "Time step", jSlider1);
        // display
        javax.swing.JPanel gDisp = titledGroup("Display");
        addRow(gDisp, 0, "Smoothing", smoothCombo);
        addRow(gDisp, 1, null, autoUpdateCheck);
        // buttons
        javax.swing.JPanel gBtn = new javax.swing.JPanel(new java.awt.GridLayout(0, 2, 6, 6));
        gBtn.add(jButton1);
        gBtn.add(jButtonEdit);
        gBtn.add(jTree);
        gBtn.add(jButtonPrint);
        gBtn.add(jButtonLayout);
        gBtn.add(jButtonExport);
        java.awt.GridBagConstraints gc = new java.awt.GridBagConstraints();
        gc.gridx = 0;
        gc.weightx = 1.0;
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.insets = new java.awt.Insets(3, 4, 3, 4);
        gc.gridy = 0;
        jPanel2.add(gGrid, gc);
        gc.gridy = 1;
        jPanel2.add(gSec, gc);
        gc.gridy = 2;
        jPanel2.add(gVar, gc);
        gc.gridy = 3;
        jPanel2.add(groupPlane, gc);
        gc.gridy = 4;
        jPanel2.add(gDisp, gc);
        gc.gridy = 5;
        gc.insets = new java.awt.Insets(10, 4, 3, 4);
        jPanel2.add(gBtn, gc);
        gc.gridy = 6;
        gc.weighty = 1.0;//the space left is under the buttons
        gc.fill = java.awt.GridBagConstraints.BOTH;
        jPanel2.add(javax.swing.Box.createVerticalGlue(), gc);
        gc.gridy = 7;
        gc.weighty = 0.0;
        gc.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gc.insets = new java.awt.Insets(3, 4, 6, 4);
        jPanel2.add(jButton2, gc);
        jSlider1.setPreferredSize(new Dimension(190, jSlider1.getPreferredSize().height));
        jPanel2.revalidate();
    }

    private javax.swing.JSlider jSliderK;
    private javax.swing.JPanel jPanelPosition;
    private java.awt.CardLayout cardPosition;

    /** Replaces the text field of the position of the section with a panel that holds it and a slider (layer K of BOAST). */
    private void createLayerSlider() {
        int nlayers = Math.max(1, Tough2Viewer.dataobj.get_nz());
        jSliderK = new javax.swing.JSlider(1, nlayers, 1);
        jSliderK.setMajorTickSpacing(1);
        jSliderK.setMinorTickSpacing(1);
        jSliderK.setPaintTicks(true);
        jSliderK.setPaintLabels(nlayers <= 12);
        jSliderK.setSnapToTicks(true);
        jSliderK.setToolTipText("Layer K");
        jSliderK.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jTextField1.setText(Integer.toString(jSliderK.getValue()));
            }
        });
        cardPosition = new java.awt.CardLayout();
        jPanelPosition = new javax.swing.JPanel(cardPosition);
        jPanelPosition.add(jTextField1, "text");
        jPanelPosition.add(jSliderK, "slider");
    }

    /** BOAST XY section: the layer K is chosen with a slider; in all the other cases the position is typed. */
    private void updatePositionControl() {
        if (jPanelPosition == null) {
            return;
        }
        boolean layer = Tough2Viewer.dataobj.contourBlockMode() && jComboBox2.getSelectedIndex() == 0;
        if (layer) {
            int k = 1;
            try {
                k = (int) Math.round(Double.parseDouble(jTextField1.getText()));
            } catch (NumberFormatException e) {
                k = 1;
            }
            jSliderK.setValue(Math.max(jSliderK.getMinimum(), Math.min(jSliderK.getMaximum(), k)));
            jTextField1.setText(Integer.toString(jSliderK.getValue()));
        }
        cardPosition.show(jPanelPosition, layer ? "slider" : "text");
        jPanelPosition.revalidate();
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
        jPanel2 = new javax.swing.JPanel();
        jTree = new javax.swing.JButton();
        jButtonLayout = new javax.swing.JButton();
        jButtonEdit = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jButtonPrint = new javax.swing.JButton();
        jComboBox2 = new javax.swing.JComboBox();
        jSlider1 = new javax.swing.JSlider();
        jButton1 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jComboBox1 = new javax.swing.JComboBox();
        jTextField4 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField2 = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jButtonExport = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Contour Plot");

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("SGT"));
        jPanel1.setPreferredSize(new java.awt.Dimension(500, 500));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 392, Short.MAX_VALUE)
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 496, Short.MAX_VALUE)
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Options"));

        jTree.setText("Tree");
        jTree.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTreeActionPerformed(evt);
            }
        });

        jButtonLayout.setText("Layout");
        jButtonLayout.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonLayoutActionPerformed(evt);
            }
        });

        jButtonEdit.setText("Edit");
        jButtonEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonEditActionPerformed(evt);
            }
        });

        jLabel1.setText("z=");

        jButtonPrint.setText("Print");
        jButtonPrint.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonPrintActionPerformed(evt);
            }
        });

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox2ActionPerformed(evt);
            }
        });

        jSlider1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSlider1StateChanged(evt);
            }
        });

        jButton1.setText("Plot");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jTextField1.setText("-2500");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jTextField4.setText("20");

        jTextField3.setText("20");
        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });

        jTextField2.setText("20");

        jLabel4.setText("nz=");

        jLabel5.setText("GridMap");

        jLabel2.setText("nx=");

        jLabel3.setText("ny=");

        jLabel6.setText("Variable");

        jLabel7.setText("Sectioning Plane");

        jLabel8.setText("neigh.=");

        jTextField5.setText("10");

        jButton2.setText("Close");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButtonExport.setText("Export");
        jButtonExport.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonExportActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4)
                                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                        .addGroup(jPanel2Layout.createSequentialGroup()
                                            .addComponent(jLabel2)
                                            .addGap(36, 36, 36))
                                        .addComponent(jLabel8)
                                        .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING))
                                    .addComponent(jLabel3))
                                .addGap(36, 36, 36)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField2, javax.swing.GroupLayout.DEFAULT_SIZE, 88, Short.MAX_VALUE)
                                    .addComponent(jTextField3, javax.swing.GroupLayout.DEFAULT_SIZE, 88, Short.MAX_VALUE)
                                    .addComponent(jTextField4, javax.swing.GroupLayout.DEFAULT_SIZE, 88, Short.MAX_VALUE)
                                    .addComponent(jTextField5, javax.swing.GroupLayout.DEFAULT_SIZE, 88, Short.MAX_VALUE)))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel7)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 37, Short.MAX_VALUE)
                                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 77, Short.MAX_VALUE)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jSlider1, javax.swing.GroupLayout.PREFERRED_SIZE, 136, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButtonPrint)
                            .addComponent(jButtonLayout)
                            .addComponent(jButtonExport)
                            .addComponent(jButtonEdit)
                            .addComponent(jButton1)
                            .addComponent(jButton2)
                            .addComponent(jTree))))
                .addContainerGap())
        );

        jPanel2Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jButton1, jButton2, jButtonEdit, jButtonLayout, jButtonPrint, jComboBox1, jComboBox2, jLabel1, jTextField1, jTree});

        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(6, 6, 6)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8))
                .addGap(9, 9, 9)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(18, 18, 18)
                        .addComponent(jSlider1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(31, 31, 31)
                        .addComponent(jButton1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonEdit)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTree)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButtonPrint))
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButtonLayout)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButtonExport)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 23, Short.MAX_VALUE)
                .addComponent(jButton2))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 404, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(jPanel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 526, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButtonEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonEditActionPerformed

        GridAttributeDialog gad = new GridAttributeDialog();
        gad.setJPane(rpl_);
        CartesianRenderer rend = ((CartesianGraph) rpl_.getFirstLayer().getGraph()).getRenderer();
        gad.setGridCartesianRenderer((GridCartesianRenderer) rend);
        gad.setVisible(true);
    }//GEN-LAST:event_jButtonEditActionPerformed

    private void jTreeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTreeActionPerformed

        JClassTree ct = new JClassTree();
        ct.setModal(false);
        ct.setJPane(rpl_);
        ct.show();
    }//GEN-LAST:event_jTreeActionPerformed

    private void jButtonPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonPrintActionPerformed
        Color saveColor;
        PrinterJob printJob = PrinterJob.getPrinterJob();
        printJob.setPrintable(rpl_, pageFormat);
        printJob.setJobName("Grid Demo");
        if (printJob.printDialog()) {
            try {
                saveColor = rpl_.getBackground();
                if (!saveColor.equals(Color.white)) {
                    rpl_.setBackground(Color.white);
                }
                rpl_.setPageAlign(AbstractPane.TOP,
                        AbstractPane.CENTER);
                RepaintManager currentManager = RepaintManager.currentManager(rpl_);
                currentManager.setDoubleBufferingEnabled(false);
                printJob.print();
                currentManager.setDoubleBufferingEnabled(true);
                rpl_.setBackground(saveColor);
            } catch (PrinterException pe) {
                System.out.println("Error printing: " + pe);
            }
        }

    }//GEN-LAST:event_jButtonPrintActionPerformed

    private void jButtonLayoutActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonLayoutActionPerformed
        PrinterJob pj = PrinterJob.getPrinterJob();
        pageFormat = pj.pageDialog(pageFormat);
    }//GEN-LAST:event_jButtonLayoutActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        Tough2Viewer.dataobj.set_actualVariableToPlot(jComboBox1.getSelectedIndex());
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jSlider1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSlider1StateChanged
        Tough2Viewer.dataobj.set_actualTimeToPlot(jSlider1.getValue());
        String Tooltip = Float.toString(Tough2Viewer.dataobj.get_Times(jSlider1.getValue()));
        jSlider1.setToolTipText(SliderLabels.timeText(jSlider1.getValue()));
    }//GEN-LAST:event_jSlider1StateChanged

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        plotGraph();
        this.repaint();
        Dimension pippo1 = jPanel1.getSize();
        if (rpl_ != null) {
            rpl_.setSize(jPanel1.getSize());
            rpl_.repaint();
        }
        this.repaint();
        Dimension pippo = this.getSize();
        this.setSize(pippo.width + 1, pippo.height + 1);
        this.repaint();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
        int a = jComboBox2.getSelectedIndex();
        double mid = 0.0;
        boolean layerMode = Tough2Viewer.dataobj.contourBlockMode();
        if (a == 0) {
            jLabel1.setText(layerMode ? "layer K=" : "z=");
            mid = layerMode ? 1.0 : 0.5 * (Tough2Viewer.dataobj.get_zmin() + Tough2Viewer.dataobj.get_zmax());
            if (!layerMode && Tough2Viewer.dataobj.regularStructure()) {
                mid = Tough2Viewer.dataobj.get_zmax();//regular grid: the first section is the top layer
            }
        }
        if (a == 1) {
            jLabel1.setText("y=");
            mid = 0.5 * (Tough2Viewer.dataobj.get_ymin() + Tough2Viewer.dataobj.get_ymax());
        }
        if (a == 2) {
            jLabel1.setText("x=");
            mid = 0.5 * (Tough2Viewer.dataobj.get_xmin() + Tough2Viewer.dataobj.get_xmax());
        }
        if (a == 3) {
            jLabel1.setText("");
        }
        // the position of the section must be inside the model: the middle of the model for the new direction
        if (initcompleted && jTextField1.isEnabled() && a != 3) {
            jTextField1.setText(layerMode && a == 0 ? "1" : Float.toString((float) mid));
        }
        updatePositionControl();
        updateUserPlaneState();
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        this.setVisible(false);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButtonExportActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonExportActionPerformed
        //surfer format grd
        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        String filename = "Contour_" + (String) jComboBox1.getSelectedItem() + "_T=" + Integer.toString(jSlider1.getValue()) + ".grd";
        String SuggestedFileName = new java.io.File(FilePathString, filename).getPath();
        File suggestedFile = new File(SuggestedFileName);
        fc.setSelectedFile(suggestedFile);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            String strFilePath = fc.getSelectedFile().toString();
            try {
                //Open an output stream
                FileOutputStream fos = new FileOutputStream(strFilePath, true);
                //DataOutputStream dos = new DataOutputStream(fos);
                PrintStream ps;
                // Print a line of text
                ps = new PrintStream(fos);
                String lineaOUT = "DSAA";
                ps.println(lineaOUT);
                lineaOUT = Integer.toString(nx_grd) + " " + Integer.toString(ny_grd);
                ps.println(lineaOUT);
                lineaOUT = Double.toString(Xmin_grd) + " " + Double.toString(Xmax_grd);
                ps.println(lineaOUT);
                lineaOUT = Double.toString(Ymin_grd) + " " + Double.toString(Ymax_grd);
                ps.println(lineaOUT);
                lineaOUT = Double.toString(Zmin_grd) + " " + Double.toString(Zmax_grd);
                ps.println(lineaOUT);
                for (int j = 0; j < ny_grd; j++) {
                    lineaOUT = "";
                    for (int i = 0; i < nx_grd; i++) {
                        lineaOUT = lineaOUT + Double.toString(tableGRD[j][i]) + " ";
                    }
                    ps.println(lineaOUT);
                }
                ps.println("");
                fos.close();
            } catch (IOException e)// Catches any error condition
            {
                String output = "Unable to write GRD file";
                Tough2Viewer.toLogFile(output);
            }

        }
    }//GEN-LAST:event_jButtonExportActionPerformed
    JPlotLayout makeGraph() {
        /*
    * This example uses a pre-created "Layout" for raster time
    * series to simplify the construction of a plot. The
    * JPlotLayout can plot a single grid with
    * a ColorKey, time series with a LineKey, point collection with a
    * PointCollectionKey, and general X-Y plots with a
    * LineKey. JPlotLayout supports zooming, object selection, and
    * object editing.
         */
        SGTData newData;
        Tough2DataSGT td = null;
        JPlotLayout rpl;//here it was JPlotLayout2...which was modified by me
        ContourLevels clevels;
        /*
    * Take the data from tough2-data
         */
        float nxx = Float.valueOf(jTextField2.getText());
        float nyy = Float.valueOf(jTextField3.getText());
        float nzz = Float.valueOf(jTextField4.getText());
        float floatneighbors = Float.valueOf(jTextField5.getText());
        nx = (int) nxx;
        ny = (int) nyy;
        nz = (int) nzz;
        neighbors = (int) floatneighbors;
        Tough2DataSGT.smoothFactor = smoothFactorSelected();
        // block values (BOAST or regular grid): the fields are the numbers of points of the section; below, the numbers of intervals
        boolean blockPoints = Tough2Viewer.dataobj.contourBlockMode() || Tough2Viewer.dataobj.regularStructure();
        if (blockPoints) {
            nx = Math.max(nx - 1, 1);
            ny = Math.max(ny - 1, 1);
            if (Tough2Viewer.dataobj.contourBlockMode() || Tough2Viewer.dataobj.structNzTensor() > 0) {
                nz = Math.max(nz - 1, 1);
            }
        }

        double xmin = Tough2Viewer.dataobj.get_xmin();
        double xmax = Tough2Viewer.dataobj.get_xmax();
        double deltax = (xmax - xmin) / (double) nx;
        double ymin = Tough2Viewer.dataobj.get_ymin();
        double ymax = Tough2Viewer.dataobj.get_ymax();
        double deltay = (ymax - ymin) / (double) ny;
        double zmin = Tough2Viewer.dataobj.get_zmin();
        double zmax = Tough2Viewer.dataobj.get_zmax();
        double deltaz = (zmax - zmin) / (double) nz;
        float y_su_x = 1.0f;
        String testo = " ";
        // xmin=10;xmax=20;ymin=100;ymax=200;deltax=1;deltay=10;
        Range2D xr = new Range2D(xmin, xmax, deltax);
        Range2D yr = new Range2D(ymin, ymax, deltay);
        Range2D zr = new Range2D(zmin, zmax, deltaz);
        int type = jComboBox2.getSelectedIndex();
        int type1 = 0;
        float xyz = Float.valueOf(jTextField1.getText());
        if (type == 3) {
            double px = Double.parseDouble(planeX0.getText().trim());
            double py = Double.parseDouble(planeY0.getText().trim());
            double pz = Double.parseDouble(planeZ0.getText().trim());
            double strike = Double.parseDouble(planeStrike.getText().trim());
            double dip = Double.parseDouble(planeDip.getText().trim());
            nx = Math.max((int) nxx - 1, 1);//the fields are the numbers of points along the two axes of the plane
            ny = Math.max((int) nyy - 1, 1);
            double[] pr = Tough2Viewer.dataobj.userPlaneRange(px, py, pz, strike, dip);
            Range2D ur = new Range2D(pr[0], pr[1], (pr[1] - pr[0]) / nx);
            Range2D vr = new Range2D(pr[2], pr[3], (pr[3] - pr[2]) / ny);
            Tough2DataSGT.userPlane = new double[]{px, py, pz, strike, dip};
            td = new Tough2DataSGT(Tough2DataSGT.USER_GRID, ur, vr,
                    Tough2DataSGT.TOUGH2DATA, 12.0f, 30.f, 5.0f, nx, ny, nz, xyz, neighbors);
            testo = String.format(java.util.Locale.US, "Plane through (%.5g, %.5g, %.5g), strike %.1f deg, dip %.1f deg", px, py, pz, strike, dip);
            Xmin_grd = pr[0];
            Xmax_grd = pr[1];
            Ymin_grd = pr[2];
            Ymax_grd = pr[3];
            nx_grd = nx + 1;
            ny_grd = ny + 1;
        }
        if (type == 0) {
            type1 = Tough2DataSGT.XY_GRID;
            td = new Tough2DataSGT(type1, xr, yr,
                    Tough2DataSGT.TOUGH2DATA, 12.0f, 30.f, 5.0f, nx, ny, nz, xyz, neighbors);
            y_su_x = (float) (1.0f / ((ymax - ymin) / (xmax - xmin)));
            testo = Tough2Viewer.dataobj.contourBlockMode() ? "XY section: layer K=" + (int) Math.round(xyz) + " (block values)" : "XY section at z=" + jTextField1.getText() + " m" + (Tough2Viewer.dataobj.regularStructure() ? " (block values)" : "");
            Xmin_grd = xmin;
            Xmax_grd = xmax;
            Ymin_grd = ymin;
            Ymax_grd = ymax;
            nx_grd = nx + 1;
            ny_grd = ny + 1;
        }
        if (type == 1) {
            type1 = Tough2DataSGT.XZ_GRID;
            td = new Tough2DataSGT(type1, xr, zr,
                    Tough2DataSGT.TOUGH2DATA, 12.0f, 30.f, 5.0f, nx, ny, nz, xyz, neighbors);
            y_su_x = (float) (1.0f / ((zmax - zmin) / (xmax - xmin)));
            testo = "XZ section at y= " + jTextField1.getText() + (Tough2Viewer.dataobj.boastInput != null ? " ft (block values)" : (Tough2Viewer.dataobj.regularStructure() ? " m (block values)" : " m"));
            Xmin_grd = xmin;
            Xmax_grd = xmax;
            Ymin_grd = zmin;
            Ymax_grd = zmax;
            nx_grd = nx + 1;
            ny_grd = nz + 1;
        }
        if (type == 2) {
            type1 = Tough2DataSGT.YZ_GRID;
            td = new Tough2DataSGT(type1, yr, zr,
                    Tough2DataSGT.TOUGH2DATA, 12.0f, 30.f, 5.0f, nx, ny, nz, xyz, neighbors);
            y_su_x = (float) (1.0f / ((zmax - zmin) / (ymax - ymin)));
            testo = "YZ section at x= " + jTextField1.getText() + (Tough2Viewer.dataobj.boastInput != null ? " ft (block values)" : (Tough2Viewer.dataobj.regularStructure() ? " m (block values)" : " m"));
            Xmin_grd = ymin;
            Xmax_grd = ymax;
            Ymin_grd = zmin;
            Ymax_grd = zmax;
            nx_grd = ny + 1;
            ny_grd = nz + 1;
        }
        tableGRD = td.get_grid();
        newData = td.getSGTData();
        /*
    * Create the layout without a Logo image and with the
    * ColorKey on a separate Pane object.
         */

        rpl = new JPlotLayout(true, false, false, "Countor Plot", null, true);
        rpl.setEditClasses(false);
        /*
    * Create a GridAttribute for CONTOUR style.
         */
        double[] stat = td.get_stat();
        int nlevels = 10;
        double deltalevel = (stat[1] - stat[0]) / nlevels;
        // constant values (also when the interpolation leaves a rounding noise of 1e-16): contour levels at that scale never end
        if (!(Math.abs(stat[1] - stat[0]) > 1e-9 * Math.max(1.0e-30, Math.max(Math.abs(stat[0]), Math.abs(stat[1]))))) {

            String error = "Min==Max. Choose another timestep o parameter";
            JOptionPane.showMessageDialog(null, error);
            rpl = null;
            return rpl;
        }
        Zmin_grd = stat[0];
        Zmax_grd = stat[1];
        Range2D datar = new Range2D(stat[0], stat[1], deltalevel);
        clevels = ContourLevels.getDefault(datar);
        // what the user chose with Edit (style, color map, attributes of the lines) stays when the plot is redrawn
        GridAttribute previous = gridAttr_;
        if (previous != null) {
            try {
                if (previous.getContourLevels() != null && previous.getContourLevels().getDefaultContourLineAttribute() != null) {
                    clevels.setDefaultContourLineAttribute(previous.getContourLevels().getDefaultContourLineAttribute());
                }
            } catch (RuntimeException e) {
                // the levels are the default ones
            }
        }
        gridAttr_ = new GridAttribute(clevels);
        /*
    * Create a ColorMap and change the style to RASTER_CONTOUR.
         */
        ColorMap cmap = null;
        if (previous != null && previous.getColorMap() instanceof gov.noaa.pmel.sgt.TransformAccess) {
            try {
                cmap = previous.getColorMap();
                ((gov.noaa.pmel.sgt.TransformAccess) cmap).setRange(datar);//same colors, on the range of the new data
            } catch (RuntimeException e) {
                cmap = null;
            }
        }
        if (cmap == null) {
            cmap = createColorMap(datar);
        }
        if (cmap instanceof SpreadColorMap) {
            // area fill styles: the classes (indices) are spread over the whole palette, as the raster does with the values
            ((SpreadColorMap) cmap).setClasses(clevels.size());
        }
        gridAttr_.setColorMap(cmap);
        gridAttr_.setStyle(previous != null ? previous.getStyle() : GridAttribute.RASTER_CONTOUR);
        /*
    * Add the grid to the layout and give a label for
    * the ColorKey.
         */
        rpl.addData(newData, gridAttr_, "First Data");
        /*
    * Same scale on both axes: the plot area has the proportions of the section (the axes of the layer take 1.2 x 1.375
    * physical units of margins, the rest is the plot area).
         */
        double secW = Xmax_grd - Xmin_grd;
        double secH = Ymax_grd - Ymin_grd;
        if (secW > 0.0 && secH > 0.0) {
            double ratio = Math.max(0.1, Math.min(10.0, secW / secH));
            double plotW = ratio >= 1.0 ? 6.0 : 4.0 * ratio;
            double plotH = ratio >= 1.0 ? 6.0 / ratio : 4.0;
            rpl.setLayerSizeP(new Dimension2D(plotW + 1.2, plotH + 1.375));
        }
        /*
    * Change the layout's three title lines.
         */
        int index = jComboBox1.getSelectedIndex();
        rpl.setTitles("Contour Plot " + (String) jComboBox1.getSelectedItem() + "(" + UM[index] + ")",
                testo,
                "");
        /*
    * Resize the graph  and place in the "Center" of the frame.
         */
        // rpl.setSize(new Dimension(500, 400));
        Dimension dimen = rpl.getSize();

        /*
    * Resize the key Pane, both the device size and the physical
    * size. Set the size of the key in physical units and place
    * the key pane at the "South" of the frame.
         */
        rpl.setKeyLayerSizeP(new Dimension2D(6.0, 1.02));
        rpl.setKeyBoundsP(new Rectangle2D.Double(0.01, 1.01, 5.98, 1.0));
        return rpl;
    }

    void plotGraph() {
        if (initcompleted) {
            if (rpl_ != null) {
                rpl_.removeAll();
            }
            rpl_ = makeGraph();
            if (rpl_ == null) {
                return;
            }
            rpl_.setBatch(true);
            jPanel1.removeAll();
            jPanel1.add(rpl_, BorderLayout.CENTER);
            jPanel1.repaint();
            this.repaint();
            getContentPane().add(jPanel1, "Center");
            rpl_.setBatch(false);
            rpl_.setBatch(false);
        }
    }

    ColorMap createColorMap(Range2D datar) {
        int[] red
                = {0, 0, 0, 0, 0, 0, 0, 0,
                    0, 0, 0, 0, 0, 0, 0, 0,
                    0, 0, 0, 0, 0, 0, 0, 0,
                    0, 7, 23, 39, 55, 71, 87, 103,
                    119, 135, 151, 167, 183, 199, 215, 231,
                    247, 255, 255, 255, 255, 255, 255, 255,
                    255, 255, 255, 255, 255, 255, 255, 255,
                    255, 246, 228, 211, 193, 175, 158, 140};
        int[] green
                = {0, 0, 0, 0, 0, 0, 0, 0,
                    0, 11, 27, 43, 59, 75, 91, 107,
                    123, 139, 155, 171, 187, 203, 219, 235,
                    251, 255, 255, 255, 255, 255, 255, 255,
                    255, 255, 255, 255, 255, 255, 255, 255,
                    255, 247, 231, 215, 199, 183, 167, 151,
                    135, 119, 103, 87, 71, 55, 39, 23,
                    7, 0, 0, 0, 0, 0, 0, 0};
        int[] blue
                = {127, 143, 159, 175, 191, 207, 223, 239,
                    255, 255, 255, 255, 255, 255, 255, 255,
                    255, 255, 255, 255, 255, 255, 255, 255,
                    255, 247, 231, 215, 199, 183, 167, 151,
                    135, 119, 103, 87, 71, 55, 39, 23,
                    7, 0, 0, 0, 0, 0, 0, 0,
                    0, 0, 0, 0, 0, 0, 0, 0,
                    0, 0, 0, 0, 0, 0, 0, 0};

        SpreadColorMap cmap = new SpreadColorMap(red, green, blue);
        cmap.setTransform(new LinearTransform(0.0, (double) red.length,
                datar.start, datar.end));
        return cmap;
    }
    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButtonEdit;
    private javax.swing.JButton jButtonExport;
    private javax.swing.JButton jButtonLayout;
    private javax.swing.JButton jButtonPrint;
    private javax.swing.JComboBox jComboBox1;
    private javax.swing.JComboBox jComboBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JSlider jSlider1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JButton jTree;
    // End of variables declaration//GEN-END:variables

}
