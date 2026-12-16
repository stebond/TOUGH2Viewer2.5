package Tough2ViewerPRJ;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The last models of MODFLOW 6 that have been loaded (at most {@link #MAX}), saved in the file modflow_history.ini.
 * Every model is the set of files that was loaded (tough2viewer.dat, heads, results of transport, grid, flows...), by type.
 */
final class ModflowHistory {

    static final int MAX = 10;
    private static final String FILE = "modflow_history.ini";

    /** One model: type of file (dat, hds, ucn, grb, cbc, ic, npf, chd, wel, ghb...) -> path. */
    static final class Entry {

        final Map<String, String> files = new LinkedHashMap<String, String>();
        long time;

        File dat() {
            String d = files.get("dat");
            return d == null ? null : new File(d);
        }

        boolean exists() {
            File d = dat();
            return d != null && d.isFile();
        }

        /** Short text for a menu: the folder of the model and the folder that contains it. */
        String label() {
            File d = dat();
            if (d == null) {
                return "?";
            }
            File dir = d.getAbsoluteFile().getParentFile();
            String name = dir == null ? d.getName() : dir.getName();
            File up = dir == null ? null : dir.getParentFile();
            String s = name;
            if (up != null && !up.getName().isEmpty()) {
                s += "   (" + up.getName() + ")";
            }
            return s;
        }

        String tooltip() {
            StringBuilder b = new StringBuilder("<html>");
            for (Map.Entry<String, String> e : files.entrySet()) {
                b.append("<b>").append(e.getKey()).append("</b>: ").append(escape(e.getValue())).append("<br>");
            }
            if (time > 0) {
                b.append(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date(time)));
            }
            return b.append("</html>").toString();
        }

        private static String escape(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;");
        }
    }

    private ModflowHistory() {
    }

    private static File file() {
        return new File(Tough2ViewerPRJ.AppFiles.path(FILE));
    }

    /** The models, the last one loaded first. Empty if there is no history. */
    static synchronized List<Entry> load() {
        List<Entry> r = new ArrayList<Entry>();
        File f = file();
        if (!f.isFile()) {
            return r;
        }
        try {
            Entry cur = null;
            for (String line : Files.readAllLines(f.toPath(), StandardCharsets.UTF_8)) {
                line = line.trim();
                if (line.equals("model")) {
                    cur = new Entry();
                    r.add(cur);
                } else if (cur != null && line.contains("=")) {
                    int i = line.indexOf('=');
                    String k = line.substring(0, i).trim();
                    String v = line.substring(i + 1).trim();
                    if (k.equals("time")) {
                        try {
                            cur.time = Long.parseLong(v);
                        } catch (NumberFormatException ex) {
                            cur.time = 0;
                        }
                    } else if (!v.isEmpty() && !v.equals("none")) {
                        cur.files.put(k, v);
                    }
                }
            }
        } catch (IOException e) {
            Tough2Viewer.toLogFile("Unable to read " + f + ": " + e);
        }
        List<Entry> ok = new ArrayList<Entry>();
        for (Entry e : r) {
            if (e.dat() != null && ok.size() < MAX) {
                ok.add(e);
            }
        }
        return ok;
    }

    /** Puts the model at the top of the history (a model with the same tough2viewer.dat is replaced). Never throws. */
    static synchronized void record(Map<String, String> files) {
        try {
            String dat = files.get("dat");
            if (dat == null || dat.isEmpty() || dat.equals("none")) {
                return;
            }
            List<Entry> all = load();
            Entry n = new Entry();
            n.time = System.currentTimeMillis();
            for (Map.Entry<String, String> e : files.entrySet()) {
                if (e.getValue() != null && !e.getValue().isEmpty() && !e.getValue().equals("none")) {
                    n.files.put(e.getKey(), e.getValue());
                }
            }
            List<Entry> out = new ArrayList<Entry>();
            out.add(n);
            String key = new File(dat).getAbsolutePath();
            for (Entry e : all) {
                if (!e.dat().getAbsolutePath().equals(key) && out.size() < MAX) {
                    out.add(e);
                }
            }
            StringBuilder b = new StringBuilder();
            for (Entry e : out) {
                b.append("model\n").append("time=").append(e.time).append("\n");
                for (Map.Entry<String, String> x : e.files.entrySet()) {
                    b.append(x.getKey()).append("=").append(x.getValue()).append("\n");
                }
            }
            Files.write(file().toPath(), b.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException | RuntimeException e) {
            Tough2Viewer.toLogFile("ModflowHistory.record: " + e);
        }
    }
}
