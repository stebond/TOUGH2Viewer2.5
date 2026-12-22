package Tough2ViewerPRJ;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;
import javax.swing.JProgressBar;

/**
 * Read regression test of TOUGH2Viewer: reads the example files with the loaders of the program (no windows) and compares what has been
 * read (numbers of blocks, connections, time steps, variables and checksums of the values) with a baseline saved before.
 * <p>
 * Usage: ReadRegression ROOT BASELINE REPORT [--update] [--filter TEXT] [--timeout MINUTES]
 * <ul>
 * <li>ROOT: folder of the examples; every folder with a MESH file and/or an output file (*.out, out.dat, output_data) is a case</li>
 * <li>BASELINE: text file with the expected results (created with --update)</li>
 * <li>REPORT: text file written with the results of this run</li>
 * </ul>
 * Exit code: 0 all as in the baseline, 1 differences or new errors, 2 usage error.
 * A message dialog of a loader (which would be an error window for the user) throws HeadlessException here and is recorded as an error.
 */
public final class ReadRegression {

    private static final Pattern MESH_NAME = Pattern.compile("(?i)^(MESH(\\.dat|\\.txt)?|MESH_[^.]*|in\\.inp)$");
    private static final Pattern DATA_NAME = Pattern.compile("(?i)^(.*\\.out|out\\.dat|output_data)$");

    private ReadRegression() {
    }

    /** One step of a case: name, result (a line of text without "|"). */
    private static final class Result {

        final String key;
        final String value;

        Result(String key, String value) {
            this.key = key;
            this.value = value;
        }
    }

    public static void main(String[] args) throws Exception {
        System.setProperty("java.awt.headless", "true");
        if (args.length < 3) {
            System.err.println("Usage: ReadRegression ROOT BASELINE REPORT [--update] [--filter TEXT] [--timeout MINUTES]");
            System.exit(2);
        }
        File root = new File(args[0]);
        File baselineFile = new File(args[1]);
        File reportFile = new File(args[2]);
        boolean update = false;
        String filter = null;
        int timeoutMin = 20;
        for (int i = 3; i < args.length; i++) {
            if ("--update".equals(args[i])) {
                update = true;
            } else if ("--filter".equals(args[i]) && i + 1 < args.length) {
                filter = args[++i].toLowerCase();
            } else if ("--timeout".equals(args[i]) && i + 1 < args.length) {
                timeoutMin = Integer.parseInt(args[++i]);
            }
        }
        if (!root.isDirectory()) {
            System.err.println("The folder of the examples does not exist: " + root);
            System.exit(2);
        }
        List<File[]> cases = new ArrayList<File[]>();//{folder, mesh or null, data or null}
        discover(root, cases);
        Map<String, String> now = new LinkedHashMap<String, String>();
        Map<String, Long> timeMs = new LinkedHashMap<String, Long>();
        int n = 0;
        for (File[] c : cases) {
            String rel = relative(root, c[0]);
            String name = rel + " | " + (c[1] == null ? "-" : c[1].getName()) + " | " + (c[2] == null ? "-" : c[2].getName());
            if (filter != null && !name.toLowerCase().contains(filter)) {
                continue;
            }
            n++;
            System.out.println("[" + n + "] " + name);
            System.out.flush();
            long t0 = System.currentTimeMillis();
            for (Result r : runCase(c[1], c[2], timeoutMin)) {
                now.put(name + " | " + r.key, r.value);
            }
            timeMs.put(name, System.currentTimeMillis() - t0);
            System.gc();
        }
        Map<String, String> base = baselineFile.isFile() ? readMap(baselineFile) : new LinkedHashMap<String, String>();
        List<String> changed = new ArrayList<String>(), missing = new ArrayList<String>(), added = new ArrayList<String>();
        int same = 0;
        for (Map.Entry<String, String> e : now.entrySet()) {
            String b = base.get(e.getKey());
            if (b == null) {
                added.add(e.getKey() + "\n      now: " + e.getValue());
            } else if (b.equals(e.getValue())) {
                same++;
            } else {
                changed.add(e.getKey() + "\n      baseline: " + b + "\n      now:      " + e.getValue());
            }
        }
        for (String k : base.keySet()) {
            boolean inFilter = filter == null || k.toLowerCase().contains(filter);
            if (inFilter && !now.containsKey(k)) {
                missing.add(k);
            }
        }
        try (PrintWriter w = new PrintWriter(reportFile, "UTF-8")) {
            w.println("Read regression test " + new java.util.Date());
            w.println("Examples: " + root);
            w.println("Cases: " + n + ", steps: " + now.size() + ", as in the baseline: " + same + ", changed: " + changed.size()
                    + ", missing: " + missing.size() + ", new: " + added.size());
            w.println();
            for (String s : changed) {
                w.println("CHANGED " + s);
            }
            for (String s : missing) {
                w.println("MISSING " + s);
            }
            for (String s : added) {
                w.println("NEW     " + s);
            }
            w.println();
            w.println("Errors with the line where they happen (for the debugging):");
            for (String s : DETAILS) {
                w.println("  " + s);
            }
            w.println();
            w.println("All steps:");
            for (Map.Entry<String, String> e : now.entrySet()) {
                w.println("  " + e.getKey() + " = " + e.getValue());
            }
            w.println();
            w.println("Time of the cases (s):");
            for (Map.Entry<String, Long> e : timeMs.entrySet()) {
                w.println(String.format("  %7.1f  %s", e.getValue() / 1000.0, e.getKey()));
            }
        }
        if (update) {
            Map<String, String> out = new LinkedHashMap<String, String>(base);
            if (filter == null) {
                out.clear();
            }
            out.putAll(now);
            writeMap(baselineFile, out);
            System.out.println("Baseline written: " + baselineFile + " (" + out.size() + " steps)");
            System.out.println("Cases: " + n);
            System.exit(0);
        }
        System.out.println();
        System.out.println("Cases: " + n + ", steps: " + now.size() + ", as in the baseline: " + same + ", CHANGED: " + changed.size()
                + ", MISSING: " + missing.size() + ", new: " + added.size());
        for (String s : changed) {
            System.out.println("CHANGED " + s);
        }
        for (String s : missing) {
            System.out.println("MISSING " + s);
        }
        for (String s : added) {
            System.out.println("NEW     " + s);
        }
        System.out.println("Report: " + reportFile);
        System.exit(changed.isEmpty() && missing.isEmpty() ? 0 : 1);
    }

