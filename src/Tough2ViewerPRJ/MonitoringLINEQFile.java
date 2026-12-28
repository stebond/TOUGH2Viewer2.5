/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package Tough2ViewerPRJ;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Shape;
import java.awt.Toolkit;
import java.awt.geom.Rectangle2D;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Hashtable;
import javax.swing.JFileChooser;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.LogarithmicAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import org.jfree.ui.RectangleInsets;

/**
 *
 * @author stefano.bondua
 */
public class MonitoringLINEQFile extends javax.swing.JFrame {
    JFreeChart chart_LINEQ=null;
    JFreeChart chart_COFT=null;
    JFreeChart chart_FOFT=null;
    JFreeChart chart_FFlow=null;
    JFreeChart chart_FStatus=null;
    JFreeChart chart_GOFT=null;
    //double[][] lineq_vars;
    ArrayList lineq_vars;
//    double[][][] coft_vars;
    ArrayList coft_vars_array;
//    double[][][] foft_vars;
    ArrayList foft_vars_array;
    ArrayList goft_vars_array;
    //double[] coft_time;
    ArrayList coft_time_array;
    
    //double[] foft_time;
    ArrayList foft_time_array;
    ArrayList goft_time_array;
    //double[] FFLOW_time;
    //double[][] fflow_vars;
    ArrayList FFLOW_time_array;
    ArrayList fflow_vars_array;
    double[] FSTATUS_time;
    
    double[][] fstatus_vars;
    String[] eleme_names;
    String[] conne_names;
    File[] LINEQ_File;
    File[] COFT_File;
    File MESH_File;
    File[] FOFT_File;
    File[] GOFT_File;
    File[] FFLOW_FILE;
    File FSTATUS_FILE;
    ArrayList[] LINEQ_array_file ;
    ArrayList MESH_array_file = new ArrayList();
    ArrayList[] COFT_array_file;
    ArrayList[] FOFT_array_file;
    ArrayList[] GOFT_array_file;
    ArrayList[] FFLOW_array_file;
    ArrayList[] times_array_fflow;
    ArrayList[] FSTATUS_array_file;
    String[] COFT_variables_str;
    String[] FOFT_variables_str;
    String[] GOFT_variables_str;
    ArrayList[] times_array_fstatus;
    Timer t=new Timer();
    int[] last_call_n_points;
    int[] no_advancing;
    int n_of_beeps=0;
    int coft_var1_selected_index=-1;
    int coft_var2_selected_index=-1;
    int coft_conne1_selected_index=-1;
    int coft_conne2_selected_index=-1;
    int foft_var1_selected_index=-1;
    int foft_var2_selected_index=-1;
    int foft_elem1_selected_index=-1;
    int foft_elem2_selected_index=-1;
    int goft_var1_selected_index=-1;
    int goft_var2_selected_index=-1;
    int goft_elem1_selected_index=-1;
    int goft_elem2_selected_index=-1;
    boolean mesh_found=false;
    String filename;
    String filename_paths;
    String FilePath;
    int n_folders_to_monitoring;
    ArrayList SimulationPaths=new ArrayList();
    ArrayList<String> simulationNames;
    boolean finished=false;
    /**
     * Creates new form MonitoringLINEQFile
     */
    public MonitoringLINEQFile() {
        chart_LINEQ=null;
        initComponents();
        initFoftLists();
    }
    // ---- FOFT: the blocks (elements) are chosen from two lists, so that several of them (and the blocks of several
    // simulations) can be seen at the same time
    private javax.swing.JList<String> listFoftElem1;
    private javax.swing.JList<String> listFoftElem2;
    private String[] foft_elem_names = new String[0];
    private boolean foftListsUpdating = false;
    private static final Color[] FOFT_COLORS = {
        Color.red, Color.blue, new Color(0, 140, 0), new Color(255, 140, 0), Color.magenta, new Color(0, 170, 190),
        new Color(110, 60, 0), Color.gray, new Color(150, 0, 90), new Color(100, 100, 255), Color.black, new Color(120, 190, 0)};

    /** Replaces the combo boxes of the blocks of the FOFT tab with lists with multiple selection. */
    private void initFoftLists() {
        listFoftElem1 = newFoftList("Blocks of the first variable (Ctrl or Shift to select more than one)");
        listFoftElem2 = newFoftList("Blocks of the second variable (Ctrl or Shift to select more than one)");
        javax.swing.JScrollPane sp1 = new javax.swing.JScrollPane(listFoftElem1);
        javax.swing.JScrollPane sp2 = new javax.swing.JScrollPane(listFoftElem2);
        sp1.setPreferredSize(new java.awt.Dimension(170, 95));
        sp2.setPreferredSize(new java.awt.Dimension(170, 95));
        try {
            javax.swing.GroupLayout lay = (javax.swing.GroupLayout) jPanel3.getLayout();
            lay.replace(jComboBox13, sp1);
            lay.replace(jComboBox15, sp2);
            jLabel17.setText("ELEME Y (one or more):");
            jLabel15.setText("ELEME Y1 (one or more):");
            jPanel3.revalidate();
        } catch (RuntimeException e) {
            Tough2Viewer.toLogFile("FOFT lists of blocks could not replace the combo boxes: " + e);
        }
    }

