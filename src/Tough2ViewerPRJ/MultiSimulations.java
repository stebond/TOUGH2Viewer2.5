/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.swing.DefaultListModel;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 *
 * @author stefano.bondua
 */
public class MultiSimulations extends javax.swing.JFrame {
String FilePathString;
ArrayList INPUT_array_file = new ArrayList();
ArrayList SimulationPaths=new ArrayList();
DefaultListModel model_list1;
DefaultListModel model_list2;
DefaultListModel model_list3;
DefaultListModel model_list4;
 String FilePath;
 String inputFileFullPath=null;//last input file loaded (saved in the .ini file)
 String WorkingFolder;
 int StartMesh=0;
 int StartINCON=0;
 int EndINCON=0;
 int EndMesh=0;
 int end_of_input_file=0;
 String filename;
 String filename_paths;
 boolean modify_incon=false;
 boolean modify_PMX=false;
    /**
     * Creates new form MultiSimulations
     */
    public MultiSimulations() {
        initComponents();
        FilePathString=Tough2Viewer.dataobj.get_WorkingPath();
        model_list1 = new DefaultListModel();
        model_list2 = new DefaultListModel();
        model_list3 = new DefaultListModel();
        model_list4 = new DefaultListModel();
        String[] var_name=Tough2Viewer.dataobj.getVariableName();
        for (int i = 0; i < var_name.length; i++) {
            model_list1.add(i, var_name[i]);
            model_list2.add(i, var_name[i]);
            model_list4.add(i, var_name[i]);
            
        }
        jList1.setModel(model_list1);
        jList2.setModel(model_list2);
        jList3.setModel(model_list3);
        jList4.setModel(model_list4);
        restoreSettings();
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                saveSettings();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                saveSettings();
            }
        });
    }

    private static String namesOf(javax.swing.JList<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String v : list.getSelectedValuesList()) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append(v);
        }
        return sb.toString();
    }

    private static void selectNames(javax.swing.JList<String> list, String names) {
        if (names == null || names.isEmpty()) {
            return;
        }
        java.util.List<String> wanted = java.util.Arrays.asList(names.split("\n"));
        ArrayList<Integer> idx = new ArrayList<Integer>();
        for (int i = 0; i < list.getModel().getSize(); i++) {
            if (wanted.contains(list.getModel().getElementAt(i))) {
                idx.add(i);
            }
        }
        int[] sel = new int[idx.size()];
        for (int i = 0; i < sel.length; i++) {
            sel[i] = idx.get(i);
        }
        list.setSelectedIndices(sel);
    }

    /** Saves the parameters of this window in the .ini file; they are proposed again the next time the window is opened. */
    private void saveSettings() {
        try {
            java.util.Map<String, String> m = Tough2Viewer.dataobj.multiSimSettings;
            m.put("ExePath", jTextField1.getText());
            m.put("ExeFile", jTextField2.getText());
            m.put("ShowPreview", jCheckBox1.isSelected() ? "1" : "0");
            m.put("ELEMExCONNE", jCheckBox2.isSelected() ? "1" : "0");
            m.put("Parallel", jCheckBox3.isSelected() ? "1" : "0");
            m.put("Notes", jTextArea1.getText());
            m.put("Tab", Integer.toString(jTabbedPane1.getSelectedIndex()));
            m.put("PermVars", namesOf(jList1));
            m.put("PorosityVars", namesOf(jList2));
            m.put("RocktypeVars", namesOf(jList4));
            if (inputFileFullPath != null) {
                m.put("InputFile", inputFileFullPath);
            }
            Tough2Viewer.dataobj.write_tough2viewer_settings();
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("MultiSimulations.saveSettings: " + ex);
        }
    }

    private void restoreSettings() {
        try {
            java.util.Map<String, String> m = Tough2Viewer.dataobj.multiSimSettings;
            if (m.isEmpty()) {
                return;
            }
            if (m.get("ExePath") != null) {
                jTextField1.setText(m.get("ExePath"));
            }
            if (m.get("ExeFile") != null) {
                jTextField2.setText(m.get("ExeFile"));
            }
            if (m.get("ShowPreview") != null) {
                jCheckBox1.setSelected(m.get("ShowPreview").equals("1"));
            }
            if (m.get("ELEMExCONNE") != null) {
                jCheckBox2.setSelected(m.get("ELEMExCONNE").equals("1"));
            }
            if (m.get("Parallel") != null) {
                jCheckBox3.setSelected(m.get("Parallel").equals("1"));
            }
            if (m.get("Notes") != null && !m.get("Notes").isEmpty()) {
                jTextArea1.setText(m.get("Notes"));
            }
            selectNames(jList1, m.get("PermVars"));
            selectNames(jList2, m.get("PorosityVars"));
            selectNames(jList4, m.get("RocktypeVars"));
            String in = m.get("InputFile");
            if (in != null && !in.isEmpty()) {
                File f = new File(in);
                if (f.getParentFile() != null && f.getParentFile().isDirectory()) {
                    FilePathString = f.getParentFile().getPath();
                    inputFileFullPath = in;
                }
            }
            try {
                int tab = Integer.parseInt(m.get("Tab"));
                if (tab >= 0 && tab < jTabbedPane1.getTabCount()) {
                    jTabbedPane1.setSelectedIndex(tab);
                }
            } catch (NumberFormatException ex) {
                // keep the first tab
            }
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("MultiSimulations.restoreSettings: " + ex);
        }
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
        jScrollPane1 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jButton1 = new javax.swing.JButton();
        jCheckBox1 = new javax.swing.JCheckBox();
        jPanel2 = new javax.swing.JPanel();
        jButton2 = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jList1 = new javax.swing.JList<>();
        jPanel4 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        jList2 = new javax.swing.JList<>();
        jButton5 = new javax.swing.JButton();
        jPanel6 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        jList4 = new javax.swing.JList<>();
        jCheckBox2 = new javax.swing.JCheckBox();
        jLabel7 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        jTextArea1 = new javax.swing.JTextArea();
        jPanel5 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton3 = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jTextField1 = new javax.swing.JTextField();
        jButton4 = new javax.swing.JButton();
        jCheckBox3 = new javax.swing.JCheckBox();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jList3 = new javax.swing.JList<>();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Multiple simulations generator");

        jTextPane1.setFont(new java.awt.Font("Courier", 0, 12)); // NOI18N
        jScrollPane1.setViewportView(jTextPane1);

        jButton1.setText("Load INPUT FILE");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jCheckBox1.setText("ShowPreview");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 770, Short.MAX_VALUE)
                .addContainerGap())
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jButton1)
                .addGap(18, 18, 18)
                .addComponent(jCheckBox1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1)
                    .addComponent(jCheckBox1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 436, Short.MAX_VALUE)
                .addContainerGap())
        );

        jTabbedPane1.addTab("Input File", jPanel1);

        jButton2.setText("Generate new files");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });

        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder("ELEME"));

        jLabel1.setText("Select Perm Modifiers vars:");

        jList1.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane2.setViewportView(jList1);

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 215, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 187, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane2)
                .addContainerGap())
        );

        jPanel4.setBorder(javax.swing.BorderFactory.createTitledBorder("INCON"));

        jLabel2.setText("Select Porosity vars");

        jList2.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jScrollPane3.setViewportView(jList2);

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 205, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel4Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );

        jButton5.setText("Open in text editor");
        jButton5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton5ActionPerformed(evt);
            }
        });

        jPanel6.setBorder(javax.swing.BorderFactory.createTitledBorder("ELEME (RockType)"));

        jLabel6.setText("Select Rocktype [(int)vars]");

        jList4.setModel(new javax.swing.AbstractListModel<String>() {
            String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
            public int getSize() { return strings.length; }
            public String getElementAt(int i) { return strings[i]; }
        });
        jList4.setEnabled(false);
        jScrollPane5.setViewportView(jList4);

        javax.swing.GroupLayout jPanel6Layout = new javax.swing.GroupLayout(jPanel6);
        jPanel6.setLayout(jPanel6Layout);
        jPanel6Layout.setHorizontalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel6Layout.createSequentialGroup()
                        .addComponent(jLabel6)
                        .addGap(0, 49, Short.MAX_VALUE))
                    .addComponent(jScrollPane5))
                .addContainerGap())
        );
        jPanel6Layout.setVerticalGroup(
            jPanel6Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel6Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel6)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane5)
                .addContainerGap())
        );

        jCheckBox2.setText("ELEMExCONNE");

        jLabel7.setText("Notes:");

        jTextArea1.setColumns(20);
        jTextArea1.setRows(5);
        jTextArea1.setText("Please Enter a brief description of you run.\nDescription of the base case:\nParameters used:\nResults to be analized:");
        jScrollPane6.setViewportView(jTextArea1);

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel7)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 451, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jButton5, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jCheckBox2)
                    .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton2))
                .addGap(51, 51, 51))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jPanel6, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jCheckBox2)
                    .addComponent(jLabel7))
                .addGap(8, 8, 8)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton5))
                    .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 169, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Multiple file generation", jPanel2);

        jLabel4.setText("EXE file");

        jTextField2.setText("EWASG");

        jButton3.setText("RUN Simulations");
        jButton3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton3ActionPerformed(evt);
            }
        });

        jLabel3.setText("EXE Path");

        jTextField1.setText(Tough2ViewerPRJ.OsUtil.isWindows() ? "C:\\BIN\\" : System.getProperty("user.home") + java.io.File.separator);

            jButton4.setText("Select another folder");
            jButton4.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent evt) {
                    jButton4ActionPerformed(evt);
                }
            });

            jCheckBox3.setText("Parallel");

            javax.swing.GroupLayout jPanel5Layout = new javax.swing.GroupLayout(jPanel5);
            jPanel5.setLayout(jPanel5Layout);
            jPanel5Layout.setHorizontalGroup(
                jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(jPanel5Layout.createSequentialGroup()
                    .addGap(38, 38, 38)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(jPanel5Layout.createSequentialGroup()
                            .addComponent(jLabel3)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(jTextField1))
                        .addGroup(jPanel5Layout.createSequentialGroup()
                            .addComponent(jLabel4)
                            .addGap(18, 18, 18)
                            .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jButton4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addComponent(jCheckBox3)
                    .addContainerGap(408, Short.MAX_VALUE))
            );
            jPanel5Layout.setVerticalGroup(
                jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel5Layout.createSequentialGroup()
                    .addGap(10, 10, 10)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel3)
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(24, 24, 24)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel4)
                        .addComponent(jTextField2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGap(37, 37, 37)
                    .addComponent(jButton4)
                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                    .addGroup(jPanel5Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jButton3)
                        .addComponent(jCheckBox3))
                    .addContainerGap(314, Short.MAX_VALUE))
            );

            jTabbedPane1.addTab("RUN Options", jPanel5);

            jLabel5.setText("Simulations to run:");

            jList3.setModel(new javax.swing.AbstractListModel<String>() {
                String[] strings = { "Item 1", "Item 2", "Item 3", "Item 4", "Item 5" };
                public int getSize() { return strings.length; }
                public String getElementAt(int i) { return strings[i]; }
            });
            jScrollPane4.setViewportView(jList3);

            javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
            getContentPane().setLayout(layout);
            layout.setHorizontalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addContainerGap()
                    .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 776, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGap(18, 18, 18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel5)
                        .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 600, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            );
            layout.setVerticalGroup(
                layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                .addGroup(layout.createSequentialGroup()
                    .addGap(18, 18, 18)
                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addGroup(layout.createSequentialGroup()
                            .addComponent(jLabel5)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                            .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 556, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addComponent(jTabbedPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 546, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addContainerGap(35, Short.MAX_VALUE))
            );

            pack();
        }// </editor-fold>//GEN-END:initComponents

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        //load an INPUT FILE
        final JFileChooser fc = new JFileChooser(FilePathString);
        if (inputFileFullPath != null && new File(inputFileFullPath).isFile()) {
            fc.setSelectedFile(new File(inputFileFullPath));
        }
        fc.setDialogTitle("Open mesh");
        int returnVal = fc.showOpenDialog(MultiSimulations.this);

        if (returnVal == JFileChooser.APPROVE_OPTION) {//start IF
            File file = fc.getSelectedFile();
            
            filename = file.getName();
            //iTough2Viewer.dataobj.set_DataFileName(fileName);
            FilePath = file.getAbsolutePath().replace(filename,"");
            INPUT_array_file=read_file(file);
            inputFileFullPath=file.getAbsolutePath();
            saveSettings();
            check_SEED_keyword();//adds the SEED domain if missing (before the mesh positions are searched)
            String all_file="";
            if(jCheckBox1.isSelected())
            {
                for(int i=0;i<INPUT_array_file.size();i++)
                {
                    String line=(String)INPUT_array_file.get(i);
                    all_file+=line+"\n";
                }
                jTextPane1.setText(all_file);
            }
            find_MESH_intervals();
        }
        
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        saveSettings();
        int[] i1=jList1.getSelectedIndices();
        int[] i2=jList2.getSelectedIndices();
        if(i1.length<=0&&i2.length<=0){
            String error = "Please select at leat one variable";
            JOptionPane.showMessageDialog(null, error);
            return;
        }
        SimulationPaths=new ArrayList();
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy_MM_dd_HH_mm_ss_SSS");
        Date data = new Date();
        String job_folder_name = formatter.format(data);
        String absolute_job=FilePath+job_folder_name;
        File theDir = new File(absolute_job);
        if (!theDir.exists()){
            theDir.mkdirs();
        }
        else
        {
            String error = "Folder: "+theDir.getAbsolutePath()+" already exist. Please change name.";
            JOptionPane.showMessageDialog(null, error);
            return;
        }
        if(i2.length==0)
        {
           //INCON->no modifications
            for(int i_pmx=0;i_pmx<i1.length;i_pmx++)
            {
                String folderName=java.io.File.separator + "Simulation_"+Integer.toString(i_pmx);
                String currentFolder=absolute_job+folderName;
                SimulationPaths.add(currentFolder);
                File theDirJob = new File(currentFolder);
                theDirJob.mkdirs();
                ArrayList myMesh=ModifyMESH(i1[i_pmx],0);
                myMesh=prepare_output(myMesh);
                write_new_input_file(currentFolder+java.io.File.separator+filename,myMesh);
            }
        }
        else if(i2.length==i1.length&&!jCheckBox2.isSelected())
        {
           //per and por, one to one
            for(int i_pmx=0;i_pmx<i1.length;i_pmx++)
            {
               String folderName=java.io.File.separator + "Simulation_"+Integer.toString(i_pmx);
               String currentFolder=absolute_job+folderName;
               SimulationPaths.add(currentFolder);
               File theDirJob = new File(currentFolder);
               theDirJob.mkdirs();
               ArrayList myMesh=ModifyMESH(i1[i_pmx],0);
               ArrayList new_input_file=prepare_output(myMesh);
               find_INCON_intervals(new_input_file);
               new_input_file=ModifyINCON(new_input_file,i2[i_pmx]);
               write_new_input_file(currentFolder+java.io.File.separator+filename,new_input_file);
            }
        }
        else if(i1.length==0)
        {
            for(int i_por=0;i_por<i2.length;i_por++)
            {
                String folderName=java.io.File.separator + "Simulation_"+Integer.toString(i_por);
                String currentFolder=absolute_job+folderName;
                SimulationPaths.add(currentFolder);
                File theDirJob = new File(currentFolder);
                theDirJob.mkdirs();
                ArrayList myMesh=ModifyMESH(-1,0);
                ArrayList new_input_file=prepare_output(myMesh);
                find_INCON_intervals(new_input_file);
                new_input_file=ModifyINCON(new_input_file,i2[i_por]);
                write_new_input_file(currentFolder+java.io.File.separator+filename,new_input_file);
            }
       }
       else if((i1.length==1&&i2.length>1)||(i1.length>1&&i2.length==1))
       {
            int j=0;
            for(int i_per=0;i_per<i1.length;i_per++)
            {
                for(int i_por=0;i_por<i2.length;i_por++)
                {
                    String folderName=java.io.File.separator + "Simulation_"+Integer.toString(j);
                    String currentFolder=absolute_job+folderName;
                    SimulationPaths.add(currentFolder);
                    File theDirJob = new File(currentFolder);
                    theDirJob.mkdirs();
                    ArrayList myMesh=ModifyMESH(i1[i_per],0);
                    ArrayList new_input_file=prepare_output(myMesh);
                    find_INCON_intervals(new_input_file);
                    new_input_file=ModifyINCON(new_input_file,i2[i_por]);
                    write_new_input_file(currentFolder+java.io.File.separator+filename,new_input_file);
                    j++;
                }
            }
       }
       else if((i1.length>1&&i2.length>1)&&jCheckBox2.isSelected())
       {
            int j=0;
            for(int i_per=0;i_per<i1.length;i_per++)
            {
                for(int i_por=0;i_por<i2.length;i_por++)
                {
                    String folderName=java.io.File.separator + "Simulation_"+Integer.toString(j);
                    String currentFolder=absolute_job+folderName;
                    SimulationPaths.add(currentFolder);
                    File theDirJob = new File(currentFolder);
                    theDirJob.mkdirs();
                    ArrayList myMesh=ModifyMESH(i1[i_per],0);
                    ArrayList new_input_file=prepare_output(myMesh);
                    find_INCON_intervals(new_input_file);
                    new_input_file=ModifyINCON(new_input_file,i2[i_por]);
                    write_new_input_file(currentFolder+java.io.File.separator+filename,new_input_file);
                    j++;
                }
            }
        }

        
        model_list3=new DefaultListModel();
        String[] SimulationPaths_str=new String[SimulationPaths.size()];
        for(int i=0;i<SimulationPaths.size();i++){
            SimulationPaths_str[i]=(String)SimulationPaths.get(i);
            model_list3.add(i, SimulationPaths_str[i]);
        }
         jList3.setModel(model_list3);  
         absolute_job=FilePath+job_folder_name+java.io.File.separator + "FolderList.dat";
         String absolute_notes_path=FilePath+job_folder_name+java.io.File.separator + "notes.txt";
         write_new_input_file(absolute_job,SimulationPaths);
         append_notes(absolute_notes_path,jTextArea1.getText());
        
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
       String thePath=(String)SimulationPaths.get(0)+java.io.File.separator;
        try {
            Tough2ViewerPRJ.OsUtil.openInTextEditor(new File(thePath+filename));
        } catch (Exception ex) {
            Tough2ViewerPRJ.ErrorReporter.report(ex);
        }
    }//GEN-LAST:event_jButton5ActionPerformed
    private void serial_implementation()
    {
        String exe_file=jTextField2.getText();
        String path_bin=jTextField1.getText();
        String command=exe_file+"<"+filename+">"+filename+".out";
        String executable=Tough2ViewerPRJ.OsUtil.scriptName("T2V_RUN");
        try {
            Tough2ViewerPRJ.OsUtil.writeScript(new File(path_bin, executable), command);
        } catch (IOException e) {
            String error = "Generating the T2V_RUN script file -> Unable to write file";
            Tough2Viewer.toLogFile(error);
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
        try{
            for(int i=0;i<SimulationPaths.size();i++)
            {
                String workingpath=(String)SimulationPaths.get(i);
                runsimulation(workingpath,executable,null);
            }
        } catch (Exception ex)
        {
            Tough2ViewerPRJ.ErrorReporter.report(ex);
        }
    }
    private void parallel_implementation()
    {
        
String exe_file = jTextField2.getText();
    String path_bin = jTextField1.getText();
    String command = exe_file + "<" + filename + ">" + filename + ".out";
    String executable = Tough2ViewerPRJ.OsUtil.scriptName("T2V_RUN");

    // --- Batch creation ---
    try {
        Tough2ViewerPRJ.OsUtil.writeScript(new File(path_bin, executable), command);
    } catch (IOException e) {
        String error = "Generating the T2V_RUN script file -> Unable to write file";
        Tough2Viewer.toLogFile(error);
        JOptionPane.showMessageDialog(null, error);
        JOptionPane.showMessageDialog(null, e.getMessage());
        return;
    }

    // --- MULTITHREADING ---
    int cpuCount = Runtime.getRuntime().availableProcessors();
    ExecutorService executor = Executors.newFixedThreadPool(cpuCount);

    for(int i=0;i<SimulationPaths.size();i++)
    {
        String workingpath=(String)SimulationPaths.get(i);
        executor.submit(() -> {
            try {
                runsimulation(workingpath, executable, null);
            } catch (Exception ex) {
                Tough2ViewerPRJ.ErrorReporter.report(ex);
            }
        });
    }

    executor.shutdown();
    try {
        executor.awaitTermination(Long.MAX_VALUE, TimeUnit.NANOSECONDS);
    } catch (InterruptedException e) {
        e.printStackTrace();
    }

    JOptionPane.showMessageDialog(null, "Simulations completed!");

    }
    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        saveSettings();
        if(jCheckBox3.isSelected()){
           parallel_implementation(); 
        }else{serial_implementation();}
        
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
       final JFileChooser fc = new JFileChooser(FilePathString);
        fc.setDialogTitle("Open mesh");
        int returnVal = fc.showOpenDialog(MultiSimulations.this);

        if (returnVal == JFileChooser.APPROVE_OPTION) {//start IF
            File file = fc.getSelectedFile();
            
            filename_paths = file.getName();
            //iTough2Viewer.dataobj.set_DataFileName(fileName);
            FilePath = file.getAbsolutePath().replace(filename_paths,"");
            SimulationPaths=read_file(file);
            
        }
        model_list3=new DefaultListModel();
        String[] SimulationPaths_str=new String[SimulationPaths.size()];
        for(int i=0;i<SimulationPaths.size();i++){
            SimulationPaths_str[i]=(String)SimulationPaths.get(i);
            model_list3.add(i, SimulationPaths_str[i]);
        }
        jList3.setModel(model_list3); 
    }//GEN-LAST:event_jButton4ActionPerformed
    private void runsimulation(String WorkingPath,String executable,String parameters)throws IOException, InterruptedException {
        ProcessBuilder processBuilder = Tough2ViewerPRJ.OsUtil.scriptProcess(new File(jTextField1.getText(), executable));
        File myPath=new File(WorkingPath);
        processBuilder.directory(myPath);
        Process process = processBuilder.start();
        int exitCode = process.waitFor();      
    }

    private void write_new_input_file(String currentFolder,ArrayList myMesh)
    {
        String outputfile=currentFolder;
        try {
            FileOutputStream fos = new FileOutputStream(outputfile, false);
            PrintStream ps;
            ps = new PrintStream(fos);
            for(int i=0;i<myMesh.size();i++)
            {
                String out=(String)myMesh.get(i);
                ps.println(out);
            }
            ps.close();
            fos.close();
            
        } catch (IOException e) {
            String error = "Generating Files-> Unable to write file";
            Tough2Viewer.toLogFile(error);
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.getMessage());
        }
    }
    
    
