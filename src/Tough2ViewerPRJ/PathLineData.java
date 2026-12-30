package Tough2ViewerPRJ;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.StringTokenizer;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;

/**
 * Pathlines (flow lines) read from a VTP file (VTK XML PolyData, ASCII) such as the ones written by TOUGH2Path:
 * the points, the lines (lists of points) and the arrays of the points (velocity, IntegrationTime, Block_id...)
 * and of the lines (ReasonForTermination). The path length along every line is computed here.
 */
final class PathLineData {

    /** An array of the file: one tuple of nc values per point (or per line). */
    static final class Array {

        final String name;
        final int nc;
        final double[] v;
        final boolean perLine;

        Array(String name, int nc, double[] v, boolean perLine) {
            this.name = name;
            this.nc = nc;
            this.v = v;
            this.perLine = perLine;
        }
    }

    final String name;
    /** Shown in the 3D scene (scene tree). */
    boolean visible = true;
    int nPoints;
    /** x, y, z of every point. */
    double[] xyz = new double[0];
    /** Points (indices) of every line, in order. */
    int[][] lines = new int[0][];
    final List<Array> arrays = new ArrayList<Array>();

    PathLineData(String name) {
        this.name = name;
    }

    int nLines() {
        return lines.length;
    }

    /**
     * Lines that can be drawn: at least two points. A path that does not leave its seed point (closed boundary, no flow) has one
     * point and Java 3D refuses a strip with fewer than two vertices.
     */
    int nDrawableLines() {
        int n = 0;
        for (int[] l : lines) {
            if (l.length >= 2) {
                n++;
            }
        }
        return n;
    }

    /** Extent x min, x max, y min, y max, z min, z max of the points. */
    double[] bounds() {
        double[] b = {1e300, -1e300, 1e300, -1e300, 1e300, -1e300};
        for (int i = 0; i < nPoints; i++) {
            for (int k = 0; k < 3; k++) {
                double v = xyz[3 * i + k];
                b[2 * k] = Math.min(b[2 * k], v);
                b[2 * k + 1] = Math.max(b[2 * k + 1], v);
            }
        }
        return b;
    }

    /**
     * Names of the quantities that can give the colour of the lines: scalars of the points, the magnitude of the vectors, scalars of
     * the lines, and the quantities computed here (path length, line number).
     */
    List<String> colorNames() {
        List<String> out = new ArrayList<String>();
        for (Array a : arrays) {
            if (a.nc == 1) {
                out.add(a.name);
            } else if (a.nc == 3) {
                out.add(a.name + " (magnitude)");
            }
        }
        out.add("PathLength");
        out.add("LineId");
        return out;
    }

    /** Value of a quantity (see colorNames) at every point, or null if this file does not have it. */
    double[] pointValues(String key) {
        if ("PathLength".equals(key)) {
            double[] r = new double[nPoints];
            for (int[] l : lines) {
                double s = 0;
                for (int j = 0; j < l.length; j++) {
                    if (j > 0) {
                        double dx = xyz[3 * l[j]] - xyz[3 * l[j - 1]], dy = xyz[3 * l[j] + 1] - xyz[3 * l[j - 1] + 1], dz = xyz[3 * l[j] + 2] - xyz[3 * l[j - 1] + 2];
                        s += Math.sqrt(dx * dx + dy * dy + dz * dz);
                    }
                    r[l[j]] = s;
                }
            }
            return r;
        }
        if ("LineId".equals(key)) {
            double[] r = new double[nPoints];
            for (int i = 0; i < lines.length; i++) {
                for (int p : lines[i]) {
                    r[p] = i;
                }
            }
            return r;
        }
        for (Array a : arrays) {
            boolean mag = a.nc == 3 && (a.name + " (magnitude)").equals(key);
            if (!(a.name.equals(key) && a.nc == 1) && !mag) {
                continue;
            }
            if (!a.perLine) {
                double[] r = new double[nPoints];
                for (int i = 0; i < nPoints; i++) {
                    r[i] = mag ? Math.sqrt(a.v[3 * i] * a.v[3 * i] + a.v[3 * i + 1] * a.v[3 * i + 1] + a.v[3 * i + 2] * a.v[3 * i + 2]) : a.v[i];
                }
                return r;
            }
            if (a.nc == 1) {//value of the line given to its points
                double[] r = new double[nPoints];
                for (int i = 0; i < lines.length && i < a.v.length; i++) {
                    for (int p : lines[i]) {
                        r[p] = a.v[i];
                    }
                }
                return r;
            }
        }
        return null;
    }

    // ------------------------------------------------------------------ reading

    /** Builds the lines from the connectivity and offsets (read in the same order as the file). */
    private static void buildLines(PathLineData d, int[] conn, int[] offs) throws IOException {
        if (offs == null || conn == null || d.nPoints == 0) {
            throw new IOException(d.name + " has no lines or no points.");
        }
        d.lines = new int[offs.length][];
        int start = 0;
        for (int i = 0; i < offs.length; i++) {
            int end = offs[i];
            if (end < start || end > conn.length) {
                throw new IOException(d.name + ": the line offsets are not valid.");
            }
            int[] l = new int[end - start];
            for (int j = 0; j < l.length; j++) {
                l[j] = conn[start + j];
                if (l[j] < 0 || l[j] >= d.nPoints) {
                    throw new IOException(d.name + ": a line refers to a point that does not exist.");
                }
            }
            d.lines[i] = l;
            start = end;
        }
    }