    // ------------------------------------------------------------------ discovery

    //data files above this size are not read (a few minutes each); the mesh of the folder is still tested
    private static final long MAX_DATA_BYTES = 40L << 20;
    private static final long MAX_MESH_BYTES = 5L << 20;

    private static void discover(File dir, List<File[]> cases) {
        File[] files = dir.listFiles();
        if (files == null) {
            return;
        }
        Arrays.sort(files);
        String lname = dir.getName().toLowerCase();
        boolean skip = lname.startsWith("_") || lname.contains("tough4") || lname.equals("figures")
                || lname.endsWith("_tough2path") || lname.matches("simulation_(0*[1-9]\\d*)");
        if (!skip) {
            List<File> meshes = new ArrayList<File>(), datas = new ArrayList<File>();
            for (File f : files) {
                if (!f.isFile()) {
                    continue;
                }
                if (MESH_NAME.matcher(f.getName()).matches()) {
                    meshes.add(f);
                } else if (DATA_NAME.matcher(f.getName()).matches()) {
                    if (f.length() > MAX_DATA_BYTES) {
                        System.out.println("Skipped (larger than " + (MAX_DATA_BYTES >> 20) + " MB): " + f);
                    } else {
                        datas.add(f);
                    }
                }
            }
            File mesh = meshes.isEmpty() ? null : preferredMesh(meshes);
            if (mesh != null && mesh.length() > MAX_MESH_BYTES) {
                System.out.println("Skipped (larger than " + (MAX_MESH_BYTES >> 20) + " MB): " + mesh);
                mesh = null;
                datas.clear();
            }
            if (!datas.isEmpty()) {
                for (File d : datas) {
                    cases.add(new File[]{dir, mesh, d});
                }
            } else if (mesh != null) {
                cases.add(new File[]{dir, mesh, null});
            }
        }
        if (lname.startsWith("_") || lname.contains("tough4") || lname.equals("figures")) {
            return; //the whole folder is left out (TOUGH4 and helper folders)
        }
        for (File f : files) {
            if (f.isDirectory()) {
                discover(f, cases);
            }
        }
    }

    private static File preferredMesh(List<File> meshes) {
        for (File f : meshes) {
            if (f.getName().equals("MESH")) {
                return f;
            }
        }
        return meshes.get(0);
    }

