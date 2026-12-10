package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Convex bounding volume of a VORO2MESH grid. The volume is given as a text file (points or planes) and
 * is converted into the planes of wallsList.dat. VORO2MESH keeps the part of the domain where
 * A*x + B*y + C*z &lt; D for every plane "A B C D" (for instance "1 1 0 1400" keeps x + y &lt; 1400).
 */
final class ConvexHullWalls {

    /** Content of the file. */
    static final int POINTS_XYZ = 0;
    static final int POINTS_ID_XYZ = 1;
    static final int PLANES = 2;

    private ConvexHullWalls() {
    }

    /** Numbers of every data line (blank lines and lines starting with !, # or // are skipped). */
    static List<double[]> readNumbers(File f) throws IOException {
        List<double[]> rows = new ArrayList<double[]>();
        BufferedReader r = new BufferedReader(new FileReader(f));
        try {
            String line;
            int n = 0;
            while ((line = r.readLine()) != null) {
                n++;
                String t = line.trim();
                if (t.isEmpty() || t.startsWith("!") || t.startsWith("#") || t.startsWith("//")) {
                    continue;
                }
                String[] tok = t.split("[\\s,;]+");
                double[] v = new double[tok.length];
                try {
                    for (int i = 0; i < tok.length; i++) {
                        v[i] = Double.parseDouble(tok[i]);
                    }
                } catch (NumberFormatException ex) {
                    if (rows.isEmpty()) {
                        continue;//header line
                    }
                    throw new IOException("Line " + n + " of " + f.getName() + " is not numeric: " + t);
                }
                rows.add(v);
            }
        } finally {
            r.close();
        }
        return rows;
    }

    /** Guess of the content from the number of columns of the first data line. */
    static int guessFormat(File f) {
        try {
            List<double[]> rows = readNumbers(f);
            if (!rows.isEmpty()) {
                int c = rows.get(0).length;
                if (c == 3) {
                    return POINTS_XYZ;
                }
                if (c >= 4) {
                    return PLANES;
                }
            }
        } catch (IOException ex) {
            //the caller reads the file again and reports the error
        }
        return POINTS_XYZ;
    }

    /** Points of the file (x, y, z), or null if the file holds planes. */
    static List<double[]> points(File f, int format) throws IOException {
        if (format == PLANES) {
            return null;
        }
        int off = format == POINTS_ID_XYZ ? 1 : 0;
        List<double[]> pts = new ArrayList<double[]>();
        for (double[] v : readNumbers(f)) {
            if (v.length < off + 3) {
                throw new IOException("Every line of " + f.getName() + " needs " + (off + 3) + " numbers.");
            }
            pts.add(new double[]{v[off], v[off + 1], v[off + 2]});
        }
        return pts;
    }

    /** Planes "A B C D" for the file (read as planes or computed as the convex hull of its points). */
    static List<double[]> planes(File f, int format) throws IOException {
        if (format == PLANES) {
            List<double[]> out = new ArrayList<double[]>();
            for (double[] v : readNumbers(f)) {
                if (v.length < 4) {
                    throw new IOException("Every plane of " + f.getName() + " needs 4 numbers: A B C D.");
                }
                out.add(new double[]{v[0], v[1], v[2], v[3]});
            }
            if (out.isEmpty()) {
                throw new IOException("No plane in " + f.getName());
            }
            return out;
        }
        return hull(points(f, format));
    }

