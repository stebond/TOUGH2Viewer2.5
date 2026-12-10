package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generation of the ELEME and CONNE blocks of a TOUGH4 input file (fixed format) for simple grids:
 * regular 3D grid (rectilinear) and 2D radial grid (R-Z), written as the module MESHM (MeshMaker) of TOUGH2 does: names of the
 * elements, order, AHTX of the top and bottom layers, tilt of the Y axis, radii given as RADII/EQUID/LOGAR.
 * <p>
 * Element names have 5 characters, as in MeshMaker (3 characters and 2 digits); with Options.meshMaker = false: a letter for the layer
 * (A-Z, then a-z) and a 4-character index of the element in the layer.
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

    /** Characters used by MeshMaker in the names of the elements (array NA of MESHM.F). */
    private static final String ALPH = "123456789ABCDEFGHIJKLMNOPQRSTUVWXYZ";

    /**
     * Options of the generators. The defaults reproduce what the MESHM module of TOUGH2 (MeshMaker) does.
     */
    public static final class Options {

        /** Names and order of elements and connections as MeshMaker does (otherwise: layer letter + 4 digits, layer by layer). */
        public boolean meshMaker = true;
        /** AHTX (area for the heat exchange with the confining beds) in the elements of the top and bottom layers, as MeshMaker does. */
        public boolean ahtx = true;
        /** Regular grid: angle in degrees between the Y axis and the horizontal plane (BETAX = sin on Y connections, cos on Z connections). */
        public double tiltDeg = 0;
        /** Radial grid, MeshMaker order: elements written by columns (RZ2D) or by layers (RZ2DL). */
        public boolean byColumns = true;
    }

    private static String simpleName(int layer, int idx, boolean base36) {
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

    /** Name of an element of the regular grid as MeshMaker writes it (3 characters and 2 digits), or null if the grid is too large. i, j, k start from 0. */
    private static String meshMakerName3D(int i, int j, int k, int ny, int nz) {
        int a = (nz - 1) / 35 + 1;
        int b = (ny - 1) / 35 + 1;
        int nov = k / 35 + a * (j / 35) + a * b * (i / 99) + 10;
        if (nov > 35) {
            return null;
        }
        return "" + ALPH.charAt(nov - 1) + ALPH.charAt(k % 35) + ALPH.charAt(j % 35) + String.format("%2d", i % 99 + 1);
    }

    /** Name of an element of the radial grid as MeshMaker writes it; i from 1 (ring), j from 0 (layer). Null if it does not fit. */
    private static String meshMakerNameRZ(int i, int j) {
        int nov = j / 35 + 10;
        int hundreds = i / 100;
        if (nov > 35 || hundreds > 35) {
            return null;
        }
        return "" + ALPH.charAt(nov - 1) + ALPH.charAt(j % 35) + (hundreds >= 1 ? String.valueOf(ALPH.charAt(hundreds - 1)) : " ") + String.format("%2d", i % 100);
    }

    private static String material(String m) {
        m = m.trim();
        if (m.isEmpty() || m.length() > 5) {
            throw new IllegalArgumentException("Material name: 1 to 5 characters");
        }
        return m;
    }

    private static double clean(double v) {
        return Math.abs(v) < 1e-12 ? 0.0 : v;
    }

    private static String elem(String name, String mat, double vol, double ahtx, double x, double y, double z) {
        String l = EditT4Frame.put("", 0, 5, name, false, "name");
        l = EditT4Frame.put(l, 15, 20, mat, false, "material");
        l = EditT4Frame.put(l, 20, 30, fmt(vol), true, "volume");
        if (ahtx != 0) {
            l = EditT4Frame.put(l, 30, 40, fmt(ahtx), true, "AHTX");
        }
        l = EditT4Frame.put(l, 50, 60, fmt(x), true, "X");
        l = EditT4Frame.put(l, 60, 70, fmt(y), true, "Y");
        l = EditT4Frame.put(l, 70, 80, fmt(z), true, "Z");
        return l;
    }

    private static String conn(String n1, String n2, int isot, double d1, double d2, double area, Double betax) {
        String l = EditT4Frame.put("", 0, 5, n1, false, "name");
        l = EditT4Frame.put(l, 5, 10, n2, false, "name");
        l = EditT4Frame.put(l, 25, 30, String.valueOf(isot), true, "ISOT");
        l = EditT4Frame.put(l, 30, 40, fmt(d1), true, "D1");
        l = EditT4Frame.put(l, 40, 50, fmt(d2), true, "D2");
        l = EditT4Frame.put(l, 50, 60, fmt(area), true, "AREAX");
        if (betax != null) {
            l = EditT4Frame.put(l, 60, 70, fmt(clean(betax)), true, "BETAX");
        }
        return l;
    }

    /** Regular grid with the options of MeshMaker. */
    public static Result grid3D(int nx, int ny, int nz, double[] dx, double[] dy, double[] dz, double x0, double y0, double ztop, String mat) {
        return grid3D(nx, ny, nz, dx, dy, dz, x0, y0, ztop, mat, new Options());
    }

    /** Regular (rectilinear) 3D grid: nx*ny*nz elements, layers from the top (ztop) downwards. */
    public static Result grid3D(int nx, int ny, int nz, double[] dx, double[] dy, double[] dz, double x0, double y0, double ztop, String mat, Options o) {
        if (nx < 1 || ny < 1 || nz < 1) {
            throw new IllegalArgumentException("The number of elements in every direction must be at least 1");
        }
        if ((long) nx * ny * nz > MAX_ELEMENTS) {
            throw new IllegalArgumentException("Too many elements (" + ((long) nx * ny * nz) + "): at most " + MAX_ELEMENTS + " with this generator");
        }
        mat = material(mat);
        boolean mm = o.meshMaker && meshMakerName3D(nx - 1, ny - 1, nz - 1, ny, nz) != null;
        boolean b36 = !mm && (long) nx * ny > 9999;
        if (!mm && (long) nx * ny > 1679615) {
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
        double rad = Math.PI * o.tiltDeg / 180.0;
        double betaY = Math.sin(rad);
        double betaZ = Math.cos(rad);
        List<String> el = new ArrayList<String>();
        List<String> co = new ArrayList<String>();
        long total = (long) nx * ny * nz;
        for (long n = 0; n < total; n++) {
            int i, j, k;
            if (mm) {//MeshMaker: i outermost, k fastest
                i = (int) (n / ((long) ny * nz));
                j = (int) ((n / nz) % ny);
                k = (int) (n % nz);
            } else {//layer by layer
                k = (int) (n / ((long) nx * ny));
                j = (int) ((n / nx) % ny);
                i = (int) (n % nx);
            }
            String nm = name3D(mm, b36, i, j, k, nx, ny, nz);
            double top = 0;
            if (o.ahtx) {
                if (k == 0) {
                    top += dx[i] * dy[j];
                }
                if (k == nz - 1) {
                    top += dx[i] * dy[j];
                }
            }
            el.add(elem(nm, mat, dx[i] * dy[j] * dz[k], top, xc[i], yc[j], zc[k]));
            if (i < nx - 1) {
                co.add(conn(nm, name3D(mm, b36, i + 1, j, k, nx, ny, nz), 1, dx[i] / 2, dx[i + 1] / 2, dy[j] * dz[k], null));
            }
            if (j < ny - 1) {
                co.add(conn(nm, name3D(mm, b36, i, j + 1, k, nx, ny, nz), 2, dy[j] / 2, dy[j + 1] / 2, dx[i] * dz[k], mm || betaY != 0 ? Double.valueOf(betaY) : null));
            }
            if (k < nz - 1) {
                co.add(conn(nm, name3D(mm, b36, i, j, k + 1, nx, ny, nz), 3, dz[k] / 2, dz[k + 1] / 2, dx[i] * dy[j], betaZ));
            }
        }
        el.add("");
        co.add("");
        String d = "Regular 3D grid " + nx + " x " + ny + " x " + nz + (mm ? ", MeshMaker names" : o.meshMaker ? ", simple names (the grid is too large for the MeshMaker names)" : ", simple names");
        return new Result("data", el, co, d);
    }

    private static String name3D(boolean mm, boolean b36, int i, int j, int k, int nx, int ny, int nz) {
        return mm ? meshMakerName3D(i, j, k, ny, nz) : simpleName(k, i + nx * j + 1, b36);
    }

    // ------------------------------------------------------------------ radial grid
    private static double[] numbers(String[] tok, int from, String where) {
        double[] v = new double[Math.max(tok.length - from, 0)];
        for (int i = from; i < tok.length; i++) {
            try {
                v[i - from] = Double.parseDouble(tok[i].replace('d', 'e').replace('D', 'E'));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(where + ": '" + tok[i] + "' is not a number");
            }
        }
        return v;
    }

    /**
     * Radii of the interfaces of a radial grid, written as in MeshMaker: lines that start with RADII (list of radii), EQUID (n, dr: n
     * equidistant radii) or LOGAR (n, rlog [, dr]: n radii with increments that grow by a constant factor up to rlog; the first
     * increment is dr times the factor, dr is the last increment if it is not given).
     */
    public static double[] radii(String spec) {
        List<Double> rc = new ArrayList<Double>();
        String mode = null;
        for (String line : spec.split("[\\r\\n;]+")) {
            String t = line.trim();
            if (t.isEmpty()) {
                continue;
            }
            String[] tok = t.split("[,\\s]+");
            int from = 0;
            if (Character.isLetter(tok[0].charAt(0))) {
                mode = tok[0].toUpperCase();
                if (mode.length() > 5) {
                    mode = mode.substring(0, 5);
                }
                from = 1;
                if (!mode.equals("RADII") && !mode.equals("EQUID") && !mode.equals("LOGAR")) {
                    throw new IllegalArgumentException("Radii: unknown keyword '" + tok[0] + "' (use RADII, EQUID or LOGAR)");
                }
            } else if (mode == null || !mode.equals("RADII")) {
                throw new IllegalArgumentException("Radii: every line must start with RADII, EQUID or LOGAR");
            }
            double[] v = numbers(tok, from, mode);
            if (mode.equals("RADII")) {
                for (double r : v) {
                    rc.add(r);
                }
            } else if (mode.equals("EQUID")) {
                if (v.length < 2 || rc.isEmpty()) {
                    throw new IllegalArgumentException("EQUID: give n and dr after at least one radius");
                }
                int n = (int) v[0];
                if (n < 1 || v[1] <= 0 || n + rc.size() > MAX_ELEMENTS) {
                    throw new IllegalArgumentException("EQUID: n must be at least 1 and dr positive");
                }
                for (int i = 0; i < n; i++) {
                    rc.add(rc.get(rc.size() - 1) + v[1]);
                }
            } else {
                if (v.length < 2 || rc.isEmpty()) {
                    throw new IllegalArgumentException("LOGAR: give n, the last radius and (optional) dr after at least one radius");
                }
                int n = (int) v[0];
                if (n < 1 || n + rc.size() > MAX_ELEMENTS) {
                    throw new IllegalArgumentException("LOGAR: n must be at least 1");
                }
                double last = rc.get(rc.size() - 1);
                double dr = v.length > 2 ? v[2] : 0;
                if (dr == 0) {
                    if (rc.size() < 2) {
                        throw new IllegalArgumentException("LOGAR: dr is needed after a single radius");
                    }
                    dr = last - rc.get(rc.size() - 2);
                }
                if (v[1] <= last || dr <= 0) {
                    throw new IllegalArgumentException("LOGAR: the last radius must be larger than the previous one, and dr positive");
                }
                double rat = logFactor(n, (v[1] - last) / dr);
                for (int i = 0; i < n; i++) {
                    dr *= rat;
                    rc.add(rc.get(rc.size() - 1) + dr);
                }
            }
        }
        if (rc.size() < 2) {
            throw new IllegalArgumentException("Radii: at least two radii are needed");
        }
        double[] r = new double[rc.size()];
        for (int i = 0; i < r.length; i++) {
            r[i] = rc.get(i);
            if (r[i] < 0 || (i > 0 && r[i] <= r[i - 1])) {
                throw new IllegalArgumentException("Radii: they must be positive and increasing (problem at radius " + (i + 1) + ")");
            }
        }
        return r;
    }

    /** Factor x such that x + x^2 + ... + x^n = am (bisection as in RZ2D of MESHM.F). */
    private static double logFactor(int nlog, double am) {
        double an = nlog;
        double xm = am / an;
        if (xm == 1.0) {
            return xm;
        }
        double xl, xr;
        if (am > an) {
            xl = 1.0;
            xr = Math.min(Math.pow(am + 1.0, 1.0 / an), xm);
        } else {
            xl = Math.max(am / (am + 1.0), xm);
            xr = 1.0;
        }
        for (int it = 1; it <= 1000; it++) {
            xm = 0.5 * (xl + xr);
            if (xr > 2.0 * xl) {
                xm = Math.sqrt(xl * xr);
            }
            double smid = Math.abs(xm - 1.0) < 1e-12 ? nlog : xm * (Math.pow(xm, nlog) - 1.0) / (xm - 1.0);
            if (xr - xl <= xl * 1e-10) {
                return xm;
            }
            if (smid <= am) {
                xl = xm;
            }
            if (smid >= am) {
                xr = xm;
            }
        }
        throw new IllegalArgumentException("LOGAR: no increment factor found (check n, the last radius and dr)");
    }

    /**
     * Thickness of n layers as MeshMaker reads them: one value for all the layers, or n values; for the second layer on, 0 means the same
     * thickness as the previous layer and a negative value a layer of zero thickness.
     */
    public static double[] parseLayers(String text, int n) {
        String[] t = text.trim().split("[,;\\s]+");
        if (text.trim().isEmpty()) {
            throw new IllegalArgumentException("dz: no value given");
        }
        double[] v = numbers(t, 0, "dz");
        double[] h = new double[n];
        if (v.length == 1) {
            java.util.Arrays.fill(h, v[0]);
        } else if (v.length == n) {
            for (int i = 0; i < n; i++) {
                h[i] = v[i];
                if (i > 0 && h[i] == 0) {
                    h[i] = h[i - 1];
                }
                if (h[i] < 0) {
                    h[i] = 0;
                }
            }
        } else {
            throw new IllegalArgumentException("dz: give one value or exactly " + n + " values (" + v.length + " given)");
        }
        if (h[0] <= 0) {
            throw new IllegalArgumentException("dz: the first layer must have a positive thickness");
        }
        return h;
    }

    /** Radial grid with rings of thickness dr1, dr1*ratio, ... and the options of MeshMaker. */
    public static Result radial(int nr, double r0, double dr1, double ratio, int nz, double[] dz, double ztop, String mat) {
        if (nr < 1) {
            throw new IllegalArgumentException("The number of rings must be at least 1");
        }
        if (r0 < 0 || dr1 <= 0 || ratio <= 0) {
            throw new IllegalArgumentException("Inner radius >= 0, first ring thickness > 0 and growth ratio > 0 are required");
        }
        double[] rc = new double[nr + 1];
        rc[0] = r0;
        double dr = dr1;
        for (int i = 1; i <= nr; i++) {
            rc[i] = rc[i - 1] + dr;
            dr *= ratio;
            if (Double.isInfinite(rc[i]) || Double.isNaN(rc[i])) {
                throw new IllegalArgumentException("The radii are too large: reduce the growth ratio");
            }
        }
        return radial(rc, nz, dz, ztop, mat, new Options());
    }

    /**
     * Radial 2D grid (R-Z). rc are the radii of the interfaces (rc.length-1 rings), h the thickness of the nz layers from the top.
     * Volumes and areas, nodes at the middle of the rings, as in RZ2D of MESHM.F.
     */
    public static Result radial(double[] rc, int nz, double[] h, double ztop, String mat, Options o) {
        int nr = rc.length - 1;
        if (nr < 1 || nz < 1) {
            throw new IllegalArgumentException("The number of rings and of layers must be at least 1");
        }
        if ((long) nr * nz > MAX_ELEMENTS) {
            throw new IllegalArgumentException("Too many elements: at most " + MAX_ELEMENTS + " with this generator");
        }
        mat = material(mat);
        boolean mm = o.meshMaker && meshMakerNameRZ(nr, nz - 1) != null;
        boolean b36 = !mm && nr > 9999;
        double[] ring = new double[nr];//volume for a unit height, which is also the area of the top and bottom faces
        double[] half = new double[nr];
        double[] zc = new double[nz];
        for (int i = 0; i < nr; i++) {
            ring[i] = Math.PI * (rc[i + 1] + rc[i]) * (rc[i + 1] - rc[i]);
            half[i] = (rc[i + 1] - rc[i]) / 2;
        }
        double s = ztop;
        for (int j = 0; j < nz; j++) {
            zc[j] = s - h[j] / 2;
            s -= h[j];
        }
        List<String> el = new ArrayList<String>();
        List<String> co = new ArrayList<String>();
        int total = nr * nz;
        for (int n = 0; n < total; n++) {
            int i, j;
            if (mm && o.byColumns) {
                i = n / nz;
                j = n % nz;
            } else {
                j = n / nr;
                i = n % nr;
            }
            double top = 0;
            if (o.ahtx) {
                if (j == 0) {
                    top += ring[i];
                }
                if (j == nz - 1) {
                    top += ring[i];
                }
            }
            el.add(elem(nameRZ(mm, b36, i, j), mat, ring[i] * h[j], top, rc[i + 1] - half[i], 0.0, zc[j]));
            if (!mm) {
                if (i < nr - 1) {
                    co.add(conn(nameRZ(mm, b36, i, j), nameRZ(mm, b36, i + 1, j), 1, half[i], half[i + 1], 2 * Math.PI * rc[i + 1] * h[j], null));
                }
                if (j < nz - 1) {
                    co.add(conn(nameRZ(mm, b36, i, j), nameRZ(mm, b36, i, j + 1), 3, h[j] / 2, h[j + 1] / 2, ring[i], 1.0));
                }
            }
        }
        if (mm) {//MeshMaker: all the horizontal connections, then all the vertical ones
            for (int i = 1; i < nr; i++) {
                for (int j = 0; j < nz; j++) {
                    co.add(conn(nameRZ(mm, b36, i - 1, j), nameRZ(mm, b36, i, j), 1, half[i - 1], half[i], 2 * Math.PI * rc[i] * h[j], null));
                }
            }
            for (int i = 0; i < nr; i++) {
                for (int j = 1; j < nz; j++) {
                    co.add(conn(nameRZ(mm, b36, i, j - 1), nameRZ(mm, b36, i, j), 3, h[j - 1] / 2, h[j] / 2, ring[i], 1.0));
                }
            }
        }
        el.add("");
        co.add("");
        String d = "Radial 2D grid " + nr + " rings x " + nz + " layers, r from " + fmt(rc[0]) + " to " + fmt(rc[nr]) + " m"
                + (mm ? ", MeshMaker names" : o.meshMaker ? ", simple names (the grid is too large for the MeshMaker names)" : ", simple names");
        return new Result("data", el, co, d);
    }

    private static String nameRZ(boolean mm, boolean b36, int i, int j) {
        return mm ? meshMakerNameRZ(i + 1, j) : simpleName(j, i + 1, b36);
    }
}