    private javax.swing.JList<String> newFoftList(String tip) {
        javax.swing.JList<String> l = new javax.swing.JList<String>();
        l.setSelectionMode(javax.swing.ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        l.setVisibleRowCount(5);
        l.setToolTipText(tip);
        l.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !foftListsUpdating) update_chart_FOFT();
            }
        });
        return l;
    }

    /** Puts the names in the list, keeping the blocks that were selected; the first one if there was none. */
    private void setFoftElementList(javax.swing.JList<String> l, String[] names) {
        int[] old = l.getSelectedIndices();
        foftListsUpdating = true;
        try {
            l.setListData(names);
            int n = 0;
            int[] keep = new int[old.length];
            for (int i = 0; i < old.length; i++) {
                if (old[i] < names.length) keep[n++] = old[i];
            }
            if (n > 0) {
                l.setSelectedIndices(java.util.Arrays.copyOf(keep, n));
            } else if (names.length > 0) {
                l.setSelectedIndex(0);
            }
        } finally {
            foftListsUpdating = false;
        }
    }

    private int[] selectedFoftElements(javax.swing.JList<String> l) {
        return l == null ? new int[0] : l.getSelectedIndices();
    }
    private void PrepareArrays()
    {
        LINEQ_File=new File[n_folders_to_monitoring];
        LINEQ_array_file=new ArrayList[n_folders_to_monitoring];
        last_call_n_points=new int[n_folders_to_monitoring];
        no_advancing=new int[n_folders_to_monitoring] ;
        COFT_array_file=new ArrayList[n_folders_to_monitoring];
        COFT_File=new File[n_folders_to_monitoring];
        FOFT_File=new File[n_folders_to_monitoring];
        FOFT_array_file=new ArrayList[n_folders_to_monitoring];
        GOFT_File=new File[n_folders_to_monitoring];
        GOFT_array_file=new ArrayList[n_folders_to_monitoring];
        
        FFLOW_array_file=new ArrayList[n_folders_to_monitoring]; 
        FSTATUS_array_file=new ArrayList[n_folders_to_monitoring];
        times_array_fflow=new ArrayList[n_folders_to_monitoring];
        times_array_fstatus=new ArrayList[n_folders_to_monitoring];
        FFLOW_FILE=new File[n_folders_to_monitoring];
        
    }
    /** Name of the i-th monitored simulation (set only when several folders are loaded; otherwise the folder name of its LINEQ file). */
    private String simulationName(int i) {
        if (simulationNames != null && i < simulationNames.size()) return simulationNames.get(i);
        if (LINEQ_File != null && i < LINEQ_File.length && LINEQ_File[i] != null && LINEQ_File[i].getParentFile() != null) {
            return LINEQ_File[i].getParentFile().getName();
        }
        return "Sim" + (i + 1);
    }
    /**
     * Reads the LINEQ file keeping only the solver-step records ("At [kcyc,iter] DELT=...").
     * Other lines (e.g. "At KCYC= n and ITER= m, IZEROD=..." written by some TOUGH2 versions)
     * and truncated lines (file being written) are discarded.
     */

    // ------------------------------------------------------------------ automatic loading of a folder

    /** Base names of the time series files that the window can read (TOUGH2, TOUGH3/4 and T2Well; DOFT is not read). */
    private static final String[] SERIES_BASES = {"LINEQ", "FOFT", "COFT", "GOFT", "FFLOW", "FStatus"};

    /**
     * The file of a folder for a base name: the file with exactly that name if it is not empty, otherwise
     * the newest not empty file whose name starts with the base name and an underscore (T2Well writes for example
     * COFT_name and FOFT_name), without considering the case. Null if there is none.
     */
    static File resolveSeriesFile(File folder, String base) {
        if (folder == null || !folder.isDirectory()) return null;
        File exact = new File(folder, base);
        if (exact.isFile() && exact.length() > 0) return exact;
        File[] list = folder.listFiles();
        if (list == null) return null;
        File best = null;
        String prefix = base.toLowerCase();
        for (int i = 0; i < list.length; i++) {
            File f = list[i];
            if (!f.isFile() || f.length() == 0) continue;
            String n = f.getName().toLowerCase();
            if (n.equals(prefix) || n.startsWith(prefix + "_")) {
                if (n.endsWith(".xlsx") || n.endsWith(".png") || n.endsWith(".csv")) continue;
                if (best == null || f.lastModified() > best.lastModified()) best = f;
            }
        }
        return best;
    }

    /** The time series files (not empty) found in a folder, in the order of SERIES_BASES. Empty list if none. */
    public static java.util.List<File> findSeriesFiles(File folder) {
        java.util.List<File> out = new java.util.ArrayList<File>();
        for (int i = 0; i < SERIES_BASES.length; i++) {
            File f = resolveSeriesFile(folder, SERIES_BASES[i]);
            if (f != null) out.add(f);
        }
        return out;
    }

    /** Opens the window with all the files of a folder already loaded; null (with a message) if the folder has none. */
    public static MonitoringLINEQFile openForFolder(File folder) {
        java.util.List<File> found = findSeriesFiles(folder);
        if (found.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(null,
                    "No LINEQ, FOFT, COFT, GOFT or T2Well (FFLOW, FStatus) files with data were found in\n"
                    + (folder == null ? "" : folder.getAbsolutePath()),
                    "TOUGH2Viewer - time series", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        MonitoringLINEQFile w = new MonitoringLINEQFile();
        w.loadFolder(folder);
        w.setVisible(true);
        return w;
    }

    /** Reads all the files of a folder, as "Choose File" does for the LINEQ file, without asking the user. */
    public void loadFolder(File folder) {
        n_folders_to_monitoring = 1;
        PrepareArrays();
        LINEQ_File = new File[1];
        LINEQ_array_file = new ArrayList[1];
        File lineq = resolveSeriesFile(folder, "LINEQ");
        LINEQ_File[0] = lineq != null ? lineq : new File(folder, "LINEQ");
        label.setText("Folder Selected: " + LINEQ_File[0].getAbsolutePath());
        LINEQ_array_file[0] = lineq != null ? read_lineq_file(lineq) : null;
        MESH_File = new File(folder, "MESH");
        MESH_array_file = read_file(MESH_File);
        File f = resolveSeriesFile(folder, "COFT");
        COFT_File[0] = f != null ? f : new File(folder, "COFT");
        COFT_array_file[0] = f != null ? read_file(f) : null;
        f = resolveSeriesFile(folder, "FOFT");
        FOFT_File[0] = f != null ? f : new File(folder, "FOFT");
        FOFT_array_file[0] = f != null ? read_file(f) : null;
        f = resolveSeriesFile(folder, "GOFT");
        GOFT_File[0] = f != null ? f : new File(folder, "GOFT");
        GOFT_array_file[0] = f != null ? read_file(f) : null;
        if (LINEQ_array_file[0] != null) {
            UpdateDataLINEQ();
            update_chart_LINEQ();
        }
        prepare_eleme_conne_names();
        if (COFT_array_file[0] != null) {
            UpdateDataCOFT();
            update_chart_COFT();
        }
        if (FOFT_array_file[0] != null) {
            UpdateDataFOFT();
            update_chart_FOFT();
        }
        if (GOFT_array_file[0] != null) {
            UpdateDataGOFT();
            update_chart_GOFT();
        }
        f = resolveSeriesFile(folder, "FFLOW");
        FFLOW_FILE[0] = f != null ? f : new File(folder, "FFLOW");
        FFLOW_array_file[0] = f != null ? read_file(f) : null;
        if (FFLOW_array_file[0] != null && UpdateDataFFLOW() > 0) update_chart_FFlow();
        f = resolveSeriesFile(folder, "FStatus");
        FSTATUS_FILE = f != null ? f : new File(folder, "FStatus");
        FSTATUS_array_file[0] = f != null ? read_file(f) : null;
        if (FSTATUS_array_file[0] != null && UpdateDataFStatus() > 1) update_chart_FStatus();
        //the tab of the first kind of file with data
        String[] tabs = {"LINEQ", "FOFT", "COFT", "GOFT", "FFlow", "FStatus"};
        boolean[] has = {LINEQ_array_file[0] != null, FOFT_array_file[0] != null, COFT_array_file[0] != null,
            GOFT_array_file[0] != null, FFLOW_array_file[0] != null, FSTATUS_array_file[0] != null};
        for (int i = 0; i < tabs.length; i++) {
            if (has[i]) {
                int idx = jTabbedPane1.indexOfTab(tabs[i]);
                if (idx >= 0) jTabbedPane1.setSelectedIndex(idx);
                break;
            }
        }
        try {
            Tough2Viewer.dataobj.MonitoringFileLINEQFolder = LINEQ_File[0].getAbsolutePath();
            Tough2Viewer.dataobj.write_tough2viewer_settings();
        } catch (RuntimeException ex) {
            //the folder of the last file is only a convenience
        }
    }

    private ArrayList read_lineq_file(File file) {
        ArrayList all = read_file(file);
        if (all == null) return null;
        ArrayList out = new ArrayList();
        for (int i = 0; i < all.size(); i++) {
            String l = (String) all.get(i);
            if (l.length() >= 85 && l.startsWith("     At [")) out.add(l);
        }
        return out;
    }
    private ArrayList read_file(File file) {

        ArrayList file_array = new ArrayList();
        FileInputStream fis;
        InputStreamReader InStrReader;
        BufferedReader dis;
        String linea;

        try {
            fis = new FileInputStream(file);
            InStrReader = new InputStreamReader(fis);
            dis = new BufferedReader(InStrReader);

            while ((linea = dis.readLine()) != null) {
                file_array.add(linea);

            }
            dis.close();
            
        } catch (Exception ex) {
            return null;
        }
        return file_array;
    }
    
private void UpdateDataLINEQ()
{
    
    
    if(LINEQ_array_file==null)
    {
        return;
    }
    lineq_vars=new ArrayList();
    for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
    {
        if(LINEQ_array_file[i_fld]==null)continue;
        int n_rows = LINEQ_array_file[i_fld].size()-1;
        if(n_rows<1)return;
        double[][] lineq_vars_tmp=new double[n_rows][6];
         
        String vars[]=new String[6];
        for (int i = 0; i < n_rows; i++)
        {
            String linea = (String) LINEQ_array_file[i_fld].get(i);
            vars[0]=linea.substring(9, 13);
            vars[1]=linea.substring(14, 17);
            vars[2]=linea.substring(24, 36);
            vars[3]=linea.substring(49, 61);
            vars[4]=linea.substring(65, 70);
            vars[5]=linea.substring(75, 85);
            for (int j=0;j<6;j++)
            {
                if(vars[j].contains("*"))
                {
                    lineq_vars_tmp[i][j]=(double)i;
                }else
                {
                    lineq_vars_tmp[i][j] = Double.parseDouble(vars[j]);
                }

            }
        }
        lineq_vars.add(lineq_vars_tmp);
     }
}
private void prepare_eleme_conne_names()
{
    int end_eleme=-1;
    int start_conne=-1;
    int end_conne=-1;
    
    for(int i=1;i<MESH_array_file.size();i++)
    {
        String eleme_temp=(String)MESH_array_file.get(i);
        if(eleme_temp.startsWith("     "))
        {
            end_eleme=i;
            start_conne=i+2;
            break;
        }
    }
    for(int i=start_conne;i<MESH_array_file.size();i++)
    {
        String eleme_temp=(String)MESH_array_file.get(i);
        if(eleme_temp.startsWith("     ")||eleme_temp.startsWith("+++"))
        {
            end_conne=i-1;
            break;
        }
    }
    int n_eleme=end_eleme-1;
    int n_conne=end_conne-start_conne;
    eleme_names=new String[n_eleme];
    conne_names=new String[n_conne];
    for(int i=0;i<n_eleme;i++)
    {
        String tmp=(String)MESH_array_file.get(i+1);
        eleme_names[i]=tmp.substring(0,5);
    }
    for(int i=0;i<n_conne;i++)
    {
        String tmp=(String)MESH_array_file.get(start_conne+i);
        conne_names[i]=tmp.substring(0,10);
    }
    if(n_eleme>0&&n_conne>0)mesh_found=true;
    
}
private void UpdateDataCOFT()
{
    if(COFT_array_file[0]==null)
    {
        return;
    }
    coft_vars_array=new ArrayList();
    coft_time_array=new ArrayList();
    //lineq_vars=new ArrayList();
    int n_conne=0;
    int n_var=0;
    for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
    {
        int n_rows = COFT_array_file[i_fld].size()-1;
        if(n_rows<1)return;
        String linea = (String) COFT_array_file[i_fld].get(0);
        String[] vars=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
        int n_values=vars.length-1;
        

        for(int i=1;i<n_values;i++)
        {
            if(!vars[i].contains("."))
            {
                n_conne++;

            }
        }

        n_var=(n_values)/(n_conne);
        //coft_vars = new double[n_rows][n_conne][n_var];
        //coft_time =new double[n_rows];
        double[][][] coft_vars_tmp=new double[n_rows][n_conne][n_var];
        double[] coft_time_tmp=new double[n_rows];
        
        for (int i = 0; i < n_rows; i++)
        {
            linea = (String) COFT_array_file[i_fld].get(i);
            if(linea.contains("kcyc"))return;
            vars=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            coft_time_tmp[i]=Double.parseDouble(vars[0]);
            for(int k=0;k<n_conne;k++)
            {
                for (int j=0;j<n_var;j++)
                {
                    int i_k=j+1+k*n_var;
                    coft_vars_tmp[i][k][j] = Double.parseDouble(vars[i_k]);
                }
            }

        }
        coft_vars_array.add(coft_vars_tmp);
        coft_time_array.add(coft_time_tmp);
    //    String[] conne=new String[n_conne];
    //    for(int i=0;i<n_conne;i++)
    //    {
    //        conne[i]=Integer.toString((int)coft_vars[0][i][0]);
    //    }
    }
    String[] conne=new String[n_conne];
    double[][][] coft_vars_tmp_0=(double[][][])coft_vars_array.get(0);
    for(int i=0;i<n_conne;i++)
    {
        if(mesh_found)
        {
            conne[i]=conne_names[(int)coft_vars_tmp_0[0][i][0]-1];
        }else
        {
            conne[i]=Integer.toString((int)coft_vars_tmp_0[0][i][0]);
        }
    }
    jComboBox1.setModel(new javax.swing.DefaultComboBoxModel(conne));
    jComboBox3.setModel(new javax.swing.DefaultComboBoxModel(conne));
    if(coft_conne1_selected_index<0)
    {
        coft_conne1_selected_index=0;
    }
    else
    {
        jComboBox1.setSelectedIndex(coft_conne1_selected_index);
    }
    if(coft_conne2_selected_index<0)
    {
        coft_conne2_selected_index=0;
    }
    else
    {
        jComboBox3.setSelectedIndex(coft_conne2_selected_index);
    }



    String[] var_names=new String[n_var];
    for(int i=0;i<n_var;i++)
    {
        var_names[i]="Var_"+Integer.toString(i);
    }
    jComboBox2.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    jComboBox4.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    if(coft_var1_selected_index<0)
    {
        coft_var1_selected_index=1;
        jComboBox2.setSelectedIndex(coft_var1_selected_index);
    }
    else
    {
        jComboBox2.setSelectedIndex(coft_var1_selected_index);
    }
    if(coft_var2_selected_index<0)
    {
        coft_var2_selected_index=1;
        jComboBox4.setSelectedIndex(coft_var2_selected_index);
    }
    else
    {
        jComboBox4.setSelectedIndex(coft_var2_selected_index);
    }
}
private void UpdateDataFOFT()
{
    if(FOFT_array_file[0]==null)
    {
        return;
    }
    int n_eleme=0;
    String[] conne=new String[n_eleme];
    foft_vars_array=new ArrayList();
    foft_time_array=new ArrayList();
    int n_var=0;
    int start=0;
    int time_col1=0;
    boolean kcyc=false;
    for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
    {
        if(FOFT_array_file[i_fld]==null)continue;
        int n_rows = FOFT_array_file[i_fld].size()-1;
        if(n_rows<1)return;
        String linea = (String) FOFT_array_file[i_fld].get(0);
        if(linea.contains("kcyc"))
        {
            String[] var_names=JoeStringUtils1.parseCSV(linea);
            FOFT_variables_str= new String[var_names.length-3];
            for(int i=0;i<var_names.length-3;i++)FOFT_variables_str[i]=var_names[i+3];
            start=1;
            kcyc=true;
            linea = (String) FOFT_array_file[i_fld].get(start);
            String[] vars1=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            int n_values=vars1.length-2;
            n_var=11;
            n_eleme=n_values/n_var;
            time_col1=1;
        }else{
            String[] vars2=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            int n_values=vars2.length-1;
            for(int i=1;i<n_values;i++)
            {
                if(!vars2[i].contains("."))
                {
                    n_eleme++;
                }
            }
            n_var=(n_values)/(n_eleme);
        }
        double[][][] foft_vars_tmp = new double[n_rows][n_eleme][n_var-time_col1];
        double[] foft_time_tmp =new double[n_rows];
        for (int i = start; i < n_rows; i++)
        {
            linea = (String) FOFT_array_file[i_fld].get(i);
            String[] vars=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            foft_time_tmp[i-start]=Double.parseDouble(vars[time_col1]);
            for(int k=0;k<n_eleme;k++)
            {
                for (int j=0;j<n_var-time_col1;j++)
                {
                    int i_k=j+1+k*n_var+2*time_col1;
                    foft_vars_tmp[i-start][k][j] = Double.parseDouble(vars[i_k]);
                 }
            }
        }
        conne=new String[n_eleme];
        for(int i=0;i<n_eleme;i++)
        {
            conne[i]=Integer.toString((int)foft_vars_tmp[0][i][0]);
            if(mesh_found)
            {
                conne[i]=eleme_names[(int)foft_vars_tmp[0][i][0]-1];
            }else
            {
                conne[i]=Integer.toString((int)foft_vars_tmp[0][i][0]);
            }
        }
        foft_vars_array.add(foft_vars_tmp);
        foft_time_array.add(foft_time_tmp);
    }
    foft_elem_names=conne;
    setFoftElementList(listFoftElem1, conne);
    setFoftElementList(listFoftElem2, conne);
    String[] var_names=new String[n_var-2*start];
    for(int i=0;i<n_var-2*start;i++)
    {
        var_names[i]="Var_"+Integer.toString(i);
    }
    if(kcyc){
        jComboBox14.setModel(new javax.swing.DefaultComboBoxModel(FOFT_variables_str));
        jComboBox16.setModel(new javax.swing.DefaultComboBoxModel(FOFT_variables_str));
    }else{
        jComboBox14.setModel(new javax.swing.DefaultComboBoxModel(var_names));
        jComboBox16.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    }
    if(foft_var1_selected_index<0)
    {
        foft_var1_selected_index=1;
        jComboBox14.setSelectedIndex(foft_var1_selected_index);
    }
    else
    {
        jComboBox14.setSelectedIndex(foft_var1_selected_index);
    }
    if(foft_var2_selected_index<0)
    {
        foft_var2_selected_index=1;
        jComboBox16.setSelectedIndex(foft_var2_selected_index);
    }
    else
    {
        jComboBox16.setSelectedIndex(foft_var2_selected_index);
    }
}
private void UpdateDataGOFT()
{
    if(GOFT_array_file[0]==null)
    {
        return;
    }
    int n_eleme=0;
    String[] elements=new String[n_eleme];
    goft_vars_array=new ArrayList();
    goft_time_array=new ArrayList();
    int n_var=0;
    int start=0;
    int time_col1=0;
    boolean kcyc=false;
    for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
    {
        if(GOFT_array_file[i_fld]==null)continue;
        int n_rows = GOFT_array_file[i_fld].size()-1;
        if(n_rows<1)return;
        String linea = (String) GOFT_array_file[i_fld].get(0);
        if(linea.contains("kcyc"))
        {
            String[] var_names=JoeStringUtils1.parseCSV(linea);
            GOFT_variables_str= new String[var_names.length-3];
            for(int i=0;i<var_names.length-3;i++)GOFT_variables_str[i]=var_names[i+3];
            start=1;
            kcyc=true;
            linea = (String) GOFT_array_file[i_fld].get(start);
            String[] vars1=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            int n_values=vars1.length-2;
            n_var=10;
            n_eleme=n_values/n_var;
            time_col1=1;
        }else{
            String[] vars2=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            int n_values=vars2.length-1;
            for(int i=1;i<n_values;i++)
            {
                if(!vars2[i].contains("."))
                {
                    n_eleme++;
                }
            }
            n_var=(n_values)/(n_eleme);
        }
        double[][][] goft_vars_tmp = new double[n_rows][n_eleme][n_var-time_col1];
        double[] goft_time_tmp =new double[n_rows];
        for (int i = start; i < n_rows; i++)
        {
            linea = (String) GOFT_array_file[i_fld].get(i);
            String[] vars=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
            goft_time_tmp[i-start]=Double.parseDouble(vars[time_col1]);
            for(int k=0;k<n_eleme;k++)
            {
                for (int j=0;j<n_var-time_col1;j++)
                {
                    int i_k=j+1+k*n_var+2*time_col1;
                    goft_vars_tmp[i-start][k][j] = Double.parseDouble(vars[i_k]);
                }
            }

        }
        elements=new String[n_eleme];
        for(int i=0;i<n_eleme;i++)
        {
            elements[i]=Integer.toString((int)goft_vars_tmp[0][i][0]);
            if(mesh_found)
            {
                elements[i]=eleme_names[(int)goft_vars_tmp[0][i][0]-1];
            }else
            {
                elements[i]=Integer.toString((int)goft_vars_tmp[0][i][0]);
            }
        }
        goft_vars_array.add(goft_vars_tmp);
        goft_time_array.add(goft_time_tmp);
    }
    jComboBox17.setModel(new javax.swing.DefaultComboBoxModel(elements));
    jComboBox19.setModel(new javax.swing.DefaultComboBoxModel(elements));
    if(goft_elem1_selected_index<0)
    {
        goft_elem1_selected_index=0;
    }
    else
    {
        jComboBox18.setSelectedIndex(goft_elem1_selected_index);
    }
    if(goft_elem2_selected_index<0)
    {
        goft_elem2_selected_index=0;
    }
    else
    {
        jComboBox20.setSelectedIndex(goft_elem2_selected_index);
    }
    String[] var_names=new String[n_var-2*start];
    for(int i=0;i<n_var-2*start;i++)
    {
        var_names[i]="Var_"+Integer.toString(i);
    }
    if(kcyc)
    {
        jComboBox18.setModel(new javax.swing.DefaultComboBoxModel(GOFT_variables_str));
        jComboBox20.setModel(new javax.swing.DefaultComboBoxModel(GOFT_variables_str));
    }
    else
    {
        jComboBox18.setModel(new javax.swing.DefaultComboBoxModel(var_names));
        jComboBox20.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    }
    if(goft_var1_selected_index<0)
    {
        goft_var1_selected_index=1;
        jComboBox18.setSelectedIndex(goft_var1_selected_index);
    }
    else
    {
        jComboBox18.setSelectedIndex(goft_var1_selected_index);
    }
    if(goft_var2_selected_index<0)
    {
        goft_var2_selected_index=1;
        jComboBox20.setSelectedIndex(goft_var2_selected_index);
    }
    else
    {
        jComboBox20.setSelectedIndex(goft_var2_selected_index);
    }
}
private int UpdateDataFFLOW()
{
    ArrayList wells=new ArrayList();
    fflow_vars_array=new ArrayList();
    if(FFLOW_array_file==null)
    {
        return -1;
    }
    if(FFLOW_array_file.length==1)
    {
        if(FFLOW_array_file[0]==null)
        {
            return -1;
        }
    }
    for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
    {
        times_array_fflow[i_fld]=new ArrayList();
        
        int n_rows = FFLOW_array_file[i_fld].size();
          if(n_rows<1)return -1;
        String linea = (String) FFLOW_array_file[i_fld].get(3);
        int linea_lenght=linea.length();
        int last_separator=linea.lastIndexOf(",");
        String[] vars;
        if(linea_lenght-last_separator>2)
        {
            vars=JoeStringUtils1.parseCSV(linea);
        }else{
            vars=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
        }
        
        
        int n_values=vars.length;
        double[][] fflow_vars_tmp=new double[n_rows-3][n_values];
        double old_time_value=-1.0;
        for(int i=3;i<n_rows;i++)
        {
            linea = (String) FFLOW_array_file[i_fld].get(i);
            for(int j=0;j<n_values;j++)
            {
                if(linea_lenght-last_separator>2)
                {
                    vars=JoeStringUtils1.parseCSV(linea);
                }else{
                    vars=JoeStringUtils1.parseCSV(linea.substring(0,linea.lastIndexOf(",")));
                }
                int id_well_candidate=Integer.parseInt(vars[0]);
                fflow_vars_tmp[i-3][j]= Double.parseDouble(vars[j]);
                if(wells.size()==0)
                {
                    wells.add(Integer.parseInt(vars[0]));
                }else
                {
                    boolean is_new=true;
                    for(int k=0;k<wells.size();k++)
                    {
                        int well_temp=(int)wells.get(k);
                        if(id_well_candidate==well_temp)
                        {
                            is_new=false;
                        }
                    }
                    if(is_new)wells.add(id_well_candidate);
                }
            }
            if( fflow_vars_tmp[i-3][1]==old_time_value)
            {

            }
            else
            {
                times_array_fflow[i_fld].add( fflow_vars_tmp[i-3][1]);
                old_time_value=fflow_vars_tmp[i-3][1];
            }
        }
        fflow_vars_array.add(fflow_vars_tmp);
    }
    int n_wells=wells.size();
    
    
    String[] wells_str=new String[n_wells];
    for(int i=0;i<n_wells;i++)
    {
        wells_str[i]=Integer.toString((int)wells.get(i));
    }
   
    jComboBox5.setModel(new javax.swing.DefaultComboBoxModel(wells_str));
     // Variables=WellID,Time,Depth,Fliq,Fgas,VLiq,VGas,Umix
    String linea=(String) FFLOW_array_file[0].get(1);
    
    String[] var_names=JoeStringUtils1.parseCSV(linea.substring(linea.indexOf("=")+1));
    jComboBox6.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    jComboBox7.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    jComboBox8.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    
//    jSlider1.setPaintTicks(true);
//    jSlider1.setMinimum(0);
//    jSlider1.setMaximum(Tough2Viewer.dataobj.get_TimeSteps() - 1);
//    jSlider1.setMajorTickSpacing(1);
//    jSlider1.setMinorTickSpacing(1);
//    jSlider1.setValue(0);
//    Font font = new Font("Serif", Font.ITALIC, 15);
//    jSlider1.setFont(font);
//    jSlider1.setSnapToTicks(true);
//    Hashtable labelTable = new Hashtable();
//    for (int i = 0; i < times_array_fflow.size(); i++)
//    {
//        String myTickLabel = String.valueOf(i);
//        labelTable.put(i, new JLabel(myTickLabel));
//    }
//    jSlider1.setLabelTable(labelTable);
//    jSlider1.setPaintLabels(true);
//    //**************************
        int max_time_steps=0;
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            max_time_steps=Math.max(max_time_steps,times_array_fflow[i_fld].size());
        }
        int order_of_magnitude=(int)Math.log10((double)max_time_steps)-1;
        if(order_of_magnitude<0)order_of_magnitude=0;
        int delta=(int)Math.pow(10, order_of_magnitude);
        jSlider1.setPaintTicks(true);
        jSlider1.setMinimum(0);
        jSlider1.setMaximum(max_time_steps - 1);
        jSlider1.setMajorTickSpacing(delta);
        jSlider1.setMinorTickSpacing(1);
        jSlider1.setValue(0);
        Font font = new Font("Serif", Font.ITALIC, 15);
        jSlider1.setFont(font);
        jSlider1.setSnapToTicks(true);
        SliderLabels.apply(jSlider1);//limited labels, first and last always shown
        jSlider1.setPaintLabels(true);
 
   
        return 1;
}
private int UpdateDataFStatus()
{
    ArrayList wells=new ArrayList();
    
    if(FSTATUS_array_file==null)
    {
        return -1;
    }
    if(FSTATUS_array_file.length==1)
    {
        if(FSTATUS_array_file[0]==null)
        {
            return -1;
        }
    }
    for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
    {
        times_array_fstatus[i_fld]=new ArrayList();
    
        int n_rows = FSTATUS_array_file[i_fld].size();
        if(n_rows<1)return -1;
        String linea = (String) FSTATUS_array_file[i_fld].get(3);
        if (linea.endsWith(", "))
        {
            linea=linea.substring(0, linea.length()-2);
        }
        String[] vars=JoeStringUtils1.parseCSV(linea);//here is different form fflow: in the fflow file, the ending char is ,
        int n_values=vars.length;
        fstatus_vars=new double[n_rows-3][n_values];
        double old_time_value=-1.0;
        for(int i=3;i<n_rows;i++)
        {
            linea = (String) FSTATUS_array_file[i_fld].get(i);
            if (linea.endsWith(", "))
            {
                linea=linea.substring(0, linea.length()-2);
            }
            for(int j=0;j<n_values;j++)
            {
                vars=JoeStringUtils1.parseCSV(linea);
                int id_well_candidate=Integer.parseInt(vars[0]);
                fstatus_vars[i-3][j]= Double.parseDouble(vars[j]);
                if(wells.size()==0)
                {
                    wells.add(Integer.parseInt(vars[0]));
                }
                else
                {
                    boolean is_new=true;
                    for(int k=0;k<wells.size();k++)
                    {
                        int well_temp=(int)wells.get(k);
                        if(id_well_candidate==well_temp)
                        {
                            is_new=false;
                        }   
                    }
                    if(is_new)wells.add(id_well_candidate);
                }
            }
            if( fstatus_vars[i-3][1]==old_time_value)
            {
            
            }
            else
            {
                times_array_fstatus[i_fld].add( fstatus_vars[i-3][1]);
                old_time_value=fstatus_vars[i-3][1];
            }
        }
    }
    int n_wells=wells.size();
   
    String[] wells_str=new String[n_wells];
    for(int i=0;i<n_wells;i++)
    {
        wells_str[i]=Integer.toString((int)wells.get(i));
    }
    jComboBox9.setModel(new javax.swing.DefaultComboBoxModel(wells_str));
     // Variables=WellID,Time,Depth,Fliq,Fgas,VLiq,VGas,Umix
    String linea=(String) FSTATUS_array_file[0].get(1);
    
    String[] var_names=JoeStringUtils1.parseCSV(linea.substring(linea.indexOf("=")+1));
    jComboBox10.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    jComboBox11.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    jComboBox12.setModel(new javax.swing.DefaultComboBoxModel(var_names));
    
//    jSlider1.setPaintTicks(true);
//    jSlider1.setMinimum(0);
//    jSlider1.setMaximum(Tough2Viewer.dataobj.get_TimeSteps() - 1);
//    jSlider1.setMajorTickSpacing(1);
//    jSlider1.setMinorTickSpacing(1);
//    jSlider1.setValue(0);
//    Font font = new Font("Serif", Font.ITALIC, 15);
//    jSlider1.setFont(font);
//    jSlider1.setSnapToTicks(true);
//    Hashtable labelTable = new Hashtable();
//    for (int i = 0; i < times_array_fflow.size(); i++)
//    {
//        String myTickLabel = String.valueOf(i);
//        labelTable.put(i, new JLabel(myTickLabel));
//    }
//    jSlider1.setLabelTable(labelTable);
//    jSlider1.setPaintLabels(true);
//    //**************************
        int max_time_steps=0;
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            max_time_steps=Math.max(max_time_steps,times_array_fstatus[i_fld].size());
        }
        int order_of_magnitude=(int)Math.log10((double)max_time_steps)-1;
        if(order_of_magnitude<0)order_of_magnitude=0;
        int delta=(int)Math.pow(10, order_of_magnitude);
        jSlider2.setPaintTicks(true);
        jSlider2.setMinimum(0);
        jSlider2.setMaximum(times_array_fstatus[0].size() - 1);
        jSlider2.setMajorTickSpacing(delta);
        jSlider2.setMinorTickSpacing(1);
        jSlider2.setValue(0);
        Font font = new Font("Serif", Font.ITALIC, 15);
        jSlider2.setFont(font);
        jSlider2.setSnapToTicks(true);
        SliderLabels.apply(jSlider2);//limited labels, first and last always shown
        jSlider2.setPaintLabels(true);
 
        return 1;
    
}
private void update_chart_LINEQ()
    {
        
        int n_series = n_folders_to_monitoring;
        XYSeries[] series_DELT = new XYSeries[n_series];
        XYSeries[] series_IT = new XYSeries[n_series];
        String VariableXName = "ITC";
        String VariableYName = "DELT";
        String VariableY1Name = "IT";
         for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            series_DELT[i_fld] = new XYSeries(VariableYName);
            series_IT[i_fld] = new XYSeries(VariableY1Name);
        }
        
        String Title = VariableYName + " , " + VariableY1Name + " Vs " + VariableXName;
        double DT_alert=Double.parseDouble(jTextField2.getText());
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        //XYSeriesCollection dataset = new XYSeriesCollection();
        if(LINEQ_array_file==null)return;
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            if(LINEQ_array_file[i_fld]==null)continue;
            int n_points=LINEQ_array_file[i_fld].size()-1;
            if(n_points<1)return;
            if(n_points==last_call_n_points[i_fld])
            {
                no_advancing[i_fld]++;
                if(no_advancing[i_fld]>5)
                {
                    finished=true;
                    jLabel19.setForeground(Color.green);
                    if(jCheckBox3.isSelected()&&(int)jSpinner1.getValue()==0){
                        Toolkit.getDefaultToolkit().beep();
                        jLabel19.setForeground(Color.green);
                        n_of_beeps++;
                    }
                    if(jCheckBox3.isSelected()&&n_of_beeps<(int)jSpinner1.getValue()){
                        Toolkit.getDefaultToolkit().beep();
                        n_of_beeps++;
                         jLabel19.setForeground(Color.green);
                    }
                }
            }
            else
            {
                last_call_n_points[i_fld]=n_points;
                finished=false;
            }
            double[][] lineq_vars_tmp=(double[][])lineq_vars.get(i_fld);
            if(jCheckBox12.isSelected()&&lineq_vars_tmp[n_points-1][2]<DT_alert)
            {
                Toolkit.getDefaultToolkit().beep();
                jLabel19.setForeground(Color.red);
            }else
            {
                jLabel19.setForeground(Color.black);
                if(finished)jLabel19.setForeground(Color.GREEN);
            }
            for(int i=0;i<n_points;i++)
            {
                series_DELT[i_fld].add(lineq_vars_tmp[i][5], lineq_vars_tmp[i][2]);
                series_IT[i_fld].add(lineq_vars_tmp[i][5], lineq_vars_tmp[i][4]);
            }
            double last_dt=lineq_vars_tmp[n_points-1][2];
            String str_format_type="%20.14e";
            String dt_string = String.format(str_format_type, last_dt);
            dt_string = dt_string.replace(",", ".");
            jLabel19.setText("DT="+dt_string+" s");
