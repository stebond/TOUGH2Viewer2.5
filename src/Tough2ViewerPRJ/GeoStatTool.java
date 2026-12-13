/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Tough2ViewerPRJ;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.DefaultCellEditor;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.RectangleInsets;

/**
 *
 * @author stefano.bondua
 */
public class GeoStatTool extends javax.swing.JFrame {

    /**
     * Creates new form GeosStatTool
     */
    File filename;
    JFreeChart chart_VarioModel=null;
    double[][] varioModel_data;
    double[][] varioExp_data;
    double[][] VarioExp_npairs;
    double[][] h_array;
    double[][] sim_array2D;
    double[][][] sim_array3D;
    double[] sim_array_scattered;
    double[][] simu_coordinates;
    ArrayList simulations=new ArrayList();
    ArrayList converted=new ArrayList();
    boolean scattered=false;
    
    Variability2DModel varModelSpectral;
    DefaultListModel model_list1 = new DefaultListModel();
    DefaultListModel model_list2 = new DefaultListModel();
    DefaultListModel model_list3 = new DefaultListModel();
    DefaultListModel model_list4 = new DefaultListModel();
    DefaultListModel model_list5 = new DefaultListModel();
    DefaultListModel model_list6 = new DefaultListModel();
    String FilePathString;
    String TBSiMWorkingFolder;
    
    SgsimPar SgsimParameters;
    double x_min,y_min,z_min,x_max,y_max,z_max;
    public GeoStatTool() {
        initComponents();
        jButton38.setToolTipText("Draw the variogram of the model defined in the table, along the x, y and z axes");
        jButton38.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                updateVariogramModelSGSIM(jPanel34);
            }
        });
        jButton24.setToolTipText("Draw the variogram of the model defined in the table, in the directions 0, 90, 45 and 135 degrees");
        addComboBoxToTheTable();
        Tough2Viewer.dataobj.read_tough2viewer_settings();
        jList1.setModel(model_list1);
        jList2.setModel(model_list2);
        jList3.setModel(model_list3);
        jList4.setModel(model_list4);
        jList5.setModel(model_list5);
        jList6.setModel(model_list6);
        
        FilePathString=Tough2Viewer.dataobj.get_WorkingPath();
        jTextField20.setText(Tough2Viewer.dataobj.GeoStatToolSGSIMFolder);
        //jTabbedPane1.setEnabledAt(4, false);
        TBSiMWorkingFolder=Tough2Viewer.dataobj.GeoStatToolTBSIMFolder;
        jLabel95.setText(Tough2Viewer.dataobj.GeoStatToolTBSIMFolder);
    }
     
    private void addComboBoxToTheTable()
    {
      TableColumn testColumn = jTableVariogramModel.getColumnModel().getColumn(0);
      JComboBox<String> comboBox = new JComboBox<>();
      
      comboBox.addItem("Spherical");
      comboBox.addItem("Exponential");
      
      comboBox.addItem("not implemented");
      comboBox.addItem("not implemented");
      comboBox.addItem("not implemented");
      comboBox.addItem("not implemented");
      testColumn.setCellEditor(new DefaultCellEditor(comboBox));
    }
    
private void read2DVariabilityModelFromFile() {
    try {
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line = reader.readLine();
        if (line == null) return;

        String[] headerParts = line.trim().split("\\s+");
        double nugget = Double.parseDouble(headerParts[0]);
        int n_nested = Integer.parseInt(headerParts[1]);

        // Table model
        DefaultTableModel model = (DefaultTableModel) jTableVariogramModel.getModel();
        model.setRowCount(0); // Clears the table

        // Adds the Nugget row
        model.addRow(new Object[] { "Nugget", nugget, null, null, null });

        // Reads the rows of the nested models
        for (int i = 0; i < n_nested; i++) {
            line = reader.readLine();
            if (line == null) break;

            String[] parts = line.trim().split("\\s+");
            int model_code = Integer.parseInt(parts[0]);
            double sill = Double.parseDouble(parts[1]);
            double range = Double.parseDouble(parts[2]);
            double angle = Double.parseDouble(parts[3]);
            double ratio = Double.parseDouble(parts[4]);
            String[] temp=new String[3];
            temp[0]="";
            temp[1]="Spherical";
            temp[2]="Exponential";            

            model.addRow(new Object[] { temp[model_code], sill, range, angle, ratio });
        }

        reader.close();
    } catch (Exception e) {
        Tough2ViewerPRJ.ErrorReporter.report(e); // For debugging
    }
}
    private void write2DVariabilityModelToFile()
    {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
            int n_rows=jTableVariogramModel.getRowCount();
            int n_nested=n_rows-1;
            double nugget=0.0;
            int model_code=0;
            for(int i=0;i<n_rows;i++)
            {
                String type=(String)jTableVariogramModel.getValueAt(i, 0);
                if(type.contains("Nugget"))
                {
                    nugget=(double)jTableVariogramModel.getValueAt(i, 1);
                }
            }
            writer.write(nugget+" "+n_nested+"\n");
            for(int i=0;i<n_rows;i++)
            {
                String type=(String)jTableVariogramModel.getValueAt(i, 0);
                if(type.contains("Nugget"))
                {
                    continue;
                }else if(type.contains("Spherical"))
                {
                    model_code=1;
                }else if(type.contains("Exponential"))
                {
                    model_code=2;
                }
                double sill=(double)jTableVariogramModel.getValueAt(i, 1);
                double Range=(double)jTableVariogramModel.getValueAt(i, 2);
                double Angle=(double)jTableVariogramModel.getValueAt(i, 3);
                double Ratio=(double)jTableVariogramModel.getValueAt(i, 4);
                writer.write(model_code+" "+sill+" "+Range+" "+Angle+" "+Ratio+"\n");
            }
            writer.close();
        } 
        catch (Exception e)
        {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
        
    }
    private void writeGridParametersToFile()
    {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
            double xmin=Double.parseDouble(jTextField1.getText());
            double ymin=Double.parseDouble(jTextField2.getText());
            double zmin=Double.parseDouble(jTextField15.getText());
            
            double dx=Double.parseDouble(jTextField3.getText());
            double dy=Double.parseDouble(jTextField4.getText());
            double dz=Double.parseDouble(jTextField16.getText());
            
            int nx=Integer.parseInt(jTextField5.getText());
            int ny=Integer.parseInt(jTextField6.getText());
            int nz=Integer.parseInt(jTextField17.getText());
           
            writer.write(xmin+" "+ymin+" "+zmin+"\n");
            writer.write(dx+" "+dy+" "+dz+"\n");
            writer.write(nx+" "+ny+" "+nz+"\n");
            writer.close();
        } 
        catch (Exception e)
        {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }
        
    }
    private void readGridParametersFromFile() {
    try {
        BufferedReader reader = new BufferedReader(new FileReader(filename));

        // Row 1: xmin ymin zmin
        String[] line1 = reader.readLine().trim().split("\\s+");
        double xmin = Double.parseDouble(line1[0]);
        double ymin = Double.parseDouble(line1[1]);
        double zmin = Double.parseDouble(line1[2]);

        // Row 2: dx dy dz
        String[] line2 = reader.readLine().trim().split("\\s+");
        double dx = Double.parseDouble(line2[0]);
        double dy = Double.parseDouble(line2[1]);
        double dz = Double.parseDouble(line2[2]);

        // Row 3: nx ny nz
        String[] line3 = reader.readLine().trim().split("\\s+");
        int nx = Integer.parseInt(line3[0]);
        int ny = Integer.parseInt(line3[1]);
        int nz = Integer.parseInt(line3[2]);

        reader.close();

        // Assigns the values to the text fields
        jTextField1.setText(String.valueOf(xmin));
        jTextField2.setText(String.valueOf(ymin));
        jTextField15.setText(String.valueOf(zmin));
        jTextField3.setText(String.valueOf(dx));
        jTextField4.setText(String.valueOf(dy));
        jTextField16.setText(String.valueOf(dz));  
        jTextField5.setText(String.valueOf(nx));
        jTextField6.setText(String.valueOf(ny));
        jTextField17.setText(String.valueOf(nz));

    } catch (Exception e) {
        Tough2ViewerPRJ.ErrorReporter.report(e); // useful for debugging
    }
}
    private void Update_and_WriteParameterDataToFIle()
    {
        SgsimParameters =new SgsimPar();
        SgsimParameters.xmn=Double.parseDouble(jTextField1.getText());
        SgsimParameters.ymn=Double.parseDouble(jTextField2.getText());
        SgsimParameters.zmn=Double.parseDouble(jTextField15.getText());
        SgsimParameters.xsiz=Double.parseDouble(jTextField3.getText());
        SgsimParameters.ysiz=Double.parseDouble(jTextField4.getText());
        SgsimParameters.zsiz=Double.parseDouble(jTextField16.getText());
        SgsimParameters.nx=Integer.parseInt(jTextField5.getText());
        SgsimParameters.ny=Integer.parseInt(jTextField6.getText());
        SgsimParameters.nz=Integer.parseInt(jTextField17.getText());
        
        SgsimParameters.AbsolutePath=jTextField20.getText();
        SgsimParameters.datafl=jTextField56.getText();
        String[] parts=jTextField21.getText().trim().split("\\s+");
        SgsimParameters.ixl = Integer.parseInt(parts[0]);
        SgsimParameters.iyl = Integer.parseInt(parts[1]);
        SgsimParameters.izl = Integer.parseInt(parts[2]);
        SgsimParameters.ivrl = Integer.parseInt(parts[3]);
        SgsimParameters.iwt = Integer.parseInt(parts[4]);
        SgsimParameters.isecvr = Integer.parseInt(parts[5]);
        SgsimParameters.tmin=Double.parseDouble(jTextField22.getText());
        SgsimParameters.tmax=Double.parseDouble(jTextField23.getText());
        SgsimParameters.itrans=0;
        if(jCheckBox1.isSelected())SgsimParameters.itrans=1;
        SgsimParameters.transfl=jTextField24.getText();
        SgsimParameters.ismooth=0;
        if(jCheckBox2.isSelected())SgsimParameters.ismooth=1;
        SgsimParameters.smthfl=jTextField25.getText();
        parts=jTextField26.getText().trim().split("\\s+");
        SgsimParameters.isvr = Integer.parseInt(parts[0]);
        SgsimParameters.iswt = Integer.parseInt(parts[1]);
        SgsimParameters.zmin=Double.parseDouble(jTextField27.getText());
        SgsimParameters.zmax=Double.parseDouble(jTextField28.getText());
        SgsimParameters.ltail=Integer.parseInt(jTextField29.getText());
        SgsimParameters.ltpar=Double.parseDouble(jTextField31.getText());
        SgsimParameters.utail=Integer.parseInt(jTextField30.getText());
        SgsimParameters.utpar=Double.parseDouble(jTextField32.getText());
        SgsimParameters.idbg=Integer.parseInt(jTextField33.getText());
        SgsimParameters.dbgfl=jTextField34.getText();
        SgsimParameters.outfl=jTextField35.getText();
        SgsimParameters.nsim=Integer.parseInt(jTextField36.getText());
        SgsimParameters.seedNumber=Integer.parseInt(jTextField37.getText());
        SgsimParameters.ndmin=Integer.parseInt(jTextField38.getText());
        SgsimParameters.ndmax=Integer.parseInt(jTextField39.getText());
        SgsimParameters.nodmax=Integer.parseInt(jTextField40.getText());
        SgsimParameters.sstrat=0;
        if(jCheckBox3.isSelected())SgsimParameters.sstrat=1;
        SgsimParameters.mults=Integer.parseInt(jTextField41.getText());
        SgsimParameters.nmult=Integer.parseInt(jTextField42.getText());
        SgsimParameters.noct=Integer.parseInt(jTextField43.getText());
        SgsimParameters.radius=Double.parseDouble(jTextField44.getText());
        SgsimParameters.radius1=Double.parseDouble(jTextField45.getText());
        SgsimParameters.radius2=Double.parseDouble(jTextField46.getText());
        SgsimParameters.radsqd = SgsimParameters.radius * SgsimParameters.radius;
        SgsimParameters.sanis1 = SgsimParameters.radius1 / SgsimParameters.radius;
        SgsimParameters.sanis2 = SgsimParameters.radius2 / SgsimParameters.radius;
        SgsimParameters.sang1=Double.parseDouble(jTextField47.getText());
        SgsimParameters.sang2=Double.parseDouble(jTextField48.getText());
        SgsimParameters.sang3=Double.parseDouble(jTextField49.getText());
        SgsimParameters.ktype=Integer.parseInt(jTextField50.getText());
        SgsimParameters.colocorr=Double.parseDouble(jTextField51.getText());
        SgsimParameters.varred=Double.parseDouble(jTextField52.getText());
        SgsimParameters.lvmfl=jTextField53.getText();
        SgsimParameters.icollvm=Integer.parseInt(jTextField54.getText());
        SgsimParameters.nst=jComboBox1.getSelectedIndex()+1;
        SgsimParameters.c0[0] = Double.parseDouble(jTextField55.getText());
        int n_rows=jTable1.getRowCount();
        SgsimParameters.it=new int[n_rows];
        SgsimParameters.cc=new double[n_rows];
        SgsimParameters.ang1=new double[n_rows];
        SgsimParameters.ang2=new double[n_rows];
        SgsimParameters.ang3=new double[n_rows];
        SgsimParameters.aa=new double[n_rows];
        SgsimParameters.aa1=new double[n_rows];
        SgsimParameters.aa2=new double[n_rows];
        for(int i=0;i<n_rows;i++)
        {
                String value=(String)jTable1.getValueAt(i, 0);
                SgsimParameters.it[i]=Integer.parseInt(value);
                
                value=(String)jTable1.getValueAt(i, 1);
                SgsimParameters.cc[i]=Double.parseDouble(value);
                
                value=(String)jTable1.getValueAt(i, 2);
                SgsimParameters.ang1[i]=Double.parseDouble(value);
                
                value=(String)jTable1.getValueAt(i, 3);
                SgsimParameters.ang2[i]=Double.parseDouble(value);
                
                value=(String)jTable1.getValueAt(i, 4);
                SgsimParameters.ang3[i]=Double.parseDouble(value);
                
                value=(String)jTable1.getValueAt(i, 5);
                SgsimParameters.aa[i]=Double.parseDouble(value);
                
                value=(String)jTable1.getValueAt(i, 6);
                SgsimParameters.aa1[i]=Double.parseDouble(value);
                
                value=(String)jTable1.getValueAt(i, 7);
                SgsimParameters.aa2[i]=Double.parseDouble(value);
        }
        SgsimParameters.WriteParametersFile();
        
    }
    public void GetTBSIM_parametersFromGUI(TBSIM myTBSIM) {
        
        myTBSIM.scattered=jRadioButton2.isSelected();
        myTBSIM.fileWithCoordinates=jTextField64.getText();
        myTBSIM.fileWithCondiotiningData=jTextField96.getText();
        myTBSIM.conditioned=jRadioButton4.isSelected();
        String CoordColumns=jTextField65.getText();
        String[] parts = CoordColumns.trim().split("\\s+");
        myTBSIM.coord_colx=Integer.parseInt(parts[0]);
        myTBSIM.coord_coly=Integer.parseInt(parts[1]);
        myTBSIM.coord_colz=Integer.parseInt(parts[2]);
        String BlocksPartitioning=jTextField66.getText();
        parts = BlocksPartitioning.trim().split("\\s+");
        int n_block_subs_x=Integer.parseInt(parts[0]);
        int n_block_subs_y=Integer.parseInt(parts[1]);
        int n_block_subs_z=Integer.parseInt(parts[2]);
        myTBSIM.nd[0]=n_block_subs_x;
        myTBSIM.nd[1]=n_block_subs_y;
        myTBSIM.nd[2]=n_block_subs_z;
        parts = jTextField97.getText().trim().split("\\s+");
        if (parts.length >= 3) {
            try {
                myTBSIM.nst_coord_colx = Integer.parseInt(parts[0]);
                myTBSIM.nst_coord_coly = Integer.parseInt(parts[1]);
                myTBSIM.nst_coord_colz = Integer.parseInt(parts[2]);
            } catch (NumberFormatException ex) {
                // keep the default columns
            }
        }
        String varColumn=jTextField67.getText();
        parts = varColumn.trim().split("\\s+");
        myTBSIM.yvariable_col=Integer.parseInt(parts[0]);
        String minTrimminglimt=jTextField68.getText();
        parts = minTrimminglimt.trim().split("\\s+");
        myTBSIM.limits[0]=Double.parseDouble(parts[0]);
        String maxTrimminglimt=jTextField69.getText();
        parts = maxTrimminglimt.trim().split("\\s+");
        myTBSIM.limits[1]=Double.parseDouble(parts[0]);
        myTBSIM.x0=Double.parseDouble(jTextField1.getText());
        myTBSIM.y0=Double.parseDouble(jTextField2.getText());
        myTBSIM.z0=Double.parseDouble(jTextField15.getText());
        myTBSIM.dx=Double.parseDouble(jTextField3.getText());
        myTBSIM.dy=Double.parseDouble(jTextField4.getText());
        myTBSIM.dz=Double.parseDouble(jTextField16.getText());
        myTBSIM.nx=Integer.parseInt(jTextField5.getText());
        myTBSIM.ny=Integer.parseInt(jTextField6.getText());
        myTBSIM.nz=Integer.parseInt(jTextField17.getText());
        myTBSIM.nscore_transformData=jCheckBox4.isSelected();
        myTBSIM.fileWith_nscore_transorm=jTextField70.getText();
        String min_for_untransformed_variable=jTextField71.getText();
        parts = min_for_untransformed_variable.trim().split("\\s+");
        myTBSIM.zmin=Double.parseDouble(parts[0]);
        String max_for_untransformed_variable=jTextField72.getText();
        parts = max_for_untransformed_variable.trim().split("\\s+");
        myTBSIM.zmax=Double.parseDouble(parts[0]);
        myTBSIM.tail[0]=(int)Double.parseDouble(jTextField73.getText());
        myTBSIM.tail[1]=(int)Double.parseDouble(jTextField74.getText());
        myTBSIM.nrealiz=Integer.parseInt(jTextField75.getText());
        myTBSIM.seed=Integer.parseInt(jTextField76.getText());
        myTBSIM.radius[0]=Double.parseDouble(jTextField77.getText());
        myTBSIM.radius[1]=Double.parseDouble(jTextField78.getText());
        myTBSIM.radius[2]=Double.parseDouble(jTextField79.getText());
        myTBSIM.angles[0]=Double.parseDouble(jTextField80.getText());
        myTBSIM.angles[1]=Double.parseDouble(jTextField81.getText());
        myTBSIM.angles[2]=Double.parseDouble(jTextField82.getText());
        if(jCheckBox5.isSelected()){
            myTBSIM.octant=1;
        }else{
            myTBSIM.octant=0;
        }
        String ndata_str=jTextField83.getText();//optimal number of data per octant (if octant=1) or in total (if 0)
        parts = ndata_str.trim().split("\\s+");
        myTBSIM.ndata=Integer.parseInt(ndata_str);
        myTBSIM.output_filename=jTextField84.getText();
        myTBSIM.nbdecimal=Integer.parseInt(jTextField85.getText());
        if(jCheckBox6.isSelected()){
            myTBSIM.header=1;
        }else{
            myTBSIM.header=0;
        }
        myTBSIM.ntok=Integer.parseInt(jTextField86.getText());
        int n_rows=jTable2.getRowCount();
        myTBSIM.nugget=Double.parseDouble(jTextField87.getText());
        myTBSIM.model=new double[n_rows][7];
        myTBSIM.nlines=new int[n_rows];
        myTBSIM.b=new double[n_rows];
        myTBSIM.cc=new double[n_rows];
        for(int i=0;i<n_rows;i++)
        {
            String value=(String)jTable2.getValueAt(i, 0);
            myTBSIM.model[i][0]=Double.parseDouble(value);
            value=(String)jTable2.getValueAt(i, 1);
            myTBSIM.cc[i]=Double.parseDouble(value);
            
            for(int j=2;j<8;j++){
                value=(String)jTable2.getValueAt(i, j);
                myTBSIM.model[i][j-1]=Double.parseDouble(value);
            }
            value=(String)jTable2.getValueAt(i, 8);
            myTBSIM.b[i]=Double.parseDouble(value);
            value=(String)jTable2.getValueAt(i, 9);
            myTBSIM.nlines[i]=(int)Double.parseDouble(value);
        }  
    }
    public void updateGUIFromTBSIM(TBSIM myTBSIM) {
    // The radio buttons belong to button groups: the one to select must be set explicitly
    jRadioButton1.setSelected(!myTBSIM.scattered);
    jRadioButton2.setSelected(myTBSIM.scattered);
    jRadioButton3.setSelected(!myTBSIM.conditioned);
    jRadioButton4.setSelected(myTBSIM.conditioned);
    jTextField97.setText(myTBSIM.nst_coord_colx + " " + myTBSIM.nst_coord_coly + " " + myTBSIM.nst_coord_colz);
    jTextField64.setText(myTBSIM.fileWithCoordinates);
    jTextField65.setText(myTBSIM.coord_colx + " " + myTBSIM.coord_coly + " " + myTBSIM.coord_colz);
    jTextField66.setText(myTBSIM.nd[0] + " " + myTBSIM.nd[1] + " " + myTBSIM.nd[2]);
    jTextField67.setText(String.valueOf(myTBSIM.yvariable_col));
    jTextField68.setText(String.valueOf(myTBSIM.limits[0]));
    jTextField69.setText(String.valueOf(myTBSIM.limits[1]));

    jTextField1.setText(String.valueOf(myTBSIM.x0));
    jTextField2.setText(String.valueOf(myTBSIM.y0));
    jTextField15.setText(String.valueOf(myTBSIM.z0));
    jTextField3.setText(String.valueOf(myTBSIM.dx));
    jTextField4.setText(String.valueOf(myTBSIM.dy));
    jTextField16.setText(String.valueOf(myTBSIM.dz));
    jTextField5.setText(String.valueOf(myTBSIM.nx));
    jTextField6.setText(String.valueOf(myTBSIM.ny));
    jTextField17.setText(String.valueOf(myTBSIM.nz));

    // The normal score option is not stored in the parameter file: the check box is left as it is
    jTextField70.setText(myTBSIM.fileWith_nscore_transorm);
    jTextField71.setText(String.valueOf(myTBSIM.zmin));
    jTextField72.setText(String.valueOf(myTBSIM.zmax));
    jTextField73.setText(String.valueOf(myTBSIM.tail[0]));
    jTextField74.setText(String.valueOf(myTBSIM.tail[1]));

    jTextField75.setText(String.valueOf(myTBSIM.nrealiz));
    jTextField76.setText(String.valueOf(myTBSIM.seed));
    jTextField77.setText(String.valueOf(myTBSIM.radius[0]));
    jTextField78.setText(String.valueOf(myTBSIM.radius[1]));
    jTextField79.setText(String.valueOf(myTBSIM.radius[2]));
    jTextField80.setText(String.valueOf(myTBSIM.angles[0]));
    jTextField81.setText(String.valueOf(myTBSIM.angles[1]));
    jTextField82.setText(String.valueOf(myTBSIM.angles[2]));

    jCheckBox5.setSelected(myTBSIM.octant == 1);
    jTextField83.setText(String.valueOf(myTBSIM.ndata));
    jTextField84.setText(myTBSIM.output_filename);
    jTextField85.setText(String.valueOf(myTBSIM.nbdecimal));
    jCheckBox6.setSelected(myTBSIM.header == 1);
    jTextField86.setText(String.valueOf(myTBSIM.ntok));
    jTextField87.setText(String.valueOf(myTBSIM.nugget));
    jTextField96.setText(myTBSIM.fileWithCondiotiningData);
    int nst=myTBSIM.model.length;
    if (nst > jComboBox2.getItemCount() - 1) {
        JOptionPane.showMessageDialog(this, "The file has " + nst + " structures: only the first "
                + (jComboBox2.getItemCount() - 1) + " are shown.", "TBSIM parameters", JOptionPane.WARNING_MESSAGE);
        nst = jComboBox2.getItemCount() - 1;
    }
    jComboBox2.setSelectedIndex(nst-1);
    // Update jTable2 with model parameters
    DefaultTableModel modelTable = (DefaultTableModel) jTable2.getModel();
    modelTable.setRowCount(0); // Clear existing rows

    for (int i = 0; i < nst; i++) {
        Object[] row = new Object[10];
        row[0] = String.valueOf((int) myTBSIM.model[i][0]);
        row[1] = String.valueOf(myTBSIM.cc[i]);
        for (int j = 2; j <= 7; j++) {
            row[j] = String.valueOf(myTBSIM.model[i][j - 1]);
        }
        row[8] = String.valueOf(myTBSIM.b[i]);
        row[9] = String.valueOf(myTBSIM.nlines[i]);
        modelTable.addRow(row);
    }
}

     private void update_VarioExperimentalArray2D()
    {
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        double dz=Double.parseDouble(jTextField16.getText());
        int nh=nx/2;
        varioExp_data=new double[nh][4];
        h_array=new double[nh][4];
        VarioExp_npairs=new double[nh][4];
        int[][] h_vect=new int[4][2];
        h_vect[0][0]=1;
        h_vect[0][1]=0;
        h_vect[1][0]=0;
        h_vect[1][1]=1;
        h_vect[2][0]=1;
        h_vect[2][1]=1;
        h_vect[3][0]=-1;
        h_vect[3][1]=1;
        int lag=1;
        
        for(int k=0;k<4;k++)
        {
            for(int i_h=0;i_h<nh;i_h++)
            {
                double dist_x=i_h*dx* h_vect[k][0];
                double dist_y=i_h*dy* h_vect[k][1];
                double h=Math.sqrt(dist_x*dist_x+dist_y*dist_y);
                h_array[i_h][k]=h;
                for(int i=0;i<nx;i++)
                {
                        for(int j=0;j<ny;j++)
                        {
                            

                                double z1=sim_array2D[i][j];
                                int i1=i+i_h*lag*h_vect[k][0];
                                int j1=j+i_h*lag*h_vect[k][1];
                                if(i1>=nx||j1>=ny||i1<0||j1<0)continue;
                                double z2=sim_array2D[i1][j1];
                                double deltaz=(z2-z1)*(z2-z1);
                                varioExp_data[i_h][k]+=deltaz;
                                VarioExp_npairs[i_h][k]++;  
                            
                        }
                }
                varioExp_data[i_h][k]=varioExp_data[i_h][k]/VarioExp_npairs[i_h][k]/2.0;
            }
            
        }
    
    }
    private void update_VarModelArray2D_SpecSim(){
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        int nh=nx/2;
        varioModel_data=new double[nh][4];
        h_array=new double[nh][4];
        //VarioExp_nc=new double[nh][4];
        int[][] h_vect=new int[4][2];
        h_vect[0][0]=1;
        h_vect[0][1]=0;
        h_vect[1][0]=0;
        h_vect[1][1]=1;
        h_vect[2][0]=1;
        h_vect[2][1]=1;
        h_vect[3][0]=-1;
        h_vect[3][1]=1;
        
        varModelSpectral=createVarModel();
        double xmin=Double.parseDouble(jTextField1.getText());
        double ymin=Double.parseDouble(jTextField2.getText());
       
        int seed=Integer.parseInt(jTextField7.getText());
        
        
        SpecSim2 Sim = new SpecSim2();
        Sim.setGridParamters(xmin, ymin, dx, dy, nx, ny);
        Sim.setVarModelParameters(varModelSpectral);
        Sim.setSpecSimParam(seed);
        for(int k=0;k<4;k++)
        {
            for(int i_h=0;i_h<nh;i_h++)
            {
                double dist_x=i_h*dx* h_vect[k][0];
                double dist_y=i_h*dy* h_vect[k][1];
                double h=Math.sqrt(dist_x*dist_x+dist_y*dist_y);
                h_array[i_h][k]=h;
                varioModel_data[i_h][k]=1.0-Sim.computeCovariance2Points(dist_x, dist_y);
                
                
            }
        }
    }
     private void update_VarModelArray2D_TBSim(){
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        int nx=Integer.parseInt(jTextField5.getText());
        int nh=Math.max(10, nx/2);
        TBSIM myTBSIM=new TBSIM();
        GetTBSIM_parametersFromGUI(myTBSIM);
        double[][][] curves=myTBSIM.getVariogramCurves2D(nh, dx, dy);
        h_array=curves[0];
        varioModel_data=curves[1];
    }
    private void update_VarioExperimentalArrayGridded3D()
    {
        int nx=sim_array3D.length;
        int ny=sim_array3D[0].length;
        int nz=sim_array3D[0][0].length;
        
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        double dz=Double.parseDouble(jTextField16.getText());
        int nh=(int)(Math.min(nx,ny)/2.0);
        int n_dir=5;
        varioExp_data=new double[nh][n_dir];
        h_array=new double[nh][n_dir];
        VarioExp_npairs=new double[nh][n_dir];
        int[][] h_vect=new int[n_dir][3];
        h_vect[0][0]=1;//0
        h_vect[0][1]=0;
        h_vect[0][2]=0;
        
        h_vect[1][0]=0;//90
        h_vect[1][1]=1;
        h_vect[1][2]=0;
        
        h_vect[2][0]=1;//45
        h_vect[2][1]=1;
        h_vect[2][2]=0;
        
        h_vect[3][0]=-1;//135
        h_vect[3][1]=1;
        h_vect[3][2]=0;
        
        h_vect[4][0]=0;//vertical
        h_vect[4][1]=0;
        h_vect[4][2]=1;
        int lag=1;
        
        for(int i_dir=0;i_dir<n_dir;i_dir++)
        {
            for(int i_h=0;i_h<nh;i_h++)
            {
                double dist_x=i_h*dx* h_vect[i_dir][0];
                double dist_y=i_h*dy* h_vect[i_dir][1];
                double dist_z=i_h*dz* h_vect[i_dir][2];
                double h=Math.sqrt(dist_x*dist_x+dist_y*dist_y+dist_z*dist_z);
                h_array[i_h][i_dir]=h;
                for(int i=0;i<nx;i++)
                {
                        for(int j=0;j<ny;j++)
                        {
                            for(int k=0;k<nz;k++)
                            {
                                double z1=sim_array3D[i][j][k];
                                int i1=i+i_h*lag*h_vect[i_dir][0];
                                int j1=j+i_h*lag*h_vect[i_dir][1];
                                int k1=k+i_h*lag*h_vect[i_dir][2];
                                if(i1>=nx||j1>=ny||i1<0||j1<0||k1>=nz||k1<0)continue;
                                double z2=sim_array3D[i1][j1][k1];
                                double deltaz=(z2-z1)*(z2-z1);
                                varioExp_data[i_h][i_dir]+=deltaz;
                                VarioExp_npairs[i_h][i_dir]++; 
                            }
                            
                        }
                }
                varioExp_data[i_h][i_dir]=varioExp_data[i_h][i_dir]/VarioExp_npairs[i_h][i_dir]/2.0;
            }
            
        }
    
    }
     private void update_VarioExperimentalArrayScattered3D()
    {
        
        double[] directions = {0, 45, 90, 135};
        int n_lag=10;
        double dx=x_max-x_min;
        double dy=y_max-y_min;
        double dz=z_max-z_min;
        
        double hmax=Math.sqrt(dx*dx+dy*dy)/2.0;
        int n_dir=directions.length;
    
        
        double[][] varz=new double[sim_array_scattered.length][4];
        for(int i = 0; i < sim_array_scattered.length; i++)
        {
            varz[i][0]=simu_coordinates[i][0];
            varz[i][1]=simu_coordinates[i][1];
            varz[i][2]=simu_coordinates[i][2];
            varz[i][3]=sim_array_scattered[i];
        }
        
    // -----------------------------------------
    // 1. Example input data (x, y, z)
    // -----------------------------------------
    

    // -----------------------------------------
    // 2. Variogram parameters
    // -----------------------------------------
   
   

    // Custom horizontal directions (degrees)
    

    // Angular tolerances
    double angTolDeg = 22.5;   // horizontal tolerance
    double vertTolDeg = 10.0;  // vertical tolerance

    // -----------------------------------------
    // 3. Allocate output arrays
    // -----------------------------------------
    

    double[][] varioDir = new double[n_lag][n_dir];
    double[][] hDir     = new double[n_lag][n_dir];
    double[][] npDir    = new double[n_lag][n_dir];

    double[] varioVert  = new double[n_lag];
    double[] hVert      = new double[n_lag];
    double[] npVert     = new double[n_lag];

    double[] vario3D    = new double[n_lag];
    double[] h3D        = new double[n_lag];
    double[] np3D       = new double[n_lag];

    // -----------------------------------------
    // 4. Compute variograms
    // -----------------------------------------
    computeVariogramsOptimized(
            varz,
            n_lag,
            hmax,
            directions,
            angTolDeg,
            vertTolDeg,
            varioDir, hDir, npDir,
            varioVert, hVert, npVert,
            vario3D, h3D, np3D
    );
    varioExp_data=new double[n_lag][n_dir+1];
    h_array=new double[n_lag][n_dir+1];
    VarioExp_npairs=new double[n_lag][n_dir+1];
    for(int i=0;i<n_lag;i++)
    {
        for(int j=0;j<n_dir;j++)
        {
            varioExp_data[i][j]=varioDir[i][j];
            h_array[i][j]=hDir[i][j];
        }
        varioExp_data[i][n_dir]=varioVert[i];
        h_array[i][n_dir]=hVert[i];
    }
    
}
   public void computeVariogramsOptimized(
        double[][] varz,          // [n][3+1] : x, y, z coordinates

        int n_lag,
        double hmax,

        double[] dirDeg,          // custom horizontal directions (degrees)
        double angTolDeg,         // horizontal angular tolerance (degrees)
        double vertTolDeg,        // vertical angular tolerance (degrees)

        // directional variogram
        double[][] varioDir,      // [n_lag][n_dir]
        double[][] hDir,          // [n_lag][n_dir]
        double[][] npDir,         // [n_lag][n_dir]

        // vertical variogram
        double[] varioVert,
        double[] hVert,
        double[] npVert,

        // full 3D omnidirectional variogram
        double[] vario3D,
        double[] h3D,
        double[] np3D
) {

    int n = varz.length;
    int n_dir = dirDeg.length;
    if (n < 2) return;

    // Precompute constants
    final double lagSize = hmax / n_lag;
    final double angTol = Math.toRadians(angTolDeg);
    final double vertTol = Math.toRadians(vertTolDeg);

    // Convert custom directions to radians
    double[] dirAngles = new double[n_dir];
    for (int d = 0; d < n_dir; d++) {
        dirAngles[d] = Math.toRadians(dirDeg[d]);
    }

    // Initialize accumulators
    for (int i = 0; i < n_lag; i++) {
        for (int d = 0; d < n_dir; d++) {
            varioDir[i][d] = 0.0;
            hDir[i][d] = 0.0;
            npDir[i][d] = 0.0;
        }
        varioVert[i] = 0.0;
        hVert[i] = 0.0;
        npVert[i] = 0.0;

        vario3D[i] = 0.0;
        h3D[i] = 0.0;
        np3D[i] = 0.0;
    }

    // ---------------------------------------------------------
    // MAIN LOOP OVER ALL POINT PAIRS
    // ---------------------------------------------------------
    for (int i = 0; i < n; i++) {
        double xi = varz[i][0];
        double yi = varz[i][1];
        double zi = varz[i][2];
        double variable_i=varz[i][3];

        for (int j = i + 1; j < n; j++) {
            double dx = varz[j][0] - xi;
            double dy = varz[j][1] - yi;
            double dz = varz[j][2] - zi;
            double dvar=varz[j][3]-variable_i;
            double hxy2 = dx * dx + dy * dy;
            double hv = Math.abs(dz);

            // Full 3D distance
            double h3dVal = Math.sqrt(hxy2 + hv * hv);
            if (h3dVal > hmax) continue;

            int lag3D = (int) (h3dVal / lagSize);
            if (lag3D >= n_lag) continue;

            double gamma = 0.5 * dvar*dvar;

            // ---------------------------------------------------------
            // 1) FULL 3D OMNIDIRECTIONAL VARIOGRAM
            // ---------------------------------------------------------
            vario3D[lag3D] += gamma;
            h3D[lag3D] += h3dVal;
            np3D[lag3D] += 1.0;

            // ---------------------------------------------------------
            // 2) VERTICAL VARIOGRAM (with vertical tolerance)
            // ---------------------------------------------------------
            if (hv > 0.0) {
                double hxy = Math.sqrt(hxy2);
                double phiVert = Math.atan2(hxy, hv); // angle from vertical

                if (phiVert <= vertTol) {
                    int lagV = (int) (hv / lagSize);
                    if (lagV < n_lag) {
                        varioVert[lagV] += gamma;
                        hVert[lagV] += hv;
                        npVert[lagV] += 1.0;
                    }
                }
            }

            // ---------------------------------------------------------
            // 3) DIRECTIONAL 3D VARIOGRAM
            // ---------------------------------------------------------
            if (hxy2 == 0.0) continue; // purely vertical → no horizontal direction

            double hxy = Math.sqrt(hxy2);

            // vertical inclination relative to horizontal plane
            double thetaVert = Math.atan2(hv, hxy);
            if (thetaVert > vertTol) continue;

            // horizontal azimuth angle in [0, π]
            double angle = Math.atan2(dy, dx);
            if (angle < 0.0) angle += Math.PI;

            // assign to all compatible custom directions
            for (int d = 0; d < n_dir; d++) {
                double diff = Math.abs(angle - dirAngles[d]);

                // handle wrap-around at 0°/180°
                if (diff > Math.PI * 0.5) diff = Math.PI - diff;

                if (diff <= angTol) {
                    varioDir[lag3D][d] += gamma;
                    hDir[lag3D][d] += h3dVal;
                    npDir[lag3D][d] += 1.0;
                }
            }
        }
    }

    // ---------------------------------------------------------
    // NORMALIZATION
    // ---------------------------------------------------------

    // Directional variogram
    for (int i = 0; i < n_lag; i++) {
        for (int d = 0; d < n_dir; d++) {
            double np = npDir[i][d];
            if (np > 0.0) {
                varioDir[i][d] /= np;
                hDir[i][d] /= np;
            } else {
                varioDir[i][d] = Double.NaN;
                hDir[i][d] = Double.NaN;
            }
        }
    }

    // Vertical variogram
    for (int i = 0; i < n_lag; i++) {
        double np = npVert[i];
        if (np > 0.0) {
            varioVert[i] /= np;
            hVert[i] /= np;
        } else {
            varioVert[i] = Double.NaN;
            hVert[i] = Double.NaN;
        }
    }

    // 3D omnidirectional variogram
    for (int i = 0; i < n_lag; i++) {
        double np = np3D[i];
        if (np > 0.0) {
            vario3D[i] /= np;
            h3D[i] /= np;
        } else {
            vario3D[i] = Double.NaN;
            h3D[i] = Double.NaN;
        }
    }
}


    private void update_chart_Histo_2D(JPanel graphPanel)
    {
        double min_sim=+1e20;
        double max_sim=-1e20;
        double mean=0.0;
        double variance=0.0;
        int nx=sim_array2D.length;
        int ny=sim_array2D[0].length;
        for(int i=0;i<sim_array2D.length;i++)
        {
            for(int j=0;j<sim_array2D[0].length;j++)
            {
                min_sim=Math.min(min_sim,sim_array2D[i][j]);
                max_sim=Math.max(max_sim, sim_array2D[i][j]);
                mean+=sim_array2D[i][j];
                variance+=sim_array2D[i][j]*sim_array2D[i][j];
            }
        }
        mean=mean/(nx*ny);
        variance=variance/(nx*ny)-mean*mean;
        int n_class=20;
        double[] frequency=new double[n_class];
        double[] classes=new double[n_class];
        for(int i=0;i<sim_array2D.length;i++)
        {
            for(int j=0;j<sim_array2D[0].length;j++)
            {
                int index_class=(int)((sim_array2D[i][j]-min_sim)/(max_sim-min_sim)*(double)(n_class-1));
                frequency[index_class]++;
                
            }
        }
        for(int i=0;i<n_class;i++)
        {
            frequency[i]=frequency[i]/((double)nx*ny);
            classes[i]=(double)i*(max_sim-min_sim)/(double)(n_class-1)+min_sim;
        }
        JFreeChart chartHisto = getHistogramChart("Histogram", frequency,classes);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chartHisto);
        panelchart1.setSize(jPanel9.getSize());
        panelchart1.setVisible(true);
        graphPanel.removeAll();
        graphPanel.repaint();
        graphPanel.add(panelchart1, BorderLayout.CENTER);
        graphPanel.setVisible(true);
        graphPanel.getParent().validate();
        graphPanel.repaint();
        
    }
    private void update_Statistics_Table(JTable myTable)
    {
    
    
    }
    
    
    
    private void update_chart_Histo_3D(JPanel graphPanel)
    {
        double min_sim=+1e20;
        double max_sim=-1e20;
        double mean=0.0;
        double variance=0.0;
        int n_class=20;
        double[] frequency=new double[n_class];
        double[] classes=new double[n_class];
        if(!scattered)
        {
            int nx=sim_array3D.length;
            int ny=sim_array3D[0].length;
            int nz=sim_array3D[0][0].length;
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    for(int k=0;k<nz;k++)
                    {
                        min_sim=Math.min(min_sim,sim_array3D[i][j][k]);
                        max_sim=Math.max(max_sim, sim_array3D[i][j][k]);
                        mean+=sim_array3D[i][j][k];
                        variance+=sim_array3D[i][j][k]*sim_array3D[i][j][k];
                    }
                }
            }
            mean=mean/(nx*ny*nz);
            variance=variance/(nx*ny*nz)-mean*mean;
            
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    for(int k=0;k<nz;k++)
                    {
                        int index_class=(int)((sim_array3D[i][j][k]-min_sim)/(max_sim-min_sim)*(double)(n_class-1));
                        frequency[index_class]++;
                    }

                }
            }
            for(int i=0;i<n_class;i++)
            {
                frequency[i]=frequency[i]/((double)nx*ny*nz);
                classes[i]=(double)i*(max_sim-min_sim)/(double)(n_class-1)+min_sim;
            }    
        }else{
            int n_points=sim_array_scattered.length;
            for(int i=0;i<n_points;i++)
            {
                min_sim=Math.min(min_sim,sim_array_scattered[i]);
                max_sim=Math.max(max_sim, sim_array_scattered[i]);
                mean+=sim_array_scattered[i];
                variance+=sim_array_scattered[i]*sim_array_scattered[i];
            
            }
            mean=mean/(n_points);
            variance=variance/(n_points)-mean*mean;
            for(int i=0;i<n_points;i++)
            {
                int index_class=(int)((sim_array_scattered[i]-min_sim)/(max_sim-min_sim)*(double)(n_class-1));
                frequency[index_class]++;
            }
            for(int i=0;i<n_class;i++)
            {
                frequency[i]=frequency[i]/((double)n_points);
                classes[i]=(double)i*(max_sim-min_sim)/(double)(n_class-1)+min_sim;
            }    
            
            
        }
        
        JFreeChart chartHisto = getHistogramChart("Histogram", frequency,classes);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chartHisto);
        panelchart1.setSize(graphPanel.getSize());
        panelchart1.setVisible(true);
        graphPanel.removeAll();
        graphPanel.repaint();
        graphPanel.add(panelchart1, BorderLayout.CENTER);
        graphPanel.setVisible(true);
        graphPanel.getParent().validate();
        graphPanel.repaint();
        
    }
    private void update_chart_Histo_3D_scattered(JPanel graphPanel)
    {
        double min_sim=+1e20;
        double max_sim=-1e20;
        double mean=0.0;
        double variance=0.0;
        int n_points=sim_array_scattered.length;
        for(int i=0;i<n_points;i++)
        {
            
            min_sim=Math.min(min_sim,sim_array_scattered[i]);
            max_sim=Math.max(max_sim, sim_array_scattered[i]);
            mean+=sim_array_scattered[i];
            variance+=sim_array_scattered[i]*sim_array_scattered[i];
           
        }
        mean=mean/(n_points);
        variance=variance/(n_points)-mean*mean;
        int n_class=20;
        double[] frequency=new double[n_class];
        double[] classes=new double[n_class];
        for(int i=0;i<n_points;i++)
        {
            
                    int index_class=(int)((sim_array_scattered[i]-min_sim)/(max_sim-min_sim)*(double)(n_class-1));
                    frequency[index_class]++;
               
        }
        for(int i=0;i<n_class;i++)
        {
            frequency[i]=frequency[i]/((double)n_points);
            classes[i]=(double)i*(max_sim-min_sim)/(double)(n_class-1)+min_sim;
        }
        JFreeChart chartHisto = getHistogramChart("Histogram", frequency,classes);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chartHisto);
        panelchart1.setSize(graphPanel.getSize());
        panelchart1.setVisible(true);
        graphPanel.removeAll();
        graphPanel.repaint();
        graphPanel.add(panelchart1, BorderLayout.CENTER);
        graphPanel.setVisible(true);
        graphPanel.getParent().validate();
        graphPanel.repaint();
        
    }
    private static JFreeChart getHistogramChart(String name, double[] dataArray,double[] classes1)
    {
        String plotTitle = name;
        String xAxisLabel = "Class";
        String yAxis = "Frequency";
        PlotOrientation orientation = PlotOrientation.VERTICAL;

        DefaultCategoryDataset dataSet = new DefaultCategoryDataset();
        for (int i = 0; i < dataArray.length; i++)
        {
            
            dataSet.addValue(dataArray[i], (Integer) 0, Double.toString(classes1[i]));
        }
        boolean show = true;
        boolean toolTips = false;
        boolean urls = false;
        JFreeChart chart = ChartFactory.createBarChart(plotTitle, xAxisLabel,
            yAxis, dataSet, orientation, show, toolTips, urls);
        chart.setBackgroundPaint(Color.WHITE);

        // Set a very small font for the labels, and rotate them...
        CategoryPlot plot = chart.getCategoryPlot();
        CategoryAxis domainAxis = plot.getDomainAxis();
        domainAxis.setTickLabelFont(new Font("Dialog", Font.PLAIN, 12));
        domainAxis.setCategoryLabelPositions(CategoryLabelPositions.UP_90);

        return chart;
    
    }
    private void update_chart_map(javax.swing.JPanel myPanel)
    {
        String Title="";
        int n_series=1;
        JFreeChart chart_map;
        XYSeries[] series = new XYSeries[n_series];
        series[0] = new XYSeries("borders");
        String VariableXName = "X";
        String VariableYName = "Y";
        double xmin=Double.parseDouble(jTextField1.getText());
        double ymin=Double.parseDouble(jTextField2.getText());
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        series[0].add(xmin, ymin);
        series[0].add(xmin+nx*dx, ymin);
        series[0].add(xmin+nx*dx, ymin+dy*ny);
        series[0].add(xmin, ymin+dy*ny);
        series[0].add(xmin, ymin);
         XYSeriesCollection dataset_var1 = new XYSeriesCollection();
//        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        XYSeriesCollection dataset = new XYSeriesCollection();
        for (int i = 0; i < n_series; i++) {
            dataset.addSeries(series[i]);
        }
        dataset_var1.addSeries(series[0]);
//        dataset_var2.addSeries(series[1]);
        chart_map = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);

        XYPlot plot = chart_map.getXYPlot();
