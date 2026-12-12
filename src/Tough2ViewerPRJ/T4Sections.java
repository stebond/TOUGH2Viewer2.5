package Tough2ViewerPRJ;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data of the INCON, GENER and GOFT blocks of a TOUGH input file (TOUGH2, TOUGH3 or TOUGH4, fixed or free format),
 * added to the model as variables, without asking anything to the user:
 * <ul>
 * <li>INCON: porosity (if given) and the primary variables of every element, in the first group of variables
 * (the same list that the INCON button adds);</li>
 * <li>GENER: rate, enthalpy and HX of every type of source (COM1, MASS, HEAT...), in the group GENER;</li>
 * <li>GOFT: 1 for the elements where a source is monitored, in the group GOFT.</li>
 * </ul>
 * The elements that are not in a block get 0. The groups are the items of the "Block Appearance" combo box of the
 * 3D windows: selecting GENER (or GOFT) shows its variables in the combo box of the variables.
 */
public final class T4Sections {

    private T4Sections() {
    }

    /** Adds INCON, GENER and GOFT of the input file to the model. Returns the number of variables found (0 if none). */
    public static int appendAll(GlobalVariables d, File t4) {
        List<GlobalVariables.NewVariable> vars = collect(d, t4);
        return !vars.isEmpty() && d.appendVariables(vars) ? vars.size() : 0;
    }

    /**
     * After the results of a simulation have been read: adds the data of the grid (volume, number of connections,
     * AHTX, permeability modifiers, position, rock properties...) and INCON, GENER and GOFT of the input file.
     * Only for a model whose grid comes from a TOUGH input file.
     */
    public static void afterResults(GlobalVariables d) {
        if (d == null || d.t4MeshLines == null || d.t4InputFile == null || d.get_nxyz() <= 0) {
            return;
        }
        try {
            List<GlobalVariables.NewVariable> vars = new ArrayList<GlobalVariables.NewVariable>();
            List<MeshVariables.Var> mesh = MeshVariables.leading(d);
            mesh.addAll(MeshVariables.others(d, d.t4InputFile));
            for (MeshVariables.Var v : mesh) {
                double[] x = new double[v.v.length];
                for (int i = 0; i < x.length; i++) {
                    x[i] = v.v[i];
                }
                vars.add(new GlobalVariables.NewVariable(v.name, v.unit, x, 0));
            }
            vars.addAll(collect(d, d.t4InputFile));
            long bytes = 8L * d.get_nxyz() * Math.max(d.get_TimeSteps(), 1) * vars.size();
            if (bytes > 400000000L) {
                Tough2Viewer.toLogFile("The data of the grid and of the input file (" + vars.size() + " variables) are not added to the results: "
                        + "too much memory (" + (bytes / 1000000L) + " MB).");
                return;
            }
            d.appendVariables(vars);
        } catch (RuntimeException e) {
            Tough2Viewer.toLogFile("The data of the input file could not be added to the results: " + e);
        }
    }

    /** The variables of INCON, GENER and GOFT (empty if the input file has none of them or cannot be read). */
    static List<GlobalVariables.NewVariable> collect(GlobalVariables d, File t4) {
        List<GlobalVariables.NewVariable> vars = new ArrayList<GlobalVariables.NewVariable>();
        if (d == null || t4 == null || !t4.isFile() || d.get_nxyz() <= 0) {
            return vars;
        }
        try {
            T4Input in = T4Input.read(t4);
            int n = d.get_nxyz();
            Map<String, Integer> idx = blockIndex(d);
            vars.addAll(incon(in.find("INCON"), idx, n));
            vars.addAll(gener(in.find("GENER"), idx, n));
            vars.addAll(goft(in.find("GOFT "), idx, n));
        } catch (IOException e) {
            Tough2Viewer.toLogFile("INCON, GENER and GOFT of " + t4.getName() + " not read: " + e);
        } catch (RuntimeException e) {
            Tough2Viewer.toLogFile("INCON, GENER and GOFT of " + t4.getName() + " not read: " + e);
        }
        return vars;
    }

