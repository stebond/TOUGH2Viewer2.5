package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generation of the ELEME and CONNE blocks of a TOUGH4 input file (fixed format) for simple grids:
 * regular 3D grid (rectilinear, like the XYZ option of MeshMaker) and 2D radial grid (R-Z).
 * <p>
 * Element names have 5 characters: a letter for the layer (A-Z, then a-z) and a 4-character
 * index of the element in the layer.
 */
public final class T4MeshGenerator {

    /** ELEME and CONNE data lines (without the keyword line, each list ends with a blank line). */
    public static final class Result {

        /** "data" (lines generated or read), "example" (small example of the block) or "empty". */
        public final String mode;
        public final List<String> eleme;
        public final List<String> conne;
        /** Short description of where the grid comes from. */
        public final String description;

        public Result(String mode, List<String> eleme, List<String> conne, String description) {
            this.mode = mode;
            this.eleme = eleme;
            this.conne = conne;
            this.description = description;
        }
    }

    /** Largest number of elements accepted by the generators. */
    public static final int MAX_ELEMENTS = 500000;

    private T4MeshGenerator() {
    }

    /** Number in at most 10 characters (field E10.4 of the fixed format). */
    static String fmt(double v) {
        if (v == 0) {
            return "0.0";
        }
        if (Math.abs(v) >= 1e-3 && Math.abs(v) < 1e9) {
            for (int d = 7; d >= 0; d--) {
                String plain = trim(String.format(Locale.ROOT, "%." + d + "f", v));
                if (plain.length() <= 10) {
                    return plain;
                }
            }
        }
        for (int p = 5; p >= 0; p--) {
            String s = String.format(Locale.ROOT, "%." + p + "E", v);
            if (s.length() <= 10) {
                return s;
            }
        }
        return String.format(Locale.ROOT, "%.0E", v);
    }

    private static String trim(String s) {
        if (s.indexOf('.') >= 0) {
            int e = s.length();
            while (e > 0 && s.charAt(e - 1) == '0') {
                e--;
            }
            if (e > 0 && s.charAt(e - 1) == '.') {
                e++;//keeps "5." as TOUGH examples do
            }
            s = s.substring(0, e);
        }
        return s;
    }