//        plot.setDataset(1, dataset_var2);
        
        NumberAxis rangeAxis = (NumberAxis) plot.getRangeAxis();

// Set the Y-axis range from 0 to 100
        rangeAxis.setRange(ymin, ymin+dy*ny);
        NumberAxis XAxis = (NumberAxis) plot.getDomainAxis();
        XAxis.setRange(xmin, xmin+dx*nx);
        plot.setBackgroundImage(createImageBackGround()); 
        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;
        Shape myNewShape = new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height);
        for (int i = 0; i < n_series ; i++) {
            renderer1.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer1.setSeriesShape(i, myNewShape);
            renderer1.setSeriesLinesVisible(i, true);
            renderer1.setSeriesShapesVisible(i, true);
        }
        
//        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
//        for (int i = 0; i < n_series ; i++) {
//            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
//            renderer2.setSeriesShape(i, myNewShape);
//            renderer2.setSeriesLinesVisible(i, true);
//            renderer2.setSeriesShapesVisible(i, true);
//        }
        
        plot.setRenderer(0,renderer1);
//        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(1, Color.blue); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(2, Color.green); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(3, Color.YELLOW); 
//        plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
//        plot.getRendererForDataset(plot.getDataset(2)).setSeriesPaint(0, Color.green); 
//        plot.getRendererForDataset(plot.getDataset(3)).setSeriesPaint(0, Color.YELLOW);
        
        
        //renderer.setSeries
        plot.setDomainGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        plot.setRangeGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        BasicStroke theGridLineStroke = (BasicStroke) plot.getDomainGridlineStroke();
        float linewidth = theGridLineStroke.getLineWidth();
        linewidth = linewidth * Tough2Viewer.dataobj.GridAxisThickness;
        float[] theDashArray = theGridLineStroke.getDashArray();

        for (int i = 0; i < theDashArray.length; i++) {
            theDashArray[i] = theDashArray[i] * Tough2Viewer.dataobj.StretchDashlines;
        }

        int cap = theGridLineStroke.getEndCap();
        int join = theGridLineStroke.getLineJoin();
        float miterlimit = theGridLineStroke.getMiterLimit();
        float dashphase = theGridLineStroke.getDashPhase();
        BasicStroke myGridLineStroke = new BasicStroke(linewidth, cap, join, miterlimit, theDashArray, dashphase);
        float offset = Tough2Viewer.dataobj.GridOffSet;
        plot.setAxisOffset(new RectangleInsets(offset, offset, offset, offset));
        plot.setDomainGridlineStroke(myGridLineStroke);
        plot.setRangeGridlineStroke(myGridLineStroke);
        plot.setBackgroundPaint(Tough2Viewer.dataobj.PlotAreaColor);
        //
        //
