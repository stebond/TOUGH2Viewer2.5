package Tough2ViewerPRJ;

import java.awt.Component;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

/**
 * Gets the lines of the ELEME and CONNE blocks of a TOUGH4 input file.
 * <p>
 * The input file is always remembered (so that it can be viewed and edited with the EditT4 menu),
 * even if it does not contain the mesh. In that case the other files of the same folder are searched
 * for a valid mesh and the user is asked which one to use.
 */
public final class T4MeshLoader {

    private T4MeshLoader() {
    }

    /** Quick check: the file has a line that starts with ELEME followed by a line that starts with CONNE. */
    static boolean hasMesh(File f) {
        if (!f.isFile() || f.length() == 0 || f.length() > 2000000000L) {
            return false;
        }
        String n = f.getName().toLowerCase();
        for (String bad : new String[]{".zip", ".exe", ".png", ".jpg", ".docx", ".xlsx", ".pdf", ".vtu", ".gz", ".7z", ".jar", ".class", ".dll"}) {
            if (n.endsWith(bad)) {
                return false;
            }
        }
        BufferedReader r = null;
        try {
            r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "ISO-8859-1"));
            boolean eleme = false;
            String line;
            while ((line = r.readLine()) != null) {
                String u = line.length() >= 5 ? line.substring(0, 5).toUpperCase() : "";
                if (!eleme && u.equals("ELEME")) {
                    eleme = true;
                } else if (eleme && u.equals("CONNE")) {
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        } finally {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception e) {
                }
            }
        }
        return false;
    }

    /** Files of the folder of the input file that contain a mesh (ELEME and CONNE). */
    static List<File> findCandidates(File input) {
        List<File> out = new ArrayList<File>();
        File dir = input.getParentFile();
        File[] all = dir == null ? null : dir.listFiles();
        if (all == null) {
            return out;
        }
        Arrays.sort(all);
        for (File f : all) {
            if (!f.equals(input) && hasMesh(f)) {
                out.add(f);
            }
        }
        return out;
    }

    /** Asks the user which file to use as mesh. Returns null if the user cancels. */
    static File askMeshFile(Component parent, File input) {
        List<File> cand = findCandidates(input);
        final String other = "Another file...";
        if (!cand.isEmpty()) {
            String[] names = new String[cand.size() + 1];
            for (int i = 0; i < cand.size(); i++) {
                names[i] = cand.get(i).getName();
            }
            names[cand.size()] = other;
            Object sel = JOptionPane.showInputDialog(parent,
                    "The file " + input.getName() + " does not contain the ELEME and CONNE blocks.\n"
                    + "These files in the same folder contain a mesh. Which one should be used to build the grid?",
                    "Mesh file", JOptionPane.QUESTION_MESSAGE, null, names, names[0]);
            if (sel == null) {
                return null;
            }
            if (!sel.equals(other)) {
                return cand.get(Arrays.asList(names).indexOf(sel));
            }
        } else {
            JOptionPane.showMessageDialog(parent, "The file " + input.getName() + " does not contain the ELEME and CONNE blocks,\n"
                    + "and no file with a mesh was found in the same folder.\nSelect the file that contains the mesh.",
                    "Mesh file", JOptionPane.INFORMATION_MESSAGE);
        }
        JFileChooser fc = new JFileChooser(input.getParentFile());
        fc.setDialogTitle("Select the file that contains the mesh (ELEME and CONNE)");
        if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        return fc.getSelectedFile();
    }

    /**
     * Returns the lines of the ELEME and CONNE blocks (from ELEME to the end of CONNE), or null if they
     * cannot be obtained; in that case the user has already been informed.
     */
    public static ArrayList load(Component parent, File input) {
        ArrayList lines = Tough2Viewer.dataobj.ReadFile2ArrayList(input);
        if (lines == null || lines.isEmpty()) {
            JOptionPane.showMessageDialog(parent, "The file cannot be read or is empty:\n" + input.getAbsolutePath(), "Input file error", JOptionPane.ERROR_MESSAGE);
            return null;
        }
        //the input file is remembered: it can be viewed and edited with the EditT4 menu even without a mesh
        Tough2Viewer.dataobj.setT4InputFile(input);
        int[] s = new int[1];
        int[] e = new int[1];
        Tough2Viewer.dataobj.find_MESH_intervals(lines, s, e);
        File used = input;
        if (s[0] < 0 || e[0] < 0) {
            File m = askMeshFile(parent, input);
            if (m == null) {
                return null;
            }
            used = m;
            lines = Tough2Viewer.dataobj.ReadFile2ArrayList(m);
            if (lines == null || lines.isEmpty()) {
                JOptionPane.showMessageDialog(parent, "The file cannot be read or is empty:\n" + m.getAbsolutePath(), "Input file error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            Tough2Viewer.dataobj.find_MESH_intervals(lines, s, e);
            if (s[0] < 0) {
                JOptionPane.showMessageDialog(parent, "The ELEME keyword was not found in the file:\n" + m.getName() + "\nThe grid cannot be read.", "Input file error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
            if (e[0] < 0) {
                JOptionPane.showMessageDialog(parent, "The ELEME block (line " + (s[0] + 1) + " of " + m.getName() + ") was found, but the CONNE keyword was not found after it.\nThe grid cannot be read.", "Input file error", JOptionPane.ERROR_MESSAGE);
                return null;
            }
        }
        ArrayList mesh = new ArrayList();
        for (int i = s[0]; i < e[0]; i++) {
            mesh.add(lines.get(i));
        }
        //the mesh is remembered: EditT4 can insert it in an input file that has no ELEME/CONNE
        Tough2Viewer.dataobj.t4MeshLines = new ArrayList(mesh);
        Tough2Viewer.dataobj.t4MeshSource = used.getName();
        return mesh;
    }
}