    private static String relative(File root, File f) {
        String r = root.toURI().relativize(f.toURI()).getPath();
        return r.endsWith("/") ? r.substring(0, r.length() - 1) : r;
    }

    // ------------------------------------------------------------------ one case

    private static List<Result> runCase(final File mesh, final File data, int timeoutMin) {
        List<Result> out = new ArrayList<Result>();
        if (mesh == null) {
            out.add(new Result("mesh", "none in the folder: the output file cannot be read alone"));
            return out;
        }
        //1: unstructured, 2: Voro++ (the file tough2viewer.dat of the folder gives the geometry), 0: structured (checks the cartesian grid).
        //The output file is read after the main type of grid: Voro++ if the folder has tough2viewer.dat, otherwise unstructured.
        final File dat = new File(mesh.getParentFile(), "tough2viewer.dat");
        final int main = dat.isFile() ? 2 : 1;
        for (final int gridType : dat.isFile() ? new int[]{2, 1, 0} : new int[]{1, 0}) {
            final boolean readData = data != null && gridType == main;
            out.addAll(guarded(new Callable<List<Result>>() {
                public List<Result> call() {
                    return readCase(mesh, readData ? data : null, gridType, dat);
                }
            }, "mesh" + gridType, timeoutMin));
        }
        return out;
    }

    /** Details (with line numbers) of the errors of this run: written to the report only, they are not compared. */
    static final java.util.List<String> DETAILS = java.util.Collections.synchronizedList(new ArrayList<String>());

    private static List<Result> guarded(Callable<List<Result>> job, String label, int timeoutMin) {
        ExecutorService ex = Executors.newSingleThreadExecutor();
        Future<List<Result>> f = ex.submit(job);
        try {
            return f.get(timeoutMin, TimeUnit.MINUTES);
        } catch (TimeoutException e) {
            f.cancel(true);
            List<Result> r = new ArrayList<Result>();
            r.add(new Result(label, "TIMEOUT after " + timeoutMin + " min"));
            return r;
        } catch (Exception e) {
            List<Result> r = new ArrayList<Result>();
            r.add(new Result(label, "RUNNER ERROR " + where(e.getCause() != null ? e.getCause() : e)));
            return r;
        } finally {
            ex.shutdownNow();
        }
    }

    private static List<Result> readCase(File mesh, File data, int gridType, File dat) {
        List<Result> out = new ArrayList<Result>();
        GlobalVariables g = new GlobalVariables();
        Tough2Viewer.dataobj = g;
        String key = "mesh" + gridType;
        try {
            if (gridType == 2) {//as the Voro++ window: first the geometry of tough2viewer.dat
                g.tough2viewerdatfile = new ArrayList();
                boolean okDat = g.read_tough2viewer_file(dat);
                g.ID_grid_type = 2;
                if (!okDat) {
                    out.add(new Result("dat", "RETURNED FALSE"));
                }
            }
            boolean ok = g.read_MESH_file(mesh, gridType, 0);
            out.add(new Result(key, (ok ? "OK " : "RETURNED FALSE ") + meshSummary(g)));
        } catch (Throwable t) {
            out.add(new Result(key, "ERROR " + where(t) + " " + meshSummary(g)));
            return out;
        }
        if (data == null) {
            return out;
        }
        try {
            boolean ok = g.readDataFile5(data, new JProgressBar());
            out.add(new Result("data", (ok ? "OK " : "RETURNED FALSE ") + dataSummary(g)));
        } catch (Throwable t) {
            out.add(new Result("data", "ERROR " + where(t) + " " + dataSummary(g)));
        }
        return out;
    }

    /** Type of the error and method of the program where it happens (without line numbers, that change with every edit). */
    private static String where(Throwable t) {
        for (StackTraceElement e : t.getStackTrace()) {
            if (e.getClassName().startsWith("Tough2ViewerPRJ.")) {
                DETAILS.add(t + " at " + e);
                break;
            }
        }
        String top = "";
        for (StackTraceElement e : t.getStackTrace()) {
            if (e.getClassName().startsWith("Tough2ViewerPRJ.")) {
                top = e.getClassName().substring("Tough2ViewerPRJ.".length()) + "." + e.getMethodName();
                break;
            }
        }
        return t.getClass().getSimpleName() + (top.isEmpty() ? "" : "@" + top);
    }