//        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
//        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
//        plot.mapDatasetToRangeAxis(1, 1);
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_map);
        panelchart1.setSize(myPanel.getSize());
        panelchart1.setVisible(true);
        myPanel.removeAll();
        myPanel.repaint();
        myPanel.add(panelchart1, BorderLayout.CENTER);
        myPanel.setVisible(true);
        myPanel.getParent().validate();
        myPanel.repaint();
    }
    
    /** Reads the nugget and the nested structures of the SGSIM variogram table (jTable1) from the GUI. */
    private SgsimPar readSgsimVariogramFromGUI() {
        SgsimPar sp = new SgsimPar();
        int n_rows = jTable1.getRowCount();
        sp.nst = n_rows;
        sp.c0[0] = Double.parseDouble(jTextField55.getText().trim());
        sp.it = new int[n_rows];
        sp.cc = new double[n_rows];
        sp.ang1 = new double[n_rows];
        sp.ang2 = new double[n_rows];
        sp.ang3 = new double[n_rows];
        sp.aa = new double[n_rows];
        sp.aa1 = new double[n_rows];
        sp.aa2 = new double[n_rows];
        for (int i = 0; i < n_rows; i++) {
            sp.it[i] = (int) Math.round(Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 0)).trim()));
            sp.cc[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 1)).trim());
            sp.ang1[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 2)).trim());
            sp.ang2[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 3)).trim());
            sp.ang3[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 4)).trim());
            sp.aa[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 5)).trim());
            sp.aa1[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 6)).trim());
            sp.aa2[i] = Double.parseDouble(String.valueOf(jTable1.getValueAt(i, 7)).trim());
            if (sp.aa[i] <= 0.0 || sp.aa1[i] <= 0.0 || sp.aa2[i] <= 0.0) {
                throw new IllegalArgumentException("The ranges of structure " + (i + 1) + " must be greater than zero.");
            }
        }
        return sp;
    }

    /**
     * Draws in the given panel the variogram model defined by the table jTable1 (3D Gaussian
     * simulation, SGSIM) along the x, y and z axes. To be called by the "Update graph" button.
     */
    public void updateVariogramModelSGSIM(javax.swing.JPanel targetPanel) {
        try {
            SgsimPar sp = readSgsimVariogramFromGUI();
            double dx = Double.parseDouble(jTextField3.getText().trim());
            double dy = Double.parseDouble(jTextField4.getText().trim());
            double dz = Double.parseDouble(jTextField16.getText().trim());
            int nx = Integer.parseInt(jTextField5.getText().trim());
            int ny = Integer.parseInt(jTextField6.getText().trim());
            int nz = Integer.parseInt(jTextField17.getText().trim());
            // enough lags to reach the largest range of the model along every axis
            double maxRange = 0.0;
            for (int i = 0; i < sp.nst; i++) {
                maxRange = Math.max(maxRange, Math.max(sp.aa[i], Math.max(sp.aa1[i], sp.aa2[i])));
            }
            int nh = Math.max(10, Math.max(nx, Math.max(ny, nz)) / 2);
            double minCell = Math.max(1.0e-9, Math.min(dx, Math.min(dy, dz)));
            nh = (int) Math.min(500, Math.max(nh, Math.ceil(1.2 * maxRange / minCell) + 1));
            double[][][] curves = sp.getVariogramCurves3D(nh, dx, dy, dz);
            update_chart_Vario(curves[1], curves[0], new String[]{"Gamma_x", "Gamma_y", "Gamma_z"}, targetPanel);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "The variogram model cannot be drawn.\nCheck the nugget, the cell sizes and the variogram table.\n" + ex.getMessage(),
                    "Variogram model", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void update_chart_Vario_2D(double[][] variogram,double[][] h,javax.swing.JPanel myPanel)
    {
        update_chart_Vario(variogram, h, new String[]{"Gamma_0", "Gamma_90", "Gamma_45", "Gamma_135"}, myPanel);
    }

    /** Draws one variogram curve per column of the arrays h and variogram in the panel. */
    private void update_chart_Vario(double[][] variogram,double[][] h,String[] names,javax.swing.JPanel myPanel)
    {
        JFreeChart chart_Vario;
        int n_series = names.length;
        XYSeries[] series = new XYSeries[n_series];
        for (int i = 0; i < n_series; i++) {
            series[i] = new XYSeries(names[i]);
        }
        
        String VariableXName = "h";
        String VariableYName = "Gamma";
//        String VariableY1Name = "Gamma";
        String Title = "Variogram";
        
        int n_points=variogram.length;
        for(int j=0;j<n_series;j++){
            for(int i=0;i<n_points;i++)
            {
                double h1=h[i][j];
                double gamma=variogram[i][j];
                series[j].add(h1, gamma);
                
            }
        }
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
//        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        XYSeriesCollection dataset = new XYSeriesCollection();
        for (int i = 0; i < n_series; i++) {
            dataset.addSeries(series[i]);
        }
        dataset_var1.addSeries(series[0]);
//        dataset_var2.addSeries(series[1]);
        chart_Vario = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);

        XYPlot plot = chart_Vario.getXYPlot();
//        plot.setDataset(1, dataset_var2);
        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;
        Shape myNewShape = new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height);
        for (int i = 0; i < n_series ; i++) {
            renderer1.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer1.setSeriesShape(i, myNewShape);
            renderer1.setSeriesLinesVisible(i, true);
            renderer1.setSeriesShapesVisible(i, true);
        }
        
//        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
//        for (int i = 0; i < n_series ; i++) {
//            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
//            renderer2.setSeriesShape(i, myNewShape);
//            renderer2.setSeriesLinesVisible(i, true);
//            renderer2.setSeriesShapesVisible(i, true);
//        }
        
        plot.setRenderer(0,renderer1);
//        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(1, Color.blue); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(2, Color.green); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(3, Color.YELLOW); 
//        plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
//        plot.getRendererForDataset(plot.getDataset(2)).setSeriesPaint(0, Color.green); 
//        plot.getRendererForDataset(plot.getDataset(3)).setSeriesPaint(0, Color.YELLOW);
        
        
        //renderer.setSeries
        plot.setDomainGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        plot.setRangeGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        BasicStroke theGridLineStroke = (BasicStroke) plot.getDomainGridlineStroke();
        float linewidth = theGridLineStroke.getLineWidth();
        linewidth = linewidth * Tough2Viewer.dataobj.GridAxisThickness;
        float[] theDashArray = theGridLineStroke.getDashArray();

        for (int i = 0; i < theDashArray.length; i++) {
            theDashArray[i] = theDashArray[i] * Tough2Viewer.dataobj.StretchDashlines;
        }

        int cap = theGridLineStroke.getEndCap();
        int join = theGridLineStroke.getLineJoin();
        float miterlimit = theGridLineStroke.getMiterLimit();
        float dashphase = theGridLineStroke.getDashPhase();
        BasicStroke myGridLineStroke = new BasicStroke(linewidth, cap, join, miterlimit, theDashArray, dashphase);
        float offset = Tough2Viewer.dataobj.GridOffSet;
        plot.setAxisOffset(new RectangleInsets(offset, offset, offset, offset));
        plot.setDomainGridlineStroke(myGridLineStroke);
        plot.setRangeGridlineStroke(myGridLineStroke);
        plot.setBackgroundPaint(Tough2Viewer.dataobj.PlotAreaColor);
        //
        //
//        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
//        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
//        plot.mapDatasetToRangeAxis(1, 1);
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_Vario);
        panelchart1.setSize(myPanel.getSize());
        panelchart1.setVisible(true);
        myPanel.removeAll();
        if (!(myPanel.getLayout() instanceof BorderLayout)) {
            // some panels are created empty with a GroupLayout (NetBeans): the chart needs a BorderLayout
            myPanel.setLayout(new BorderLayout());
        }
        myPanel.add(panelchart1, BorderLayout.CENTER);
        myPanel.setVisible(true);
        myPanel.revalidate();
        myPanel.repaint();
        myPanel.getParent().validate();
        myPanel.repaint();
    }
    private void update_chart_Vario_3D(double[][] variogram,double[][] h,javax.swing.JPanel myPanel)
    {
        JFreeChart chart_Vario;
        int n_series = 5;
        XYSeries[] series = new XYSeries[n_series];
        series[0] = new XYSeries("Gamma_0");
        series[1] = new XYSeries("Gamma_90");
        series[2] = new XYSeries("Gamma_45");
        series[3] = new XYSeries("Gamma_135");
        series[4] = new XYSeries("Gamma_Z");
        String VariableXName = "h";
        String VariableYName = "Gamma";
        String Title = "Variogram";
        int n_points=variogram.length;
        for(int j=0;j<n_series;j++){
            for(int i=0;i<n_points;i++)
            {
                double h1=h[i][j];
                double gamma=variogram[i][j];
                series[j].add(h1, gamma);
                
            }
        }
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset = new XYSeriesCollection();
        for (int i = 0; i < n_series; i++) {
            dataset.addSeries(series[i]);
        }
        dataset_var1.addSeries(series[0]);
        chart_Vario = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);

        XYPlot plot = chart_Vario.getXYPlot();
        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;
        Shape myNewShape = new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height);
        for (int i = 0; i < n_series ; i++) {
            renderer1.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer1.setSeriesShape(i, myNewShape);
            renderer1.setSeriesLinesVisible(i, true);
            renderer1.setSeriesShapesVisible(i, true);
        }
        
        plot.setRenderer(0,renderer1);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(1, Color.blue); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(2, Color.green); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(3, Color.YELLOW); 
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(4, Color.black);
        plot.setDomainGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        plot.setRangeGridlinePaint(Tough2Viewer.dataobj.GridAxisColor);
        BasicStroke theGridLineStroke = (BasicStroke) plot.getDomainGridlineStroke();
        float linewidth = theGridLineStroke.getLineWidth();
        linewidth = linewidth * Tough2Viewer.dataobj.GridAxisThickness;
        float[] theDashArray = theGridLineStroke.getDashArray();

        for (int i = 0; i < theDashArray.length; i++) {
            theDashArray[i] = theDashArray[i] * Tough2Viewer.dataobj.StretchDashlines;
        }

        int cap = theGridLineStroke.getEndCap();
        int join = theGridLineStroke.getLineJoin();
        float miterlimit = theGridLineStroke.getMiterLimit();
        float dashphase = theGridLineStroke.getDashPhase();
        BasicStroke myGridLineStroke = new BasicStroke(linewidth, cap, join, miterlimit, theDashArray, dashphase);
        float offset = Tough2Viewer.dataobj.GridOffSet;
        plot.setAxisOffset(new RectangleInsets(offset, offset, offset, offset));
        plot.setDomainGridlineStroke(myGridLineStroke);
        plot.setRangeGridlineStroke(myGridLineStroke);
        plot.setBackgroundPaint(Tough2Viewer.dataobj.PlotAreaColor);
        plot.mapDatasetToRangeAxis(0, 0);
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_Vario);
        panelchart1.setSize(myPanel.getSize());
        panelchart1.setVisible(true);
        myPanel.removeAll();
        myPanel.repaint();
        myPanel.add(panelchart1, BorderLayout.CENTER);
        myPanel.setVisible(true);
        myPanel.getParent().validate();
        myPanel.repaint();
    }
    private BufferedImage createImageBackGround() {
        int nx=sim_array2D.length;
        int ny=sim_array2D[0].length;
        int pixelsize=10;
        BufferedImage img;
        img = new BufferedImage(nx*pixelsize, ny*pixelsize, BufferedImage.TYPE_INT_RGB);
        
        img.createGraphics();
        Graphics2D g = (Graphics2D) img.getGraphics();
        g.setColor(Tough2Viewer.dataobj.PlotAreaColor);
        g.fillRect(0, 0, nx*pixelsize, ny*pixelsize);
        double min_sim=1e20;
        double max_sim=-1e20;
        
        for(int i=0;i<sim_array2D.length;i++)
        {
            for(int j=0;j<sim_array2D[0].length;j++)
            {
                min_sim=Math.min(min_sim,sim_array2D[i][j]);
                max_sim=Math.max(max_sim, sim_array2D[i][j]);
               
            }
        }
        for(int i=0;i<sim_array2D.length;i++)
        {
            for(int j=0;j<sim_array2D[0].length;j++)
            {
                double gray=(sim_array2D[i][j]-min_sim)/(max_sim-min_sim)*255.0;
                Color thecolor = new Color((int) gray, (int) (gray), (int) (gray));
                g.setColor(thecolor);
                g.fillRect(i*pixelsize, j*pixelsize, i+pixelsize, j+pixelsize);
            }
        }
        
        
        File outputFile = new File(Tough2ViewerPRJ.AppFiles.work("SIMSPEC.png"));
        try {
            ImageIO.write(img, "PNG", outputFile);
        } catch (Exception e) {
            Tough2ViewerPRJ.ErrorReporter.report(e);
        }

        return img;
    }
    
    
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {
        java.awt.GridBagConstraints gridBagConstraints;

        buttonGroup1 = new javax.swing.ButtonGroup();
        buttonGroup2 = new javax.swing.ButtonGroup();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jTextField3 = new javax.swing.JTextField();
        jTextField4 = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jTextField5 = new javax.swing.JTextField();
        jTextField6 = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jButton5 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jTextField15 = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        jTextField16 = new javax.swing.JTextField();
        jLabel20 = new javax.swing.JLabel();
        jTextField17 = new javax.swing.JTextField();
        jLabel21 = new javax.swing.JLabel();
        jButton39 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTableVariogramModel = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jLabel8 = new javax.swing.JLabel();
        jTextField7 = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jTextField8 = new javax.swing.JTextField();
        jButton7 = new javax.swing.JButton();
        jTabbedPane2 = new javax.swing.JTabbedPane();
        jPanel7 = new javax.swing.JPanel();
        jPanel8 = new javax.swing.JPanel();
        jPanel9 = new javax.swing.JPanel();
        jPanel10 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        jScrollPane3 = new javax.swing.JScrollPane();
        jList2 = new javax.swing.JList<>();
        jLabel14 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        jButton10 = new javax.swing.JButton();
        jLabel16 = new javax.swing.JLabel();
        jTextField12 = new javax.swing.JTextField();
        jTabbedPane3 = new javax.swing.JTabbedPane();
        jPanel12 = new javax.swing.JPanel();
        jTextField9 = new javax.swing.JTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jTextField10 = new javax.swing.JTextField();
        jTextField11 = new javax.swing.JTextField();
        jLabel13 = new javax.swing.JLabel();
        jButton9 = new javax.swing.JButton();
        jPanel13 = new javax.swing.JPanel();
        jButton11 = new javax.swing.JButton();
        jLabel17 = new javax.swing.JLabel();
        jLabel18 = new javax.swing.JLabel();
        jTextField13 = new javax.swing.JTextField();
        jTextField14 = new javax.swing.JTextField();
        jPanel2 = new javax.swing.JPanel();
        jTabbedPane4 = new javax.swing.JTabbedPane();
        jPanel14 = new javax.swing.JPanel();
        jLabel26 = new javax.swing.JLabel();
        jTextField20 = new javax.swing.JTextField();
        jButton13 = new javax.swing.JButton();
        jLabel27 = new javax.swing.JLabel();
        jTextField21 = new javax.swing.JTextField();
        jTextField22 = new javax.swing.JTextField();
        jTextField23 = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        jLabel29 = new javax.swing.JLabel();
        jLabel30 = new javax.swing.JLabel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jLabel31 = new javax.swing.JLabel();
        jTextField24 = new javax.swing.JTextField();
        jTextField25 = new javax.swing.JTextField();
        jTextField26 = new javax.swing.JTextField();
        jLabel33 = new javax.swing.JLabel();
        jCheckBox2 = new javax.swing.JCheckBox();
        jLabel32 = new javax.swing.JLabel();
        jTextField27 = new javax.swing.JTextField();
        jTextField28 = new javax.swing.JTextField();
        jLabel34 = new javax.swing.JLabel();
        jLabel35 = new javax.swing.JLabel();
        jLabel36 = new javax.swing.JLabel();
        jLabel37 = new javax.swing.JLabel();
        jTextField29 = new javax.swing.JTextField();
        jLabel38 = new javax.swing.JLabel();
        jTextField30 = new javax.swing.JTextField();
        jTextField31 = new javax.swing.JTextField();
        jTextField32 = new javax.swing.JTextField();
        jLabel39 = new javax.swing.JLabel();
        jTextField33 = new javax.swing.JTextField();
        jLabel40 = new javax.swing.JLabel();
        jTextField34 = new javax.swing.JTextField();
        jLabel41 = new javax.swing.JLabel();
        jTextField35 = new javax.swing.JTextField();
        jLabel42 = new javax.swing.JLabel();
        jTextField36 = new javax.swing.JTextField();
        jLabel43 = new javax.swing.JLabel();
        jTextField37 = new javax.swing.JTextField();
        jLabel44 = new javax.swing.JLabel();
        jTextField38 = new javax.swing.JTextField();
        jTextField39 = new javax.swing.JTextField();
        jLabel45 = new javax.swing.JLabel();
        jTextField40 = new javax.swing.JTextField();
        jCheckBox3 = new javax.swing.JCheckBox();
        jLabel46 = new javax.swing.JLabel();
        jTextField41 = new javax.swing.JTextField();
        jTextField42 = new javax.swing.JTextField();
        jLabel47 = new javax.swing.JLabel();
        jTextField43 = new javax.swing.JTextField();
        jLabel48 = new javax.swing.JLabel();
        jTextField44 = new javax.swing.JTextField();
        jTextField45 = new javax.swing.JTextField();
        jTextField46 = new javax.swing.JTextField();
        jLabel49 = new javax.swing.JLabel();
        jTextField47 = new javax.swing.JTextField();
        jTextField48 = new javax.swing.JTextField();
        jTextField49 = new javax.swing.JTextField();
        jLabel50 = new javax.swing.JLabel();
        jTextField50 = new javax.swing.JTextField();
        jTextField51 = new javax.swing.JTextField();
        jTextField52 = new javax.swing.JTextField();
        jLabel51 = new javax.swing.JLabel();
        jTextField53 = new javax.swing.JTextField();
        jTextField54 = new javax.swing.JTextField();
        jLabel52 = new javax.swing.JLabel();
        jTextField56 = new javax.swing.JTextField();
        jLabel56 = new javax.swing.JLabel();
        jPanel15 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel53 = new javax.swing.JLabel();
        jLabel54 = new javax.swing.JLabel();
        jTextField55 = new javax.swing.JTextField();
        jLabel55 = new javax.swing.JLabel();
        jPanel34 = new javax.swing.JPanel();
        jButton38 = new javax.swing.JButton();
        jPanel16 = new javax.swing.JPanel();
        jButton12 = new javax.swing.JButton();
        jLabel22 = new javax.swing.JLabel();
        jTextField18 = new javax.swing.JTextField();
        jLabel23 = new javax.swing.JLabel();
        jTextField19 = new javax.swing.JTextField();
        jScrollPane5 = new javax.swing.JScrollPane();
        jList3 = new javax.swing.JList<>();
        jLabel24 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jList4 = new javax.swing.JList<>();
        jLabel25 = new javax.swing.JLabel();
        jTabbedPane5 = new javax.swing.JTabbedPane();
        jPanel17 = new javax.swing.JPanel();
        jTextField57 = new javax.swing.JTextField();
        jLabel57 = new javax.swing.JLabel();
        jLabel58 = new javax.swing.JLabel();
        jTextField58 = new javax.swing.JTextField();
        jLabel59 = new javax.swing.JLabel();
        jTextField59 = new javax.swing.JTextField();
        jButton15 = new javax.swing.JButton();
        jPanel18 = new javax.swing.JPanel();
        jLabel60 = new javax.swing.JLabel();
        jLabel61 = new javax.swing.JLabel();
        jTextField60 = new javax.swing.JTextField();
        jTextField61 = new javax.swing.JTextField();
        jButton16 = new javax.swing.JButton();
        jPanel22 = new javax.swing.JPanel();
        jLabel62 = new javax.swing.JLabel();
        jLabel63 = new javax.swing.JLabel();
        jTextField62 = new javax.swing.JTextField();
        jLabel64 = new javax.swing.JLabel();
        jTextField63 = new javax.swing.JTextField();
        jButton17 = new javax.swing.JButton();
        jTabbedPane6 = new javax.swing.JTabbedPane();
        jPanel19 = new javax.swing.JPanel();
        jPanel20 = new javax.swing.JPanel();
        jPanel21 = new javax.swing.JPanel();
        jButton14 = new javax.swing.JButton();
        jButton18 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jButton19 = new javax.swing.JButton();
        jTabbedPane7 = new javax.swing.JTabbedPane();
        jPanel23 = new javax.swing.JPanel();
        jRadioButton1 = new javax.swing.JRadioButton();
        jRadioButton2 = new javax.swing.JRadioButton();
        jTextField64 = new javax.swing.JTextField();
        jButton20 = new javax.swing.JButton();
        jTextField65 = new javax.swing.JTextField();
        jLabel65 = new javax.swing.JLabel();
        jTextField66 = new javax.swing.JTextField();
        jLabel66 = new javax.swing.JLabel();
        jLabel67 = new javax.swing.JLabel();
        jTextField67 = new javax.swing.JTextField();
        jTextField68 = new javax.swing.JTextField();
        jTextField69 = new javax.swing.JTextField();
        jLabel68 = new javax.swing.JLabel();
        jTextField70 = new javax.swing.JTextField();
        jLabel69 = new javax.swing.JLabel();
        jButton21 = new javax.swing.JButton();
        jButton22 = new javax.swing.JButton();
        jCheckBox4 = new javax.swing.JCheckBox();
        jTextField71 = new javax.swing.JTextField();
        jTextField72 = new javax.swing.JTextField();
        jLabel70 = new javax.swing.JLabel();
        jTextField73 = new javax.swing.JTextField();
        jTextField74 = new javax.swing.JTextField();
        jLabel71 = new javax.swing.JLabel();
        jTextField75 = new javax.swing.JTextField();
        jLabel72 = new javax.swing.JLabel();
        jTextField76 = new javax.swing.JTextField();
        jLabel73 = new javax.swing.JLabel();
        jTextField77 = new javax.swing.JTextField();
        jTextField78 = new javax.swing.JTextField();
        jLabel74 = new javax.swing.JLabel();
        jTextField79 = new javax.swing.JTextField();
        jTextField80 = new javax.swing.JTextField();
        jTextField81 = new javax.swing.JTextField();
        jTextField82 = new javax.swing.JTextField();
        jLabel75 = new javax.swing.JLabel();
        jCheckBox5 = new javax.swing.JCheckBox();
        jTextField83 = new javax.swing.JTextField();
        jLabel76 = new javax.swing.JLabel();
        jLabel77 = new javax.swing.JLabel();
        jTextField84 = new javax.swing.JTextField();
        jTextField85 = new javax.swing.JTextField();
        jLabel78 = new javax.swing.JLabel();
        jCheckBox6 = new javax.swing.JCheckBox();
        jTextField86 = new javax.swing.JTextField();
        jLabel79 = new javax.swing.JLabel();
        jRadioButton3 = new javax.swing.JRadioButton();
        jRadioButton4 = new javax.swing.JRadioButton();
        jTextField96 = new javax.swing.JTextField();
        jButton33 = new javax.swing.JButton();
        jTextField97 = new javax.swing.JTextField();
        jLabel93 = new javax.swing.JLabel();
        jLabel94 = new javax.swing.JLabel();
        jLabel95 = new javax.swing.JLabel();
        jButton23 = new javax.swing.JButton();
        jPanel24 = new javax.swing.JPanel();
        jScrollPane7 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jScrollPane8 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jLabel80 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel81 = new javax.swing.JLabel();
        jTextField87 = new javax.swing.JTextField();
        jPanel28 = new javax.swing.JPanel();
        jButton24 = new javax.swing.JButton();
        jPanel25 = new javax.swing.JPanel();
        jTabbedPane8 = new javax.swing.JTabbedPane();
        jPanel26 = new javax.swing.JPanel();
        jPanel28_3DVTB = new javax.swing.JPanel();
        jPanel28_Plot3DVarTB = new javax.swing.JPanel();
        jPanel27 = new javax.swing.JPanel();
        jPanel33_hist_tbsim = new javax.swing.JPanel();
        jPanel29 = new javax.swing.JPanel();
        jPanel33 = new javax.swing.JPanel();
        jScrollPane11 = new javax.swing.JScrollPane();
        jTable3 = new javax.swing.JTable();
        jButton37 = new javax.swing.JButton();
        jButton25 = new javax.swing.JButton();
        jButton26 = new javax.swing.JButton();
        jButton27 = new javax.swing.JButton();
        jTextField88 = new javax.swing.JTextField();
        jLabel82 = new javax.swing.JLabel();
        jScrollPane9 = new javax.swing.JScrollPane();
        jList5 = new javax.swing.JList<>();
        jLabel83 = new javax.swing.JLabel();
        jLabel84 = new javax.swing.JLabel();
        jScrollPane10 = new javax.swing.JScrollPane();
        jList6 = new javax.swing.JList<>();
        jTabbedPane9 = new javax.swing.JTabbedPane();
        jPanel30 = new javax.swing.JPanel();
        jTextField89 = new javax.swing.JTextField();
        jLabel85 = new javax.swing.JLabel();
        jLabel86 = new javax.swing.JLabel();
        jTextField90 = new javax.swing.JTextField();
        jLabel87 = new javax.swing.JLabel();
        jTextField91 = new javax.swing.JTextField();
        jButton29 = new javax.swing.JButton();
        jPanel31 = new javax.swing.JPanel();
        jLabel88 = new javax.swing.JLabel();
        jLabel89 = new javax.swing.JLabel();
        jTextField92 = new javax.swing.JTextField();
        jTextField93 = new javax.swing.JTextField();
        jButton30 = new javax.swing.JButton();
        jLabel96 = new javax.swing.JLabel();
        jTextField98 = new javax.swing.JTextField();
        jLabel97 = new javax.swing.JLabel();
        jTextField99 = new javax.swing.JTextField();
        jButton35 = new javax.swing.JButton();
        jPanel32 = new javax.swing.JPanel();
        jLabel90 = new javax.swing.JLabel();
        jLabel91 = new javax.swing.JLabel();
        jTextField94 = new javax.swing.JTextField();
        jLabel92 = new javax.swing.JLabel();
        jTextField95 = new javax.swing.JTextField();
        jButton31 = new javax.swing.JButton();
        jButton34 = new javax.swing.JButton();
        jButton28 = new javax.swing.JButton();
        jButton32 = new javax.swing.JButton();
        jButton36 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("GeoStatistical Parameters Generator (GPG)");

        jLabel1.setText("Grid Parameters:");

        jLabel2.setText("Xmin");

        jTextField1.setText("0.0");

        jLabel3.setText("Ymin");

        jLabel4.setText("dx");

        jLabel5.setText("dy");

        jTextField2.setText("0.0");

        jTextField3.setText("1.0");

        jTextField4.setText("1.0");

        jLabel6.setText("nx");

        jTextField5.setText("128");

        jTextField6.setText("128");

        jLabel7.setText("ny");

        jButton5.setText("Grid Save parameters");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jButton6.setText("Grid Load Parameters");
        jButton6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton6ActionPerformed(evt);
            }
        });

        jTextField15.setText("0.0");

        jLabel19.setText("Zmin");

        jTextField16.setText("1.0");
        jTextField16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField16ActionPerformed(evt);
            }
        });

        jLabel20.setText("dz");

        jTextField17.setText("1");

        jLabel21.setText("nz");

        jButton39.setText("Set As the current grid");
        jButton39.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton39ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(jLabel1))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel3)
                            .addComponent(jLabel19, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jLabel5)
                            .addComponent(jLabel20)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addComponent(jLabel21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(28, 28, 28)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField1)
                            .addComponent(jTextField2)
                            .addComponent(jTextField15)
                            .addComponent(jTextField3)
                            .addComponent(jTextField4)
                            .addComponent(jTextField16)
                            .addComponent(jTextField5)
                            .addComponent(jTextField6)
                            .addComponent(jTextField17)))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jButton5, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton6, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 204, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(45, 45, 45)
                .addComponent(jButton39)
                .addContainerGap(897, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel19))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel4)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jButton39)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel20))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addGap(8, 8, 8)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21))
                .addGap(49, 49, 49)
                .addComponent(jButton5)
                .addGap(18, 18, 18)
                .addComponent(jButton6)
                .addContainerGap(270, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Grid Parameters", jPanel1);

        jTableVariogramModel.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"Nugget",  new Double(0.3), null, null, null},
                {"Spherical",  new Double(0.7),  new Double(10.0),  new Double(45.0),  new Double(1.0)}
            },
            new String [] {
                "Model", "Sill", "Range", "Angle", "Ratio"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.Object.class, java.lang.Double.class, java.lang.Double.class, java.lang.Double.class, java.lang.Double.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane1.setViewportView(jTableVariogramModel);

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder("Variogram Plot"));
        jPanel6.setToolTipText("Variogram Model");

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 857, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 401, Short.MAX_VALUE)
        );

        jButton1.setText("Add row");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Remove selected row");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jButton3.setText("Save to file...");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jButton4.setText("Load from file");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        jButton8.setText("UpdateGraph");
        jButton8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton8ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, 164, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, 202, Short.MAX_VALUE)
                            .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jButton8)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton8)
                        .addGap(0, 285, Short.MAX_VALUE))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 282, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton1)
                            .addComponent(jButton2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton3)
                            .addComponent(jButton4)))))
        );

        jTabbedPane1.addTab("2D Spatial Variability model", jPanel4);

        jLabel8.setText("Variability Model from 2D Spatial Variability Model");

        jTextField7.setText("123456");
        jTextField7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField7ActionPerformed(evt);
            }
        });

        jLabel9.setText("Seed Number:");

        jLabel10.setText("Number of realizations:");

        jTextField8.setText("1");

        jButton7.setText("Run");
        jButton7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton7ActionPerformed(evt);
            }
        });

        jTabbedPane2.setBorder(javax.swing.BorderFactory.createTitledBorder("Results"));

        jPanel7.setBorder(javax.swing.BorderFactory.createTitledBorder("Experimental Simulated Variogram Chart"));

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 831, Short.MAX_VALUE)
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 599, Short.MAX_VALUE)
        );

        jTabbedPane2.addTab("Variogram", jPanel7);

        jPanel9.setBorder(javax.swing.BorderFactory.createTitledBorder("HistogramChart"));

        javax.swing.GroupLayout jPanel9Layout = new javax.swing.GroupLayout(jPanel9);
        jPanel9.setLayout(jPanel9Layout);
        jPanel9Layout.setHorizontalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 819, Short.MAX_VALUE)
        );
        jPanel9Layout.setVerticalGroup(
            jPanel9Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 587, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel8Layout = new javax.swing.GroupLayout(jPanel8);
        jPanel8.setLayout(jPanel8Layout);
        jPanel8Layout.setHorizontalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel8Layout.setVerticalGroup(
            jPanel8Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel8Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane2.addTab("Histogram", jPanel8);

        jPanel11.setBorder(javax.swing.BorderFactory.createTitledBorder("Map"));
        jPanel11.setToolTipText("Map");

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 819, Short.MAX_VALUE)
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel10Layout = new javax.swing.GroupLayout(jPanel10);
        jPanel10.setLayout(jPanel10Layout);
        jPanel10Layout.setHorizontalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel10Layout.setVerticalGroup(
            jPanel10Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel10Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel11, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );

        jTabbedPane2.addTab("Map", jPanel10);

        jList1.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList1ValueChanged(evt);
            }
        });
        jScrollPane2.setViewportView(jList1);

        jList2.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList2ValueChanged(evt);
            }
        });
        jScrollPane3.setViewportView(jList2);

        jLabel14.setText("Simulations");

        jLabel15.setText("Converted");

        jButton10.setText("Save to file");
        jButton10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton10ActionPerformed(evt);
            }
        });

        jLabel16.setText("Prefix");

        jTextField12.setText("Por_");

        jPanel12.setBorder(javax.swing.BorderFactory.createTitledBorder("Sigmoid Transformation"));

        jTextField9.setText("0.3");

        jLabel11.setText("min");

        jLabel12.setText("max");

        jTextField10.setText("0.5");

        jTextField11.setText("0.5");

        jLabel13.setText("K");

        jButton9.setText("Convert");
        jButton9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton9ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel12Layout = new javax.swing.GroupLayout(jPanel12);
        jPanel12.setLayout(jPanel12Layout);
        jPanel12Layout.setHorizontalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel13))
                .addGap(18, 18, 18)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel12)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton9))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel12Layout.setVerticalGroup(
            jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel12Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel12))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addGap(5, 5, 5)
                .addGroup(jPanel12Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton9))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane3.addTab("SigTransf", jPanel12);

        jPanel13.setBorder(javax.swing.BorderFactory.createTitledBorder("LogTransform"));

        jButton11.setText("Convert");
        jButton11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton11ActionPerformed(evt);
            }
        });

        jLabel17.setText("min");

        jLabel18.setText("max");

        jTextField13.setText("0.01");

        jTextField14.setText("10.0");
        jTextField14.setMinimumSize(new java.awt.Dimension(80, 80));

        javax.swing.GroupLayout jPanel13Layout = new javax.swing.GroupLayout(jPanel13);
        jPanel13.setLayout(jPanel13Layout);
        jPanel13Layout.setHorizontalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel13Layout.createSequentialGroup()
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel17))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel18)
                            .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jButton11))
                .addContainerGap(59, Short.MAX_VALUE))
        );
        jPanel13Layout.setVerticalGroup(
            jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel13Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel17)
                    .addComponent(jLabel18))
                .addGap(18, 18, 18)
                .addGroup(jPanel13Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 75, Short.MAX_VALUE)
                .addComponent(jButton11)
                .addGap(30, 30, 30))
        );

        jTabbedPane3.addTab("LogTransf", jPanel13);

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel16)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jButton7, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel10)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(jTextField8))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addComponent(jLabel9)
                                .addGap(72, 72, 72)
                                .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, 88, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jButton10)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel14)
                                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 113, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(26, 26, 26)
                                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel15)
                                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(jTabbedPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 247, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTabbedPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 851, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel8))
                .addContainerGap(203, Short.MAX_VALUE))
        );

        jPanel5Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jScrollPane2, jScrollPane3});

        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel8)
                .addGap(18, 18, 18)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(jTextField8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton7)
                    .addComponent(jLabel16)
                    .addComponent(jTextField12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(9, 9, 9)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel14)
                    .addComponent(jLabel15))
                .addGap(32, 32, 32)
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 8, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jTabbedPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton10)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGap(55, 55, 55)
                .addComponent(jTabbedPane2)
                .addGap(6, 6, 6))
        );

        jPanel5Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {jScrollPane2, jScrollPane3});

        jTabbedPane1.addTab("2D Spectral", jPanel5);

        jLabel26.setText("file with data");

        jTextField20.setText("Absolute Path");
        jTextField20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField20ActionPerformed(evt);
            }
        });

        jButton13.setText("Select");
        jButton13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton13ActionPerformed(evt);
            }
        });

        jLabel27.setText("columns for X,Y,Z,vr,wt,sec.var.");

        jTextField21.setText("1  2  0  3  5  0");

        jTextField22.setText("-1.0");

        jTextField23.setText("1.0e21");

        jLabel28.setText("trimming limits:");

        jLabel29.setText("zmin");

        jLabel30.setText("zmax");

        jCheckBox1.setText("transform the data (0=no, 1=yes)");

        jLabel31.setText("file for output trans table");

        jTextField24.setText("sgsim.trn");

        jTextField25.setText("histsmth.out");

        jTextField26.setText("1  2");

        jLabel33.setText("file ref. dist distribution");

        jCheckBox2.setText("consider ref. dist (0=no, 1=yes)");

        jLabel32.setText("columns for vr and wt");

        jTextField27.setText("0.0");

        jTextField28.setText("15.0");

        jLabel34.setText("zmin,zmax (tail extrapolation)");

        jLabel35.setText("zmin");

        jLabel36.setText("zmaz");

        jLabel37.setText("lower tail option, parameter");

        jTextField29.setText("1");

        jLabel38.setText("upper tail option, parameter");

        jTextField30.setText("1");

        jTextField31.setText("0.0");

        jTextField32.setText("15.0");

        jLabel39.setText("debugging level: 0,1,2,3");

        jTextField33.setText("1");

        jLabel40.setText("file for debugging output");

        jTextField34.setText("sgsim.dbg");

        jLabel41.setText("file for simulation output");

        jTextField35.setText("sgsim.out");

        jLabel42.setText("number of realizations to generate");

        jTextField36.setText("1");

        jLabel43.setText("random number seed");

        jTextField37.setText("69069");

        jLabel44.setText("min and max original data for sim");

        jTextField38.setText("0");

        jTextField39.setText("8");

        jLabel45.setText("number of simulated nodes to use");

        jTextField40.setText("12");

        jCheckBox3.setSelected(true);
        jCheckBox3.setText("assign data to nodes (0=no, 1=yes)");
        jCheckBox3.setToolTipText("variable sstrat");

        jLabel46.setText("multiple grid search (0=no, 1=yes),num");

        jTextField41.setText("1");

        jTextField42.setText("3");

        jLabel47.setText("maximum data per octant (0=not used)");

        jTextField43.setText("0");

        jLabel48.setText("maximum search radii (hmax,hmin,vert)");

        jTextField44.setText("10.0");

        jTextField45.setText("10.0");

        jTextField46.setText("10.0");

        jLabel49.setText("angles for search ellipsoid");

        jTextField47.setText("0.0");

        jTextField48.setText("0.0");

        jTextField49.setText("0.0");

        jLabel50.setText("ktype: 0=SK,1=OK,2=LVM,3=EXDR,4=COLC");

        jTextField50.setText("1");

        jTextField51.setText("0.60");

        jTextField52.setText("1.0");

        jLabel51.setText("file with LVM, EXDR, or COLC variable");

        jTextField53.setText("ydata.dat");

        jTextField54.setText("4");

        jLabel52.setText("column for secondary variable");

        jTextField56.setText("cluster.dat");

        jLabel56.setText("(space separated values)");

        javax.swing.GroupLayout jPanel14Layout = new javax.swing.GroupLayout(jPanel14);
        jPanel14.setLayout(jPanel14Layout);
        jPanel14Layout.setHorizontalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel27)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField21))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel28)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel29)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel34)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel35)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField27, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel36)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jCheckBox1)
                            .addComponent(jCheckBox2)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGap(246, 246, 246)
                                .addComponent(jLabel30)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField23, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel37)
                                    .addComponent(jLabel38)
                                    .addComponent(jLabel39))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addComponent(jTextField29, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField31, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addComponent(jTextField30, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField32))
                                    .addComponent(jTextField33, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel26)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField56, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addComponent(jLabel31)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField24))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel33)
                                    .addComponent(jLabel32))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jTextField25, javax.swing.GroupLayout.DEFAULT_SIZE, 287, Short.MAX_VALUE)
                                    .addComponent(jTextField26)))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                        .addComponent(jLabel43, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(jLabel41, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel42, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addComponent(jLabel40, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField34)
                                    .addComponent(jTextField35)
                                    .addComponent(jTextField36, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addGap(125, 125, 125)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addGroup(jPanel14Layout.createSequentialGroup()
                                            .addComponent(jLabel46)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(jTextField41, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGap(18, 18, 18)
                                            .addComponent(jTextField42, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGroup(jPanel14Layout.createSequentialGroup()
                                            .addComponent(jLabel47)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(jTextField43)))
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel48)
                                            .addComponent(jLabel50)
                                            .addComponent(jLabel49)
                                            .addComponent(jLabel51)
                                            .addComponent(jLabel52))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jTextField54, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addGroup(jPanel14Layout.createSequentialGroup()
                                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                        .addComponent(jTextField44, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(jTextField47, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                                        .addComponent(jTextField50, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                        .addComponent(jTextField45, javax.swing.GroupLayout.PREFERRED_SIZE, 49, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(jTextField48, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                                        .addComponent(jTextField51, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE))
                                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                    .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                        .addComponent(jTextField46, javax.swing.GroupLayout.PREFERRED_SIZE, 53, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                        .addComponent(jTextField49, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)
                                                        .addComponent(jTextField52, javax.swing.GroupLayout.PREFERRED_SIZE, 1, Short.MAX_VALUE)))
                                                .addComponent(jTextField53))))))
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel14Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jCheckBox3)
                                .addGap(212, 212, 212))
                            .addGroup(jPanel14Layout.createSequentialGroup()
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addComponent(jLabel56)
                                        .addGap(0, 0, Short.MAX_VALUE))
                                    .addGroup(jPanel14Layout.createSequentialGroup()
                                        .addComponent(jTextField20)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jButton13)))))
                        .addGap(895, 895, 895))
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jTextField37, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                                    .addComponent(jLabel45)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jTextField40))
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel14Layout.createSequentialGroup()
                                    .addComponent(jLabel44)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jTextField38, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(jTextField39, javax.swing.GroupLayout.PREFERRED_SIZE, 62, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );

        jPanel14Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jTextField34, jTextField35});

        jPanel14Layout.setVerticalGroup(
            jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel14Layout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel26)
                    .addComponent(jTextField20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton13)
                    .addComponent(jTextField56, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField21, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel27)
                    .addComponent(jLabel56))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField22, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField23, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel28)
                    .addComponent(jLabel29)
                    .addComponent(jLabel30)
                    .addComponent(jCheckBox3))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox1)
                    .addComponent(jLabel46)
                    .addComponent(jTextField41, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField42, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel31)
                    .addComponent(jTextField24, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel47)
                    .addComponent(jTextField43, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox2)
                    .addComponent(jLabel48)
                    .addComponent(jTextField44, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField45, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField46, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel14Layout.createSequentialGroup()
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel33)
                            .addComponent(jTextField25, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField47, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField48, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField49, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel49))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel32)
                            .addComponent(jTextField26, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField51, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField52, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField50, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel50))
                        .addGap(10, 10, 10)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField27, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel35)
                            .addComponent(jLabel34)
                            .addComponent(jLabel36)
                            .addComponent(jTextField53, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel51))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel37)
                            .addComponent(jTextField29, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField31, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField54, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel52))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel38)
                            .addComponent(jTextField30, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jTextField32, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField33, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel39))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel40)
                            .addComponent(jTextField34, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField35, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jLabel41))
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField36, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel42))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField37, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel43))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel44)
                    .addComponent(jTextField38, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField39, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel14Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField40, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel45))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane4.addTab("Parameters", jPanel14);

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"1", "0.9", "0.0", "0.0", "0.0", "10.0", "10.0", "10.0"}
            },
            new String [] {
                "It", "cc", "ang1", "ang2", "ang3", "h1", "h2", "h3"
            }
        ));
        jScrollPane4.setViewportView(jTable1);

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", " " }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jLabel53.setText("nst");

        jTextField55.setText("0.10");

        jLabel55.setText("nugget effect");

        jPanel34.setBorder(javax.swing.BorderFactory.createTitledBorder("Variogram model"));

        javax.swing.GroupLayout jPanel34Layout = new javax.swing.GroupLayout(jPanel34);
        jPanel34.setLayout(jPanel34Layout);
        jPanel34Layout.setHorizontalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 657, Short.MAX_VALUE)
        );
        jPanel34Layout.setVerticalGroup(
            jPanel34Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 392, Short.MAX_VALUE)
        );

        jButton38.setText("Update graph");

        javax.swing.GroupLayout jPanel15Layout = new javax.swing.GroupLayout(jPanel15);
        jPanel15.setLayout(jPanel15Layout);
        jPanel15Layout.setHorizontalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(jLabel53)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel55)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel54)
                        .addGap(46, 46, 46)
                        .addComponent(jTextField55, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel15Layout.createSequentialGroup()
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 487, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jPanel34, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addGroup(jPanel15Layout.createSequentialGroup()
                                .addComponent(jButton38, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        jPanel15Layout.setVerticalGroup(
            jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel15Layout.createSequentialGroup()
                .addGap(38, 38, 38)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel53)
                    .addComponent(jLabel54)
                    .addComponent(jTextField55, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel55))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel15Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel34, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton38)
                .addContainerGap(126, Short.MAX_VALUE))
        );

        jTabbedPane4.addTab("3D Spatial Variability", jPanel15);

        jButton12.setText("Run!");
        jButton12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton12ActionPerformed(evt);
            }
        });

        jLabel22.setText("Prefix");

        jTextField18.setText("Por_");

        jLabel23.setText("N. of Realizations:");

        jTextField19.setText("1");

        jList3.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList3ValueChanged(evt);
            }
        });
        jScrollPane5.setViewportView(jList3);

        jLabel24.setText("Simulated");

        jList4.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList4ValueChanged(evt);
            }
        });
        jScrollPane6.setViewportView(jList4);

        jLabel25.setText("Converted");

        jPanel17.setBorder(javax.swing.BorderFactory.createTitledBorder("SigTransf"));
        java.awt.GridBagLayout jPanel17Layout = new java.awt.GridBagLayout();
        jPanel17Layout.columnWidths = new int[] {0, 6, 0, 6, 0, 6, 0};
        jPanel17Layout.rowHeights = new int[] {0, 2, 0, 2, 0, 2, 0};
        jPanel17.setLayout(jPanel17Layout);

        jTextField57.setText("0.3");
        jTextField57.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField57ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel17.add(jTextField57, gridBagConstraints);

        jLabel57.setText("Min");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(5, 0, 0, 0);
        jPanel17.add(jLabel57, gridBagConstraints);

        jLabel58.setText("Max");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        jPanel17.add(jLabel58, gridBagConstraints);

        jTextField58.setText("0.5");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel17.add(jTextField58, gridBagConstraints);

        jLabel59.setText("K");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        jPanel17.add(jLabel59, gridBagConstraints);

        jTextField59.setText("0.5");
        jTextField59.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField59ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel17.add(jTextField59, gridBagConstraints);

        jButton15.setText("Convert!");
        jButton15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton15ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel17.add(jButton15, gridBagConstraints);

        jTabbedPane5.addTab("SigTransf", jPanel17);

        jPanel18.setBorder(javax.swing.BorderFactory.createTitledBorder("LogTransf"));
        java.awt.GridBagLayout jPanel18Layout = new java.awt.GridBagLayout();
        jPanel18Layout.columnWidths = new int[] {0, 6, 0};
        jPanel18Layout.rowHeights = new int[] {0, 2, 0, 2, 0};
        jPanel18.setLayout(jPanel18Layout);

        jLabel60.setText("Min");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel18.add(jLabel60, gridBagConstraints);

        jLabel61.setText("Max");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel18.add(jLabel61, gridBagConstraints);

        jTextField60.setText("0.01");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel18.add(jTextField60, gridBagConstraints);

        jTextField61.setText("10.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel18.add(jTextField61, gridBagConstraints);

        jButton16.setText("Convert");
        jButton16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton16ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        jPanel18.add(jButton16, gridBagConstraints);

        jTabbedPane5.addTab("LogTransf", jPanel18);

        java.awt.GridBagLayout jPanel22Layout = new java.awt.GridBagLayout();
        jPanel22Layout.columnWidths = new int[] {0, 6, 0, 6, 0, 6, 0, 6, 0, 6, 0, 6, 0, 6, 0, 6, 0};
        jPanel22Layout.rowHeights = new int[] {0, 2, 0, 2, 0, 2, 0, 2, 0, 2, 0};
        jPanel22.setLayout(jPanel22Layout);

        jLabel62.setText("y=ax+b");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.BASELINE;
        jPanel22.add(jLabel62, gridBagConstraints);

        jLabel63.setText("a");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel22.add(jLabel63, gridBagConstraints);

        jTextField62.setText("1.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridheight = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel22.add(jTextField62, gridBagConstraints);

        jLabel64.setText("b");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel22.add(jLabel64, gridBagConstraints);

        jTextField63.setText("0.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridheight = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel22.add(jTextField63, gridBagConstraints);

        jButton17.setText("Convert!");
        jButton17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton17ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel22.add(jButton17, gridBagConstraints);

        jTabbedPane5.addTab("Linear", jPanel22);

        javax.swing.GroupLayout jPanel19Layout = new javax.swing.GroupLayout(jPanel19);
        jPanel19.setLayout(jPanel19Layout);
        jPanel19Layout.setHorizontalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel19Layout.setVerticalGroup(
            jPanel19Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jTabbedPane6.addTab("3D Variogram", jPanel19);

        javax.swing.GroupLayout jPanel20Layout = new javax.swing.GroupLayout(jPanel20);
        jPanel20.setLayout(jPanel20Layout);
        jPanel20Layout.setHorizontalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 743, Short.MAX_VALUE)
        );
        jPanel20Layout.setVerticalGroup(
            jPanel20Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 541, Short.MAX_VALUE)
        );

        jTabbedPane6.addTab("Histogram", jPanel20);

        javax.swing.GroupLayout jPanel21Layout = new javax.swing.GroupLayout(jPanel21);
        jPanel21.setLayout(jPanel21Layout);
        jPanel21Layout.setHorizontalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 743, Short.MAX_VALUE)
        );
        jPanel21Layout.setVerticalGroup(
            jPanel21Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 541, Short.MAX_VALUE)
        );

        jTabbedPane6.addTab("3D Maps", jPanel21);

        jButton14.setText("Set parameters");
        jButton14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton14ActionPerformed(evt);
            }
        });

        jButton18.setText("Save");
        jButton18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton18ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel16Layout = new javax.swing.GroupLayout(jPanel16);
        jPanel16.setLayout(jPanel16Layout);
        jPanel16Layout.setHorizontalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel24))
                    .addGroup(jPanel16Layout.createSequentialGroup()
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(jScrollPane5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addComponent(jButton14, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18)
                        .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel25)
                            .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addComponent(jButton12)
                                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jTextField19, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jTextField18, javax.swing.GroupLayout.PREFERRED_SIZE, 83, javax.swing.GroupLayout.PREFERRED_SIZE))))
                    .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 258, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel22)
                    .addComponent(jTabbedPane5))
                .addGap(0, 25, Short.MAX_VALUE)
                .addComponent(jTabbedPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 743, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(122, 122, 122))
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton18)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jPanel16Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jScrollPane5, jScrollPane6});

        jPanel16Layout.setVerticalGroup(
            jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 580, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(68, Short.MAX_VALUE))
            .addGroup(jPanel16Layout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel22)
                    .addComponent(jTextField18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel23))
                .addGap(12, 12, 12)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton14)
                    .addComponent(jButton12))
                .addGap(43, 43, 43)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel24)
                    .addComponent(jLabel25))
                .addGap(10, 10, 10)
                .addGroup(jPanel16Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane5, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton18)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        jPanel16Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {jScrollPane5, jScrollPane6});

        jTabbedPane4.addTab("Run & Results", jPanel16);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 1178, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jTabbedPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 693, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(56, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Sequential Gaussian 3D", jPanel2);

        jButton19.setText("TEST_uncond");
        jButton19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton19ActionPerformed(evt);
            }
        });

        buttonGroup1.add(jRadioButton1);
        jRadioButton1.setSelected(true);
        jRadioButton1.setText("Sim. at grid Nodes");

        buttonGroup1.add(jRadioButton2);
        jRadioButton2.setText("Sim. at scattered positions");

        jTextField64.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField64.setText("File with coordinates");

        jButton20.setText("Select file ...");
        jButton20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton20ActionPerformed(evt);
            }
        });

        jTextField65.setText("0 1 2");

        jLabel65.setText("columns for location coordinates (0=1st column,...)");

        jTextField66.setText("1 1 1");

        jLabel66.setText("block discretization (1 1 1 for point-support simulation)");

        jLabel67.setText("column for Gaussian data");

        jTextField67.setText("5");
        jTextField67.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField67ActionPerformed(evt);
            }
        });

        jTextField68.setText("-90");

        jTextField69.setText("+90");

        jLabel68.setText("trimming limits for Gaussian data");

        jTextField70.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField70.setText("nscore.trn");

        jLabel69.setText("file with conversion table (raw-Gaussian)");

        jButton21.setText("select file...");
        jButton21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton21ActionPerformed(evt);
            }
        });

        jButton22.setText("Get TOUGH model coordinates");
        jButton22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton22ActionPerformed(evt);
            }
        });

        jCheckBox4.setText("transf.");

        jTextField71.setText("0.0");

        jTextField72.setText("1.0");

        jLabel70.setText("minimum and maximum values for untransformed variable");

        jTextField73.setText("1.0");

        jTextField74.setText("1.0");

        jLabel71.setText("parameters for lower-tail and upper-tail extrapolation");

        jTextField75.setText("10");

        jLabel72.setText("number of realizations");

        jTextField76.setText("9784498");

        jLabel73.setText("seed number");

        jTextField77.setText("0.0");

        jTextField78.setText("0.0");

        jLabel74.setText("maximum search radii in the rotated system");

        jTextField79.setText("0.0");

        jTextField80.setText("0.0");

        jTextField81.setText("0.0");

        jTextField82.setText("0.0");

        jLabel75.setText("angles for search ellipsoid");

        jCheckBox5.setText("Divide in octant (selected=1)");

        jTextField83.setText("4");

        jLabel76.setText("optimal number of data per octant (if octant=1) or in total (if 0)");

        jLabel77.setText("name of output file");

        jTextField84.setText("tbsim.out");

        jTextField85.setText("4");

        jLabel78.setText("number of decimals for values in the output file");

        jCheckBox6.setText("create a header in the output file? 1=yes, 0=no");

        jTextField86.setText("200");

        jLabel79.setText("maximum number of locations to simulate simultaneously");

        buttonGroup2.add(jRadioButton3);
        jRadioButton3.setSelected(true);
        jRadioButton3.setText("Unconditioned");

        buttonGroup2.add(jRadioButton4);
        jRadioButton4.setText("Conditioned");
        jRadioButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jRadioButton4ActionPerformed(evt);
            }
        });

        jTextField96.setHorizontalAlignment(javax.swing.JTextField.RIGHT);
        jTextField96.setText("File with conditioning data (e.g. nscore.out)");

        jButton33.setText("Select file ...");
        jButton33.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton33ActionPerformed(evt);
            }
        });

        jTextField97.setText("0 1 2");

        jLabel93.setText("columns coordinates");

        jLabel94.setText("Current Path:");

        jLabel95.setText("jLabel95");

        jButton23.setText("Change Path");
        jButton23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton23ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel23Layout = new javax.swing.GroupLayout(jPanel23);
        jPanel23.setLayout(jPanel23Layout);
        jPanel23Layout.setHorizontalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jCheckBox6, javax.swing.GroupLayout.DEFAULT_SIZE, 1313, Short.MAX_VALUE)
                    .addGroup(jPanel23Layout.createSequentialGroup()
                        .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                    .addComponent(jTextField80, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField76, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField73, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField71, javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jTextField66, javax.swing.GroupLayout.Alignment.LEADING))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addComponent(jTextField72, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel70, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel73)
                                            .addComponent(jLabel66))
                                        .addGap(0, 0, Short.MAX_VALUE))))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addComponent(jTextField69, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField68, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel68))
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addComponent(jTextField74, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(61, 61, 61)
                                        .addComponent(jLabel71, javax.swing.GroupLayout.PREFERRED_SIZE, 387, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addComponent(jTextField75, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jLabel72))
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                            .addGroup(jPanel23Layout.createSequentialGroup()
                                                .addComponent(jTextField81, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField82, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel23Layout.createSequentialGroup()
                                                .addComponent(jTextField77)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField78, javax.swing.GroupLayout.PREFERRED_SIZE, 78, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(jTextField79, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel23Layout.createSequentialGroup()
                                                .addGap(34, 34, 34)
                                                .addComponent(jLabel75, javax.swing.GroupLayout.PREFERRED_SIZE, 299, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(jPanel23Layout.createSequentialGroup()
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(jLabel74, javax.swing.GroupLayout.PREFERRED_SIZE, 348, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                    .addGroup(jPanel23Layout.createSequentialGroup()
                                        .addComponent(jRadioButton3)
                                        .addGap(33, 33, 33)
                                        .addComponent(jRadioButton4)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(jTextField96, javax.swing.GroupLayout.PREFERRED_SIZE, 299, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jButton21, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jButton33, javax.swing.GroupLayout.DEFAULT_SIZE, 156, Short.MAX_VALUE))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jTextField97, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(jLabel93, javax.swing.GroupLayout.PREFERRED_SIZE, 146, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jTextField67, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel67)))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addGap(14, 14, 14))
                    .addGroup(jPanel23Layout.createSequentialGroup()
                        .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jCheckBox5, javax.swing.GroupLayout.PREFERRED_SIZE, 224, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jTextField85, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel78, javax.swing.GroupLayout.PREFERRED_SIZE, 360, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jTextField86, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel79, javax.swing.GroupLayout.PREFERRED_SIZE, 451, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jCheckBox4)
                                .addGap(18, 18, 18)
                                .addComponent(jTextField70, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(27, 27, 27)
                                .addComponent(jLabel69))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jRadioButton1)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jRadioButton2)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jTextField64, javax.swing.GroupLayout.PREFERRED_SIZE, 189, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jButton20, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jButton22))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jTextField83, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel76, javax.swing.GroupLayout.PREFERRED_SIZE, 478, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jTextField65, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel65, javax.swing.GroupLayout.PREFERRED_SIZE, 443, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jTextField84, javax.swing.GroupLayout.PREFERRED_SIZE, 173, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jLabel77, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel23Layout.createSequentialGroup()
                                .addComponent(jButton23)
                                .addGap(7, 7, 7)
                                .addComponent(jLabel94, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(jLabel95)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );

        jPanel23Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jTextField83, jTextField85, jTextField86});

        jPanel23Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {jTextField77, jTextField78, jTextField79, jTextField80, jTextField81, jTextField82});

        jPanel23Layout.setVerticalGroup(
            jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel23Layout.createSequentialGroup()
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel95)
                    .addComponent(jButton23)
                    .addComponent(jLabel94))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jRadioButton1)
                    .addComponent(jRadioButton2)
                    .addComponent(jButton20)
                    .addComponent(jButton22)
                    .addComponent(jTextField64, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(15, 15, 15)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField65, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel65))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField66, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel66))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField67, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel67)
                    .addComponent(jRadioButton3)
                    .addComponent(jRadioButton4)
                    .addComponent(jTextField96, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton33)
                    .addComponent(jTextField97, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel93))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField69, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel68)
                    .addComponent(jTextField68, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField70, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox4)
                    .addComponent(jButton21)
                    .addComponent(jLabel69))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel70, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextField71, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField72, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField73, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField74, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel71))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField75, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel72))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField76, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel73))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel74, javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jTextField77, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField78, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(jTextField79, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField80, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField81, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jTextField82, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel75))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField83, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel76))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel77)
                    .addComponent(jTextField84, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField85, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel78))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel23Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField86, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel79))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane7.addTab("Parameters", jPanel23);

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jTextArea1.setText("Available model types (It):\n        1: spherical\n        2: exponential\n        3: gamma (parameter b > 0)\n        4: stable (parameter b < 2)\n        5: cubic\n        6: Gaussian\n        7: cardinal sine\n        8: J-Bessel (parameter b > 0.5)\n        9: K-Bessel (parameter b > 0)\n       10: generalized Cauchy (parameter b > 0)\n       11: exponential sine\n       12: linear\n       13: power (exponent b > 0)\n       14: mixed power (exponent b <= 2)\n       15: spline (exponent b = even integer)");
        jTextArea1.setEnabled(false);
        jScrollPane7.setViewportView(jTextArea1);

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {"1", "0.9", "10.0", "10.0", "10.0", "0.0", "0.0", "0.0", "1.0", "1000"}
            },
            new String [] {
                "It", "cc", "a1", "a2", "a3", "ang1", "ang2", "ang3", "b", "nlines"
            }
        ));
        jScrollPane8.setViewportView(jTable2);

        jLabel80.setText("nst");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", " " }));
        jComboBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox2ActionPerformed(evt);
            }
        });

        jLabel81.setText("nugget effect");

        jTextField87.setText("0.10");

        jPanel28.setBorder(javax.swing.BorderFactory.createTitledBorder("Variogram model"));

        javax.swing.GroupLayout jPanel28Layout = new javax.swing.GroupLayout(jPanel28);
        jPanel28.setLayout(jPanel28Layout);
        jPanel28Layout.setHorizontalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel28Layout.setVerticalGroup(
            jPanel28Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 392, Short.MAX_VALUE)
        );

        jButton24.setText("Update Graph");
        jButton24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton24ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel24Layout = new javax.swing.GroupLayout(jPanel24);
        jPanel24.setLayout(jPanel24Layout);
        jPanel24Layout.setHorizontalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel24Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane8, javax.swing.GroupLayout.DEFAULT_SIZE, 487, Short.MAX_VALUE)
                    .addGroup(jPanel24Layout.createSequentialGroup()
                        .addComponent(jLabel80)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(jLabel81)
                        .addGap(52, 52, 52)
                        .addComponent(jTextField87, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane7))
                .addGap(26, 26, 26)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel28, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel24Layout.createSequentialGroup()
                        .addComponent(jButton24)
                        .addGap(0, 675, Short.MAX_VALUE))))
        );
        jPanel24Layout.setVerticalGroup(
            jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel24Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel80)
                    .addComponent(jTextField87, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel81))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel24Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel24Layout.createSequentialGroup()
                        .addComponent(jScrollPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jScrollPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 348, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(77, 77, 77))
                    .addGroup(jPanel24Layout.createSequentialGroup()
                        .addComponent(jPanel28, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jButton24)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
        );

        jTabbedPane7.addTab("3D Spatial Variability", jPanel24);

        jPanel28_Plot3DVarTB.setBorder(javax.swing.BorderFactory.createTitledBorder("jPanel28_Plot3DVarTB"));

        javax.swing.GroupLayout jPanel28_Plot3DVarTBLayout = new javax.swing.GroupLayout(jPanel28_Plot3DVarTB);
        jPanel28_Plot3DVarTB.setLayout(jPanel28_Plot3DVarTBLayout);
        jPanel28_Plot3DVarTBLayout.setHorizontalGroup(
            jPanel28_Plot3DVarTBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 698, Short.MAX_VALUE)
        );
        jPanel28_Plot3DVarTBLayout.setVerticalGroup(
            jPanel28_Plot3DVarTBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 532, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel28_3DVTBLayout = new javax.swing.GroupLayout(jPanel28_3DVTB);
        jPanel28_3DVTB.setLayout(jPanel28_3DVTBLayout);
        jPanel28_3DVTBLayout.setHorizontalGroup(
            jPanel28_3DVTBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel28_3DVTBLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel28_Plot3DVarTB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel28_3DVTBLayout.setVerticalGroup(
            jPanel28_3DVTBLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel28_3DVTBLayout.createSequentialGroup()
                .addComponent(jPanel28_Plot3DVarTB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout jPanel26Layout = new javax.swing.GroupLayout(jPanel26);
        jPanel26.setLayout(jPanel26Layout);
        jPanel26Layout.setHorizontalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel28_3DVTB, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel26Layout.setVerticalGroup(
            jPanel26Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel26Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jPanel28_3DVTB, javax.swing.GroupLayout.PREFERRED_SIZE, 512, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(78, Short.MAX_VALUE))
        );

        jTabbedPane8.addTab("3D Variogram", jPanel26);

        jPanel33_hist_tbsim.setBorder(javax.swing.BorderFactory.createTitledBorder("jPanel33_hist_tbsim"));
        jPanel33_hist_tbsim.setPreferredSize(new java.awt.Dimension(500, 585));

        javax.swing.GroupLayout jPanel33_hist_tbsimLayout = new javax.swing.GroupLayout(jPanel33_hist_tbsim);
        jPanel33_hist_tbsim.setLayout(jPanel33_hist_tbsimLayout);
        jPanel33_hist_tbsimLayout.setHorizontalGroup(
            jPanel33_hist_tbsimLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 722, Short.MAX_VALUE)
        );
        jPanel33_hist_tbsimLayout.setVerticalGroup(
            jPanel33_hist_tbsimLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 557, Short.MAX_VALUE)
        );

        javax.swing.GroupLayout jPanel27Layout = new javax.swing.GroupLayout(jPanel27);
        jPanel27.setLayout(jPanel27Layout);
        jPanel27Layout.setHorizontalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel27Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel33_hist_tbsim, javax.swing.GroupLayout.DEFAULT_SIZE, 751, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel27Layout.setVerticalGroup(
            jPanel27Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel27Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel33_hist_tbsim, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane8.addTab("Histogram", jPanel27);

        javax.swing.GroupLayout jPanel29Layout = new javax.swing.GroupLayout(jPanel29);
        jPanel29.setLayout(jPanel29Layout);
        jPanel29Layout.setHorizontalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 758, Short.MAX_VALUE)
        );
        jPanel29Layout.setVerticalGroup(
            jPanel29Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 605, Short.MAX_VALUE)
        );

        jTabbedPane8.addTab("2D maps", jPanel29);

        jTable3.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Simulated", "Min", "Max", "Mean", "Dev Std", "Converted", "Min", "Max", "Mean", "Dev Std"
            }
        ));
        jScrollPane11.setViewportView(jTable3);

        jButton37.setText("Update");
        jButton37.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton37ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel33Layout = new javax.swing.GroupLayout(jPanel33);
        jPanel33.setLayout(jPanel33Layout);
        jPanel33Layout.setHorizontalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel33Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addGroup(jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton37)
                    .addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, 730, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        jPanel33Layout.setVerticalGroup(
            jPanel33Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel33Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jScrollPane11, javax.swing.GroupLayout.PREFERRED_SIZE, 498, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton37)
                .addContainerGap(51, Short.MAX_VALUE))
        );

        jTabbedPane8.addTab("Statistics", jPanel33);

        jButton25.setText("Run");
        jButton25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton25ActionPerformed(evt);
            }
        });

        jButton26.setText("Save parameters");
        jButton26.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton26ActionPerformed(evt);
            }
        });

        jButton27.setText("Load parameters");
        jButton27.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton27ActionPerformed(evt);
            }
        });

        jTextField88.setText("por_");

        jLabel82.setText("prefix");

        jList5.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList5ValueChanged(evt);
            }
        });
        jScrollPane9.setViewportView(jList5);

        jLabel83.setText("Simulated");

        jLabel84.setText("Converted");

        jList6.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                jList6ValueChanged(evt);
            }
        });
        jScrollPane10.setViewportView(jList6);

        jPanel30.setBorder(javax.swing.BorderFactory.createTitledBorder("SigTransf"));
        jPanel30.setLayout(new java.awt.GridBagLayout());

        jTextField89.setText("0.3");
        jTextField89.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField89ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel30.add(jTextField89, gridBagConstraints);

        jLabel85.setText("Min");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.insets = new java.awt.Insets(5, 0, 0, 0);
        jPanel30.add(jLabel85, gridBagConstraints);

        jLabel86.setText("Max");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        jPanel30.add(jLabel86, gridBagConstraints);

        jTextField90.setText("0.5");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel30.add(jTextField90, gridBagConstraints);

        jLabel87.setText("K");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 4;
        jPanel30.add(jLabel87, gridBagConstraints);

        jTextField91.setText("0.5");
        jTextField91.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField91ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel30.add(jTextField91, gridBagConstraints);

        jButton29.setText("Convert!");
        jButton29.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton29ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel30.add(jButton29, gridBagConstraints);

        jTabbedPane9.addTab("SigTransf", jPanel30);

        jPanel31.setBorder(javax.swing.BorderFactory.createTitledBorder("LogTransf"));
        jPanel31.setLayout(new java.awt.GridBagLayout());

        jLabel88.setText("Min");
        jPanel31.add(jLabel88, new java.awt.GridBagConstraints());

        jLabel89.setText("Max");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel31.add(jLabel89, gridBagConstraints);

        jTextField92.setText("0.01");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel31.add(jTextField92, gridBagConstraints);

        jTextField93.setText("10.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        jPanel31.add(jTextField93, gridBagConstraints);

        jButton30.setText("Convert");
        jButton30.setToolTipText("Convert the selected variables in a lognormal shape between min and max");
        jButton30.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton30ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 4;
        jPanel31.add(jButton30, gridBagConstraints);

        jLabel96.setText("Min");
        jPanel31.add(jLabel96, new java.awt.GridBagConstraints());

        jTextField98.setText("0.01");
        jPanel31.add(jTextField98, new java.awt.GridBagConstraints());

        jLabel97.setText("Avg.");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 3;
        gridBagConstraints.gridy = 2;
        jPanel31.add(jLabel97, gridBagConstraints);

        jTextField99.setText("1.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridy = 2;
        jPanel31.add(jTextField99, gridBagConstraints);

        jButton35.setText("Convert");
        jButton35.setToolTipText("Convert the selected variables in a lognormal shape with a min and average");
        jButton35.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton35ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 4;
        gridBagConstraints.gridy = 4;
        jPanel31.add(jButton35, gridBagConstraints);

        jTabbedPane9.addTab("LogTransf", jPanel31);

        jPanel32.setLayout(new java.awt.GridBagLayout());

        jLabel90.setText("y=ax+b");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 0;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.BASELINE;
        jPanel32.add(jLabel90, gridBagConstraints);

        jLabel91.setText("a");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel32.add(jLabel91, gridBagConstraints);

        jTextField94.setText("1.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 2;
        gridBagConstraints.gridheight = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel32.add(jTextField94, gridBagConstraints);

        jLabel92.setText("b");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 0;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel32.add(jLabel92, gridBagConstraints);

        jTextField95.setText("0.0");
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 6;
        gridBagConstraints.gridheight = 3;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel32.add(jTextField95, gridBagConstraints);

        jButton31.setText("Convert!");
        jButton31.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton31ActionPerformed(evt);
            }
        });
        gridBagConstraints = new java.awt.GridBagConstraints();
        gridBagConstraints.gridx = 2;
        gridBagConstraints.gridy = 10;
        gridBagConstraints.fill = java.awt.GridBagConstraints.HORIZONTAL;
        gridBagConstraints.anchor = java.awt.GridBagConstraints.NORTHWEST;
        jPanel32.add(jButton31, gridBagConstraints);

        jTabbedPane9.addTab("Linear", jPanel32);

        jButton34.setText("Save csv");
        jButton34.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton34ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel25Layout = new javax.swing.GroupLayout(jPanel25);
        jPanel25.setLayout(jPanel25Layout);
        jPanel25Layout.setHorizontalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel25Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel25Layout.createSequentialGroup()
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 166, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(34, 34, 34)
                            .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jLabel83)
                        .addComponent(jTabbedPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 362, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel25Layout.createSequentialGroup()
                            .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel25Layout.createSequentialGroup()
                                    .addComponent(jLabel82)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jTextField88, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(jButton26, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 160, Short.MAX_VALUE))
                            .addGap(42, 42, 42)
                            .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel84)
                                .addComponent(jButton25)
                                .addComponent(jButton27, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addComponent(jButton34, javax.swing.GroupLayout.Alignment.LEADING))
                .addGap(18, 18, 18)
                .addComponent(jTabbedPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 763, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
        jPanel25Layout.setVerticalGroup(
            jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel25Layout.createSequentialGroup()
                .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel25Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jButton26)
                            .addComponent(jButton27))
                        .addGap(41, 41, 41)
                        .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField88, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel82)
                            .addComponent(jButton25))
                        .addGap(30, 30, 30)
                        .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel83)
                            .addComponent(jLabel84))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel25Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jScrollPane10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(18, 18, 18)
                        .addComponent(jTabbedPane9, javax.swing.GroupLayout.PREFERRED_SIZE, 223, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton34))
                    .addGroup(jPanel25Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jTabbedPane8, javax.swing.GroupLayout.PREFERRED_SIZE, 635, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jPanel25Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {jScrollPane10, jScrollPane9});

        jTabbedPane7.addTab("Run and Results", jPanel25);

        jButton28.setText("TEST_conditioned");
        jButton28.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton28ActionPerformed(evt);
            }
        });

        jButton32.setText("TEST_scattered_uncond");
        jButton32.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton32ActionPerformed(evt);
            }
        });

        jButton36.setText("Test_scattere_cond");
        jButton36.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton36ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jTabbedPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addComponent(jButton19, javax.swing.GroupLayout.PREFERRED_SIZE, 159, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton28)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton32)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton36, javax.swing.GroupLayout.PREFERRED_SIZE, 184, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addContainerGap())
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton19)
                    .addComponent(jButton28)
                    .addComponent(jButton32)
                    .addComponent(jButton36))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jTabbedPane7, javax.swing.GroupLayout.PREFERRED_SIZE, 702, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Turning Band", jPanel3);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addComponent(jTabbedPane1)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(23, 23, 23)
                .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 758, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(55, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
       
       DefaultTableModel model = (DefaultTableModel) jTableVariogramModel.getModel();
       model.addRow(new Object[]{"Spherical",0.0,0.0,0.0,0.0,1.0});
       
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        DefaultTableModel model = (DefaultTableModel) jTableVariogramModel.getModel();
        int[] rows = jTableVariogramModel.getSelectedRows();
        if(rows.length==0)return;
        if(rows[0]==0)return;
        for(int i=0;i<rows.length;i++){
         model.removeRow(rows[i]-i);
        }
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            filename = fc.getSelectedFile();
            write2DVariabilityModelToFile();
        }
         
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            filename = fc.getSelectedFile();
            read2DVariabilityModelFromFile();
        }
        
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
      String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            filename = fc.getSelectedFile();
            writeGridParametersToFile();
        }
        
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jTextField7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField7ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField7ActionPerformed
    private Variability2DModel createVarModel()
    {
        Variability2DModel varModel=new Variability2DModel();
        int n_rows=jTableVariogramModel.getRowCount();
        int n_nested=n_rows-1;
        double nugget=0.0;
        int model_code=0;
        for(int i=0;i<n_rows;i++)
        {
                String type=(String)jTableVariogramModel.getValueAt(i, 0);
                if(type.contains("Nugget"))
                {
                    nugget=(double)jTableVariogramModel.getValueAt(i, 1);
                }
        }
        varModel.set_Nested(n_nested);
        varModel.Nugget=nugget;
        int struct_id=0;
        for(int i=0;i<n_rows;i++)
        {
            String type=(String)jTableVariogramModel.getValueAt(i, 0);
            if(type.contains("Nugget"))
            {
                continue;
            }else if(type.contains("Spherical"))
            {
                model_code=1;
            }else if(type.contains("Exponential"))
            {
                model_code=2;
            }
            double sill=(double)jTableVariogramModel.getValueAt(i, 1);
            double Range=(double)jTableVariogramModel.getValueAt(i, 2);
            double Angle=(double)jTableVariogramModel.getValueAt(i, 3);
            double Ratio=(double)jTableVariogramModel.getValueAt(i, 4);
            
            varModel.Model_type[struct_id]=model_code;
            varModel.Sill[struct_id]=sill;
            varModel.Range[struct_id]=Range;
            varModel.Angle[struct_id]=Angle;
            varModel.Ratio[struct_id]=Ratio;
            struct_id++;
            }
        return varModel;
    }
    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
        
        varModelSpectral=createVarModel();
        double xmin=Double.parseDouble(jTextField1.getText());
        double ymin=Double.parseDouble(jTextField2.getText());
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        int seed=Integer.parseInt(jTextField7.getText());
        int n_realizations=Integer.parseInt(jTextField8.getText());
        String prefix_str=jTextField12.getText();
        SpecSim2[] sim = new SpecSim2[n_realizations];
        for(int i_sim=0;i_sim<n_realizations;i_sim++)
        {
            try
            {
                sim[i_sim]=new SpecSim2();
                sim[i_sim].setGridParamters(xmin, ymin, dx, dy, nx, ny);
                sim[i_sim].setVarModelParameters(varModelSpectral);
                sim[i_sim].setSpecSimParam(seed+i_sim);
                sim[i_sim].generateSimulation();
                sim[i_sim].writeOutput(Tough2ViewerPRJ.AppFiles.work("SpecSim2.out"));
                sim_array2D=sim[i_sim].GetSimulatedValues();
                jTextField7.setText(Integer.toString(seed+i_sim));
            }
            catch (Exception e)
            {
                System.out.println("Error in the simulation... " + e.getMessage());
                Tough2ViewerPRJ.ErrorReporter.report(e);
            }
            update_VarioExperimentalArray2D();
            update_chart_Vario_2D(varioExp_data,h_array,jPanel7);
            update_chart_Histo_2D(jPanel9);
            createImageBackGround();
            simulations.add(sim_array2D);
            int i=model_list1.size();
            String sim_str=prefix_str+Integer.toString(i);
            model_list1.addElement(sim_str);
            update_chart_map(jPanel11);
                
        }   
        
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
        update_VarModelArray2D_SpecSim();
        update_chart_Vario_2D(varioModel_data,h_array,jPanel6);
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
        
        int[] i1=jList1.getSelectedIndices();
        List<String> Sim_name=jList1.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            double[][] original=(double[][])simulations.get(i1[i_sel]);
            int nx=original.length;
            int ny=original[0].length;
            double a =Double.parseDouble(jTextField9.getText());
            double b =Double.parseDouble(jTextField10.getText());
            double k =Double.parseDouble(jTextField11.getText());
            double[][] converted_array=new double[nx][ny];
            Statistics myStat=new Statistics();
            myStat.compute(sim_array2D);
            double mean=myStat.mean;
            for(int i=0;i<original.length;i++)
            {
                for(int j=0;j<original[0].length;j++)
                {
                    converted_array[i][j]=a+(b-a)/(1+Math.exp(-k*(original[i][j]-mean)));
                }
            }
            converted.add(converted_array);
            
            int i2=model_list2.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list2.addElement(Conv_str);
            model_list2.size();
            jList2.setSelectedIndex(model_list2.size()-1);
        }
    }//GEN-LAST:event_jButton9ActionPerformed

    private void jList1ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList1ValueChanged
        int i=jList1.getSelectedIndex();
        if(i<0)return;
        jList2.clearSelection();
        sim_array2D=(double[][])simulations.get(i);
        update_VarioExperimentalArray2D();
        update_chart_Vario_2D(varioExp_data,h_array,jPanel7);
        update_chart_Histo_2D(jPanel9);
        createImageBackGround();
         update_chart_map(jPanel11);
    }//GEN-LAST:event_jList1ValueChanged

    private void jList2ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList2ValueChanged
        int i=jList2.getSelectedIndex();
        if(i<0)return;
        jList1.clearSelection();
        sim_array2D=(double[][])converted.get(i);
        update_VarioExperimentalArray2D();
        update_chart_Vario_2D(varioExp_data,h_array,jPanel7);
        update_chart_Histo_2D(jPanel9);
        createImageBackGround();
        update_chart_map(jPanel11);
    }//GEN-LAST:event_jList2ValueChanged

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
        double xmin=Double.parseDouble(jTextField1.getText());
        double ymin=Double.parseDouble(jTextField2.getText());
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        String[] header=new String[converted.size()];
        if (returnVal == JFileChooser.APPROVE_OPTION)
        {
            filename = fc.getSelectedFile();
            double[][] all_data=new double[nx*ny][converted.size()+3];
            int id=0;
            for(int i_c=0;i_c<converted.size();i_c++)
            {   
                header[i_c]=(String)model_list2.get(i_c);
                double[][] temp=(double[][])converted.get(i_c);
                id=0;
                for (int i = 0; i < nx; i++)
                {
                    for (int j = 0; j < ny; j++)
                    {
                        double xcor = xmin + i * dx;
                        double ycor = ymin + j * dy;
                        all_data[id][0]=xcor;
                        all_data[id][1]=ycor;
                        all_data[id][2]=0.0;
                        all_data[id][3+i_c]=temp[i][j];
                        id++;
                    }       
                }
            }
            
            try
            {
                BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
                writer.write("x y z ");
                for(int i_c=0;i_c<header.length-1;i_c++)
                {
                    writer.write(header[i_c]+" ");
                } 
                writer.write(header[header.length-1]+"\n");
                for(int i=0;i<id;i++)
                {
                    for(int i_c=0;i_c<converted.size()+2;i_c++)
                    {
                         writer.write(all_data[i][i_c]+" ");
                    }
                    writer.write(all_data[i][converted.size()+2]+"\n");

                }
                writer.close();
    
            } 
            catch (Exception e)
            {
                Tough2ViewerPRJ.ErrorReporter.report(e);
            }
        }   
       
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton11ActionPerformed
                
        int[] i1=jList1.getSelectedIndices();
        List<String> Sim_name=jList1.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            double[][] original=(double[][])simulations.get(i1[i_sel]);
            int nx=original.length;
            int ny=original[0].length;
            double xmin =Double.parseDouble(jTextField13.getText());
            double xmax =Double.parseDouble(jTextField14.getText());
            double[][] converted_array=new double[nx][ny];
            Statistics myStat=new Statistics();
            myStat.compute(sim_array2D);
            double mean=myStat.mean;
            double ymin=Math.log(xmin);
            double ymax=Math.log(xmax);
            double k=0.5;
            for(int i=0;i<original.length;i++)
            {
                for(int j=0;j<original[0].length;j++)
                {
                    converted_array[i][j]=ymin+(ymax-ymin)/(1+Math.exp(-k*(original[i][j]-mean)));
                }
            }            
            for(int i=0;i<original.length;i++)
            {
                for(int j=0;j<original[0].length;j++)
                {
                    converted_array[i][j]=Math.exp(converted_array[i][j]);
                }
            }
            converted.add(converted_array);
            
            int i2=model_list2.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list2.addElement(Conv_str);
            model_list2.size();
            jList2.setSelectedIndex(model_list2.size()-1);
        }

    }//GEN-LAST:event_jButton11ActionPerformed

    private void jTextField16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField16ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField16ActionPerformed

    private void jButton12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton12ActionPerformed
        int n_realizations=Integer.parseInt(jTextField19.getText());
        String prefix_str=jTextField18.getText();
        SGSIM[] sim = new SGSIM[n_realizations];
        int seed=Integer.parseInt(jTextField37.getText());
        for(int i_sim=0;i_sim<n_realizations;i_sim++)
        {
            jTextField37.setText(Integer.toString(seed+i_sim));//each realization needs its own seed (it is written in the parameter file below)
            Update_and_WriteParameterDataToFIle();
            try
            {
                sim[i_sim]=new SGSIM();
                if(!sim[i_sim].SetWorkingPath(jTextField20.getText()))
                {
                    String err="working path not found. please check. Simulation Aborted";
                    JOptionPane.showMessageDialog(null, err);
                    return;
                }
                sim[i_sim].readparm();
                sim[i_sim].SGSIM_RUN();
                
                sim_array3D=sim[i_sim].GetSimValues();
                if(sim_array3D==null)return;
            }
            catch (Exception e)
            {
                System.out.println("Error in the simulation... " + e.getMessage());
                return;
            }
            //update_VarioExperimentalArray();
            //update_chart_Vario(varioExp_data,h_array,jPanel7);
            //update_chart_Histo();
            //createImageBackGround();
            simulations.add(sim_array3D);
            int i=model_list3.size();
            String sim_str=prefix_str+Integer.toString(i);
            model_list3.addElement(sim_str);
            //update_chart_map(jPanel11);
                
        }
        
