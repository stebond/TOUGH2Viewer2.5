package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Boundary conditions of a MODFLOW 6 model (ASCII files of the packages CHD, GHB, RIV, DRN, WEL, RCH and EVT) as variables of the model.
 * <p>
 * The values of the first stress period are added to the results, one value for every cell, in two groups of variables (the items of
 * the "Block Appearance" combo box of the 3D window):
 * <ul>
 * <li>"Fixed state": the level imposed on the cell (CHD head; GHB, RIV and DRN levels, which depend on the head);</li>
 * <li>"Fixed flow": the flow imposed on the cell (WEL rate, RCH and EVT).</li>
 * </ul>
 * The cells without the condition have the undefined value (-1.0E10): they are not in the statistics of the variable.
 * Only the grids with one number for every cell (DISU, the grids of VORO2MESH) are supported.
 */
final class ModflowBoundary {

    /** Index of the group "Fixed flow" in GlobalVariables.VARIABLE_GROUPS. */
    static final int FLOW_GROUP = 4;
    /** Value of the cells without the condition. */
    static final double UNDEFINED = -1.0e10;

    /** The package of an extension: the variables are the value columns of the file, in the order of the file. */
    static final class Spec {

        final String ext;
        final String label;
        final int group;
        final String[] vars;

        Spec(String ext, String label, int group, String... vars) {
            this.ext = ext;
            this.label = label;
            this.group = group;
            this.vars = vars;
        }

        /** The flows of the same cell are added (a rate), the levels are not. */
        boolean isSum(int column) {
            return group == FLOW_GROUP && vars[column].toLowerCase(Locale.ROOT).endsWith("rate");
        }
    }

    private static final Map<String, Spec> SPECS = new LinkedHashMap<String, Spec>();

    static {
        add(new Spec("chd", "Constant head (CHD)", FixedState.GROUP, "CHD head"));
        add(new Spec("ghb", "General head (GHB)", FixedState.GROUP, "GHB head", "GHB conductance"));
        add(new Spec("riv", "River (RIV)", FixedState.GROUP, "RIV stage", "RIV conductance", "RIV bottom"));
        add(new Spec("drn", "Drain (DRN)", FixedState.GROUP, "DRN elevation", "DRN conductance"));
        add(new Spec("wel", "Well (WEL)", FLOW_GROUP, "WEL rate"));
        add(new Spec("rch", "Recharge (RCH)", FLOW_GROUP, "RCH rate"));
        add(new Spec("evt", "Evapotranspiration (EVT)", FLOW_GROUP, "EVT surface", "EVT rate", "EVT depth"));
    }

    private ModflowBoundary() {
    }

    private static void add(Spec s) {
        SPECS.put(s.ext, s);
    }

    static Spec spec(String ext) {
        return ext == null ? null : SPECS.get(ext.toLowerCase(Locale.ROOT));
    }

    static List<Spec> all() {
        return new ArrayList<Spec>(SPECS.values());
    }

    static String extensionOf(String fileName) {
        int i = fileName.lastIndexOf('.');
        return i < 0 ? "" : fileName.substring(i + 1).toLowerCase(Locale.ROOT);
    }

    /** Result of the reading of a file. */
    static final class Result {

        boolean ok;
        String message = "";
        int cells;
        int skipped;
    }

    /** Values read from a file: values[column][cell] and the names of the auxiliary columns. */
    static final class Data {

        double[][] values;
        List<String> aux = new ArrayList<String>();
        int cells;
        int skipped;
    }

