package Tough2ViewerPRJ;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Reader of the BOAST 3 input file (.SIM): grid, depths, porosity, permeability,
 * rock and PVT regions and the relative permeability / capillary pressure tables.
 * The file is read in the same order and with the same rules as the program
 * (see GRIDSZ, PORPRM, TRANS and TABLE in the BOAST 3 sources), so every input
 * option of the grid and of the property distributions is supported.
 */
final class BoastInput {

    /** Saturation table of one rock region. */
    static final class RockTable {

        int region;
        int n;
        double[] sat, kro, krw, krg, krog, pcow, pcgo;
        int ithree;
        double swr;
    }

    String[] title = new String[5];
    int ireopt;
    int nx, ny, nz;
    int kel;
    double alpha;
    /** Block sizes, depth of the top and of the mid point (positive downwards). */
    float[][][] dx, dy, dz, dznet, top, mid;
    float[][][] phi, kx, ky, kz;
    int[][][] irock, ipvt;
    int nrock, npvt;
    final List<RockTable> tables = new ArrayList<RockTable>();

    private FortranListReader r;

    static BoastInput read(File file) throws IOException {
        BoastInput b = new BoastInput();
        b.r = new FortranListReader(file);
        b.parse();
        b.r = null;
        return b;
    }

    private void parse() throws IOException {
        // Title and four identification lines
        for (int i = 0; i < 5; i++) {
            title[i] = r.readLine();
        }
        // Restart and post-run codes
        r.skipLine();
        int[] c = r.readInts(2);
        ireopt = c[0];
        if (ireopt > -1) {
            double[] rs = r.readDoubles(4);
            int irnum = (int) Math.round(rs[0]);
            if (ireopt >= 0) {
                r.readLine(); // restart input file
                r.readLine(); // restart output file
                if (irnum > 0) {
                    r.readDoubles(irnum);
                }
            }
        }
        try {
            readGrid();
        } catch (FortranListReader.FormatException e) {
            if (ireopt > -1) {
                throw new FortranListReader.FormatException("This is a BOAST restart input file: the grid and the "
                        + "rock properties are stored in the restart file, not here.\n"
                        + "Open the original input file (.SIM) of the run that wrote the restart record instead.");
            }
            throw e;
        }
        readProperties();
        readTransmissibilityModifications();
        readRegionsAndTables();
    }

    // ------------------------------------------------------------------ grid
    private void readGrid() throws IOException {
        r.skipLine();
        int[] n = r.readInts(3);
        nx = n[0];
        ny = n[1];
        nz = n[2];
        if (nx < 1 || ny < 1 || nz < 1) {
            throw new FortranListReader.FormatException("Invalid grid size " + nx + " x " + ny + " x " + nz
                    + " (line " + (r.nextLineNumber() - 1) + ")");
        }
        dx = new float[nx][ny][nz];
        dy = new float[nx][ny][nz];
        dz = new float[nx][ny][nz];
        dznet = new float[nx][ny][nz];
        r.skipLine();
        int[] k = r.readInts(4);
        int kdx = k[0], kdy = k[1], kdz = k[2], kdznet = k[3];

        // DX
        if (kdx < 0) {
            fill(dx, (float) r.readDouble());
        } else if (kdx == 0) {
            double[] v = r.readDoubles(nx);
            for (int i = 0; i < nx; i++) {
                fillI(dx, i, (float) v[i]);
            }
        } else {
            readLayerRows(dx, 0, 1, true);
        }
        // DY
        if (kdy < 0) {
            fill(dy, (float) r.readDouble());
        } else if (kdy == 0) {
            double[] v = r.readDoubles(ny);
            for (int j = 0; j < ny; j++) {
                fillJ(dy, j, (float) v[j]);
            }
        } else {
            readLayerRows(dy, 0, 1, true);
        }
        // DZ
        if (kdz < 0) {
            fill(dz, (float) r.readDouble());
        } else if (kdz == 0) {
            double[] v = r.readDoubles(nz);
            for (int kk = 0; kk < nz; kk++) {
                fillK(dz, kk, (float) v[kk]);
            }
        } else {
            readLayerRows(dz, 0, nz, false);
        }
        // DZNET
        if (kdznet < 0) {
            fill(dznet, (float) r.readDouble());
        } else if (kdznet == 0) {
            double[] v = r.readDoubles(nz);
            for (int kk = 0; kk < nz; kk++) {
                fillK(dznet, kk, (float) v[kk]);
            }
        } else {
            readLayerRows(dznet, 0, nz, false);
        }

        // Modifications of the grid block sizes
        r.skipLine();
        int[] m = r.readInts(5);
        readRegions(m[0], dx);
        readRegions(m[1], dy);
        readRegions(m[2], dz);
        readRegions(m[3], dznet);

        readDepths();
    }