//        SGSIM test=new SGSIM();
//        test.readparm();
//        test.SGSIM_RUN();
//        double[][] results=test.GetSimValues();
    }//GEN-LAST:event_jButton12ActionPerformed

    private void jTextField20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField20ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField20ActionPerformed

    private void jButton14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton14ActionPerformed
        Update_and_WriteParameterDataToFIle();
//        SgsimParameters =new SgsimPar();
//        SgsimParameters.xmn=Double.parseDouble(jTextField1.getText());
//        SgsimParameters.ymn=Double.parseDouble(jTextField2.getText());
//        SgsimParameters.zmn=Double.parseDouble(jTextField15.getText());
//        SgsimParameters.xsiz=Double.parseDouble(jTextField3.getText());
//        SgsimParameters.ysiz=Double.parseDouble(jTextField4.getText());
//        SgsimParameters.zsiz=Double.parseDouble(jTextField16.getText());
//        SgsimParameters.nx=Integer.parseInt(jTextField5.getText());
//        SgsimParameters.ny=Integer.parseInt(jTextField6.getText());
//        SgsimParameters.nz=Integer.parseInt(jTextField17.getText());
//        
//        SgsimParameters.AbsolutePath=jTextField20.getText();
//        SgsimParameters.datafl=jTextField56.getText();
//        String[] parts=jTextField21.getText().trim().split("\\s+");
//        SgsimParameters.ixl = Integer.parseInt(parts[0]);
//        SgsimParameters.iyl = Integer.parseInt(parts[1]);
//        SgsimParameters.izl = Integer.parseInt(parts[2]);
//        SgsimParameters.ivrl = Integer.parseInt(parts[3]);
//        SgsimParameters.iwt = Integer.parseInt(parts[4]);
//        SgsimParameters.isecvr = Integer.parseInt(parts[5]);
//        SgsimParameters.tmin=Double.parseDouble(jTextField22.getText());
//        SgsimParameters.tmax=Double.parseDouble(jTextField23.getText());
//        SgsimParameters.itrans=0;
//        if(jCheckBox1.isSelected())SgsimParameters.itrans=1;
//        SgsimParameters.transfl=jTextField24.getText();
//        SgsimParameters.ismooth=0;
//        if(jCheckBox2.isSelected())SgsimParameters.ismooth=1;
//        SgsimParameters.smthfl=jTextField25.getText();
//        parts=jTextField26.getText().trim().split("\\s+");
//        SgsimParameters.isvr = Integer.parseInt(parts[0]);
//        SgsimParameters.iswt = Integer.parseInt(parts[1]);
//        SgsimParameters.zmin=Double.parseDouble(jTextField27.getText());
//        SgsimParameters.zmax=Double.parseDouble(jTextField28.getText());
//        SgsimParameters.ltail=Integer.parseInt(jTextField29.getText());
//        SgsimParameters.ltpar=Double.parseDouble(jTextField31.getText());
//        SgsimParameters.utail=Integer.parseInt(jTextField30.getText());
//        SgsimParameters.utpar=Double.parseDouble(jTextField32.getText());
//        SgsimParameters.idbg=Integer.parseInt(jTextField33.getText());
//        SgsimParameters.dbgfl=jTextField34.getText();
//        SgsimParameters.outfl=jTextField35.getText();
//        SgsimParameters.nsim=Integer.parseInt(jTextField36.getText());
//        SgsimParameters.seedNumber=Integer.parseInt(jTextField37.getText());
//        SgsimParameters.ndmin=Integer.parseInt(jTextField38.getText());
//        SgsimParameters.ndmax=Integer.parseInt(jTextField39.getText());
//        SgsimParameters.nodmax=Integer.parseInt(jTextField40.getText());
//        SgsimParameters.sstrat=0;
//        if(jCheckBox3.isSelected())SgsimParameters.sstrat=1;
//        SgsimParameters.mults=Integer.parseInt(jTextField41.getText());
//        SgsimParameters.nmult=Integer.parseInt(jTextField42.getText());
//        SgsimParameters.noct=Integer.parseInt(jTextField43.getText());
//        SgsimParameters.radius=Double.parseDouble(jTextField44.getText());
//        SgsimParameters.radius1=Double.parseDouble(jTextField45.getText());
//        SgsimParameters.radius2=Double.parseDouble(jTextField46.getText());
//        SgsimParameters.radsqd = SgsimParameters.radius * SgsimParameters.radius;
//        SgsimParameters.sanis1 = SgsimParameters.radius1 / SgsimParameters.radius;
//        SgsimParameters.sanis2 = SgsimParameters.radius2 / SgsimParameters.radius;
//        SgsimParameters.sang1=Double.parseDouble(jTextField47.getText());
//        SgsimParameters.sang2=Double.parseDouble(jTextField48.getText());
//        SgsimParameters.sang3=Double.parseDouble(jTextField49.getText());
//        SgsimParameters.ktype=Integer.parseInt(jTextField50.getText());
//        SgsimParameters.colocorr=Double.parseDouble(jTextField51.getText());
//        SgsimParameters.varred=Double.parseDouble(jTextField52.getText());
//        SgsimParameters.lvmfl=jTextField53.getText();
//        SgsimParameters.icollvm=Integer.parseInt(jTextField54.getText());
//        SgsimParameters.nst=jComboBox1.getSelectedIndex()+1;
//        SgsimParameters.c0[0] = Double.parseDouble(jTextField55.getText());
//        int n_rows=jTable1.getRowCount();
//        SgsimParameters.it=new int[n_rows];
//        SgsimParameters.cc=new double[n_rows];
//        SgsimParameters.ang1=new double[n_rows];
//        SgsimParameters.ang2=new double[n_rows];
//        SgsimParameters.ang3=new double[n_rows];
//        SgsimParameters.aa=new double[n_rows];
//        SgsimParameters.aa1=new double[n_rows];
//        SgsimParameters.aa2=new double[n_rows];
//        for(int i=0;i<n_rows;i++)
//        {
//                String value=(String)jTable1.getValueAt(i, 0);
//                SgsimParameters.it[i]=Integer.parseInt(value);
//                
//                value=(String)jTable1.getValueAt(i, 1);
//                SgsimParameters.cc[i]=Double.parseDouble(value);
//                
//                value=(String)jTable1.getValueAt(i, 2);
//                SgsimParameters.ang1[i]=Double.parseDouble(value);
//                
//                value=(String)jTable1.getValueAt(i, 3);
//                SgsimParameters.ang2[i]=Double.parseDouble(value);
//                
//                value=(String)jTable1.getValueAt(i, 4);
//                SgsimParameters.ang3[i]=Double.parseDouble(value);
//                
//                value=(String)jTable1.getValueAt(i, 5);
//                SgsimParameters.aa[i]=Double.parseDouble(value);
//                
//                value=(String)jTable1.getValueAt(i, 6);
//                SgsimParameters.aa1[i]=Double.parseDouble(value);
//                
//                value=(String)jTable1.getValueAt(i, 7);
//                SgsimParameters.aa2[i]=Double.parseDouble(value);
//        }
//        SgsimParameters.WriteParametersFile();
    }//GEN-LAST:event_jButton14ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
       int number_of_structures=jComboBox1.getSelectedIndex()+1;
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();
        int rowcount=model.getRowCount();
        if(model.getRowCount()>number_of_structures)
        {
            for(int i=0;i<rowcount-number_of_structures;i++)
            {
                model.removeRow(model.getRowCount()-1);
            }
        }else if(model.getRowCount()<number_of_structures)
        {
            for(int i=0;i<number_of_structures-rowcount;i++)
            {
                model.addRow(new Object[]{"1","0.0","0.0","0.0","0.0","0.0","0.0","0.0"});
            }
        }
       
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jTextField57ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField57ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField57ActionPerformed

    private void jTextField59ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField59ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField59ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
        JFileChooser chooser;
        String choosertitle="Select working Folder";    
        chooser = new JFileChooser(); 
        chooser.setCurrentDirectory(new java.io.File("."));
        chooser.setDialogTitle(choosertitle);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        //
        // disable the "All files" option.
        //
        chooser.setAcceptAllFileFilterUsed(false);
        //    
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        { 
          System.out.println("getCurrentDirectory(): " 
             +  chooser.getCurrentDirectory());
          jTextField20.setText(chooser.getSelectedFile()+java.io.File.separator);
          Tough2Viewer.dataobj.GeoStatToolSGSIMFolder=jTextField20.getText();
          Tough2Viewer.dataobj.write_tough2viewer_settings();
          System.out.println("getSelectedFile() : " 
             +  chooser.getSelectedFile());
          }
        else
        {
          System.out.println("No Selection ");
        }
        Tough2Viewer.dataobj.GeoStatToolSGSIMFolder=jTextField20.getText();
    }//GEN-LAST:event_jButton13ActionPerformed

    private void jButton15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton15ActionPerformed
        int[] i1=jList3.getSelectedIndices();
        List<String> Sim_name=jList3.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            double[][][] original=(double[][][])simulations.get(i1[i_sel]);
            int nx=original.length;
            int ny=original[0].length;
            int nz=original[0][0].length;
            double a =Double.parseDouble(jTextField57.getText());
            double b =Double.parseDouble(jTextField58.getText());
            double k =Double.parseDouble(jTextField59.getText());
            double[][][] converted_array=new double[nx][ny][nz];
            Statistics myStat=new Statistics();
            myStat.compute(original);
            double mean=myStat.mean;
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    for(int k1=0;k1<nz;k1++)
                    {
                        
                        converted_array[i][j][k1]=a+(b-a)/(1+Math.exp(-k*(original[i][j][k1]-mean)));
                    }
                }
            }            
            
            converted.add(converted_array);
            
            int i2=model_list4.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list4.addElement(Conv_str);
            model_list4.size();
            jList4.setSelectedIndex(model_list4.size()-1);
        }
    }//GEN-LAST:event_jButton15ActionPerformed

    private void jList3ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList3ValueChanged
        int i=jList3.getSelectedIndex();
        if(i<0)return;
        jList4.clearSelection();
        sim_array3D=(double[][][])simulations.get(i);
        update_VarioExperimentalArrayGridded3D();
        update_chart_Vario_3D(varioExp_data,h_array,jPanel19);
        update_chart_Histo_3D(jPanel20);
