package Tough2ViewerPRJ;

import java.awt.Component;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.JOptionPane;

/**
 * Keeps the ELEME and CONNE blocks of the TOUGH4 input file in agreement with the grid of the model in memory.
 * <p>
 * Nothing here is done unless everything is in place: a model is loaded, its grid comes from a TOUGH4 mesh, the TOUGH4 input file
 * exists and it (or the open editor of it) holds exactly the grid that was loaded. In every other case (a TOUGH2 model, a mesh
 * file that is edited alone, no TOUGH4 file) the methods do nothing, and no error is ever thrown to the caller: problems go to the log.
 */
public final class T4GridSync {

    private static final String RULER = "----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8";
    /** Files whose backup copy was already made in this session by an automatic update (one is enough: it is the state before the changes). */
    private static final Set<String> BACKED_UP = new HashSet<String>();
    /** Files for which the user was already told that the TOUGH4 input does not hold the grid in memory. */
    private static final Set<String> WARNED = new HashSet<String>();

    private T4GridSync() {
    }

    private static void log(String s) {
        try {
            Tough2Viewer.toLogFile("T4GridSync: " + s);
        } catch (Throwable t) {
            //the log is not essential
        }
    }

    // ------------------------------------------------------------------ lines
    private static List<String> strings(List<?> l) {
        List<String> r = new ArrayList<String>();
        for (Object o : l) {
            r.add(String.valueOf(o));
        }
        return r;
    }

    private static boolean isRecord(String l) {
        return !l.trim().isEmpty() && !l.startsWith("//");
    }

    private static int countRecords(List<String> l) {
        int n = 0;
        for (String s : l) {
            if (isRecord(s)) {
                n++;
            }
        }
        return n;
    }

    /** Lines without trailing blanks and without the closing empty lines, to compare blocks. */
    static List<String> normalize(List<String> l) {
        List<String> r = new ArrayList<String>();
        for (String s : l) {
            int e = s.length();
            while (e > 0 && Character.isWhitespace(s.charAt(e - 1))) {
                e--;
            }
            r.add(s.substring(0, e));
        }
        while (!r.isEmpty() && r.get(r.size() - 1).isEmpty()) {
            r.remove(r.size() - 1);
        }
        return r;
    }

