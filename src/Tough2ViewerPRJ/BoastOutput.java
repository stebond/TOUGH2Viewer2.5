package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Reader of the maps (arrays printed layer by layer, subroutine OUTX of BOAST)
 * written in the BOAST output file (.OUT): the initial arrays and, at every
 * output time, all the maps that were requested (pressure, saturations,
 * relative permeabilities, capillary pressures, ...). The maps are recognised
 * from their titles, so it does not matter which ones were requested; grids
 * with more than 10 columns (rows printed on several lines) are supported.
 */
final class BoastOutput {

    /** Called with the percentage of the file read so far. */
    interface Progress {

        void update(int percent);
    }

    /** Result of the reading: values[time][variable][block], block = (i*ny + j)*nz + k. */
    static final class Result {

        float[] times;
        String[] names;
        String[] units;
        float[][][] values;
        /** Number of maps that could not be read completely. */
        int skippedMaps;
    }

    private static final int COLS_PER_LINE = 10;

    private final int nx, ny, nz;
    private final Map<String, Integer> varIndex = new LinkedHashMap<String, Integer>();
    private final List<String> varUnits = new ArrayList<String>();
    private final List<Float> times = new ArrayList<Float>();
    private final List<Map<Integer, float[]>> maps = new ArrayList<Map<Integer, float[]>>();
    private int skipped = 0;

    private BufferedReader br;
    private long consumed = 0;
    private String pushedBack = null;

    private BoastOutput(int nx, int ny, int nz) {
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
    }

