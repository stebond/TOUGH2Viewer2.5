package Tough2ViewerPRJ;

import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Variables of a model that has only the grid (no simulation results): everything that TOUGH defines for the
 * elements and the connections, so that it can be shown and used to color the 3D views:
 * volume, number of connections, AHTX, permeability modifier, total area of the interfaces, position of the
 * center, rock type and, if the TOUGH4 input file with the ROCKS block is known, the properties of the rock
 * (density, porosity, permeabilities, conductivity, specific heat).
 */
public final class MeshVariables {

    /** One variable: name, unit and value for every element. */
    public static final class Var {

        public final String name;
        public final String unit;
        public final float[] v;

        public Var(String name, String unit, float[] v) {
            this.name = name;
            this.unit = unit;
            this.v = v;
        }
    }

    private MeshVariables() {
    }

    /** Volume and number of connections: the first two variables of every grid-only model. */
    public static List<Var> leading(GlobalVariables d) {
        int n = d.get_nxyz();
        float[] vol = new float[n], con = new float[n];
        for (int i = 0; i < n; i++) {
            vol[i] = (float) d.get_BlockVolume(i);
            con[i] = d.Block_n_conne[i];
        }
        List<Var> l = new ArrayList<Var>();
        l.add(new Var("volume", "m3", vol));
        l.add(new Var("connections", "number", con));
        return l;
    }

    /** All the other variables that can be obtained from the grid (and from ROCKS if the TOUGH4 input file is known). */
    public static List<Var> others(GlobalVariables d, File t4Input) {
        int n = d.get_nxyz();
        List<Var> l = new ArrayList<Var>();
        float[] ahtx = new float[n], pmx = new float[n], x = new float[n], y = new float[n], z = new float[n], rt = new float[n], area = new float[n];
        for (int i = 0; i < n; i++) {
            ahtx[i] = d.AHTX == null ? 0f : (float) d.AHTX[i];
            pmx[i] = d.PermModifiers == null ? 1f : (float) d.PermModifiers[i];
            x[i] = (float) d.get_Xo(i);
            y[i] = (float) d.get_Yo(i);
            z[i] = (float) d.get_Zo(i);
            rt[i] = d.RockType == null ? 0f : d.RockType[i];
        }
        float[] ia = d.getInterfaceArea();
        if (ia != null && d.ConnectionTable != null) {
            for (int c = 0; c < d.ConnectionTable.length && c < ia.length; c++) {
                for (int k = 0; k < 2; k++) {
                    int e = d.ConnectionTable[c][k];
                    if (e >= 0 && e < n) {
                        area[e] += ia[c];
                    }
                }
            }
        }
        l.add(new Var("AHTX", "m2", ahtx));
        l.add(new Var("permeability modifier (PMX)", "-", pmx));
        l.add(new Var("interface area (sum of the connections)", "m2", area));
        l.add(new Var("X", "m", x));
        l.add(new Var("Y", "m", y));
        l.add(new Var("Z", "m", z));
        l.add(new Var("rock type (index)", "-", rt));
        // properties of the rocks (ROCKS block of the TOUGH4 input file)
        Map<String, double[]> rocks = readRocks(t4Input);
        if (!rocks.isEmpty()) {
            String[] nm = {"grain density", "porosity", "permeability 1", "permeability 2", "permeability 3", "wet heat conductivity", "grain specific heat"};
            String[] um = {"kg/m3", "-", "m2", "m2", "m2", "W/m/C", "J/kg/C"};
            for (int k = 0; k < nm.length; k++) {
                float[] v = new float[n];
                for (int i = 0; i < n; i++) {
                    double[] p = rocks.get(rockName(d, i));
                    v[i] = p == null ? 0f : (float) p[k];//rock not defined in ROCKS: 0
                }
                l.add(new Var(nm[k], um[k], v));
            }
        }
        return l;
    }

    private static String rockName(GlobalVariables d, int i) {
        try {
            return d.get_RockType_name(d.RockType[i]).trim();
        } catch (RuntimeException e) {
            return "";
        }
    }