//            for (int i = 0; i < n_series; i++) {
//                dataset.addSeries(series[i]);
//            }
            dataset_var1.addSeries(series_DELT[i_fld]);
            dataset_var2.addSeries( series_IT[i_fld]);
        }
        chart_LINEQ = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);
        if(!jCheckBox16.isSelected())chart_LINEQ.removeLegend();
        XYPlot plot = chart_LINEQ.getXYPlot();
        plot.setDataset(1, dataset_var2);
        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;
        Shape myNewShape = new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height);
        for (int i = 0; i < n_series ; i++) {
            renderer1.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            if(jCheckBox19.isSelected()&&i==0)renderer1.setSeriesStroke(i, new BasicStroke(5.0f, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer1.setSeriesShape(i, myNewShape);
            renderer1.setSeriesLinesVisible(i, true);
            renderer1.setSeriesShapesVisible(i, true);
        }
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        for (int i = 0; i < n_series ; i++) {
            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer2.setSeriesShape(i, myNewShape);
            renderer2.setSeriesLinesVisible(i, true);
            renderer2.setSeriesShapesVisible(i, true);
        }
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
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
        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        plot.mapDatasetToRangeAxis(1, 1);
        if(jCheckBox1.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
//            xAxis.setRange(1, n_points);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox2.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(VariableYName);
            //yAxis.setRange(ymin, ymax);
            plot.setRangeAxis(yAxis);
        }
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_LINEQ);
        panelchart1.setSize(jPanel6.getSize());
        panelchart1.setVisible(true);
        jPanel6.removeAll();
        jPanel6.repaint();
        jPanel6.add(panelchart1, BorderLayout.CENTER);
        jPanel6.setVisible(true);
        jPanel6.getParent().validate();
        jPanel6.repaint();
    }
    private void update_chart_COFT()
    {
        int n_series = 2;
        XYSeries[] series = new XYSeries[n_series];
        String VariableYName="Conne n."+(String)jComboBox1.getSelectedItem()+"_"+(String)jComboBox2.getSelectedItem();
        String VariableY1Name="Conne n."+(String)jComboBox3.getSelectedItem()+"_"+(String)jComboBox4.getSelectedItem();
        series[0] = new XYSeries(VariableYName);
        series[1] = new XYSeries(VariableY1Name);
        String VariableXName =VariableYName+", "+VariableY1Name+ " Vs Time";
        String Title =  " Vs " + VariableXName;
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        XYSeriesCollection dataset = new XYSeriesCollection();
        if(COFT_array_file[0]==null)return;
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            if(coft_time_array.isEmpty())return;
            double[] coft_time_tmp=(double[])coft_time_array.get(i_fld);
            double[][][] coft_vars_tmp=(double[][][])coft_vars_array.get(i_fld);
            int n_points=COFT_array_file[i_fld].size()-1;
            int conne1=jComboBox1.getSelectedIndex();
            int conne2=jComboBox3.getSelectedIndex();
            int var1=jComboBox2.getSelectedIndex();
            int var2=jComboBox4.getSelectedIndex();
            for(int i=0;i<n_points;i++)
            {
                series[0].add(coft_time_tmp[i],coft_vars_tmp[i][conne1][var1]);
                series[1].add(coft_time_tmp[i],coft_vars_tmp[i][conne2][var2]);
            }
            for (int i = 0; i < n_series; i++) {
                dataset.addSeries(series[i]);
            }
            dataset_var1.addSeries(series[0]);
            dataset_var2.addSeries(series[1]);
        }
        chart_COFT = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);
        if(!jCheckBox18.isSelected())chart_COFT.removeLegend();
        XYPlot plot = chart_COFT.getXYPlot();
        plot.setDataset(1, dataset_var2);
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
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        for (int i = 0; i < n_series ; i++) {
            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer2.setSeriesShape(i, myNewShape);
            renderer2.setSeriesLinesVisible(i, true);
            renderer2.setSeriesShapesVisible(i, true);
        }
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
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
        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        plot.mapDatasetToRangeAxis(1, 1);
        if(jCheckBox4.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
//            xAxis.setRange(1, n_points);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox5.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(VariableYName);
            //yAxis.setRange(ymin, ymax);
            plot.setRangeAxis(yAxis);
        }
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_COFT);
        panelchart1.setSize(jPanel_COFT.getSize());
        panelchart1.setVisible(true);
        jPanel_COFT.removeAll();
        jPanel_COFT.repaint();
        jPanel_COFT.add(panelchart1, BorderLayout.CENTER);
        jPanel_COFT.setVisible(true);
        jPanel_COFT.getParent().validate();
        jPanel_COFT.repaint();
    }
 private void update_chart_FOFT()
    {
        if(FOFT_array_file[0]==null||foft_time_array==null||foft_vars_array==null||foft_time_array.isEmpty())return;
        int[] el1=selectedFoftElements(listFoftElem1);
        int[] el2=selectedFoftElements(listFoftElem2);
        int var1=jComboBox14.getSelectedIndex();
        int var2=jComboBox16.getSelectedIndex();
        if(el1.length==0||var1<0)return;
        boolean second=jCheckBox15.isSelected()&&el2.length>0&&var2>=0;
        String y1Label=(String)jComboBox14.getSelectedItem();
        String y2Label=(String)jComboBox16.getSelectedItem();
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        ArrayList<Integer> sim1=new ArrayList<Integer>();
        ArrayList<Integer> sim2=new ArrayList<Integer>();
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            if(i_fld>=foft_time_array.size()||i_fld>=foft_vars_array.size())continue;
            if(FOFT_array_file[i_fld]==null)continue;
            double[] foft_time_tmp=(double[])foft_time_array.get(i_fld);
            double[][][] foft_vars_tmp=(double[][][])foft_vars_array.get(i_fld);
            int n_points=Math.min(FOFT_array_file[i_fld].size()-1,foft_time_tmp.length);
            for(int k=0;k<el1.length;k++)
            {
                XYSeries sr=foftSeries(i_fld,el1[k],var1,y1Label,n_points,foft_time_tmp,foft_vars_tmp);
                if(sr!=null){dataset_var1.addSeries(sr);sim1.add(i_fld);}
            }
            if(!second)continue;
            for(int k=0;k<el2.length;k++)
            {
                XYSeries sr=foftSeries(i_fld,el2[k],var2,y2Label,n_points,foft_time_tmp,foft_vars_tmp);
                if(sr!=null){dataset_var2.addSeries(sr);sim2.add(i_fld);}
            }
        }
        String VariableXName=y1Label;
        if(second)VariableXName=VariableXName+", "+y2Label;
        VariableXName=VariableXName+ " Vs Time";
        String Title =  VariableXName;
        chart_FOFT = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                y1Label,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);

        XYPlot plot = chart_FOFT.getXYPlot();
        if(second)plot.setDataset(1, dataset_var2);
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;
        Shape myNewShape = new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height);
        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        styleFoftRenderer(renderer1,dataset_var1.getSeriesCount(),sim1,0,false,myNewShape);
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        styleFoftRenderer(renderer2,dataset_var2.getSeriesCount(),sim2,dataset_var1.getSeriesCount(),true,myNewShape);
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        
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
        final NumberAxis yAxis2 = new NumberAxis(y2Label);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        
        plot.mapDatasetToRangeAxis(1, 1);
        
        
        if(jCheckBox13.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
//            xAxis.setRange(1, n_points);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox14.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(y1Label);
            //yAxis.setRange(ymin, ymax);
            plot.setRangeAxis(yAxis);
        }
        if(!jCheckBox17.isSelected())chart_FOFT.removeLegend();
        
        
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_FOFT);

        panelchart1.setSize(jPanel_FOFT.getSize());
        panelchart1.setVisible(true);

        jPanel_FOFT.removeAll();
        jPanel_FOFT.repaint();
        jPanel_FOFT.add(panelchart1, BorderLayout.CENTER);
        jPanel_FOFT.setVisible(true);
        jPanel_FOFT.getParent().validate();
        jPanel_FOFT.repaint();
    }
  /** Series of one block (element) and one variable of one simulation; null if they are not in the data. */
  private XYSeries foftSeries(int i_fld,int elem,int var,String varName,int n_points,double[] time,double[][][] vars)
  {
      if(vars.length==0||elem<0||elem>=vars[0].length||var<0||var>=vars[0][elem].length)return null;
      String eName=elem<foft_elem_names.length?foft_elem_names[elem]:Integer.toString(elem+1);
      XYSeries sr=new XYSeries(simulationName(i_fld)+"_"+eName+"_"+varName);
      for(int i=0;i<n_points&&i<vars.length;i++)
      {
          if(i>0&&time[i]==0.0)continue;//row of the array that the file did not fill
          sr.add(time[i],vars[i][elem][var]);
      }
      return sr;
  }
  /** Colours of the series (all different), dashed line for the second variable, thick line for the first simulation if asked. */
  private void styleFoftRenderer(XYLineAndShapeRenderer r,int n,ArrayList<Integer> sim,int colorOffset,boolean dashed,Shape shape)
  {
      for(int i=0;i<n;i++)
      {
          float w=Tough2Viewer.dataobj.LineThicness;
          if(jCheckBox20.isSelected()&&i<sim.size()&&sim.get(i)==0)w=5.0f;
          BasicStroke st=dashed?new BasicStroke(w,BasicStroke.CAP_BUTT,BasicStroke.JOIN_ROUND,10.0f,new float[]{6.0f,4.0f},0.0f)
                  :new BasicStroke(w,BasicStroke.CAP_ROUND,BasicStroke.JOIN_BEVEL);
          r.setSeriesStroke(i,st);
          r.setSeriesPaint(i,FOFT_COLORS[(colorOffset+i)%FOFT_COLORS.length]);
          r.setSeriesShape(i,shape);
          r.setSeriesLinesVisible(i,true);
          r.setSeriesShapesVisible(i,true);
      }
  }
  private void update_chart_GOFT()
    {
        
        int n_series = n_folders_to_monitoring;
        XYSeries[] series_var1 = new XYSeries[n_series];
        XYSeries[] series_var2 = new XYSeries[n_series];
        String VariableYName="Eleme n."+(String)jComboBox17.getSelectedItem()+"_"+(String)jComboBox18.getSelectedItem();
        String VariableY1Name="Eleme n."+(String)jComboBox19.getSelectedItem()+"_"+(String)jComboBox20.getSelectedItem();
         for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            series_var1[i_fld] = new XYSeries(VariableYName);
            series_var2[i_fld] = new XYSeries(VariableY1Name);
        
        }
        String VariableXName =VariableYName+", "+VariableY1Name+ " Vs Time";
        String Title =  VariableXName;
        if(GOFT_array_file[0]==null)return;
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        //XYSeriesCollection dataset = new XYSeriesCollection();
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            if(goft_time_array.isEmpty())return;
            if(i_fld>=goft_time_array.size())continue;
            double[] goft_time_tmp=(double[])goft_time_array.get(i_fld);
            double[][][] goft_vars_tmp=(double[][][])goft_vars_array.get(i_fld);
            int n_points=GOFT_array_file[i_fld].size()-1;
            int conne1=jComboBox17.getSelectedIndex();
            int conne2=jComboBox19.getSelectedIndex();
            int var1=jComboBox18.getSelectedIndex();
            int var2=jComboBox20.getSelectedIndex();

            for(int i=0;i<n_points;i++)
            {
                series_var1[i_fld].add(goft_time_tmp[i],goft_vars_tmp[i][conne1][var1]);
                series_var2[i_fld].add(goft_time_tmp[i],goft_vars_tmp[i][conne2][var2]);
            }
            