    /** Values of the text: one value (repeated n times) or n values separated by commas, spaces or semicolons. */
    public static double[] parseList(String text, int n, String name) {
        String[] t = text.trim().split("[,;\\s]+");
        if (text.trim().isEmpty()) {
            throw new IllegalArgumentException(name + ": no value given");
        }
        double[] v = new double[t.length];
        for (int i = 0; i < t.length; i++) {
            try {
                v[i] = Double.parseDouble(t[i].replace('d', 'e').replace('D', 'E'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(name + ": '" + t[i] + "' is not a number");
            }
            if (v[i] <= 0) {
                throw new IllegalArgumentException(name + ": the values must be positive");
            }
        }
        if (t.length == 1) {
            double[] r = new double[n];
            java.util.Arrays.fill(r, v[0]);
            return r;
        }
        if (t.length != n) {
            throw new IllegalArgumentException(name + ": give one value or exactly " + n + " values (" + t.length + " given)");
        }
        return v;
    }

    private static String name(int layer, int idx, boolean base36) {
        if (layer >= 52) {
            throw new IllegalArgumentException("Too many layers: at most 52 (the first character of the name is the layer)");
        }
        char c = layer < 26 ? (char) ('A' + layer) : (char) ('a' + layer - 26);
        String s;
        if (!base36) {
            s = String.format("%04d", idx);
        } else {
            s = Integer.toString(idx, 36).toUpperCase();
            while (s.length() < 4) {
                s = "0" + s;
            }
        }
        return c + s;
    }

    private static String material(String m) {
        m = m.trim();
        if (m.isEmpty() || m.length() > 5) {
            throw new IllegalArgumentException("Material name: 1 to 5 characters");
        }
        return m;
    }

    private static String elem(String name, String mat, double vol, double x, double y, double z) {
        String l = EditT4Frame.put("", 0, 5, name, false, "name");
        l = EditT4Frame.put(l, 15, 20, mat, false, "material");
        l = EditT4Frame.put(l, 20, 30, fmt(vol), true, "volume");
        l = EditT4Frame.put(l, 50, 60, fmt(x), true, "X");
        l = EditT4Frame.put(l, 60, 70, fmt(y), true, "Y");
        l = EditT4Frame.put(l, 70, 80, fmt(z), true, "Z");
        return l;
    }

    private static String conn(String n1, String n2, int isot, double d1, double d2, double area, boolean vertical) {
        String l = EditT4Frame.put("", 0, 5, n1, false, "name");
        l = EditT4Frame.put(l, 5, 10, n2, false, "name");
        l = EditT4Frame.put(l, 25, 30, String.valueOf(isot), true, "ISOT");
        l = EditT4Frame.put(l, 30, 40, fmt(d1), true, "D1");
        l = EditT4Frame.put(l, 40, 50, fmt(d2), true, "D2");
        l = EditT4Frame.put(l, 50, 60, fmt(area), true, "AREAX");
        if (vertical) {
            l = EditT4Frame.put(l, 60, 70, "1.0", true, "BETAX");//the second element is below the first one
        }
        return l;
    }

    /** Regular (rectilinear) 3D grid: nx*ny*nz elements, layers from the top (ztop) downwards. */
    public static Result grid3D(int nx, int ny, int nz, double[] dx, double[] dy, double[] dz, double x0, double y0, double ztop, String mat) {
        if (nx < 1 || ny < 1 || nz < 1) {
            throw new IllegalArgumentException("The number of elements in every direction must be at least 1");
        }
        if ((long) nx * ny * nz > MAX_ELEMENTS) {
            throw new IllegalArgumentException("Too many elements (" + ((long) nx * ny * nz) + "): at most " + MAX_ELEMENTS + " with this generator");
        }
        mat = material(mat);
        boolean b36 = (long) nx * ny > 9999;
        if ((long) nx * ny > 1679615) {
            throw new IllegalArgumentException("Too many elements in a layer");
        }
        double[] xc = new double[nx];
        double[] yc = new double[ny];
        double[] zc = new double[nz];
        double s = x0;
        for (int i = 0; i < nx; i++) {
            xc[i] = s + dx[i] / 2;
            s += dx[i];
        }
        s = y0;
        for (int i = 0; i < ny; i++) {
            yc[i] = s + dy[i] / 2;
            s += dy[i];
        }
        s = ztop;
        for (int i = 0; i < nz; i++) {
            zc[i] = s - dz[i] / 2;
            s -= dz[i];
        }
        List<String> el = new ArrayList<String>();
        List<String> co = new ArrayList<String>();
        for (int k = 0; k < nz; k++) {
            for (int j = 0; j < ny; j++) {
                for (int i = 0; i < nx; i++) {
                    String n = name(k, i + nx * j + 1, b36);
                    el.add(elem(n, mat, dx[i] * dy[j] * dz[k], xc[i], yc[j], zc[k]));
                    if (i < nx - 1) {
                        co.add(conn(n, name(k, i + 1 + nx * j + 1, b36), 1, dx[i] / 2, dx[i + 1] / 2, dy[j] * dz[k], false));
                    }
                    if (j < ny - 1) {
                        co.add(conn(n, name(k, i + nx * (j + 1) + 1, b36), 2, dy[j] / 2, dy[j + 1] / 2, dx[i] * dz[k], false));
                    }
                    if (k < nz - 1) {
                        co.add(conn(n, name(k + 1, i + nx * j + 1, b36), 3, dz[k] / 2, dz[k + 1] / 2, dx[i] * dy[j], true));
                    }
                }
            }
        }
        el.add("");
        co.add("");
        return new Result("data", el, co, "Regular 3D grid " + nx + " x " + ny + " x " + nz);
    }

    /** Radial 2D grid (R-Z): nr rings (thickness dr1, dr1*ratio, ...) from the radius r0, nz layers from the top. */
    public static Result radial(int nr, double r0, double dr1, double ratio, int nz, double[] dz, double ztop, String mat) {
        if (nr < 1 || nz < 1) {
            throw new IllegalArgumentException("The number of rings and of layers must be at least 1");
        }
        if ((long) nr * nz > MAX_ELEMENTS) {
            throw new IllegalArgumentException("Too many elements: at most " + MAX_ELEMENTS + " with this generator");
        }
        if (r0 < 0 || dr1 <= 0 || ratio <= 0) {
            throw new IllegalArgumentException("Inner radius >= 0, first ring thickness > 0 and growth ratio > 0 are required");
        }
        mat = material(mat);
        boolean b36 = nr > 9999;
        double[] rin = new double[nr];
        double[] rout = new double[nr];
        double r = r0;
        double dr = dr1;
        for (int i = 0; i < nr; i++) {
            rin[i] = r;
            r += dr;
            rout[i] = r;
            dr *= ratio;
            if (Double.isInfinite(r) || Double.isNaN(r)) {
                throw new IllegalArgumentException("The radii are too large: reduce the growth ratio");
            }
        }
        double[] zc = new double[nz];
        double s = ztop;
        for (int i = 0; i < nz; i++) {
            zc[i] = s - dz[i] / 2;
            s -= dz[i];
        }
        List<String> el = new ArrayList<String>();
        List<String> co = new ArrayList<String>();
        for (int k = 0; k < nz; k++) {
            for (int i = 0; i < nr; i++) {
                String n = name(k, i + 1, b36);
                double ring = Math.PI * (rout[i] * rout[i] - rin[i] * rin[i]);
                el.add(elem(n, mat, ring * dz[k], (rin[i] + rout[i]) / 2, 0.0, zc[k]));
                if (i < nr - 1) {
                    co.add(conn(n, name(k, i + 2, b36), 1, (rout[i] - rin[i]) / 2, (rout[i + 1] - rin[i + 1]) / 2, 2 * Math.PI * rout[i] * dz[k], false));
                }
                if (k < nz - 1) {
                    co.add(conn(n, name(k + 1, i + 1, b36), 3, dz[k] / 2, dz[k + 1] / 2, ring, true));
                }
            }
        }
        el.add("");
        co.add("");
        return new Result("data", el, co, "Radial 2D grid " + nr + " rings x " + nz + " layers");
    }
}
