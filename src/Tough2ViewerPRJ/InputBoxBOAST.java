/*
 * InputBoxStructured.java
 *
 * Created on 28 May 2009, 15.37
 */
package Tough2ViewerPRJ;

import java.awt.Dimension;
import java.io.*;
import java.util.Date;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import java.io.IOException;

/**
 *
 * @author stebond
 */
public class InputBoxBOAST extends javax.swing.JDialog {

    String FilePathString;

    /**
     * Creates new form InputBoxRegular
     */
    public InputBoxBOAST() {

        initComponents();
        getRootPane().setDefaultButton(closeButton);
        jButtonReadData4.setEnabled(false);
        readINIPathFile();
        createCurvesMenu();
        ((SplitButton) jButtonLoadLast).setPopupProvider(new java.util.function.Supplier<javax.swing.JPopupMenu>() {
            public javax.swing.JPopupMenu get() {
                return HISTORY.menu(new java.util.function.Consumer<ModelHistory.Entry>() {
                    public void accept(ModelHistory.Entry e) {
                        load_history_entry(e);
                    }
                });
            }
        });
        jButtonLoadLast.setToolTipText("Load the last model again. The arrow shows the last 10 models.");
        pack();//again: the menu bar was added after the pack() of initComponents
        setLocationRelativeTo(null);
    }

    private static final ModelHistory HISTORY = new ModelHistory("boast_history.ini", "mesh");

    /** Files of the model that is loaded now (only the ones that exist), to be saved in the history of the models. */
    private java.util.Map<String, String> currentFiles() {
        java.util.Map<String, String> m = new java.util.LinkedHashMap<String, String>();
        if (new File(jTextField2.getText().trim()).isFile()) {
            m.put("mesh", jTextField2.getText().trim());
        }
        if (new File(jTextField1.getText().trim()).isFile()) {
            m.put("output", jTextField1.getText().trim());
        }
        m.put("tmgas", jCheckBox2.isSelected() ? "1" : "0");
        return m;
    }

    private void jButtonLoadLastActionPerformed(java.awt.event.ActionEvent evt) {
        java.util.List<ModelHistory.Entry> h = HISTORY.load();
        if (h.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No model has been loaded yet.");
            return;
        }
        load_history_entry(h.get(0));
    }