    private static double[] parse(String text) {
        StringTokenizer t = new StringTokenizer(text);
        double[] v = new double[t.countTokens()];
        int i = 0;
        while (t.hasMoreTokens()) {
            v[i++] = Double.parseDouble(t.nextToken());
        }
        return v;
    }

    private static int[] toInt(double[] v) {
        int[] r = new int[v.length];
        for (int i = 0; i < v.length; i++) {
            r[i] = (int) v[i];
        }
        return r;
    }

    /** Reads a VTP file: points, lines and arrays. */
    static PathLineData read(File f) throws IOException {
        PathLineData d = new PathLineData(f.getName());
        int[][] co = new int[2][];
        readInto(d, f, co);
        buildLines(d, co[0], co[1]);
        return d;
    }

    private static PathLineData readInto(PathLineData d, File f, int[][] co) throws IOException {
        InputStream in = new FileInputStream(f);
        try {
            XMLInputFactory xf = XMLInputFactory.newInstance();
            xf.setProperty(XMLInputFactory.SUPPORT_DTD, Boolean.FALSE);
            xf.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, Boolean.FALSE);
            XMLStreamReader r = xf.createXMLStreamReader(in);
            String section = "";
            boolean polyData = false;
            while (r.hasNext()) {
                int ev = r.next();
                if (ev != XMLStreamConstants.START_ELEMENT) {
                    continue;
                }
                String n = r.getLocalName();
                if (n.equals("VTKFile")) {
                    String t = r.getAttributeValue(null, "type");
                    if (t == null || !t.equals("PolyData")) {
                        throw new IOException(f.getName() + " is not a VTK PolyData file (type " + t + ").");
                    }
                    polyData = true;
                } else if (n.equals("PointData") || n.equals("CellData") || n.equals("Points") || n.equals("Verts") || n.equals("Lines")
                        || n.equals("Strips") || n.equals("Polys")) {
                    section = n;
                } else if (n.equals("DataArray")) {
                    String name = r.getAttributeValue(null, "Name");
                    String format = r.getAttributeValue(null, "format");
                    String nc = r.getAttributeValue(null, "NumberOfComponents");
                    if (format != null && !format.equalsIgnoreCase("ascii")) {
                        throw new IOException(f.getName() + " is not in ASCII format (format=" + format
                                + "). In ParaView save it with Data Mode = Ascii, or use the file written by TOUGH2Path.");
                    }
                    String text = r.getElementText();
                    if (section.equals("Verts") || section.equals("Strips") || section.equals("Polys")) {
                        continue;
                    }
                    double[] v = parse(text);
                    int comp = nc == null ? 1 : Integer.parseInt(nc.trim());
                    if (section.equals("Points")) {
                        d.xyz = v;
                        d.nPoints = v.length / 3;
                    } else if (section.equals("Lines")) {
                        if ("connectivity".equals(name)) {
                            co[0] = toInt(v);
                        } else if ("offsets".equals(name)) {
                            co[1] = toInt(v);
                        }
                    } else if ((section.equals("PointData") || section.equals("CellData")) && v.length > 0 && name != null) {
                        d.arrays.add(new Array(name, comp, v, section.equals("CellData")));
                    }
                }
            }
            r.close();
            if (!polyData) {
                throw new IOException(f.getName() + " is not a VTK file.");
            }
        } catch (XMLStreamException ex) {
            throw new IOException(f.getName() + " cannot be read: " + ex.getMessage());
        } catch (NumberFormatException ex) {
            throw new IOException(f.getName() + " has a wrong number: " + ex.getMessage());
        } finally {
            in.close();
        }
        return d;
    }

    /** Range (min, max) of a quantity over several files, or null if no file has it. */
    static double[] range(List<PathLineData> files, String key) {
        double lo = 1e300, hi = -1e300;
        boolean any = false;
        for (PathLineData d : files) {
            double[] v = d.pointValues(key);
            if (v == null) {
                continue;
            }
            for (double x : v) {
                if (!Double.isNaN(x)) {
                    lo = Math.min(lo, x);
                    hi = Math.max(hi, x);
                    any = true;
                }
            }
        }
        return any ? new double[]{lo, hi} : null;
    }

    /** Names of the quantities that every file has. */
    static List<String> commonColorNames(List<PathLineData> files) {
        Map<String, Integer> count = new LinkedHashMap<String, Integer>();
        for (PathLineData d : files) {
            for (String n : d.colorNames()) {
                Integer c = count.get(n);
                count.put(n, c == null ? 1 : c + 1);
            }
        }
        List<String> out = new ArrayList<String>();
        for (Map.Entry<String, Integer> e : count.entrySet()) {
            if (e.getValue() == files.size()) {
                out.add(e.getKey());
            }
        }
        return out;
    }
}
