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
 * The last models loaded with an input window (VORO++, BOAST), at most {@link #MAX}, saved in an ini file. A model is the set of
 * files loaded, by type of file; the main file identifies it.
 */
final class ModelHistory {

    static final int MAX = 10;

    /** One model: type of file -> path, and the time at which it was loaded. */
    static final class Entry {

        final Map<String, String> files = new LinkedHashMap<String, String>();
        long time;
        private final String[] mainKeys;

        Entry(String[] mainKeys) {
            this.mainKeys = mainKeys;
        }

        /** The main file of the model (the first main key present), or null. */
        File mainFile() {
            for (String k : mainKeys) {
                String v = files.get(k);
                if (v != null && !v.isEmpty()) {
                    return new File(v);
                }
            }
            return null;
        }

        boolean exists() {
            File d = mainFile();
            return d != null && d.isFile();
        }

        /** Short text for a menu: the folder of the model and the folder that contains it. */
        String label() {
            File d = mainFile();
            if (d == null) {
                return "?";
            }
            File dir = d.getAbsoluteFile().getParentFile();
            String s = dir == null ? d.getName() : dir.getName();
            File up = dir == null ? null : dir.getParentFile();
            if (up != null && !up.getName().isEmpty()) {
                s += "   (" + up.getName() + ")";
            }
            return s;
        }

        String tooltip() {
            StringBuilder b = new StringBuilder("<html>");
            for (Map.Entry<String, String> e : files.entrySet()) {
                b.append("<b>").append(e.getKey()).append("</b>: ").append(e.getValue().replace("&", "&amp;").replace("<", "&lt;")).append("<br>");
            }
            if (time > 0) {
                b.append(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm").format(new java.util.Date(time)));
            }
            return b.append("</html>").toString();
        }
    }

    private final String fileName;
    private final String[] mainKeys;

    /** fileName: the ini file (in the folder of the program); mainKeys: the types of file that identify a model, by preference. */
    ModelHistory(String fileName, String... mainKeys) {
        this.fileName = fileName;
        this.mainKeys = mainKeys;
    }

    private File file() {
        return new File(Tough2ViewerPRJ.AppFiles.path(fileName));
    }

    /** The models, the last one loaded first. Empty if there is no history. */
    synchronized List<Entry> load() {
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
                    cur = new Entry(mainKeys);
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
                    } else if (!v.isEmpty() && !v.equals("none") && !v.equals("null")) {
                        cur.files.put(k, v);
                    }
                }
            }
        } catch (IOException e) {
            Tough2Viewer.toLogFile("Unable to read " + f + ": " + e);
        }
        List<Entry> ok = new ArrayList<Entry>();
        for (Entry e : r) {
            if (e.mainFile() != null && ok.size() < MAX) {
                ok.add(e);
            }
        }
        return ok;
    }

    /** Puts the model at the top of the history (a model with the same main file is replaced). Never throws. */
    synchronized void record(Map<String, String> files) {
        try {
            Entry n = new Entry(mainKeys);
            n.time = System.currentTimeMillis();
            for (Map.Entry<String, String> e : files.entrySet()) {
                String v = e.getValue();
                if (v != null && !v.isEmpty() && !v.equals("none") && !v.equals("null")) {
                    n.files.put(e.getKey(), v);
                }
            }
            if (n.mainFile() == null) {
                return;
            }
            String key = n.mainFile().getAbsolutePath();
            List<Entry> out = new ArrayList<Entry>();
            out.add(n);
            for (Entry e : load()) {
                if (!e.mainFile().getAbsolutePath().equals(key) && out.size() < MAX) {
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
            Tough2Viewer.toLogFile("ModelHistory.record: " + e);
        }
    }

    /** The menu of the arrow of a "Load Last" button: the models, most recent first; load is called with the one chosen. */
    javax.swing.JPopupMenu menu(final java.util.function.Consumer<Entry> load) {
        javax.swing.JPopupMenu menu = new javax.swing.JPopupMenu();
        List<Entry> h = load();
        if (h.isEmpty()) {
            javax.swing.JMenuItem none = new javax.swing.JMenuItem("No model loaded yet");
            none.setEnabled(false);
            menu.add(none);
            return menu;
        }
        int n = 1;
        for (final Entry e : h) {
            boolean there = e.exists();
            javax.swing.JMenuItem it = new javax.swing.JMenuItem(n + "  " + e.label() + (there ? "" : "   [file not found]"));
            it.setToolTipText(e.tooltip());
            it.setEnabled(there);
            it.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent ev) {
                    load.accept(e);
                }
            });
            menu.add(it);
            n++;
        }
        return menu;
    }
}
