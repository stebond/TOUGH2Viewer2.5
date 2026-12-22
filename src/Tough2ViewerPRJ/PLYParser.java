package Tough2ViewerPRJ;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.StringTokenizer;
import org.apache.commons.math3.geometry.euclidean.threed.Vector3D;

/**
 * Parser for PLY files: ascii, binary_little_endian and binary_big_endian. All the elements and properties of the header are
 * understood (any number of elements, scalar and list properties, all the types of the format), but only the positions of the
 * vertices (x, y, z) and the faces (list vertex_indices or vertex_index) are kept: normals, colors, scalars and other elements
 * are skipped. This reads the files of the isosurfaces exported by TOUGH2Viewer too.
 *
 * @author stefano.bondua
 */
public class PLYParser {

    private Vector3D[] vertices = new Vector3D[0];
    private int[][] faces = new int[0][];

    private static final class Prop {

        String name;
        String type;//type of the value (or of the items of a list)
        boolean list = false;
        String countType;//list only
    }

    private static final class Elem {

        String name;
        int count;
        final List<Prop> props = new ArrayList<Prop>();
    }

    /** Source of numbers: ascii (words) or binary. */
    private interface Source {

        double read(String type) throws IOException, ParseException;
    }

    /**
     * @param stream stream to parse (closing it remains caller responsibility)
     * @exception IOException if stream cannot be read
     * @exception ParseException if stream content cannot be parsed
     */
    public PLYParser(final InputStream stream) throws IOException, ParseException {
        final BufferedInputStream in = new BufferedInputStream(stream, 1 << 16);
        String line = readHeaderLine(in);
        if (line == null || !line.trim().equals("ply")) {
            throw new ParseException("not a PLY file", 0);
        }
        String format = null;
        List<Elem> elems = new ArrayList<Elem>();
        while (true) {
            line = readHeaderLine(in);
            if (line == null) {
                throw new EOFException("end_header not found");
            }
            StringTokenizer st = new StringTokenizer(line);
            if (!st.hasMoreTokens()) {
                continue;
            }
            String key = st.nextToken();
            if (key.equals("end_header")) {
                break;
            } else if (key.equals("format")) {
                format = st.hasMoreTokens() ? st.nextToken() : null;
            } else if (key.equals("element")) {
                if (st.countTokens() != 2) {
                    throw new ParseException("unable to parse line: " + line, 0);
                }
                Elem e = new Elem();
                e.name = st.nextToken();
                try {
                    e.count = Integer.parseInt(st.nextToken());
                } catch (NumberFormatException ex) {
                    throw new ParseException("unable to parse line: " + line, 0);
                }
                elems.add(e);
            } else if (key.equals("property")) {
                if (elems.isEmpty()) {
                    throw new ParseException("property outside an element: " + line, 0);
                }
                Prop p = new Prop();
                String t = st.hasMoreTokens() ? st.nextToken() : "";
                if (t.equals("list")) {
                    if (st.countTokens() != 3) {
                        throw new ParseException("unable to parse line: " + line, 0);
                    }
                    p.list = true;
                    p.countType = st.nextToken();
                    p.type = st.nextToken();
                    p.name = st.nextToken();
                } else {
                    if (st.countTokens() != 1) {
                        throw new ParseException("unable to parse line: " + line, 0);
                    }
                    p.type = t;
                    p.name = st.nextToken();
                }
                if (size(p.type) == 0 || (p.list && size(p.countType) == 0)) {
                    throw new ParseException("unknown type in line: " + line, 0);
                }
                elems.get(elems.size() - 1).props.add(p);
            }
            //comment, obj_info and other lines are ignored
        }
        final Source src;
        if ("ascii".equals(format)) {
            src = new AsciiSource(new BufferedReader(new InputStreamReader(in, "ISO-8859-1"), 1 << 16));
        } else if ("binary_little_endian".equals(format)) {
            src = new BinarySource(in, true);
        } else if ("binary_big_endian".equals(format)) {
            src = new BinarySource(in, false);
        } else {
            throw new ParseException("unknown format of the PLY file: " + format, 0);
        }
        boolean haveVertices = false;
        for (Elem e : elems) {
            boolean isVertex = e.name.equals("vertex");
            boolean isFace = e.name.equals("face");
            int ix = -1, iy = -1, iz = -1, iface = -1;
            for (int i = 0; i < e.props.size(); i++) {
                String n = e.props.get(i).name;
                if (isVertex && n.equals("x")) {
                    ix = i;
                } else if (isVertex && n.equals("y")) {
                    iy = i;
                } else if (isVertex && n.equals("z")) {
                    iz = i;
                } else if (isFace && e.props.get(i).list && (n.equals("vertex_indices") || n.equals("vertex_index"))) {
                    iface = i;
                }
            }
            if (isVertex) {
                if (ix < 0 || iy < 0 || iz < 0) {
                    throw new ParseException("the vertices have no x, y, z", 0);
                }
                haveVertices = true;
                vertices = new Vector3D[e.count];
            } else if (isFace) {
                faces = new int[e.count][];
            }
            double[] v = new double[e.props.size()];
            for (int r = 0; r < e.count; r++) {
                for (int i = 0; i < e.props.size(); i++) {
                    Prop p = e.props.get(i);
                    if (!p.list) {
                        v[i] = src.read(p.type);
                    } else {
                        int n = (int) src.read(p.countType);
                        int[] items = (isFace && i == iface) ? new int[n] : null;
                        for (int k = 0; k < n; k++) {
                            double d = src.read(p.type);
                            if (items != null) {
                                items[k] = (int) d;
                            }
                        }
                        if (items != null) {
                            faces[r] = items;
                        }
                    }
                }
                if (isVertex) {
                    vertices[r] = new Vector3D(v[ix], v[iy], v[iz]);
                }
            }
        }
        if (!haveVertices) {
            throw new ParseException("the PLY file has no vertices", 0);
        }
        for (int i = 0; i < faces.length; i++) {
            if (faces[i] == null) {
                faces[i] = new int[0];
            }
            for (int k : faces[i]) {
                if (k < 0 || k >= vertices.length) {
                    throw new ParseException("face " + i + " uses a vertex that does not exist", 0);
                }
            }
        }
    }