//        createImageBackGround();
//         update_chart_map(jPanel11);
    }//GEN-LAST:event_jList3ValueChanged

    private void jList4ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList4ValueChanged
       int i=jList4.getSelectedIndex();
        if(i<0)return;
        jList3.clearSelection();
        sim_array3D=(double[][][])converted.get(i);
        update_VarioExperimentalArrayGridded3D();
        update_chart_Vario_3D(varioExp_data,h_array,jPanel19);
        update_chart_Histo_3D(jPanel20);
//        createImageBackGround();
//        update_chart_map(jPanel11);
    }//GEN-LAST:event_jList4ValueChanged

    private void jButton16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton16ActionPerformed
                
        int[] i1=jList3.getSelectedIndices();
        List<String> Sim_name=jList3.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            double[][][] original=(double[][][])simulations.get(i1[i_sel]);
            int nx=original.length;
            int ny=original[0].length;
            int nz=original[0][0].length;
            double xmin =Double.parseDouble(jTextField60.getText());
            double xmax =Double.parseDouble(jTextField61.getText());
            double[][][] converted_array=new double[nx][ny][nz];
            Statistics myStat=new Statistics();
            myStat.compute(sim_array3D);
            double mean=myStat.mean;
            double ymin=Math.log(xmin);
            double ymax=Math.log(xmax);
            double k1=0.5;
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    for(int k=0;k<nz;k++)
                    {
                        converted_array[i][j][k]=ymin+(ymax-ymin)/(1+Math.exp(-k1*(original[i][j][k]-mean)));
                    }
                }
            }            
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    for(int k=0;k<nz;k++)
                    {
                        converted_array[i][j][k]=Math.exp(converted_array[i][j][k]);
                    }
                }
            }
            converted.add(converted_array);
            
            int i2=model_list4.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list4.addElement(Conv_str);
            model_list4.size();
            jList4.setSelectedIndex(model_list4.size()-1);
        }
    }//GEN-LAST:event_jButton16ActionPerformed

    private void jButton17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton17ActionPerformed
        int[] i1=jList3.getSelectedIndices();
        List<String> Sim_name=jList3.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            double[][][] original=(double[][][])simulations.get(i1[i_sel]);
            int nx=original.length;
            int ny=original[0].length;
            int nz=original[0][0].length;
            double aa =Double.parseDouble(jTextField62.getText());
            double bb =Double.parseDouble(jTextField63.getText());
            double[][][] converted_array=new double[nx][ny][nz];
            Statistics myStat=new Statistics();
            myStat.compute(sim_array3D);
            double mean=myStat.mean;
            
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    for(int k=0;k<nz;k++)
                    {
                        converted_array[i][j][k]=bb+aa*original[i][j][k];
                    }
                }
            }            
            
            converted.add(converted_array);
            
            int i2=model_list4.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list4.addElement(Conv_str);
            model_list4.size();
            jList4.setSelectedIndex(model_list4.size()-1);
        }
    }//GEN-LAST:event_jButton17ActionPerformed

    private void jButton18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton18ActionPerformed
        double xmin=Double.parseDouble(jTextField1.getText());
        double ymin=Double.parseDouble(jTextField2.getText());
        double zmin=Double.parseDouble(jTextField15.getText());
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        double dz=Double.parseDouble(jTextField16.getText());
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        int nz=Integer.parseInt(jTextField17.getText());
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        String[] header=new String[converted.size()];
        if (returnVal == JFileChooser.APPROVE_OPTION)
        {
            filename = fc.getSelectedFile();
            double[][] all_data=new double[nx*ny*nz][converted.size()+3];
            int id=0;
            for(int i_c=0;i_c<converted.size();i_c++)
            {   
                header[i_c]=(String)model_list4.get(i_c);
                double[][][] temp=(double[][][])converted.get(i_c);
                id=0;
                for (int k = 0; k < nz; k++)
                {
                    for (int j = 0; j < ny; j++)
                    {
                        for (int i = 0; i < nx; i++)
                        {
                            double xcor = xmin + i * dx;
                            double ycor = ymin + j * dy;
                            double zcor = zmin + k * dz;
                            all_data[id][0]=xcor;
                            all_data[id][1]=ycor;
                            all_data[id][2]=zcor;
                            all_data[id][3+i_c]=temp[i][j][k];
                            id++;
                        }
                    }       
                }
            }
            
            try
            {
                BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
                writer.write("x y z");
                for(int i_c=0;i_c<header.length-1;i_c++)
                {
                    writer.write(" "+header[i_c]);
                } 
                writer.write(" "+header[header.length-1]+"\n");
                for(int i=0;i<id;i++)
                {
                    for(int i_c=0;i_c<converted.size()+2;i_c++)
                    {
                         writer.write(all_data[i][i_c]+" ");
                    }
                    writer.write(all_data[i][converted.size()+2]+"\n");

                }
                writer.close();
    
            } 
            catch (Exception e)
            {
                Tough2ViewerPRJ.ErrorReporter.report(e);
            }
        }   
    }//GEN-LAST:event_jButton18ActionPerformed

    private void jButton19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton19ActionPerformed
        TBSIM myTBSIM=new TBSIM();
        
        double[][] results=myTBSIM.test();
        
        myTBSIM.WriteDummyParametersFile();
        myTBSIM.ParameterWriteToFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        myTBSIM.ParameterReadFromFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        jTextField3.setText(Double.toString(myTBSIM.dx));
        jTextField4.setText(Double.toString(myTBSIM.dy));
        jTextField16.setText(Double.toString(myTBSIM.dz));
        jTextField1.setText(Double.toString(myTBSIM.x0));
        jTextField2.setText(Double.toString(myTBSIM.y0));
        jTextField15.setText(Double.toString(myTBSIM.z0));
        jTextField5.setText(Integer.toString(myTBSIM.nx));
        jTextField6.setText(Integer.toString(myTBSIM.ny));
        jTextField17.setText(Integer.toString(myTBSIM.nz));
        simu_coordinates=new double[results.length][3];
        int pippo=0;
        double[][][][] matrixresults=myTBSIM.SimuResults4DMtx;
        int nx=myTBSIM.nx;
        int ny=myTBSIM.ny;
        int nz=myTBSIM.nz;
        int n_realiz=myTBSIM.nrealiz;
        
       
        String prefix_str=jTextField88.getText();
        for(int i_r=0;i_r<n_realiz;i_r++){
            double[][][] tmp_sim_array3D=new double[nx][ny][nz];
            for(int i=0;i<nx;i++)
            {
                for(int j=0;j<ny;j++)
                {
                    
                    for(int k=0;k<nz;k++)
                    {
                        double a=matrixresults[i][j][k][i_r];
                        tmp_sim_array3D[i][j][k]=a;
                    }
                }
            }
            simulations.add(tmp_sim_array3D);
            int k=model_list5.size();
            String sim_str=prefix_str+Integer.toString(k);
            model_list5.addElement(sim_str);
        }
        jList5.setSelectedIndex(0);