private void append_notes(String currentFolder, String out) {
    // Builds the full path of the file
    
    File file = new File(currentFolder);

    // Uses FileWriter in append mode (true)
    try (FileWriter fw = new FileWriter(file, true);
         BufferedWriter bw = new BufferedWriter(fw);
         PrintWriter pw = new PrintWriter(bw)) {

        pw.println(out); // writes the string and goes to a new line

    } catch (IOException e) {
        Tough2ViewerPRJ.ErrorReporter.report(e);
    }
}

    private ArrayList prepare_output(ArrayList myMesh)
    {
        ArrayList output_file_array=new ArrayList();
        for(int i=0;i<StartMesh;i++)
        {
            String out=(String)INPUT_array_file.get(i);
            output_file_array.add(out);
        }
        for(int i=0;i<myMesh.size();i++)
        {
            String out=(String)myMesh.get(i);
            output_file_array.add(out);
        }
        for(int i=EndMesh;i<INPUT_array_file.size();i++)
        {
           String out=(String)INPUT_array_file.get(i);
           output_file_array.add(out);
        }

            
        
        return output_file_array;
    }
    private void find_MESH_intervals()
    {
        for (int i=0;i<INPUT_array_file.size();i++)
        {
            String line=(String)INPUT_array_file.get(i);
            if(line.startsWith("ELEME"))
            {
                StartMesh=i;
                for(int j=i+1;j<INPUT_array_file.size();j++)
                {
                    
                    String line2=(String)INPUT_array_file.get(j);
                    if(line2.startsWith("CONNE"))
                    {
                        for(int k=j+1;k<INPUT_array_file.size();k++)
                        {
                            String line3=(String)INPUT_array_file.get(k);
                            if(line3.startsWith("     ")||line3.length()<5)
                            {
                                EndMesh=k;
                                break;
                            }
                        }
                        break;
                    }
                }
                break;
            }
        }
    }
    /**
     * The domain "SEED " in the ROCKS block makes TOUGH2 apply the block-by-block permeability
     * modifiers written in the ELEME block. Without it no modification is made, so the Multi
     * simulation would run the base case in every folder. If it is missing, it is added as the
     * last domain of the ROCKS block and the user is warned.
     */
    private void check_SEED_keyword()
    {
        int i_rocks=-1;
        for (int i=0;i<INPUT_array_file.size();i++)
        {
            String line=(String)INPUT_array_file.get(i);
            if(line.startsWith("SEED"))
            {
                return;
            }
            if(i_rocks<0&&line.startsWith("ROCKS"))
            {
                i_rocks=i;
            }
        }
        String message;
        if(i_rocks>=0)
        {
            int insert_at=-1;
            int i=i_rocks+1;
            while(i<INPUT_array_file.size())
            {
                String line=(String)INPUT_array_file.get(i);
                if(line.trim().isEmpty())
                {
                    insert_at=i;//blank record: end of the ROCKS block
                    break;
                }
                int nad=0;
                if(line.length()>=10)
                {
                    try
                    {
                        nad=Integer.parseInt(line.substring(5,10).trim());
                    }catch(NumberFormatException ex)
                    {
                        nad=0;
                    }
                }
                i=i+1+Math.max(nad,0);
            }
            if(insert_at>=0)
            {
                INPUT_array_file.add(insert_at,"SEED ");
                message="The keyword SEED was not found in the input file.\n"
                        + "The domain \"SEED \" has been added at the end of the ROCKS block (line "+(insert_at+1)+"),\n"
                        + "so that TOUGH2 applies the permeability modifiers of each block.";
                Tough2Viewer.toLogFile("MultiSimulations: domain SEED added to the input file at line "+(insert_at+1));
            }else
            {
                message="The keyword SEED was not found in the input file and the end of the ROCKS block\n"
                        + "could not be located. Please add the line \"SEED \" at the end of the ROCKS block.";
            }
        }else
        {
            message="The keyword SEED was not found in the input file and there is no ROCKS block.\n"
                    + "Please add the line \"SEED \" at the end of the ROCKS block.";
        }
        JOptionPane.showMessageDialog(this,message,"Warning",JOptionPane.WARNING_MESSAGE);
    }
    private void find_INCON_intervals(ArrayList mod_inpout)
    {
        for (int i=0;i<mod_inpout.size();i++)
        {
            String line=(String)mod_inpout.get(i);
            if(line.startsWith("INCON"))
            {
                StartINCON=i;
                for(int j=i+1;j<mod_inpout.size();j++)
                {
                    String line2=(String)mod_inpout.get(j);
                    if(line2.length()<5||line2.equals("     "))
                    {
                        EndINCON=j;
                        break;
                    }
                }
                break;
            }
        }
    }
    
    
    private ArrayList ModifyMESH(int i_pmx,int format_type_xyz)
    {
        if(i_pmx<0)
        {
            //no MESH PMX modifications...
        }
        ArrayList theMesh=new ArrayList();    
        
           
                
                String lineaOUT;
                lineaOUT = "ELEME - MESH generated with Tough2Viewer - recursive";
                theMesh.add(lineaOUT);
                String str_format_type="%10.4e";
                String str_format_type_neg="%10.3e";
                String str_format_type_coord="%10.3e";
                String str_format_type_coord_numerical="%10.4f";
                String empty_spaces="          ";
                if(Tough2Viewer.dataobj.tmgas_mesh_type==1)
                {
                    str_format_type="%20.14e";
                    str_format_type_coord="%20.13e";
                    str_format_type_coord_numerical="%20.13f";
                    empty_spaces="                    ";
                }
               
                
                for (int k = 0; k < Tough2Viewer.dataobj.get_nxyz(); k++) {

                    lineaOUT = Tough2Viewer.dataobj.get_BlockName(k);
                    //now we search if this eleme has conne with the other eleme out of this selection
                    int rocktype_num = Tough2Viewer.dataobj.get_RockType(k);
                    String rocktype = Tough2Viewer.dataobj.get_RockType_name(rocktype_num);
                    if(rocktype.length()<5)
                    {
                        for(int ii=0;ii<6-rocktype.length();ii++)
                        {
                            rocktype=" "+rocktype;
                        }
                    }
                    lineaOUT = lineaOUT + "          " + rocktype;
                    double vol = Tough2Viewer.dataobj.get_BlockVolume(k);
                    String strvol1= MeshNumberFormat.fmt(str_format_type, vol);
                    if(vol<0.0)strvol1= MeshNumberFormat.fmt(str_format_type_neg, vol);
                    
                    strvol1 = strvol1.replace(",", ".");
                    lineaOUT = lineaOUT + strvol1;
                    //String Surface = "                    ";
                    
                    String AHTX_str=MeshNumberFormat.fmt(str_format_type, Tough2Viewer.dataobj.AHTX[k]).replace(",", ".");
                    double value;
                    if(i_pmx<0)
                    {
                       value= Tough2Viewer.dataobj.PermModifiers[k];
                    }else
                    {
                        value=Tough2Viewer.dataobj.get_dataArray(k, 0,i_pmx);
                    }
                    
                    String PMX_str=MeshNumberFormat.fmt(str_format_type, value).replace(",", ".");
                    
                    lineaOUT += AHTX_str+PMX_str;
                    
                    
                    
                    String CoordX = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                    String CoordY = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                    String CoordZ = MeshNumberFormat.fmt(str_format_type_coord, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                    
                    
                    if(format_type_xyz==1)
                    {
                        CoordX = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Xo(k)).replace(",", ".");
                        CoordY = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Yo(k)).replace(",", ".");
                        CoordZ = MeshNumberFormat.fmt(str_format_type_coord_numerical, Tough2Viewer.dataobj.get_Zo(k)).replace(",", ".");
                    }
                    lineaOUT += CoordX + CoordY + CoordZ;
                    theMesh.add(lineaOUT);
                    
                }
                theMesh.add("");
                theMesh.add("CONNE");
                for (int i_c = 0; i_c < Tough2Viewer.dataobj.conneArrayList.size(); i_c++) {
                    String conne_str = (String) Tough2Viewer.dataobj.conneArrayList.get(i_c);
                    theMesh.add(conne_str);
                }
                theMesh.add("");
                return theMesh;
            
    }
     private ArrayList ModifyINCON(ArrayList in_input,int i_por)
    {
        
        ArrayList theMesh=new ArrayList();    
        for(int i=0;i<StartINCON+1;i++)
        {
            String line=(String)in_input.get(i);
            theMesh.add(line);
        }
        int j=0;
        for(int i=StartINCON+1;i<EndINCON;i=i+2)
        {
            String line=(String)in_input.get(i);
            String line2=line.substring(0,5);
            double var = Tough2Viewer.dataobj.get_dataArray(j, 0, i_por);
            String formatvar1="      %19e";
            String var1;
            if(formatvar1.contains("d"))
            {
                var1=String.format(formatvar1, (int)var);
            }else
            {
                var1=String.format(formatvar1, var);
            }
            String var_string = var1.replaceAll(",", ".");

            String line3=line2+var_string;
            theMesh.add(line3);
            theMesh.add((String)in_input.get(i+1));
            j++;
            if(j==Tough2Viewer.dataobj.get_nxyz()){
                int ddebug=0;
            }
        }
        for(int i=EndINCON;i<in_input.size();i++)
        {
            String line=(String)in_input.get(i);
            theMesh.add(line);
        }
        
        return theMesh;
            
    }
    /**
     * @param args the command line arguments
     */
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
            java.util.logging.Logger.getLogger(MultiSimulations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MultiSimulations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MultiSimulations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MultiSimulations.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new MultiSimulations().setVisible(true);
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
    private javax.swing.JCheckBox jCheckBox2;
    private javax.swing.JCheckBox jCheckBox3;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JList<String> jList1;
    private javax.swing.JList<String> jList2;
    private javax.swing.JList<String> jList3;
    private javax.swing.JList<String> jList4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JTextArea jTextArea1;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextPane jTextPane1;
    // End of variables declaration//GEN-END:variables
}