    static Result read(File file, int nx, int ny, int nz, Progress progress) throws IOException {
        BoastOutput o = new BoastOutput(nx, ny, nz);
        o.br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.ISO_8859_1), 1 << 20);
        try {
            o.parse(file.length(), progress);
        } finally {
            o.br.close();
        }
        return o.result();
    }

    private String nextLine() throws IOException {
        if (pushedBack != null) {
            String s = pushedBack;
            pushedBack = null;
            return s;
        }
        String s = br.readLine();
        if (s != null) {
            consumed += s.length() + 1;
        }
        return s;
    }

    /** Next line that is not blank, or null at the end of the file. */
    private String nextNonBlank() throws IOException {
        String s;
        while ((s = nextLine()) != null) {
            if (!s.trim().isEmpty()) {
                return s;
            }
        }
        return null;
    }

    private void parse(long length, Progress progress) throws IOException {
        // 0 = initialisation echo (ignored), 1 = initial arrays, 2 = a time step
        int state = 0;
        float currentTime = 0f;
        int currentIndex = -1; // index in times of the current state
        String lastTitle = null;
        int lastPercent = -1;
        String line;
        while ((line = nextLine()) != null) {
            if (progress != null && length > 0) {
                int p = (int) (consumed * 100L / length);
                if (p != lastPercent) {
                    lastPercent = p;
                    progress.update(p);
                }
            }
            String t = line.trim();
            if (t.isEmpty()) {
                continue;
            }
            if (t.startsWith("Elapsed time (days)")) {
                int eq = t.indexOf('=');
                try {
                    currentTime = Float.parseFloat(t.substring(eq + 1).trim());
                    state = 2;
                    currentIndex = -1;
                } catch (RuntimeException e) {
                    // not a valid time: ignore the line
                }
                continue;
            }
            if (t.contains("INITIAL ARRAYS")) {
                state = 1;
                currentTime = 0f;
                currentIndex = -1;
                lastTitle = null;
                continue;
            }
            int layer = layerNumber(t);
            if (layer == 1 && state > 0 && lastTitle != null) {
                String name = titleToName(lastTitle);
                float[] map = readMap();
                if (map == null) {
                    skipped++;
                } else {
                    if (currentIndex < 0) {
                        currentIndex = times.size();
                        times.add(currentTime);
                        maps.add(new LinkedHashMap<Integer, float[]>());
                    }
                    maps.get(currentIndex).put(variable(name, titleToUnit(lastTitle)), map);
                }
                lastTitle = null;
                continue;
            }
            if (layer < 0) {
                lastTitle = t;
            }
        }
        if (progress != null) {
            progress.update(100);
        }
    }

    /** Reads the number of a "K = n" line, or -1 if the line is something else. */
    private static int layerNumber(String t) {
        if (!t.startsWith("K =") || t.length() > 12) {
            return -1;
        }
        try {
            return Integer.parseInt(t.substring(3).trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Reads a whole map; the line "K = 1" has just been read. Returns null if
     * the text that follows does not have the structure of a printed array.
     */
    private float[] readMap() throws IOException {
        float[] map = new float[nx * ny * nz];
        for (int k = 1; k <= nz; k++) {
            if (k > 1) {
                String kl = nextNonBlank();
                if (kl == null || layerNumber(kl.trim()) != k) {
                    if (kl != null) {
                        pushedBack = kl;
                    }
                    return null;
                }
            }
            // column numbers: ceil(nx/10) lines
            int headerLines = (nx + COLS_PER_LINE - 1) / COLS_PER_LINE;
            for (int h = 0; h < headerLines; h++) {
                String hl = nextNonBlank();
                if (hl == null) {
                    return null;
                }
                String first = firstToken(hl);
                if (h == 0 && !"1".equals(first)) {
                    pushedBack = hl;
                    return null; // an array with another layout (echo of the input)
                }
            }
            for (int j = 0; j < ny; j++) {
                int got = -1; // -1: row label not read yet
                while (got < nx) {
                    String rl = nextNonBlank();
                    if (rl == null) {
                        return null;
                    }
                    int pos = 0;
                    int len = rl.length();
                    while (pos < len && got < nx) {
                        while (pos < len && rl.charAt(pos) == ' ') {
                            pos++;
                        }
                        if (pos >= len) {
                            break;
                        }
                        int end = pos;
                        while (end < len && rl.charAt(end) != ' ') {
                            end++;
                        }
                        String tok = rl.substring(pos, end);
                        pos = end;
                        if (got < 0) {
                            got = 0; // the row number
                            continue;
                        }
                        map[(got * ny + j) * nz + (k - 1)] = value(tok);
                        got++;
                    }
                }
            }
        }
        return map;
    }

    private static String firstToken(String s) {
        String t = s.trim();
        int sp = t.indexOf(' ');
        return sp < 0 ? t : t.substring(0, sp);
    }

    private static float value(String tok) {
        try {
            float v = Float.parseFloat(tok);
            return Float.isNaN(v) || Float.isInfinite(v) ? 0f : v;
        } catch (NumberFormatException e) {
            // Fortran writes exponents with three digits without the letter E: 0.12345-100
            int p = Math.max(tok.lastIndexOf('-'), tok.lastIndexOf('+'));
            if (p > 0) {
                try {
                    return Float.parseFloat(tok.substring(0, p) + "E" + tok.substring(p));
                } catch (NumberFormatException e2) {
                    return 0f;
                }
            }
            return 0f; // overflow of the field (*****)
        }
    }

    private int variable(String name, String unit) {
        Integer i = varIndex.get(name);
        if (i == null) {
            i = varIndex.size();
            varIndex.put(name, i);
            varUnits.add(unit);
        }
        return i;
    }

    static String titleToName(String title) {
        String clean = title.replaceAll("[*_.]", " ").trim().replaceAll("\\s+", " ");
        String u = clean.toUpperCase();
        if (u.contains("POROSITY")) {
            return "Porosity";
        } else if (u.contains("RESERVOIR PRESSURE")) {
            return "Pressure";
        } else if (u.contains("OIL-WATER CAPILLARY") || u.contains("OIL WATER CAPILLARY")) {
            return "Pcow";
        } else if (u.contains("GAS-OIL CAPILLARY") || u.contains("GAS OIL CAPILLARY")) {
            return "Pcgo";
        } else if (u.contains("OIL SATURATION")) {
            return "Oil saturation";
        } else if (u.contains("WATER SATURATION")) {
            return "Water saturation";
        } else if (u.contains("GAS SATURATION")) {
            return "Gas saturation";
        } else if (u.equals("KRO") || u.equals("KRW") || u.equals("KRG")) {
            return "Kr" + u.substring(2).toLowerCase();
        } else if (u.contains("BUBBLE POINT")) {
            return "Bubble point pressure";
        } else if (u.contains("QGRSO")) {
            return "QGRSO";
        } else if (u.contains("SOLUTION GAS-OIL") || u.contains("RSO")) {
            return "Rso";
        } else if (u.contains("AQ INFLUX")) {
            return "Cum. aquifer influx";
        }
        return clean;
    }

    static String titleToUnit(String title) {
        String u = title.toUpperCase();
        if (u.contains("PRESSURE")) {
            return "PSI";
        } else if (u.contains("AQ INFLUX")) {
            return "STB";
        } else if (u.contains("RSO,SCF/SCF")) {
            return "scf/scf";
        }
        return "-";
    }

    private Result result() {
        Result r = new Result();
        int nt = times.size();
        int nv = varIndex.size();
        r.times = new float[nt];
        r.names = varIndex.keySet().toArray(new String[0]);
        r.units = varUnits.toArray(new String[0]);
        r.values = new float[nt][nv][];
        r.skippedMaps = skipped;
        int n = nx * ny * nz;
        for (int t = 0; t < nt; t++) {
            r.times[t] = times.get(t);
            Map<Integer, float[]> m = maps.get(t);
            for (int v = 0; v < nv; v++) {
                float[] a = m.get(v);
                r.values[t][v] = (a != null) ? a : new float[n];
            }
        }
        return r;
    }
}