    private static String meshSummary(GlobalVariables g) {
        try {
            int nb = g.get_nxyz();
            double sx = 0, sy = 0, sz = 0;
            long hash = 7;
            for (int i = 0; i < nb; i++) {
                sx += g.get_Xo(i);
                sy += g.get_Yo(i);
                sz += g.get_Zo(i);
                String nm = g.get_BlockName(i);
                hash = hash * 31 + (nm == null ? 0 : nm.hashCode());
            }
            double vol = 0;
            double[] bv = (double[]) field(g, "BlockVolume");
            if (bv != null) {
                for (double v : bv) {
                    vol += v;
                }
            }
            int[][] ct = (int[][]) field(g, "ConnectionTable");
            long ch = 11;
            if (ct != null) {
                for (int[] c : ct) {
                    ch = ch * 31 + c[0];
                    ch = ch * 31 + c[1];
                }
            }
            return "blocks=" + nb + " connections=" + g.get_n_connections() + " sumXYZ=" + num(sx) + "," + num(sy) + "," + num(sz)
                    + " volume=" + num(vol) + " names=" + Long.toHexString(hash) + " connTable=" + Long.toHexString(ch);
        } catch (Throwable t) {
            return "(summary failed: " + where(t) + ")";
        }
    }

    private static String dataSummary(GlobalVariables g) {
        try {
            StringBuilder sb = new StringBuilder();
            int nt = g.get_TimeSteps();
            sb.append("timeSteps=").append(nt).append(" variables=").append(g.get_number_of_variables());
            String[] vn = (String[]) field(g, "VariableNames");
            if (vn != null) {
                sb.append(" names=").append(String.join(",", vn));
            }
            double ts = 0;
            for (int i = 0; i < nt; i++) {
                ts += g.get_Times(i);
            }
            sb.append(" sumTimes=").append(num(ts));
            double[][][] d = (double[][][]) field(g, "dataArray");
            if (d != null) {
                double s = 0;
                long nan = 0, zero = 0, tot = 0;
                for (double[][] b : d) {
                    for (double[] t : b) {
                        for (double v : t) {
                            tot++;
                            if (v != v) {
                                nan++;
                            } else {
                                s += v;
                                if (v == 0) {
                                    zero++;
                                }
                            }
                        }
                    }
                }
                sb.append(" values=").append(tot).append(" sum=").append(num(s)).append(" nan=").append(nan).append(" zero=").append(zero);
            }
            float[][][] fl = (float[][][]) field(g, "FluxDataArray");
            if (fl != null && fl.length > 0) {
                double s = 0;
                long zero = 0, tot = 0;
                for (float[][] c : fl) {
                    for (float[] t : c) {
                        for (float v : t) {
                            tot++;
                            if (v == v) {
                                s += v;
                            }
                            if (v == 0) {
                                zero++;
                            }
                        }
                    }
                }
                String[] fn = g.getFLOWName();
                sb.append(" flows=").append(fl.length).append("x").append(fl[0].length).append("x").append(fl[0].length > 0 ? fl[0][0].length : 0)
                        .append(" flowNames=").append(fn == null ? "-" : String.join(",", fn)).append(" flowSum=").append(num(s))
                        .append(" flowZero=").append(zero);
            }
            return sb.toString();
        } catch (Throwable t) {
            return "(summary failed: " + where(t) + ")";
        }
    }

    private static Object field(Object o, String name) {
        try {
            Field f = GlobalVariables.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(o);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /** Number with 7 significant digits (the order of the sums does not change with the code, but the text has to be stable). */
    private static String num(double v) {
        return String.format(java.util.Locale.ROOT, "%.7e", v);
    }

    // ------------------------------------------------------------------ baseline file

    private static Map<String, String> readMap(File f) {
        Map<String, String> m = new LinkedHashMap<String, String>();
        try {
            for (String l : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                int i = l.lastIndexOf(" = ");
                if (l.isEmpty() || l.startsWith("#") || i < 0) {
                    continue;
                }
                m.put(l.substring(0, i), l.substring(i + 3));
            }
        } catch (IOException e) {
            System.err.println("Baseline not readable: " + e);
        }
        return m;
    }

    private static void writeMap(File f, Map<String, String> m) throws IOException {
        try (PrintWriter w = new PrintWriter(f, "UTF-8")) {
            w.println("# Baseline of the read regression test (tests/read_regression). Created with run_read_tests --update.");
            w.println("# Format: folder | mesh file | output file | step = result");
            for (Map.Entry<String, String> e : m.entrySet()) {
                w.println(e.getKey() + " = " + e.getValue());
            }
        }
    }
}
