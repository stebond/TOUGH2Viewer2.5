package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.StringTokenizer;

/**
 * Check of the well in the grid written by voro2mesh (MESH and in.dat of a folder): the cells of the well (the rocktypes of
 * the well seeds) must make one connected line. It reports the cells without any well neighbour (isolated), the pieces of
 * the well when it is interrupted, the seeds that did not become a cell, and the cells without any connection in the whole grid.
 */
public final class WellMeshCheck {

    /** Result of the check. */
    public static final class Result {
        public int[] rocks = new int[0];
        public int seeds;            //well seeds in in.dat (-1 if in.dat could not be read)
        public int elements;         //cells of the grid
        public int wellCells;        //cells with a well rocktype
        public int wellConnections;  //connections between two well cells
        public final List<Integer> pieceSizes = new ArrayList<Integer>();
        public final List<String> isolated = new ArrayList<String>();       //well cells without well neighbours
        public final List<String> unconnected = new ArrayList<String>();    //cells (any rocktype) without any connection
        public int unconnectedTotal;
        public String error;

        public boolean ok() {
            return error == null && wellCells > 0 && pieceSizes.size() == 1 && isolated.isEmpty()
                    && (seeds < 0 || seeds == wellCells) && unconnectedTotal == 0;
        }

        /** Text for the log and for the messages. */
        public String text() {
            if (error != null) {
                return "Well mesh check not possible: " + error;
            }
            StringBuilder sb = new StringBuilder("Well mesh check (rocktype");
            for (int i = 0; i < rocks.length; i++) sb.append(i > 0 ? ", " : " ").append(rocks[i]);
            sb.append("): ");
            if (wellCells == 0) {
                return sb.append("NO well cells in the grid.").toString();
            }
            sb.append(wellCells).append(" well cells");
            if (seeds >= 0) sb.append(" for ").append(seeds).append(" well seeds");
            sb.append(", ").append(wellConnections).append(" connections between them, ")
              .append(pieceSizes.size()).append(pieceSizes.size() == 1 ? " connected line." : " separate pieces.");
            if (ok()) {
                return sb.append("\nAll right: the well is one connected line, no isolated cells.").toString();
            }
            if (seeds >= 0 && seeds != wellCells) {
                sb.append("\nWARNING: ").append(seeds - wellCells > 0 ? (seeds - wellCells) + " well seeds did not become cells (seeds too close to each other or outside the domain?)."
                        : "there are more well cells than well seeds.");
            }
            if (pieceSizes.size() > 1) {
                sb.append("\nWARNING: the well is interrupted, pieces of ");
                for (int i = 0; i < pieceSizes.size() && i < 12; i++) sb.append(i > 0 ? ", " : "").append(pieceSizes.get(i));
                sb.append(pieceSizes.size() > 12 ? ", ... cells." : " cells.");
            }
            if (!isolated.isEmpty()) {
                sb.append("\nWARNING: ").append(isolated.size()).append(" isolated well cells (no well neighbour): ");
                for (int i = 0; i < isolated.size() && i < 10; i++) sb.append(i > 0 ? ", " : "").append(isolated.get(i));
                if (isolated.size() > 10) sb.append(", ...");
            }
            if (unconnectedTotal > 0) {
                sb.append("\nWARNING: ").append(unconnectedTotal).append(" cells of the grid have no connection at all: ");
                for (int i = 0; i < unconnected.size() && i < 10; i++) sb.append(i > 0 ? ", " : "").append(unconnected.get(i));
                if (unconnectedTotal > 10) sb.append(", ...");
            }
            sb.append("\nSmaller well blocks or a smaller sideways offset of the well points keep the well cells in touch (Step 2 and Step 3).");
            return sb.toString();
        }
    }

    private WellMeshCheck() {
    }