    /** Sets the variables of the model (one time step) and fills the data array. */
    public static void apply(GlobalVariables d, List<Var> vars) {
        int n = d.get_nxyz();
        String[] names = new String[vars.size()], units = new String[vars.size()];
        for (int k = 0; k < names.length; k++) {
            names[k] = vars.get(k).name;
            units[k] = vars.get(k).unit;
        }
        d.set_number_of_variables(names.length);
        d.set_VariableNames(names);
        d.set_variables_UM(units);
        d.dataArrayCreate(n, 1);
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < names.length; k++) {
                d.set_dataArray(i, 0, k, vars.get(k).v[i]);
            }
        }
        //INCON, GENER and GOFT of the TOUGH input file, if it is known: they are variables of the model too
        T4Sections.appendAll(d, d.t4InputFile);
    }

    // ------------------------------------------------------------------ ROCKS
    private static boolean cont(int id) {
        return id == 12 || id == 41;
    }

    private static String field(String line, int tok, int a, int b) {
        if (line.indexOf(',') >= 0) {
            String[] t = line.split(",", -1);
            return tok < t.length ? t[tok].trim() : "";
        }
        return EditT4Frame.get(line, a, b);
    }

    private static int intAt(List<String> lines, int i, int tok, int a, int b) {
        if (i < 0 || i >= lines.size()) {
            return -1;
        }
        try {
            return Integer.parseInt(field(lines.get(i), tok, a, b));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Indices of the first line of every material record of the ROCKS block (continuation lines skipped). */
    static List<Integer> rockRecords(List<String> lines) {
        List<Integer> starts = new ArrayList<Integer>();
        int i = 0;
        while (i < lines.size()) {
            String s = lines.get(i);
            if (s.trim().isEmpty()) {
                break;
            }
            if (s.startsWith("//")) {
                i++;
                continue;
            }
            starts.add(i);
            int nad = Math.max(intAt(lines, i, 1, 5, 10), 0);
            int end = i + 1 + Math.min(nad, 1);
            if (nad >= 2) {
                int a = i + 2;
                int irp = intAt(lines, a, 0, 0, 5);
                int c = a + 1 + (cont(irp) ? 1 : 0);
                int icp = intAt(lines, c, 0, 0, 5);
                end = c + 1 + (cont(icp) ? 1 : 0);
                if (irp == 40 && icp == 40) {
                    break;//tables of saturation: the rest of the block is not followed
                }
            }
            i = end;
        }
        return starts;
    }

    /** Names of the materials of the ROCKS block, in order of appearance (repeated names included). */
    public static List<String> rockNames(T4Input.Block rocks) {
        List<String> names = new ArrayList<String>();
        for (int i : rockRecords(rocks.lines)) {
            String n = field(rocks.lines.get(i), 0, 0, 5);
            if (!n.isEmpty()) {
                names.add(n);
            }
        }
        return names;
    }

    /** Material name to {DROK, POR, PER1, PER2, PER3, CWET, SPHT}, from the ROCKS block of a TOUGH4 input file (empty if not available). */
    static Map<String, double[]> readRocks(File f) {
        Map<String, double[]> m = new HashMap<String, double[]>();
        if (f == null || !f.isFile()) {
            return m;
        }
        try {
            T4Input.Block b = T4Input.read(f).find("ROCKS");
            if (b == null) {
                return m;
            }
            List<String> lines = b.lines;
            int[][] fx = {{2, 10, 20}, {3, 20, 30}, {4, 30, 40}, {5, 40, 50}, {6, 50, 60}, {7, 60, 70}, {8, 70, 80}};
            for (int i : rockRecords(lines)) {
                String s = lines.get(i);
                String name = field(s, 0, 0, 5);
                double[] p = new double[7];
                boolean ok = !name.isEmpty();
                for (int k = 0; k < 7 && ok; k++) {
                    try {
                        p[k] = Double.parseDouble(field(s, fx[k][0], fx[k][1], fx[k][2]));
                    } catch (NumberFormatException e) {
                        ok = false;
                    }
                }
                if (ok && !m.containsKey(name)) {
                    m.put(name, p);
                }
            }
        } catch (java.io.IOException e) {
            return new HashMap<String, double[]>();
        }
        return m;
    }
}