    // ------------------------------------------------------------------ INCON
    static List<GlobalVariables.NewVariable> incon(T4Input.Block b, Map<String, Integer> idx, int n) {
        List<GlobalVariables.NewVariable> out = new ArrayList<GlobalVariables.NewVariable>();
        if (b == null) {
            return out;
        }
        double[] porx = new double[n];
        boolean anyPorx = false;
        double[][] x = new double[n][];
        int cur = -1;
        boolean curHasValues = false;
        int maxX = 0;
        for (String line : dataLines(b)) {
            int e = -1;
            if (!(cur >= 0 && !curHasValues)) {//the line after the first record of an element has always the values
                String name = free(line) ? norm(tokens(line)[0]) : norm(sub(line, 0, 5));
                Integer ii = name.isEmpty() ? null : idx.get(name);
                if (ii != null) {
                    e = ii;
                }
            }
            if (e >= 0) {
                cur = e;
                curHasValues = false;
                Double p = null;
                if (free(line)) {
                    //name, NSEQ, NADD, PORX... or, in the SAVE files of TOUGH4, name, PORX, state
                    String[] t = tokens(line);
                    if (t.length > 3 && num(t[3]) != null) {
                        p = num(t[3]);
                    } else if (t.length > 1 && num(t[1]) != null && (t.length == 2 || num(t[2]) == null)) {
                        p = num(t[1]);
                    }
                } else {
                    p = num(sub(line, 15, 30));
                }
                if (p != null) {
                    porx[e] = p;
                    anyPorx = true;
                }
            } else if (cur >= 0) {
                double[] v = values(line);
                if (v == null) {
                    cur = -1;//not numbers: the record is over
                    continue;
                }
                double[] old = x[cur];
                double[] nw = new double[(old == null ? 0 : old.length) + v.length];
                if (old != null) {
                    System.arraycopy(old, 0, nw, 0, old.length);
                }
                System.arraycopy(v, 0, nw, old == null ? 0 : old.length, v.length);
                x[cur] = nw;
                maxX = Math.max(maxX, nw.length);
                curHasValues = true;
            }
        }
        if (anyPorx) {
            out.add(new GlobalVariables.NewVariable("INCON PORX", "-", porx, 0));
        }
        for (int j = 0; j < maxX; j++) {
            double[] v = new double[n];
            for (int i = 0; i < n; i++) {
                v[i] = x[i] != null && j < x[i].length ? x[i][j] : 0.0;
            }
            out.add(new GlobalVariables.NewVariable("INCON X" + (j + 1), "-", v, 0));
        }
        return out;
    }