    /** Checks the MESH of the folder for the well cells with these rocktypes. */
    public static Result check(File dir, int[] wellRocks) {
        Result r = new Result();
        r.rocks = wellRocks == null ? new int[0] : wellRocks;
        File mesh = new File(dir, "MESH");
        if (!mesh.isFile()) {
            r.error = "no MESH file in " + dir.getAbsolutePath();
            return r;
        }
        Set<String> wr = new HashSet<String>();
        for (int i = 0; i < r.rocks.length; i++) wr.add(Integer.toString(r.rocks[i]));
        r.seeds = countSeeds(new File(dir, "in.dat"), wr);
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(mesh), "ISO-8859-1"), 1 << 16);
            try {
                List<String> names = new ArrayList<String>();
                List<Boolean> isWell = new ArrayList<Boolean>();
                Map<String, Integer> index = new HashMap<String, Integer>();
                int[] a = new int[1 << 16];
                int[] b = new int[1 << 16];
                int nConn = 0;
                String line;
                int block = 0;//1 = ELEME, 2 = CONNE
                while ((line = br.readLine()) != null) {
                    if (line.startsWith("ELEME")) {
                        block = 1;
                        continue;
                    }
                    if (line.startsWith("CONNE")) {
                        block = 2;
                        continue;
                    }
                    if (line.trim().isEmpty()) continue;
                    if (block == 1 && line.length() >= 20) {
                        String name = line.substring(0, 5);
                        index.put(name, names.size());
                        names.add(name);
                        isWell.add(wr.contains(line.substring(15, 20).trim()));
                    } else if (block == 2 && line.length() >= 10) {
                        Integer i1 = index.get(line.substring(0, 5));
                        Integer i2 = index.get(line.substring(5, 10));
                        if (i1 == null || i2 == null) continue;
                        if (nConn == a.length) {
                            a = java.util.Arrays.copyOf(a, nConn * 2);
                            b = java.util.Arrays.copyOf(b, nConn * 2);
                        }
                        a[nConn] = i1;
                        b[nConn] = i2;
                        nConn++;
                    }
                }
                int n = names.size();
                r.elements = n;
                int[] degree = new int[n];
                int[] wellDegree = new int[n];
                int[] parent = new int[n];
                for (int i = 0; i < n; i++) parent[i] = i;
                for (int c = 0; c < nConn; c++) {
                    degree[a[c]]++;
                    degree[b[c]]++;
                    if (isWell.get(a[c]) && isWell.get(b[c])) {
                        wellDegree[a[c]]++;
                        wellDegree[b[c]]++;
                        r.wellConnections++;
                        int ra = find(parent, a[c]);
                        int rb = find(parent, b[c]);
                        if (ra != rb) parent[ra] = rb;
                    }
                }
                Map<Integer, Integer> sizes = new HashMap<Integer, Integer>();
                for (int i = 0; i < n; i++) {
                    if (degree[i] == 0) {
                        r.unconnectedTotal++;
                        if (r.unconnected.size() < 50) r.unconnected.add(names.get(i).trim());
                    }
                    if (!isWell.get(i)) continue;
                    r.wellCells++;
                    if (wellDegree[i] == 0) r.isolated.add(names.get(i).trim());
                    int root = find(parent, i);
                    Integer s = sizes.get(root);
                    sizes.put(root, s == null ? 1 : s + 1);
                }
                r.pieceSizes.addAll(sizes.values());
                java.util.Collections.sort(r.pieceSizes, java.util.Collections.reverseOrder());
            } finally {
                br.close();
            }
        } catch (IOException e) {
            r.error = e.getMessage();
        }
        return r;
    }

    private static int find(int[] p, int i) {
        while (p[i] != i) {
            p[i] = p[p[i]];
            i = p[i];
        }
        return i;
    }

    /** Number of seeds of in.dat (ID X Y Z ROCKTYPE) with a well rocktype; -1 if the file cannot be read. */
    private static int countSeeds(File inDat, Set<String> wellRocks) {
        if (!inDat.isFile()) return -1;
        int n = 0;
        try {
            BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(inDat), "ISO-8859-1"));
            try {
                String line = br.readLine();//header
                while ((line = br.readLine()) != null) {
                    StringTokenizer st = new StringTokenizer(line);
                    if (st.countTokens() < 5) continue;
                    for (int i = 0; i < 4; i++) st.nextToken();
                    try {
                        if (wellRocks.contains(Integer.toString((int) Math.round(Double.parseDouble(st.nextToken()))))) n++;
                    } catch (NumberFormatException e) {
                        //line not of seeds
                    }
                }
            } finally {
                br.close();
            }
        } catch (IOException e) {
            return -1;
        }
        return n;
    }

    /** Same output as text() on one line, for the log file. */
    public static String forLog(Result r) {
        return "[Well mesh check] " + r.text().replace('\n', ' ');
    }

    static String fmt(double v) {
        return String.format(Locale.US, "%.4g", v);
    }
}
