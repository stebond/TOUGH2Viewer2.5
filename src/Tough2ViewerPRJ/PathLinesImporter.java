package Tough2ViewerPRJ;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Import of pathlines (VTP files written by TOUGH2Path) in the model: the lines are kept in the global data and drawn in the 3D views.
 * The colour is, for now, one colour per file; the data of the lines (velocity, time, path length...) are already read and can be used
 * to colour the lines (GlobalVariables.pathColorKey).
 */
public final class PathLinesImporter {

    private static final String KIND = "PATHLINES";

    private PathLinesImporter() {
    }

    /** Asks for one or more VTP files, reads them and shows the lines in the open 3D views. */
    public static void importFiles(Component parent) {
        GlobalVariables d = Tough2Viewer.dataobj;
        if (d == null || !d.get_dataLoaded()) {
            JOptionPane.showMessageDialog(parent, "Load the model (or its grid) first: the pathlines are placed in the coordinates of the model.",
                    "Import pathlines", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JFileChooser fc = LastFolders.chooser(KIND, d.get_WorkingPath());
        fc.setDialogTitle("Import pathlines (VTP files of TOUGH2Path)");
        fc.setMultiSelectionEnabled(true);
        fc.setFileFilter(new FileNameExtensionFilter("VTK PolyData (*.vtp)", "vtp"));
        if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File[] files = fc.getSelectedFiles();
        if (files == null || files.length == 0) {
            return;
        }
        LastFolders.remember(KIND, files[0]);
        load(parent, files);
    }

    /** Reads the VTP files and shows their lines in the open 3D views (the model must be loaded). */
    public static void load(Component parent, File[] files) {
        GlobalVariables d = Tough2Viewer.dataobj;
        java.util.Arrays.sort(files);
        parent.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        List<PathLineData> loaded = new ArrayList<PathLineData>();
        StringBuilder failed = new StringBuilder();
        try {
            for (File f : files) {
                try {
                    PathLineData pd = PathLineData.read(f);
                    if (pd.nDrawableLines() == 0) {//e.g. every seed point is on a closed boundary: nothing to draw, nothing added to the scene
                        Tough2Viewer.toLogFile("Pathlines " + f.getName() + ": no line with at least 2 points");
                        failed.append("  ").append(f.getName()).append(": no valid pathline (every path stays in its seed point: closed boundary, immobile phase or no flow). ")
                                .append("Move the seed points or choose another phase.\n");
                    } else {
                        loaded.add(pd);
                    }
                } catch (IOException | RuntimeException ex) {
                    Tough2Viewer.toLogFile("Pathlines " + f.getName() + ": " + ex);
                    failed.append("  ").append(f.getName()).append(": ").append(ex.getMessage()).append("\n");
                }
            }
        } finally {
            parent.setCursor(java.awt.Cursor.getDefaultCursor());
        }
        if (!loaded.isEmpty()) {
            d.pathLines.addAll(loaded);
            refresh3D();
            StringBuilder msg = new StringBuilder();
            double[] box = {d.get_xmin(), d.get_xmax(), d.get_ymin(), d.get_ymax(), d.get_zmin(), d.get_zmax()};
            for (PathLineData p : loaded) {
                msg.append(p.name).append(": ").append(p.nDrawableLines()).append(" lines")
                        .append(p.nDrawableLines() < p.nLines() ? " (" + (p.nLines() - p.nDrawableLines()) + " more with one point not drawn)" : "").append(", ").append(p.nPoints).append(" points; data: ");
                msg.append(String.join(", ", p.colorNames())).append("\n");
                double[] b = p.bounds();
                boolean outside = b[1] < box[0] || b[0] > box[1] || b[3] < box[2] || b[2] > box[3] || b[5] < box[4] || b[4] > box[5];
                if (outside) {
                    msg.append("  Warning: the lines are outside the extent of the model (different coordinates?).\n");
                }
            }
            Tough2Viewer.toLogFile("Pathlines imported:\n" + msg);
            if (failed.length() == 0 && msg.indexOf("Warning") < 0) {
                return;
            }
            JOptionPane.showMessageDialog(parent, msg.toString() + (failed.length() > 0 ? "\nNot read:\n" + failed : ""), "Import pathlines",
                    failed.length() > 0 ? JOptionPane.WARNING_MESSAGE : JOptionPane.INFORMATION_MESSAGE);
        } else if (failed.length() > 0) {
            JOptionPane.showMessageDialog(parent, "The pathlines cannot be read:\n" + failed, "Import pathlines", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** Draws the scene of the open 3D views again. */
    static void refresh3D() {
        if (Tough2Viewer.tough2viewerGUI == null) {
            return;
        }
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D.update_model_scene();
        }
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta != null) {
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta.update_model_scene();
        }
        IsoSurfaceViewer iso = Tough2Viewer.tough2viewerGUI.isoViewer;
        if (iso != null && iso.isDisplayable()) {
            iso.refreshPathLines();
        }
    }
}
