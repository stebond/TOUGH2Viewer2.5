package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Refinement points around parallel horizontal wells in the point file of a regular grid, for VORO2MESH (in.dat with the rock type
 * in the 5th column, read_rocktype=1). The wells are made here, from the parameters: they do not need the well mesh generator.
 * <p>
 * For every well:
 * <ol>
 * <li>a point on the axis at the centre of each section of the well (rock type {@link Params#wellRock}) and rings of points around
 * it, from the radius of the well up to the thickness of the layer, with a constant ratio between the radii; the inner rings are
 * the pipe (rock type {@link Params#pipeRock}), the outer ones take the rock type of the grid;</li>
 * <li>vertical columns of points (same z levels and rock types as the grid columns) at distances from the well that grow
 * geometrically up to the nearest grid column on each side; every column has the same sections along the well, plus the graded
 * ones beyond its ends, then the grid positions;</li>
 * <li>columns on the axis (above and below the well) and an end cap at both ends.</li>
 * </ol>
 * The sections of the well (and the graded ones beyond its ends) are also repeated at every grid position across the well.
 * The wells are parallel to Y, or to X when {@link Params#alongX} is set (the two coordinates are swapped while computing).
 */
public final class WellRefine {

    /** Receives the messages. */
    public interface Log {
        void log(String s);
    }

    /** Settings of the refinement. */
    public static final class Params {
        public int wellRock = 101;
        public int pipeRock = 110;
        /** wells parallel to X (default: parallel to Y) */
        public boolean alongX = false;
        /** positions of the wells across their axis (x when the wells are parallel to Y), m */
        public double[] positions = {0};
        /** start and end of the wells along their axis, m */
        public double wellStart = -800;
        public double wellEnd = 800;
        /** length of a section of the well (one block of the well), m */
        public double sectionLength = 100;
        /** elevation of the axis of the wells, m */
        public double z = 0;
        /** radius of the first ring (the pipe), m */
        public double ringFirst = 0.2;
        /** ratio between the radii of two consecutive rings */
        public double ringRatio = Math.pow(10, 1.0 / 3.0);
        /** number of rings that are pipe (inner rings); the others take the rock type of the grid */
        public int pipeRings = 3;
        /** largest radius of the rings: the thickness of the layer of the well, m */
        public double ringMax = 10.0;
        /** points of every ring (equally spaced around the well, the first one horizontal) */
        public int pointsPerRing = 6;
        /** target ratio between consecutive distances of the lateral columns */
        public double columnRatio = 1.73;
        /** distances beyond the ends of the well, as fractions of the gap to the first grid line */
        public double[] endFractions = {0.2, 0.4, 0.7};
        /** repeat the sections of the well at every grid position across the well */
        public boolean repeatAtGrid = true;
    }

    /** Extent of the points of a file. */
    public static final class GridInfo {
        public double[] min = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
        public double[] max = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        public int points;
        public int wellPoints;
    }

    /** The points made (x, y, z, rock type), in the coordinates of the file. */
    public static final class Model {
        public Params par;
        public List<double[]> wells = new ArrayList<double[]>();
        public List<double[]> pipes = new ArrayList<double[]>();
        public List<double[]> grid = new ArrayList<double[]>();
        public List<double[]> added = new ArrayList<double[]>();
        public int removedDuplicates;
        public int ignoredWellPoints;
        /** radii of the rings, m */
        public double[] radii = new double[0];
        /** positions of the sections of the well along its axis */
        public double[] sections = new double[0];

        public int total() {
            return wells.size() + pipes.size() + grid.size() + added.size();
        }
    }

    private WellRefine() {
    }

    // ------------------------------------------------------------------ reading and writing

    private static List<double[]> read(File f) throws IOException {
        List<double[]> r = new ArrayList<double[]>();
        BufferedReader br = new BufferedReader(new FileReader(f));
        try {
            String s;
            boolean first = true;
            while ((s = br.readLine()) != null) {
                s = s.trim();
                if (s.isEmpty()) {
                    continue;
                }
                String[] t = s.split("[\\s,;]+");
                if (first) {
                    first = false;
                    try {
                        Double.parseDouble(t[0]);
                    } catch (NumberFormatException ex) {
                        continue;//header line
                    }
                }
                if (t.length < 5) {
                    throw new IOException("The file needs the rock type (id x y z rock): " + s);
                }
                r.add(new double[]{Double.parseDouble(t[1]), Double.parseDouble(t[2]), Double.parseDouble(t[3]), Double.parseDouble(t[4])});
            }
        } finally {
            br.close();
        }
        return r;
    }

    private static String num(double v) {
        if (v == 0) {
            return "0";
        }
        return new BigDecimal(v).round(new MathContext(10)).stripTrailingZeros().toPlainString();
    }

    /** Reads the extent of the points of {@code f} (the points of wells and pipes are counted apart). */
    public static GridInfo scan(File f, Params par) throws IOException {
        GridInfo g = new GridInfo();
        for (double[] p : read(f)) {
            int rk = (int) Math.round(p[3]);
            if (rk == par.wellRock || rk == par.pipeRock) {
                g.wellPoints++;
                continue;
            }
            g.points++;
            for (int k = 0; k < 3; k++) {
                g.min[k] = Math.min(g.min[k], p[k]);
                g.max[k] = Math.max(g.max[k], p[k]);
            }
        }
        return g;
    }

    /** Writes in.dat: the wells, the pipes, the grid and the new points (the ids start from 0). */
    public static void write(Model m, File out) throws IOException {
        PrintWriter w = new PrintWriter(out, "US-ASCII");
        int id = 0;
        try {
            w.println("ID X Y Z ROCKTYPE");
            for (List<double[]> src : Arrays.asList(m.wells, m.pipes, m.grid, m.added)) {
                for (double[] p : src) {
                    w.println(id++ + " " + num(p[0]) + " " + num(p[1]) + " " + num(p[2]) + " " + String.format(Locale.ROOT, "%.1f", p[3]));
                }
            }
        } finally {
            w.close();
        }
    }

    /**
     * Writes the files of the wells (1_well.txt, 2_well.txt, ...): the first line "x y z", then the start and the end of the well.
     * They are the files that TOUGH2Viewer reads for the wells.
     */
    public static void writeWellFiles(Model m, File dir) throws IOException {
        Params par = m.par;
        for (int k = 0; k < par.positions.length; k++) {
            double a = par.positions[k];
            double[] s = par.alongX ? new double[]{par.wellStart, a, par.z} : new double[]{a, par.wellStart, par.z};
            double[] e = par.alongX ? new double[]{par.wellEnd, a, par.z} : new double[]{a, par.wellEnd, par.z};
            PrintWriter w = new PrintWriter(new File(dir, (k + 1) + "_well.txt"), "US-ASCII");
            try {
                w.println("x y z");
                w.println(num(s[0]) + " " + num(s[1]) + " " + num(s[2]));
                w.println(num(e[0]) + " " + num(e[1]) + " " + num(e[2]));
            } finally {
                w.close();
            }
        }
    }

    // ------------------------------------------------------------------ helpers

    private static long boxKey(int ix, int iy, int iz) {
        return ((long) (ix & 0x1FFFFF) << 42) | ((long) (iy & 0x1FFFFF) << 21) | (iz & 0x1FFFFF);
    }

    private static double[] sorted(java.util.Collection<Double> c) {
        double[] a = new double[c.size()];
        int i = 0;
        for (Double d : c) {
            a[i++] = d;
        }
        Arrays.sort(a);
        return a;
    }

    private static double min(double[] a) {
        double m = Double.MAX_VALUE;
        for (double v : a) {
            m = Math.min(m, v);
        }
        return m;
    }

    private static double max(double[] a) {
        double m = -Double.MAX_VALUE;
        for (double v : a) {
            m = Math.max(m, v);
        }
        return m;
    }

    private static double[] concat(double[] a, double[] b, double[] c) {
        double[] r = new double[a.length + b.length + c.length];
        System.arraycopy(a, 0, r, 0, a.length);
        System.arraycopy(b, 0, r, a.length, b.length);
        System.arraycopy(c, 0, r, a.length + b.length, c.length);
        return r;
    }

    /** grid positions along the well beyond [ymin, ymax] (half a section away) */
    private static double[] far(double[] yGrid, double ymin, double ymax, double dy) {
        List<Double> l = new ArrayList<Double>();
        for (double y : yGrid) {
            if (y > ymax + 0.5 * dy || y < ymin - 0.5 * dy) {
                l.add(y);
            }
        }
        return sorted(l);
    }

    private static void put(Map<Long, List<double[]>> box, double[] p) {
        long k = boxKey((int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2]));
        List<double[]> l = box.get(k);
        if (l == null) {
            l = new ArrayList<double[]>(2);
            box.put(k, l);
        }
        l.add(p);
    }

    /** Positions of {@code n} wells {@code spacing} metres apart, centred on {@code centre}. */
    public static double[] positions(int n, double centre, double spacing) {
        double[] o = new double[n];
        for (int i = 0; i < n; i++) {
            o[i] = centre + (i - (n - 1) / 2.0) * spacing;
        }
        return o;
    }

    /** Radii of the rings of the settings. */
    public static double[] radii(Params par) {
        List<Double> r = new ArrayList<Double>();
        if (par.ringFirst > 0 && par.ringRatio > 1.0) {
            for (double x = par.ringFirst; x <= par.ringMax + 1e-9 && r.size() < 200; x *= par.ringRatio) {
                r.add(x);
            }
        }
        double[] a = new double[r.size()];
        for (int i = 0; i < a.length; i++) {
            a[i] = r.get(i);
        }
        return a;
    }

    // ------------------------------------------------------------------ main

    /** Reads the grid {@code in} and makes the wells and the refinement points (nothing is written). */
    public static Model build(File in, Params par, Log log) throws IOException {
        if (par.positions.length == 0) {
            throw new IOException("There is no well.");
        }
        if (par.wellEnd <= par.wellStart || par.sectionLength <= 0) {
            throw new IOException("The well needs an end after its start and a positive section length.");
        }
        if (par.ringFirst <= 0 || par.ringRatio <= 1.0 || par.pointsPerRing < 3) {
            throw new IOException("Rings: the first radius must be positive, the ratio larger than 1 and at least 3 points per ring.");
        }
        double[] radii = radii(par);
        if (radii.length == 0) {
            throw new IOException("The largest radius of the rings is smaller than the first radius.");
        }
        final int nPipe = Math.max(0, Math.min(par.pipeRings, radii.length));
        List<double[]> all = read(in);
        final boolean sw = par.alongX;
        List<double[]> grid = new ArrayList<double[]>();
        int ignored = 0;
        for (double[] p : all) {
            int rk = (int) Math.round(p[3]);
            if (rk == par.wellRock || rk == par.pipeRock) {
                ignored++;
                continue;
            }
            grid.add(sw ? new double[]{p[1], p[0], p[2], p[3]} : p.clone());
        }
        if (grid.isEmpty()) {
            throw new IOException("The file has no grid points.");
        }
        if (ignored > 0) {
            log.log(ignored + " points of wells and pipes (rock types " + par.wellRock + " and " + par.pipeRock + ") of the file are replaced by the new wells.\n");
        }
        final double z0 = par.z;
        int nSec = Math.max(1, (int) Math.round((par.wellEnd - par.wellStart) / par.sectionLength));
        final double dy = (par.wellEnd - par.wellStart) / nSec;
        double[] ys = new double[nSec];
        for (int i = 0; i < nSec; i++) {
            ys[i] = par.wellStart + (i + 0.5) * dy;
        }
        final double yEnd = ys[nSec - 1];
        final double rLast = radii[radii.length - 1];
        log.log(String.format(Locale.ROOT, "Wells: %d, %d sections of %.4g m; rings: %d radii from %.4g to %.4g m (%d pipe rings), %d points per ring\n",
                par.positions.length, nSec, dy, radii.length, radii[0], rLast, nPipe, par.pointsPerRing));

        // the grid
        final Map<Long, List<double[]>> cols = new HashMap<Long, List<double[]>>();
        final TreeMap<Long, TreeSet<Long>> xmap = new TreeMap<Long, TreeSet<Long>>();
        TreeSet<Double> ygs = new TreeSet<Double>();
        for (double[] p : grid) {
            long kx = Math.round(p[0]);
            long ky = Math.round(p[1]);
            long key = (kx << 32) ^ (ky & 0xFFFFFFFFL);
            List<double[]> l = cols.get(key);
            if (l == null) {
                l = new ArrayList<double[]>();
                cols.put(key, l);
            }
            l.add(new double[]{p[2], p[3]});
            TreeSet<Long> t = xmap.get(kx);
            if (t == null) {
                t = new TreeSet<Long>();
                xmap.put(kx, t);
            }
            t.add(ky);
            ygs.add((double) ky);
        }
        final double[] xAll = new double[xmap.size()];
        int ix = 0;
        for (Long k : xmap.keySet()) {
            xAll[ix++] = k;
        }
        final double[] yGrid = sorted(ygs);
        if (xAll.length < 2 || yGrid.length < 2) {
            throw new IOException("The grid needs at least two columns along both axes.");
        }

        class Col {
            List<double[]> at(double x, double y) {
                long best = xmap.firstKey();
                double bd = Double.MAX_VALUE;
                for (double xa : xAll) {
                    double dd = Math.abs(xa - x);
                    if (dd < bd) {
                        bd = dd;
                        best = (long) xa;
                    }
                }
                long by = 0;
                bd = Double.MAX_VALUE;
                for (Long ky : xmap.get(best)) {
                    double dd = Math.abs(ky - y);
                    if (dd < bd) {
                        bd = dd;
                        by = ky;
                    }
                }
                return cols.get((best << 32) ^ (by & 0xFFFFFFFFL));
            }
        }
        final Col col = new Col();

        // positions along the well: its sections, the graded ones beyond its ends
        double gap = Double.NaN;
        for (double y : yGrid) {
            if (y > yEnd + 0.5 * dy) {
                gap = y - yEnd;
                break;
            }
        }
        if (Double.isNaN(gap)) {
            gap = 5 * dy;
        }
        double[] yExt = new double[2 * par.endFractions.length];
        for (int i = 0; i < par.endFractions.length; i++) {
            yExt[i] = ys[0] - gap * par.endFractions[i];
            yExt[par.endFractions.length + i] = yEnd + gap * par.endFractions[i];
        }
        double[] yFine = concat(ys, yExt, new double[0]);

        double[] ang = new double[par.pointsPerRing];
        for (int j = 0; j < ang.length; j++) {
            ang[j] = 2 * Math.PI * j / ang.length;
        }

        Model m = new Model();
        m.par = par;
        m.radii = radii;
        m.sections = ys;
        m.ignoredWellPoints = ignored;

        // wells and pipes
        for (double xw : par.positions) {
            for (double y : ys) {
                m.wells.add(new double[]{xw, y, z0, par.wellRock});
            }
            for (int k = 0; k < nPipe; k++) {
                for (double y : ys) {
                    for (double th : ang) {
                        m.pipes.add(new double[]{xw + radii[k] * Math.cos(th), y, z0 - radii[k] * Math.sin(th), par.pipeRock});
                    }
                }
            }
        }

        // refinement points
        final List<double[]> pts = new ArrayList<double[]>();
        final List<Boolean> toAssign = new ArrayList<Boolean>();

        for (double xw : par.positions) {
            for (int k = nPipe; k < radii.length; k++) {
                for (double y : ys) {
                    for (double th : ang) {
                        pts.add(new double[]{xw + radii[k] * Math.cos(th), y, z0 - radii[k] * Math.sin(th), 0});
                        toAssign.add(true);
                    }
                }
            }
            for (int sg = -1; sg <= 1; sg += 2) {
                double yc = sg > 0 ? yEnd + dy : ys[0] - dy;
                pts.add(new double[]{xw, yc, z0, 0});
                toAssign.add(true);
                for (int k = nPipe; k < radii.length; k++) {
                    for (double th : ang) {
                        pts.add(new double[]{xw + radii[k] * Math.cos(th), yc, z0 - radii[k] * Math.sin(th), 0});
                        toAssign.add(true);
                    }
                }
            }
            // columns above and below the well
            for (double y : concat(ys, yExt, far(yGrid, min(yExt), max(yExt), dy))) {
                for (double[] zr : col.at(xw, y)) {
                    if (Math.abs(zr[0] - z0) < 1.0) {
                        continue;
                    }
                    pts.add(new double[]{xw, y, zr[0], zr[1]});
                    toAssign.add(false);
                }
            }
            // lateral columns on each side, up to the nearest grid column
            for (int sg = -1; sg <= 1; sg += 2) {
                double dist = Double.MAX_VALUE;
                for (double xa : xAll) {
                    if ((xa - xw) * sg > 1.0) {
                        dist = Math.min(dist, Math.abs(xa - xw));
                    }
                }
                if (dist == Double.MAX_VALUE) {
                    continue;
                }
                int nCol = Math.max(0, (int) Math.rint(Math.log(dist / rLast) / Math.log(par.columnRatio)) - 1);
                double qc = Math.pow(dist / rLast, 1.0 / (nCol + 1));
                double[] yy = concat(yFine, far(yGrid, min(yFine), max(yFine), dy), new double[0]);
                for (int k = 0; k < nCol; k++) {
                    double x = xw + sg * rLast * Math.pow(qc, k + 1);
                    for (double y : yy) {
                        for (double[] zr : col.at(x, y)) {
                            pts.add(new double[]{x, y, zr[0], zr[1]});
                            toAssign.add(false);
                        }
                    }
                }
                log.log(String.format(Locale.ROOT, "Well at %.1f, side %+d: nearest grid column at %.0f m, %d lateral columns\n", xw, sg, dist, nCol));
            }
        }
        if (par.repeatAtGrid) {
            int nExtra = 0;
            for (double xg : xAll) {
                TreeSet<Long> kys = xmap.get((long) xg);
                for (double y : yFine) {
                    boolean has = false;
                    for (Long ky : kys) {
                        if (Math.abs(ky - y) < 1.0) {
                            has = true;
                            break;
                        }
                    }
                    if (has) {
                        continue;
                    }
                    for (double[] zr : col.at(xg, y)) {
                        pts.add(new double[]{xg, y, zr[0], zr[1]});
                        toAssign.add(false);
                    }
                    nExtra++;
                }
            }
            log.log("Sections of the wells repeated at the " + xAll.length + " grid positions: " + nExtra + " columns\n");
        }

        // rock type of the ring points: that of the nearest grid point
        for (int i = 0; i < pts.size(); i++) {
            if (!toAssign.get(i)) {
                continue;
            }
            double[] p = pts.get(i);
            double bd = Double.MAX_VALUE;
            double rk = 0;
            for (double[] g : grid) {
                double dx = g[0] - p[0];
                double dyy = g[1] - p[1];
                double dz = g[2] - p[2];
                double dd = dx * dx + dyy * dyy + dz * dz;
                if (dd < bd) {
                    bd = dd;
                    rk = g[3];
                }
            }
            p[3] = rk;
        }

        // remove points closer than 0.5 m to a point already present
        Map<Long, List<double[]>> box = new HashMap<Long, List<double[]>>();
        for (List<double[]> src : Arrays.asList(m.wells, m.pipes, grid)) {
            for (double[] p : src) {
                put(box, p);
            }
        }
        for (double[] p : pts) {
            int bx = (int) Math.floor(p[0]);
            int by = (int) Math.floor(p[1]);
            int bz = (int) Math.floor(p[2]);
            boolean close = false;
            for (int a = -1; a <= 1 && !close; a++) {
                for (int b = -1; b <= 1 && !close; b++) {
                    for (int c = -1; c <= 1 && !close; c++) {
                        List<double[]> l = box.get(boxKey(bx + a, by + b, bz + c));
                        if (l == null) {
                            continue;
                        }
                        for (double[] o : l) {
                            double dx = o[0] - p[0];
                            double dyy = o[1] - p[1];
                            double dz = o[2] - p[2];
                            if (dx * dx + dyy * dyy + dz * dz < 0.25) {
                                close = true;
                                break;
                            }
                        }
                    }
                }
            }
            if (close) {
                m.removedDuplicates++;
                continue;
            }
            put(box, p);
            m.added.add(p);
        }
        m.grid = grid;
        if (sw) {//back to the coordinates of the file
            for (List<double[]> src : Arrays.asList(m.wells, m.pipes, m.grid, m.added)) {
                for (double[] p : src) {
                    double t = p[0];
                    p[0] = p[1];
                    p[1] = t;
                }
            }
        }
        log.log("New points: " + m.added.size() + " (" + m.removedDuplicates + " duplicates removed); wells " + m.wells.size() + ", pipe "
                + m.pipes.size() + ", grid " + m.grid.size() + "; total " + m.total() + " points\n");
        return m;
    }
}