    /** Line of the header (up to \n, without \r); null at the end of the stream. */
    private static String readHeaderLine(InputStream in) throws IOException {
        StringBuilder sb = new StringBuilder();
        int c;
        while ((c = in.read()) >= 0) {
            if (c == '\n') {
                return sb.toString();
            }
            if (c != '\r') {
                sb.append((char) c);
            }
            if (sb.length() > 100000) {
                throw new IOException("the header of the PLY file is not valid");
            }
        }
        return sb.length() > 0 ? sb.toString() : null;
    }

    /** Size in bytes of a type of the PLY format (0 = unknown type). */
    private static int size(String type) {
        if (type.equals("char") || type.equals("uchar") || type.equals("int8") || type.equals("uint8")) {
            return 1;
        } else if (type.equals("short") || type.equals("ushort") || type.equals("int16") || type.equals("uint16")) {
            return 2;
        } else if (type.equals("int") || type.equals("uint") || type.equals("int32") || type.equals("uint32")
                || type.equals("float") || type.equals("float32")) {
            return 4;
        } else if (type.equals("double") || type.equals("float64")) {
            return 8;
        }
        return 0;
    }

    private static final class AsciiSource implements Source {

        private final BufferedReader br;
        private StringTokenizer st = null;

        AsciiSource(BufferedReader br) {
            this.br = br;
        }

        public double read(String type) throws IOException, ParseException {
            while (st == null || !st.hasMoreTokens()) {
                String l = br.readLine();
                if (l == null) {
                    throw new EOFException("the PLY file ends too early");
                }
                st = new StringTokenizer(l);
            }
            try {
                return Double.parseDouble(st.nextToken());
            } catch (NumberFormatException ex) {
                throw new ParseException("number not valid in the PLY file", 0);
            }
        }
    }

    private static final class BinarySource implements Source {

        private final InputStream in;
        private final boolean little;
        private final byte[] b = new byte[8];

        BinarySource(InputStream in, boolean little) {
            this.in = in;
            this.little = little;
        }

        public double read(String type) throws IOException {
            int n = size(type);
            int off = 0;
            while (off < n) {
                int r = in.read(b, off, n - off);
                if (r < 0) {
                    throw new EOFException("the PLY file ends too early");
                }
                off += r;
            }
            long v = 0;
            for (int i = 0; i < n; i++) {
                int byteIndex = little ? n - 1 - i : i;
                v = (v << 8) | (b[byteIndex] & 0xFFL);
            }
            if (type.equals("char") || type.equals("int8")) {
                return (byte) v;
            } else if (type.equals("uchar") || type.equals("uint8") || type.equals("ushort") || type.equals("uint16")
                    || type.equals("uint") || type.equals("uint32")) {
                return v;
            } else if (type.equals("short") || type.equals("int16")) {
                return (short) v;
            } else if (type.equals("int") || type.equals("int32")) {
                return (int) v;
            } else if (type.equals("float") || type.equals("float32")) {
                return Float.intBitsToFloat((int) v);
            }
            return Double.longBitsToDouble(v);
        }
    }

    /**
     * Get the parsed vertices.
     *
     * @return parsed vertices
     */
    public List<Vector3D> getVertices() {
        return Arrays.asList(vertices);
    }

    /**
     * Get the parsed faces.
     *
     * @return parsed faces
     */
    public List<int[]> getFaces() {
        return Arrays.asList(faces);
    }
}