    /** Reads the first stress period of the file. nCells is the number of cells of the model. */
    static Data parse(File f, Spec s, int nCells) throws IOException {
        List<String> lines = Files.readAllLines(f.toPath(), StandardCharsets.ISO_8859_1);
        Data d = new Data();
        boolean boundnames = false;
        int nseg = 1;
        String block = "";
        boolean periodDone = false;
        boolean inPeriod = false;
        int nv = s.vars.length;
        for (String raw : lines) {
            String line = raw;
            int c = line.indexOf('#');
            if (c >= 0) {
                line = line.substring(0, c);
            }
            c = line.indexOf('!');
            if (c >= 0) {
                line = line.substring(0, c);
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] t = line.split("\\s+");
            String key = t[0].toUpperCase(Locale.ROOT);
            if (key.equals("BEGIN")) {
                block = t.length > 1 ? t[1].toUpperCase(Locale.ROOT) : "";
                inPeriod = block.equals("PERIOD") && !periodDone;
                continue;
            }
            if (key.equals("END")) {
                if (block.equals("PERIOD") && inPeriod) {
                    periodDone = true;
                }
                inPeriod = false;
                block = "";
                continue;
            }
            if (block.equals("OPTIONS")) {
                if (key.equals("AUXILIARY") || key.equals("AUXNAMES")) {
                    for (int i = 1; i < t.length; i++) {
                        d.aux.add(t[i]);
                    }
                } else if (key.equals("BOUNDNAMES")) {
                    boundnames = true;
                }
                continue;
            }
            if (block.equals("DIMENSIONS")) {
                if (key.equals("NSEG") && t.length > 1) {
                    try {
                        nseg = Math.max(1, Integer.parseInt(t[1]));
                    } catch (NumberFormatException ex) {
                        nseg = 1;
                    }
                }
                continue;
            }
            if (!inPeriod) {
                continue;
            }
            if (d.values == null) {
                d.values = new double[nv + d.aux.size()][nCells];
                for (double[] row : d.values) {
                    java.util.Arrays.fill(row, UNDEFINED);
                }
            }
            //one number for every cell: a line with more numbers is a model with the cell given by layer and row/column
            int extra = s.ext.equals("evt") ? 2 * (nseg - 1) : 0;
            int expected = 1 + nv + extra + d.aux.size() + (boundnames ? 1 : 0);
            if (t.length != expected) {
                d.skipped++;
                continue;
            }
            int cell;
            double[] v = new double[nv + d.aux.size()];
            try {
                cell = (int) Double.parseDouble(t[0]) - 1;
                for (int j = 0; j < nv; j++) {
                    v[j] = Double.parseDouble(t[1 + j]);
                }
                for (int j = 0; j < d.aux.size(); j++) {
                    v[nv + j] = Double.parseDouble(t[1 + nv + extra + j]);
                }
            } catch (NumberFormatException ex) {
                d.skipped++;//e.g. the name of a time series
                continue;
            }
            if (cell < 0 || cell >= nCells) {
                d.skipped++;
                continue;
            }
            for (int j = 0; j < v.length; j++) {
                boolean sum = j < nv && s.isSum(j);
                if (sum && d.values[j][cell] != UNDEFINED) {
                    d.values[j][cell] += v[j];
                } else {
                    d.values[j][cell] = v[j];
                }
            }
        }
        if (d.values != null) {
            for (int i = 0; i < nCells; i++) {
                if (d.values[0][i] != UNDEFINED) {
                    d.cells++;
                }
            }
        }
        return d;
    }

    /** Adds the variables of the file to the model (the heads or another result file must be loaded before). */
    static Result load(GlobalVariables model, File f) {
        Result r = new Result();
        Spec s = spec(extensionOf(f.getName()));
        if (s == null) {
            r.message = "The file " + f.getName() + " is not a boundary condition package (CHD, GHB, RIV, DRN, WEL, RCH, EVT).";
            return r;
        }
        int n = model == null ? 0 : model.get_nxyz();
        if (n <= 0) {
            r.message = "Load the grid (tough2viewer.dat) first.";
            return r;
        }
        Data d;
        try {
            d = parse(f, s, n);
        } catch (IOException ex) {
            r.message = "The file " + f.getName() + " cannot be read: " + ex.getMessage();
            return r;
        }
        r.cells = d.cells;
        r.skipped = d.skipped;
        if (d.cells == 0) {
            r.message = s.label + ": no cell found in the first stress period of " + f.getName()
                    + (d.skipped > 0 ? " (" + d.skipped + " lines skipped: cell number out of range, or a grid that is not DISU)" : "") + ".";
            return r;
        }
        if (model.indexOfVariableName(s.vars[0]) >= 0) {
            r.ok = true;
            r.message = s.label + ": already loaded.";
            return r;
        }
        List<GlobalVariables.NewVariable> add = new ArrayList<GlobalVariables.NewVariable>();
        for (int j = 0; j < s.vars.length; j++) {
            add.add(new GlobalVariables.NewVariable(s.vars[j], "-", d.values[j], s.group));
        }
        String prefix = s.vars[0].substring(0, s.vars[0].indexOf(' '));
        for (int j = 0; j < d.aux.size(); j++) {
            add.add(new GlobalVariables.NewVariable(prefix + " " + d.aux.get(j), "-", d.values[s.vars.length + j], s.group));
        }
        if (!model.appendVariables(add)) {
            r.message = s.label + ": the variables cannot be added. Load the heads file (.hds) first: the boundary conditions are added to the results of the model.";
            return r;
        }
        r.ok = true;
        r.message = s.label + ": " + d.cells + " cells, group \"" + GlobalVariables.VARIABLE_GROUPS[s.group] + "\""
                + (d.skipped > 0 ? " (" + d.skipped + " lines skipped: cell number out of range, or a grid that is not DISU)" : "") + ".";
        return r;
    }

    /** Updates the windows that show the variables of the model (the 3D window, the generator of the initial conditions). */
    static void refresh() {
        if (Tough2Viewer.tough2viewerGUI == null) {
            return;
        }
        if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
            Tough2Viewer.tough2viewerGUI.VoronoiModel3D.refreshVariableGroups();
        }
        if (Tough2Viewer.tough2viewerGUI.INCON_Generator_frm != null) {
            Tough2Viewer.tough2viewerGUI.INCON_Generator_frm.update_variable_combobox();
        }
        Tough2Viewer.tough2viewerGUI.UpdateFileInformation();
    }
}
