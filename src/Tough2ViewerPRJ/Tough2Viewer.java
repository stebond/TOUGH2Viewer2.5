/*
 * Tough2Viewer.java
 */
package Tough2ViewerPRJ;

import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import javax.swing.JOptionPane;

/**
 * The main class of the application.
 */
public class Tough2Viewer extends javax.swing.JFrame {

    public static GlobalVariables dataobj;
    public static TOUGH2ViewerGUI tough2viewerGUI;

    /**
     * A convenient static getter for the application instance.
     *
     * @return the instance of Tough2Viewer
     */
    public static void toLogFile(String outputString) {
        String strFilePath = AppFiles.path("LogFile.txt");
        try {
            // Open an output stream
            FileOutputStream fos = new FileOutputStream(strFilePath, true);
            PrintStream ps;
            // Print a line of text
            ps = new PrintStream(fos);
            ps.println(outputString);
            fos.close();
        } // Catches any error conditions
        catch (IOException e) {
            String output = "Unable to write file";
            
        }
        System.out.println(outputString);
    }

    /**
     * Main method launching the application.
     */
    public static void main(String[] args) {
        ErrorReporter.install();
        FormIcons.install();//icon of every form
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

        SplashScreen ss = new SplashScreen();
        ss.showSplashAndExit();
        try {
            dataobj = new GlobalVariables();
        } catch (Exception e) {
            String error = "Java3D not Found";
            JOptionPane.showMessageDialog(null, error);
            JOptionPane.showMessageDialog(null, e.toString());
            System.exit(-1);
        } 
        Tough2Viewer.dataobj.read_tough2viewer_buildnumber();
        tough2viewerGUI = new TOUGH2ViewerGUI();
        String mytitle=tough2viewerGUI.getTitle();
        if (!Tough2Viewer.dataobj.T2V_version_tag.isEmpty()) {
            // Release build: show the published version, e.g. "TOUGH2Viewer 2.5.2 (build 186)"
            tough2viewerGUI.setTitle("TOUGH2Viewer " + Tough2Viewer.dataobj.T2V_version_tag + " (build " + Tough2Viewer.dataobj.T2V_version_build + ")_build date:" + Tough2Viewer.dataobj.creationdate);
        } else {
            tough2viewerGUI.setTitle(mytitle+"."+Integer.toString(Tough2Viewer.dataobj.T2V_version_build)+"_build date:"+Tough2Viewer.dataobj.creationdate);
        }
               
        tough2viewerGUI.setVisible(true);
        UpdateChecker.checkInBackground(tough2viewerGUI);

    }
}