    /** Planes of the convex hull; for points with a constant z the polygon is extruded vertically. */
    static List<double[]> hull(List<double[]> pts) throws IOException {
        if (pts.size() < 3) {
            throw new IOException("At least 3 points are needed to define the bounding volume.");
        }
        double[] lo = {1e300, 1e300, 1e300}, hi = {-1e300, -1e300, -1e300};
        for (double[] p : pts) {
            for (int k = 0; k < 3; k++) {
                lo[k] = Math.min(lo[k], p[k]);
                hi[k] = Math.max(hi[k], p[k]);
            }
        }
        double scale = Math.max(hi[0] - lo[0], Math.max(hi[1] - lo[1], hi[2] - lo[2]));
        if (scale <= 0) {
            throw new IOException("All the points are equal.");
        }
        double eps = 1e-9 * scale;
        if (hi[2] - lo[2] <= eps) {
            return hull2D(pts, eps);
        }
        List<double[]> p = unique(pts, eps);
        if (p.size() > 600) {
            throw new IOException("The file has " + p.size() + " different points: give at most 600 (the vertices of the volume are enough).");
        }
        int n = p.size();
        List<double[]> planes = new ArrayList<double[]>();
        Set<String> seen = new HashSet<String>();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                for (int k = j + 1; k < n; k++) {
                    double[] a = p.get(i), b = p.get(j), c = p.get(k);
                    double[] u = {b[0] - a[0], b[1] - a[1], b[2] - a[2]};
                    double[] v = {c[0] - a[0], c[1] - a[1], c[2] - a[2]};
                    double[] nn = {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
                    double len = Math.sqrt(nn[0] * nn[0] + nn[1] * nn[1] + nn[2] * nn[2]);
                    if (len < 1e-12 * scale * scale) {
                        continue;
                    }
                    nn[0] /= len;
                    nn[1] /= len;
                    nn[2] /= len;
                    boolean pos = false, neg = false;
                    for (int m = 0; m < n && !(pos && neg); m++) {
                        double[] q = p.get(m);
                        double s = nn[0] * (q[0] - a[0]) + nn[1] * (q[1] - a[1]) + nn[2] * (q[2] - a[2]);
                        if (s > eps) {
                            pos = true;
                        } else if (s < -eps) {
                            neg = true;
                        }
                    }
                    if (pos && neg) {
                        continue;//points on both sides: not a face of the hull
                    }
                    if (!pos && !neg) {
                        throw new IOException("The points are all in one plane: give a volume, or a polygon with a constant z.");
                    }
                    if (pos) {
                        nn[0] = -nn[0];
                        nn[1] = -nn[1];
                        nn[2] = -nn[2];
                    }
                    double d = nn[0] * a[0] + nn[1] * a[1] + nn[2] * a[2];
                    String key = Math.round(nn[0] * 1e6) + "," + Math.round(nn[1] * 1e6) + "," + Math.round(nn[2] * 1e6) + "," + Math.round(d / scale * 1e6);
                    if (seen.add(key)) {
                        planes.add(new double[]{nn[0], nn[1], nn[2], d});
                    }
                }
            }
        }
        if (planes.size() < 4) {
            throw new IOException("The points do not define a volume.");
        }
        return planes;
    }

    private static List<double[]> unique(List<double[]> pts, double eps) {
        List<double[]> out = new ArrayList<double[]>();
        for (double[] q : pts) {
            boolean dup = false;
            for (double[] o : out) {
                if (Math.abs(o[0] - q[0]) <= eps && Math.abs(o[1] - q[1]) <= eps && Math.abs(o[2] - q[2]) <= eps) {
                    dup = true;
                    break;
                }
            }
            if (!dup) {
                out.add(q);
            }
        }
        return out;
    }

    /** Vertical planes of the convex polygon (x, y) of the points (monotone chain). */
    private static List<double[]> hull2D(List<double[]> pts, double eps) throws IOException {
        List<double[]> p = unique(pts, eps);
        java.util.Collections.sort(p, new java.util.Comparator<double[]>() {
            public int compare(double[] a, double[] b) {
                return a[0] != b[0] ? Double.compare(a[0], b[0]) : Double.compare(a[1], b[1]);
            }
        });
        int n = p.size();
        if (n < 3) {
            throw new IOException("At least 3 different points are needed.");
        }
        double[][] h = new double[2 * n][];
        int k = 0;
        for (int i = 0; i < n; i++) {
            while (k >= 2 && cross(h[k - 2], h[k - 1], p.get(i)) <= 0) {
                k--;
            }
            h[k++] = p.get(i);
        }
        for (int i = n - 2, t = k + 1; i >= 0; i--) {
            while (k >= t && cross(h[k - 2], h[k - 1], p.get(i)) <= 0) {
                k--;
            }
            h[k++] = p.get(i);
        }
        k--;//the first point is repeated
        if (k < 3) {
            throw new IOException("The points are on a line: they do not define an area.");
        }
        List<double[]> planes = new ArrayList<double[]>();
        for (int i = 0; i < k; i++) {//counter-clockwise polygon: the outward normal of an edge is (dy, -dx)
            double[] a = h[i], b = h[(i + 1) % k];
            double dx = b[0] - a[0], dy = b[1] - a[1];
            double len = Math.sqrt(dx * dx + dy * dy);
            double A = dy / len, B = -dx / len;
            planes.add(new double[]{A, B, 0, A * a[0] + B * a[1]});
        }
        return planes;
    }

    private static double cross(double[] o, double[] a, double[] b) {
        return (a[0] - o[0]) * (b[1] - o[1]) - (a[1] - o[1]) * (b[0] - o[0]);
    }

    /** Writes wallsList.dat: one plane "A B C D" per line (no comments: VORO2MESH does not admit them). */
    static void write(List<double[]> planes, File f) throws IOException {
        java.io.PrintWriter w = new java.io.PrintWriter(f, "US-ASCII");
        try {
            for (double[] pl : planes) {
                w.println(num(pl[0]) + " " + num(pl[1]) + " " + num(pl[2]) + " " + num(pl[3]));
            }
        } finally {
            w.close();
        }
    }

    private static String num(double v) {
        return plain(v, 10);
    }

    /** Number with the given significant digits and without trailing zeros (no exponent, -0 written as 0). */
    static String plain(double v, int digits) {
        if (v == 0 || Double.isNaN(v) || Double.isInfinite(v)) {
            return "0";
        }
        java.math.BigDecimal b = new java.math.BigDecimal(v).round(new java.math.MathContext(digits)).stripTrailingZeros();
        return b.signum() == 0 ? "0" : b.toPlainString();
    }

    /** True if the point is inside every plane (A*x + B*y + C*z &lt; D). */
    static boolean inside(List<double[]> planes, double x, double y, double z) {
        for (double[] pl : planes) {
            if (pl[0] * x + pl[1] * y + pl[2] * z > pl[3]) {
                return false;
            }
        }
        return true;
    }
}