    /** Loads again a model of the history (the BOAST input file and, if it was loaded, the output file), without asking anything. */
    private void load_history_entry(ModelHistory.Entry e) {
        if (!e.exists()) {
            JOptionPane.showMessageDialog(this, "The file " + e.mainFile() + " has not been found.");
            return;
        }
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            JOptionPane.showMessageDialog(this, "A model is already loaded.\nClose it first, then load the other one.");
            return;
        }
        jCheckBox2.setSelected("1".equals(e.files.get("tmgas")));
        File mesh = e.mainFile().getAbsoluteFile();
        read_mesh(mesh);
        jButtonReadData4.setEnabled(true);
        jButton7.setEnabled(true);
        String out = e.files.get("output");
        if (out != null) {
            File of = new File(out);
            if (of.isFile()) {
                read_output_file(of);
            } else {
                JOptionPane.showMessageDialog(this, "The output file has not been found and is not loaded:\n" + out);
            }
        }
    }

    /** Menu with the relative permeability / capillary pressure viewer (added outside the generated code). */
    private void createCurvesMenu() {
        javax.swing.JMenuBar bar = new javax.swing.JMenuBar();
        javax.swing.JMenu menu = new javax.swing.JMenu("Curves");
        menu.setToolTipText("Relative permeability and capillary pressure curves");
        javax.swing.JMenuItem loaded = new javax.swing.JMenuItem("Kr and Pc of the loaded model");
        loaded.setToolTipText("Plot the saturation tables of the BOAST input file that has been read");
        loaded.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                BoastCurvesFrame.openLoaded();
            }
        });
        javax.swing.JMenuItem fromFile = new javax.swing.JMenuItem("Kr and Pc from file...");
        fromFile.setToolTipText("Plot the saturation tables of any BOAST input (.SIM) or output (.OUT) file");
        fromFile.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                JFileChooser fc = LastFolders.chooser(LastFolders.BOAST, Tough2Viewer.dataobj.get_WorkingPath());
                fc.setDialogTitle("Open a BOAST input (.SIM) or output (.OUT) file");
                if (fc.showOpenDialog(InputBoxBOAST.this) == JFileChooser.APPROVE_OPTION) {
                    BoastCurvesFrame.open(LastFolders.selected(LastFolders.BOAST, fc));
                }
            }
        });
        menu.add(loaded);
        menu.add(fromFile);
        bar.add(menu);
        setJMenuBar(bar);
    }

    public void readINIPathFile() {

        boolean exists = (new File(Tough2ViewerPRJ.AppFiles.path("path.ini"))).exists();
        if (exists) {
            File file = new File(Tough2ViewerPRJ.AppFiles.path("path.ini"));
            FileInputStream fis = null;
            BufferedInputStream bis = null;
            DataInputStream dis = null;
            String linea;
            int num_url = 0;
            try {
                fis = new FileInputStream(file);
                bis = new BufferedInputStream(fis);
                dis = new DataInputStream(bis);
                while (dis.available() != 0) {
                    FilePathString = (String) dis.readLine();
                    //was line=...
                }
                fis.close();
                bis.close();
                dis.close();
            } catch (IOException e) {
                //e.printStackTrace();
                Tough2Viewer.toLogFile("Impossibile trovare il file path.ini");
            }
        }
    }

    public void closeInputBox() {
        toINIPathFile();
        setVisible(false);

    }

    public void toINIPathFile() {
        String strFilePath = Tough2ViewerPRJ.AppFiles.path("path.ini");
        try {
            // Open an output stream
            FileOutputStream fos = new FileOutputStream(strFilePath, true);
            //                      DataOutputStream dos = new DataOutputStream(fos);
            PrintStream ps;
            // Print a line of text
            ps = new PrintStream(fos);
            ps.println(FilePathString);
            fos.close();
        } // Catches any error conditions
        catch (IOException e) {
            String output = "Unable to write file";
            Tough2Viewer.toLogFile(output);
            System.exit(-1);
        }

    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    //@SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel1 = new javax.swing.JLabel();
        jButtonLoadLast = new SplitButton();
        closeButton = new javax.swing.JButton();
        jProgressBar1 = new javax.swing.JProgressBar();
        jPanel1 = new javax.swing.JPanel();
        FileName1 = new javax.swing.JButton();
        jTextField2 = new javax.swing.JTextField();
        jButtonReadData4 = new javax.swing.JButton();
        jTextField1 = new javax.swing.JTextField();
        jCheckBox2 = new javax.swing.JCheckBox();
        jPanel2 = new javax.swing.JPanel();
        jButton7 = new javax.swing.JButton();
        jButtonIncon = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jBtnT2Viewer = new javax.swing.JButton();
        jBtnExport_tough2viewerdatR = new javax.swing.JButton();
        jCheckBox1 = new javax.swing.JCheckBox();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Open structured BOAST grid");
        setResizable(false);

        jLabel1.setFont(new java.awt.Font("Dialog", 1, 18)); // NOI18N
        jLabel1.setText("BOAST READER");

        jButtonLoadLast.setText("Load Last");
        jButtonLoadLast.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonLoadLastActionPerformed(evt);
            }
        });

        closeButton.setText("Close");
        closeButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                closeButtonActionPerformed(evt);
            }
        });

        jProgressBar1.setStringPainted(true);

        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder("Input files"));

        FileName1.setText("Input BOAST File...");
        FileName1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                FileName1ActionPerformed(evt);
            }
        });

        jButtonReadData4.setText("Output BOAST Simulated File...");
        jButtonReadData4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonReadData4ActionPerformed(evt);
            }
        });

        jCheckBox2.setText("TMGAS MESH");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(FileName1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButtonReadData4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTextField2)
                    .addComponent(jTextField1)
                    .addComponent(jCheckBox2))
                .addContainerGap())
        );
        jPanel1Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {FileName1, jButtonReadData4});

        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(FileName1)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButtonReadData4)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox2)
                .addContainerGap())
        );

        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder("Model"));

        jButton7.setText("CreateEmptyModel");
        jButton7.setEnabled(false);
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jButtonIncon.setText("INCON...");
        jButtonIncon.setEnabled(false);
        jButtonIncon.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButtonInconActionPerformed(evt);
            }
        });

        jButton2.setText("INCON/SAVE File...");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton7, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButtonIncon, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel2Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jButton2, jButton7, jButtonIncon});

        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton7)
                    .addComponent(jButtonIncon)
                    .addComponent(jButton2))
                .addContainerGap())
        );

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("Export to TOUGH2Viewer"));

        jBtnT2Viewer.setText("ExportTOUGH2Viewer.dat");
        jBtnT2Viewer.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnT2ViewerActionPerformed(evt);
            }
        });

        jBtnExport_tough2viewerdatR.setText("Export_radial");
        jBtnExport_tough2viewerdatR.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jBtnExport_tough2viewerdatRActionPerformed(evt);
            }
        });

        jCheckBox1.setSelected(true);
        jCheckBox1.setText("Well radius not to scale");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jBtnT2Viewer)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jBtnExport_tough2viewerdatR)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jBtnT2Viewer)
                    .addComponent(jBtnExport_tough2viewerdatR)
                    .addComponent(jCheckBox1))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jButtonLoadLast))
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jProgressBar1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(closeButton, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jButtonLoadLast))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jProgressBar1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(closeButton))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void FileName1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_FileName1ActionPerformed
        // TODO add your handling code here:
        Date x = new Date();
        long start = x.getTime();
        if (readmeshfile()) {
            jButtonReadData4.setEnabled(true);
            jButton7.setEnabled(true);

        }
        Date x2 = new Date();
        long stop = x2.getTime();
        long duration = stop - start;
        System.out.println("Elapsed ReadMesh time:");
        System.out.println(duration);

    }//GEN-LAST:event_FileName1ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed

        CreateEmptyModel2();
}//GEN-LAST:event_jButton7ActionPerformed
    private void CreateEmptyModel2() {
        String fileName = "none";
        Tough2Viewer.dataobj.set_DataFileName(fileName);
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int timesteptotal = 1;
        int n_var = 2;
        Tough2Viewer.dataobj.set_number_of_variables(n_var);
        String[] pippo = {"volume", "connections"};
        String[] pippoUM = {"volume", "connections"};
        Tough2Viewer.dataobj.set_VariableNames(pippo);
        Tough2Viewer.dataobj.set_variables_UM(pippoUM);
        Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteptotal);

        for (int i = 0; i < nxyz; i++) {
            for (int i_t = 0; i_t < timesteptotal; i_t++) {
                Tough2Viewer.dataobj.set_dataArray(i, i_t, 0, (float) Tough2Viewer.dataobj.get_BlockVolume(i));
                Tough2Viewer.dataobj.set_dataArray(i, i_t, 1, Tough2Viewer.dataobj.Block_n_conne[i]);

            }
        }
        Tough2Viewer.dataobj.set_dataLoaded(true);

        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.dataobj.ID_grid_type = 0;
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        if (Tough2Viewer.dataobj.get_dataLoaded()) {
            toINIPathFile();
            Tough2Viewer.dataobj.set_WorkingPath(FilePathString);
        }
        jButtonReadData4.setEnabled(false);
        jButtonIncon.setEnabled(true);
        jButton7.setEnabled(false);
    }
    private void closeButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_closeButtonActionPerformed
        closeInputBox();
    }//GEN-LAST:event_closeButtonActionPerformed

    private void jButtonReadData4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonReadData4ActionPerformed
        String workingDir = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = LastFolders.chooser(LastFolders.BOAST, workingDir);
        fc.setDialogTitle("Open simulated");
        int returnVal = fc.showOpenDialog(InputBoxBOAST.this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            read_output_file(LastFolders.selected(LastFolders.BOAST, fc));
        }
    }//GEN-LAST:event_jButtonReadData4ActionPerformed

    private void jButtonInconActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButtonInconActionPerformed
        OpenInconFrm InconFrame = new OpenInconFrm(0);
        InconFrame.setVisible(true);
    }//GEN-LAST:event_jButtonInconActionPerformed

    private void jBtnExport_tough2viewerdatRActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnExport_tough2viewerdatRActionPerformed
        //Here we have to unpack the data and make it usable by the functions already written...
        //
        //
        //
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        float dxmax = 0;
        float dymax = 0;
        float dzmax = 0;

        for (int i = 0; i < nxyz; i++) {
            dxmax = Tough2Viewer.dataobj.max(dxmax, Tough2Viewer.dataobj.get_DimBlockX_Left(i)+Tough2Viewer.dataobj.get_DimBlockX_Right(i));
            dymax = Tough2Viewer.dataobj.max(dymax, Tough2Viewer.dataobj.get_DimBlockY_Front(i)+Tough2Viewer.dataobj.get_DimBlockY_Back(i));
            dzmax = Tough2Viewer.dataobj.max(dzmax, Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i)+Tough2Viewer.dataobj.get_DimBlockZ_Top(i));
        }
        float xmax = (float)Tough2Viewer.dataobj.get_xmax();
        float ymax = (float)Tough2Viewer.dataobj.get_ymax();
        float zmax = (float)Tough2Viewer.dataobj.get_zmax();
        float xmin = (float)Tough2Viewer.dataobj.get_xmin();
        float ymin = (float)Tough2Viewer.dataobj.get_ymin();
        float zmin =(float) Tough2Viewer.dataobj.get_zmin();
        float dmax = Tough2Viewer.dataobj.max(xmax - xmin, ymax - ymin);
        dmax = Tough2Viewer.dataobj.max(dmax, zmax - zmin);

        
        ArrayList string_data = new ArrayList();
        
        for (int i = 0; i < nxyz; i++) {
            String line_tmp = Integer.toString(i);
            
           
            double[] x = new double[3];
            x[0] = Tough2Viewer.dataobj.get_Xo(i);
            x[1] = Tough2Viewer.dataobj.get_Yo(i);
            x[2] = Tough2Viewer.dataobj.get_Zo(i);
            if(x[0]==xmin)
            {
                line_tmp=cylinder_str(i,dmax);
                string_data.add(line_tmp);
                continue;
            }
            line_tmp = line_tmp + " " + Double.toString(x[0]) + " " + Double.toString(x[1]) + " " + Double.toString(x[2]);
        //    BoxData.add(x);//POS=1
            int number_of_vertex = 24;//
            line_tmp = line_tmp + " "+Integer.toString(number_of_vertex);
        //    BoxData.add(number_of_vertex);//POS=2
            //we define the 8 vertex as follow
            double[][] xv = new double[number_of_vertex][3];
//0 50 250 500 8 (-50,-250,-25) (50,-250,-25) (-50,250,-25) (50,250,-25) (-50,-250,50) (50,-250,50) (-50,250,50) (50,250,50) 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5) (-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
//                      0             1             2            3             4             5            6           7          
            double dimBlock_X_L = Tough2Viewer.dataobj.get_DimBlockX_Left(i)  ;//x
            double dimBlock_Y_F = Tough2Viewer.dataobj.get_DimBlockY_Front(i);//y
            double dimBlock_Z_B = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i);//z
            double dimBlock_X_R = Tough2Viewer.dataobj.get_DimBlockX_Right(i) ;//x
            double dimBlock_Y_B = Tough2Viewer.dataobj.get_DimBlockY_Back(i);//y
            double dimBlock_Z_T = Tough2Viewer.dataobj.get_DimBlockZ_Top(i);//z
            double R1=x[0]-dimBlock_X_L;
            double R2=x[0]+dimBlock_X_R;
            double tetha=30.0/180.0*Math.PI;
            double tetha_step=tetha/(double)(number_of_vertex/4-1);
            int v_ind=0;
            //bottom, R1
            
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R1*Math.cos(-tetha/2+tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R1*Math.sin(-tetha/2+tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = -dimBlock_Z_B;//z
          //      BoxData.add(xv[v_ind+iv]);
            }
            v_ind+=number_of_vertex/4;
            //bottom, R
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R2*Math.cos(tetha/2-tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R2*Math.sin(tetha/2-tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = -dimBlock_Z_B;//z
          //      BoxData.add(xv[v_ind+iv]);                
            }
            v_ind+=number_of_vertex/4;
            //top, R1
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R1*Math.cos(-tetha/2+tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R1*Math.sin(-tetha/2+tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = +dimBlock_Z_T;//z
            //    BoxData.add(xv[v_ind+iv]);                
            }
            v_ind+=number_of_vertex/4;
            //top, R
            for(int iv=0;iv<number_of_vertex/4;iv++)
            {
                xv[v_ind+iv][0] = R2*Math.cos(tetha/2-tetha_step*iv)-x[0];
                xv[v_ind+iv][1] = R2*Math.sin(tetha/2-tetha_step*iv)-x[1];
                xv[v_ind+iv][2] = +dimBlock_Z_T;//z
              //  BoxData.add(xv[v_ind+iv]);                
            }
            
            
            for (int iv = 0; iv < number_of_vertex; iv++) {
                line_tmp = line_tmp + " (";
                for (int ic = 0; ic < 3; ic++) {
                    if (ic < 2) {
                        line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ",";
                    } else {
                        line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ")";
                    }
                }
            }
            
            
            int number_of_faces = number_of_vertex/2+2;
            //BoxData.add(number_of_faces);
            int[] face_index_top=new int[number_of_vertex/2];
            int[] face_index_bottom=new int[number_of_vertex/2];
            int[][] face_index_lateral=new int[number_of_vertex/2][4];
            
            for(int iv=0;iv<number_of_vertex/2;iv++)
            {
                int tmp=number_of_vertex/2+iv+9;
                if(tmp>number_of_vertex-1)
                {
                    tmp=tmp-number_of_vertex/2;
                }
                face_index_top[iv]=tmp;
            }           
            for(int iv=0;iv<number_of_vertex/2;iv++)
            {
                int tmp=number_of_vertex/2-1-iv-2;
                if(tmp<0)
                {
                    tmp=tmp+number_of_vertex/2;
                }
                face_index_bottom[iv]=tmp;
            }
            for(int iv=0;iv<number_of_vertex/2-1;iv++)
            {
                face_index_lateral[iv][0]=iv;
                face_index_lateral[iv][1]=iv+1;
                face_index_lateral[iv][2]=iv+1+number_of_vertex/2;
                face_index_lateral[iv][3]=iv+number_of_vertex/2;
            }
            //last lateral face...
            face_index_lateral[number_of_vertex/2-1][0]=number_of_vertex/2-1;
            face_index_lateral[number_of_vertex/2-1][1]=0;
            face_index_lateral[number_of_vertex/2-1][2]=number_of_vertex/2;
            face_index_lateral[number_of_vertex/2-1][3]=number_of_vertex-1;
                
            
            // 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)
            //line_tmp = line_tmp + " 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)";
            line_tmp = line_tmp +" "+Integer.toString(number_of_faces);
            //adding top
            line_tmp = line_tmp + " (";
            for (int iv = 0; iv < number_of_vertex/2; iv++) {
                if (iv < number_of_vertex/2-1) {
                    line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ",";
                } else {
                    line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ")";
                }
            }
            //adding bottom
            line_tmp = line_tmp + " (";
            for (int iv = 0; iv < number_of_vertex/2; iv++) {
                if (iv < number_of_vertex/2-1) {
                    line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ",";
                } else {
                    line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ")";
                }
            }
            //adding lateral faces
            for(int ifaces=0;ifaces<number_of_vertex/2;ifaces++)
            {
                line_tmp = line_tmp + " (";
                for (int iv = 0; iv < 4; iv++)
                {
                    if (iv < 4-1) {
                        line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ",";
                    } else {
                        line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ")";
                    }
                }
            }
            
//            BoxData.add(face_0_index);
//            BoxData.add(face_1_index);
//            BoxData.add(face_2_index);
//            BoxData.add(face_3_index);
//            BoxData.add(face_4_index);
//            BoxData.add(face_5_index);
            //
            //
            //(-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
            double[][] normals=new double[number_of_faces][3];
            //normal top
            normals[0][0]=0;
            normals[0][1]=0;
            normals[0][2]=1;
            //normal bottom
            normals[1][0]=0;
            normals[1][1]=0;
            normals[1][2]=-1;
            //normals to R1
            int ind_face=2;
            for(int iface=0;iface<number_of_vertex/4-1;iface++)
            {
                normals[ind_face+iface][0] = -Math.cos(-tetha/2.0+tetha_step/2.0+tetha_step*(double)(iface));
                normals[ind_face+iface][1] = -Math.sin(-tetha/2.0+tetha_step/2.0+tetha_step*(double)(iface));
                normals[ind_face+iface][2]=0;
            }
            ind_face+=number_of_vertex/4-1;
            //normal to the first planar lateral face
            normals[ind_face][0]=-Math.sin(tetha/2.0);
            normals[ind_face][1]=Math.cos(tetha/2.0);
            normals[ind_face][2]=0.0;
            ind_face++;
            //normals to R
            for(int iface=0;iface<number_of_vertex/4-1;iface++)
            {
                normals[ind_face+iface][0] = Math.cos(tetha/2.0-tetha_step/2.0-tetha_step*(double)(iface));
                normals[ind_face+iface][1] = Math.sin(tetha/2.0-tetha_step/2.0-tetha_step*(double)(iface));
                normals[ind_face+iface][2]=0.0;
            }
            //normal to the 2nd planar lateral face
            ind_face+=number_of_vertex/4-1;
            normals[ind_face][0]=-Math.sin(tetha/2.0);
            normals[ind_face][1]=-Math.cos(tetha/2.0);
            normals[ind_face][2]=0.0;
            
            for (int iface = 0; iface < number_of_faces; iface++) {
                line_tmp = line_tmp + " (";
                for (int ic = 0; ic < 3; ic++) {
                    if (ic < 2) {
                        line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ",";
                    } else {
                        line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ")";
                    }
                }
            }
            
            
//            BoxData.add(xn0);
//            BoxData.add(xn1);
//            BoxData.add(xn2);
//            BoxData.add(xn3);
//            BoxData.add(xn4);
//            BoxData.add(xn5);
//            data.add(BoxData);
            //line_tmp = line_tmp + " (0,0,-1) (1,0,0) (0,-1,0) (-1,0,0) (0,1,0) (0,0,1)";
            string_data.add(line_tmp);
        }
        String FilePathString1 = Tough2Viewer.dataobj.get_WorkingPath();
        String File_out_tough2viewerdat = new java.io.File(FilePathString1, "tough2viewer.dat").getPath();
        try {

            FileOutputStream fos2 = new FileOutputStream(File_out_tough2viewerdat, false);

            PrintStream ps2;
            ps2 = new PrintStream(fos2);
            String lineaOUT;
            for (int i = 0; i < string_data.size(); i++) {
                lineaOUT = (String) string_data.get(i);
                ps2.println(lineaOUT);
            }
            fos2.close();
        } catch (IOException e) {
            String error = "ExportModifiedMesh -> Unable to write file";
            Tough2Viewer.toLogFile(error);
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }//GEN-LAST:event_jBtnExport_tough2viewerdatRActionPerformed
    String cylinder_str(int i, float dmax)
    {
        String line_tmp = Integer.toString(i);
        double[] x = new double[3];
        x[0] = Tough2Viewer.dataobj.get_Xo(i);
        x[1] = Tough2Viewer.dataobj.get_Yo(i);
        x[2] = Tough2Viewer.dataobj.get_Zo(i);
        line_tmp = line_tmp + " " + Double.toString(x[0]) + " " + Double.toString(x[1]) + " " + Double.toString(x[2]);
    //    BoxData.add(x);//POS=1
        int number_of_vertex = 24;//
        line_tmp = line_tmp + " "+Integer.toString(number_of_vertex);
    //    BoxData.add(number_of_vertex);//POS=2
        //we define the 8 vertex as follow
        double[][] xv = new double[number_of_vertex][3];
//0 50 250 500 8 (-50,-250,-25) (50,-250,-25) (-50,250,-25) (50,250,-25) (-50,-250,50) (50,-250,50) (-50,250,50) (50,250,50) 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5) (-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
//                      0             1             2            3             4             5            6           7          
        double dimBlock_X_L = Tough2Viewer.dataobj.get_DimBlockX_Left(i)  ;//x
        double dimBlock_Y_F = Tough2Viewer.dataobj.get_DimBlockY_Front(i);//y
        double dimBlock_Z_B = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i);//z
        double dimBlock_X_R = Tough2Viewer.dataobj.get_DimBlockX_Right(i) ;//x
        double dimBlock_Y_B = Tough2Viewer.dataobj.get_DimBlockY_Back(i);//y
        double dimBlock_Z_T = Tough2Viewer.dataobj.get_DimBlockZ_Top(i);//z

        double R=x[0]+dimBlock_X_R;
        
        double tetha=360/180.0*Math.PI;
        double tetha_step=tetha/(double)(number_of_vertex/2);
        int v_ind=0;
        //bottom, R

        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
            
            xv[v_ind+iv][0] = R*Math.cos(tetha_step*iv);
            xv[v_ind+iv][1] = R*Math.sin(tetha_step*iv)-x[1];
            xv[v_ind+iv][2] = -dimBlock_Z_B;//z
             if(jCheckBox1.isSelected())
             {
                double r_not_in_scale=dmax/50.0;
                xv[v_ind+iv][0] = r_not_in_scale*Math.cos(tetha_step*iv)-r_not_in_scale+R;
                xv[v_ind+iv][1] = r_not_in_scale*Math.sin(tetha_step*iv)-x[1];
             }
        }
        v_ind+=number_of_vertex/2;


        //top, R
        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
            xv[v_ind+iv][0] = R*Math.cos(tetha_step*iv);
            xv[v_ind+iv][1] = R*Math.sin(tetha_step*iv)-x[1];
            xv[v_ind+iv][2] = +dimBlock_Z_T;//z
          //  BoxData.add(xv[v_ind+iv]);    
          if(jCheckBox1.isSelected())
             {
                double r_not_in_scale=dmax/50.0;
                xv[v_ind+iv][0] = r_not_in_scale*Math.cos(tetha_step*iv)-r_not_in_scale+R;
                xv[v_ind+iv][1] = r_not_in_scale*Math.sin(tetha_step*iv)-x[1];
             }
        }


        for (int iv = 0; iv < number_of_vertex; iv++) {
            line_tmp = line_tmp + " (";
            for (int ic = 0; ic < 3; ic++) {
                if (ic < 2) {
                    line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ",";
                } else {
                    line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ")";
                }
            }
        }


        int number_of_faces = number_of_vertex/2+2;
        //BoxData.add(number_of_faces);
        int[] face_index_top=new int[number_of_vertex/2];
        int[] face_index_bottom=new int[number_of_vertex/2];
        int[][] face_index_lateral=new int[number_of_vertex/2][4];

        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
           face_index_top[iv]=number_of_vertex-1-iv;
          // face_index_top[iv]=number_of_vertex/2+iv;
        }           
        for(int iv=0;iv<number_of_vertex/2;iv++)
        {
            int tmp=number_of_vertex/2-1-iv;
            if(tmp<0)
            {
                tmp=tmp+number_of_vertex/2;
            }
            face_index_bottom[iv]=tmp;
        }
        for(int iv=0;iv<number_of_vertex/2-1;iv++)
        {
//            face_index_lateral[iv][0]=iv;
//            face_index_lateral[iv][1]=iv+1;
//            face_index_lateral[iv][2]=iv+1+number_of_vertex/2;
//            face_index_lateral[iv][3]=iv+number_of_vertex/2;
            face_index_lateral[iv][0]=iv+1;
            face_index_lateral[iv][1]=iv;
            face_index_lateral[iv][2]=iv+number_of_vertex/2;
            face_index_lateral[iv][3]=iv+1+number_of_vertex/2;
        }
        //last lateral face...
        face_index_lateral[number_of_vertex/2-1][0]=number_of_vertex/2-1;
        face_index_lateral[number_of_vertex/2-1][1]=0;
        face_index_lateral[number_of_vertex/2-1][2]=number_of_vertex/2;
        face_index_lateral[number_of_vertex/2-1][3]=number_of_vertex-1;


        // 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)
        //line_tmp = line_tmp + " 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)";
        line_tmp = line_tmp +" "+Integer.toString(number_of_faces);
        //adding top
        line_tmp = line_tmp + " (";
        for (int iv = 0; iv < number_of_vertex/2; iv++) {
            if (iv < number_of_vertex/2-1) {
                line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ",";
            } else {
                line_tmp = line_tmp + Integer.toString(face_index_top[iv]) + ")";
            }
        }
        //adding bottom
        line_tmp = line_tmp + " (";
        for (int iv = 0; iv < number_of_vertex/2; iv++) {
            if (iv < number_of_vertex/2-1) {
                line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ",";
            } else {
                line_tmp = line_tmp + Integer.toString(face_index_bottom[iv]) + ")";
            }
        }
        //adding lateral faces
        for(int ifaces=0;ifaces<number_of_vertex/2;ifaces++)
        {
            line_tmp = line_tmp + " (";
            for (int iv = 0; iv < 4; iv++)
            {
                if (iv < 4-1) {
                    line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ",";
                } else {
                    line_tmp = line_tmp + Integer.toString(face_index_lateral[ifaces][iv]) + ")";
                }
            }
        }


        //(-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
        double[][] normals=new double[number_of_faces][3];
        //normal top
        normals[0][0]=0;
        normals[0][1]=0;
        normals[0][2]=1;
        //normal bottom
        normals[1][0]=0;
        normals[1][1]=0;
        normals[1][2]=-1;
        //normals to R1
        int ind_face=2;
        for(int iface=0;iface<number_of_vertex/2;iface++)
        {
            normals[ind_face+iface][0] = Math.cos(tetha_step/2.0+tetha_step*(double)(iface));
            normals[ind_face+iface][1] = Math.sin(tetha_step/2.0+tetha_step*(double)(iface));
            normals[ind_face+iface][2]=0;
        }


        for (int iface = 0; iface < number_of_faces; iface++) {
            line_tmp = line_tmp + " (";
            for (int ic = 0; ic < 3; ic++) {
                if (ic < 2) {
                    line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ",";
                } else {
                    line_tmp = line_tmp + Double.toString(normals[iface][ic]) + ")";
                }
            }
        }
        return line_tmp;
    }
    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        OpenInconFrm InconFrame = new OpenInconFrm(0);
        InconFrame.setVisible(true);
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jBtnT2ViewerActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jBtnT2ViewerActionPerformed
      //Here we have to unpack the data and make it usable by the functions already written...
        //
        //
        //
        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        float dxmax = 0;
        float dymax = 0;
        float dzmax = 0;

        for (int i = 0; i < nxyz; i++) {
            dxmax = Tough2Viewer.dataobj.max(dxmax, Tough2Viewer.dataobj.get_DimBlockX_Left(i)+Tough2Viewer.dataobj.get_DimBlockX_Right(i));
            dymax = Tough2Viewer.dataobj.max(dymax, Tough2Viewer.dataobj.get_DimBlockY_Front(i)+Tough2Viewer.dataobj.get_DimBlockY_Back(i));
            dzmax = Tough2Viewer.dataobj.max(dzmax, Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i)+Tough2Viewer.dataobj.get_DimBlockZ_Top(i));
        }
        float xmax =(float)Tough2Viewer.dataobj.get_xmax();
        float ymax =(float) Tough2Viewer.dataobj.get_ymax();
        float zmax =(float) Tough2Viewer.dataobj.get_zmax();
        float xmin = (float)Tough2Viewer.dataobj.get_xmin();
        float ymin = (float)Tough2Viewer.dataobj.get_ymin();
        float zmin = (float)Tough2Viewer.dataobj.get_zmin();
        float dmax = (float)Tough2Viewer.dataobj.max(xmax - xmin, ymax - ymin);
        dmax = Tough2Viewer.dataobj.max(dmax, zmax - zmin);

        ArrayList data = new ArrayList();
        ArrayList string_data = new ArrayList();
        //ArrayList[] voronoiGeometryBox=new ArrayList[0];
        //voronoiGeometryBox= Tough2Viewer.dataobj.GetRegularGeometryBox();

        for (int i = 0; i < nxyz; i++) {
            String line_tmp = Integer.toString(i);
            ArrayList BoxData = new ArrayList();
            BoxData.add(i);//ID//POS=0
            double[] x = new double[3];
            x[0] = Tough2Viewer.dataobj.get_Xo(i);
            x[1] = Tough2Viewer.dataobj.get_Yo(i);
            x[2] = Tough2Viewer.dataobj.get_Zo(i);
            line_tmp = line_tmp + " " + Double.toString(x[0]) + " " + Double.toString(x[1]) + " " + Double.toString(x[2]);
            BoxData.add(x);//POS=1
            int number_of_vertex = 8;//in general we add cubes or hexaedral solids...
            line_tmp = line_tmp + " 8";
            BoxData.add(number_of_vertex);//POS=2
            //we define the 8 vertex as follow
            double[][] xv = new double[8][3];
//0 50 250 500 8 (-50,-250,-25) (50,-250,-25) (-50,250,-25) (50,250,-25) (-50,-250,50) (50,-250,50) (-50,250,50) (50,250,50) 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5) (-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
//                      0             1             2            3             4             5            6           7          
            double dimBlock_X_L = Tough2Viewer.dataobj.get_DimBlockX_Left(i)  ;//x
            double dimBlock_Y_F = Tough2Viewer.dataobj.get_DimBlockY_Front(i);//y
            double dimBlock_Z_B = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(i);//z
            double dimBlock_X_R = Tough2Viewer.dataobj.get_DimBlockX_Right(i) ;//x
            double dimBlock_Y_B = Tough2Viewer.dataobj.get_DimBlockY_Back(i);//y
            double dimBlock_Z_T = Tough2Viewer.dataobj.get_DimBlockZ_Top(i);//z
            if (dimBlock_X_L+dimBlock_X_R == 0) {
                dimBlock_X_L = dmax / (10.0f * 4.0f);
                dimBlock_X_R = dmax / (10.0f * 4.0f);
            }
            if (dimBlock_Y_F+ dimBlock_Y_B== 0) {
                dimBlock_Y_F = dmax / (10.0f * 4.0f);
                dimBlock_Y_B = dmax / (10.0f * 4.0f);
            }
            if (dimBlock_Z_B+dimBlock_Z_T == 0) {
                dimBlock_Z_B = dmax / (10.0f * 4.0f);
                dimBlock_Z_T = dmax / (10.0f * 4.0f);
            }
            xv[0][0] = -dimBlock_X_L;//x
            xv[0][1] = -dimBlock_Y_F;//y
            xv[0][2] = -dimBlock_Z_B;//z
            BoxData.add(xv[0]);
            xv[1][0] = +dimBlock_X_R;//x
            xv[1][1] = -dimBlock_Y_F;//y
            xv[1][2] = -dimBlock_Z_B;//z
            BoxData.add(xv[1]);
            xv[2][0] = -dimBlock_X_L;//x
            xv[2][1] = +dimBlock_Y_B;//y
            xv[2][2] = -dimBlock_Z_B;//z
            BoxData.add(xv[2]);
            xv[3][0] = +dimBlock_X_R;//x
            xv[3][1] = +dimBlock_Y_B;//y
            xv[3][2] = -dimBlock_Z_B;//z
            BoxData.add(xv[3]);
            xv[4][0] = -dimBlock_X_L;//x
            xv[4][1] = -dimBlock_Y_F;//y
            xv[4][2] = +dimBlock_Z_T;//z
            BoxData.add(xv[4]);
            xv[5][0] = +dimBlock_X_R;//x
            xv[5][1] = -dimBlock_Y_F;//y
            xv[5][2] = +dimBlock_Z_T;//z
            BoxData.add(xv[5]);
            xv[6][0] = -dimBlock_X_L;//x
            xv[6][1] = +dimBlock_Y_B;//y
            xv[6][2] = +dimBlock_Z_T;//z
            BoxData.add(xv[6]);
            xv[7][0] = +dimBlock_X_R;//x
            xv[7][1] = +dimBlock_Y_B;//y
            xv[7][2] = +dimBlock_Z_T;//z
            BoxData.add(xv[7]);
            for (int iv = 0; iv < 8; iv++) {
                line_tmp = line_tmp + " (";
                for (int ic = 0; ic < 3; ic++) {
                    if (ic < 2) {
                        line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ",";
                    } else {
                        line_tmp = line_tmp + Double.toString(xv[iv][ic]) + ")";
                    }
                }
            }
            //now we add the face number (always 6  for this kind of grids
            int number_of_faces = 6;
            BoxData.add(number_of_faces);
            int[] face_0_index = {1, 3, 2, 0};
            int[] face_1_index = {1, 5, 7, 3};
            int[] face_2_index = {1, 0, 4, 5};
            int[] face_3_index = {2, 6, 4, 0};
            int[] face_4_index = {2, 3, 7, 6};
            int[] face_5_index = {4, 6, 7, 5};

            //(1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)
            line_tmp = line_tmp + " 6 (1,3,2,0) (1,5,7,3) (1,0,4,5) (2,6,4,0) (2,3,7,6) (4,6,7,5)";
            BoxData.add(face_0_index);
            BoxData.add(face_1_index);
            BoxData.add(face_2_index);
            BoxData.add(face_3_index);
            BoxData.add(face_4_index);
            BoxData.add(face_5_index);
            //
            //
            //(-0,-0,-1) (1,-0,0) (0,-1,0) (-1,-0,-0) (0,1,-0) (-0,0,1)
            double[] xn0 = {0, 0, -1};
            double[] xn1 = {1, 0, 0};
            double[] xn2 = {0, -1, 0};
            double[] xn3 = {-1, 0, 0};
            double[] xn4 = {0, 1, 0};
            double[] xn5 = {0, 0, 1};
            BoxData.add(xn0);
            BoxData.add(xn1);
            BoxData.add(xn2);
            BoxData.add(xn3);
            BoxData.add(xn4);
            BoxData.add(xn5);
            data.add(BoxData);
            line_tmp = line_tmp + " (0,0,-1) (1,0,0) (0,-1,0) (-1,0,0) (0,1,0) (0,0,1)";
            string_data.add(line_tmp);
        }
        String FilePathString1 = Tough2Viewer.dataobj.get_WorkingPath();
        String File_out_tough2viewerdat = new java.io.File(FilePathString1, "tough2viewer.dat").getPath();
        try {

            FileOutputStream fos2 = new FileOutputStream(File_out_tough2viewerdat, false);

            PrintStream ps2;
            ps2 = new PrintStream(fos2);
            String lineaOUT;
            for (int i = 0; i < string_data.size(); i++) {
                lineaOUT = (String) string_data.get(i);
                ps2.println(lineaOUT);
            }
            fos2.close();
        } catch (IOException e) {
            String error = "ExportModifiedMesh -> Unable to write file";
            Tough2Viewer.toLogFile(error);
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        
    }//GEN-LAST:event_jBtnT2ViewerActionPerformed
    private void CreateEmptyModel() {
        String fileName = "none";
        Tough2Viewer.dataobj.set_DataFileName(fileName);
        jTextField1.setText(fileName);

        int nxyz = Tough2Viewer.dataobj.get_nxyz();
        int timesteptotal = 1;
        int n_var = 1;
        Tough2Viewer.dataobj.set_number_of_variables(n_var);
        String[] pippo = {"Empty model"};
        Tough2Viewer.dataobj.set_VariableNames(pippo);
        Tough2Viewer.dataobj.set_variables_UM(pippo);
        Tough2Viewer.dataobj.dataArrayCreate(nxyz, timesteptotal);
        Tough2Viewer.dataobj.set_dataLoaded(true);

        Tough2Viewer.dataobj.set_voronoi(true);
        Tough2Viewer.dataobj.ID_grid_type = 0;
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        Tough2Viewer.dataobj.set_INIT_ROI();
        //iTough2Viewer.dataobj.read_IN_file();

    }

    private boolean readmeshfile() {

        final JFileChooser fc = LastFolders.chooser(LastFolders.BOAST, FilePathString);
        fc.setDialogTitle("Open mesh");
        int returnVal = fc.showOpenDialog(InputBoxBOAST.this);

        if (returnVal == JFileChooser.APPROVE_OPTION) {//start IF
            File mesh = LastFolders.selected(LastFolders.BOAST, fc);
            read_mesh(mesh);
            offerOutputFile(mesh);
        }//END IF

        return true;
    }

    /**
     * After the BOAST input file (.SIM) has been read, looks for output files (.OUT) in
     * the same folder: one file is proposed directly, with more than one the user chooses
     * which to load. Answering no (or closing the dialog) leaves the choice to the user,
     * who can use the "Open simulated" button.
     */
    private void offerOutputFile(File sim) {
        if (Tough2Viewer.dataobj.boastInput == null) {
            return; // the input file was not read
        }
        File dir = sim.getAbsoluteFile().getParentFile();
        File[] found = dir == null ? null : dir.listFiles(new java.io.FileFilter() {
            public boolean accept(File f) {
                return f.isFile() && f.getName().toUpperCase().endsWith(".OUT");
            }
        });
        if (found == null || found.length == 0) {
            return;
        }
        String base = sim.getName();
        int dot = base.lastIndexOf('.');
        if (dot > 0) {
            base = base.substring(0, dot);
        }
        final String simBase = base.toUpperCase();
        // files with the same name as the .SIM first, then alphabetical
        java.util.Arrays.sort(found, new java.util.Comparator<File>() {
            public int compare(File a, File b) {
                boolean sa = a.getName().toUpperCase().startsWith(simBase + ".");
                boolean sb = b.getName().toUpperCase().startsWith(simBase + ".");
                if (sa != sb) {
                    return sa ? -1 : 1;
                }
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        File chosen = null;
        if (found.length == 1) {
            int r = JOptionPane.showConfirmDialog(this,
                    "The output file " + found[0].getName() + " has been found in the same folder.\nLoad it now?",
                    "BOAST output file", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
            if (r == JOptionPane.YES_OPTION) {
                chosen = found[0];
            }
        } else {
            String[] names = new String[found.length];
            for (int i = 0; i < found.length; i++) {
                names[i] = found[i].getName();
            }
            Object sel = JOptionPane.showInputDialog(this,
                    found.length + " output files have been found in the same folder.\nChoose the one to load (Cancel to choose it later):",
                    "BOAST output file", JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
            if (sel != null) {
                for (File f : found) {
                    if (f.getName().equals(sel)) {
                        chosen = f;
                        break;
                    }
                }
            }
        }
        if (chosen != null) {
            read_output_file(chosen);
        }
    }

    /** Reads the BOAST input file (the mesh) and puts the model in the history. */
    private void read_mesh(File file) {
        String FilePath = file.getAbsolutePath();
        jTextField2.setText(FilePath);
        FilePathString = FilePath;
        int format_type = 0;
        if (jCheckBox2.isSelected()) format_type = 1;
        Tough2Viewer.dataobj.read_BOAST_file(file, 0, format_type);
        HISTORY.record(currentFiles());
    }

    /** Reads the BOAST output file (the simulated results) and puts the model in the history. */
    private void read_output_file(File file) {
        String fileName = file.getName();
        Tough2Viewer.dataobj.set_DataFileName(fileName);
        String FilePath = file.getAbsolutePath();
        FilePathString = FilePath.substring(0, FilePath.length() - fileName.length());
        Tough2Viewer.dataobj.set_WorkingPath(FilePathString);
        Tough2Viewer.dataobj.set_DataFilePath(FilePathString);
        jTextField1.setText(FilePath);
        ReadDataFileActivity_boast readactivity = new ReadDataFileActivity_boast(10, FilePath, jProgressBar1);
        readactivity.execute();
        Tough2Viewer.dataobj.ID_grid_type = 0;
        Tough2Viewer.dataobj.set_dataLoaded(true);
        Tough2Viewer.dataobj.initializeRockType();
        HISTORY.record(currentFiles());
    }

    public void showFileChooser() {
        String workingDir = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = LastFolders.chooser(LastFolders.BOAST, workingDir);
        fc.setDialogTitle("Open simulated");
        int returnVal = fc.showOpenDialog(InputBoxBOAST.this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            File file = LastFolders.selected(LastFolders.BOAST, fc);
            String fileName = file.getName();
            Tough2Viewer.dataobj.set_DataFileName(fileName);
            String FilePath = file.getAbsolutePath();
            String FilePathString = FilePath.substring(0, FilePath.length() - fileName.length());
            Tough2Viewer.dataobj.set_DataFilePath(FilePathString);
            jTextField1.setText(FilePath);
            ReadDataFileActivity readactivity = new ReadDataFileActivity(10, FilePath, jProgressBar1);
            readactivity.execute();
            Tough2Viewer.dataobj.ID_grid_type = 0;
            Tough2Viewer.dataobj.set_dataLoaded(true);
            Tough2Viewer.dataobj.initializeRockType();

            //start to read file
        }
    }
    /**
     * @param args the command line arguments
     */

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton FileName1;
    private javax.swing.JButton closeButton;
    private javax.swing.JButton jBtnExport_tough2viewerdatR;
    private javax.swing.JButton jBtnT2Viewer;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButtonIncon;
    private javax.swing.JButton jButtonLoadLast;
    private javax.swing.JButton jButtonReadData4;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JProgressBar jProgressBar1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    // End of variables declaration//GEN-END:variables

    private JDialog aboutBox;
}
