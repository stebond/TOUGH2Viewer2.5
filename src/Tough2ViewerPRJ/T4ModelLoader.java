package Tough2ViewerPRJ;

import java.awt.Component;
import java.io.File;
import java.util.ArrayList;
import javax.swing.JOptionPane;

/**
 * Loads in memory a model made with "Model > New T4 Model" or "Model > New grid":
 * the new TOUGH4 input file becomes the current input file (the one edited by "Edit T4"),
 * and a mesh file (ELEME and CONNE) becomes the grid of the current model, that can be shown
 * with the 3D views.
 */
public final class T4ModelLoader {

    private T4ModelLoader() {
    }

    /** The TOUGH4 input file just created becomes the current input file (Edit T4 works on it). */
    public static void setCurrentInput(File input) {
        if (Tough2Viewer.dataobj == null) {
            return;
        }
        Tough2Viewer.dataobj.setT4InputFile(input);
        Tough2Viewer.dataobj.set_DataFileName(input.getName());
        if (Tough2Viewer.tough2viewerGUI != null) {
            Tough2Viewer.tough2viewerGUI.jLabel22.setText(input.getName());
        }
    }

    /**
     * Loads the grid of a mesh file (ELEME and CONNE) as the grid of the current model, without changing the
     * current TOUGH4 input file. Returns false if the grid has not been loaded.
     */
    public static boolean loadMesh(Component parent, File meshFile, boolean show3D) {
        if (Tough2Viewer.dataobj == null) {
            return false;
        }
        if (Tough2Viewer.dataobj.get_dataLoaded() && JOptionPane.showConfirmDialog(parent,
                "A model is already loaded: the new grid will replace its grid and its data.\nContinue?",
                "Load the grid", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return false;
        }
        File currentInput = Tough2Viewer.dataobj.t4InputFile;
        ArrayList mesh = T4MeshLoader.load(parent, meshFile);//also remembers the mesh for the TOUGH4 editor
        if (currentInput != null) {
            Tough2Viewer.dataobj.setT4InputFile(currentInput);//the grid does not replace the input file that is being edited
        }
        if (mesh == null) {
            return false;
        }
        if (!Tough2Viewer.dataobj.read_MESH_file_T4(mesh, 0, 0)) {
            return false;
        }
        createModelFromMesh(meshFile);
        if (show3D && Tough2Viewer.tough2viewerGUI != null && Tough2Viewer.tough2viewerGUI.jMenuItem3DBlocModel.isEnabled()) {
            Tough2Viewer.tough2viewerGUI.jMenuItem3DBlocModel.doClick();
        }
        return true;
    }

    /** Model with only the grid: one time step, the volume and the number of connections of every element. */
    private static void createModelFromMesh(File meshFile) {
        GlobalVariables d = Tough2Viewer.dataobj;
        d.set_DataFileName(currentName(meshFile));
        int nxyz = d.get_nxyz();
        int timesteptotal = 1;
        d.set_number_of_variables(2);
        String[] names = {"volume", "connections"};
        d.set_VariableNames(names);
        d.set_variables_UM(names);
        d.dataArrayCreate(nxyz, timesteptotal);
        for (int i = 0; i < nxyz; i++) {
            d.set_dataArray(i, 0, 0, (float) d.get_BlockVolume(i));
            d.set_dataArray(i, 0, 1, d.Block_n_conne[i]);
        }
        d.set_dataLoaded(true);
        d.set_voronoi(true);
        d.ID_grid_type = 0;
        File dir = meshFile.getAbsoluteFile().getParentFile();
        if (dir != null) {
            d.set_WorkingPath(dir.getAbsolutePath() + File.separator);
        }
        if (Tough2Viewer.tough2viewerGUI != null) {
            Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
        }
        d.set_INIT_ROI();
    }

    private static String currentName(File meshFile) {
        return meshFile.getName();
    }
}