//            for (int i = 0; i < n_series; i++) {
//                dataset.addSeries(series_var1[i]);
//            }
            dataset_var1.addSeries(series_var1[i_fld]);
            dataset_var2.addSeries(series_var2[i_fld]);
        }
        chart_GOFT = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);

        XYPlot plot = chart_GOFT.getXYPlot();
        if(jCheckBox23.isSelected())plot.setDataset(1, dataset_var2);
        XYLineAndShapeRenderer renderer1 = new XYLineAndShapeRenderer();
        double Width = Tough2Viewer.dataobj.ShapeDimension;
        double Height = Tough2Viewer.dataobj.ShapeDimension;
        Shape myNewShape = new Rectangle2D.Double(-Width, -Height, 2 * Width, 2 * Height);
        for (int i = 0; i < n_series ; i++) {
            renderer1.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            if(jCheckBox25.isSelected()&&i==0)renderer1.setSeriesStroke(i, new BasicStroke(5.0f, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer1.setSeriesShape(i, myNewShape);
            renderer1.setSeriesLinesVisible(i, true);
            renderer1.setSeriesShapesVisible(i, true);
        }
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        for (int i = 0; i < n_series ; i++) {
            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            if(jCheckBox25.isSelected()&&i==0)renderer2.setSeriesStroke(i, new BasicStroke(5.0f, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer2.setSeriesShape(i, myNewShape);
            renderer2.setSeriesLinesVisible(i, true);
            renderer2.setSeriesShapesVisible(i, true);
        }
        
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        if(jCheckBox23.isSelected())plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
        
        
        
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
        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        
        plot.mapDatasetToRangeAxis(1, 1);
        
        
        if(jCheckBox21.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
//            xAxis.setRange(1, n_points);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox22.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(VariableYName);
            //yAxis.setRange(ymin, ymax);
            plot.setRangeAxis(yAxis);
        }
        if(!jCheckBox24.isSelected())chart_GOFT.removeLegend();
        
        
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_GOFT);

        panelchart1.setSize(jPanel_GOFT.getSize());
        panelchart1.setVisible(true);

        jPanel_GOFT.removeAll();
        jPanel_GOFT.repaint();
        jPanel_GOFT.add(panelchart1, BorderLayout.CENTER);
        jPanel_GOFT.setVisible(true);
        jPanel_GOFT.getParent().validate();
        jPanel_GOFT.repaint();
    }
private void update_chart_FOFT1()
    {
        int n_series = n_folders_to_monitoring;
        XYSeries[] series_var1 = new XYSeries[n_series];
        XYSeries[] series_var2 = new XYSeries[n_series];
        String VariableYName="Eleme n."+(String)jComboBox13.getSelectedItem()+"_"+(String)jComboBox14.getSelectedItem();
        String VariableY1Name="Eleme n."+(String)jComboBox15.getSelectedItem()+"_"+(String)jComboBox16.getSelectedItem();
         for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            series_var1[i_fld] = new XYSeries(VariableYName);
            series_var2[i_fld] = new XYSeries(VariableY1Name);
        }
        String VariableXName =VariableYName+", "+VariableY1Name+ " Vs Time";
        String Title =  VariableXName;
        if(FOFT_array_file[0]==null)return;
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        //XYSeriesCollection dataset = new XYSeriesCollection();
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            if(foft_time_array.isEmpty())return;
            if(i_fld>=foft_time_array.size())continue;
            double[] foft_time_tmp=(double[])foft_time_array.get(i_fld);
            double[][][] foft_vars_tmp=(double[][][])foft_vars_array.get(i_fld);
            if(FOFT_array_file[i_fld]==null)continue;
            int n_points=FOFT_array_file[i_fld].size()-1;
            int conne1=jComboBox13.getSelectedIndex();
            int conne2=jComboBox15.getSelectedIndex();
            int var1=jComboBox14.getSelectedIndex();
            int var2=jComboBox16.getSelectedIndex();

            for(int i=0;i<n_points;i++)
            {
                series_var1[i_fld].add(foft_time_tmp[i],foft_vars_tmp[i][conne1][var1]);
                series_var2[i_fld].add(foft_time_tmp[i],foft_vars_tmp[i][conne2][var2]);
            }
            dataset_var1.addSeries(series_var1[i_fld]);
            dataset_var2.addSeries(series_var2[i_fld]);
        }
        chart_FOFT = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);

        XYPlot plot = chart_FOFT.getXYPlot();
        if(jCheckBox15.isSelected())plot.setDataset(1, dataset_var2);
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
        
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        for (int i = 0; i < n_series ; i++) {
            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer2.setSeriesShape(i, myNewShape);
            renderer2.setSeriesLinesVisible(i, true);
            renderer2.setSeriesShapesVisible(i, true);
        }
        
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        if(jCheckBox15.isSelected())plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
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
        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        plot.mapDatasetToRangeAxis(1, 1);
        if(jCheckBox13.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox14.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(VariableYName);
            plot.setRangeAxis(yAxis);
        }
        if(!jCheckBox17.isSelected())chart_FOFT.removeLegend();
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_FOFT);
        panelchart1.setSize(jPanel_FOFT.getSize());
        panelchart1.setVisible(true);
        jPanel_FOFT.removeAll();
        jPanel_FOFT.repaint();
        jPanel_FOFT.add(panelchart1, BorderLayout.CENTER);
        jPanel_FOFT.setVisible(true);
        jPanel_FOFT.getParent().validate();
        jPanel_FOFT.repaint();
    }

 private void update_chart_FFlow()
    {
        
        if(FFLOW_array_file==null)return;
        int n_series = 2;
        XYSeries[] series = new XYSeries[n_series];
        String VariableXName =(String) jComboBox6.getSelectedItem();
        String VariableYName=(String)jComboBox7.getSelectedItem();
        String VariableY1Name=(String)jComboBox8.getSelectedItem();
        series[0] = new XYSeries(VariableYName);
        series[1] = new XYSeries(VariableY1Name);
        String Title = VariableYName + " , " + VariableY1Name + " Vs " + VariableXName;
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        XYSeriesCollection dataset = new XYSeriesCollection();
        if(fflow_vars_array==null||fflow_vars_array.isEmpty())return;
        for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
        {
            if(FFLOW_array_file[i_fld]==null||i_fld>=fflow_vars_array.size()||times_array_fflow[i_fld]==null||times_array_fflow[i_fld].isEmpty())continue;
            int n_points=FFLOW_array_file[i_fld].size()-3;
            int well_id=Integer.parseInt((String)jComboBox5.getSelectedItem());
            int xvar=jComboBox6.getSelectedIndex();
            int var1=jComboBox7.getSelectedIndex();
            int var2=jComboBox8.getSelectedIndex();
            int timestepslider=jSlider1.getValue();
            double[][] fflow_vars_tmp=(double[][])fflow_vars_array.get(i_fld);
            int time_max=Math.min(timestepslider, times_array_fflow[i_fld].size()-1);
            double time_to_plot=(double)times_array_fflow[i_fld].get(time_max);
            for(int i=0;i<n_points;i++)
            {
                if(well_id==fflow_vars_tmp[i][0]&&time_to_plot==fflow_vars_tmp[i][1])
                {

                    series[0].add(fflow_vars_tmp[i][xvar],fflow_vars_tmp[i][var1]);
                    series[1].add(fflow_vars_tmp[i][xvar],fflow_vars_tmp[i][var2]);
                }
            }
            
            for (int i = 0; i < n_series; i++) {
                dataset.addSeries(series[i]);
            }
            dataset_var1.addSeries(series[0]);
            dataset_var2.addSeries(series[1]);
        }
        if(jCheckBox8.isSelected())
        {
                 chart_FFlow = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.HORIZONTAL,
                true,
                false,
                false);
        }else
        {
                chart_FFlow = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);
        }
        

        XYPlot plot = chart_FFlow.getXYPlot();
        plot.setDataset(1, dataset_var2);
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
        
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        for (int i = 0; i < n_series ; i++) {
            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer2.setSeriesShape(i, myNewShape);
            renderer2.setSeriesLinesVisible(i, true);
            renderer2.setSeriesShapesVisible(i, true);
        }
        
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
        
        
        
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
        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        
        plot.mapDatasetToRangeAxis(1, 1);
        
        
        if(jCheckBox6.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
 //           xAxis.setRange(1, n_points);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox7.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(VariableYName);
            //yAxis.setRange(ymin, ymax);
            plot.setRangeAxis(yAxis);
        }
        
        
        
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_FFlow);

        panelchart1.setSize(jPanelFFLOW.getSize());
        panelchart1.setVisible(true);

        jPanelFFLOW.removeAll();
        jPanelFFLOW.repaint();
        jPanelFFLOW.add(panelchart1, BorderLayout.CENTER);
        jPanelFFLOW.setVisible(true);
        jPanelFFLOW.getParent().validate();
        jPanelFFLOW.repaint();
    }

