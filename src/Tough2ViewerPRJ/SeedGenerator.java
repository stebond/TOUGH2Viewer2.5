package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Seed points for the pathlines around the blocks that inject (GENER with a positive rate). The geometry of the blocks comes from
 * tough2viewer.dat (centre, vertices and faces of every block) and the names of the blocks from the ELEME block of the MESH file.
 * The points that are not returned: outside the simulation domain (the union of the blocks), on a face of the outer boundary of the
 * domain, and on a face between two blocks that have no connection or whose connection never has a velocity (when the velocities
 * of the output file are loaded).
 */
final class SeedGenerator {

    private static final double GOLDEN_ANGLE = Math.PI * (3.0 - Math.sqrt(5.0));

    /** One block: centre, extent and the planes of its faces (outward normals). */
    private static final class Cell {
        final double[] c = new double[3];
        final double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        final double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        double[][] planePoint;
        double[][] normal;
    }

    private final List<String> names = new ArrayList<String>();
    private final List<Cell> cells = new ArrayList<Cell>();
    private final Set<Long> connected = new HashSet<Long>();
    /** Connections with a velocity different from zero in at least one printout; null when the velocities were not loaded. */
    private Set<Long> flowing;
    private int connectionsWithoutFlow;
    /** BOAST: blocks with at least one face where the chosen phase flows (null if not known). */
    private boolean[] blockFlow;
    /** BOAST: times of the .FLO file (days) and, for each, the blocks where the chosen phase flows in that time step. */
    private final List<Double> boastTimes = new ArrayList<Double>();
    private final List<boolean[]> stepFlow = new ArrayList<boolean[]>();
    /** True when there is no MESH file (MODFLOW): every face between two blocks is a connection. */
    private boolean allConnected;
    private final double[] domainMin = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
    private final double[] domainMax = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};

    /** Reads the names of the blocks (MESH) and their geometry (tough2viewer.dat). */
    static SeedGenerator read(File mesh, File dat) throws IOException {
        SeedGenerator g = new SeedGenerator();
        g.readNames(mesh);
        g.readGeometry(dat);
        g.readConnections(mesh);
        if (g.names.size() != g.cells.size()) {
            throw new IOException("The MESH file has " + g.names.size() + " blocks and tough2viewer.dat has " + g.cells.size()
                    + ": they come from different grids.");
        }
        return g;
    }

    /**
     * Geometry only (tough2viewer.dat), for the MODFLOW models that have no MESH file: the blocks are named by their number, from 1
     * (the cell number of MODFLOW), and all the faces between two blocks are connections.
     */
    static SeedGenerator readGeometryOnly(File dat) throws IOException {
        SeedGenerator g = new SeedGenerator();
        g.readGeometry(dat);
        g.allConnected = true;
        for (int i = 0; i < g.cells.size(); i++) {
            g.names.add(String.valueOf(i + 1));
        }
        return g;
    }

    /**
     * BOAST3: the blocks are the boxes of the GRID section of the .FLO file (lengths in ft, z = elevation) and are named "I,J,K".
     * All the faces between two blocks are connections; a face where the chosen phase (1 oil, 2 water, 3 free gas) never flows in the
     * FACES sections is avoided, like the faces without velocity of TOUGH2.
     */
    static SeedGenerator readBoast(File flo, int phase) throws IOException {
        SeedGenerator g = new SeedGenerator();
        g.allConnected = true;
        Map<String, Integer> index = new HashMap<String, Integer>();
        Set<Long> nonZero = new HashSet<Long>();
        Set<Long> seen = new HashSet<Long>();
        Set<Integer> flowing = new HashSet<Integer>();
        int col = 7 + phase;//QO, QW, QGF of the FACES lines: tokens 8, 9, 10
        try (BufferedReader r = Files.newBufferedReader(flo.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            String sec = "";
            boolean[] cur = null;
            while ((l = r.readLine()) != null) {
                if (l.isEmpty() || l.charAt(0) == '#') {
                    continue;
                }
                if (l.startsWith("GRID")) {
                    sec = "GRID";
                    r.readLine();//column names
                    continue;
                }
                if (l.startsWith("TIME")) {
                    sec = "";
                    g.boastTimes.add(Double.parseDouble(l.substring(4).trim().split("\\s+")[0]));
                    cur = new boolean[g.cells.size()];
                    g.stepFlow.add(cur);
                    continue;
                }
                if (l.startsWith("WELLS")) {
                    sec = "WELLS";
                    r.readLine();
                    continue;
                }
                if (l.startsWith("FACES")) {
                    sec = "FACES";
                    r.readLine();
                    continue;
                }
                if (sec.equals("GRID")) {
                    String[] t = l.split(",");
                    if (t.length < 9) {
                        continue;
                    }
                    double[] v = new double[6];
                    for (int k = 0; k < 6; k++) {
                        v[k] = Double.parseDouble(t[3 + k].trim());
                    }
                    String name = boastName(t[0], t[1], t[2]);
                    index.put(name, g.cells.size());
                    g.names.add(name);
                    g.cells.add(box(v));
                } else if (sec.equals("FACES")) {
                    String[] t = l.split(",");
                    if (t.length <= col) {
                        continue;
                    }
                    Integer a = index.get(boastName(t[0], t[1], t[2]));
                    Integer b = index.get(boastName(t[3], t[4], t[5]));
                    if (a == null || b == null) {
                        continue;
                    }
                    long kk = key(a, b);
                    seen.add(kk);
                    if (Double.parseDouble(t[col].trim()) != 0.0) {
                        nonZero.add(kk);
                        flowing.add(a);
                        flowing.add(b);
                        if (cur != null) {
                            cur[a] = true;
                            cur[b] = true;
                        }
                    }
                }
            }
        }
        if (g.cells.isEmpty()) {
            throw new IOException(flo.getName() + ": no GRID section (file written by an old BOAST3_UNIBO.EXE: run the case again with the new one).");
        }
        for (Cell c : g.cells) {
            for (int k = 0; k < 3; k++) {
                g.domainMin[k] = Math.min(g.domainMin[k], c.min[k]);
                g.domainMax[k] = Math.max(g.domainMax[k], c.max[k]);
            }
        }
        g.blockFlow = new boolean[g.cells.size()];
        for (int b : flowing) {
            g.blockFlow[b] = true;
        }
        if (!nonZero.isEmpty()) {
            g.flowing = nonZero;
            g.connectionsWithoutFlow = seen.size() - nonZero.size();
        }
        return g;
    }

    /** BOAST: times (days) of the .FLO file, one per output time step. */
    static List<Double> boastTimes(File flo) throws IOException {
        List<Double> out = new ArrayList<Double>();
        try (BufferedReader r = Files.newBufferedReader(flo.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            while ((l = r.readLine()) != null) {
                if (l.startsWith("TIME")) {
                    out.add(Double.parseDouble(l.substring(4).trim().split("\\s+")[0]));
                }
            }
        } catch (NumberFormatException ex) {
            throw new IOException(flo.getName() + ": a TIME line is not understood.");
        }
        return out;
    }

    /** BOAST: number of time steps read by readBoast. */
    int boastSteps() {
        return stepFlow.size();
    }

    /** Centre of every block (BOAST), or only of the blocks where the phase flows (in any time step). */
    List<double[]> centres(boolean onlyFlowing) {
        return centres(onlyFlowing, -1);
    }

    /** Same, but with the flow of one time step (0 = first, -1 = any time step). A step outside the file gives no block. */
    List<double[]> centres(boolean onlyFlowing, int step) {
        boolean[] flow = step < 0 ? blockFlow : (step < stepFlow.size() ? stepFlow.get(step) : new boolean[cells.size()]);
        List<double[]> out = new ArrayList<double[]>();
        for (int i = 0; i < cells.size(); i++) {
            if (!onlyFlowing || flow == null || flow[i]) {
                out.add(cells.get(i).c.clone());
            }
        }
        return out;
    }

    private static String boastName(String i, String j, String k) {
        return Integer.parseInt(i.trim()) + "," + Integer.parseInt(j.trim()) + "," + Integer.parseInt(k.trim());
    }

    /** Box xmin xmax ymin ymax zmin zmax: the six planes with the outward normals. */
    private static Cell box(double[] v) {
        Cell c = new Cell();
        for (int k = 0; k < 3; k++) {
            c.min[k] = v[2 * k];
            c.max[k] = v[2 * k + 1];
            c.c[k] = 0.5 * (v[2 * k] + v[2 * k + 1]);
        }
        c.planePoint = new double[6][];
        c.normal = new double[6][];
        for (int k = 0; k < 3; k++) {
            double[] nl = new double[3];
            double[] nh = new double[3];
            nl[k] = -1;
            nh[k] = 1;
            double[] pl = c.c.clone();
            double[] ph = c.c.clone();
            pl[k] = c.min[k];
            ph[k] = c.max[k];
            c.normal[2 * k] = nl;
            c.planePoint[2 * k] = pl;
            c.normal[2 * k + 1] = nh;
            c.planePoint[2 * k + 1] = ph;
        }
        return c;
    }

    /**
     * BOAST3: blocks that inject the phase (1 oil, 2 water, 3 gas) in the WELLS sections of the .FLO file (production is positive, so
     * injection is negative). Returns the names "I,J,K" with the largest injection rate found (absolute value).
     */
    static Map<String, Double> boastInjectors(File flo, int phase) throws IOException {
        Map<String, Double> out = new LinkedHashMap<String, Double>();
        int col = 2 + phase;//QO, QW, QG: tokens 3, 4, 5
        try (BufferedReader r = Files.newBufferedReader(flo.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            boolean in = false;
            while ((l = r.readLine()) != null) {
                if (l.startsWith("WELLS")) {
                    in = true;
                    r.readLine();
                    continue;
                }
                if (l.startsWith("TIME") || l.startsWith("FACES") || l.startsWith("GRID")) {
                    in = false;
                    continue;
                }
                if (!in || l.isEmpty() || l.charAt(0) == '#') {
                    continue;
                }
                String[] t = l.split(",");
                if (t.length <= col) {
                    continue;
                }
                double q = Double.parseDouble(t[col].trim());
                if (q < 0) {
                    String name = boastName(t[0], t[1], t[2]);
                    Double old = out.get(name);
                    out.put(name, old == null ? -q : Math.max(old, -q));
                }
            }
        }
        return out;
    }

    /** Number of blocks. */
    int size() {
        return cells.size();
    }

    private void readNames(File mesh) throws IOException {
        try (BufferedReader r = Files.newBufferedReader(mesh.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            boolean in = false;
            while ((l = r.readLine()) != null) {
                if (!in) {
                    in = l.startsWith("ELEME");
                    continue;
                }
                if (l.trim().isEmpty() || l.startsWith("CONNE")) {
                    break;
                }
                names.add(l.substring(0, Math.min(5, l.length())).trim());
            }
        }
        if (names.isEmpty()) {
            throw new IOException("No ELEME block found in " + mesh.getName() + ".");
        }
    }

    private static long key(int a, int b) {
        return a < b ? ((long) a << 32) | b : ((long) b << 32) | a;
    }

    /** CONNE block of the MESH file: the pairs of blocks that are connected. */
    private void readConnections(File mesh) throws IOException {
        Map<String, Integer> index = new HashMap<String, Integer>();
        for (int i = 0; i < names.size(); i++) {
            index.put(names.get(i), i);
        }
        try (BufferedReader r = Files.newBufferedReader(mesh.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            boolean in = false;
            while ((l = r.readLine()) != null) {
                if (!in) {
                    in = l.startsWith("CONNE");
                    continue;
                }
                if (l.trim().isEmpty() || l.length() < 10) {
                    break;
                }
                Integer a = index.get(l.substring(0, 5).trim());
                Integer c = index.get(l.substring(5, 10).trim());
                if (a != null && c != null) {
                    connected.add(key(a, c));
                }
            }
        }
    }

    /**
     * Velocities of the connections from the output file of TOUGH2 (column k of the velocities found by T2OutScan): the faces
     * whose velocity is never above vmin in any printout are faces without flow, and no point is put on them.
     */
    void loadVelocities(File out, T2OutScan s, int k, double vmin) throws IOException {
        int h = s.velocityColumns.get(k);
        int nHead = s.columns.size();
        T2OutScan.Column e1 = null, e2 = null;
        for (T2OutScan.Column c : s.columns) {
            if (e1 == null && c.name.equals("ELEM1")) {
                e1 = c;
            } else if (e2 == null && c.name.equals("ELEM2")) {
                e2 = c;
            }
        }
        Map<String, Integer> index = new HashMap<String, Integer>();
        for (int i = 0; i < names.size(); i++) {
            index.put(names.get(i), i);
        }
        Set<Long> seen = new HashSet<Long>();
        Set<Long> nonZero = new HashSet<Long>();
        Pattern token = Pattern.compile("\\S+");
        try (BufferedReader r = Files.newBufferedReader(out.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            while ((l = r.readLine()) != null) {
                if (!(l.contains("ELEM1") && l.contains("ELEM2"))) {
                    continue;
                }
                r.readLine();//units
                String d;
                int skip = 0;
                while ((d = r.readLine()) != null && d.trim().isEmpty() && skip++ < 10) {
                    //blank lines after the units
                }
                while (d != null && !d.trim().isEmpty() && !d.contains("@@@")) {
                    if (d.length() >= e2.end) {
                        Integer a = index.get(d.substring(e1.start, e1.end).trim());
                        Integer c = index.get(d.substring(e2.start, e2.end).trim());
                        List<String> tok = new ArrayList<String>();
                        Matcher m = token.matcher(d);
                        while (m.find()) {
                            tok.add(m.group());
                        }
                        int pos = tok.size() - 1 - (nHead - 1 - h);
                        if (a != null && c != null && pos >= 0) {
                            try {
                                double v = Double.parseDouble(tok.get(pos));
                                long kk = key(a, c);
                                seen.add(kk);
                                if (Math.abs(v) > vmin) {
                                    nonZero.add(kk);
                                }
                            } catch (NumberFormatException ex) {
                                //not a row of the table
                            }
                        }
                    }
                    d = r.readLine();
                }
            }
        }
        flowing = nonZero;
        connectionsWithoutFlow = seen.size() - nonZero.size();
        if (seen.isEmpty()) {
            flowing = null;
            throw new IOException("No velocity read from " + out.getName() + " for the blocks of the MESH file.");
        }
    }

    /** Connections of the output file without flow in any printout (-1 if the velocities were not loaded). */
    int connectionsWithoutFlow() {
        return flowing == null ? -1 : connectionsWithoutFlow;
    }

    private void readGeometry(File dat) throws IOException {
        try (BufferedReader r = Files.newBufferedReader(dat.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            int n = 0;
            while ((l = r.readLine()) != null) {
                n++;
                if (l.trim().isEmpty()) {
                    continue;
                }
                try {
                    cells.add(parseCell(l));
                } catch (RuntimeException ex) {
                    throw new IOException("tough2viewer.dat: line " + n + " not understood.");
                }
            }
        }
        for (Cell c : cells) {
            for (int k = 0; k < 3; k++) {
                domainMin[k] = Math.min(domainMin[k], c.min[k]);
                domainMax[k] = Math.max(domainMax[k], c.max[k]);
            }
        }
    }

    private static double[] triple(String s) {
        String[] p = s.replace("(", "").replace(")", "").split(",");
        return new double[]{Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2])};
    }

    /** Line: index x y z nv (x,y,z)*nv nf (i,j,k..)*nf (nx,ny,nz)*nf, the vertices relative to the centre. */
    private static Cell parseCell(String line) {
        StringTokenizer st = new StringTokenizer(line);
        st.nextToken();
        Cell c = new Cell();
        for (int k = 0; k < 3; k++) {
            c.c[k] = Double.parseDouble(st.nextToken());
        }
        int nv = Integer.parseInt(st.nextToken());
        double[][] v = new double[nv][];
        for (int i = 0; i < nv; i++) {
            v[i] = triple(st.nextToken());
            for (int k = 0; k < 3; k++) {
                c.min[k] = Math.min(c.min[k], c.c[k] + v[i][k]);
                c.max[k] = Math.max(c.max[k], c.c[k] + v[i][k]);
            }
        }
        int nf = Integer.parseInt(st.nextToken());
        int[] first = new int[nf];
        for (int i = 0; i < nf; i++) {
            String f = st.nextToken().replace("(", "").replace(")", "");
            first[i] = Integer.parseInt(f.split(",")[0].trim());
        }
        c.planePoint = new double[nf][];
        c.normal = new double[nf][];
        for (int i = 0; i < nf; i++) {
            double[] n = triple(st.nextToken());
            double[] p = v[first[i]];
            double len = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            if (len < 1e-12) {
                n = null;
            } else {
                //the centre is inside the block: the normal must point away from it
                double s = (n[0] * p[0] + n[1] * p[1] + n[2] * p[2]) < 0 ? -1.0 / len : 1.0 / len;
                n = new double[]{n[0] * s, n[1] * s, n[2] * s};
            }
            c.normal[i] = n;
            c.planePoint[i] = new double[]{c.c[0] + p[0], c.c[1] + p[1], c.c[2] + p[2]};
        }
        return c;
    }

    /**
     * Blocks that inject: GENER (file written by TOUGH2) with a positive rate in the type of mass (COMn, MASS, WATE...). HEAT and
     * DELV are not mass rates. Returns the names of the blocks, in the order of the file, with the sum of the positive rates.
     */
    static Map<String, Double> injectors(File gener) throws IOException {
        Map<String, Double> out = new LinkedHashMap<String, Double>();
        try (BufferedReader r = Files.newBufferedReader(gener.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            boolean in = false;
            while ((l = r.readLine()) != null) {
                if (!in) {
                    in = l.startsWith("GENER");
                    continue;
                }
                if (l.trim().isEmpty() || l.startsWith("+++")) {
                    break;
                }
                if (l.length() < 41) {
                    continue;
                }
                String type = l.substring(35, 39).trim().toUpperCase();
                if (type.isEmpty() || type.equals("HEAT") || type.equals("DELV")) {
                    continue;
                }
                double q;
                try {
                    q = Double.parseDouble(l.substring(40, Math.min(50, l.length())).trim());
                } catch (NumberFormatException ex) {
                    continue;
                }
                if (q > 0) {
                    String name = l.substring(0, 5).trim();
                    Double old = out.get(name);
                    out.put(name, old == null ? q : old + q);
                }
            }
        }
        return out;
    }

    int indexOf(String name) {
        return names.indexOf(name.trim());
    }

    /** Sides of the block: x, y and z extent. */
    double[] sides(int i) {
        Cell c = cells.get(i);
        return new double[]{c.max[0] - c.min[0], c.max[1] - c.min[1], c.max[2] - c.min[2]};
    }

    double[] centre(int i) {
        return cells.get(i).c.clone();
    }

    /** Side of the block in plan (the larger of x and y). */
    double planSide(int i) {
        double[] s = sides(i);
        return Math.max(s[0], s[1]);
    }

    /** Largest side of the block (x, y or z). */
    double maxSide(int i) {
        double[] s = sides(i);
        return Math.max(s[0], Math.max(s[1], s[2]));
    }

    /** True when the point lies in one of the blocks. */
    boolean inside(double x, double y, double z) {
        double tol = 1e-6 * Math.max(domainMax[0] - domainMin[0], Math.max(domainMax[1] - domainMin[1], domainMax[2] - domainMin[2]));
        if (x < domainMin[0] - tol || x > domainMax[0] + tol || y < domainMin[1] - tol || y > domainMax[1] + tol
                || z < domainMin[2] - tol || z > domainMax[2] + tol) {
            return false;
        }
        for (Cell c : cells) {
            if (x < c.min[0] - tol || x > c.max[0] + tol || y < c.min[1] - tol || y > c.max[1] + tol || z < c.min[2] - tol || z > c.max[2] + tol) {
                continue;
            }
            boolean in = true;
            for (int f = 0; f < c.normal.length && in; f++) {
                double[] n = c.normal[f];
                if (n != null) {
                    double[] p = c.planePoint[f];
                    in = n[0] * (x - p[0]) + n[1] * (y - p[1]) + n[2] * (z - p[2]) <= tol;
                }
            }
            if (in) {
                return true;
            }
        }
        return false;
    }

    /** n points on a circle in plan around the centre of the block (at the height of the centre); only those inside the domain. */
    List<double[]> circle(int block, int n, double radius) {
        double[] c = cells.get(block).c;
        List<double[]> out = new ArrayList<double[]>();
        for (int k = 0; k < n; k++) {
            double a = 2.0 * Math.PI * k / n;
            add(out, c, c[0] + radius * Math.cos(a), c[1] + radius * Math.sin(a), c[2]);
        }
        return out;
    }

    /** n points evenly distributed on a sphere around the centre of the block; only those inside the domain. */
    List<double[]> sphere(int block, int n, double radius) {
        double[] c = cells.get(block).c;
        List<double[]> out = new ArrayList<double[]>();
        for (int k = 0; k < n; k++) {
            double z = 1.0 - 2.0 * (k + 0.5) / n;
            double rr = Math.sqrt(Math.max(0.0, 1.0 - z * z));
            double a = k * GOLDEN_ANGLE;
            add(out, c, c[0] + radius * rr * Math.cos(a), c[1] + radius * rr * Math.sin(a), c[2] + radius * z);
        }
        return out;
    }

    /**
     * Adds the point if it can be used. A point exactly on a face between two blocks (with flow) is moved a little towards the centre of
     * the sphere/circle: TOUGH2Path does not move it, and a path that starts on a face runs along the face with the velocity across it
     * equal to zero and can be lost at the edges of the blocks.
     */
    private void add(List<double[]> out, double[] centre, double x, double y, double z) {
        int s = classify(x, y, z);
        if (s == 0) {
            return;
        }
        if (s == 1) {
            out.add(new double[]{x, y, z});
            return;
        }
        for (int k = 1; k <= 8; k++) {
            double f = 1e-3 * k;
            double qx = x + f * (centre[0] - x), qy = y + f * (centre[1] - y), qz = z + f * (centre[2] - z);
            if (classify(qx, qy, qz) == 1) {
                out.add(new double[]{qx, qy, qz});
                return;
            }
        }
    }

    /**
     * The point is inside the domain and not on a face of the outer boundary, nor on a face between two blocks that are not connected
     * or that have no flow.
     */
    boolean allowed(double x, double y, double z) {
        return classify(x, y, z) > 0;
    }

    /** 0 = not usable, 1 = inside a block and not on a face, 2 = on a face between two blocks that are connected and have flow. */
    private int classify(double x, double y, double z) {
        double tol = 1e-6 * Math.max(domainMax[0] - domainMin[0], Math.max(domainMax[1] - domainMin[1], domainMax[2] - domainMin[2]));
        List<Integer> in = new ArrayList<Integer>();
        for (int i = 0; i < cells.size(); i++) {
            Cell c = cells.get(i);
            if (x < c.min[0] - tol || x > c.max[0] + tol || y < c.min[1] - tol || y > c.max[1] + tol || z < c.min[2] - tol || z > c.max[2] + tol) {
                continue;
            }
            boolean ok = true;
            for (int f = 0; f < c.normal.length && ok; f++) {
                ok = dist(c, f, x, y, z) <= tol;
            }
            if (ok) {
                in.add(i);
            }
        }
        if (in.isEmpty()) {
            return 0;
        }
        boolean onFace = false;
        for (int a : in) {
            Cell c = cells.get(a);
            for (int f = 0; f < c.normal.length; f++) {
                if (c.normal[f] == null || Math.abs(dist(c, f, x, y, z)) > tol) {
                    continue;
                }
                //the point is on this face: the block on the other side must be there, connected and with flow
                onFace = true;
                int other = -1;
                for (int b : in) {
                    if (b == a) {
                        continue;
                    }
                    Cell c2 = cells.get(b);
                    for (int f2 = 0; f2 < c2.normal.length && other < 0; f2++) {
                        double[] n = c.normal[f];
                        double[] n2 = c2.normal[f2];
                        if (n2 != null && Math.abs(dist(c2, f2, x, y, z)) <= tol && n[0] * n2[0] + n[1] * n2[1] + n[2] * n2[2] < -0.99) {
                            other = b;
                        }
                    }
                    if (other >= 0) {
                        break;
                    }
                }
                if (other < 0) {
                    return 0;//face of the outer boundary of the domain
                }
                long kk = key(a, other);
                if ((!allConnected && !connected.contains(kk)) || (flowing != null && !flowing.contains(kk))) {
                    return 0;//no connection or no flow through the face
                }
            }
        }
        return onFace ? 2 : 1;
    }

    private double dist(Cell c, int f, double x, double y, double z) {
        double[] n = c.normal[f];
        if (n == null) {
            return -Double.MAX_VALUE;
        }
        double[] p = c.planePoint[f];
        return n[0] * (x - p[0]) + n[1] * (y - p[1]) + n[2] * (z - p[2]);
    }
}