    // ------------------------------------------------------------------ GENER
    static List<GlobalVariables.NewVariable> gener(T4Input.Block b, Map<String, Integer> idx, int n) {
        List<GlobalVariables.NewVariable> out = new ArrayList<GlobalVariables.NewVariable>();
        if (b == null) {
            return out;
        }
        Map<String, double[][]> byType = new LinkedHashMap<String, double[][]>();//type of source: rate, EX, HX of every element
        List<String> lines = dataLines(b);
        int i = 0;
        while (i < lines.size()) {
            String line = lines.get(i++);
            String el;
            String type;
            double gx;
            double ex;
            double hx;
            int ltab;
            boolean itab = false;
            if (free(line)) {
                String[] t = tokens(line);
                int k = -1;
                for (int j = 2; j < t.length; j++) {
                    if (!t[j].isEmpty() && num(t[j]) == null) {
                        k = j;//first token that is not a number: the type of the source
                        break;
                    }
                }
                if (k < 0) {
                    continue;
                }
                el = norm(t[0]);
                type = t[k].toUpperCase();
                ltab = (int) numOr(t.length > 5 ? t[5] : "", 0);
                gx = numOr(k + 1 < t.length ? t[k + 1] : "", 0);
                ex = numOr(k + 2 < t.length ? t[k + 2] : "", 0);
                hx = numOr(k + 3 < t.length ? t[k + 3] : "", 0);
            } else {
                if (line.length() < 36) {
                    continue;
                }
                el = norm(sub(line, 0, 5));
                type = sub(line, 35, 39).toUpperCase();
                ltab = (int) numOr(sub(line, 25, 30), 0);
                itab = line.length() > 39 && line.charAt(39) != ' ';
                gx = numOr(sub(line, 40, 50), 0);
                ex = numOr(sub(line, 50, 60), 0);
                hx = numOr(sub(line, 60, 70), 0);
            }
            Integer ei = idx.get(el);
            if (ei != null && !type.isEmpty()) {
                double[][] a = byType.get(type);
                if (a == null) {
                    a = new double[3][n];
                    byType.put(type, a);
                }
                a[0][ei] += gx;
                if (ex != 0) {
                    a[1][ei] = ex;
                }
                if (hx != 0) {
                    a[2][ei] = hx;
                }
            }
            if (ltab > 1) {
                i += 2 + (itab ? 1 : 0);//table of the rates: times, rates and, if ITAB, enthalpies
            }
        }
        for (Map.Entry<String, double[][]> en : byType.entrySet()) {
            String type = en.getKey();
            double[][] a = en.getValue();
            boolean delv = type.equals("DELV");//deliverability: GX is the productivity index and EX the pressure at the bottom of the well
            String unit = type.equals("HEAT") ? "W" : delv ? "m3" : "kg/s";
            out.add(new GlobalVariables.NewVariable("GENER " + type + (delv ? " productivity index (GX)" : " rate"), unit, a[0], 1));
            if (any(a[1])) {
                out.add(new GlobalVariables.NewVariable("GENER " + type + (delv ? " bottom hole pressure (EX)" : " enthalpy (EX)"), delv ? "Pa" : "J/kg", a[1], 1));
            }
            if (any(a[2])) {
                out.add(new GlobalVariables.NewVariable("GENER " + type + " HX", "-", a[2], 1));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ GOFT
    static List<GlobalVariables.NewVariable> goft(T4Input.Block b, Map<String, Integer> idx, int n) {
        List<GlobalVariables.NewVariable> out = new ArrayList<GlobalVariables.NewVariable>();
        if (b == null) {
            return out;
        }
        double[] v = new double[n];
        boolean found = false;
        for (String line : dataLines(b)) {
            String name = free(line) ? norm(tokens(line)[0]) : norm(sub(line, 0, 5));
            Integer ei = name.isEmpty() ? null : idx.get(name);
            if (ei != null) {
                v[ei] = 1.0;
                found = true;
            }
        }
        if (found) {
            out.add(new GlobalVariables.NewVariable("GOFT monitored source (1 = yes)", "-", v, 2));
        }
        return out;
    }

    // ------------------------------------------------------------------ helpers
    private static Map<String, Integer> blockIndex(GlobalVariables d) {
        Map<String, Integer> m = new HashMap<String, Integer>();
        for (int i = 0; i < d.get_nxyz(); i++) {
            String k = norm(d.get_BlockName(i));
            if (!k.isEmpty() && !m.containsKey(k)) {
                m.put(k, i);
            }
        }
        return m;
    }

    /** Data lines of a block: up to the first blank line (the end of the data in the TOUGH input files); comments skipped. */
    private static List<String> dataLines(T4Input.Block b) {
        List<String> r = new ArrayList<String>();
        for (String l : b.lines) {
            if (l.trim().isEmpty() || l.startsWith("+++") || l.startsWith("<<<")) {
                break;
            }
            if (l.startsWith("//") || l.startsWith("#")) {
                continue;
            }
            r.add(l);
        }
        return r;
    }

    private static boolean free(String line) {
        return line.indexOf(',') >= 0;
    }

    private static String norm(String s) {
        return s == null ? "" : s.trim().toUpperCase();
    }

    private static String sub(String line, int a, int b) {
        if (line.length() <= a) {
            return "";
        }
        return line.substring(a, Math.min(b, line.length())).trim();
    }

    /** Fields of a line: separated by commas (free format) or by blanks. Never empty (the first field can be ""). */
    private static String[] tokens(String line) {
        if (free(line)) {
            String[] s = line.split(",", -1);
            for (int i = 0; i < s.length; i++) {
                s[i] = s[i].trim();
            }
            return s;
        }
        String t = line.trim();
        return t.isEmpty() ? new String[]{""} : t.split("\\s+");
    }

    private static Double num(String s) {
        if (s == null) {
            return null;
        }
        s = s.trim();
        if (s.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(s.replace('D', 'E').replace('d', 'e'));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double numOr(String s, double def) {
        Double v = num(s);
        return v == null ? def : v;
    }

    /** All the numbers of a line of values (fixed: fields of 20 characters if the numbers are glued); null if it is not made of numbers. */
    private static double[] values(String line) {
        String[] t = tokens(line);
        if (free(line)) {//a comma at the end of the line is not a value
            int m = t.length;
            while (m > 0 && t[m - 1].isEmpty()) {
                m--;
            }
            t = java.util.Arrays.copyOf(t, m);
            if (m == 0) {
                return null;
            }
        }
        double[] r = new double[t.length];
        boolean ok = true;
        for (int i = 0; i < t.length && ok; i++) {
            Double v = num(t[i]);
            if (v == null) {
                ok = false;
            } else {
                r[i] = v;
            }
        }
        if (ok) {
            return r;
        }
        if (!free(line)) {
            int m = (line.length() + 19) / 20;
            double[] q = new double[m];
            for (int i = 0; i < m; i++) {
                Double v = num(sub(line, i * 20, i * 20 + 20));
                if (v == null) {
                    return null;
                }
                q[i] = v;
            }
            return q;
        }
        return null;
    }

    private static boolean any(double[] v) {
        for (double x : v) {
            if (x != 0) {
                return true;
            }
        }
        return false;
    }
}