//        update_VarioExperimentalArrayGridded3D();
//        update_chart_Vario_3D(varioExp_data,h_array,jPanel28_Plot3DVarTB);
//        createImageBackGround();
//        update_chart_map(jPanel11);
    }//GEN-LAST:event_jButton19ActionPerformed

    /** Sorted distinct values of v (values closer than tol are the same value). */
    private double[] distinctSorted(double[] v, double tol) {
        double[] c = v.clone();
        java.util.Arrays.sort(c);
        java.util.ArrayList<Double> out = new java.util.ArrayList<Double>();
        for (int i = 0; i < c.length; i++) {
            if (out.isEmpty() || c[i] - out.get(out.size() - 1) > tol) {
                out.add(c[i]);
            }
        }
        double[] r = new double[out.size()];
        for (int i = 0; i < r.length; i++) {
            r[i] = out.get(i);
        }
        return r;
    }

    /** Grid spacing of a sorted set of block centres; returns {spacing, max deviation of the spacings}. */
    private double[] spacingOf(double[] u, double single_block_width) {
        if (u.length < 2) {
            return new double[]{single_block_width, 0.0};
        }
        double sp = (u[u.length - 1] - u[0]) / (u.length - 1);
        double dev = 0.0;
        for (int i = 1; i < u.length; i++) {
            dev = Math.max(dev, Math.abs((u[i] - u[i - 1]) - sp));
        }
        return new double[]{sp, dev};
    }

    /** Sets the grid fields (first cell centre, cell size, number of cells) to the grid of the loaded TOUGH model. */
    private void jButton39ActionPerformed(java.awt.event.ActionEvent evt) {
        if (!Tough2Viewer.dataobj.get_dataLoaded() || Tough2Viewer.dataobj.get_nxyz() < 1) {
            JOptionPane.showMessageDialog(this, "No model is loaded. Please read the TOUGH2 mesh or input file first.");
            return;
        }
        int n = Tough2Viewer.dataobj.get_nxyz();
        double[] x = new double[n];
        double[] y = new double[n];
        double[] z = new double[n];
        for (int i = 0; i < n; i++) {
            x[i] = Tough2Viewer.dataobj.get_Xo(i);
            y[i] = Tough2Viewer.dataobj.get_Yo(i);
            z[i] = Tough2Viewer.dataobj.get_Zo(i);
        }
        double[] ux = distinctSorted(x, 1.0e-6 * Math.max(1.0, Math.abs(x[0])));
        double[] uy = distinctSorted(y, 1.0e-6 * Math.max(1.0, Math.abs(y[0])));
        double[] uz = distinctSorted(z, 1.0e-6 * Math.max(1.0, Math.abs(z[0])));
        double wx = Tough2Viewer.dataobj.get_DimBlockX_Left(0) + Tough2Viewer.dataobj.get_DimBlockX_Right(0);
        double wy = Tough2Viewer.dataobj.get_DimBlockY_Front(0) + Tough2Viewer.dataobj.get_DimBlockY_Back(0);
        double wz = Tough2Viewer.dataobj.get_DimBlockZ_Bottom(0) + Tough2Viewer.dataobj.get_DimBlockZ_Top(0);
        double[] sx = spacingOf(ux, wx > 0 ? wx : 1.0);
        double[] sy = spacingOf(uy, wy > 0 ? wy : 1.0);
        double[] sz = spacingOf(uz, wz > 0 ? wz : 1.0);
        jTextField1.setText(String.valueOf(ux[0]));
        jTextField2.setText(String.valueOf(uy[0]));
        jTextField15.setText(String.valueOf(uz[0]));
        jTextField3.setText(String.valueOf(sx[0]));
        jTextField4.setText(String.valueOf(sy[0]));
        jTextField16.setText(String.valueOf(sz[0]));
        jTextField5.setText(String.valueOf(ux.length));
        jTextField6.setText(String.valueOf(uy.length));
        jTextField17.setText(String.valueOf(uz.length));
        boolean regular = (long) ux.length * uy.length * uz.length == n
                && sx[1] <= 1.0e-3 * Math.abs(sx[0]) && sy[1] <= 1.0e-3 * Math.abs(sy[0]) && sz[1] <= 1.0e-3 * Math.abs(sz[0]);
        if (!regular) {
            JOptionPane.showMessageDialog(this, "The grid of the model is not a regular grid (" + ux.length + " x " + uy.length + " x " + uz.length
                    + " = " + ((long) ux.length * uy.length * uz.length) + " positions for " + n + " blocks, or the cell size changes).\n"
                    + "The values have been set to the bounding regular grid; please check them before using the grid.",
                    "Set as the current grid", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
      String FilePathString = Tough2Viewer.dataobj.get_WorkingPath();
        final JFileChooser fc = new JFileChooser(FilePathString);
        int returnVal = fc.showSaveDialog(this);
        if (returnVal == JFileChooser.APPROVE_OPTION) {
            filename = fc.getSelectedFile();
            readGridParametersFromFile() ;
        }
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
       int number_of_structures=jComboBox2.getSelectedIndex()+1;
        DefaultTableModel model = (DefaultTableModel) jTable2.getModel();
        int rowcount=model.getRowCount();
        if(model.getRowCount()>number_of_structures)
        {
            for(int i=0;i<rowcount-number_of_structures;i++)
            {
                model.removeRow(model.getRowCount()-1);
            }
        }else if(model.getRowCount()<number_of_structures)
        {
            for(int i=0;i<number_of_structures-rowcount;i++)
            {
                model.addRow(new Object[]{"1","0.0","10.0","10.0","10.0","0.0","0.0","0.0","1.0","1000"});
            }
        }
       
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jButton25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton25ActionPerformed
        
        
        
        TBSIM myTBSIM=new TBSIM();
        GetTBSIM_parametersFromGUI(myTBSIM);
        for (int i = 0; i < myTBSIM.model.length; i++) {
            if (myTBSIM.cc[i] < myTBSIM.eps) {
                //invalid structure
                String output = "Wrong cc for structure\nTBSIM Simulation aborted!";
                Tough2Viewer.toLogFile(output);
                JOptionPane.showMessageDialog(null, output);
                output = "The wrong structure was:"+Integer.toString(i);
                JOptionPane.showMessageDialog(null, output);
                return;
            }
        }
        if(myTBSIM.conditioned&&myTBSIM.radius[0]<myTBSIM.eps)
        {
            
            String title = "Warning";
            String message = "Search Radius=0, but simulation is supposed to be conditioned.\nNo conditioning data will be used!\nDo you want to continue execution?";
            // Custom button labels
            Object[] options = {"Continue", "Stop"};
            int choice = JOptionPane.showOptionDialog(
                    null,
                    message,
                    title,
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.WARNING_MESSAGE,
                    null,
                    options,
                    options[0] // default button
            );
            if (choice == 0) {
                // User clicked "Continue"
                System.out.println("Continuing execution\u2026");
                // TODO: proceed with your logic
            } else if (choice == 1) {
                // User clicked "Stop"
                System.out.println("Execution stopped at user request.");
                return;
            } else {
                // Dialog closed without a choice (e.g., X)
                return;
            }

        }
        scattered=myTBSIM.scattered;
        if(scattered)myTBSIM.set_simu_scattered_coord();
        if(myTBSIM.conditioned){
            int i=myTBSIM.set_simu_conditioning_data();
            if(i<0)
            {
                String output = "Wrong column for conditioning data\nTBSIM Simulation aborted!";
                Tough2Viewer.toLogFile(output);
                JOptionPane.showMessageDialog(null, output);
                output = "The selected column was:"+Integer.toString(i);
                JOptionPane.showMessageDialog(null, output);
                return;
            }
        }
        if(scattered)
        {
            if(myTBSIM.ntok<myTBSIM.simucoord.length)myTBSIM.ntok=myTBSIM.simucoord.length;
        }
        if(myTBSIM.nscore_transformData)myTBSIM.set_back_transform();
        myTBSIM.ParameterWriteToFile(Tough2ViewerPRJ.AppFiles.work("TBSIM_LASt_run.par"));

        String prefix_str=jTextField88.getText();
        if(!myTBSIM.scattered)
        {
            myTBSIM.runTurningBandsSimulation();
            double[][][][] matrixresults=myTBSIM.SimuResults4DMtx;
            int nx=myTBSIM.nx;
            int ny=myTBSIM.ny;
            int nz=myTBSIM.nz;
            
            //sim_array2D=new double[nx][ny];
            for(int i_sim=0;i_sim<myTBSIM.nrealiz;i_sim++){
                double[][][] results=new double[nx][ny][nz];
                for(int i=0;i<nx;i++)
                {
                    for(int j=0;j<ny;j++)
                    {
              //          sim_array2D[i][j]=matrixresults[i][j][0][0];
                        for(int k=0;k<nz;k++)
                        {
                            double a=matrixresults[i][j][k][i_sim];
                            results[i][j][k]=a;
                        }
                    }
                }
                simulations.add(results);
                int k=model_list5.size();
                String sim_str=prefix_str+Integer.toString(k);
                model_list5.addElement(sim_str);
            }
//            update_VarioExperimentalArrayGridded3D();
//            update_chart_Vario_3D(varioExp_data,h_array,jPanel28_Plot3DVarTB);
//            createImageBackGround();//jpanel29....muust be
        }
        else
        {
            //procedure for scattered location like voronoi grids...
            double[][] results=myTBSIM.runTurningBandsSimulation();
            x_min=myTBSIM.x0;
            y_min=myTBSIM.y0;
            z_min=myTBSIM.z0;
            x_max=myTBSIM.x_max;
            y_max=myTBSIM.y_max;
            z_max=myTBSIM.z_max;

            jTextField3.setText(Double.toString(myTBSIM.dx));
            jTextField4.setText(Double.toString(myTBSIM.dy));
            jTextField16.setText(Double.toString(myTBSIM.dz));
            jTextField1.setText(Double.toString(myTBSIM.x0));
            jTextField2.setText(Double.toString(myTBSIM.y0));
            jTextField15.setText(Double.toString(myTBSIM.z0));
            jTextField5.setText(Integer.toString(myTBSIM.nx));
            jTextField6.setText(Integer.toString(myTBSIM.ny));
            jTextField17.setText(Integer.toString(myTBSIM.nz));
            simu_coordinates=new double[results.length][3];
            int n_realiz=results[0].length-3;
            for(int i=0;i<n_realiz;i++)
            {
                double[] SimRes=new double[results.length];
                for(int j=0;j<results.length;j++)
                {
                    for(int k=0;k<3;k++)simu_coordinates[j][k]=results[j][k];
                    SimRes[j]=results[j][3+i];
                }
                simulations.add(SimRes);
                int k=model_list5.size();
                String sim_str=prefix_str+Integer.toString(k);
                model_list5.addElement(sim_str);
            }
            myTBSIM.WriteDummyParametersFile();
            myTBSIM.ParameterWriteToFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
            //myTBSIM.ParameterReadFromFile("TBSIM2.par");
            jTextField3.setText(Double.toString(myTBSIM.dx));
            jTextField4.setText(Double.toString(myTBSIM.dy));
            jTextField16.setText(Double.toString(myTBSIM.dx));
        }
        //update_chart_map(jPanel29);
        int dummy_done=0;
    }//GEN-LAST:event_jButton25ActionPerformed

    private void jButton27ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton27ActionPerformed
        
        
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new java.io.File(TBSiMWorkingFolder));
        // Sets the filter for .par and .txt files and all files
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Parameter files (*.par, *.txt)", "par", "txt");
        fileChooser.setFileFilter(filter);
        fileChooser.setAcceptAllFileFilterUsed(true); // also allows *.*

        fileChooser.setDialogTitle("Select a parameter file");

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            System.out.println("Selected file: " + selectedFile.getAbsolutePath());
            TBSIM myTBSIM=new TBSIM();
            if (myTBSIM.ParameterReadFromFile(selectedFile.getAbsolutePath())) {
                // The file does not say whether the simulation is conditioned: search radii of zero mean unconditioned
                myTBSIM.conditioned = myTBSIM.radius[0] > myTBSIM.eps;
                updateGUIFromTBSIM(myTBSIM);
            }
        } else {
            System.out.println("File selection cancelled.");
            
        }

        
        
    }//GEN-LAST:event_jButton27ActionPerformed

    private void jButton26ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton26ActionPerformed
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setCurrentDirectory(new java.io.File(TBSiMWorkingFolder));
        // Sets the filter for .par and .txt files and all files
        FileNameExtensionFilter filter = new FileNameExtensionFilter("Parameter files (*.par, *.txt)", "par", "txt");
        fileChooser.setFileFilter(filter);
        fileChooser.setAcceptAllFileFilterUsed(true); // also allows *.*

        fileChooser.setDialogTitle("Select a parameter file");

        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            System.out.println("Selected file: " + selectedFile.getAbsolutePath());
            TBSIM myTBSIM=new TBSIM();
            GetTBSIM_parametersFromGUI(myTBSIM);
            myTBSIM.ParameterWriteToFile(selectedFile.getAbsolutePath());
        } else {
            System.out.println("File selection cancelled.");
            
        }
    }//GEN-LAST:event_jButton26ActionPerformed

    private void jButton28ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton28ActionPerformed
        TBSIM myTBSIM=new TBSIM();
        myTBSIM.setTestN2();
        
        double[][] results=myTBSIM.test();
        simu_coordinates=new double[results.length][3];
        
        myTBSIM.WriteDummyParametersFile();
        myTBSIM.ParameterWriteToFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        myTBSIM.ParameterReadFromFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
         jTextField3.setText(Double.toString(myTBSIM.dx));
        jTextField4.setText(Double.toString(myTBSIM.dy));
        jTextField16.setText(Double.toString(myTBSIM.dz));
        jTextField1.setText(Double.toString(myTBSIM.x0));
        jTextField2.setText(Double.toString(myTBSIM.y0));
        jTextField15.setText(Double.toString(myTBSIM.z0));
        jTextField5.setText(Integer.toString(myTBSIM.nx));
        jTextField6.setText(Integer.toString(myTBSIM.ny));
        jTextField17.setText(Integer.toString(myTBSIM.nz));
        
        int pippo=0;
        double[][][][] matrixresults=myTBSIM.SimuResults4DMtx;
        int nx=myTBSIM.nx;
        int ny=myTBSIM.ny;
        int nz=myTBSIM.nz;
        sim_array3D=new double[nx][ny][nz];
        
        
        
        for(int i=0;i<nx;i++)
        {
            for(int j=0;j<ny;j++)
            {
                
                for(int k=0;k<nz;k++)
                {
                    double a=matrixresults[i][j][k][0];
                    sim_array3D[i][j][k]=a;
                }
            }
        }
        update_VarioExperimentalArrayGridded3D();
        update_chart_Vario_3D(varioExp_data,h_array,jPanel28_Plot3DVarTB);
        //createImageBackGround();
        //update_chart_map(jPanel11);
    }//GEN-LAST:event_jButton28ActionPerformed

    private void jTextField89ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField89ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField89ActionPerformed

    private void jTextField91ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField91ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField91ActionPerformed

    private void jButton29ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton29ActionPerformed
        int[] i1=jList5.getSelectedIndices();
        List<String> Sim_name=jList5.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            if(scattered)
            {
                double[] original=(double[])simulations.get(i1[i_sel]);
                double a =Double.parseDouble(jTextField89.getText());
                double b =Double.parseDouble(jTextField90.getText());
                double k =Double.parseDouble(jTextField91.getText());
                double[] converted_array=new double[original.length];
                Statistics myStat=new Statistics();
                myStat.compute(original);
                double mean=myStat.mean;
                for(int i=0;i<original.length;i++)
                {
                    converted_array[i]=a+(b-a)/(1+Math.exp(-k*(original[i]-mean)));
                }            
                converted.add(converted_array);
            }
            else
            {
                double[][][] original=(double[][][])simulations.get(i1[i_sel]);
                int nx=original.length;
                int ny=original[0].length;
                int nz=original[0][0].length;
                double a =Double.parseDouble(jTextField89.getText());
                double b =Double.parseDouble(jTextField90.getText());
                double k =Double.parseDouble(jTextField91.getText());
                double[][][] converted_array=new double[nx][ny][nz];
                Statistics myStat=new Statistics();
                myStat.compute(original);
                double mean=myStat.mean;
                for(int i=0;i<nx;i++)
                {
                    for(int j=0;j<ny;j++)
                    {
                        for(int k1=0;k1<nz;k1++)
                        {
                            converted_array[i][j][k1]=a+(b-a)/(1+Math.exp(-k*(original[i][j][k1]-mean)));
                        }
                    }
                }            

                converted.add(converted_array);
            }
            int i2=model_list6.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list6.addElement(Conv_str);
            model_list6.size();
            jList6.setSelectedIndex(model_list6.size()-1);
        }       
    }//GEN-LAST:event_jButton29ActionPerformed

    private void jButton30ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton30ActionPerformed
        int[] i1=jList5.getSelectedIndices();
        List<String> Sim_name=jList5.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            if(scattered)
            {
                double[] original=(double[])simulations.get(i1[i_sel]);
                double xmin =Double.parseDouble(jTextField92.getText());
                double xmax =Double.parseDouble(jTextField93.getText());
                double[] converted_array=logNormalTransform_min_max(original,xmin,xmax);
                converted.add(converted_array);
            }
            else
            {
                double[][][] original=(double[][][])simulations.get(i1[i_sel]);
                double xmin =Double.parseDouble(jTextField92.getText());
                double xmax =Double.parseDouble(jTextField93.getText());
                double[][][] converted_array=logNormalTransform_min_max(original,xmin,xmax);
                converted.add(converted_array);
            }
            int i2=model_list6.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list6.addElement(Conv_str);
            model_list6.size();
            jList6.setSelectedIndex(model_list6.size()-1);
        }
    }//GEN-LAST:event_jButton30ActionPerformed
    private double[] logNormalTransform_min_max(double[] original, double xmin, double xmax)
    {
        double[] converted_array=new double[original.length];
        Statistics myStat=new Statistics();
        myStat.compute(original);
        double mean=myStat.mean;
        double devstd=myStat.variance;
        double logMin = Math.log(xmin);
        double logMax = Math.log(xmax);
        double logSpan = logMax - logMin;
        for(int i=0;i<original.length;i++)
        {
            double z=(original[i]-mean)/devstd;
            double u= 0.5 * (1.0 + erf(z / Math.sqrt(2.0)));
            u = clamp(u, 1e-15, 1.0 - 1e-15);
            converted_array[i] = Math.exp(logMin + u * logSpan);
        } 
        return converted_array;
    }
    private double[] logNormalTransform_min_mean(double[] original, double xmin, double mean)
    {
        double tolerance=0.01;
        double xmax=findXmaxByBisection(original,xmin,mean,mean,100,tolerance,200);
        double[] converted_array=logNormalTransform_min_max(original,xmin,xmax);
        
        return converted_array;
    }
    private double[][][] logNormalTransform_min_mean(double[][][] original, double xmin, double mean)
    {
        double tolerance=0.01;
        double xmax=findXmaxByBisection(original,xmin,mean,mean,100,tolerance,200);
        double[][][] converted_array=logNormalTransform_min_max(original,xmin,xmax);
        return converted_array;
    }
    
    private double findXmaxByBisection(
        double[] original,
        double xmin,
        double meanTarget,
        double initialLow,
        double initialHigh,
        double tol,
        int maxIter
    ) 
    {
        double low = initialLow;
        double high = initialHigh;
        double[] tmp_array_low=logNormalTransform_min_max(original,xmin,low);
        double[] tmp_array_high=logNormalTransform_min_max(original,xmin,high);
        Statistics myStat_low=new Statistics();
        myStat_low.compute(tmp_array_low);
        Statistics myStat_high=new Statistics();
        myStat_high.compute(tmp_array_high);
        double fLow = meanTarget-myStat_low.mean;
        double fHigh = meanTarget-myStat_high.mean;
        if (fLow * fHigh > 0)
        {
            //error 
        }
        double mid=0.0;
        for (int iter = 0; iter < maxIter; iter++)
        {
            mid = 0.5 * (low + high);
            double[] tmp_array_mid=logNormalTransform_min_max(original,xmin,mid);
            Statistics myStat_mid=new Statistics();
            myStat_mid.compute(tmp_array_mid);
            double fMid = meanTarget-myStat_mid.mean;
            if (Math.abs(fMid) < tol)
                return mid;
            if (fLow * fMid < 0)
            {
                high = mid;
                fHigh = fMid;
            } else
            {
                low = mid;
                fLow = fMid;
            }
        }
        return 0.5 * (low + high);
    }
    private double findXmaxByBisection(
        double[][][] original,
        double xmin,
        double meanTarget,
        double initialLow,
        double initialHigh,
        double tol,
        int maxIter
    ) 
    {
        double low = initialLow;
        double high = initialHigh;
        double[][][] tmp_array_low=logNormalTransform_min_max(original,xmin,low);
        double[][][] tmp_array_high=logNormalTransform_min_max(original,xmin,high);
        Statistics myStat_low=new Statistics();
        myStat_low.compute(tmp_array_low);
        Statistics myStat_high=new Statistics();
        myStat_high.compute(tmp_array_high);
        double fLow = meanTarget-myStat_low.mean;
        double fHigh = meanTarget-myStat_high.mean;
        if (fLow * fHigh > 0)
        {
            //error 
        }
        double mid=0.0;
        for (int iter = 0; iter < maxIter; iter++)
        {
            mid = 0.5 * (low + high);
            double[][][] tmp_array_mid=logNormalTransform_min_max(original,xmin,mid);
            Statistics myStat_mid=new Statistics();
            myStat_mid.compute(tmp_array_mid);
            double fMid = meanTarget-myStat_mid.mean;
            if (Math.abs(fMid) < tol)
                return mid;
            if (fLow * fMid < 0)
            {
                high = mid;
                fHigh = fMid;
            } else
            {
                low = mid;
                fLow = fMid;
            }
        }
        return 0.5 * (low + high);
    }

    private double[][][] logNormalTransform_min_max(double[][][] original, double xmin, double xmax)
    {
        int nx=original.length;
        int ny=original[0].length;
        int nz=original[0][0].length;
        double[][][] converted_array=new double[nx][ny][nz];
        Statistics myStat=new Statistics();
        myStat.compute(original);
        double mean=myStat.mean;
        double devstd=myStat.variance;
        double logMin = Math.log(xmin);
        double logMax = Math.log(xmax);
        double logSpan = logMax - logMin;
        for(int i=0;i<nx;i++)
        {
            for(int j=0;j<ny;j++)
            {
                for(int k=0;k<nz;k++)
                {
                    double z=(original[i][j][k]-mean)/devstd;
                    double u= 0.5 * (1.0 + erf(z / Math.sqrt(2.0)));
                    u = clamp(u, 1e-15, 1.0 - 1e-15);
                    converted_array[i][j][k] = Math.exp(logMin + u * logSpan);
                }
            }
        }  
        return converted_array;
    }
    private double erf(double x) {
        // save the sign
        double sign = Math.signum(x);
        x = Math.abs(x);
        // coefficients
        double a1 = 0.254829592;
        double a2 = -0.284496736;
        double a3 = 1.421413741;
        double a4 = -1.453152027;
        double a5 = 1.061405429;
        double p  = 0.3275911;
        double t = 1.0 / (1.0 + p * x);
        double y = 1.0 - (((((a5 * t + a4) * t) + a3) * t + a2) * t + a1) * t * Math.exp(-x * x);
        return sign * y;
    }

    private double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }


    private void jButton31ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton31ActionPerformed
        int[] i1=jList5.getSelectedIndices();
        List<String> Sim_name=jList5.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            if(scattered)
            {
                double[] original=(double[])simulations.get(i1[i_sel]);
                double aa =Double.parseDouble(jTextField94.getText());
                double bb =Double.parseDouble(jTextField95.getText());
                double[] converted_array=new double[original.length];
                Statistics myStat=new Statistics();
                myStat.compute(original);
                double mean=myStat.mean;
                for(int i=0;i<original.length;i++)
                {
                    converted_array[i]=bb+aa*original[i];
                }            
                converted.add(converted_array);
            }
            else
            {
                double[][][] original=(double[][][])simulations.get(i1[i_sel]);
                int nx=original.length;
                int ny=original[0].length;
                int nz=original[0][0].length;
                double aa =Double.parseDouble(jTextField94.getText());
                double bb =Double.parseDouble(jTextField95.getText());
                double[][][] converted_array=new double[nx][ny][nz];
                Statistics myStat=new Statistics();
                myStat.compute(original);
                double mean=myStat.mean;
                for(int i=0;i<nx;i++)
                {
                    for(int j=0;j<ny;j++)
                    {
                        for(int k=0;k<nz;k++)
                        {
                            converted_array[i][j][k]=bb+aa*original[i][j][k];
                        }
                    }
                }            
                converted.add(converted_array);
            }
            
            int i2=model_list6.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list6.addElement(Conv_str);
            model_list6.size();
            jList6.setSelectedIndex(model_list6.size()-1);
        }
    }//GEN-LAST:event_jButton31ActionPerformed

    private void jTextField67ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField67ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField67ActionPerformed

    private void jRadioButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jRadioButton4ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jRadioButton4ActionPerformed

    private void jButton32ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton32ActionPerformed
        scattered=true;
        TBSIM myTBSIM=new TBSIM();
        myTBSIM.setTestN3();
        
        
        double[][] results=myTBSIM.test();
        x_min=myTBSIM.x0;
        y_min=myTBSIM.y0;
        z_min=myTBSIM.z0;
        x_max=myTBSIM.x_max;
        y_max=myTBSIM.y_max;
        z_max=myTBSIM.z_max;
        
        jTextField3.setText(Double.toString(myTBSIM.dx));
        jTextField4.setText(Double.toString(myTBSIM.dy));
        jTextField16.setText(Double.toString(myTBSIM.dz));
        jTextField1.setText(Double.toString(myTBSIM.x0));
        jTextField2.setText(Double.toString(myTBSIM.y0));
        jTextField15.setText(Double.toString(myTBSIM.z0));
        jTextField5.setText(Integer.toString(myTBSIM.nx));
        jTextField6.setText(Integer.toString(myTBSIM.ny));
        jTextField17.setText(Integer.toString(myTBSIM.nz));
        simu_coordinates=new double[results.length][3];
        int n_realiz=results[0].length-3;
        String prefix_str=jTextField88.getText();
        for(int i=0;i<n_realiz;i++)
        {
            double[] SimRes=new double[results.length];
            for(int j=0;j<results.length;j++)
            {
                for(int k=0;k<3;k++)simu_coordinates[j][k]=results[j][k];
                SimRes[j]=results[j][3+i];
            }
            simulations.add(SimRes);
            int k=model_list5.size();
            String sim_str=prefix_str+Integer.toString(k);
            model_list5.addElement(sim_str);
        }
        myTBSIM.WriteDummyParametersFile();
        myTBSIM.ParameterWriteToFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        myTBSIM.ParameterReadFromFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        jTextField3.setText(Double.toString(myTBSIM.dx));
        jTextField4.setText(Double.toString(myTBSIM.dy));
        jTextField16.setText(Double.toString(myTBSIM.dx));

    }//GEN-LAST:event_jButton32ActionPerformed

    private void jButton20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton20ActionPerformed
        JFileChooser chooser;
        String choosertitle="Select file with node positions";    
        chooser = new JFileChooser(); 
        chooser.setCurrentDirectory(new java.io.File(TBSiMWorkingFolder));
        chooser.setDialogTitle(choosertitle);
        //chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        //
        // disable the "All files" option.
        //
        //chooser.setAcceptAllFileFilterUsed(false);
        //    
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        { 
          
          jTextField64.setText(chooser.getSelectedFile().getAbsolutePath());
          TBSiMWorkingFolder=chooser.getSelectedFile().getParent()+java.io.File.separator;
          Tough2Viewer.dataobj.write_tough2viewer_settings();
          System.out.println("getSelectedFile() : " 
             +  chooser.getSelectedFile());
          }
        else
        {
          System.out.println("No Selection ");
        }
        
    }//GEN-LAST:event_jButton20ActionPerformed

    private void jList5ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList5ValueChanged
       int i=jList5.getSelectedIndex();
        if(i<0)return;
        jList6.clearSelection();
        
        if(scattered)
        {
            sim_array_scattered=(double[])simulations.get(i);
            update_VarioExperimentalArrayScattered3D();
            update_chart_Histo_3D_scattered(jPanel33_hist_tbsim);
        }
        else
        {
            sim_array3D=(double[][][])simulations.get(i);
            update_VarioExperimentalArrayGridded3D();
            update_chart_Histo_3D(jPanel33_hist_tbsim);
        }
        
        
        update_chart_Vario_3D(varioExp_data,h_array,jPanel28_Plot3DVarTB);
        

    }//GEN-LAST:event_jList5ValueChanged

    private void jList6ValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_jList6ValueChanged
        int i=jList6.getSelectedIndex();
        if(i<0)return;
        jList5.clearSelection();
        
        if(scattered)
        {
            sim_array_scattered=(double[])converted.get(i);
            update_VarioExperimentalArrayScattered3D();
        }
        else
        {
            sim_array3D=(double[][][])converted.get(i);
            update_VarioExperimentalArrayGridded3D();
        }
        update_chart_Vario_3D(varioExp_data,h_array,jPanel28_Plot3DVarTB);
        update_chart_Histo_3D(jPanel33_hist_tbsim);