    private void readDepths() throws IOException {
        r.skipLine();
        double[] d = r.readDoubles(2);
        kel = (int) Math.round(d[0]);
        alpha = d[1];
        top = new float[nx][ny][nz];
        mid = new float[nx][ny][nz];
        if (kel < 0) {
            readDippingDepths();
            return;
        }
        if (kel == 0 || kel == 1) {
            float[][] varel = new float[nx][ny];
            if (kel == 0) {
                float elev = (float) r.readDouble();
                for (int i = 0; i < nx; i++) {
                    for (int j = 0; j < ny; j++) {
                        varel[i][j] = elev;
                    }
                }
            } else {
                for (int j = 0; j < ny; j++) {
                    double[] v = r.readDoubles(nx);
                    for (int i = 0; i < nx; i++) {
                        varel[i][j] = (float) v[i];
                    }
                }
            }
            for (int i = 0; i < nx; i++) {
                for (int j = 0; j < ny; j++) {
                    double sum = varel[i][j];
                    for (int k = 0; k < nz; k++) {
                        top[i][j][k] = (float) sum;
                        sum += dz[i][j][k];
                    }
                }
            }
        } else if (kel == 3) {
            readLayerRows(top, 0, nz, false);
        } else {
            double[] v = r.readDoubles(nz);
            for (int k = 0; k < nz; k++) {
                fillK(top, k, (float) v[k]);
            }
        }
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    mid[i][j][k] = top[i][j][k] + 0.5f * dz[i][j][k];
                }
            }
        }
    }

    /** Dipping reservoir (KEL < 0), same formulas as GRIDSZ. */
    private void readDippingDepths() throws IOException {
        double ang = Math.abs(alpha) * Math.PI / 180.0;
        double sinalp = Math.sin(ang), cosalp = Math.cos(ang), tanalp = Math.tan(ang);
        double[] zt = new double[nz];
        if (kel == -1) {
            double elev = r.readDouble();
            zt[0] = elev;
            for (int k = 1; k < nz; k++) {
                zt[k] = zt[k - 1] + dz[0][0][k - 1] * cosalp;
            }
        } else {
            double[] v = r.readDoubles(nz);
            System.arraycopy(v, 0, zt, 0, nz);
        }
        double[] x = new double[nx];
        double[] dzz = new double[nx];
        x[0] = 0.5 * dx[0][0][0];
        for (int i = 1; i < nx; i++) {
            x[i] = x[i - 1] + 0.5 * (dx[i - 1][0][0] + dx[i][0][0]);
            dzz[i] = sinalp * (x[i] - x[0]);
        }
        double[] el1 = new double[nz];
        if (alpha > 0.0) {
            double zs = x[0] * tanalp;
            for (int k = 0; k < nz; k++) {
                double slant = zs + 0.5 * dz[0][0][k];
                el1[k] = zt[k] + slant * cosalp;
            }
        } else {
            double alp = -alpha;
            double b = x[0];
            for (int k = 0; k < nz; k++) {
                double a = 0.5 * dz[0][0][k];
                double beta = Math.toDegrees(Math.atan(a / b));
                double gamma = Math.toRadians(alp - beta);
                double c = Math.sqrt(a * a + b * b);
                el1[k] = zt[k] - c * Math.sin(gamma);
            }
        }
        double sign = (alpha > 0.0) ? 1.0 : -1.0;
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    double e = el1[k] + sign * dzz[i];
                    mid[i][j][k] = (float) e;
                    top[i][j][k] = (float) (e - 0.5 * dz[i][j][k]);
                }
            }
        }
    }

    // ---------------------------------------------------------- properties
    private void readProperties() throws IOException {
        r.skipLine();
        int[] k = r.readInts(4);
        phi = new float[nx][ny][nz];
        kx = new float[nx][ny][nz];
        ky = new float[nx][ny][nz];
        kz = new float[nx][ny][nz];
        readDistribution(phi, k[0]);
        readDistribution(kx, k[1]);
        readDistribution(ky, k[2]);
        readDistribution(kz, k[3]);
        // modifications
        r.skipLine();
        int[] m = r.readInts(8);
        readRegions(m[0], phi);
        readRegions(m[1], kx);
        readRegions(m[2], ky);
        readRegions(m[3], kz);
    }

    /** code < 0: one value; 0: one value per layer; > 0: every block. */
    private void readDistribution(float[][][] a, int code) throws IOException {
        if (code < 0) {
            fill(a, (float) r.readDouble());
        } else if (code == 0) {
            double[] v = r.readDoubles(nz);
            for (int k = 0; k < nz; k++) {
                fillK(a, k, (float) v[k]);
            }
        } else {
            readLayerRows(a, 0, nz, false);
        }
    }

    private void readTransmissibilityModifications() throws IOException {
        r.skipLine();
        int[] m = r.readInts(4);
        for (int t = 0; t < 3; t++) {
            for (int l = 0; l < m[t]; l++) {
                r.readDoubles(7); // not needed for the display
            }
        }
    }

    // --------------------------------------------- rock regions and tables
    private void readRegionsAndTables() throws IOException {
        r.skipLine();
        int[] n = r.readInts(2);
        nrock = Math.max(1, n[0]);
        npvt = Math.max(1, n[1]);
        irock = new int[nx][ny][nz];
        ipvt = new int[nx][ny][nz];
        fillInt(irock, 1);
        fillInt(ipvt, 1);
        if (n[0] > 1) {
            readIntRegionMap(irock);
        }
        if (n[1] > 1) {
            readIntRegionMap(ipvt);
        }
        for (int nr = 1; nr <= n[0]; nr++) {
            r.skipLine();
            RockTable t = new RockTable();
            t.region = nr;
            double[] sat = new double[25], kro = new double[25], krw = new double[25], krg = new double[25],
                    krog = new double[25], pcow = new double[25], pcgo = new double[25];
            int count = 0;
            for (int i = 0; i < 25; i++) {
                double[] v = r.readDoubles(7);
                sat[i] = v[0];
                kro[i] = v[1];
                krw[i] = v[2];
                krg[i] = v[3];
                krog[i] = v[4];
                pcow[i] = v[5];
                pcgo[i] = v[6];
                count = i + 1;
                if (Math.abs(v[0] - 1.0) <= 0.00001) {
                    break;
                }
            }
            t.n = count;
            t.sat = java.util.Arrays.copyOf(sat, count);
            t.kro = java.util.Arrays.copyOf(kro, count);
            t.krw = java.util.Arrays.copyOf(krw, count);
            t.krg = java.util.Arrays.copyOf(krg, count);
            t.krog = java.util.Arrays.copyOf(krog, count);
            t.pcow = java.util.Arrays.copyOf(pcow, count);
            t.pcgo = java.util.Arrays.copyOf(pcgo, count);
            r.skipLine();
            double[] v = r.readDoubles(2);
            t.ithree = (int) Math.round(v[0]);
            t.swr = v[1];
            tables.add(t);
        }
        // The PVT tables and everything that follows are not needed to draw the model.
    }

    private void readIntRegionMap(int[][][] map) throws IOException {
        r.skipLine();
        int num = r.readInt();
        if (num > 0) {
            for (int l = 0; l < num; l++) {
                double[] v = r.readDoubles(7);
                int[] rg = range(v);
                for (int k = rg[4]; k <= rg[5]; k++) {
                    for (int j = rg[2]; j <= rg[3]; j++) {
                        for (int i = rg[0]; i <= rg[1]; i++) {
                            map[i][j][k] = (int) Math.round(v[6]);
                        }
                    }
                }
            }
        } else {
            for (int k = 0; k < nz; k++) {
                for (int j = 0; j < ny; j++) {
                    double[] v = r.readDoubles(nx);
                    for (int i = 0; i < nx; i++) {
                        map[i][j][k] = (int) Math.round(v[i]);
                    }
                }
            }
        }
    }

    // --------------------------------------------------------------- helpers
    private void readRegions(int count, float[][][] a) throws IOException {
        for (int l = 0; l < count; l++) {
            double[] v = r.readDoubles(7);
            int[] rg = range(v);
            float val = (float) v[6];
            for (int k = rg[4]; k <= rg[5]; k++) {
                for (int j = rg[2]; j <= rg[3]; j++) {
                    for (int i = rg[0]; i <= rg[1]; i++) {
                        a[i][j][k] = val;
                    }
                }
            }
        }
    }

    /** Converts I1,I2,J1,J2,K1,K2 (1-based) to 0-based indices, checking them. */
    private int[] range(double[] v) throws IOException {
        int[] rg = new int[6];
        for (int q = 0; q < 6; q++) {
            rg[q] = (int) Math.round(v[q]) - 1;
        }
        if (rg[0] < 0 || rg[1] >= nx || rg[0] > rg[1] || rg[2] < 0 || rg[3] >= ny || rg[2] > rg[3]
                || rg[4] < 0 || rg[5] >= nz || rg[4] > rg[5]) {
            throw new FortranListReader.FormatException("Block range outside the grid: "
                    + (rg[0] + 1) + " " + (rg[1] + 1) + " " + (rg[2] + 1) + " " + (rg[3] + 1) + " "
                    + (rg[4] + 1) + " " + (rg[5] + 1) + " (line " + (r.nextLineNumber() - 1) + ")");
        }
        return rg;
    }

    /**
     * Reads rows of nx values: for every layer (K) and row (J). When firstOnly is
     * true only the first layer is read and copied to the others (DX and DY).
     */
    private void readLayerRows(float[][][] a, int k0, int kmax, boolean firstOnly) throws IOException {
        int layers = firstOnly ? 1 : nz;
        for (int k = 0; k < layers; k++) {
            for (int j = 0; j < ny; j++) {
                double[] v = r.readDoubles(nx);
                for (int i = 0; i < nx; i++) {
                    a[i][j][k] = (float) v[i];
                }
            }
        }
        if (firstOnly) {
            for (int k = 1; k < nz; k++) {
                for (int j = 0; j < ny; j++) {
                    for (int i = 0; i < nx; i++) {
                        a[i][j][k] = a[i][j][0];
                    }
                }
            }
        }
    }

    private void fill(float[][][] a, float v) {
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                java.util.Arrays.fill(a[i][j], v);
            }
        }
    }

    private void fillInt(int[][][] a, int v) {
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                java.util.Arrays.fill(a[i][j], v);
            }
        }
    }

    private void fillI(float[][][] a, int i, float v) {
        for (int j = 0; j < ny; j++) {
            java.util.Arrays.fill(a[i][j], v);
        }
    }

    private void fillJ(float[][][] a, int j, float v) {
        for (int i = 0; i < nx; i++) {
            java.util.Arrays.fill(a[i][j], v);
        }
    }

    private void fillK(float[][][] a, int k, float v) {
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                a[i][j][k] = v;
            }
        }
    }

    /**
     * Reads the saturation tables printed in a BOAST output file (.OUT), under
     * "ROCK REGION #". Used when only the output file is available.
     */
    static List<RockTable> readTablesFromOutput(File file) throws IOException {
        List<RockTable> list = new ArrayList<RockTable>();
        java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(
                new java.io.FileInputStream(file), java.nio.charset.StandardCharsets.ISO_8859_1), 1 << 16);
        try {
            String s;
            int lineNo = 0;
            while ((s = br.readLine()) != null) {
                lineNo++;
                if (lineNo > 20000) {
                    break; // the tables are printed in the initialisation part
                }
                String t = s.trim();
                if (t.startsWith("ROCK REGION #")) {
                    RockTable tab = new RockTable();
                    try {
                        tab.region = Integer.parseInt(t.substring(13).trim());
                    } catch (NumberFormatException e) {
                        tab.region = list.size() + 1;
                    }
                    // skip the two header lines and the blank line
                    List<double[]> rows = new ArrayList<double[]>();
                    boolean started = false;
                    while ((s = br.readLine()) != null) {
                        lineNo++;
                        String u = s.trim();
                        if (u.isEmpty()) {
                            if (started) {
                                break;
                            }
                            continue;
                        }
                        String[] tok = u.split("\\s+");
                        if (tok.length == 7 && isNumber(tok[0])) {
                            double[] row = new double[7];
                            for (int q = 0; q < 7; q++) {
                                row[q] = Double.parseDouble(tok[q]);
                            }
                            rows.add(row);
                            started = true;
                        } else if (started) {
                            break;
                        }
                    }
                    tab.n = rows.size();
                    tab.sat = new double[tab.n];
                    tab.kro = new double[tab.n];
                    tab.krw = new double[tab.n];
                    tab.krg = new double[tab.n];
                    tab.krog = new double[tab.n];
                    tab.pcow = new double[tab.n];
                    tab.pcgo = new double[tab.n];
                    for (int i = 0; i < tab.n; i++) {
                        double[] row = rows.get(i);
                        tab.sat[i] = row[0];
                        tab.kro[i] = row[1];
                        tab.krw[i] = row[2];
                        tab.krg[i] = row[3];
                        tab.krog[i] = row[4];
                        tab.pcow[i] = row[5];
                        tab.pcgo[i] = row[6];
                    }
                    if (tab.n > 0) {
                        list.add(tab);
                    }
                } else if (t.contains("INITIAL FLUID VOLUMES") || t.contains("INITIAL ARRAYS")) {
                    break;
                }
            }
        } finally {
            br.close();
        }
        return list;
    }

    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
