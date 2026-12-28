/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Tough2ViewerPRJ.MeshGen;

import Tough2ViewerPRJ.PathMemory;
import Tough2ViewerPRJ.JoeStringUtils1;
import Tough2ViewerPRJ.Tough2Viewer;
import java.awt.Color;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import javax.swing.JColorChooser;
import javax.swing.JFileChooser;
import javax.swing.table.DefaultTableModel;
import javax.vecmath.Color3f;

/**
 *
 * @author stefano.bondua
 */

public class ImportWellPath extends javax.swing.JFrame {

    /**
     * Creates new form ImportWellPath
     */
    String FilePathString;
    private static final String PATH_KEY_POINTS = "well_path.points_file";
    ArrayList TotalLinePoints=new ArrayList();
    float xmin=(float)1.0e20;
    float ymin=(float)1.0e20;
    float zmin=(float)1.0e30;
    float xmax=(float)-1.0e30;
    float ymax=(float)-1.0e30;
    float zmax=(float) -1.0e30;
    Double[][] ArrayPointsWell;
    Double[][] ArrayPointsEstimated;
    Double[][] ControlPointWell;
    Double[][] Derivate;
    Double [] ArraySegments;
    Double[][] ArrayPointsMesh;
    MeshGenerator3D tmp;
    int num_points_path_well;
    int n_steps_int;
    int nx,ny,nz,totalpoints;
    int num_point_wells;
    int mun_point_mesh;
    Double[] cumulative_distance_segments;
    Double[] cumulative_distance_estimated;
    Color3f SphereColor = new Color3f(1.0f, 1.0f, 0.0f);
    int num_structured_grid=0;
    // Step 4 additions (built in code, not in the NetBeans form)
    private final javax.swing.JComboBox<String> cbRadialSpacing=new javax.swing.JComboBox<String>(new String[]{"Uniform","Arithmetic","Geometric","Logarithmic"});
    private final javax.swing.JTextField tfRadialFactor=new javax.swing.JTextField("1.5",4);
    private final javax.swing.JCheckBox cbPreviewLog=new javax.swing.JCheckBox("log radius");
    private RingPreview ringPreview;
    private final javax.swing.JLabel lblTotalBlocks=new javax.swing.JLabel("Total number of blocks");
    private final javax.swing.JTextField tfTotalBlocks=new javax.swing.JTextField("1000");
    private final javax.swing.JButton btnCubic=new javax.swing.JButton("Recompute nx, ny, nz (cubic blocks)");
    private final javax.swing.JCheckBox cbCVT=new javax.swing.JCheckBox("CVT (Lloyd)");
    private final javax.swing.JLabel lblLloydIter=new javax.swing.JLabel("Lloyd iterations");
    private final javax.swing.JTextField tfLloydIter=new javax.swing.JTextField("100");
    private final javax.swing.JLabel lblFixedRadius=new javax.swing.JLabel("Fixed shells: growth");
    private final javax.swing.JTextField tfFixedRadius=new javax.swing.JTextField("1.5");
    private final javax.swing.JLabel lblFixedRadius2=new javax.swing.JLabel("up to radius [m]");
    private final javax.swing.JTextField tfRefineRadius=new javax.swing.JTextField("auto");
    private final javax.swing.JCheckBox cbUseInDat=new javax.swing.JCheckBox("Use an existing in.dat as the grid");
    private final javax.swing.JTextField tfInDat=new javax.swing.JTextField(30);
    private final javax.swing.JButton btnInDat=new javax.swing.JButton("Browse...");
    private static final String PATH_KEY_INDAT = "well_path.existing_in_dat";
    public ImportWellPath(java.awt.Frame parent, boolean modal) {
        
       // super(parent, modal);
        initComponents();
        readINIPathFile();
        tmp=(MeshGenerator3D)parent;
        update_total_points();
        jTextField12.setText(Float.toString(tmp.xmin));
        jTextField13.setText(Float.toString(tmp.xmax));
        jTextField14.setText(Float.toString(tmp.ymin));
        jTextField15.setText(Float.toString(tmp.ymax));
        jTextField16.setText(Float.toString(tmp.zmin));
        jTextField17.setText(Float.toString(tmp.zmax));
        customizeStep3();
        customizeStep4();
        suggestCubicBlocks();
       

        jTable4.addKeyListener(new KeyAdapter() {
        @Override
        public void keyPressed(KeyEvent e) {
            if (e.getKeyCode() == KeyEvent.VK_ENTER) {

                int row = jTable4.getSelectedRow();
                int column = jTable4.getSelectedColumn();

                // resul is the new value to insert in the DB
                String resul = jTable4.getValueAt(row, column).toString();
                // id is the primary key of my DB
                

                // update is my method to update. Update needs the id for
                // the where clausule. resul is the value that will receive
                // the cell and you need column to tell what to update.
                update_table(row, column, resul);

            }
        }
    });
        
    }
    private void update_table(int row,int column,String resul)
    {
        if (column==1)
        {
            String start_val=jTable4.getValueAt(row, column-1).toString();
            Double size_segment=Double.parseDouble(resul)-Double.parseDouble(start_val);
            jTable4.setValueAt(size_segment.toString(), row, column+1);
            Double n_blocks=Double.parseDouble(jTable4.getValueAt(row, column+2).toString());
            Double size_block=size_segment/n_blocks;
            jTable4.setValueAt(size_block.toString(), row, column+1);
        }
        
        return;
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jButton1 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jButton2 = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jButton3 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jButton4 = new javax.swing.JButton();
        jComboBox1 = new javax.swing.JComboBox<>();
        jTextField1 = new javax.swing.JTextField();
        jLabel14 = new javax.swing.JLabel();
        jButton13 = new javax.swing.JButton();
        jTextField22 = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jButton8 = new javax.swing.JButton();
        jTextField3 = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        jTextField4 = new javax.swing.JTextField();
        jCheckBox1 = new javax.swing.JCheckBox();
        jPanel9 = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton6 = new javax.swing.JButton();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jButton7 = new javax.swing.JButton();
        jPanel10 = new javax.swing.JPanel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jTable4 = new javax.swing.JTable();
        jButton14 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel23 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jButton9 = new javax.swing.JButton();
        jLabel24 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jTextField10 = new javax.swing.JTextField();
        jLabel31 = new javax.swing.JLabel();
        jTextField11 = new javax.swing.JTextField();
        jLabel32 = new javax.swing.JLabel();
        jButton12 = new javax.swing.JButton();
        jTextField19 = new javax.swing.JTextField();
        jLabel25 = new javax.swing.JLabel();
        jTextField20 = new javax.swing.JTextField();
        jLabel40 = new javax.swing.JLabel();
        jCheckBox2 = new javax.swing.JCheckBox();
        jPanel6 = new javax.swing.JPanel();
        jButton10 = new javax.swing.JButton();
        jLabel29 = new javax.swing.JLabel();
        jTextField9 = new javax.swing.JTextField();
        jLabel30 = new javax.swing.JLabel();
        jButton11 = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jTextField13 = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        jTextField14 = new javax.swing.JTextField();
        jTextField15 = new javax.swing.JTextField();
        jLabel35 = new javax.swing.JLabel();
        jLabel34 = new javax.swing.JLabel();
        jLabel38 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        jTextField12 = new javax.swing.JTextField();
        jLabel36 = new javax.swing.JLabel();
        jTextField17 = new javax.swing.JTextField();
        jTextField16 = new javax.swing.JTextField();
        jPanel8 = new javax.swing.JPanel();
        jLabel27 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jLabel26 = new javax.swing.JLabel();
        jLabel28 = new javax.swing.JLabel();
        jTextField6 = new javax.swing.JTextField();
        jTextField7 = new javax.swing.JTextField();
        jTextField18 = new javax.swing.JTextField();
        jLabel39 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jTextArea2 = new javax.swing.JTextArea();
        jCheckBox3 = new javax.swing.JCheckBox();
        jLabel41 = new javax.swing.JLabel();
        jTextField21 = new javax.swing.JTextField();
        jTextField23 = new javax.swing.JTextField();
        jLabel43 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Well Path generator");

        jTabbedPane1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTabbedPane1MouseClicked(evt);
            }
        });
        jTabbedPane1.addComponentListener(new java.awt.event.ComponentAdapter() {
            public void componentShown(java.awt.event.ComponentEvent evt) {
                jTabbedPane1ComponentShown(evt);
            }
        });

        jLabel1.setText("File preview:");

        jButton1.setText("File...");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jTextArea1.setBackground(new java.awt.Color(204, 204, 204));
        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jScrollPane1.setViewportView(jTextArea1);

        jButton2.setText("Import in the table");
        jButton2.setEnabled(false);
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "X", "Y", "Z"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Double.class, java.lang.Double.class, java.lang.Double.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane2.setViewportView(jTable1);

        jButton3.setText("Insert in the scene");
        jButton3.setEnabled(false);
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Points Statistics"));

        jLabel2.setText("xmin:");

        jLabel3.setText("ymin:");

        jLabel4.setText("zmin:");

        jLabel5.setText("xmax:");

        jLabel6.setText("ymax:");

        jLabel7.setText("zmax:");

        jLabel8.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel8.setText("jLabel8");

        jLabel9.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel9.setText("jLabel9");

        jLabel10.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel10.setText("jLabel10");

        jLabel11.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel11.setText("jLabel11");

        jLabel12.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel12.setText("jLabel12");

        jLabel13.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel13.setText("jLabel13");

        jLabel15.setText("n points:");

        jLabel16.setText("jLabel16");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel9))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel10))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel11))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel12))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel7)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel13))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel3Layout.createSequentialGroup()
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel16)))
                .addContainerGap(67, Short.MAX_VALUE))
        );

        jPanel3Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jLabel10, jLabel11, jLabel12, jLabel13, jLabel8, jLabel9});

        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(jLabel10))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(jLabel11))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(jLabel12))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel13))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel15)
                    .addComponent(jLabel16))
                .addContainerGap(34, Short.MAX_VALUE))
        );

        jButton4.setText("UseThisBounds");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Cube", "Sphere" }));

        jTextField1.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField1.setText("0.002");
        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });

        jLabel14.setText("Size:");

        jButton13.setText("EnlargedBound");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        jTextField22.setText("well_A");
        jTextField22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField22ActionPerformed(evt);
            }
        });

        jLabel42.setText("WellName:");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 493, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 493, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jButton2, javax.swing.GroupLayout.Alignment.TRAILING)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jButton13, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jPanel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jButton4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addGap(25, 25, 25))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel14, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jButton3, javax.swing.GroupLayout.Alignment.LEADING))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 59, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel42)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addComponent(jButton1))
                .addGap(117, 117, 117))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel14)
                            .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel42))
                        .addGap(36, 36, 36)
                        .addComponent(jButton3)
                        .addGap(57, 57, 57))))
        );

        jTabbedPane1.addTab("Step 1", jPanel1);

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("Path Info"));

        jLabel17.setText("Length");

        jLabel18.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel18.setText("?");

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel17)
                .addGap(18, 18, 18)
                .addComponent(jLabel18, javax.swing.GroupLayout.DEFAULT_SIZE, 92, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(jLabel18))
                .addContainerGap(17, Short.MAX_VALUE))
        );

        jButton5.setText("Update");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "X", "Y", "Z"
            }
        ));
        jScrollPane3.setViewportView(jTable2);

        jButton8.setText("Add to the scene");
        jButton8.setEnabled(false);
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        jTextField3.setText("0.002");

        jLabel22.setText("Radius");

        jTextField4.setBackground(new java.awt.Color(255, 255, 0));
        jTextField4.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTextField4MouseClicked(evt);
            }
        });
        jTextField4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField4ActionPerformed(evt);
            }
        });

        jCheckBox1.setSelected(true);
        jCheckBox1.setText("Grey");

        jPanel9.setBorder(javax.swing.BorderFactory.createTitledBorder("Constant Size Block"));

        jLabel19.setText("N. of well blocks");

        jTextField2.setText("300");
        jTextField2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField2ActionPerformed(evt);
            }
        });

        jButton6.setText("Update");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jLabel20.setText("Blocks length");

        jLabel21.setHorizontalAlignment(javax.swing.SwingConstants.RIGHT);
        jLabel21.setText("?");

        jButton7.setText("compute well points");
        jButton7.setEnabled(false);
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addComponent(jLabel19)
                        .addGap(18, 18, 18)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButton6))
                    .addGroup(jPanel9Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 101, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel9Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(jButton7)))
                .addContainerGap())
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel9Layout.createSequentialGroup()
                .addGap(13, 13, 13)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel19)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel20, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton7)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel10.setBorder(javax.swing.BorderFactory.createTitledBorder("Well Block Sizes"));

        jTable4.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"0", "800", "800", "10", "80"},
                {"800", "900", "100", "10", "10"},
                {"900", "2900", "2000", "20", "100"}
            },
            new String [] {
                "From mDepth", "To mDepth (m)", "SegmentSize (m)", "Num. Blocks", "Block Size"
            }
        ));
        jTable4.setShowHorizontalLines(true);
        jTable4.setShowVerticalLines(true);
        jTable4.setSurrendersFocusOnKeystroke(true);
        jScrollPane6.setViewportView(jTable4);

        jButton14.setText("Compute well points");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.DEFAULT_SIZE, 539, Short.MAX_VALUE)
                    .addGroup(jPanel10Layout.createSequentialGroup()
                        .addComponent(jButton14)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 147, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 8, Short.MAX_VALUE)
                .addComponent(jButton14)
                .addContainerGap())
        );

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(63, 63, 63)
                                .addComponent(jButton5))
                            .addGroup(jPanel2Layout.createSequentialGroup()
                                .addGap(318, 318, 318)
                                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel2Layout.createSequentialGroup()
                                        .addComponent(jLabel22)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jCheckBox1)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jButton8))
                                    .addComponent(jPanel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(107, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(21, 21, 21)
                        .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(45, 45, 45)
                        .addComponent(jButton5)))
                .addGap(31, 31, 31)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel22)
                            .addComponent(jCheckBox1)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton8)))
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(49, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Step2", jPanel2);

        jLabel23.setText("Add control points");

        jTable3.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 0)));
        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"1000", "0.20", "110"},
                {"2000", "0.15", "110"},
                {"2500", ".10", "110"}
            },
            new String [] {
                "MeasDepth", "Diameter", "Rocktype"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.String.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane4.setViewportView(jTable3);

        jButton9.setText("Generate Points");
        jButton9.setEnabled(false);
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        jLabel24.setText("N. Points around well");

        jTextField5.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField5.setText("6");
        jTextField5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField5ActionPerformed(evt);
            }
        });

        jTextField10.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField10.setText("4");

        jLabel31.setText("N. Point along radius");

        jTextField11.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField11.setText("10.0");

        jLabel32.setText("R2");

        jButton12.setText("Add row");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        jTextField19.setBackground(new java.awt.Color(0, 0, 255));
        jTextField19.setMaximumSize(new java.awt.Dimension(80, 29));
        jTextField19.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jTextField19MouseClicked(evt);
            }
        });
        jTextField19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField19ActionPerformed(evt);
            }
        });

        jLabel25.setText("Color");

        jTextField20.setText("0.002");

        jLabel40.setText("Size:");

        jCheckBox2.setSelected(true);
        jCheckBox2.setText("Grey");

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel23)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 325, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(28, 28, 28)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addComponent(jLabel32)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel5Layout.createSequentialGroup()
                                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(jButton12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel24, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel31, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(30, 30, 30)
                                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))))))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGap(44, 44, 44)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton9)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel40)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jCheckBox2)
                                .addGap(74, 74, 74)
                                .addComponent(jLabel25)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField19, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(546, Short.MAX_VALUE))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addComponent(jLabel23)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel24)
                            .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel31))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel32))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton12))
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 179, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(24, 24, 24)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel25)
                    .addComponent(jTextField20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel40)
                    .addComponent(jCheckBox2))
                .addGap(18, 18, 18)
                .addComponent(jButton9)
                .addContainerGap(261, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Step3", jPanel5);

        jButton10.setText("Add");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jLabel29.setText("Total points: ");

        jTextField9.setText("10.0");

        jLabel30.setText("d min from well points");

        jButton11.setText("suggest a value");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder("Bounds"));

        jTextField13.setText("1000.0");

        jLabel33.setText("xmin");

        jTextField14.setText("0.0");

        jTextField15.setText("1000.0");

        jLabel35.setText("ymin");

        jLabel34.setText("xmax");

        jLabel38.setText("zmax");

        jLabel37.setText("zmin");

        jTextField12.setText("0.0");

        jLabel36.setText("ymax");

        jTextField17.setText("1000.0");

        jTextField16.setText("0.0");

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addComponent(jLabel37)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel38))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel7Layout.createSequentialGroup()
                                .addComponent(jLabel35)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField14))
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addComponent(jLabel33)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel34)
                            .addComponent(jLabel36))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField13)
                    .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(15, Short.MAX_VALUE))
        );

        jPanel7Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jTextField12, jTextField14, jTextField16});

        jPanel7Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jTextField13, jTextField15, jTextField17});

        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel7Layout.createSequentialGroup()
                                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel33)
                                    .addComponent(jLabel34)
                                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jLabel35)
                                .addComponent(jLabel36)
                                .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel37)
                        .addComponent(jLabel38)
                        .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );

        jPanel8.setBorder(javax.swing.BorderFactory.createTitledBorder("Points"));

        jLabel27.setText("ny");

        jTextField8.setText("10");
        jTextField8.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField8FocusLost(evt);
            }
        });

        jLabel26.setText("nx");

        jLabel28.setText("nz");

        jTextField6.setText("10");
        jTextField6.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField6FocusLost(evt);
            }
        });

        jTextField7.setText("10");
        jTextField7.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusLost(java.awt.event.FocusEvent evt) {
                jTextField7FocusLost(evt);
            }
        });

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addComponent(jLabel26)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel8Layout.createSequentialGroup()
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel28)
                            .addComponent(jLabel27))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap())
        );

        jPanel8Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jTextField6, jTextField7, jTextField8});

        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel27)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel28))
                .addContainerGap())
        );

        jPanel8Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {jTextField6, jTextField7, jTextField8});

        jTextField18.setText("1");

        jLabel39.setText("Rocktype");

        jTextArea2.setColumns(20);
        jTextArea2.setRows(5);
        jTextArea2.setText("Note:\nIn case of CVT Mesh, use rocktype>100 \nfor fixed blocks. \nSpecial values are:\nRocktype<100->free\nRocktype = 100->reserved code\nRocktype = 101->fixed\nRocktype = 102->dx allowed\nRocktype = 103->dy allowed\nRocktype = 104->dz allowed\nRocktype = 105->dx and dy allowed\nRocktype = 106->dx and dz allowed\nRocktype = 107->dy and dz allowed\n");
        jScrollPane5.setViewportView(jTextArea2);

        jCheckBox3.setSelected(true);
        jCheckBox3.setText("Grey");

        jLabel41.setText("Size");

        jTextField21.setText("0.002");

        jTextField23.setText("Structured");
        jTextField23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField23ActionPerformed(evt);
            }
        });

        jLabel43.setText("MeshName");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton10)
                    .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                            .addComponent(jPanel7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(18, 18, 18)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel29)
                                .addComponent(jPanel8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel6Layout.createSequentialGroup()
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(jPanel6Layout.createSequentialGroup()
                                    .addComponent(jLabel39)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jTextField18, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel6Layout.createSequentialGroup()
                                    .addComponent(jLabel30)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, 150, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton11))
                        .addGroup(jPanel6Layout.createSequentialGroup()
                            .addComponent(jCheckBox3)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jLabel41)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jTextField21, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(39, 39, 39)
                            .addComponent(jLabel43)
                            .addGap(29, 29, 29)
                            .addComponent(jTextField23, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(51, 51, 51))))
                .addGap(58, 58, 58)
                .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 336, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(283, Short.MAX_VALUE))
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 297, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel8, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton11, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jLabel30)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel39))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jCheckBox3)
                            .addComponent(jLabel41)
                            .addComponent(jTextField21, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField23, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel43))))
                .addGap(12, 12, 12)
                .addComponent(jButton10)
                .addContainerGap(262, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Step4", jPanel6);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 645, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents
 public void readINIPathFile() {
        //last points file of the well path (all the last paths are in paths.ini, see PathMemory)
        FilePathString = PathMemory.get(PATH_KEY_POINTS);
    }
    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        
        final JFileChooser fc =new JFileChooser();
        File[] lastPath = PathMemory.forChooser(PATH_KEY_POINTS);
        if (lastPath[0] != null) {
            fc.setCurrentDirectory(lastPath[0]);
            if (lastPath[1] != null) fc.setSelectedFile(lastPath[1]);
        }
        fc.setDialogTitle("Open points file");
        int returnVal =fc.showOpenDialog(ImportWellPath.this);

        if (returnVal==JFileChooser.APPROVE_OPTION)
        {//start IF
            File file=fc.getSelectedFile();
            String fileName=file.getName();
            //iTough2Viewer.dataobj.set_DataFileName(fileName);
            String FilePath=file.getAbsolutePath();
            
            FilePathString=FilePath;
           
            if(read_in(FilePath))
            {
                tmp.registerInputFile(file);//a copy of the points is kept in the project folder
                String singolLine="";
               for( int i=0;i<TotalLinePoints.size();i++){
                   singolLine+=(String)TotalLinePoints.get(i)+"\n";
                  
                   }
               jTextArea1.setText(singolLine);
            }
           toINIPathFile();
           jButton2.setEnabled(true);
        }//END IF
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        DefaultTableModel model = new DefaultTableModel(new String[] { "X", "Y", "Z",},0);
        jTable1.setModel(model);
        num_points_path_well=TotalLinePoints.size()-1;
        ArrayPointsWell=new Double[TotalLinePoints.size()][4];
        for(int i=1;i<TotalLinePoints.size();i++)
        {
            String singolLine=(String)TotalLinePoints.get(i);
            String[] singol_line_parsed=JoeStringUtils1.parseSpace(singolLine);
            double x=Double.parseDouble(singol_line_parsed[0]);
            double y=Double.parseDouble(singol_line_parsed[1]);
            double z=Double.parseDouble(singol_line_parsed[2]);
            ArrayPointsWell[i-1][0]=x;
            ArrayPointsWell[i-1][1]=y;
            ArrayPointsWell[i-1][2]=z;
            ArrayPointsWell[i-1][3]=(double)-1;
            xmin=(float)Math.min(xmin,x);
            ymin=(float)Math.min(ymin,y);
            zmin=(float)Math.min(zmin,z);
            xmax=(float)Math.max(xmax,x);
            ymax=(float)Math.max(ymax,y);
            zmax=(float)Math.max(zmax,z);
            
            model.addRow(new Object[]{ x, y, z });

        }
        jLabel8.setText(Double.toString(xmin));
        jLabel9.setText(Double.toString(ymin));
        jLabel10.setText(Double.toString(zmin));
        jLabel11.setText(Double.toString(xmax));
        jLabel12.setText(Double.toString(ymax));
        jLabel13.setText(Double.toString(zmax));
        jLabel16.setText(Integer.toString(TotalLinePoints.size()));
        //tmp.xmin=(float)xmin;
        //tmp.ymin=ymin;
        //tmp.zmin=zmin;
        //tmp.xmax=xmax;
        //tmp.ymax=ymax;
        //tmp.zmax=zmax;
        double d=0.0;
    double total_dist=0.0;
    ArraySegments=new Double[TotalLinePoints.size()-1];
    for(int i=0;i<num_points_path_well-1;i++)
    {
        double x1=ArrayPointsWell[i][0];
        double y1=ArrayPointsWell[i][1];
        double z1=ArrayPointsWell[i][2];
        double x2=ArrayPointsWell[i+1][0];
        double y2=ArrayPointsWell[i+1][1];
        double z2=ArrayPointsWell[i+1][2];
        d=dist(x1,y1,z1,x2,y2,z2);
        total_dist+=d;
        ArraySegments[i]=d;
    }
    jLabel18.setText(Double.toString(total_dist));
    jButton3.setEnabled(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        int type=jComboBox1.getSelectedIndex();
        float size=Float.parseFloat(jTextField1.getText());
        String WellPathName=jTextField22.getText();
        tmp.add_points_to_virtual_scene(WellPathName,ArrayPointsWell,TotalLinePoints.size()-1,type,size,-1,SphereColor,true);
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        tmp.xmin=xmin;
        tmp.ymin=ymin;
        tmp.zmin=zmin;
        tmp.xmax=xmax;
        tmp.ymax=ymax;
        tmp.zmax=zmax;
        tmp.recompute_bounds();
        jTextField12.setText(Float.toString(tmp.xmin));
        jTextField13.setText(Float.toString(tmp.xmax));
        jTextField14.setText(Float.toString(tmp.ymin));
        jTextField15.setText(Float.toString(tmp.ymax));
        jTextField16.setText(Float.toString(tmp.zmin));
        jTextField17.setText(Float.toString(tmp.zmax));
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
      String length=jLabel18.getText();
      Double dist=Double.parseDouble(length);
      String n_steps_str=jTextField2.getText();
      Double n_steps_dbl=Double.parseDouble(n_steps_str);
      Double well_blocks_length=dist/n_steps_dbl;
      jLabel21.setText(Double.toString(well_blocks_length));
      jButton7.setEnabled(true);
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jTextField2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField2ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        String length=jLabel18.getText();
        Double dist=Double.parseDouble(length);
        String n_steps_str=jTextField2.getText();
        n_steps_int=(int)Double.parseDouble(n_steps_str);
        Double well_blocks_length=dist/(double)n_steps_int;
        jLabel21.setText(Double.toString(well_blocks_length));
        double alpha=1.0;
        //first of all create a set of 3D points +2
        int num_points_path_well_tmp=num_points_path_well+2;
        Double[][] ArrayPointsWell_tmp=new Double[num_points_path_well_tmp][3];
        Derivate=new Double[n_steps_int][3];
        double dx0=ArrayPointsWell[0][0]-ArrayPointsWell[1][0];
        double dy0=ArrayPointsWell[0][1]-ArrayPointsWell[1][1];
        double dz0=ArrayPointsWell[0][2]-ArrayPointsWell[1][2];
        double dxn=ArrayPointsWell[num_points_path_well-1][0]-ArrayPointsWell[num_points_path_well-2][0];
        double dyn=ArrayPointsWell[num_points_path_well-1][1]-ArrayPointsWell[num_points_path_well-2][1];
        double dzn=ArrayPointsWell[num_points_path_well-1][2]-ArrayPointsWell[num_points_path_well-2][2];
        ArrayPointsWell_tmp[0][0]=ArrayPointsWell[0][0]+dx0;
        ArrayPointsWell_tmp[0][1]=ArrayPointsWell[0][1]+dy0;
        ArrayPointsWell_tmp[0][2]=ArrayPointsWell[0][2]+dz0;
        
        ArrayPointsWell_tmp[num_points_path_well_tmp-1][0]=ArrayPointsWell[num_points_path_well-1][0]+dxn;
        ArrayPointsWell_tmp[num_points_path_well_tmp-1][1]=ArrayPointsWell[num_points_path_well-1][1]+dyn;
        ArrayPointsWell_tmp[num_points_path_well_tmp-1][2]=ArrayPointsWell[num_points_path_well-1][2]+dzn;        
        for(int i =0;i<num_points_path_well;i++)
        {
            for(int j=0;j<3;j++)ArrayPointsWell_tmp[i+1][j]=ArrayPointsWell[i][j];
        }
        //ok now we can go with estimations....
        ArrayPointsEstimated=new Double[n_steps_int][4];
        cumulative_distance_segments=new Double[num_points_path_well_tmp-1];
        cumulative_distance_estimated=new Double[n_steps_int];
        double d=0.0;
        double total_dist=0.0;
        
        for(int i=0;i<num_points_path_well_tmp-1;i++)
        {
            double x1=ArrayPointsWell_tmp[i][0];
            double y1=ArrayPointsWell_tmp[i][1];
            double z1=ArrayPointsWell_tmp[i][2];
            double x2=ArrayPointsWell_tmp[i+1][0];
            double y2=ArrayPointsWell_tmp[i+1][1];
            double z2=ArrayPointsWell_tmp[i+1][2];
            d=dist(x1,y1,z1,x2,y2,z2);
            total_dist+=d;
            cumulative_distance_segments[i]=total_dist;
        }
        
        
        for(int i=0;i<n_steps_int;i++)
        {
            //now we don't know which point belong to our step, so we must find it.
            double step=(double)i* well_blocks_length+well_blocks_length/2.0;
            double step1=step+cumulative_distance_segments[0];
            int p0_tmp_index=-1;
            for(int j=0;j<num_points_path_well_tmp-1;j++)
            {
                if(step1<=cumulative_distance_segments[j+1]&&step1>cumulative_distance_segments[j])
                {
                    p0_tmp_index=j;
                    break;
                }
                
            }
            if(p0_tmp_index<0)
            {
                //houston, we get a problem
                int errore=0;
            }
            double t;
            if(p0_tmp_index==0)
            {
                t=step1;
            }else
            {
                t=step1-cumulative_distance_segments[p0_tmp_index-1];
            }
            double x0,y0,z0,x1,y1,z1,x2,y2,z2,x3,y3,z3;
            x0 = ArrayPointsWell_tmp[p0_tmp_index][0];
            y0 = ArrayPointsWell_tmp[p0_tmp_index][1];
            z0 = ArrayPointsWell_tmp[p0_tmp_index][2];
            x1 = ArrayPointsWell_tmp[p0_tmp_index+1][0];
            y1 = ArrayPointsWell_tmp[p0_tmp_index+1][1];
            z1 = ArrayPointsWell_tmp[p0_tmp_index+1][2];
            x2 = ArrayPointsWell_tmp[p0_tmp_index+2][0];
            y2 = ArrayPointsWell_tmp[p0_tmp_index+2][1];
            z2 = ArrayPointsWell_tmp[p0_tmp_index+2][2];
            x3 = ArrayPointsWell_tmp[p0_tmp_index+3][0];
            y3 = ArrayPointsWell_tmp[p0_tmp_index+3][1];
            z3 = ArrayPointsWell_tmp[p0_tmp_index+3][2];
            double t0 = 0;
            double t1 = Math.pow(dist(x0,y0,z0,x1,y1,z1), alpha) + t0;
            double t2 = Math.pow(dist( x1, y1, z1, x2, y2, z2), alpha) + t1;
            double t3 = Math.pow(dist(x2,y2,z2,x3,y3,z3), alpha) + t2;
           
            double A1x = ((t1 - t) * x0 + (t - t0) * x1) / (t1 - t0);
            double A1y = ((t1 - t) * y0 + (t - t0) * y1) / (t1 - t0);
            double A1z = ((t1 - t) * z0 + (t - t0) * z1) / (t1 - t0);
            
            double A2x = ((t2 - t) * x1 + (t - t1) * x2) / (t2 - t1);
            double A2y = ((t2 - t) * y1 + (t - t1) * y2) / (t2 - t1);
            double A2z = ((t2 - t) * z1 + (t - t1) * z2) / (t2 - t1);
            
            double A3x = ((t3 - t) * x2 + (t - t2) * x3) / (t3 - t2);
            double A3y = ((t3 - t) * y2 + (t - t2) * y3) / (t3 - t2);
            double A3z = ((t3 - t) * z2 + (t - t2) * z3) / (t3 - t2);
            
            double B1x = ((t2 - t) * A1x + (t - t0) * A2x) / (t2 - t0);
            double B1y = ((t2 - t) * A1y + (t - t0) * A2y) / (t2 - t0);
            double B1z = ((t2 - t) * A1z + (t - t0) * A2z) / (t2 - t0);
            
            double B2x = ((t3 - t) * A2x + (t - t1) * A3x) / (t3 - t1);
            double B2y = ((t3 - t) * A2y + (t - t1) * A3y) / (t3 - t1);
            double B2z = ((t3 - t) * A2z + (t - t1) * A3z) / (t3 - t1);
            
            double cx = ((t2 - t) * B1x + (t - t1) * B2x) / (t2 - t1);
            double cy = ((t2 - t) * B1y + (t - t1) * B2y) / (t2 - t1);
            double cz = ((t2 - t) * B1z + (t - t1) * B2z) / (t2 - t1);
            ArrayPointsEstimated[i][0]=cx;
            ArrayPointsEstimated[i][1]=cy;
            ArrayPointsEstimated[i][2]=cz;
            ArrayPointsEstimated[i][3]=(double)101;
            if(i==0)
            {
                cumulative_distance_estimated[0]=0.0;
            }else
            {
                cumulative_distance_estimated[i]=cumulative_distance_estimated[i-1]+dist(cx,cy,cz,ArrayPointsEstimated[i-1][0],ArrayPointsEstimated[i-1][1],ArrayPointsEstimated[i-1][2]);
            }
            double a1xd=1.0/(t1-t0)*(x1-x0);
            double a1yd=1.0/(t1-t0)*(y1-y0);
            double a1zd=1.0/(t1-t0)*(z1-z0);
            
            double a2xd=1.0/(t2-t1)*(x2-x1);
            double a2yd=1.0/(t2-t1)*(y2-y1);
            double a2zd=1.0/(t2-t1)*(z2-z1);
            
            double a3xd=1.0/(t3-t2)*(x3-x2);
            double a3yd=1.0/(t3-t2)*(y3-y2);
            double a3zd=1.0/(t3-t2)*(z3-z2);
            
            double B1dx=1.0/(t2-t0)*(A2x-A1x)+(t2-t)/(t2-t0)*a1xd+(t-t0)/(t2-t0)*a2xd;
            double B1dy=1.0/(t2-t0)*(A2y-A1y)+(t2-t)/(t2-t0)*a1yd+(t-t0)/(t2-t0)*a2yd;
            double B1dz=1.0/(t2-t0)*(A2z-A1z)+(t2-t)/(t2-t0)*a1zd+(t-t0)/(t2-t0)*a2zd;
            
            double B2dx=1.0/(t3-t1)*(A3x-A2x)+(t3-t)/(t3-t1)*a2xd+(t-t1)/(t3-t1)*a3xd;
            double B2dy=1.0/(t3-t1)*(A3y-A2y)+(t3-t)/(t3-t1)*a2yd+(t-t1)/(t3-t1)*a3yd;
            double B2dz=1.0/(t3-t1)*(A3z-A2z)+(t3-t)/(t3-t1)*a2zd+(t-t1)/(t3-t1)*a3zd;
            
            double c1xd=1.0/(t2-t1)*(B2x-B1x)+(t2-t)/(t2-t1)*B1dx+(t-t1)/(t2-t1)*B2dx;
            double c1yd=1.0/(t2-t1)*(B2y-B1y)+(t2-t)/(t2-t1)*B1dy+(t-t1)/(t2-t1)*B2dy;
            double c1zd=1.0/(t2-t1)*(B2z-B1z)+(t2-t)/(t2-t1)*B1dz+(t-t1)/(t2-t1)*B2dz;
            
            double norm=dist(0.0,0.0,0.0,c1xd,c1yd,c1zd);
            Derivate[i][0]=c1xd/norm;
            Derivate[i][1]=c1yd/norm;
            Derivate[i][2]=c1zd/norm;
            
        }
        DefaultTableModel model = new DefaultTableModel(new String[] { "X", "Y", "Z",},0);
        jTable2.setModel(model);
        
        for(int i=0;i<n_steps_int;i++)
        {
            double x=ArrayPointsEstimated[i][0];
            double y=ArrayPointsEstimated[i][1];
            double z=ArrayPointsEstimated[i][2];
            model.addRow(new Object[]{ x, y, z, 101 });

        }
       jButton8.setEnabled(true);
       
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        
        int type=1;
        float size=Float.parseFloat(jTextField3.getText());
        boolean grey=jCheckBox1.isSelected();
        String WellPointsName=jTextField22.getText()+"_Sds";
        tmp.remove_points_set(WellPointsName);//made again with the new values
        ensureInsideDomain(ArrayPointsEstimated,n_steps_int,"well points");
        tmp.add_points_to_virtual_scene(WellPointsName,ArrayPointsEstimated,n_steps_int,type,size,101,SphereColor,grey);
        Tough2Viewer.toLogFile("[Well Path generator] "+recipeWell(WellPointsName));
        jButton9.setEnabled(true);
    }//GEN-LAST:event_jButton8ActionPerformed
    private double myarctan (double x, double y)
    {
        double fi=0.0;
        if(x>0&&y>=0)
        {
            return Math.atan(y/x);
        }else if (x<0&&y>=0)
        {
            return Math.atan(y/x)+Math.PI;
        }
        else if(x<0&&y<=0)
        {
            return Math.atan(y/x)+Math.PI;
        }
        else if(x>0&&y<=0)
        {
            return Math.atan(y/x)+2.0*Math.PI;
        }
        return fi;
    }
    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        String pointname=jTextField22.getText()+"_cp";
        DefaultTableModel model = (DefaultTableModel) jTable3.getModel();
        int num_of_depths=model.getRowCount();
        Double[][] radius=new Double[num_of_depths][3];
        double rocktype=110;
        for (int i = 0; i< model.getRowCount() ; i++)
        {
            radius[i][0] = Double.parseDouble( (String)model.getValueAt(i, 0));
            radius[i][1] = Double.parseDouble( (String)model.getValueAt(i, 1));
            radius[i][2] = Double.parseDouble( (String)model.getValueAt(i, 2));
        }
        
        double r1=1.0;
        double r2=Double.parseDouble(jTextField11.getText());
        double n_radius=Integer.parseInt(jTextField10.getText());
        final int spacingMode=cbRadialSpacing.getSelectedIndex();
        double spacingFactor=1.0;
        try
        {
            spacingFactor=Double.parseDouble(tfRadialFactor.getText().trim());
        }
        catch(NumberFormatException e)
        {
            spacingFactor=-1.0;
        }
        if((spacingMode==1||spacingMode==2)&&spacingFactor<=0.0)
        {
            javax.swing.JOptionPane.showMessageDialog(this,"The factor of the radial spacing must be a positive number.");
            return;
        }
        final double spacingF=spacingFactor;
        int nsector=Integer.parseInt(jTextField5.getText());
        ArrayList points=new ArrayList();
        for(int i=0;i<n_steps_int;i++)
        {
            double distance=cumulative_distance_estimated[i];
            if(distance<=radius[0][0])
            {
                r1=radius[0][1];
                rocktype=radius[0][2];
                
            }else if(distance>radius[num_of_depths-1][0])
            {
                r1=radius[num_of_depths-1][1];
                rocktype=radius[num_of_depths-1][2];
            }else
            {
                for(int ir=0;ir<num_of_depths-1;ir++)
                {
                    if(distance<=radius[ir+1][0]&&distance>radius[ir][0])
                    {
                        r1=radius[ir+1][1];
                        rocktype=radius[ir+1][2];
                        break;
                    }
                }
            }
            
            //Find angle between vertical (0,0,1) and our tangent. Remember tetha?cos-1(a dot b)/(|a||b)). In this case |a|=1 and |b|=1, bx=0,by=0,so.. ) 
            
            double tetha=Math.acos(Derivate[i][2]);
            //fi: the horizontal angle of our tangent vector;
            double fi=myarctan(Derivate[i][1], Derivate[i][0]);
            for(int j = 0;j<nsector;j++)
            {
                
                for(int k = 0;k<n_radius;k++)
                {
                    double r=radiusAt(r1,r2,k,(int)n_radius,spacingMode,spacingF);
                    double csi = 0.0;
                    double c1 = r * Math.cos((double)j / (double)nsector * Math.PI * 2.0);
                    double c2 = r * Math.sin((double)j / (double)nsector *  Math.PI * 2.0);
                    double c3 = 0.0;
                    //'coordinates with respect to the xyz reference system with origin at the center of the circle (rotation)
                    double e1 = (Math.cos(fi) * Math.cos(csi) - Math.cos(tetha) * Math.sin(fi) * Math.sin(csi)) * c1 + (Math.cos(fi) * Math.sin(csi) + Math.cos(tetha) * Math.sin(fi) * Math.cos(csi)) * c2 + (Math.sin(tetha) * Math.sin(fi)) * c3;
                    double e2 = -(Math.sin(fi) * Math.cos(csi) + Math.cos(tetha) * Math.cos(fi) * Math.sin(csi)) * c1 - (Math.sin(fi) * Math.sin(csi) - Math.cos(tetha) * Math.cos(fi) * Math.cos(csi)) * c2 + (Math.sin(tetha) * Math.cos(fi)) * c3;
                    double e3 = (Math.sin(tetha) * Math.sin(csi)) * c1 - (Math.sin(tetha) * Math.cos(csi)) * c2 + Math.cos(tetha) * c3;
                    //'translation
                    double x = ArrayPointsEstimated[i][0] + e1;
                    double y = ArrayPointsEstimated[i][1] + e2;
                    double z = ArrayPointsEstimated[i][2] + e3;
                    double[] p={x,y,z};
                    points.add(p);

                }
            }
        }
        ControlPointWell=new Double[points.size()][4];
        num_point_wells=points.size();
        for(int i=0;i<points.size();i++)
        {
            double[] p=(double[])points.get(i);
            ControlPointWell[i][0]=p[0];
            ControlPointWell[i][1]=p[1];
            ControlPointWell[i][2]=p[2];
            ControlPointWell[i][3]=rocktype;
        }
        int type=1;
        float size=Float.parseFloat(jTextField3.getText());
        Color PointColor=jTextField19.getBackground();
        int r=PointColor.getBlue();
            boolean grey=jCheckBox2.isSelected();
        LateralResult lat=lateralCheck();
        if(lat.bad>0)
        {
            Object[] options={"Auto-adjust","Continue anyway","Cancel"};
            int choice=javax.swing.JOptionPane.showOptionDialog(this,
                "The well may come out interrupted: "+lateralText(lat)+".\nThe well cells (101) do not touch when the next well point is farther sideways than about half of the ring radius.\n\nAuto-adjust chooses smaller well blocks and the ring parameters for you.",
                "Well points too far apart",javax.swing.JOptionPane.DEFAULT_OPTION,javax.swing.JOptionPane.WARNING_MESSAGE,null,options,options[0]);
            if(choice==0)
            {
                autoAdjustAndRedo();
                return;
            }
            if(choice!=1) return;
            Tough2Viewer.toLogFile("[Well Path generator] WARNING: rings made with well points too far apart: "+lateralText(lat));
        }
        tmp.remove_points_set(pointname);//made again with the new values
        ensureInsideDomain(ControlPointWell,points.size(),"points around the well");
        tmp.add_points_to_virtual_scene(pointname,ControlPointWell,points.size(),type,size,110,SphereColor,grey);
        Tough2Viewer.toLogFile("[Well Path generator] "+recipeRings(pointname));
        
        
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jTextField5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField5ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField5ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
    DefaultTableModel model = (DefaultTableModel) jTable3.getModel(); 
    model.addRow(new Object[] { "0","0" });
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jTextField7FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField7FocusLost
        update_total_points();
    }//GEN-LAST:event_jTextField7FocusLost

    private void jTextField6FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField6FocusLost
        update_total_points();
    }//GEN-LAST:event_jTextField6FocusLost

    private void jTextField8FocusLost(java.awt.event.FocusEvent evt) {//GEN-FIRST:event_jTextField8FocusLost
        update_total_points();
    }//GEN-LAST:event_jTextField8FocusLost

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
        jTextField9.setText(jLabel21.getText());
    }//GEN-LAST:event_jButton11ActionPerformed

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        
        update_total_points();
        ArrayList points=new ArrayList();
        double xminp=Double.parseDouble(jTextField12.getText());
        double xmaxp=Double.parseDouble(jTextField13.getText());
        double yminp=Double.parseDouble(jTextField14.getText());
        double ymaxp=Double.parseDouble(jTextField15.getText());
        double zminp=Double.parseDouble(jTextField16.getText());
        double zmaxp=Double.parseDouble(jTextField17.getText());
        double rocktype=Double.parseDouble(jTextField18.getText());
        
        double dx = (xmaxp - xminp) / nx;
        double dy = (ymaxp - yminp) / ny;
        double dz = (zmaxp - zminp) / nz;
        double rmin=Double.parseDouble(jTextField9.getText());
        final boolean cvt=cbCVT.isSelected();
        ArrayList<double[]> fileSeeds=null;
        if(cbUseInDat.isSelected())
        {
            fileSeeds=readInDatSeeds(tfInDat.getText().trim());
            if(fileSeeds==null)
            {
                return;
            }
            PathMemory.put(PATH_KEY_INDAT,tfInDat.getText().trim());
        }
        int lloydIter=100;
        double growth=1.5;
        double h0=fileSeeds!=null?meanSpacing(fileSeeds):Math.cbrt(dx*dy*dz);
        double shellRadius=h0;
        if(cvt)
        {
            if(rocktype>=100&&fileSeeds==null)
            {
                javax.swing.JOptionPane.showMessageDialog(this,"With CVT the rocktype of the free points must be lower than 100 (rocktypes of 100 or more are fixed seeds).");
                return;
            }
            try
            {
                lloydIter=Math.max(0,Integer.parseInt(tfLloydIter.getText().trim()));
                growth=Double.parseDouble(tfFixedRadius.getText().trim());
                String rr=tfRefineRadius.getText().trim();
                if(!rr.equalsIgnoreCase("auto")&&!rr.isEmpty())
                {
                    shellRadius=Double.parseDouble(rr);
                }
            }
            catch(NumberFormatException e)
            {
                javax.swing.JOptionPane.showMessageDialog(this,"Please check the Lloyd iterations, the growth of the shells and the radius of the last shell: they must be numbers (the radius can be 'auto').");
                return;
            }
            if(growth<=1.05||shellRadius<=0.0)
            {
                javax.swing.JOptionPane.showMessageDialog(this,"The growth of the shells must be greater than 1.05 and the radius of the last shell must be positive.");
                return;
            }
        }
        Double[][] shells=null;
        if(cvt)
        {
            shells=fixedShells(growth,shellRadius);
            if(shells!=null&&ensureInsideDomain(shells,shells.length,"fixed shells around the well"))
            {
                //the domain may have been enlarged: the grid uses the new bounds
                xminp=Double.parseDouble(jTextField12.getText());
                xmaxp=Double.parseDouble(jTextField13.getText());
                yminp=Double.parseDouble(jTextField14.getText());
                ymaxp=Double.parseDouble(jTextField15.getText());
                zminp=Double.parseDouble(jTextField16.getText());
                zmaxp=Double.parseDouble(jTextField17.getText());
                dx=(xmaxp-xminp)/nx;
                dy=(ymaxp-yminp)/ny;
                dz=(zmaxp-zminp)/nz;
            }
        }
        final Double[][] shellAxis=(ArrayPointsEstimated!=null&&n_steps_int>0)?ArrayPointsEstimated:null;
        final int shellN=n_steps_int;
        int removedNearWell=0;
        if(fileSeeds!=null)
        {
            Double[][] all=new Double[fileSeeds.size()][4];
            for(int i=0;i<all.length;i++)
            {
                for(int k=0;k<4;k++)all[i][k]=fileSeeds.get(i)[k];
            }
            ensureInsideDomain(all,all.length,"seeds of the existing grid");
            //rings: farthest distance of a ring point from the well axis, to test only the seeds that can be near a ring point
            double ringReach=0.0;
            if(shellAxis!=null&&ControlPointWell!=null)
            {
                for(int ip=0;ip<num_point_wells;ip++)
                {
                    ringReach=Math.max(ringReach,nearestWell(shellAxis,shellN,ControlPointWell[ip][0],ControlPointWell[ip][1],ControlPointWell[ip][2]));
                }
            }
            ringReach+=rmin;
            for(double[] sd:fileSeeds)
            {
                double axisDist=shellAxis!=null?nearestWell(shellAxis,shellN,sd[0],sd[1],sd[2]):Double.MAX_VALUE;
                boolean keep=true;
                if(cvt&&axisDist<shellRadius)
                {
                    keep=false;
                }
                if(keep&&axisDist<ringReach&&ControlPointWell!=null)
                {
                    for(int ip=0;ip<num_point_wells;ip++)
                    {
                        if(dist(sd[0],sd[1],sd[2],ControlPointWell[ip][0],ControlPointWell[ip][1],ControlPointWell[ip][2])<rmin)
                        {
                            keep=false;
                            break;
                        }
                    }
                }
                if(keep)points.add(sd);else removedNearWell++;
            }
        }
        else for(int i=0;i<nx;i++)
        {
            for(int j=0;j<ny;j++)
            {
                for(int k=0;k<nz;k++)
                {
                    double xp=(double)i*dx+dx/2.0+xminp;
                    double yp=(double)j*dy+dy/2.0+yminp;
                    double zp=(double)k*dz+dz/2.0+zminp;
                    boolean to_add=true;
                    if(cvt&&shellAxis!=null&&nearestWell(shellAxis,shellN,xp,yp,zp)<shellRadius)
                    {
                        to_add=false;//inside the fixed shells: the free points stay outside
                    }
                    for(int ip=0;ip<num_point_wells&&to_add;ip++)
                    {
                        double xi=ControlPointWell[ip][0];
                        double yi=ControlPointWell[ip][1];
                        double zi=ControlPointWell[ip][2];
                        double dist=dist(xp,yp,zp,xi,yi,zi);
                        if(dist<rmin)
                        {
                            ///point skipped;
                            to_add=false;
                            break;
                        }
                    }
                    if(to_add)
                    {
                        double[] p={xp,yp,zp};
                        points.add(p);
                    }
                }
            }
        }
        ArrayPointsMesh=new Double[points.size()][4];
        mun_point_mesh=points.size();
        for(int i=0;i<points.size();i++)
        {
            double[] p=(double[])points.get(i);
            ArrayPointsMesh[i][0]=p[0];
            ArrayPointsMesh[i][1]=p[1];
            ArrayPointsMesh[i][2]=p[2];
            ArrayPointsMesh[i][3]=p.length>3?p[3]:rocktype;
        }
        int type=1;
        float size=Float.parseFloat(jTextField21.getText());
        boolean grey=jCheckBox3.isSelected();
        num_structured_grid++;
        String meshname=jTextField23.getText();
        tmp.remove_points_set(meshname);//the same name: the mesh is made again with the new values
        tmp.remove_points_set(meshname+"_shells");
        tmp.remove_points_set(meshname+"_fixed");
        boolean added=tmp.add_points_to_virtual_scene(meshname,ArrayPointsMesh,points.size(),type,size,1,SphereColor,grey);
        tmp.cvtLloyd=cvt;
        tmp.cvtMaxIter=lloydIter;
        Tough2Viewer.toLogFile("[Well Path generator] "+recipeGrid(meshname,points.size(),shells==null?0:shells.length,cvt,lloydIter,growth,shellRadius));
        tmp.cvtRefineRatio=1.0;
        if(fileSeeds!=null)
        {
            String msg="Grid from "+tfInDat.getText().trim()+": "+fileSeeds.size()+" seeds read, "+points.size()+" kept, "+removedNearWell+" removed near the well"
                +(cvt?" (inside the fixed shells, radius "+String.format(java.util.Locale.US,"%.4g",shellRadius)+" m, or closer than "+rmin+" m to a ring point)":" (closer than "+rmin+" m to a ring point)")+".";
            Tough2Viewer.toLogFile("[Well Path generator] "+msg);
            if(!cvt)javax.swing.JOptionPane.showMessageDialog(this,msg+"\nThe seeds keep the rocktype of the file.");
        }
        if(cvt&&added)
        {
            if(shells!=null&&shells.length>0)
            {
                tmp.add_points_to_virtual_scene(meshname+"_shells",shells,shells.length,type,size,1,new Color3f(1.0f,0.4f,0.2f),false);
            }
            if(fileSeeds==null)javax.swing.JOptionPane.showMessageDialog(this,"CVT grid: "+points.size()+" free points (rocktype "+(int)rocktype+") outside the fixed shells, and "
                +(shells==null?0:shells.length)+" fixed points in shells around the well, up to a radius of "+String.format(java.util.Locale.US,"%.4g",shellRadius)
                +" m.\nThe well points (101), the rings of Step 3 and the shells are not moved by Lloyd.\nvoro.par will be written with CVT=1 (Lloyd, "+lloydIter+" iterations).");
        }
    }//GEN-LAST:event_jButton10ActionPerformed

    /**
     * Either the controls of the structured grid (bounds, points along x, y and z, total number of blocks, rocktype) or the ones
     * of the existing in.dat are active. What the two ways have in common (distance from the well, CVT, fixed shells, size and
     * name of the seeds) stays active.
     */
    private void updateGridMode()
    {
        boolean file=cbUseInDat.isSelected();
        tfInDat.setEnabled(file);
        btnInDat.setEnabled(file);
        setEnabledDeep(jPanel7,!file);
        setEnabledDeep(jPanel8,!file);
        lblTotalBlocks.setEnabled(!file);
        tfTotalBlocks.setEnabled(!file);
        btnCubic.setEnabled(!file);
        jLabel29.setEnabled(!file);
        jLabel39.setEnabled(!file);
        jTextField18.setEnabled(!file);
    }

    private static void setEnabledDeep(java.awt.Component c,boolean enabled)
    {
        c.setEnabled(enabled);
        if(c instanceof java.awt.Container)
        {
            for(java.awt.Component k:((java.awt.Container)c).getComponents())
            {
                setEnabledDeep(k,enabled);
            }
        }
    }

    private void chooseInDat()
    {
        javax.swing.JFileChooser fc=new javax.swing.JFileChooser();
        File[] last=PathMemory.forChooser(PATH_KEY_INDAT);
        if(last[0]!=null)
        {
            fc.setCurrentDirectory(last[0]);
            if(last[1]!=null)fc.setSelectedFile(last[1]);
        }
        fc.setDialogTitle("in.dat of the existing grid (ID X Y Z ROCKTYPE)");
        if(fc.showOpenDialog(this)==javax.swing.JFileChooser.APPROVE_OPTION)
        {
            tfInDat.setText(fc.getSelectedFile().getAbsolutePath());
            PathMemory.put(PATH_KEY_INDAT,tfInDat.getText());
        }
    }

    /** Seeds {x,y,z,rocktype} of an in.dat (ID X Y Z ROCKTYPE; lines without the ID are accepted); null, with a message, if it cannot be used. */
    private ArrayList<double[]> readInDatSeeds(String fileName)
    {
        File f=new File(fileName);
        if(fileName.isEmpty()||!f.isFile())
        {
            javax.swing.JOptionPane.showMessageDialog(this,"Choose the in.dat of the existing grid (Browse...).");
            return null;
        }
        ArrayList<double[]> out=new ArrayList<double[]>();
        try
        {
            java.io.BufferedReader br=new java.io.BufferedReader(new java.io.InputStreamReader(new FileInputStream(f),"ISO-8859-1"));
            try
            {
                String line;
                while((line=br.readLine())!=null)
                {
                    java.util.StringTokenizer st=new java.util.StringTokenizer(line);
                    int n=st.countTokens();
                    if(n<4||n>6)continue;
                    double[] v=new double[n];
                    try
                    {
                        for(int i=0;i<n;i++)v[i]=Double.parseDouble(st.nextToken());
                    }
                    catch(NumberFormatException e)
                    {
                        continue;//header or comment
                    }
                    out.add(n>=5?new double[]{v[1],v[2],v[3],v[4]}:new double[]{v[0],v[1],v[2],v[3]});
                }
            }
            finally
            {
                br.close();
            }
        }
        catch(IOException e)
        {
            javax.swing.JOptionPane.showMessageDialog(this,"Unable to read "+f.getName()+": "+e.getMessage());
            return null;
        }
        if(out.isEmpty())
        {
            javax.swing.JOptionPane.showMessageDialog(this,"No seeds found in "+f.getName()+". The lines must be: ID X Y Z ROCKTYPE.");
            return null;
        }
        return out;
    }

    /** Mean spacing of the seeds: cube root of the volume of their bounding box per seed. */
    private static double meanSpacing(ArrayList<double[]> seeds)
    {
        double[] mn={Double.MAX_VALUE,Double.MAX_VALUE,Double.MAX_VALUE};
        double[] mx={-Double.MAX_VALUE,-Double.MAX_VALUE,-Double.MAX_VALUE};
        for(double[] s:seeds)
        {
            for(int k=0;k<3;k++)
            {
                mn[k]=Math.min(mn[k],s[k]);
                mx[k]=Math.max(mx[k],s[k]);
            }
        }
        double vol=Math.max(1.0e-12,(mx[0]-mn[0])*(mx[1]-mn[1])*(mx[2]-mn[2]));
        return Math.cbrt(vol/(double)seeds.size());
    }

    /**
     * Fixed seeds on cylindrical shells around the well, that continue the rings of Step 3: the radius of a shell is the one
     * of the previous shell multiplied by growth, and the spacing of its points is the distance between the two shells, so the
     * size of the cells grows with the distance from the well. The rocktype is the one of the rings at the same point of the well.
     */
    private Double[][] fixedShells(double growth,double outerRadius)
    {
        if(ArrayPointsEstimated==null||n_steps_int<2||Derivate==null)
        {
            return null;
        }
        int n=n_steps_int;
        double length=cumulative_distance_estimated[n-1];
        double wellSpacing=Math.max(1.0e-6,length/(double)(n-1));
        double r0;
        try
        {
            r0=Double.parseDouble(jTextField11.getText());
        }
        catch(NumberFormatException e)
        {
            r0=10.0;
        }
        int per=0;
        try
        {
            per=Integer.parseInt(jTextField5.getText().trim())*Integer.parseInt(jTextField10.getText().trim());
        }
        catch(NumberFormatException e)
        {
            per=0;
        }
        boolean ringRocktypes=ControlPointWell!=null&&per>0&&ControlPointWell.length==n*per;
        double defaultRock=(ControlPointWell!=null&&ControlPointWell.length>0)?ControlPointWell[0][3]:110.0;
        ArrayList out=new ArrayList();
        double r=r0;
        int shell=0;
        while(true)
        {
            double rPrev=r;
            r=r*growth;
            shell++;
            if(r>outerRadius)
            {
                break;
            }
            double spacing=r-rPrev;
            int nAround=Math.max(6,(int)Math.round(2.0*Math.PI*r/spacing));
            int step=Math.max(1,(int)Math.round(spacing/wellSpacing));
            for(int i=0;i<n;i+=step)
            {
                double tx=Derivate[i][0],ty=Derivate[i][1],tz=Derivate[i][2];
                double tn=Math.sqrt(tx*tx+ty*ty+tz*tz);
                if(tn<1.0e-12)
                {
                    continue;
                }
                tx/=tn;ty/=tn;tz/=tn;
                //a frame perpendicular to the well
                double rx=0.0,ry=0.0,rz=1.0;
                if(Math.abs(tz)>0.9)
                {
                    rx=1.0;rz=0.0;
                }
                double ux=ty*rz-tz*ry,uy=tz*rx-tx*rz,uz=tx*ry-ty*rx;
                double un=Math.sqrt(ux*ux+uy*uy+uz*uz);
                ux/=un;uy/=un;uz/=un;
                double vx=ty*uz-tz*uy,vy=tz*ux-tx*uz,vz=tx*uy-ty*ux;
                double rock=ringRocktypes?ControlPointWell[i*per][3]:defaultRock;
                double offset=(double)(shell+(i/step))*0.5;//the points of consecutive shells are not aligned
                for(int j=0;j<nAround;j++)
                {
                    double ang=2.0*Math.PI*((double)j+offset)/(double)nAround;
                    double c=Math.cos(ang)*r,sn=Math.sin(ang)*r;
                    out.add(new double[]{ArrayPointsEstimated[i][0]+c*ux+sn*vx,ArrayPointsEstimated[i][1]+c*uy+sn*vy,ArrayPointsEstimated[i][2]+c*uz+sn*vz,rock});
                }
            }
            if(out.size()>300000)
            {
                javax.swing.JOptionPane.showMessageDialog(this,"The fixed shells would have more than 300000 points: use a larger growth or a smaller radius.");
                return null;
            }
        }
        Double[][] arr=new Double[out.size()][4];
        for(int i=0;i<out.size();i++)
        {
            double[] q=(double[])out.get(i);
            for(int k=0;k<4;k++)
            {
                arr[i][k]=q[k];
            }
        }
        return arr;
    }

    private double nearestWell(Double[][] well,int n,double x,double y,double z)
    {
        double best=Double.MAX_VALUE;
        for(int i=0;i<n;i++)
        {
            double d=dist(x,y,z,well[i][0],well[i][1],well[i][2]);
            if(d<best)best=d;
        }
        return best;
    }

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        tmp.xmin=xmin-10;
        tmp.ymin=ymin-10;
        tmp.zmin=zmin-10;
        tmp.xmax=xmax+10;
        tmp.ymax=ymax+10;
        tmp.zmax=zmax+10;
        tmp.recompute_bounds();
        jTextField12.setText(Float.toString(tmp.xmin));
        jTextField13.setText(Float.toString(tmp.xmax));
        jTextField14.setText(Float.toString(tmp.ymin));
        jTextField15.setText(Float.toString(tmp.ymax));
        jTextField16.setText(Float.toString(tmp.zmin));
        jTextField17.setText(Float.toString(tmp.zmax));
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jTextField4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField4ActionPerformed

    private void jTextField4MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTextField4MouseClicked
       Color c = JColorChooser.showDialog(this, "Choose a color...", getBackground());
            if (c != null) {
                float r = (float) c.getRed();
                float g = (float) c.getGreen();
                float b = (float) c.getBlue();
                r = r / 255.0f;
                g = g / 255.0f;
                b = b / 255.0f;
                SphereColor=new Color3f(r,g,b);  
                Color c1 = new Color(r, g, b);
                jTextField4.setBackground(c1);
                
            }
        
    }//GEN-LAST:event_jTextField4MouseClicked

    private void jTextField19MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTextField19MouseClicked
        Color c = JColorChooser.showDialog(this, "Choose a color...", getBackground());
            if (c != null) {
                float r = (float) c.getRed();
                float g = (float) c.getGreen();
                float b = (float) c.getBlue();
                r = r / 255.0f;
                g = g / 255.0f;
                b = b / 255.0f;
                SphereColor=new Color3f(r,g,b);    
                Color c1 = new Color(r, g, b);
                jTextField19.setBackground(c1);
                
            }
    }//GEN-LAST:event_jTextField19MouseClicked

    private void jTextField19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField19ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField19ActionPerformed

    private void jTextField22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField22ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField22ActionPerformed

    private void jTextField23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField23ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField23ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        double d=0.0;
        double total_dist=0.0;
        ArraySegments=new Double[TotalLinePoints.size()-1];
        for(int i=0;i<num_points_path_well-1;i++)
        {
            double x1=ArrayPointsWell[i][0];
            double y1=ArrayPointsWell[i][1];
            double z1=ArrayPointsWell[i][2];
            double x2=ArrayPointsWell[i+1][0];
            double y2=ArrayPointsWell[i+1][1];
            double z2=ArrayPointsWell[i+1][2];
            d=dist(x1,y1,z1,x2,y2,z2);
            total_dist+=d;
            ArraySegments[i]=d;
        }
        jLabel18.setText(Double.toString(total_dist));
        }

        private double dist(double x1,double y1,double z1,double x2,double y2,double z2)
        {
            double dist=0.0;
            dist=Math.sqrt((x1-x2)*(x1-x2)+(y1-y2)*(y1-y2)+(z1-z2)*(z1-z2));
            return dist;
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        String length=jLabel18.getText();
        Double dist=Double.parseDouble(length);
        
        DefaultTableModel model1 = (DefaultTableModel) jTable4.getModel();
        int num_of_depths=model1.getRowCount();
        Double[][] blockSize=new Double[num_of_depths][5];
        double rocktype=110;
        n_steps_int=0;
        for (int i = 0; i< model1.getRowCount() ; i++)
        {
            blockSize[i][0] = Double.parseDouble( (String)model1.getValueAt(i, 0));
            blockSize[i][1] = Double.parseDouble( (String)model1.getValueAt(i, 1));
            blockSize[i][2] = Double.parseDouble( (String)model1.getValueAt(i, 2));
            blockSize[i][3] = Double.parseDouble( (String)model1.getValueAt(i, 3));
            blockSize[i][4] = Double.parseDouble( (String)model1.getValueAt(i, 4));
            n_steps_int+=blockSize[i][3];
        }
        Double[] well_blocks_length=new Double[n_steps_int];
        int i_p=0;
        for (int i = 0; i< model1.getRowCount() ; i++)
        {
            
            for(int j=0;j<blockSize[i][3];j++)
            {
                well_blocks_length[i_p]=blockSize[i][4];
                i_p++;
            }
        }
        
        //Double[] well_blocks_length=dist/(double)n_steps_int;
        
        double alpha=1.0;
        //first of all create a set of 3D points +2
        int num_points_path_well_tmp=num_points_path_well+2;
        Double[][] ArrayPointsWell_tmp=new Double[num_points_path_well_tmp][3];
        Derivate=new Double[n_steps_int][3];
        double dx0=ArrayPointsWell[0][0]-ArrayPointsWell[1][0];
        double dy0=ArrayPointsWell[0][1]-ArrayPointsWell[1][1];
        double dz0=ArrayPointsWell[0][2]-ArrayPointsWell[1][2];
        double dxn=ArrayPointsWell[num_points_path_well-1][0]-ArrayPointsWell[num_points_path_well-2][0];
        double dyn=ArrayPointsWell[num_points_path_well-1][1]-ArrayPointsWell[num_points_path_well-2][1];
        double dzn=ArrayPointsWell[num_points_path_well-1][2]-ArrayPointsWell[num_points_path_well-2][2];
        ArrayPointsWell_tmp[0][0]=ArrayPointsWell[0][0]+dx0;
        ArrayPointsWell_tmp[0][1]=ArrayPointsWell[0][1]+dy0;
        ArrayPointsWell_tmp[0][2]=ArrayPointsWell[0][2]+dz0;
        
        ArrayPointsWell_tmp[num_points_path_well_tmp-1][0]=ArrayPointsWell[num_points_path_well-1][0]+dxn;
        ArrayPointsWell_tmp[num_points_path_well_tmp-1][1]=ArrayPointsWell[num_points_path_well-1][1]+dyn;
        ArrayPointsWell_tmp[num_points_path_well_tmp-1][2]=ArrayPointsWell[num_points_path_well-1][2]+dzn;        
        for(int i =0;i<num_points_path_well;i++)
        {
            for(int j=0;j<3;j++)ArrayPointsWell_tmp[i+1][j]=ArrayPointsWell[i][j];
        }
        //ok now we can go with estimations....
        ArrayPointsEstimated=new Double[n_steps_int][4];
        cumulative_distance_segments=new Double[num_points_path_well_tmp-1];
        cumulative_distance_estimated=new Double[n_steps_int];
        double d=0.0;
        double total_dist=0.0;
        
        for(int i=0;i<num_points_path_well_tmp-1;i++)
        {
            double x1=ArrayPointsWell_tmp[i][0];
            double y1=ArrayPointsWell_tmp[i][1];
            double z1=ArrayPointsWell_tmp[i][2];
            double x2=ArrayPointsWell_tmp[i+1][0];
            double y2=ArrayPointsWell_tmp[i+1][1];
            double z2=ArrayPointsWell_tmp[i+1][2];
            d=dist(x1,y1,z1,x2,y2,z2);
            total_dist+=d;
            cumulative_distance_segments[i]=total_dist;
        }
        
        double cum_dist=0;
        for(int i=0;i<n_steps_int;i++)
        {
            //now we don't know which point belong to our step, so we must find it.
            double step=cum_dist+well_blocks_length[i];
            cum_dist=step;
            double step1=step+cumulative_distance_segments[0];
            int p0_tmp_index=-1;
            for(int j=0;j<num_points_path_well_tmp-1;j++)
            {
                if(step1<=cumulative_distance_segments[j+1]&&step1>cumulative_distance_segments[j])
                {
                    p0_tmp_index=j;
                    break;
                }
                
            }
            if(p0_tmp_index<0)
            {
                //houston, we get a problem
                int errore=0;
            }
            double t;
            if(p0_tmp_index==0)
            {
                t=step1;
            }else
            {
                t=step1-cumulative_distance_segments[p0_tmp_index-1];
            }
            double x0,y0,z0,x1,y1,z1,x2,y2,z2,x3,y3,z3;
            x0 = ArrayPointsWell_tmp[p0_tmp_index][0];
            y0 = ArrayPointsWell_tmp[p0_tmp_index][1];
            z0 = ArrayPointsWell_tmp[p0_tmp_index][2];
            x1 = ArrayPointsWell_tmp[p0_tmp_index+1][0];
            y1 = ArrayPointsWell_tmp[p0_tmp_index+1][1];
            z1 = ArrayPointsWell_tmp[p0_tmp_index+1][2];
            x2 = ArrayPointsWell_tmp[p0_tmp_index+2][0];
            y2 = ArrayPointsWell_tmp[p0_tmp_index+2][1];
            z2 = ArrayPointsWell_tmp[p0_tmp_index+2][2];
            x3 = ArrayPointsWell_tmp[p0_tmp_index+3][0];
            y3 = ArrayPointsWell_tmp[p0_tmp_index+3][1];
            z3 = ArrayPointsWell_tmp[p0_tmp_index+3][2];
            double t0 = 0;
            double t1 = Math.pow(dist(x0,y0,z0,x1,y1,z1), alpha) + t0;
            double t2 = Math.pow(dist( x1, y1, z1, x2, y2, z2), alpha) + t1;
            double t3 = Math.pow(dist(x2,y2,z2,x3,y3,z3), alpha) + t2;
           
            double A1x = ((t1 - t) * x0 + (t - t0) * x1) / (t1 - t0);
            double A1y = ((t1 - t) * y0 + (t - t0) * y1) / (t1 - t0);
            double A1z = ((t1 - t) * z0 + (t - t0) * z1) / (t1 - t0);
            
            double A2x = ((t2 - t) * x1 + (t - t1) * x2) / (t2 - t1);
            double A2y = ((t2 - t) * y1 + (t - t1) * y2) / (t2 - t1);
            double A2z = ((t2 - t) * z1 + (t - t1) * z2) / (t2 - t1);
            
            double A3x = ((t3 - t) * x2 + (t - t2) * x3) / (t3 - t2);
            double A3y = ((t3 - t) * y2 + (t - t2) * y3) / (t3 - t2);
            double A3z = ((t3 - t) * z2 + (t - t2) * z3) / (t3 - t2);
            
            double B1x = ((t2 - t) * A1x + (t - t0) * A2x) / (t2 - t0);
            double B1y = ((t2 - t) * A1y + (t - t0) * A2y) / (t2 - t0);
            double B1z = ((t2 - t) * A1z + (t - t0) * A2z) / (t2 - t0);
            
            double B2x = ((t3 - t) * A2x + (t - t1) * A3x) / (t3 - t1);
            double B2y = ((t3 - t) * A2y + (t - t1) * A3y) / (t3 - t1);
            double B2z = ((t3 - t) * A2z + (t - t1) * A3z) / (t3 - t1);
            
            double cx = ((t2 - t) * B1x + (t - t1) * B2x) / (t2 - t1);
            double cy = ((t2 - t) * B1y + (t - t1) * B2y) / (t2 - t1);
            double cz = ((t2 - t) * B1z + (t - t1) * B2z) / (t2 - t1);
            ArrayPointsEstimated[i][0]=cx;
            ArrayPointsEstimated[i][1]=cy;
            ArrayPointsEstimated[i][2]=cz;
            ArrayPointsEstimated[i][3]=(double)101;
            if(i==0)
            {
                cumulative_distance_estimated[0]=0.0;
            }else
            {
                cumulative_distance_estimated[i]=cumulative_distance_estimated[i-1]+dist(cx,cy,cz,ArrayPointsEstimated[i-1][0],ArrayPointsEstimated[i-1][1],ArrayPointsEstimated[i-1][2]);
            }
            double a1xd=1.0/(t1-t0)*(x1-x0);
            double a1yd=1.0/(t1-t0)*(y1-y0);
            double a1zd=1.0/(t1-t0)*(z1-z0);
            
            double a2xd=1.0/(t2-t1)*(x2-x1);
            double a2yd=1.0/(t2-t1)*(y2-y1);
            double a2zd=1.0/(t2-t1)*(z2-z1);
            
            double a3xd=1.0/(t3-t2)*(x3-x2);
            double a3yd=1.0/(t3-t2)*(y3-y2);
            double a3zd=1.0/(t3-t2)*(z3-z2);
            
            double B1dx=1.0/(t2-t0)*(A2x-A1x)+(t2-t)/(t2-t0)*a1xd+(t-t0)/(t2-t0)*a2xd;
            double B1dy=1.0/(t2-t0)*(A2y-A1y)+(t2-t)/(t2-t0)*a1yd+(t-t0)/(t2-t0)*a2yd;
            double B1dz=1.0/(t2-t0)*(A2z-A1z)+(t2-t)/(t2-t0)*a1zd+(t-t0)/(t2-t0)*a2zd;
            
            double B2dx=1.0/(t3-t1)*(A3x-A2x)+(t3-t)/(t3-t1)*a2xd+(t-t1)/(t3-t1)*a3xd;
            double B2dy=1.0/(t3-t1)*(A3y-A2y)+(t3-t)/(t3-t1)*a2yd+(t-t1)/(t3-t1)*a3yd;
            double B2dz=1.0/(t3-t1)*(A3z-A2z)+(t3-t)/(t3-t1)*a2zd+(t-t1)/(t3-t1)*a3zd;
            
            double c1xd=1.0/(t2-t1)*(B2x-B1x)+(t2-t)/(t2-t1)*B1dx+(t-t1)/(t2-t1)*B2dx;
            double c1yd=1.0/(t2-t1)*(B2y-B1y)+(t2-t)/(t2-t1)*B1dy+(t-t1)/(t2-t1)*B2dy;
            double c1zd=1.0/(t2-t1)*(B2z-B1z)+(t2-t)/(t2-t1)*B1dz+(t-t1)/(t2-t1)*B2dz;
            
            double norm=dist(0.0,0.0,0.0,c1xd,c1yd,c1zd);
            Derivate[i][0]=c1xd/norm;
            Derivate[i][1]=c1yd/norm;
            Derivate[i][2]=c1zd/norm;
            
        }
        DefaultTableModel model = new DefaultTableModel(new String[] { "X", "Y", "Z",},0);
        jTable2.setModel(model);
        
        for(int i=0;i<n_steps_int;i++)
        {
            double x=ArrayPointsEstimated[i][0];
            double y=ArrayPointsEstimated[i][1];
            double z=ArrayPointsEstimated[i][2];
            model.addRow(new Object[]{ x, y, z, 101 });

        }
       jButton8.setEnabled(true);
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jTabbedPane1ComponentShown(java.awt.event.ComponentEvent evt) {//GEN-FIRST:event_jTabbedPane1ComponentShown
        // TODO add your handling code here:
        int pippo=0;
    }//GEN-LAST:event_jTabbedPane1ComponentShown

    private void jTabbedPane1MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jTabbedPane1MouseClicked
        jTextField12.setText(Float.toString(tmp.xmin));
        jTextField13.setText(Float.toString(tmp.xmax));
        jTextField14.setText(Float.toString(tmp.ymin));
        jTextField15.setText(Float.toString(tmp.ymax));
        jTextField16.setText(Float.toString(tmp.zmin));
        jTextField17.setText(Float.toString(tmp.zmax));

    }//GEN-LAST:event_jTabbedPane1MouseClicked
    private void update_total_points()
    {
        nx=Integer.parseInt(jTextField6.getText());
        ny=Integer.parseInt(jTextField7.getText());
        nz=Integer.parseInt(jTextField8.getText());
        totalpoints=nx*ny*nz;
        String sizes="";
        try
        {
            double lx=Double.parseDouble(jTextField13.getText())-Double.parseDouble(jTextField12.getText());
            double ly=Double.parseDouble(jTextField15.getText())-Double.parseDouble(jTextField14.getText());
            double lz=Double.parseDouble(jTextField17.getText())-Double.parseDouble(jTextField16.getText());
            sizes=String.format(java.util.Locale.US,"   (dx=%.4g, dy=%.4g, dz=%.4g)",lx/nx,ly/ny,lz/nz);
        }
        catch(NumberFormatException e)
        {
            // bounds not valid yet: the block sizes are not shown
        }
        jLabel29.setText("Total points: "+Integer.toString(totalpoints)+sizes);
    }

    /**
     * Number of blocks along x, y and z so that the blocks are (nearly) cubic and their total number is
     * close to the requested one. A direction that is shorter than 1.5 block edges gets one block only,
     * and the edge is computed again for the other directions.
     */
    static int[] cubicDivisions(double lx,double ly,double lz,long total)
    {
        double[] l={Math.abs(lx),Math.abs(ly),Math.abs(lz)};
        int[] n={1,1,1};
        if(total<1)total=1;
        boolean[] one=new boolean[3];
        double h=1.0;
        for(int iter=0;iter<4;iter++)
        {
            double vol=1.0;
            int free=0;
            for(int d=0;d<3;d++)
            {
                if(!one[d]){vol*=l[d];free++;}
            }
            if(free==0||vol<=0.0)break;
            h=Math.pow(vol/(double)total,1.0/free);
            boolean changed=false;
            for(int d=0;d<3;d++)
            {
                if(!one[d]&&l[d]<1.5*h){one[d]=true;changed=true;}//rounds to one block
            }
            if(!changed)break;
        }
        for(int d=0;d<3;d++)
        {
            n[d]=one[d]?1:Math.max(1,(int)Math.round(l[d]/h));
        }
        return n;
    }

    /** Sets nx, ny, nz for cubic blocks, from the bounds and from the total number of blocks written in the text field. */
    private void suggestCubicBlocks()
    {
        try
        {
            double lx=Double.parseDouble(jTextField13.getText())-Double.parseDouble(jTextField12.getText());
            double ly=Double.parseDouble(jTextField15.getText())-Double.parseDouble(jTextField14.getText());
            double lz=Double.parseDouble(jTextField17.getText())-Double.parseDouble(jTextField16.getText());
            long total=Long.parseLong(tfTotalBlocks.getText().trim());
            int[] n=cubicDivisions(lx,ly,lz,total);
            jTextField6.setText(Integer.toString(n[0]));
            jTextField7.setText(Integer.toString(n[1]));
            jTextField8.setText(Integer.toString(n[2]));
            update_total_points();
        }
        catch(NumberFormatException e)
        {
            javax.swing.JOptionPane.showMessageDialog(this,"Please check the bounds and the total number of blocks: they must be numbers.");
        }
    }

    /**
     * Section of the well with the rings of points that Generate Points makes around it: the well (centre), the radius of the
     * first ring (the Diameter of the selected row of the table, or of the first one) and the rings up to R2, with the
     * spacing chosen in the window.
     */
    private final class RingPreview extends javax.swing.JPanel
    {
        RingPreview()
        {
            setPreferredSize(new java.awt.Dimension(300,260));
            setMinimumSize(new java.awt.Dimension(300,260));
            setMaximumSize(new java.awt.Dimension(300,260));
            setBackground(java.awt.Color.WHITE);
            setBorder(javax.swing.BorderFactory.createLineBorder(java.awt.Color.GRAY));
        }

        @Override
        protected void paintComponent(java.awt.Graphics g0)
        {
            super.paintComponent(g0);
            java.awt.Graphics2D g=(java.awt.Graphics2D)g0.create();
            g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING,java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
            int w=getWidth(),h=getHeight();
            double r1,r2,f;
            int nRad,nSec;
            try
            {
                DefaultTableModel model=(DefaultTableModel)jTable3.getModel();
                int row=jTable3.getSelectedRow();
                if(row<0)row=0;
                r1=Double.parseDouble(String.valueOf(model.getValueAt(row,1)));
                r2=Double.parseDouble(jTextField11.getText().trim());
                nRad=Integer.parseInt(jTextField10.getText().trim());
                nSec=Integer.parseInt(jTextField5.getText().trim());
                f=Double.parseDouble(tfRadialFactor.getText().trim());
            }
            catch(Exception e)
            {
                g.setColor(java.awt.Color.GRAY);
                g.drawString("Check the values: they must be numbers",10,20);
                g.dispose();
                return;
            }
            if(r1<=0.0||r2<=r1||nRad<1||nSec<1)
            {
                g.setColor(java.awt.Color.GRAY);
                g.drawString("Need 0 < first radius < R2, and at least one point",10,20);
                g.dispose();
                return;
            }
            int mode=cbRadialSpacing.getSelectedIndex();
            if((mode==1||mode==2)&&f<=0.0)
            {
                g.setColor(java.awt.Color.GRAY);
                g.drawString("The factor must be positive",10,20);
                g.dispose();
                return;
            }
            boolean log=cbPreviewLog.isSelected();
            int cx=w/2,cy=(h-18)/2;
            double half=Math.min(w/2.0,(h-18)/2.0)-8.0;
            double rOut=r2*1.05;
            double lo=Math.log10(r1*0.4),hi=Math.log10(rOut);
            double[] rad=new double[nRad];
            for(int k=0;k<nRad;k++)
            {
                rad[k]=radiusAt(r1,r2,k,nRad,mode,f);
            }
            g.setColor(new java.awt.Color(235,235,235));
            g.drawLine(cx-(int)half,cy,cx+(int)half,cy);
            g.drawLine(cx,cy-(int)half,cx,cy+(int)half);
            g.setColor(java.awt.Color.LIGHT_GRAY);
            for(int k=0;k<nRad;k++)
            {
                double px=pix(rad[k],log,half,rOut,lo,hi);
                g.draw(new java.awt.geom.Ellipse2D.Double(cx-px,cy-px,2*px,2*px));
            }
            g.setColor(new java.awt.Color(30,80,200));
            for(int k=0;k<nRad;k++)
            {
                double px=pix(rad[k],log,half,rOut,lo,hi);
                for(int j=0;j<nSec;j++)
                {
                    double ang=(double)j/(double)nSec*Math.PI*2.0;
                    double x=cx+px*Math.cos(ang),y=cy-px*Math.sin(ang);
                    g.fill(new java.awt.geom.Ellipse2D.Double(x-1.8,y-1.8,3.6,3.6));
                }
            }
            //R2: end of the rings
            g.setColor(new java.awt.Color(200,120,0));
            g.setStroke(new java.awt.BasicStroke(1.0f,java.awt.BasicStroke.CAP_BUTT,java.awt.BasicStroke.JOIN_MITER,10.0f,new float[]{4.0f,4.0f},0.0f));
            double pr2=pix(r2,log,half,rOut,lo,hi);
            g.draw(new java.awt.geom.Ellipse2D.Double(cx-pr2,cy-pr2,2*pr2,2*pr2));
            g.setStroke(new java.awt.BasicStroke(1.0f));
            //the well
            g.setColor(java.awt.Color.RED);
            g.fill(new java.awt.geom.Ellipse2D.Double(cx-3,cy-3,6,6));
            g.setColor(java.awt.Color.BLACK);
            String txt=String.format(java.util.Locale.US,"r: %.3g ... %.3g (R2 %.3g), %d rings x %d points",rad[0],rad[nRad-1],r2,nRad,nSec);
            g.setFont(g.getFont().deriveFont(10.5f));
            g.drawString(txt,6,h-6);
            g.dispose();
        }

        private double pix(double r,boolean log,double half,double rOut,double lo,double hi)
        {
            if(log)
            {
                return Math.max(2.0,(Math.log10(Math.max(r,1.0e-12))-lo)/(hi-lo)*half);
            }
            return r/rOut*half;
        }
    }

    /** Radius of the k-th point (k = 0 ... n-1) of a ring series from r1 to r2 (r2 is the end of the series, not a point). */
    static double radiusAt(double r1,double r2,int k,int n,int mode,double f)
    {
        double t=(double)k/(double)n;
        if(n>1&&k>0)
        {
            if(mode==1)
            {
                //arithmetic: steps from 1 to f, linear
                double sum=0.0,part=0.0;
                for(int j=0;j<n;j++)
                {
                    double step=1.0+(f-1.0)*(double)j/(double)(n-1);
                    sum+=step;
                    if(j<k)part+=step;
                }
                t=part/sum;
            }
            else if(mode==2)
            {
                //geometric: every step is f times the previous one
                double sum=0.0,part=0.0;
                for(int j=0;j<n;j++)
                {
                    double step=Math.pow(f,j);
                    sum+=step;
                    if(j<k)part+=step;
                }
                t=part/sum;
            }
            else if(mode==3&&r1>0.0&&r2>r1)
            {
                return r1*Math.pow(r2/r1,(double)k/(double)n);
            }
        }
        return r1+t*(r2-r1);
    }

    /**
     * Checks that the points are inside the domain of the model. If some are outside, the user is asked whether the domain
     * can be enlarged, and in that case it is (the bounds of the Step 4 are updated too). Returns false if some points stay outside.
     */
    private boolean ensureInsideDomain(Double[][] pts,int n,String what)
    {
        if(pts==null||n<=0)
        {
            return true;
        }
        double[] mn={Double.MAX_VALUE,Double.MAX_VALUE,Double.MAX_VALUE};
        double[] mx={-Double.MAX_VALUE,-Double.MAX_VALUE,-Double.MAX_VALUE};
        for(int i=0;i<n;i++)
        {
            for(int k=0;k<3;k++)
            {
                mn[k]=Math.min(mn[k],pts[i][k]);
                mx[k]=Math.max(mx[k],pts[i][k]);
            }
        }
        double[] lo={tmp.xmin,tmp.ymin,tmp.zmin};
        double[] hi={tmp.xmax,tmp.ymax,tmp.zmax};
        String[] ax={"x","y","z"};
        StringBuilder sb=new StringBuilder();
        for(int k=0;k<3;k++)
        {
            if(mn[k]<lo[k])
            {
                sb.append("  ").append(ax[k]).append(" min: points down to ").append(String.format(java.util.Locale.US,"%.2f",mn[k])).append(" (domain ").append(String.format(java.util.Locale.US,"%.2f",lo[k])).append(")\n");
            }
            if(mx[k]>hi[k])
            {
                sb.append("  ").append(ax[k]).append(" max: points up to ").append(String.format(java.util.Locale.US,"%.2f",mx[k])).append(" (domain ").append(String.format(java.util.Locale.US,"%.2f",hi[k])).append(")\n");
            }
        }
        if(sb.length()==0)
        {
            return true;
        }
        int ans=javax.swing.JOptionPane.showConfirmDialog(this,"Some of the "+what+" are outside the domain:\n"+sb
            +"\nDo you want to enlarge the domain so that they are inside?","Domain",javax.swing.JOptionPane.YES_NO_OPTION,javax.swing.JOptionPane.WARNING_MESSAGE);
        if(ans!=javax.swing.JOptionPane.YES_OPTION)
        {
            return false;
        }
        final double margin=1.0;
        tmp.xmin=(float)Math.min(tmp.xmin,mn[0]-margin);
        tmp.ymin=(float)Math.min(tmp.ymin,mn[1]-margin);
        tmp.zmin=(float)Math.min(tmp.zmin,mn[2]-margin);
        tmp.xmax=(float)Math.max(tmp.xmax,mx[0]+margin);
        tmp.ymax=(float)Math.max(tmp.ymax,mx[1]+margin);
        tmp.zmax=(float)Math.max(tmp.zmax,mx[2]+margin);
        tmp.recompute_bounds();
        jTextField12.setText(Float.toString(tmp.xmin));
        jTextField13.setText(Float.toString(tmp.xmax));
        jTextField14.setText(Float.toString(tmp.ymin));
        jTextField15.setText(Float.toString(tmp.ymax));
        jTextField16.setText(Float.toString(tmp.zmin));
        jTextField17.setText(Float.toString(tmp.zmax));
        update_total_points();
        return true;
    }

    // ------------------------------------------------------------------ lateral check and auto-adjust

    /** Largest ratio (sideways offset of the next well point)/(radius of the first ring) accepted. */
    private static final double LATERAL_LIMIT=0.5;
    private javax.swing.JButton btnAutoAdjust=new javax.swing.JButton("Auto-adjust well points and rings");

    /** Radius of the first ring at a given distance along the well, with the same rule as the ring generation. */
    private static double ringRadiusFor(double distance,double[][] radius)
    {
        int n=radius.length;
        if(distance<=radius[0][0]) return radius[0][1];
        if(distance>radius[n-1][0]) return radius[n-1][1];
        for(int ir=0;ir<n-1;ir++)
        {
            if(distance<=radius[ir+1][0]&&distance>radius[ir][0]) return radius[ir+1][1];
        }
        return radius[n-1][1];
    }

    /** Reads MeasDepth and Diameter of the Step 3 table; null if it is empty or not valid. */
    private double[][] readRingTable()
    {
        try
        {
            DefaultTableModel m=(DefaultTableModel)jTable3.getModel();
            if(m.getRowCount()==0) return null;
            double[][] r=new double[m.getRowCount()][2];
            for(int i=0;i<r.length;i++)
            {
                r[i][0]=Double.parseDouble(m.getValueAt(i,0).toString().trim());
                r[i][1]=Double.parseDouble(m.getValueAt(i,1).toString().trim());
            }
            return r;
        }
        catch(RuntimeException e)
        {
            return null;
        }
    }

    /** Result of {@link #lateralCheck()}: ratio per pair of consecutive well points. */
    private static class LateralResult
    {
        double[] ratio=new double[0];
        double worst=0.0;
        int worstPair=-1;
        int bad=0;
        double worstOffset=0.0;
    }

    /**
     * For every pair of consecutive well points, the sideways distance of one point from the axis (the line through the
     * other point along its tangent) divided by the radius of the first ring. When it is larger than about one half,
     * the two well cells (rocktype 101) do not touch in the Voronoi grid and the well is interrupted.
     */
    private LateralResult lateralCheck()
    {
        LateralResult res=new LateralResult();
        double[][] radius=readRingTable();
        if(radius==null||ArrayPointsEstimated==null||Derivate==null||cumulative_distance_estimated==null||n_steps_int<2) return res;
        int n=Math.min(n_steps_int,Math.min(Derivate.length,cumulative_distance_estimated.length));
        res.ratio=new double[n-1];
        for(int i=0;i<n-1;i++)
        {
            double off=Math.max(sideways(i,i+1),sideways(i+1,i));
            double r1=Math.min(ringRadiusFor(cumulative_distance_estimated[i],radius),ringRadiusFor(cumulative_distance_estimated[i+1],radius));
            double ratio=r1>0.0?off/r1:0.0;
            res.ratio[i]=ratio;
            if(ratio>LATERAL_LIMIT) res.bad++;
            if(ratio>res.worst)
            {
                res.worst=ratio;
                res.worstPair=i;
                res.worstOffset=off;
            }
        }
        return res;
    }

    /** Distance of well point o from the line through well point k along its tangent. */
    private double sideways(int k,int o)
    {
        double vx=ArrayPointsEstimated[o][0]-ArrayPointsEstimated[k][0];
        double vy=ArrayPointsEstimated[o][1]-ArrayPointsEstimated[k][1];
        double vz=ArrayPointsEstimated[o][2]-ArrayPointsEstimated[k][2];
        double tx=Derivate[k][0],ty=Derivate[k][1],tz=Derivate[k][2];
        double cx=vy*tz-vz*ty;
        double cy=vz*tx-vx*tz;
        double cz=vx*ty-vy*tx;
        return Math.sqrt(cx*cx+cy*cy+cz*cz);
    }

    private String lateralText(LateralResult r)
    {
        if(r.ratio.length==0) return "not available";
        return r.bad+" of "+r.ratio.length+" pairs of consecutive well points are too far apart sideways"
            +(r.worstPair>=0?String.format(java.util.Locale.US," (worst: points %d-%d, offset %.3g m = %.2f x the first ring radius; limit %.2f)",
                r.worstPair+1,r.worstPair+2,r.worstOffset,r.worst,LATERAL_LIMIT):"");
    }

    /** Writes the Step 2 table (strings, as the table needs them) from chunks of the well. */
    private void fillWellTable(int[] nb,double chunk)
    {
        DefaultTableModel m=(DefaultTableModel)jTable4.getModel();
        m.setRowCount(0);
        int i=0;
        while(i<nb.length)
        {
            int j=i;
            int sum=0;
            while(j<nb.length&&nb[j]==nb[i])
            {
                sum+=nb[j];
                j++;
            }
            double from=i*chunk;
            double to=j*chunk;
            m.addRow(new Object[]{
                String.format(java.util.Locale.US,"%.6f",from),
                String.format(java.util.Locale.US,"%.6f",to),
                String.format(java.util.Locale.US,"%.6f",to-from),
                Integer.toString(sum),
                String.format(java.util.Locale.US,"%.8f",(to-from)/sum)});
            i=j;
        }
    }

    /**
     * Chooses the number of well blocks of the Step 2 table so that consecutive well points are close enough sideways
     * (see lateralCheck), with smooth changes of the block size, and sets the ring parameters of Step 3 to match.
     * Returns a text that describes what was done, or null if it could not be done.
     */
    private String autoAdjust()
    {
        if(ArrayPointsWell==null||num_points_path_well<2)
        {
            javax.swing.JOptionPane.showMessageDialog(this,"Read the well path first (Step 1).");
            return null;
        }
        double[][] radius=readRingTable();
        if(radius==null)
        {
            javax.swing.JOptionPane.showMessageDialog(this,"The table of Step 3 (MeasDepth, Diameter, Rocktype) is empty or has values that are not numbers.");
            return null;
        }
        double total;
        try
        {
            total=Double.parseDouble(jLabel18.getText())*0.99999;
        }
        catch(NumberFormatException e)
        {
            javax.swing.JOptionPane.showMessageDialog(this,"The length of the well is not known: press the button of Step 1 that reads the points.");
            return null;
        }
        double rmin=Double.MAX_VALUE,rmax=0.0;
        for(int i=0;i<radius.length;i++)
        {
            rmin=Math.min(rmin,radius[i][1]);
            rmax=Math.max(rmax,radius[i][1]);
        }
        //largest block of the well: about one half of the edge of the cells of the structured grid, else 50 m
        double cap=50.0;
        try
        {
            double lx=Double.parseDouble(jTextField13.getText())-Double.parseDouble(jTextField12.getText());
            double ly=Double.parseDouble(jTextField15.getText())-Double.parseDouble(jTextField14.getText());
            double lz=Double.parseDouble(jTextField17.getText())-Double.parseDouble(jTextField16.getText());
            double h0=Math.cbrt(lx/nx*ly/ny*lz/nz);
            if(h0>0.0&&!Double.isNaN(h0)) cap=0.5*h0;
        }
        catch(RuntimeException e)
        {
            cap=50.0;
        }
        final int MAXPOINTS=2000;
        final int NCH=40;
        double chunk=total/NCH;
        int[] nb=new int[NCH];
        for(int k=0;k<NCH;k++) nb[k]=Math.max(1,(int)Math.ceil(chunk/cap));
        LateralResult res=null;
        int iter;
        for(iter=0;iter<14;iter++)
        {
            fillWellTable(nb,chunk);
            jButton14ActionPerformed(null);
            res=lateralCheck();
            if(res.bad==0) break;
            int[] mark=new int[NCH];
            int idx=0;
            int[] chunkOf=new int[n_steps_int];
            for(int k=0;k<NCH;k++)
            {
                for(int b=0;b<nb[k]&&idx<n_steps_int;b++) chunkOf[idx++]=k;
            }
            for(int i=0;i<res.ratio.length;i++)
            {
                if(res.ratio[i]>LATERAL_LIMIT)
                {
                    mark[chunkOf[i]]=1;
                    mark[chunkOf[i+1]]=1;
                }
            }
            long newTotal=0;
            for(int k=0;k<NCH;k++)
            {
                if(mark[k]==1) nb[k]=nb[k]*2;
                newTotal+=nb[k];
            }
            if(newTotal>MAXPOINTS) break;
            //the block size changes at most by a factor 2 between neighbours
            boolean changed=true;
            for(int pass=0;pass<NCH&&changed;pass++)
            {
                changed=false;
                for(int k=0;k<NCH;k++)
                {
                    if(k>0&&nb[k]*2<nb[k-1]){ nb[k]=(nb[k-1]+1)/2; changed=true; }
                    if(k<NCH-1&&nb[k]*2<nb[k+1]){ nb[k]=(nb[k+1]+1)/2; changed=true; }
                }
            }
        }
        fillWellTable(nb,chunk);
        jButton14ActionPerformed(null);
        res=lateralCheck();
        //Step 3: points around the well and along the radius, logarithmic radial spacing with a ratio of about 1.6
        double r2;
        try
        {
            r2=Double.parseDouble(jTextField11.getText());
        }
        catch(NumberFormatException e)
        {
            r2=0.0;
        }
        if(r2<4.0*rmax) r2=4.0*rmax;
        int nRad=(int)Math.round(Math.log(r2/rmin)/Math.log(2.0));
        nRad=Math.max(3,Math.min(10,nRad));
        int nSec=8;//points around the well (6 would give fewer fixed points)
        tfFixedRadius.setText("2.0");//growth of the fixed shells of Step 4: a larger value gives far fewer fixed points
        jTextField5.setText(Integer.toString(nSec));
        jTextField10.setText(Integer.toString(nRad));
        jTextField11.setText(String.format(java.util.Locale.US,"%.4g",r2));
        cbRadialSpacing.setSelectedIndex(3);
        String text="Auto-adjust:\n  well blocks: "+n_steps_int+" points, largest block "+String.format(java.util.Locale.US,"%.3g",cap)
            +" m (half of the grid cell edge, or 50 m), "+jTable4.getRowCount()+" rows in the table of Step 2\n  lateral check: "+lateralText(res)
            +"\n  rings: "+nSec+" points around the well, "+nRad+" along the radius (ratio 2 between rings), R2 = "+jTextField11.getText()+" m, logarithmic spacing; fixed shells growth of Step 4 set to 2.0\n  fixed points of the rings: "
            +(n_steps_int*nSec*nRad)+"\n";
        if(res.bad>0)
        {
            text+="  WARNING: some pairs are still too far apart (limit of "+MAXPOINTS+" well points reached). Increase the 'Diameter' of the rings in the table of Step 3, or accept a longer limit.\n";
        }
        if(n_steps_int>MAXPOINTS)
        {
            text+="  WARNING: more than "+MAXPOINTS+" well points: the grid may be very heavy.\n";
        }
        return text;
    }

    /** The well points and the rings made again with the new parameters (the old sets are replaced). */
    private void autoAdjustAndRedo()
    {
        String text=autoAdjust();
        if(text==null) return;
        Tough2Viewer.toLogFile("[Well Path generator] "+text);
        jButton8ActionPerformed(null);
        javax.swing.JOptionPane.showMessageDialog(this,text+"\nThe well points have been added to the scene again with the new values.\nNow press 'Generate Points' (Step 3) to make the rings again.");
    }

    // ------------------------------------------------------------------ recipe of the grid (written in the log file)

    private static String tableText(javax.swing.JTable t)
    {
        StringBuilder sb=new StringBuilder();
        DefaultTableModel m=(DefaultTableModel)t.getModel();
        sb.append("    columns: ");
        for(int c=0;c<m.getColumnCount();c++)
        {
            sb.append(m.getColumnName(c)).append(c<m.getColumnCount()-1?" | ":"\n");
        }
        for(int r=0;r<m.getRowCount();r++)
        {
            sb.append("    row ").append(r+1).append(": ");
            for(int c=0;c<m.getColumnCount();c++)
            {
                sb.append(m.getValueAt(r,c)).append(c<m.getColumnCount()-1?" | ":"\n");
            }
        }
        return sb.toString();
    }

    /** Parameters of the well (Steps 1 and 2) as they are when the well points are added to the scene. */
    private String recipeWell(String name)
    {
        StringBuilder sb=new StringBuilder();
        sb.append("Well points '").append(name).append("' (Steps 1-2):\n");
        sb.append("  points file: ").append(FilePathString).append("  (").append(num_points_path_well).append(" points, length ").append(jLabel18.getText()).append(" m)\n");
        sb.append("  uniform steps field (Step 2): ").append(jTextField2.getText()).append("\n");
        sb.append("  well blocks table (Step 2, used by 'Compute well points'):\n").append(tableText(jTable4));
        sb.append("  well points made: ").append(n_steps_int).append(", rocktype 101\n");
        if(ArrayPointsEstimated!=null&&n_steps_int>1)
        {
            double max=0.0;
            for(int i=1;i<n_steps_int;i++)
            {
                max=Math.max(max,dist(ArrayPointsEstimated[i][0],ArrayPointsEstimated[i][1],ArrayPointsEstimated[i][2],
                    ArrayPointsEstimated[i-1][0],ArrayPointsEstimated[i-1][1],ArrayPointsEstimated[i-1][2]));
            }
            sb.append("  largest distance between consecutive well points: ").append(String.format(java.util.Locale.US,"%.3f",max)).append(" m\n");
        }
        return sb.toString();
    }

    private String recipeRings(String name)
    {
        StringBuilder sb=new StringBuilder();
        sb.append("Rings '").append(name).append("' (Step 3):\n");
        sb.append("  control points table (MeasDepth | Diameter, used as the radius of the first ring | Rocktype):\n").append(tableText(jTable3));
        sb.append("  points around the well: ").append(jTextField5.getText()).append(", points along the radius: ").append(jTextField10.getText())
          .append(", R2: ").append(jTextField11.getText()).append("\n");
        sb.append("  radial spacing: ").append(cbRadialSpacing.getSelectedItem()).append(", factor: ").append(tfRadialFactor.getText()).append("\n");
        sb.append("  points made: ").append(num_point_wells).append("\n");
        return sb.toString();
    }

    private String recipeGrid(String name,int nFree,int nShells,boolean cvt,int lloydIter,double growth,double shellRadius)
    {
        StringBuilder sb=new StringBuilder();
        sb.append("Structured grid '").append(name).append("' (Step 4):\n");
        sb.append("  bounds: x ").append(jTextField12.getText()).append(" ... ").append(jTextField13.getText())
          .append(", y ").append(jTextField14.getText()).append(" ... ").append(jTextField15.getText())
          .append(", z ").append(jTextField16.getText()).append(" ... ").append(jTextField17.getText()).append("\n");
        sb.append("  nx, ny, nz: ").append(jTextField6.getText()).append(", ").append(jTextField7.getText()).append(", ").append(jTextField8.getText())
          .append("  (total number of blocks field: ").append(tfTotalBlocks.getText()).append(")\n");
        sb.append("  d min from well points: ").append(jTextField9.getText()).append(", rocktype of the grid points: ").append(jTextField18.getText()).append("\n");
        sb.append("  free grid points made: ").append(nFree).append("\n");
        sb.append("  CVT (Lloyd): ").append(cvt?"yes":"no");
        if(cvt)
        {
            sb.append(", Lloyd iterations ").append(lloydIter).append(", fixed shells growth ").append(growth)
              .append(", radius of the last shell ").append(shellRadius).append(" m, fixed shell points ").append(nShells);
        }
        sb.append("\n");
        return sb.toString();
    }

    /** Adds the 'Remove row' button beside 'Add row' in the table of the control points (Step 3). */
    private void customizeStep3()
    {
        final javax.swing.JButton remove=new javax.swing.JButton("Remove row");
        remove.setToolTipText("Removes the selected rows (the last row if none is selected)");
        remove.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                if(jTable3.isEditing())
                {
                    jTable3.getCellEditor().stopCellEditing();
                }
                DefaultTableModel model=(DefaultTableModel)jTable3.getModel();
                int[] rows=jTable3.getSelectedRows();
                if(rows.length==0)
                {
                    if(model.getRowCount()>0)
                    {
                        model.removeRow(model.getRowCount()-1);
                    }
                    return;
                }
                for(int i=rows.length-1;i>=0;i--)
                {
                    model.removeRow(jTable3.convertRowIndexToModel(rows[i]));
                }
            }
        });
        javax.swing.JPanel rowButtons=new javax.swing.JPanel(new java.awt.GridLayout(1,2,6,0));
        rowButtons.setOpaque(false);
        cbRadialSpacing.setToolTipText("Spacing of the points along the radius: uniform; arithmetic (the steps grow linearly, the last is 'factor' times the first); "
            +"geometric (every step is 'factor' times the previous one); logarithmic (the radii are equally spaced in log scale)");
        tfRadialFactor.setToolTipText("Arithmetic: last step / first step. Geometric: step / previous step. Not used for uniform and logarithmic spacing");
        javax.swing.JPanel rowSpacing=new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT,4,2));
        rowSpacing.setOpaque(false);
        rowSpacing.add(new javax.swing.JLabel("Radial spacing"));
        rowSpacing.add(cbRadialSpacing);
        rowSpacing.add(new javax.swing.JLabel("factor"));
        rowSpacing.add(tfRadialFactor);
        javax.swing.JPanel buttons=new javax.swing.JPanel();
        buttons.setLayout(new javax.swing.BoxLayout(buttons,javax.swing.BoxLayout.Y_AXIS));
        buttons.setOpaque(false);
        rowButtons.setAlignmentX(0.0f);
        rowSpacing.setAlignmentX(0.0f);
        ((javax.swing.GroupLayout)jPanel5.getLayout()).replace(jButton12,buttons);
        rowButtons.add(jButton12);//after replace(): adding it before would take it out of the layout
        rowButtons.add(remove);
        buttons.add(rowButtons);
        buttons.add(rowSpacing);
        btnAutoAdjust.setAlignmentX(0.0f);
        btnAutoAdjust.setToolTipText("Chooses the well blocks (Step 2) and the ring parameters so that the well cells (101) stay connected");
        btnAutoAdjust.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                autoAdjustAndRedo();
            }
        });
        buttons.add(btnAutoAdjust);
        ringPreview=new RingPreview();
        ringPreview.setAlignmentX(0.0f);
        cbPreviewLog.setOpaque(false);
        cbPreviewLog.setAlignmentX(0.0f);
        cbPreviewLog.setToolTipText("Radial axis in log scale, to see the rings close to the well");
        buttons.add(cbPreviewLog);
        buttons.add(ringPreview);
        java.awt.event.ActionListener repaintPreview=new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                ringPreview.repaint();
            }
        };
        cbRadialSpacing.addActionListener(repaintPreview);
        cbPreviewLog.addActionListener(repaintPreview);
        javax.swing.event.DocumentListener dl=new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { ringPreview.repaint(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { ringPreview.repaint(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { ringPreview.repaint(); }
        };
        tfRadialFactor.getDocument().addDocumentListener(dl);
        jTextField5.getDocument().addDocumentListener(dl);
        jTextField10.getDocument().addDocumentListener(dl);
        jTextField11.getDocument().addDocumentListener(dl);
        jTable3.getModel().addTableModelListener(new javax.swing.event.TableModelListener() {
            public void tableChanged(javax.swing.event.TableModelEvent e) { ringPreview.repaint(); }
        });
        jTable3.getSelectionModel().addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) { ringPreview.repaint(); }
        });
    }

    /** Adds to the Step 4 tab the total number of blocks, the cubic blocks button and the CVT options. */
    private void customizeStep4()
    {
        btnCubic.setToolTipText("nx, ny and nz are computed so that the blocks are cubic and their number is close to the total number of blocks");
        tfTotalBlocks.setToolTipText("Wanted total number of blocks of the structured grid (before removing the points near the well)");
        tfLloydIter.setToolTipText("Maximum number of Lloyd iterations (CVT_max_iter)");
        tfFixedRadius.setToolTipText("Ratio between the radii of two consecutive fixed shells around the well (> 1). The shells continue the rings of Step 3: the spacing of their points grows with the radius");
        tfRefineRadius.setToolTipText("Radius of the last fixed shell; 'auto' = the edge of the grid cells. The free points of the Lloyd iterations stay outside it");
        cbCVT.setToolTipText("The grid is prepared for voro2mesh with CVT=1 (Lloyd): the well seeds (rocktype 101), the rings of Step 3 and the fixed shells around them are not moved; the other points are");
        cbUseInDat.setToolTipText("The seeds of an existing grid (in.dat of voro2mesh: ID X Y Z ROCKTYPE) are used instead of the structured grid; the seeds near the well are removed and the well seeds, the rings and the shells are added to it");
        tfInDat.setToolTipText("in.dat of the existing grid");
        String lastInDat=PathMemory.get(PATH_KEY_INDAT);
        if(lastInDat!=null) tfInDat.setText(lastInDat);
        cbUseInDat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateGridMode();
            }
        });
        btnInDat.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                chooseInDat();
            }
        });
        btnCubic.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                suggestCubicBlocks();
            }
        });
        javax.swing.GroupLayout l=new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(l);
        final int PS=javax.swing.GroupLayout.PREFERRED_SIZE;
        final int DS=javax.swing.GroupLayout.DEFAULT_SIZE;
        l.setHorizontalGroup(
            l.createSequentialGroup()
            .addGap(27,27,27)
            .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(l.createSequentialGroup()
                    .addComponent(jPanel7,PS,DS,PS)
                    .addGap(18,18,18)
                    .addComponent(jPanel8,PS,DS,PS))
                .addComponent(jLabel29)
                .addGroup(l.createSequentialGroup()
                    .addComponent(lblTotalBlocks)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(tfTotalBlocks,PS,100,PS)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(btnCubic))
                .addGroup(l.createSequentialGroup()
                    .addComponent(jLabel30)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jTextField9,PS,100,PS)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(jButton11))
                .addGroup(l.createSequentialGroup()
                    .addComponent(jLabel39)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jTextField18,PS,100,PS))
                .addGroup(l.createSequentialGroup()
                    .addComponent(cbUseInDat)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(tfInDat,PS,300,PS)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(btnInDat))
                .addGroup(l.createSequentialGroup()
                    .addComponent(cbCVT)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(lblLloydIter)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(tfLloydIter,PS,60,PS)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                    .addComponent(lblFixedRadius)
                    .addComponent(tfFixedRadius,PS,50,PS)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(lblFixedRadius2)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(tfRefineRadius,PS,60,PS))
                .addGroup(l.createSequentialGroup()
                    .addComponent(jCheckBox3)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jLabel41)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jTextField21,PS,80,PS)
                    .addGap(39,39,39)
                    .addComponent(jLabel43)
                    .addGap(29,29,29)
                    .addComponent(jTextField23,PS,120,PS))
                .addComponent(jButton10))
            .addGap(58,58,58)
            .addComponent(jScrollPane5,PS,336,PS)
            .addContainerGap(283,Short.MAX_VALUE)
        );
        l.setVerticalGroup(
            l.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(l.createSequentialGroup()
                .addContainerGap(DS,Short.MAX_VALUE)
                .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane5,PS,297,PS)
                    .addGroup(l.createSequentialGroup()
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING,false)
                            .addComponent(jPanel7,DS,DS,Short.MAX_VALUE)
                            .addComponent(jPanel8,DS,DS,Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel29)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblTotalBlocks)
                            .addComponent(tfTotalBlocks,PS,DS,PS)
                            .addComponent(btnCubic))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel30)
                            .addComponent(jTextField9,PS,DS,PS)
                            .addComponent(jButton11))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel39)
                            .addComponent(jTextField18,PS,DS,PS))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cbUseInDat)
                            .addComponent(tfInDat,PS,DS,PS)
                            .addComponent(btnInDat))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(cbCVT)
                            .addComponent(lblLloydIter)
                            .addComponent(tfLloydIter,PS,DS,PS)
                            .addComponent(lblFixedRadius)
                            .addComponent(tfFixedRadius,PS,DS,PS)
                            .addComponent(lblFixedRadius2)
                            .addComponent(tfRefineRadius,PS,DS,PS))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(l.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jCheckBox3)
                            .addComponent(jLabel41)
                            .addComponent(jTextField21,PS,DS,PS)
                            .addComponent(jTextField23,PS,DS,PS)
                            .addComponent(jLabel43))
                        .addGap(12,12,12)
                        .addComponent(jButton10)))
                .addContainerGap(262,Short.MAX_VALUE))
        );
        updateGridMode();
    }
    
    private boolean read_in(String fileName)
    {
        
        TotalLinePoints=new ArrayList();
        FileInputStream fis;
        BufferedInputStream bis;
        DataInputStream dis;
        String linea;
    
        try
        {
            fis= new FileInputStream(fileName);
            bis= new BufferedInputStream(fis);
            dis=new DataInputStream(bis);
            //linea=(String) dis.readLine();
            boolean end_elem=true;
            int nxyz_temp=0;
            
            while (dis.available()!=0)
            {
                //skip first line
                //linea=(String) dis.readLine();
                //
                   
                    linea=(String) dis.readLine();
                    if(linea==null || linea.contains("#"))continue;
                    linea=normalize_line(linea);
                    if(linea.isEmpty())continue;
                    TotalLinePoints.add(linea);
                   
                
            }
        }
        catch(FileNotFoundException e)
        {
            return false;
        }
        catch (IOException e)
        {
            return false;
        }
        if(!TotalLinePoints.isEmpty() && is_numeric_point((String)TotalLinePoints.get(0)))
        {
            TotalLinePoints.add(0,"X Y Z");//the file has no header line: the first line is already a point
        }
        return true;
    }

    /**
     * Brings a line of the points file to values separated by single spaces, whatever the file uses:
     * spaces, tabs, commas or semicolons (with a decimal point or, with semicolons or tabs, a decimal comma).
     */
    private static String normalize_line(String line)
    {
        String t=line.replace("\uFEFF","").replace("\"","").trim();
        if(t.indexOf(';')>=0)
        {
            t=t.replace(',','.').replace(';',' ');//semicolon separated: commas are decimal commas
        }
        else if(t.indexOf('\t')>=0)
        {
            t=t.replace(',','.').replace('\t',' ');//tab separated: commas are decimal commas
        }
        else
        {
            t=t.replace(',',' ');//comma separated (or spaces)
        }
        return t.replaceAll("\\s+"," ").trim();
    }

    /** True when the first three values of the line are numbers. */
    private static boolean is_numeric_point(String line)
    {
        String[] v=line.trim().split(" ");
        if(v.length<3)return false;
        try
        {
            for(int i=0;i<3;i++)Double.parseDouble(v[i]);
            return true;
        }
        catch(NumberFormatException e)
        {
            return false;
        }
    }
 public void toINIPathFile() {
        PathMemory.put(PATH_KEY_POINTS, FilePathString);
    }
    /**
     * @param args the command line arguments
     */
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel30;
    private javax.swing.JLabel jLabel31;
    private javax.swing.JLabel jLabel32;
    private javax.swing.JLabel jLabel33;
    private javax.swing.JLabel jLabel34;
    private javax.swing.JLabel jLabel35;
    private javax.swing.JLabel jLabel36;
    private javax.swing.JLabel jLabel37;
    private javax.swing.JLabel jLabel38;
    private javax.swing.JLabel jLabel39;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel40;
    private javax.swing.JLabel jLabel41;
    private javax.swing.JLabel jLabel42;
    private javax.swing.JLabel jLabel43;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTable4;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextArea jTextArea2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField10;
    private javax.swing.JTextField jTextField11;
    private javax.swing.JTextField jTextField12;
    private javax.swing.JTextField jTextField13;
    private javax.swing.JTextField jTextField14;
    private javax.swing.JTextField jTextField15;
    private javax.swing.JTextField jTextField16;
    private javax.swing.JTextField jTextField17;
    private javax.swing.JTextField jTextField18;
    private javax.swing.JTextField jTextField19;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField20;
    private javax.swing.JTextField jTextField21;
    private javax.swing.JTextField jTextField22;
    private javax.swing.JTextField jTextField23;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField9;
    // End of variables declaration//GEN-END:variables
}