//        createImageBackGround();
//        update_chart_map(jPanel11);
    }//GEN-LAST:event_jList6ValueChanged

    private void jButton34ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton34ActionPerformed
        double xmin=Double.parseDouble(jTextField1.getText());
        double ymin=Double.parseDouble(jTextField2.getText());
        double zmin=Double.parseDouble(jTextField15.getText());
        double dx=Double.parseDouble(jTextField3.getText());
        double dy=Double.parseDouble(jTextField4.getText());
        double dz=Double.parseDouble(jTextField16.getText());
        int nx=Integer.parseInt(jTextField5.getText());
        int ny=Integer.parseInt(jTextField6.getText());
        int nz=Integer.parseInt(jTextField17.getText());
        final JFileChooser fc = new JFileChooser(new java.io.File(TBSiMWorkingFolder));
        int returnVal = fc.showSaveDialog(this);
        String[] header=new String[converted.size()];
        if (returnVal == JFileChooser.APPROVE_OPTION)
        {
            filename = fc.getSelectedFile();
            double[][] all_data=new double[nx*ny*nz][converted.size()+3];
            if(scattered)
            {
                double[] tmp=(double[])converted.get(0);
                all_data=new double[tmp.length][converted.size()+3];
            }
            int id=0;
            for(int i_c=0;i_c<converted.size();i_c++)
            {   
                header[i_c]=(String)model_list6.get(i_c);
                if(!scattered)
                {
                    double[][][] temp=(double[][][])converted.get(i_c);
                    id=0;
                    for (int k = 0; k < nz; k++)
                    {
                        for (int j = 0; j < ny; j++)
                        {
                            for (int i = 0; i < nx; i++)
                            {
                                double xcor = xmin + i * dx;
                                double ycor = ymin + j * dy;
                                double zcor = zmin + k * dz;
                                all_data[id][0]=xcor;
                                all_data[id][1]=ycor;
                                all_data[id][2]=zcor;
                                all_data[id][3+i_c]=temp[i][j][k];
                                id++;
                            }
                        }       
                    }
                }
                else
                {
                    double[] temp=(double[])converted.get(i_c);
                    
                    for(int i=0;i<temp.length;i++)
                    {
                        all_data[i][0]=simu_coordinates[i][0];
                        all_data[i][1]=simu_coordinates[i][1];
                        all_data[i][2]=simu_coordinates[i][2];
                        all_data[i][3+i_c]=temp[i];
                    }
                    id=temp.length;
                }
            }
            try
            {
                BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
                writer.write("x y z");
                for(int i_c=0;i_c<header.length;i_c++)
                {
                    writer.write(" "+header[i_c]);
                } 
                writer.write("\n");
                for(int i=0;i<id;i++)
                {
                    for(int i_c=0;i_c<converted.size()+2;i_c++)
                    {
                         writer.write(all_data[i][i_c]+" ");
                    }
                    writer.write(all_data[i][converted.size()+2]+"\n");
                }
                writer.close();
            } 
            catch (Exception e)
            {
                Tough2ViewerPRJ.ErrorReporter.report(e);
            }
        }   
    }//GEN-LAST:event_jButton34ActionPerformed

    private void jButton33ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton33ActionPerformed
        JFileChooser chooser;
        String choosertitle="Select file with CONDITONING DATA";    
        chooser = new JFileChooser(); 
        chooser.setCurrentDirectory(new java.io.File(Tough2Viewer.dataobj.GeoStatToolTBSIMFolder));
        chooser.setDialogTitle(choosertitle);
        //chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        //
        // disable the "All files" option.
        //
        //chooser.setAcceptAllFileFilterUsed(false);
        //    
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        { 
          
          jTextField96.setText(chooser.getSelectedFile().getAbsolutePath());
          TBSiMWorkingFolder=chooser.getSelectedFile().getParent()+java.io.File.separator;
          Tough2Viewer.dataobj.write_tough2viewer_settings();
          System.out.println("getSelectedFile() : " 
             +  chooser.getSelectedFile());
          }
        else
        {
          System.out.println("No Selection ");
        }
    }//GEN-LAST:event_jButton33ActionPerformed

    private void jButton21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton21ActionPerformed
       JFileChooser chooser;
        String choosertitle="Select file with CONDITONING DATA";    
        chooser = new JFileChooser(); 
        chooser.setCurrentDirectory(new java.io.File(TBSiMWorkingFolder));
        chooser.setDialogTitle(choosertitle);
        //chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        //
        // disable the "All files" option.
        //
        //chooser.setAcceptAllFileFilterUsed(false);
        //    
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        { 
          
          jTextField70.setText(chooser.getSelectedFile().getAbsolutePath());
          TBSiMWorkingFolder=chooser.getSelectedFile().getParent()+java.io.File.separator;
          Tough2Viewer.dataobj.write_tough2viewer_settings();
          System.out.println("getSelectedFile() : " 
             +  chooser.getSelectedFile());
          }
        else
        {
          System.out.println("No Selection ");
        }
    }//GEN-LAST:event_jButton21ActionPerformed

    private void jButton23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton23ActionPerformed
        JFileChooser chooser;
        String choosertitle="Select working Folder";    
        chooser = new JFileChooser(); 
        chooser.setCurrentDirectory(new java.io.File(TBSiMWorkingFolder));
        chooser.setDialogTitle(choosertitle);
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        //
        // disable the "All files" option.
        //
        chooser.setAcceptAllFileFilterUsed(false);
        //    
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION)
        { 
          System.out.println("getCurrentDirectory(): " 
             +  chooser.getCurrentDirectory());
          jLabel95.setText(chooser.getSelectedFile()+java.io.File.separator);
          TBSiMWorkingFolder=jLabel95.getText();
          Tough2Viewer.dataobj.GeoStatToolTBSIMFolder=jLabel95.getText();
          Tough2Viewer.dataobj.write_tough2viewer_settings();
          System.out.println("getSelectedFile() : " 
             +  chooser.getSelectedFile());
          }
        else
        {
          System.out.println("No Selection ");
        }
        
    }//GEN-LAST:event_jButton23ActionPerformed

    private void jButton22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton22ActionPerformed
        String lineaOUT;
        String fileCSV=TBSiMWorkingFolder+"node_coordinates.dat";
        int n_of_cells = Tough2Viewer.dataobj.get_nxyz();
        try {
                //Open an output stream
                FileOutputStream fos = new FileOutputStream(fileCSV, false);
                //DataOutputStream dos = new DataOutputStream(fos);
                PrintStream ps;
                // Print a line of text
                ps = new PrintStream(fos);
                lineaOUT = "x y z";
                ps.println(lineaOUT);
                for (int i = 0; i < n_of_cells; i++) {
                    lineaOUT = Double.toString(Tough2Viewer.dataobj.get_Xo(i)) + " " + Double.toString(Tough2Viewer.dataobj.get_Yo(i)) + " " + Double.toString(Tough2Viewer.dataobj.get_Zo(i));
                    ps.println(lineaOUT);
                }
                jTextField64.setText(fileCSV);
            } // Catches any error conditions
            catch (IOException e) {
                String output = "Unable to write:"+fileCSV;
                Tough2Viewer.toLogFile(output);
                JOptionPane.showMessageDialog(null, output);
            }
    }//GEN-LAST:event_jButton22ActionPerformed

    private void jButton35ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton35ActionPerformed
        int[] i1=jList5.getSelectedIndices();
        List<String> Sim_name=jList5.getSelectedValuesList();
        for(int i_sel=0;i_sel<i1.length;i_sel++)
        {
            if(scattered)
            {
                double[] original=(double[])simulations.get(i1[i_sel]);
                double xmin =Double.parseDouble(jTextField98.getText());
                double mean =Double.parseDouble(jTextField99.getText());
                double[] converted_array=logNormalTransform_min_mean(original,xmin,mean);
                converted.add(converted_array);
            }
            else
            {
                double[][][] original=(double[][][])simulations.get(i1[i_sel]);
                double xmin =Double.parseDouble(jTextField98.getText());
                double mean =Double.parseDouble(jTextField99.getText());
                double[][][] converted_array=logNormalTransform_min_mean(original,xmin,mean);
                converted.add(converted_array);
            }
            int i2=model_list6.size();
            String Conv_str=Sim_name.get(i_sel)+"Conv"+Integer.toString(i2);
            model_list6.addElement(Conv_str);
            model_list6.size();
            jList6.setSelectedIndex(model_list6.size()-1);
        }
    }//GEN-LAST:event_jButton35ActionPerformed

    private void jButton36ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton36ActionPerformed
        scattered=true;
        TBSIM myTBSIM=new TBSIM();
        myTBSIM.setTestN4();
        
        
        double[][] results=myTBSIM.test();
        x_min=myTBSIM.x0;
        y_min=myTBSIM.y0;
        z_min=myTBSIM.z0;
        x_max=myTBSIM.x_max;
        y_max=myTBSIM.y_max;
        z_max=myTBSIM.z_max;
        
        jTextField3.setText(Double.toString(myTBSIM.dx));
        jTextField4.setText(Double.toString(myTBSIM.dy));
        jTextField16.setText(Double.toString(myTBSIM.dz));
        jTextField1.setText(Double.toString(myTBSIM.x0));
        jTextField2.setText(Double.toString(myTBSIM.y0));
        jTextField15.setText(Double.toString(myTBSIM.z0));
        jTextField5.setText(Integer.toString(myTBSIM.nx));
        jTextField6.setText(Integer.toString(myTBSIM.ny));
        jTextField17.setText(Integer.toString(myTBSIM.nz));
        simu_coordinates=new double[results.length][3];
        int n_realiz=results[0].length-3;
        String prefix_str=jTextField88.getText();
        for(int i=0;i<n_realiz;i++)
        {
            double[] SimRes=new double[results.length];
            for(int j=0;j<results.length;j++)
            {
                for(int k=0;k<3;k++)simu_coordinates[j][k]=results[j][k];
                SimRes[j]=results[j][3+i];
            }
            simulations.add(SimRes);
            int k=model_list5.size();
            String sim_str=prefix_str+Integer.toString(k);
            model_list5.addElement(sim_str);
        }
        myTBSIM.WriteDummyParametersFile();
        myTBSIM.ParameterWriteToFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        myTBSIM.ParameterReadFromFile(Tough2ViewerPRJ.AppFiles.work("TBSIM2.par"));
        jTextField3.setText(Double.toString(myTBSIM.dx));
        jTextField4.setText(Double.toString(myTBSIM.dy));
        jTextField16.setText(Double.toString(myTBSIM.dx));
    }//GEN-LAST:event_jButton36ActionPerformed

    private void jButton37ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton37ActionPerformed
    DefaultListModel<String> model_original = (DefaultListModel<String>) jList5.getModel();
    DefaultListModel<String> model_converted = (DefaultListModel<String>) jList6.getModel();
    DefaultTableModel model_jtable = (DefaultTableModel) jTable3.getModel();
