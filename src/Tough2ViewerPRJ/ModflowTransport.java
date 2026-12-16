package Tough2ViewerPRJ;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads the binary results of the MODFLOW 6 transport models (GWT concentration, GWE temperature: the .ucn files). The
 * format is the one of the head file: for every output time and layer a record KSTP, KPER, PERTIM, TOTIM, TEXT (16 characters),
 * NCOL, NROW, ILAY followed by NCOL x NROW double precision values. The result is added to the model as a variable that changes
 * with time.
 */
final class ModflowTransport {

    /** Result of the reading. */
    static final class Result {

        boolean ok;
        String message;
    }

    private ModflowTransport() {
    }

    static Result load(GlobalVariables g, File f) {
        Result r = new Result();
        int nxyz = g.get_nxyz();
        if (nxyz <= 0) {
            r.message = f.getName() + ": no grid has been loaded";
            return r;
        }
        List<double[]> steps = new ArrayList<double[]>();
        List<Double> times = new ArrayList<Double>();
        String text = null;
        double[] cur = new double[nxyz];
        int filled = 0;
        double curTime = 0;
        int inactive = 0;
        byte[] head = new byte[52];
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(f), 1 << 16))) {
            while (true) {
                try {
                    in.readFully(head);
                } catch (EOFException e) {
                    break;
                }
                ByteBuffer hb = ByteBuffer.wrap(head).order(ByteOrder.LITTLE_ENDIAN);
                hb.getInt();//KSTP
                hb.getInt();//KPER
                hb.getDouble();//PERTIM
                double totim = hb.getDouble();
                byte[] tb = new byte[16];
                hb.get(tb);
                String t = new String(tb, "ISO-8859-1").trim();
                int ncol = hb.getInt();
                int nrow = hb.getInt();
                hb.getInt();//ILAY
                long n = (long) ncol * (long) nrow;
                if (ncol <= 0 || nrow <= 0 || n > nxyz || filled + n > nxyz) {
                    r.message = f.getName() + ": the number of cells (" + ncol + " x " + nrow + ") does not match the grid (" + nxyz + " cells)";
                    return r;
                }
                byte[] data = new byte[(int) n * 8];
                in.readFully(data);
                ByteBuffer db = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
                for (int i = 0; i < n; i++) {
                    double v = db.getDouble();
                    if (Math.abs(v) >= 1.0e29) {//inactive or dry cell
                        v = 0.0;
                        inactive++;
                    }
                    cur[filled++] = v;
                }
                text = t;
                curTime = totim;
                if (filled == nxyz) {
                    steps.add(cur);
                    times.add(curTime);
                    cur = new double[nxyz];
                    filled = 0;
                }
            }
        } catch (IOException e) {
            r.message = "Unable to read " + f.getName() + ": " + e.getMessage();
            return r;
        }
        if (steps.isEmpty() || filled != 0) {
            r.message = f.getName() + ": no complete output time found";
            return r;
        }
        String name = text == null || text.isEmpty() ? "TRANSPORT" : text;
        double[] tt = new double[times.size()];
        double[][] vv = new double[steps.size()][];
        for (int i = 0; i < tt.length; i++) {
            tt[i] = times.get(i);
            vv[i] = steps.get(i);
        }
        if (!g.appendTimeVariable(name, "-", tt, vv)) {
            r.message = f.getName() + ": the variable " + name + " cannot be added (heads not loaded, or the variable is already there)";
            return r;
        }
        if (inactive > 0) {
            Tough2Viewer.toLogFile(f.getName() + ": " + inactive + " inactive/dry values set to 0");
        }
        r.ok = true;
        r.message = name + ", " + tt.length + " output time" + (tt.length > 1 ? "s" : "");
        return r;
    }
}