private void update_chart_FStatus()
    {
        
        int n_series = 2;
        XYSeries[] series = new XYSeries[n_series];
        String VariableXName =(String) jComboBox10.getSelectedItem();
        String VariableYName=(String)jComboBox11.getSelectedItem();
        String VariableY1Name=(String)jComboBox12.getSelectedItem();
        series[0] = new XYSeries(VariableYName);
        series[1] = new XYSeries(VariableY1Name);
       
        
        String Title = VariableYName + " , " + VariableY1Name + " Vs " + VariableXName;
        if(FSTATUS_array_file==null||FSTATUS_array_file[0]==null||FSTATUS_array_file[0].size()<4)return;
        if(fstatus_vars==null||times_array_fstatus[0]==null||times_array_fstatus[0].isEmpty())return;
        int n_points=FSTATUS_array_file[0].size()-3;
        int well_id=Integer.parseInt((String)jComboBox9.getSelectedItem());
        int xvar=jComboBox10.getSelectedIndex();
        int var1=jComboBox11.getSelectedIndex();
        int var2=jComboBox12.getSelectedIndex();
        int timestepslider=jSlider2.getValue();
        
        double time_to_plot=(double)times_array_fstatus[0].get(timestepslider);
        
     
        for(int i=0;i<n_points;i++)
        {
            if(well_id==fstatus_vars[i][0]&&time_to_plot==fstatus_vars[i][1])
            {
                
                series[0].add(fstatus_vars[i][xvar],fstatus_vars[i][var1]);
                series[1].add(fstatus_vars[i][xvar],fstatus_vars[i][var2]);
            }
        }
        XYSeriesCollection dataset_var1 = new XYSeriesCollection();
        XYSeriesCollection dataset_var2 = new XYSeriesCollection();
        XYSeriesCollection dataset = new XYSeriesCollection();
        for (int i = 0; i < n_series; i++) {
            dataset.addSeries(series[i]);
        }
        dataset_var1.addSeries(series[0]);
        dataset_var2.addSeries(series[1]);
        if(jCheckBox11.isSelected())
        {
                 chart_FStatus = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.HORIZONTAL,
                true,
                false,
                false);
        }else
        {
                chart_FStatus = ChartFactory.createXYLineChart(
                Title,
                VariableXName,
                VariableYName,
                dataset_var1,
                org.jfree.chart.plot.PlotOrientation.VERTICAL,
                true,
                false,
                false);
        }
        

        XYPlot plot = chart_FStatus.getXYPlot();
        plot.setDataset(1, dataset_var2);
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
        
        XYLineAndShapeRenderer renderer2 = new XYLineAndShapeRenderer();
        for (int i = 0; i < n_series ; i++) {
            renderer2.setSeriesStroke(i, new BasicStroke(Tough2Viewer.dataobj.LineThicness, BasicStroke.JOIN_ROUND, BasicStroke.JOIN_BEVEL));
            renderer2.setSeriesShape(i, myNewShape);
            renderer2.setSeriesLinesVisible(i, true);
            renderer2.setSeriesShapesVisible(i, true);
        }
        
        plot.setRenderer(0,renderer1);
        plot.setRenderer(1,renderer2);
        plot.getRendererForDataset(plot.getDataset(0)).setSeriesPaint(0, Color.red); 
        plot.getRendererForDataset(plot.getDataset(1)).setSeriesPaint(0, Color.blue);
        
        
        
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
        final NumberAxis yAxis2 = new NumberAxis(VariableY1Name);
        plot.setRangeAxis(1, yAxis2);
        plot.mapDatasetToRangeAxis(0, 0);
        
        plot.mapDatasetToRangeAxis(1, 1);
        
        
        if(jCheckBox9.isSelected())
        {
            LogarithmicAxis xAxis = new LogarithmicAxis(VariableXName);
            xAxis.setRange(1, n_points);
            plot.setDomainAxis(xAxis);
        }
        if(jCheckBox10.isSelected())
        {
            LogarithmicAxis yAxis = new LogarithmicAxis(VariableYName);
            //yAxis.setRange(ymin, ymax);
            plot.setRangeAxis(yAxis);
        }
        
        
        
        Tough2Viewer.dataobj.ScientificNotationAxis(plot);
        ChartPanel panelchart1 = new Tough2ViewerPRJ.T2VChartPanel(chart_FStatus);

        panelchart1.setSize(jPanelFStatus.getSize());
        panelchart1.setVisible(true);

        jPanelFStatus.removeAll();
        jPanelFStatus.repaint();
        jPanelFStatus.add(panelchart1, BorderLayout.CENTER);
        jPanelFStatus.setVisible(true);
        jPanelFStatus.getParent().validate();
        jPanelFStatus.repaint();
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        label = new javax.swing.JLabel();
        jTabbedPane1 = new javax.swing.JTabbedPane();
        jPanel2 = new javax.swing.JPanel();
        jPanel6 = new javax.swing.JPanel();
        jCheckBox1 = new javax.swing.JCheckBox();
        jCheckBox2 = new javax.swing.JCheckBox();
        jLabel1 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jCheckBox3 = new javax.swing.JCheckBox();
        jLabel2 = new javax.swing.JLabel();
        jSpinner1 = new javax.swing.JSpinner();
        jCheckBox12 = new javax.swing.JCheckBox();
        jTextField2 = new javax.swing.JTextField();
        jLabel19 = new javax.swing.JLabel();
        jCheckBox16 = new javax.swing.JCheckBox();
        jCheckBox19 = new javax.swing.JCheckBox();
        jPanel3 = new javax.swing.JPanel();
        jPanel_FOFT = new javax.swing.JPanel();
        jComboBox13 = new javax.swing.JComboBox<>();
        jLabel15 = new javax.swing.JLabel();
        jLabel16 = new javax.swing.JLabel();
        jComboBox14 = new javax.swing.JComboBox<>();
        jComboBox15 = new javax.swing.JComboBox<>();
        jLabel17 = new javax.swing.JLabel();
        jComboBox16 = new javax.swing.JComboBox<>();
        jLabel18 = new javax.swing.JLabel();
        jCheckBox13 = new javax.swing.JCheckBox();
        jCheckBox14 = new javax.swing.JCheckBox();
        jCheckBox15 = new javax.swing.JCheckBox();
        jCheckBox17 = new javax.swing.JCheckBox();
        jCheckBox20 = new javax.swing.JCheckBox();
        jPanel4 = new javax.swing.JPanel();
        jPanelFFLOW = new javax.swing.JPanel();
        jComboBox5 = new javax.swing.JComboBox<>();
        jLabel7 = new javax.swing.JLabel();
        jComboBox6 = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jComboBox7 = new javax.swing.JComboBox<>();
        jLabel10 = new javax.swing.JLabel();
        jComboBox8 = new javax.swing.JComboBox<>();
        jSlider1 = new javax.swing.JSlider();
        jCheckBox6 = new javax.swing.JCheckBox();
        jCheckBox7 = new javax.swing.JCheckBox();
        jCheckBox8 = new javax.swing.JCheckBox();
        jButton4 = new javax.swing.JButton();
        jPanel5 = new javax.swing.JPanel();
        jPanelFStatus = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        jComboBox9 = new javax.swing.JComboBox<>();
        jLabel12 = new javax.swing.JLabel();
        jComboBox10 = new javax.swing.JComboBox<>();
        jLabel13 = new javax.swing.JLabel();
        jComboBox11 = new javax.swing.JComboBox<>();
        jLabel14 = new javax.swing.JLabel();
        jComboBox12 = new javax.swing.JComboBox<>();
        jCheckBox9 = new javax.swing.JCheckBox();
        jCheckBox10 = new javax.swing.JCheckBox();
        jCheckBox11 = new javax.swing.JCheckBox();
        jSlider2 = new javax.swing.JSlider();
        jButton5 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jPanel_COFT = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jComboBox1 = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        jComboBox2 = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        jComboBox3 = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        jComboBox4 = new javax.swing.JComboBox<>();
        jCheckBox4 = new javax.swing.JCheckBox();
        jCheckBox5 = new javax.swing.JCheckBox();
        jCheckBox18 = new javax.swing.JCheckBox();
        jPanel7 = new javax.swing.JPanel();
        jPanel_GOFT = new javax.swing.JPanel();
        jComboBox17 = new javax.swing.JComboBox<>();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jComboBox18 = new javax.swing.JComboBox<>();
        jComboBox19 = new javax.swing.JComboBox<>();
        jLabel22 = new javax.swing.JLabel();
        jComboBox20 = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        jCheckBox21 = new javax.swing.JCheckBox();
        jCheckBox22 = new javax.swing.JCheckBox();
        jCheckBox23 = new javax.swing.JCheckBox();
        jCheckBox24 = new javax.swing.JCheckBox();
        jCheckBox25 = new javax.swing.JCheckBox();
        jButton3 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("LINEQ Monitor");

        jButton1.setText("Choose File");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jButton2.setText("Start");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        label.setText("jLabel1");

        jTabbedPane1.setBorder(javax.swing.BorderFactory.createCompoundBorder());

        jPanel2.setBorder(javax.swing.BorderFactory.createCompoundBorder());

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder("LINEQ"));

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 895, Short.MAX_VALUE)
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 514, Short.MAX_VALUE)
        );

        jCheckBox1.setText("X Log Scale");

        jCheckBox2.setSelected(true);
        jCheckBox2.setText("Y1 Log Scale");
        jCheckBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox2ActionPerformed(evt);
            }
        });

        jLabel1.setText("Mon. time (ms):");

        jTextField1.setText("5000");

        jCheckBox3.setSelected(true);
        jCheckBox3.setText("Beep on end");
        jCheckBox3.setToolTipText("Beep when LINEQ is not updated for 10 consecutive iterations");

        jLabel2.setText("N. of beeps:");

        jSpinner1.setToolTipText("Number of beeps when the simulation ends. 0 = continuous");
        jSpinner1.setValue(3);

        jCheckBox12.setSelected(true);
        jCheckBox12.setText("Alert when Dt<:");

        jTextField2.setText("1.0E-4");

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 15)); // NOI18N
        jLabel19.setText("DT=0.0 s");

        jCheckBox16.setText("Legend");

        jCheckBox19.setText("FirstSerie Thick=5.0f");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jCheckBox1)
                                .addComponent(jCheckBox2)
                                .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jCheckBox3)
                                .addComponent(jLabel2)
                                .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jCheckBox12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jTextField2))
                            .addComponent(jLabel19)
                            .addComponent(jCheckBox16)
                            .addComponent(jCheckBox19))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(18, 18, 18)
                .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(53, 53, 53))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(31, 31, 31)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jCheckBox1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jCheckBox3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(jCheckBox12)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel19)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jCheckBox16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox19)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(108, 108, 108))))
        );

        jTabbedPane1.addTab("LINEQ", jPanel2);

        jPanel_FOFT.setBorder(javax.swing.BorderFactory.createTitledBorder("FOFT"));

        javax.swing.GroupLayout jPanel_FOFTLayout = new javax.swing.GroupLayout(jPanel_FOFT);
        jPanel_FOFT.setLayout(jPanel_FOFTLayout);
        jPanel_FOFTLayout.setHorizontalGroup(
            jPanel_FOFTLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 910, Short.MAX_VALUE)
        );
        jPanel_FOFTLayout.setVerticalGroup(
            jPanel_FOFTLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 533, Short.MAX_VALUE)
        );

        jComboBox13.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox13ActionPerformed(evt);
            }
        });

        jLabel15.setText("ELEME Y1:");

        jLabel16.setText("Variable Y:");

        jComboBox14.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox14ActionPerformed(evt);
            }
        });

        jComboBox15.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox15ActionPerformed(evt);
            }
        });

        jLabel17.setText("ELEME Y:");

        jComboBox16.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox16ActionPerformed(evt);
            }
        });

        jLabel18.setText("Variable Y1");

        jCheckBox13.setText("X Log Scale");
        jCheckBox13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox13ActionPerformed(evt);
            }
        });

        jCheckBox14.setText("Y Log Scale");
        jCheckBox14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox14ActionPerformed(evt);
            }
        });

        jCheckBox15.setSelected(true);
        jCheckBox15.setText("2nd var");
        jCheckBox15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox15ActionPerformed(evt);
            }
        });

        jCheckBox17.setText("Legend");
        jCheckBox17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox17ActionPerformed(evt);
            }
        });

        jCheckBox20.setText("FirstSerieThick=5.0f");
        jCheckBox20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox20ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jCheckBox14)
                    .addComponent(jCheckBox13)
                    .addComponent(jComboBox16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel18)
                    .addComponent(jLabel15)
                    .addComponent(jComboBox14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel16)
                    .addComponent(jComboBox13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel17)
                    .addComponent(jComboBox15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox15)
                    .addComponent(jCheckBox17)
                    .addComponent(jCheckBox20))
                .addGap(10, 10, 10)
                .addComponent(jPanel_FOFT, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(60, 60, 60))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel_FOFT, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox13, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel16)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox14, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(19, 19, 19)
                        .addComponent(jCheckBox15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel15)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox15, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel18)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox16, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jCheckBox13)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox20)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(114, 114, 114))
        );

        jTabbedPane1.addTab("FOFT", jPanel3);

        jPanelFFLOW.setBorder(javax.swing.BorderFactory.createTitledBorder("FFlow"));

        javax.swing.GroupLayout jPanelFFLOWLayout = new javax.swing.GroupLayout(jPanelFFLOW);
        jPanelFFLOW.setLayout(jPanelFFLOWLayout);
        jPanelFFLOWLayout.setHorizontalGroup(
            jPanelFFLOWLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanelFFLOWLayout.setVerticalGroup(
            jPanelFFLOWLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jComboBox5.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox5ActionPerformed(evt);
            }
        });

        jLabel7.setText("Well:");

        jComboBox6.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox6ActionPerformed(evt);
            }
        });

        jLabel8.setText("X values");

        jLabel9.setText("Y values");

        jComboBox7.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox7ActionPerformed(evt);
            }
        });

        jLabel10.setText("Y1 values");

        jComboBox8.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox8ActionPerformed(evt);
            }
        });

        jSlider1.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSlider1StateChanged(evt);
            }
        });

        jCheckBox6.setText("X Log Scale");

        jCheckBox7.setText("Y1 Log Scale");

        jCheckBox8.setText("Rotate chart");
        jCheckBox8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox8ActionPerformed(evt);
            }
        });

        jButton4.setText("Load FFlow");
        jButton4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton4ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addGap(29, 29, 29)
                        .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBox7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBox8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel9))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel8))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel10))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel7))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jCheckBox6))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jCheckBox7))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jCheckBox8))
                    .addGroup(jPanel4Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jButton4)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSlider1, javax.swing.GroupLayout.DEFAULT_SIZE, 994, Short.MAX_VALUE)
                    .addComponent(jPanelFFLOW, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(34, 34, 34))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(jLabel7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox5, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox6, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox7, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox8, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox7)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox8)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jButton4)
                .addContainerGap(262, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanelFFLOW, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSlider1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(50, 50, 50))
        );

        jTabbedPane1.addTab("FFlow", jPanel4);

        jPanelFStatus.setBorder(javax.swing.BorderFactory.createTitledBorder("FStatus"));

        javax.swing.GroupLayout jPanelFStatusLayout = new javax.swing.GroupLayout(jPanelFStatus);
        jPanelFStatus.setLayout(jPanelFStatusLayout);
        jPanelFStatusLayout.setHorizontalGroup(
            jPanelFStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanelFStatusLayout.setVerticalGroup(
            jPanelFStatusLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 578, Short.MAX_VALUE)
        );

        jLabel11.setText("Well:");

        jComboBox9.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox9ActionPerformed(evt);
            }
        });

        jLabel12.setText("X Values");

        jComboBox10.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox10ActionPerformed(evt);
            }
        });

        jLabel13.setText("Y Values");

        jComboBox11.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox11ActionPerformed(evt);
            }
        });

        jLabel14.setText("Y1 Values");

        jComboBox12.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox12ActionPerformed(evt);
            }
        });

        jCheckBox9.setText("X Log Scale");
        jCheckBox9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox9ActionPerformed(evt);
            }
        });

        jCheckBox10.setText("Y Log Scale");
        jCheckBox10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox10ActionPerformed(evt);
            }
        });

        jCheckBox11.setText("Y1 Log scale");
        jCheckBox11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox11ActionPerformed(evt);
            }
        });

        jSlider2.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                jSlider2StateChanged(evt);
            }
        });

        jButton5.setText("Load FStatus");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
        jPanel5.setLayout(jPanel5Layout);
        jPanel5Layout.setHorizontalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(jPanel5Layout.createSequentialGroup()
                                    .addGap(6, 6, 6)
                                    .addComponent(jComboBox10, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                .addComponent(jComboBox9, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(18, 18, 18))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                        .addContainerGap()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jComboBox12, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jComboBox11, javax.swing.GroupLayout.Alignment.LEADING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(18, 18, 18))
                    .addGroup(jPanel5Layout.createSequentialGroup()
                        .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(13, 13, 13)
                                .addComponent(jLabel12))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addGap(12, 12, 12)
                                .addComponent(jLabel13))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jLabel14))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jCheckBox9))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jCheckBox10))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jCheckBox11))
                            .addGroup(jPanel5Layout.createSequentialGroup()
                                .addContainerGap()
                                .addComponent(jButton5)))
                        .addGap(9, 9, 9)))
                .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jSlider2, javax.swing.GroupLayout.DEFAULT_SIZE, 955, Short.MAX_VALUE)
                    .addComponent(jPanelFStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(62, 62, 62))
        );
        jPanel5Layout.setVerticalGroup(
            jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox10, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel13)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox11, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel14)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox11)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton5)
                .addGap(259, 259, 259))
            .addGroup(jPanel5Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanelFStatus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jSlider2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38))
        );

        jTabbedPane1.addTab("FStatus", jPanel5);

        jPanel_COFT.setBorder(javax.swing.BorderFactory.createTitledBorder("COFT"));

        javax.swing.GroupLayout jPanel_COFTLayout = new javax.swing.GroupLayout(jPanel_COFT);
        jPanel_COFT.setLayout(jPanel_COFTLayout);
        jPanel_COFTLayout.setHorizontalGroup(
            jPanel_COFTLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 980, Short.MAX_VALUE)
        );
        jPanel_COFTLayout.setVerticalGroup(
            jPanel_COFTLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );

        jLabel3.setText("CONNE Y N.:");

        jComboBox1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox1ActionPerformed(evt);
            }
        });

        jLabel4.setText("Variable Y:");

        jComboBox2.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox2ActionPerformed(evt);
            }
        });

        jLabel5.setText("CONNE Y1:");

        jComboBox3.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox3ActionPerformed(evt);
            }
        });

        jLabel6.setText("Variable Y1:");

        jComboBox4.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox4ActionPerformed(evt);
            }
        });

        jCheckBox4.setText("X log Scale");
        jCheckBox4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox4ActionPerformed(evt);
            }
        });

        jCheckBox5.setText("Y Log Scale");
        jCheckBox5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox5ActionPerformed(evt);
            }
        });

        jCheckBox18.setText("Legend");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(28, 28, 28)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5)
                            .addComponent(jLabel6))
                        .addGap(41, 41, 41))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jCheckBox5)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jComboBox2, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jComboBox1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jComboBox3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jComboBox4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jCheckBox4, javax.swing.GroupLayout.Alignment.TRAILING))
                            .addComponent(jCheckBox18))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jPanel_COFT, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jComboBox4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jCheckBox4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jCheckBox18)
                .addContainerGap(296, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel_COFT, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("COFT", jPanel1);

        jPanel_GOFT.setBorder(javax.swing.BorderFactory.createTitledBorder("GOFT"));

        javax.swing.GroupLayout jPanel_GOFTLayout = new javax.swing.GroupLayout(jPanel_GOFT);
        jPanel_GOFT.setLayout(jPanel_GOFTLayout);
        jPanel_GOFTLayout.setHorizontalGroup(
            jPanel_GOFTLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 910, Short.MAX_VALUE)
        );
        jPanel_GOFTLayout.setVerticalGroup(
            jPanel_GOFTLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 533, Short.MAX_VALUE)
        );

        jComboBox17.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox17.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox17ActionPerformed(evt);
            }
        });

        jLabel20.setText("ELEME Y1:");

        jLabel21.setText("Variable Y:");

        jComboBox18.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox18.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox18ActionPerformed(evt);
            }
        });

        jComboBox19.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox19.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox19ActionPerformed(evt);
            }
        });

        jLabel22.setText("ELEME Y:");

        jComboBox20.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        jComboBox20.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jComboBox20ActionPerformed(evt);
            }
        });

        jLabel23.setText("Variable Y1");

        jCheckBox21.setText("X Log Scale");
        jCheckBox21.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox21ActionPerformed(evt);
            }
        });

        jCheckBox22.setText("Y Log Scale");
        jCheckBox22.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox22ActionPerformed(evt);
            }
        });

        jCheckBox23.setSelected(true);
        jCheckBox23.setText("2nd var");
        jCheckBox23.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox23ActionPerformed(evt);
            }
        });

        jCheckBox24.setText("Legend");
        jCheckBox24.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox24ActionPerformed(evt);
            }
        });

        jCheckBox25.setText("FirstSerieThick=5.0f");
        jCheckBox25.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jCheckBox25ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout jPanel7Layout = new javax.swing.GroupLayout(jPanel7);
        jPanel7.setLayout(jPanel7Layout);
        jPanel7Layout.setHorizontalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jCheckBox22)
                    .addComponent(jCheckBox21)
                    .addComponent(jComboBox20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel23)
                    .addComponent(jLabel20)
                    .addComponent(jComboBox18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel21)
                    .addComponent(jComboBox17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel22)
                    .addComponent(jComboBox19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox23)
                    .addComponent(jCheckBox24)
                    .addComponent(jCheckBox25))
                .addGap(10, 10, 10)
                .addComponent(jPanel_GOFT, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(60, 60, 60))
        );
        jPanel7Layout.setVerticalGroup(
            jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel7Layout.createSequentialGroup()
                .addGroup(jPanel7Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel_GOFT, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel7Layout.createSequentialGroup()
                        .addGap(22, 22, 22)
                        .addComponent(jLabel22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox17, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jLabel21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox18, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(19, 19, 19)
                        .addComponent(jCheckBox23)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel20)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jComboBox19, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel23)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jComboBox20, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jCheckBox21)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox22)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox24)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jCheckBox25)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(114, 114, 114))
        );

        jTabbedPane1.addTab("GOFT", jPanel7);

        jButton3.setText("Choose FolderList.dat");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jButton3)
                .addGap(38, 38, 38)
                .addComponent(jButton2)
                .addGap(18, 18, 18)
                .addComponent(label, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jButton2)
                    .addComponent(label)
                    .addComponent(jButton3))
                .addGap(18, 18, 18)
                .addComponent(jTabbedPane1)
                .addGap(13, 13, 13))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.MonitoringFileLINEQFolder;
        JFileChooser fileChooser = new JFileChooser(FilePathString);
        //fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        int option = fileChooser.showOpenDialog(this);
        n_folders_to_monitoring=1;
        PrepareArrays();
        LINEQ_File=new File[1];
        LINEQ_array_file=new ArrayList[1];
        
        if(option == JFileChooser.APPROVE_OPTION)
        {
            LINEQ_File[0] = fileChooser.getSelectedFile();
            label.setText("Folder Selected: " + LINEQ_File[0].getAbsolutePath());
            LINEQ_array_file[0]=read_lineq_file(LINEQ_File[0]);
            String LINEQ_string_path=LINEQ_File[0].toString();
            int n=LINEQ_string_path.lastIndexOf("LINEQ");
            String MESH_Sting_path=LINEQ_string_path.substring(0,n);
            MESH_Sting_path=MESH_Sting_path+java.io.File.separator + "MESH";
            MESH_File=new File(MESH_Sting_path);
            MESH_array_file=read_file(MESH_File);
            String COFT_string_path=LINEQ_string_path.substring(0,n);
            COFT_string_path=COFT_string_path+java.io.File.separator + "COFT";
            COFT_File[0]=new File(COFT_string_path);
            COFT_array_file[0]=read_file(COFT_File[0]);
            
            
            String FOFT_string_path=LINEQ_string_path.substring(0,n);
            FOFT_string_path=FOFT_string_path+java.io.File.separator + "FOFT";
            FOFT_File[0]=new File(FOFT_string_path);
            FOFT_array_file[0]=read_file(FOFT_File[0]);
            String GOFT_string_path=LINEQ_string_path.substring(0,n);
            GOFT_string_path=LINEQ_string_path.substring(0,n)+java.io.File.separator + "GOFT";
            GOFT_File[0]=new File(GOFT_string_path);
            GOFT_array_file[0]=read_file(GOFT_File[0]);
            
            
            UpdateDataLINEQ();
            update_chart_LINEQ();
            prepare_eleme_conne_names();            
            
            UpdateDataCOFT();
            update_chart_COFT();
            UpdateDataFOFT();
            UpdateDataGOFT();
            update_chart_FOFT();
            update_chart_GOFT();
            String FFLOW_string_path=LINEQ_string_path.substring(0,n);
            FFLOW_string_path=FFLOW_string_path+java.io.File.separator + "FFLOW";
            FFLOW_FILE[0]=new File(FFLOW_string_path);
            FFLOW_array_file[0]=read_file(FFLOW_FILE[0]);
            if(UpdateDataFFLOW()>0) update_chart_FFlow();

            String FSTATUS_string_path=LINEQ_string_path.substring(0,n);
            FSTATUS_string_path=FSTATUS_string_path+java.io.File.separator + "FStatus";
            FSTATUS_FILE=new File(FSTATUS_string_path);
            FSTATUS_array_file[0]=read_file(FSTATUS_FILE);
            if(UpdateDataFStatus()>1) update_chart_FStatus();


            Tough2Viewer.dataobj.MonitoringFileLINEQFolder=LINEQ_File[0].getAbsolutePath();
            Tough2Viewer.dataobj.write_tough2viewer_settings();
        }
        else
        {
            label.setText("Open command canceled");
        }
       
        
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        int delay=Integer.parseInt(jTextField1.getText());
        if (jButton2.getText().contains("Start"))
        {
            for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
            {
                last_call_n_points[i_fld]=0;
                no_advancing[i_fld]=0;
                n_of_beeps=0;
            }
            t=new Timer();
            TimerTask task = new TimerTask()
            {
                public void run()
                {
                    //System.out.println("Task performed on: " + new Date() + "n" +"Thread's name: " + Thread.currentThread().getName());
                    for(int i=0;i<n_folders_to_monitoring;i++)
                    {
                    
                   
                        LINEQ_array_file[i]=read_lineq_file(LINEQ_File[i]);
                        UpdateDataLINEQ();
                        update_chart_LINEQ();
                        COFT_array_file[i]=read_file(COFT_File[i]);
                        UpdateDataCOFT();
                        update_chart_COFT();
                    }
                }
            };
            t.schedule(task, delay, delay);
            
            
            jButton2.setText("Stop");
        }else
        {
            jButton2.setText("Start");
            t.cancel();
            for(int i_fld=0;i_fld<n_folders_to_monitoring;i_fld++)
            {
                LINEQ_array_file[i_fld]=read_lineq_file(LINEQ_File[i_fld]);
                COFT_array_file[i_fld]=read_file(COFT_File[i_fld]);
                FOFT_array_file[i_fld]=read_file(FOFT_File[i_fld]);
                FFLOW_array_file[i_fld]=read_file(FFLOW_FILE[i_fld]);
                FSTATUS_array_file[i_fld]=read_file(FSTATUS_FILE);
                UpdateDataLINEQ();
                update_chart_LINEQ();
                UpdateDataCOFT();
                update_chart_COFT();
                UpdateDataFOFT();
                update_chart_FOFT();
                UpdateDataFFLOW();
                update_chart_FFlow();
                UpdateDataFStatus();
                update_chart_FStatus();
            }
        }
        
        
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jCheckBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox2ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jCheckBox2ActionPerformed

    private void jComboBox1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox1ActionPerformed
        coft_conne1_selected_index=jComboBox1.getSelectedIndex();
        update_chart_COFT();
       
    }//GEN-LAST:event_jComboBox1ActionPerformed

    private void jComboBox3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox3ActionPerformed
        coft_conne2_selected_index=jComboBox3.getSelectedIndex();
        update_chart_COFT();
    }//GEN-LAST:event_jComboBox3ActionPerformed

    private void jCheckBox4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox4ActionPerformed
        
        update_chart_COFT();
    }//GEN-LAST:event_jCheckBox4ActionPerformed

    private void jComboBox2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox2ActionPerformed
        coft_var1_selected_index=jComboBox2.getSelectedIndex();
        update_chart_COFT();
    }//GEN-LAST:event_jComboBox2ActionPerformed

    private void jComboBox4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox4ActionPerformed
        coft_var2_selected_index=jComboBox4.getSelectedIndex(); 
        update_chart_COFT();
    }//GEN-LAST:event_jComboBox4ActionPerformed

    private void jCheckBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox5ActionPerformed
         update_chart_COFT();
    }//GEN-LAST:event_jCheckBox5ActionPerformed

    private void jComboBox5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox5ActionPerformed
        update_chart_FFlow();
    }//GEN-LAST:event_jComboBox5ActionPerformed

    private void jComboBox6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox6ActionPerformed
        update_chart_FFlow();
    }//GEN-LAST:event_jComboBox6ActionPerformed

    private void jComboBox7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox7ActionPerformed
        update_chart_FFlow();
    }//GEN-LAST:event_jComboBox7ActionPerformed

    private void jComboBox8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox8ActionPerformed
        update_chart_FFlow();
    }//GEN-LAST:event_jComboBox8ActionPerformed

    private void jSlider1StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSlider1StateChanged
       update_chart_FFlow();
    }//GEN-LAST:event_jSlider1StateChanged

    private void jCheckBox8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox8ActionPerformed
        update_chart_FFlow();
    }//GEN-LAST:event_jCheckBox8ActionPerformed

    private void jComboBox9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox9ActionPerformed
       update_chart_FStatus();
    }//GEN-LAST:event_jComboBox9ActionPerformed

    private void jComboBox10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox10ActionPerformed
         update_chart_FStatus();
    }//GEN-LAST:event_jComboBox10ActionPerformed

    private void jComboBox11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox11ActionPerformed
         update_chart_FStatus();
    }//GEN-LAST:event_jComboBox11ActionPerformed

    private void jComboBox12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox12ActionPerformed
         update_chart_FStatus();
    }//GEN-LAST:event_jComboBox12ActionPerformed

    private void jCheckBox9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox9ActionPerformed
        update_chart_FStatus();
    }//GEN-LAST:event_jCheckBox9ActionPerformed

    private void jCheckBox10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox10ActionPerformed
         update_chart_FStatus();
    }//GEN-LAST:event_jCheckBox10ActionPerformed

    private void jCheckBox11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox11ActionPerformed
        update_chart_FStatus();
    }//GEN-LAST:event_jCheckBox11ActionPerformed

    private void jSlider2StateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_jSlider2StateChanged
        update_chart_FStatus();
    }//GEN-LAST:event_jSlider2StateChanged

    private void jComboBox15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox15ActionPerformed
       update_chart_FOFT();
    }//GEN-LAST:event_jComboBox15ActionPerformed

    private void jComboBox13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox13ActionPerformed
        update_chart_FOFT();
    }//GEN-LAST:event_jComboBox13ActionPerformed

    private void jComboBox14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox14ActionPerformed
       update_chart_FOFT();
    }//GEN-LAST:event_jComboBox14ActionPerformed

    private void jComboBox16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox16ActionPerformed
       update_chart_FOFT();
    }//GEN-LAST:event_jComboBox16ActionPerformed

    private void jCheckBox13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox13ActionPerformed
        update_chart_FOFT();
    }//GEN-LAST:event_jCheckBox13ActionPerformed

    private void jCheckBox14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox14ActionPerformed
       update_chart_FOFT();
    }//GEN-LAST:event_jCheckBox14ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.MonitoringFileLINEQFolder;
        JFileChooser fileChooser = new JFileChooser(FilePathString);
        final JFileChooser fc = new JFileChooser(FilePathString);
        fc.setDialogTitle("Open mesh");
        int returnVal = fc.showOpenDialog(MonitoringLINEQFile.this);
        
        if (returnVal == JFileChooser.APPROVE_OPTION) {//start IF
            File file = fc.getSelectedFile();
            
            filename_paths = file.getName();
            //iTough2Viewer.dataobj.set_DataFileName(fileName);
            FilePath = file.getAbsolutePath().replace(filename_paths,"");
            SimulationPaths=read_file(file);
            simulationNames = new ArrayList<>();
            for (Object o : SimulationPaths) {
                String path = (String) o;
                String nome = new File(path).getName();
                simulationNames.add(nome);
            }
            n_folders_to_monitoring=SimulationPaths.size();
            PrepareArrays();
//            LINEQ_File=new File[n_folders_to_monitoring];
//            LINEQ_array_file=new ArrayList[n_folders_to_monitoring];
            for(int i=0;i<n_folders_to_monitoring;i++)
            {
                LINEQ_File[i]=new File((String)SimulationPaths.get(i)+java.io.File.separator + "LINEQ");
                LINEQ_array_file[i]=read_lineq_file(LINEQ_File[i]);
                COFT_File[i]=new File((String)SimulationPaths.get(i)+java.io.File.separator + "COFT");//MODIFY IN ARRAY!!!
                COFT_array_file[i]=read_file(COFT_File[i]);
                FOFT_File[i]=new File((String)SimulationPaths.get(i)+java.io.File.separator + "FOFT");//MODIFY IN ARRAY!!!
                FOFT_array_file[i]=read_file(FOFT_File[i]);
                GOFT_File[i]=new File((String)SimulationPaths.get(i)+java.io.File.separator + "GOFT");//MODIFY IN ARRAY!!!
                GOFT_array_file[i]=read_file(GOFT_File[i]);
                FFLOW_FILE[i]=new File((String)SimulationPaths.get(i)+java.io.File.separator + "FFLOW");
                FFLOW_array_file[i]=read_file(FFLOW_FILE[i]);
                
            }
            //this goes outside the loop...
            String MESH_Sting_path=(String)SimulationPaths.get(0)+java.io.File.separator + "MESH";
            MESH_File=new File(MESH_Sting_path);
            MESH_array_file=read_file(MESH_File);
            UpdateDataLINEQ();
            update_chart_LINEQ();
            prepare_eleme_conne_names();
            UpdateDataCOFT();
            update_chart_COFT();
            UpdateDataFOFT();
            update_chart_FOFT();
            UpdateDataGOFT();
            update_chart_GOFT();
            
            
            
        }
        
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.MonitoringFileLINEQFolder;
        JFileChooser fileChooser = new JFileChooser(FilePathString);
        //fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        int option = fileChooser.showOpenDialog(this);
        n_folders_to_monitoring=1;
        PrepareArrays();
        if(option == JFileChooser.APPROVE_OPTION)
        {
            
            
            
            FFLOW_FILE[0]=fileChooser.getSelectedFile();
            FFLOW_array_file[0]=read_file(FFLOW_FILE[0]);
            UpdateDataFFLOW();
            update_chart_FFlow(); 
        }
        
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        String FilePathString = Tough2Viewer.dataobj.MonitoringFileLINEQFolder;
        JFileChooser fileChooser = new JFileChooser(FilePathString);
        //fileChooser.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        int option = fileChooser.showOpenDialog(this);
        n_folders_to_monitoring=1;
        PrepareArrays();
        FSTATUS_array_file[0]=new ArrayList();
        if(option == JFileChooser.APPROVE_OPTION)
        {
            
            
           

            FSTATUS_FILE=fileChooser.getSelectedFile();
            FSTATUS_array_file[0]=read_file(FSTATUS_FILE);
            UpdateDataFStatus();
            update_chart_FStatus();
        }
    }//GEN-LAST:event_jButton5ActionPerformed

    private void jComboBox17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox17ActionPerformed
        update_chart_GOFT();
    }//GEN-LAST:event_jComboBox17ActionPerformed

    private void jComboBox18ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox18ActionPerformed
        update_chart_GOFT();
    }//GEN-LAST:event_jComboBox18ActionPerformed

    private void jComboBox19ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox19ActionPerformed
        update_chart_GOFT();
    }//GEN-LAST:event_jComboBox19ActionPerformed

    private void jComboBox20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jComboBox20ActionPerformed
        update_chart_GOFT();
    }//GEN-LAST:event_jComboBox20ActionPerformed

    private void jCheckBox21ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox21ActionPerformed
        update_chart_GOFT();
    }//GEN-LAST:event_jCheckBox21ActionPerformed

    private void jCheckBox22ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox22ActionPerformed
        update_chart_GOFT();
    }//GEN-LAST:event_jCheckBox22ActionPerformed

    private void jCheckBox15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox15ActionPerformed
       update_chart_FOFT();
    }//GEN-LAST:event_jCheckBox15ActionPerformed

    private void jCheckBox17ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox17ActionPerformed
      update_chart_FOFT();
    }//GEN-LAST:event_jCheckBox17ActionPerformed

    private void jCheckBox20ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox20ActionPerformed
       update_chart_FOFT();
    }//GEN-LAST:event_jCheckBox20ActionPerformed

    private void jCheckBox23ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox23ActionPerformed
       update_chart_GOFT();
    }//GEN-LAST:event_jCheckBox23ActionPerformed

    private void jCheckBox24ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox24ActionPerformed
       update_chart_GOFT();
    }//GEN-LAST:event_jCheckBox24ActionPerformed

    private void jCheckBox25ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jCheckBox25ActionPerformed
      update_chart_GOFT();
    }//GEN-LAST:event_jCheckBox25ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MonitoringLINEQFile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MonitoringLINEQFile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MonitoringLINEQFile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MonitoringLINEQFile.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MonitoringLINEQFile().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JCheckBox jCheckBox1;
    private javax.swing.JCheckBox jCheckBox10;
    private javax.swing.JCheckBox jCheckBox11;
    private javax.swing.JCheckBox jCheckBox12;
    private javax.swing.JCheckBox jCheckBox13;
    private javax.swing.JCheckBox jCheckBox14;
    private javax.swing.JCheckBox jCheckBox15;
    private javax.swing.JCheckBox jCheckBox16;
    private javax.swing.JCheckBox jCheckBox17;
    private javax.swing.JCheckBox jCheckBox18;
    private javax.swing.JCheckBox jCheckBox19;
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox20;
    private javax.swing.JCheckBox jCheckBox21;
    private javax.swing.JCheckBox jCheckBox22;
    private javax.swing.JCheckBox jCheckBox23;
    private javax.swing.JCheckBox jCheckBox24;
    private javax.swing.JCheckBox jCheckBox25;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JCheckBox jCheckBox4;
    private javax.swing.JCheckBox jCheckBox5;
    private javax.swing.JCheckBox jCheckBox6;
    private javax.swing.JCheckBox jCheckBox7;
    private javax.swing.JCheckBox jCheckBox8;
    private javax.swing.JCheckBox jCheckBox9;
    private javax.swing.JComboBox<String> jComboBox1;
    private javax.swing.JComboBox<String> jComboBox10;
    private javax.swing.JComboBox<String> jComboBox11;
    private javax.swing.JComboBox<String> jComboBox12;
    private javax.swing.JComboBox<String> jComboBox13;
    private javax.swing.JComboBox<String> jComboBox14;
    private javax.swing.JComboBox<String> jComboBox15;
    private javax.swing.JComboBox<String> jComboBox16;
    private javax.swing.JComboBox<String> jComboBox17;
    private javax.swing.JComboBox<String> jComboBox18;
    private javax.swing.JComboBox<String> jComboBox19;
    private javax.swing.JComboBox<String> jComboBox2;
    private javax.swing.JComboBox<String> jComboBox20;
    private javax.swing.JComboBox<String> jComboBox3;
    private javax.swing.JComboBox<String> jComboBox4;
    private javax.swing.JComboBox<String> jComboBox5;
    private javax.swing.JComboBox<String> jComboBox6;
    private javax.swing.JComboBox<String> jComboBox7;
    private javax.swing.JComboBox<String> jComboBox8;
    private javax.swing.JComboBox<String> jComboBox9;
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
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanelFFLOW;
    private javax.swing.JPanel jPanelFStatus;
    private javax.swing.JPanel jPanel_COFT;
    private javax.swing.JPanel jPanel_FOFT;
    private javax.swing.JPanel jPanel_GOFT;
    private javax.swing.JSlider jSlider1;
    private javax.swing.JSlider jSlider2;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JLabel label;
    // End of variables declaration//GEN-END:variables
}