// Stop any ongoing editing
    if (jTable3.isEditing()) jTable3.getCellEditor().stopCellEditing();
// Set the required number of rows
    int number_of_table_rows=Math.max(model_original.size(), model_converted.size());
    model_jtable.setRowCount(number_of_table_rows);
    for (int i_jlist = 0; i_jlist < model_original.size(); i_jlist++) {
        String item = model_original.getElementAt(i_jlist);
        double mean=0.0;
        double min=0.0;
        double max=0.0;
        double dev_std=0.0;
        if(scattered)
        {
            double[] original=(double[])simulations.get(i_jlist);
            Statistics myStat=new Statistics();
            myStat.compute(original);
            mean=myStat.mean;
            min=myStat.min;
            max=myStat.max;
            dev_std=myStat.dev_std;
        }
        else
        {
            double[][][] original=(double[][][])simulations.get(i_jlist);
            int nx=original.length;
            int ny=original[0].length;
            int nz=original[0][0].length;
            Statistics myStat=new Statistics();
            myStat.compute(original);
            mean=myStat.mean;
            min=myStat.min;
            max=myStat.max;
            dev_std=myStat.dev_std;
        }
        model_jtable.setValueAt(item,i_jlist, 0);
        model_jtable.setValueAt(min,i_jlist, 1);
        model_jtable.setValueAt(max,i_jlist, 2);
        model_jtable.setValueAt(mean,i_jlist, 3);
        model_jtable.setValueAt(dev_std,i_jlist, 4);
        
    }
    for (int i_jlist = 0; i_jlist < model_converted.size(); i_jlist++) {
        String item = model_converted.getElementAt(i_jlist);
        double mean=0.0;
        double min=0.0;
        double max=0.0;
        double dev_std=0.0;
        if(scattered)
        {
            double[] original=(double[])converted.get(i_jlist);
            Statistics myStat=new Statistics();
            myStat.compute(original);
            mean=myStat.mean;
            min=myStat.min;
            max=myStat.max;
            dev_std=myStat.dev_std;
        }
        else
        {
            double[][][] original=(double[][][])converted.get(i_jlist);
            int nx=original.length;
            int ny=original[0].length;
            int nz=original[0][0].length;
            Statistics myStat=new Statistics();
            myStat.compute(original);
            mean=myStat.mean;
            min=myStat.min;
            max=myStat.max;
            dev_std=myStat.dev_std;
        }
        model_jtable.setValueAt(item,i_jlist, 5);
        model_jtable.setValueAt(min,i_jlist, 6);
        model_jtable.setValueAt(max,i_jlist, 7);
        model_jtable.setValueAt(mean,i_jlist, 8);
        model_jtable.setValueAt(dev_std,i_jlist, 9);
        
    }
    }//GEN-LAST:event_jButton37ActionPerformed

    private void jButton24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton24ActionPerformed
        try {
            update_VarModelArray2D_TBSim();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "The variogram model cannot be drawn.\nCheck the grid size, the cell size and the variogram structures.\n" + ex.getMessage(),
                    "Variogram model", JOptionPane.WARNING_MESSAGE);
            return;
        }
        update_chart_Vario_2D(varioModel_data,h_array,jPanel28);
    }//GEN-LAST:event_jButton24ActionPerformed

    /**
     * @param args the command line arguments
     */
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.ButtonGroup buttonGroup2;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton11;
    private javax.swing.JButton jButton12;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton14;
    private javax.swing.JButton jButton15;
    private javax.swing.JButton jButton16;
    private javax.swing.JButton jButton17;
    private javax.swing.JButton jButton18;
    private javax.swing.JButton jButton19;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton20;
    private javax.swing.JButton jButton21;
    private javax.swing.JButton jButton22;
    private javax.swing.JButton jButton23;
    private javax.swing.JButton jButton24;
    private javax.swing.JButton jButton25;
    private javax.swing.JButton jButton26;
    private javax.swing.JButton jButton27;
    private javax.swing.JButton jButton28;
    private javax.swing.JButton jButton29;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton30;
    private javax.swing.JButton jButton31;
    private javax.swing.JButton jButton32;
    private javax.swing.JButton jButton33;
    private javax.swing.JButton jButton34;
    private javax.swing.JButton jButton35;
    private javax.swing.JButton jButton36;
    private javax.swing.JButton jButton37;
    private javax.swing.JButton jButton38;
    private javax.swing.JButton jButton39;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JCheckBox jCheckBox5;
    private javax.swing.JCheckBox jCheckBox6;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox2;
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
    private javax.swing.JLabel jLabel44;
    private javax.swing.JLabel jLabel45;
    private javax.swing.JLabel jLabel46;
    private javax.swing.JLabel jLabel47;
    private javax.swing.JLabel jLabel48;
    private javax.swing.JLabel jLabel49;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel50;
    private javax.swing.JLabel jLabel51;
    private javax.swing.JLabel jLabel52;
    private javax.swing.JLabel jLabel53;
    private javax.swing.JLabel jLabel54;
    private javax.swing.JLabel jLabel55;
    private javax.swing.JLabel jLabel56;
    private javax.swing.JLabel jLabel57;
    private javax.swing.JLabel jLabel58;
    private javax.swing.JLabel jLabel59;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel60;
    private javax.swing.JLabel jLabel61;
    private javax.swing.JLabel jLabel62;
    private javax.swing.JLabel jLabel63;
    private javax.swing.JLabel jLabel64;
    private javax.swing.JLabel jLabel65;
    private javax.swing.JLabel jLabel66;
    private javax.swing.JLabel jLabel67;
    private javax.swing.JLabel jLabel68;
    private javax.swing.JLabel jLabel69;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel70;
    private javax.swing.JLabel jLabel71;
    private javax.swing.JLabel jLabel72;
    private javax.swing.JLabel jLabel73;
    private javax.swing.JLabel jLabel74;
    private javax.swing.JLabel jLabel75;
    private javax.swing.JLabel jLabel76;
    private javax.swing.JLabel jLabel77;
    private javax.swing.JLabel jLabel78;
    private javax.swing.JLabel jLabel79;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel80;
    private javax.swing.JLabel jLabel81;
    private javax.swing.JLabel jLabel82;
    private javax.swing.JLabel jLabel83;
    private javax.swing.JLabel jLabel84;
    private javax.swing.JLabel jLabel85;
    private javax.swing.JLabel jLabel86;
    private javax.swing.JLabel jLabel87;
    private javax.swing.JLabel jLabel88;
    private javax.swing.JLabel jLabel89;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel jLabel90;
    private javax.swing.JLabel jLabel91;
    private javax.swing.JLabel jLabel92;
    private javax.swing.JLabel jLabel93;
    private javax.swing.JLabel jLabel94;
    private javax.swing.JLabel jLabel95;
    private javax.swing.JLabel jLabel96;
    private javax.swing.JLabel jLabel97;
    private javax.swing.JList<String> jList1;
    private javax.swing.JList<String> jList2;
    private javax.swing.JList<String> jList3;
    private javax.swing.JList<String> jList4;
    private javax.swing.JList<String> jList5;
    private javax.swing.JList<String> jList6;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel16;
    private javax.swing.JPanel jPanel17;
    private javax.swing.JPanel jPanel18;
    private javax.swing.JPanel jPanel19;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel20;
    private javax.swing.JPanel jPanel21;
    private javax.swing.JPanel jPanel22;
    private javax.swing.JPanel jPanel23;
    private javax.swing.JPanel jPanel24;
    private javax.swing.JPanel jPanel25;
    private javax.swing.JPanel jPanel26;
    private javax.swing.JPanel jPanel27;
    private javax.swing.JPanel jPanel28;
    private javax.swing.JPanel jPanel28_3DVTB;
    private javax.swing.JPanel jPanel28_Plot3DVarTB;
    private javax.swing.JPanel jPanel29;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel30;
    private javax.swing.JPanel jPanel31;
    private javax.swing.JPanel jPanel32;
    private javax.swing.JPanel jPanel33;
    private javax.swing.JPanel jPanel33_hist_tbsim;
    private javax.swing.JPanel jPanel34;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JRadioButton jRadioButton1;
    private javax.swing.JRadioButton jRadioButton2;
    private javax.swing.JRadioButton jRadioButton3;
    private javax.swing.JRadioButton jRadioButton4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane10;
    private javax.swing.JScrollPane jScrollPane11;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JScrollPane jScrollPane7;
    private javax.swing.JScrollPane jScrollPane8;
    private javax.swing.JScrollPane jScrollPane9;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTabbedPane jTabbedPane2;
    private javax.swing.JTabbedPane jTabbedPane3;
    private javax.swing.JTabbedPane jTabbedPane4;
    private javax.swing.JTabbedPane jTabbedPane5;
    private javax.swing.JTabbedPane jTabbedPane6;
    private javax.swing.JTabbedPane jTabbedPane7;
    private javax.swing.JTabbedPane jTabbedPane8;
    private javax.swing.JTabbedPane jTabbedPane9;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JTable jTable3;
    private javax.swing.JTable jTableVariogramModel;
    private javax.swing.JTextArea jTextArea1;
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
    private javax.swing.JTextField jTextField24;
    private javax.swing.JTextField jTextField25;
    private javax.swing.JTextField jTextField26;
    private javax.swing.JTextField jTextField27;
    private javax.swing.JTextField jTextField28;
    private javax.swing.JTextField jTextField29;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextField jTextField30;
    private javax.swing.JTextField jTextField31;
    private javax.swing.JTextField jTextField32;
    private javax.swing.JTextField jTextField33;
    private javax.swing.JTextField jTextField34;
    private javax.swing.JTextField jTextField35;
    private javax.swing.JTextField jTextField36;
    private javax.swing.JTextField jTextField37;
    private javax.swing.JTextField jTextField38;
    private javax.swing.JTextField jTextField39;
    private javax.swing.JTextField jTextField4;
    private javax.swing.JTextField jTextField40;
    private javax.swing.JTextField jTextField41;
    private javax.swing.JTextField jTextField42;
    private javax.swing.JTextField jTextField43;
    private javax.swing.JTextField jTextField44;
    private javax.swing.JTextField jTextField45;
    private javax.swing.JTextField jTextField46;
    private javax.swing.JTextField jTextField47;
    private javax.swing.JTextField jTextField48;
    private javax.swing.JTextField jTextField49;
    private javax.swing.JTextField jTextField5;
    private javax.swing.JTextField jTextField50;
    private javax.swing.JTextField jTextField51;
    private javax.swing.JTextField jTextField52;
    private javax.swing.JTextField jTextField53;
    private javax.swing.JTextField jTextField54;
    private javax.swing.JTextField jTextField55;
    private javax.swing.JTextField jTextField56;
    private javax.swing.JTextField jTextField57;
    private javax.swing.JTextField jTextField58;
    private javax.swing.JTextField jTextField59;
    private javax.swing.JTextField jTextField6;
    private javax.swing.JTextField jTextField60;
    private javax.swing.JTextField jTextField61;
    private javax.swing.JTextField jTextField62;
    private javax.swing.JTextField jTextField63;
    private javax.swing.JTextField jTextField64;
    private javax.swing.JTextField jTextField65;
    private javax.swing.JTextField jTextField66;
    private javax.swing.JTextField jTextField67;
    private javax.swing.JTextField jTextField68;
    private javax.swing.JTextField jTextField69;
    private javax.swing.JTextField jTextField7;
    private javax.swing.JTextField jTextField70;
    private javax.swing.JTextField jTextField71;
    private javax.swing.JTextField jTextField72;
    private javax.swing.JTextField jTextField73;
    private javax.swing.JTextField jTextField74;
    private javax.swing.JTextField jTextField75;
    private javax.swing.JTextField jTextField76;
    private javax.swing.JTextField jTextField77;
    private javax.swing.JTextField jTextField78;
    private javax.swing.JTextField jTextField79;
    private javax.swing.JTextField jTextField8;
    private javax.swing.JTextField jTextField80;
    private javax.swing.JTextField jTextField81;
    private javax.swing.JTextField jTextField82;
    private javax.swing.JTextField jTextField83;
    private javax.swing.JTextField jTextField84;
    private javax.swing.JTextField jTextField85;
    private javax.swing.JTextField jTextField86;
    private javax.swing.JTextField jTextField87;
    private javax.swing.JTextField jTextField88;
    private javax.swing.JTextField jTextField89;
    private javax.swing.JTextField jTextField9;
    private javax.swing.JTextField jTextField90;
    private javax.swing.JTextField jTextField91;
    private javax.swing.JTextField jTextField92;
    private javax.swing.JTextField jTextField93;
    private javax.swing.JTextField jTextField94;
    private javax.swing.JTextField jTextField95;
    private javax.swing.JTextField jTextField96;
    private javax.swing.JTextField jTextField97;
    private javax.swing.JTextField jTextField98;
    private javax.swing.JTextField jTextField99;
    // End of variables declaration//GEN-END:variables
}