    private static int conneIndex(List<String> all) {
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).trim().toUpperCase().startsWith("CONNE")) {
                return i;
            }
        }
        return -1;
    }

    private static List<String> elemeData(List<String> all) {
        int c = conneIndex(all);
        int start = !all.isEmpty() && all.get(0).trim().toUpperCase().startsWith("ELEME") ? 1 : 0;
        return new ArrayList<String>(all.subList(start, c < 0 ? all.size() : c));
    }

    private static List<String> conneData(List<String> all) {
        int c = conneIndex(all);
        return c < 0 ? new ArrayList<String>() : new ArrayList<String>(all.subList(c + 1, all.size()));
    }

    private static List<String> closed(List<String> l) {
        List<String> r = new ArrayList<String>(l);
        while (!r.isEmpty() && r.get(r.size() - 1).trim().isEmpty()) {
            r.remove(r.size() - 1);
        }
        r.add("");
        return r;
    }

    // ------------------------------------------------------------------ checks
    /** Null if the grid in memory and the TOUGH4 input file can be kept in agreement; otherwise the reason why not. */
    private static String notApplicable(GlobalVariables d) {
        if (d == null) {
            return "no data";
        }
        if (!d.get_dataLoaded()) {
            return "no model loaded";
        }
        File f = d.t4InputFile;
        if (f == null) {
            return "no TOUGH4 input file loaded";
        }
        if (!f.isFile()) {
            return "the TOUGH4 input file does not exist: " + f;
        }
        if (d.t4MeshLines == null || d.t4MeshLines.size() < 3) {
            return "the grid of the model does not come from a TOUGH4 mesh";
        }
        int n = d.get_nxyz();
        if (n < 1 || d.AHTX == null || d.PermModifiers == null || d.conneArrayList == null) {
            return "the grid data of the model are incomplete";
        }
        List<String> snap = strings(d.t4MeshLines);
        if (conneIndex(snap) < 0) {
            return "the remembered mesh has no CONNE";
        }
        List<String> e = elemeData(snap);
        if (countRecords(e) != n) {
            return "the number of elements of the remembered mesh (" + countRecords(e) + ") is not the one of the model (" + n + ")";
        }
        for (String l : e) {
            if (isRecord(l) && l.indexOf(',') >= 0) {
                return "ELEME is in free format";
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ rebuilding the lines from the model
    private static double num(String line, int a, int b, double def) {
        String s = EditT4Frame.get(line, a, b);
        if (s.isEmpty()) {
            return def;
        }
        try {
            return Double.parseDouble(s.replace('D', 'E').replace('d', 'e'));
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private static boolean differs(double model, double file) {
        if (Double.isNaN(file) || Double.isNaN(model)) {
            return false;//a value that cannot be read is left as it is
        }
        return Math.abs(model - file) > 1e-5 * Math.max(Math.abs(model), Math.abs(file)) + 1e-12;
    }

    private static String setField(String line, int a, int b, String text, boolean right) {
        StringBuilder sb = new StringBuilder(line);
        while (sb.length() < b) {
            sb.append(' ');
        }
        if (text.length() > b - a) {
            text = text.substring(0, b - a);
        }
        StringBuilder f = new StringBuilder();
        int pad = b - a - text.length();
        if (right) {
            for (int i = 0; i < pad; i++) {
                f.append(' ');
            }
            f.append(text);
        } else {
            f.append(text);
            for (int i = 0; i < pad; i++) {
                f.append(' ');
            }
        }
        sb.replace(a, b, f.toString());
        return sb.toString();
    }

    private static String setNumber(String line, int a, int b, double v, boolean blankIf, double blankValue) {
        if (blankIf && v == blankValue) {
            return setField(line, a, b, "", true);
        }
        return setField(line, a, b, T4MeshGenerator.fmt(v), true);
    }

    /** One ELEME record, with only the fields that changed rewritten (the others keep the text and the precision of the file). */
    private static String updateRecord(GlobalVariables d, int i, String l) {
        String line = l;
        String rock = d.get_RockType_name(d.get_RockType(i));
        if (rock != null && !rock.trim().equals(EditT4Frame.get(line, 15, 20))) {
            line = setField(line, 15, 20, rock, false);
        }
        double ov = num(line, 20, 30, Double.NaN);
        if (differs(d.get_BlockVolume(i), ov)) {
            line = setNumber(line, 20, 30, d.get_BlockVolume(i), false, 0);
        }
        if (differs(d.AHTX[i], num(line, 30, 40, 0.0))) {
            line = setNumber(line, 30, 40, d.AHTX[i], true, 0.0);
        }
        if (differs(d.PermModifiers[i], num(line, 40, 50, 1.0))) {
            line = setNumber(line, 40, 50, d.PermModifiers[i], true, 1.0);
        }
        if (differs(d.get_Xo(i), num(line, 50, 60, 0.0))) {
            line = setNumber(line, 50, 60, d.get_Xo(i), false, 0);
        }
        if (differs(d.get_Yo(i), num(line, 60, 70, 0.0))) {
            line = setNumber(line, 60, 70, d.get_Yo(i), false, 0);
        }
        if (differs(d.get_Zo(i), num(line, 70, 80, 0.0))) {
            line = setNumber(line, 70, 80, d.get_Zo(i), false, 0);
        }
        return line;
    }

    private static List<String> rebuildEleme(GlobalVariables d, List<String> data) {
        List<String> out = new ArrayList<String>();
        int i = 0;
        for (String l : data) {
            if (!isRecord(l)) {
                out.add(l);
            } else {
                out.add(updateRecord(d, i, l));
                i++;
            }
        }
        return out;
    }

    private static List<String> rebuildConne(GlobalVariables d, List<String> data) {
        List<String> model = strings(d.conneArrayList);
        List<String> records = new ArrayList<String>();
        for (String s : data) {
            if (isRecord(s)) {
                records.add(s);
            }
        }
        if (normalize(records).equals(normalize(model))) {
            return data;
        }
        return closed(model);
    }

    // ------------------------------------------------------------------ writing in the TOUGH4 input
    private static boolean sameMesh(List<String> blockLines, List<String> expected) {
        return normalize(blockLines).equals(normalize(expected));
    }

    private static T4Input.Block block(T4Input in, String kw) {
        T4Input.Block b = in.find(kw);
        if (b == null) {
            b = new T4Input.Block(kw, kw + RULER);
            b.lines.add("");
            int ko = EditT4Frame.orderOf(kw);
            int pos = -1;
            int best = -1;
            for (int i = 0; i < in.blocks.size(); i++) {
                int o = EditT4Frame.orderOf(in.blocks.get(i).keyword);
                if (o < ko && o > best) {
                    best = o;
                    pos = i + 1;
                }
            }
            in.blocks.add(pos < 0 ? Math.min(1, in.blocks.size()) : pos, b);
        }
        return b;
    }

    /**
     * Puts ELEME and CONNE in the TOUGH4 input file (or in its open editor). If expectE is not null the blocks are replaced only if
     * they hold exactly that grid. Returns null if nothing was changed, otherwise a sentence that says what was done.
     */
    private static String write(Component parent, File file, List<String> expectE, List<String> expectC, List<String> newE, List<String> newC,
            String what, boolean explicit) throws IOException {
        newE = closed(newE);
        newC = closed(newC);
        EditT4Frame frame = EditT4Frame.frameFor(file);
        if (frame != null) {
            if (expectE != null && !frame.meshEquals(expectE, expectC)) {
                return notSame(file);
            }
            if (!frame.replaceMesh(newE, newC, what, explicit)) {
                return null;
            }
            return "ELEME and CONNE of the open TOUGH4 editor updated (" + what + "). Save the input to keep the change.";
        }
        T4Input in = T4Input.read(file);
        T4Input.Block e = in.find("ELEME");
        T4Input.Block c = in.find("CONNE");
        if (expectE != null && (e == null || c == null || !sameMesh(e.lines, expectE) || !sameMesh(c.lines, expectC))) {
            return notSame(file);
        }
        if (explicit && countRecords(e == null ? new ArrayList<String>() : e.lines) + countRecords(c == null ? new ArrayList<String>() : c.lines) > 0) {
            if (JOptionPane.showConfirmDialog(parent, "The ELEME and CONNE data of " + file.getName() + " will be replaced by the grid (" + what
                    + ").\nThe model will change: INCON, GENER and the other blocks use the names of the elements.\nA backup copy of the file is kept. Continue?",
                    "ELEME and CONNE", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
                return null;
            }
        }
        e = block(in, "ELEME");
        c = block(in, "CONNE");
        e.lines.clear();
        e.lines.addAll(newE);
        c.lines.clear();
        c.lines.addAll(newC);
        File bak = null;
        String key = file.getAbsolutePath();
        if (explicit || BACKED_UP.add(key)) {
            bak = EditT4Frame.backup(file);
        }
        in.write(file);
        return "ELEME and CONNE of " + file.getName() + " updated (" + what + ")" + (bak == null ? "" : "; previous file kept as " + bak.getName());
    }

    private static String notSame(File file) {
        if (WARNED.add(file.getAbsolutePath())) {
            return "The TOUGH4 input " + file.getName() + " has an ELEME/CONNE that is not the grid of the model in memory: it has not been changed.\n"
                    + "(To put the grid in it use Edit T4 > ELEME > 'Use the ELEME and CONNE of the current model'.)";
        }
        return null;
    }

    private static void rememberMesh(GlobalVariables d, List<String> eleme, List<String> conne) {
        List<String> old = d.t4MeshLines == null ? new ArrayList<String>() : strings(d.t4MeshLines);
        String hE = !old.isEmpty() && old.get(0).trim().toUpperCase().startsWith("ELEME") ? old.get(0) : "ELEME" + RULER;
        int c = conneIndex(old);
        String hC = c >= 0 ? old.get(c) : "CONNE" + RULER;
        ArrayList mesh = new ArrayList();
        mesh.add(hE);
        mesh.addAll(eleme);
        mesh.add(hC);
        mesh.addAll(conne);
        d.t4MeshLines = mesh;
    }

    // ------------------------------------------------------------------ public methods
    /**
     * Inserts a grid (ELEME and CONNE data lines) in the TOUGH4 input file, or in its open editor. If the blocks already hold data the
     * user is asked. Returns true if the grid was inserted.
     */
    public static boolean insertMesh(Component parent, File input, List<String> eleme, List<String> conne, String description) {
        try {
            if (input == null || !input.isFile()) {
                JOptionPane.showMessageDialog(parent, "There is no TOUGH4 input file to put the grid in.", "ELEME and CONNE", JOptionPane.INFORMATION_MESSAGE);
                return false;
            }
            String msg = write(parent, input, null, null, eleme, conne, description, true);
            if (msg == null) {
                return false;
            }
            JOptionPane.showMessageDialog(parent, msg, "ELEME and CONNE", JOptionPane.INFORMATION_MESSAGE);
            return true;
        } catch (Throwable t) {
            log("insertMesh: " + t);
            JOptionPane.showMessageDialog(parent, "The grid could not be put in the TOUGH4 input:\n" + t, "ELEME and CONNE", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    /**
     * To be called after the grid of the model in memory was modified (material, volume, position...). If the TOUGH4 input holds this
     * grid, its ELEME and CONNE are updated (only the changed records are rewritten). Never throws. Returns a sentence to tell the user,
     * or null if nothing was done or nothing is to be said.
     */
    public static String modelChanged(Component parent) {
        try {
            GlobalVariables d = Tough2Viewer.dataobj;
            String why = notApplicable(d);
            if (why != null) {
                return null;//not a TOUGH4 model with its input file: nothing to keep in agreement
            }
            List<String> snap = strings(d.t4MeshLines);
            List<String> snapE = elemeData(snap);
            List<String> snapC = conneData(snap);
            List<String> newE = rebuildEleme(d, snapE);
            List<String> newC = rebuildConne(d, snapC);
            if (normalize(newE).equals(normalize(snapE)) && normalize(newC).equals(normalize(snapC))) {
                return null;
            }
            String msg = write(parent, d.t4InputFile, snapE, snapC, newE, newC, "changes of the grid", false);
            if (msg != null && msg.startsWith("ELEME and CONNE")) {
                rememberMesh(d, closed(newE), closed(newC));
            }
            if (msg != null) {
                log(msg.replace('\n', ' '));
            }
            return msg;
        } catch (Throwable t) {
            log("modelChanged: " + t);
            return null;
        }
    }

    /**
     * To be called after variables of the model were changed (time step and indices of the variables given): the ones that are part of
     * the grid (volume, AHTX, permeability modifier, X, Y, Z) are copied in the grid (only those: the other variables may be out of date
     * with respect to the grid), then ELEME and CONNE of the TOUGH4 input are updated.
     */
    public static String variablesChanged(Component parent, int timeStep, int... changed) {
        try {
            GlobalVariables d = Tough2Viewer.dataobj;
            if (notApplicable(d) != null || timeStep < 0 || timeStep >= d.get_TimeSteps()) {
                return null;
            }
            String[] names = d.getVariableName();
            int n = d.get_nxyz();
            for (int k : changed) {
                if (k < 0 || k >= names.length) {
                    continue;
                }
                String v = names[k] == null ? "" : names[k].trim();
                for (int i = 0; i < n; i++) {
                    double val = d.get_dataArray(i, timeStep, k);
                    if (Double.isNaN(val) || Double.isInfinite(val)) {
                        continue;
                    }
                    if (v.equals("volume") && val > 0 && (float) d.get_BlockVolume(i) != (float) val) {
                        d.set_BlockVolume(i, val);
                    } else if (v.equals("AHTX") && (float) d.AHTX[i] != (float) val) {
                        d.AHTX[i] = val;
                    } else if (v.equals("permeability modifier (PMX)") && (float) d.PermModifiers[i] != (float) val) {
                        d.PermModifiers[i] = val;
                    } else if (d.ID_grid_type != 2 && v.equals("X") && (float) d.get_Xo(i) != (float) val) {
                        d.set_Xo(val, i);
                    } else if (d.ID_grid_type != 2 && v.equals("Y") && (float) d.get_Yo(i) != (float) val) {
                        d.set_Yo(val, i);
                    } else if (d.ID_grid_type != 2 && v.equals("Z") && (float) d.get_Zo(i) != (float) val) {
                        d.set_Zo(val, i);
                    }
                }
            }
            return modelChanged(parent);
        } catch (Throwable t) {
            log("variablesChanged: " + t);
            return null;
        }
    }
}
