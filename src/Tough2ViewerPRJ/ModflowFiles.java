package Tough2ViewerPRJ;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The files written by MODFLOW 6 in the folder of the model. When several files have the same type the most probable one is the
 * first: the one that the GWF model uses (name files mfsim.nam, gwf.nam and OC package), then the files that are not of the
 * transport models (GWT, GWE), then the newest one.
 */
final class ModflowFiles {

    /** One type of file: key, text for the user and extensions. */
    static final class Type {

        final String key;
        final String label;
        final String[] extensions;

        Type(String key, String label, String... extensions) {
            this.key = key;
            this.label = label;
            this.extensions = extensions;
        }

        boolean matches(String name) {
            String n = name.toLowerCase(Locale.ROOT);
            for (String e : extensions) {
                if (n.endsWith("." + e)) {
                    return true;
                }
            }
            return false;
        }
    }

    /** The types, in the order in which the files are loaded (the boundary conditions need the results of the model). */
    static final Type[] TYPES = {
        new Type("hds", "Heads (.hds)", "hds", "bhd"),
        new Type("ucn", "Transport results (.ucn)", "ucn"),
        new Type("grb", "Grid (.grb)", "grb"),
        new Type("cbc", "Flows (.cbc)", "cbc"),
        new Type("ic", "Initial heads (.ic)", "ic"),
        new Type("npf", "Flow properties (.npf)", "npf"),
        new Type("chd", "Constant head (.chd)", "chd"),
        new Type("ghb", "General head (.ghb)", "ghb"),
        new Type("riv", "River (.riv)", "riv"),
        new Type("drn", "Drain (.drn)", "drn"),
        new Type("wel", "Well (.wel)", "wel"),
        new Type("rch", "Recharge (.rch)", "rch"),
        new Type("evt", "Evapotranspiration (.evt)", "evt")};

    private ModflowFiles() {
    }

    /** The files of the folder for every type (only the types with at least one file), the most probable first. */
    static Map<Type, List<File>> scan(File folder) {
        Map<Type, List<File>> r = new LinkedHashMap<Type, List<File>>();
        File[] all = folder == null ? null : folder.listFiles();
        if (all == null) {
            return r;
        }
        final Set<String> used = referencedByGwf(folder);
        for (Type t : TYPES) {
            List<File> l = new ArrayList<File>();
            for (File f : all) {
                if (f.isFile() && t.matches(f.getName())) {
                    l.add(f);
                }
            }
            if (t.key.equals("ucn")) {
                // the results of the transport models (GWT, GWE) are usually in the sub-folders gwt, gwe...
                for (File d : all) {
                    File[] sub = d.isDirectory() ? d.listFiles() : null;
                    if (sub == null) {
                        continue;
                    }
                    for (File f : sub) {
                        if (f.isFile() && t.matches(f.getName())) {
                            l.add(f);
                        }
                    }
                }
            }
            if (!l.isEmpty()) {
                Collections.sort(l, new Comparator<File>() {
                    public int compare(File a, File b) {
                        int c = score(b, used) - score(a, used);
                        if (c != 0) {
                            return c;
                        }
                        c = Long.compare(b.lastModified(), a.lastModified());
                        return c != 0 ? c : a.getName().compareToIgnoreCase(b.getName());
                    }
                });
                r.put(t, l);
            }
        }
        return r;
    }

    private static int score(File f, Set<String> used) {
        String n = f.getName().toLowerCase(Locale.ROOT);
        int s = 0;
        if (used.contains(n)) {
            s += 100;
        }
        if (n.contains("gwt") || n.contains("gwe") || n.contains("ucn")) {
            s -= 50;
        }
        if (n.contains("gwf") || n.startsWith("flow")) {
            s += 10;
        }
        return s;
    }

    /** Names (lower case) of the files that the flow model (GWF) names in its name file and in the OC package, and the grid files of its discretization. */
    static Set<String> referencedByGwf(File folder) {
        Set<String> used = new HashSet<String>();
        List<File> nameFiles = new ArrayList<File>();
        File sim = new File(folder, "mfsim.nam");
        boolean fromSim = false;
        if (sim.isFile()) {
            for (String[] t : tokens(sim)) {
                if (t.length >= 2 && t[0].equalsIgnoreCase("GWF6")) {
                    nameFiles.add(new File(folder, clean(t[1])));
                    fromSim = true;
                }
            }
        }
        if (!fromSim) {
            File[] l = folder.listFiles();
            if (l != null) {
                for (File f : l) {
                    String n = f.getName().toLowerCase(Locale.ROOT);
                    if (f.isFile() && n.endsWith(".nam") && !n.equals("mfsim.nam") && !n.contains("gwt") && !n.contains("gwe")) {
                        nameFiles.add(f);
                    }
                }
            }
        }
        for (File nf : nameFiles) {
            for (String[] t : tokens(nf)) {
                if (t.length < 2 || !t[0].toUpperCase(Locale.ROOT).matches("[A-Z0-9]+6")) {
                    continue;
                }
                String file = clean(t[1]).toLowerCase(Locale.ROOT);
                used.add(file);
                String type = t[0].toUpperCase(Locale.ROOT);
                if (type.equals("DISU6") || type.equals("DISV6") || type.equals("DIS6")) {
                    used.add(file + ".grb");//the grid file has the name of the discretization file
                }
                if (type.equals("OC6")) {
                    for (String[] o : tokens(new File(folder, clean(t[1])))) {
                        for (int i = 0; i + 1 < o.length; i++) {
                            if (o[i].equalsIgnoreCase("FILEOUT")) {
                                used.add(clean(o[i + 1]).toLowerCase(Locale.ROOT));
                            }
                        }
                    }
                }
            }
        }
        return used;
    }

    private static String clean(String s) {
        String r = s.replace("\"", "").replace("'", "");
        while (r.startsWith("./") || r.startsWith(".\\")) {
            r = r.substring(2);
        }
        return r;
    }

    /** Lines of a text file as words, without comments (empty if the file cannot be read). */
    private static List<String[]> tokens(File f) {
        List<String[]> r = new ArrayList<String[]>();
        try {
            for (String l : Files.readAllLines(f.toPath(), StandardCharsets.ISO_8859_1)) {
                int c = l.indexOf('#');
                if (c >= 0) {
                    l = l.substring(0, c);
                }
                l = l.trim();
                if (!l.isEmpty()) {
                    r.add(l.split("\\s+"));
                }
            }
        } catch (IOException ex) {
            //the file is not there or not readable: no information from it
        }
        return r;
    }
}
