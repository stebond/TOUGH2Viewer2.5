package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

/**
 * Flow vectors of a BOAST3 model at the centre of the blocks, from the flow file (.FLO) written by BOAST3_UNIBO.EXE (version 2).
 * Every face of the file has the velocity of oil, water and free gas, positive from block 1 (lower I, J or K) to block 2 (one number
 * per face along the axis of the face). The vector at the centre of a block is the mean of the velocities of its two faces along each
 * axis (x: I, y: J, z: K), the same reconstruction used by TOUGH2Path: a face that does not exist (edge of the model) has no flow.
 * The z axis of the viewer points up and K increases with the depth, so the vertical component has the opposite sign.
 * Lengths in ft, velocities in ft/D, times in days.
 */
final class BoastFlow {

    /** Names of the 6 vector variables: pore velocity (Darcy velocity divided by porosity and saturation, as TOUGH2 VEL) and Darcy velocity. */
    static final String[] NAMES = {"Oil pore velocity", "Water pore velocity", "Free gas pore velocity",
        "Oil Darcy velocity", "Water Darcy velocity", "Free gas Darcy velocity"};
    /** Columns of the FACES lines: VO VW VG (Darcy) and UO UW UG (pore velocity). */
    private static final int[] COL = {20, 21, 22, 13, 14, 15};

    /** Times of the file (days) and, for each time, nBlocks x 18 values (6 variables x 3 components x, y, z). */
    final List<Double> times = new ArrayList<Double>();
    final List<float[]> vectors = new ArrayList<float[]>();
    final int nx, ny, nz;

    private BoastFlow(int nx, int ny, int nz) {
        this.nx = nx;
        this.ny = ny;
        this.nz = nz;
    }

    /** Index of the block (I, J, K from 1) as in the viewer: I major, K fastest. */
    private int index(int i, int j, int k) {
        return ((i - 1) * ny + (j - 1)) * nz + (k - 1);
    }

    static BoastFlow read(File flo, int nx, int ny, int nz) throws IOException {
        BoastFlow r = new BoastFlow(nx, ny, nz);
        int nb = nx * ny * nz;
        float[] sum = null;
        int[] cnt = null;
        boolean grid = false;
        try (BufferedReader in = Files.newBufferedReader(flo.toPath(), StandardCharsets.ISO_8859_1)) {
            String l;
            String sec = "";
            while ((l = in.readLine()) != null) {
                if (l.isEmpty() || l.charAt(0) == '#') {
                    continue;
                }
                if (l.startsWith("GRID")) {
                    grid = true;
                    String[] t = l.trim().split("\\s+");//GRID NX n NY n NZ n NBLOCKS n
                    if (t.length >= 6 && (Integer.parseInt(t[2]) != nx || Integer.parseInt(t[4]) != ny || Integer.parseInt(t[6]) != nz)) {
                        throw new IOException(flo.getName() + " is for a " + t[2] + "x" + t[4] + "x" + t[6] + " grid, the model has " + nx + "x" + ny + "x" + nz + ".");
                    }
                    sec = "GRID";
                    in.readLine();
                    continue;
                }
                if (l.startsWith("TIME")) {
                    r.finish(sum, cnt, nb);
                    sum = new float[nb * 18];
                    cnt = new int[nb * 3];
                    r.times.add(Double.parseDouble(l.substring(4).trim().split("\\s+")[0]));
                    sec = "";
                    continue;
                }
                if (l.startsWith("WELLS")) {
                    sec = "WELLS";
                    in.readLine();
                    continue;
                }
                if (l.startsWith("FACES")) {
                    sec = "FACES";
                    in.readLine();
                    continue;
                }
                if (!sec.equals("FACES") || sum == null) {
                    continue;
                }
                String[] t = l.split(",");
                if (t.length < 23) {
                    continue;
                }
                int dir = Integer.parseInt(t[6].trim());
                int b1 = r.index(Integer.parseInt(t[0].trim()), Integer.parseInt(t[1].trim()), Integer.parseInt(t[2].trim()));
                int b2 = r.index(Integer.parseInt(t[3].trim()), Integer.parseInt(t[4].trim()), Integer.parseInt(t[5].trim()));
                if (b1 < 0 || b2 < 0 || b1 >= nb || b2 >= nb || dir < 1 || dir > 3) {
                    continue;
                }
                float sign = dir == 3 ? -1f : 1f;//K grows downwards
                for (int v = 0; v < 6; v++) {
                    float q = sign * Float.parseFloat(t[COL[v]].trim());
                    sum[b1 * 18 + v * 3 + dir - 1] += q;
                    sum[b2 * 18 + v * 3 + dir - 1] += q;
                }
                cnt[b1 * 3 + dir - 1]++;
                cnt[b2 * 3 + dir - 1]++;
            }
        } catch (NumberFormatException ex) {
            throw new IOException(flo.getName() + ": wrong number (" + ex.getMessage() + ").");
        }
        r.finish(sum, cnt, nb);
        if (!grid) {
            throw new IOException(flo.getName() + " has no GRID section (written by an old BOAST3_UNIBO.EXE).");
        }
        if (r.times.isEmpty()) {
            throw new IOException(flo.getName() + " has no TIME section.");
        }
        return r;
    }

    /** Mean of the faces along each axis. */
    private void finish(float[] sum, int[] cnt, int nb) {
        if (sum == null) {
            return;
        }
        for (int b = 0; b < nb; b++) {
            for (int a = 0; a < 3; a++) {
                //mean of the two faces along the axis; a face that does not exist (edge of the model, inactive neighbour) has no flow:
                //the sum is always divided by 2, as TOUGH2Path does and as the viewer does for TOUGH2 (flow / (2 d) per connection)
                if (cnt[b * 3 + a] > 0) {
                    for (int v = 0; v < 6; v++) {
                        sum[b * 18 + v * 3 + a] /= 2f;
                    }
                }
            }
        }
        vectors.add(sum);
    }

    /** Index of the time of the file closest to t. */
    int closestTime(double t) {
        int best = 0;
        for (int i = 1; i < times.size(); i++) {
            if (Math.abs(times.get(i) - t) < Math.abs(times.get(best) - t)) {
                best = i;
            }
        }
        return best;
    }
}
