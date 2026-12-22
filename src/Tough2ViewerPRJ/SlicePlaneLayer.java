package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.media.j3d.Appearance;
import javax.media.j3d.BranchGroup;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.Group;
import javax.media.j3d.PolygonAttributes;
import javax.media.j3d.QuadArray;
import javax.media.j3d.Shape3D;
import javax.media.j3d.TransparencyAttributes;
import javax.swing.SwingUtilities;
import javax.vecmath.Color3f;

/**
 * Slice planes of a 3D model window (legacy or beta), like the slices of ParaView: any number of planes (horizontal, vertical along
 * X, vertical along Y, or defined by a point and the normal vector) cut the model and are colored with the variable shown, using the
 * color scale of the window. The planes follow the variable and the time step of the window: call {@link #refresh()} every time they
 * change. The values are those of the blocks that contain each point of the plane (the nearest block), or an interpolation of the
 * nearest blocks when the plane is smooth.
 */
final class SlicePlaneLayer {

    static final int MAX_PLANES = 40;
    static final int HORIZONTAL = 0;
    static final int VERTICAL_ALONG_X = 1;//plane that contains the X axis direction: XZ plane, y = constant
    static final int VERTICAL_ALONG_Y = 2;//plane that contains the Y axis direction: YZ plane, x = constant
    static final int USER = 3;
    static final int MIN_RESOLUTION = 20;
    static final int MAX_RESOLUTION = 300;
    private static final int SMOOTH_NEIGHBOURS = 8;

    /** One slice plane (its definition and its drawing). */
    static final class Plane {

        int type = HORIZONTAL;
        double[] point = {0, 0, 0};
        double[] normal = {0, 0, 1};
        int resolution = 120;//samples along the first axis of the plane (X, or Y for the plane along Y, or the strike)
        int resolution2 = 120;//samples along the second axis of the plane (Y for the horizontal plane, Z for the vertical ones, or the dip)
        boolean smooth = false;//interpolation of the nearest blocks instead of the value of the block
        double opacity = 1.0;
        boolean visible = true;
        // state
        long version = 0;
        String computedKey = null;
        float[] verts;//scene coordinates, 4 per quad
        float[] colors;//3 per vertex
        int quads = -1;//-1: not computed
        BranchGroup node;
        TransparencyAttributes transparency;//of the node, changed while the node is in the scene

        Plane copyDefinition() {
            Plane p = new Plane();
            p.type = type;
            p.point = point.clone();
            p.normal = normal.clone();
            p.resolution = resolution;
            p.resolution2 = resolution2;
            p.smooth = smooth;
            p.opacity = opacity;
            p.visible = visible;
            return p;
        }

        String label() {
            java.util.Locale l = java.util.Locale.US;
            switch (type) {
                case HORIZONTAL:
                    return String.format(l, "Horizontal, Z = %.5g", point[2]);
                case VERTICAL_ALONG_X:
                    return String.format(l, "Vertical along X, Y = %.5g", point[1]);
                case VERTICAL_ALONG_Y:
                    return String.format(l, "Vertical along Y, X = %.5g", point[0]);
                default:
                    return String.format(l, "Plane through (%.4g, %.4g, %.4g), normal (%.3g, %.3g, %.3g)", point[0], point[1], point[2],
                            normal[0], normal[1], normal[2]);
            }
        }
    }

    private final GlobalVariables data = Tough2Viewer.dataobj;
    private final List<Runnable> listeners = new ArrayList<Runnable>();
    private final List<Plane> planes = new ArrayList<Plane>();
    private volatile int generation = 0;
    private String status = "No planes.";

    // scene
    private Group holder;
    private double[] real = {0, 0, 0};
    private float[] scene = {0, 0, 0};
    private float scale = 1;
    private double zFactor = 1;

    private final ExecutorService exec = Executors.newSingleThreadExecutor(new ThreadFactory() {
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "SlicePlaneLayer");
            t.setDaemon(true);
            return t;
        }
    });

    // ------------------------------------------------------------------ API
    /** Called (in the event thread) when the list of planes changes: the tree of the scene must be rebuilt. */
    void addListener(Runnable r) {
        listeners.add(r);
    }

    void removeListener(Runnable r) {
        listeners.remove(r);
    }

    int planeCount() {
        return planes.size();
    }

    Plane getPlane(int i) {
        return planes.get(i);
    }

    String planeLabel(int i) {
        return "Plane " + (i + 1) + ": " + planes.get(i).label();
    }

    boolean isPlaneVisible(int i) {
        return planes.get(i).visible;
    }

    void setPlaneVisible(int i, boolean visible) {
        planes.get(i).visible = visible;
        applyVisibility();
    }

    double getPlaneOpacity(int i) {
        return planes.get(i).opacity;
    }

    void setPlaneOpacity(int i, double opacity) {
        Plane p = planes.get(i);
        p.opacity = Math.max(0.05, Math.min(1.0, opacity));
        if (p.transparency != null) {
            setTransparency(p);//the node is in the scene: only its transparency changes
        }
    }

    private static void setTransparency(Plane p) {
        if (p.opacity < 0.999) {
            p.transparency.setTransparencyMode(TransparencyAttributes.NICEST);
            p.transparency.setTransparency((float) (1 - p.opacity));
        } else {
            p.transparency.setTransparencyMode(TransparencyAttributes.NONE);
            p.transparency.setTransparency(0f);
        }
    }

    /** What the layer shows now, for the settings window. */
    String getStatus() {
        return status;
    }

    /** Default plane of a type: through the middle of the model. */
    static Plane defaultPlane(int type) {
        GlobalVariables d = Tough2Viewer.dataobj;
        Plane p = new Plane();
        p.type = type;
        p.point = new double[]{0.5 * (d.get_xmin() + d.get_xmax()), 0.5 * (d.get_ymin() + d.get_ymax()), 0.5 * (d.get_zmin() + d.get_zmax())};
        switch (type) {
            case VERTICAL_ALONG_X:
                p.normal = new double[]{0, 1, 0};
                break;
            case VERTICAL_ALONG_Y:
                p.normal = new double[]{1, 0, 0};
                break;
            default:
                p.normal = new double[]{0, 0, 1};
        }
        return p;
    }

    /** Adds a plane (returns its index, or -1 if there are too many). */
    int addPlane(Plane p) {
        if (planes.size() >= MAX_PLANES) {
            return -1;
        }
        normalizeDefinition(p);
        p.version = 1;
        planes.add(p);
        changed();
        return planes.size() - 1;
    }

    /** Replaces the definition of a plane (the visibility is kept). */
    void updatePlane(int i, Plane def) {
        Plane p = planes.get(i);
        normalizeDefinition(def);
        p.type = def.type;
        p.point = def.point.clone();
        p.normal = def.normal.clone();
        p.resolution = def.resolution;
        p.resolution2 = def.resolution2;
        p.smooth = def.smooth;
        p.opacity = def.opacity;
        p.version++;
        detach(p);
        changed();
    }

    void removePlane(int i) {
        Plane p = planes.remove(i);
        detach(p);
        changed();
    }

    void removeAll() {
        for (Plane p : planes) {
            detach(p);
        }
        planes.clear();
        changed();
    }

    /** Shows or hides all the planes in the open 3D windows (eye of the folder of the tree). */
    static void applyVisibilityAll(boolean visible) {
        Tough2Viewer.dataobj.slicesVisible3D = visible;
        if (Tough2Viewer.tough2viewerGUI != null) {
            VoronoiBlockModel3D legacy = Tough2Viewer.tough2viewerGUI.VoronoiModel3D;
            if (legacy != null && legacy.getSliceLayer() != null) {
                legacy.getSliceLayer().applyVisibility();
            }
            BlockModel3D_BETA beta = Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta;
            if (beta != null && beta.getSliceLayer() != null) {
                beta.getSliceLayer().applyVisibility();
            }
        }
    }

    /**
     * Node of the layer for a (new) scene: the scene is rebuilt, for instance, when the Z factor changes. The planes are drawn again.
     *
     * @param real real coordinates of the origin of the model (x, y, z)
     * @param scene coordinates of the same point in the scene (x, y, z)
     * @param scale scale of the scene (x and y; z is also multiplied by zFactor)
     */
    Group createNode(double[] real, float[] scene, float scale, double zFactor) {
        boolean moved = this.scale != scale || this.zFactor != zFactor || !java.util.Arrays.equals(this.scene, scene)
                || !java.util.Arrays.equals(this.real, real);
        this.real = real.clone();
        this.scene = scene.clone();
        this.scale = scale;
        this.zFactor = zFactor;
        holder = new Group();
        holder.setCapability(Group.ALLOW_CHILDREN_EXTEND);
        holder.setCapability(Group.ALLOW_CHILDREN_WRITE);
        for (Plane p : planes) {
            p.node = null;
            if (moved) {
                p.computedKey = null;//the vertices are in the coordinates of the old scene
            }
        }
        applyVisibility();
        if (moved && !planes.isEmpty()) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    update();
                }
            });
        }
        return holder;
    }

    /** To be called when the variable or the time step of the window changed. It does nothing if nothing changed. */
    void refresh() {
        if (planes.isEmpty()) {
            return;
        }
        String key = dataKey();
        for (Plane p : planes) {
            if (p.computedKey == null || !p.computedKey.equals(key + "#" + p.version)) {
                update();
                return;
            }
        }
    }

    // ------------------------------------------------------------------ computing
    private String dataKey() {
        int v = data.get_actualVariableToPlot();
        int t = data.get_actualTimeToPlot();
        return v + "/" + t + "/" + data.get_logaritmicscale() + "/" + data.get_GlobalScale(v, 0) + "/" + data.get_GlobalScale(v, 1);
    }

    private void changed() {
        if (planes.isEmpty()) {
            status = "No planes.";
        }
        applyVisibility();
        fireChanged();
        update();
    }

    /** The error and the first lines of the program where it happened, for the log file. */
    private static String where(Throwable t) {
        StringBuilder sb = new StringBuilder(t.toString());
        int n = 0;
        for (StackTraceElement e : t.getStackTrace()) {
            sb.append(" at ").append(e.getClassName().replace("Tough2ViewerPRJ.", "")).append('.').append(e.getMethodName()).append(':').append(e.getLineNumber());
            if (++n >= 4) {
                break;
            }
        }
        return sb.toString();
    }

    private void fireChanged() {
        for (Runnable r : new ArrayList<Runnable>(listeners)) {
            try {
                r.run();
            } catch (RuntimeException ex) {
                Tough2Viewer.toLogFile("Slice planes: " + where(ex));
            }
        }
    }

    private static final class Job {

        Plane plane;
        long version;
        Plane def;
    }

    private void update() {
        final int v = data.get_actualVariableToPlot();
        final int t = Math.max(0, Math.min(data.get_TimeSteps() - 1, data.get_actualTimeToPlot()));
        final String key = dataKey();
        final List<Job> jobs = new ArrayList<Job>();
        for (Plane p : planes) {
            String done = p.computedKey;
            if (done == null || !done.equals(key + "#" + p.version)) {
                Job j = new Job();
                j.plane = p;
                j.version = p.version;
                j.def = p.copyDefinition();
                jobs.add(j);
            }
        }
        if (jobs.isEmpty()) {
            return;
        }
        generation++;
        final int gen = generation;
        try {
            data.prepareSampling();
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("Slice planes: " + where(ex));
            return;
        }
        final ColorMap cm = new ColorMap(v);
        final double[] rl = real.clone();
        final float[] sc = scene.clone();
        final float scl = scale;
        final double zf = zFactor;
        final double[] lim = limits();
        final boolean regular = data.regularGridSize() != null;
        exec.submit(new Runnable() {
            public void run() {
                try {
                    final Result[] res = new Result[jobs.size()];
                    for (int i = 0; i < res.length && gen == generation; i++) {
                        res[i] = build(jobs.get(i).def, lim, t, v, cm, rl, sc, scl, zf, regular);
                    }
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (gen != generation) {
                                return;
                            }
                            for (int i = 0; i < res.length; i++) {
                                Plane p = jobs.get(i).plane;
                                p.verts = res[i].verts;
                                p.colors = res[i].colors;
                                p.quads = res[i].quads;
                                p.computedKey = key + "#" + jobs.get(i).version;
                                detach(p);
                            }
                            applyVisibility();
                            updateStatus();
                            fireChanged();
                        }
                    });
                } catch (Throwable ex) {
                    Tough2Viewer.toLogFile("Slice planes: " + where(ex));
                }
            }
        });
    }

    private void updateStatus() {
        int empty = 0;
        for (Plane p : planes) {
            if (p.quads == 0) {
                empty++;
            }
        }
        String vn = "";
        try {
            vn = data.get_variables_name(data.get_actualVariableToPlot());
        } catch (RuntimeException ex) {
            //the name is only a label
        }
        status = planes.size() + " plane" + (planes.size() == 1 ? "" : "s") + ", colored with " + vn + "."
                + (empty > 0 ? " " + empty + " of them do not cut the model." : "");
    }

    /** Limits of the model with a margin of half a block (the values are at the centers of the blocks): xmin,xmax,ymin,ymax,zmin,zmax. */
    private double[] limits() {
        double[] lo = {data.get_xmin(), data.get_ymin(), data.get_zmin()};
        double[] hi = {data.get_xmax(), data.get_ymax(), data.get_zmax()};
        double[] m = new double[3];
        int[] size = null;
        try {
            size = data.regularGridSize();
        } catch (RuntimeException ex) {
            //no regular grid
        }
        if (size != null) {
            for (int a = 0; a < 3; a++) {
                m[a] = size[a] > 1 ? 0.5 * (hi[a] - lo[a]) / (size[a] - 1) : 0;
            }
        } else {
            double vol = (hi[0] - lo[0]) * (hi[1] - lo[1]) * (hi[2] - lo[2]);
            int n = Math.max(1, data.get_nxyz());
            double h = vol > 0 ? Math.cbrt(vol / n) : 0;
            for (int a = 0; a < 3; a++) {
                m[a] = Math.min(0.5 * h, 0.1 * (hi[a] - lo[a]));
            }
        }
        return new double[]{lo[0] - m[0], hi[0] + m[0], lo[1] - m[1], hi[1] + m[1], lo[2] - m[2], hi[2] + m[2]};
    }

    private static final class Result {

        float[] verts;
        float[] colors;
        int quads;
    }

    /** Colors of the values: the same scale, limits and logarithmic option as the blocks of the window. */
    private final class ColorMap {

        final Color3f[] scale;
        final boolean log = data.get_logaritmicscale();
        final double lo, hi, range;

        ColorMap(int v) {
            Color3f[] sc = data.getColo3fscale();
            if (sc == null || sc.length == 0) {
                try {
                    data.GetColorArray3f();//the color scale chosen by the user
                } catch (RuntimeException ex) {
                    //a rainbow is used
                }
                sc = data.getColo3fscale();
            }
            if (sc == null || sc.length == 0) {
                sc = new Color3f[64];
                for (int i = 0; i < sc.length; i++) {
                    java.awt.Color c = java.awt.Color.getHSBColor(0.66f * (1f - i / (float) (sc.length - 1)), 0.85f, 0.95f);
                    sc[i] = new Color3f(c);
                }
            }
            scale = sc;
            double a = data.get_GlobalScale(v, 0), b = data.get_GlobalScale(v, 1);
            if (log) {
                a = Math.log10(a);
                b = Math.log10(b);
            }
            lo = a;
            hi = b;
            range = hi - lo > 0 ? hi - lo : 1.0;
        }

        void put(float value, float[] out, int pos) {
            double x = log ? Math.log10(value) : value;
            float r, g, b;
            if (x < lo || x != x) {
                r = g = b = 0.1f;
            } else if (x > hi) {
                r = g = b = 0.9f;
            } else {
                Color3f c = scale[(int) ((x - lo) / range * (scale.length - 1))];
                r = c.x;
                g = c.y;
                b = c.z;
            }
            out[pos] = r;
            out[pos + 1] = g;
            out[pos + 2] = b;
        }
    }

    private Result build(Plane def, double[] lim, int t, int v, ColorMap cm, double[] rl, float[] sc, float scl, double zf, boolean regular) {
        double[] n = def.normal;
        double[] u, w;//axes of the plane: the first and the second one
        if (def.type == HORIZONTAL) {
            u = new double[]{1, 0, 0};
            w = new double[]{0, 1, 0};
        } else if (def.type == VERTICAL_ALONG_X) {
            u = new double[]{1, 0, 0};
            w = new double[]{0, 0, 1};
        } else if (def.type == VERTICAL_ALONG_Y) {
            u = new double[]{0, 1, 0};
            w = new double[]{0, 0, 1};
        } else {//the strike (horizontal) and the dip (up the plane)
            double[] ref = Math.abs(n[2]) < 0.9 ? new double[]{0, 0, 1} : new double[]{1, 0, 0};
            u = normalize(cross(ref, n));
            w = cross(n, u);
        }
        double smin = Double.MAX_VALUE, smax = -Double.MAX_VALUE, tmin = Double.MAX_VALUE, tmax = -Double.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            double[] c = {(i & 1) == 0 ? lim[0] : lim[1], (i & 2) == 0 ? lim[2] : lim[3], (i & 4) == 0 ? lim[4] : lim[5]};
            double dx = c[0] - def.point[0], dy = c[1] - def.point[1], dz = c[2] - def.point[2];
            double s = dx * u[0] + dy * u[1] + dz * u[2];
            double tt = dx * w[0] + dy * w[1] + dz * w[2];
            smin = Math.min(smin, s);
            smax = Math.max(smax, s);
            tmin = Math.min(tmin, tt);
            tmax = Math.max(tmax, tt);
        }
        double ls = smax - smin, lt = tmax - tmin;
        int n1 = def.resolution;//the samples of each direction are chosen by the user: a thin model needs more vertical samples
        int n2 = def.resolution2;
        double ds = ls / n1, dt = lt / n2;
        double tolx = 1e-6 * (lim[1] - lim[0]) + 1e-9, toly = 1e-6 * (lim[3] - lim[2]) + 1e-9, tolz = 1e-6 * (lim[5] - lim[4]) + 1e-9;
        //centers of the quads that are inside of the limits of the model
        float[] pts = new float[3 * n1 * n2];
        int[] cell = new int[n1 * n2];
        int np = 0;
        for (int j = 0; j < n2; j++) {
            for (int i = 0; i < n1; i++) {
                double s = smin + (i + 0.5) * ds, tt = tmin + (j + 0.5) * dt;
                double x = def.point[0] + s * u[0] + tt * w[0];
                double y = def.point[1] + s * u[1] + tt * w[1];
                double z = def.point[2] + s * u[2] + tt * w[2];
                if (x < lim[0] - tolx || x > lim[1] + tolx || y < lim[2] - toly || y > lim[3] + toly || z < lim[4] - tolz || z > lim[5] + tolz) {
                    continue;
                }
                pts[3 * np] = (float) x;
                pts[3 * np + 1] = (float) y;
                pts[3 * np + 2] = (float) z;
                cell[np] = i + n1 * j;
                np++;
            }
        }
        float[] vals = data.sampleBlocks(pts, np, t, v, def.smooth ? SMOOTH_NEIGHBOURS : 1, !regular);
        int quads = 0;
        for (int p = 0; p < np; p++) {
            if (vals[p] == vals[p]) {
                quads++;
            }
        }
        Result r = new Result();
        r.quads = quads;
        r.verts = new float[quads * 12];
        r.colors = new float[quads * 12];
        int q = 0;
        for (int p = 0; p < np; p++) {
            if (!(vals[p] == vals[p])) {
                continue;
            }
            int i = cell[p] % n1, j = cell[p] / n1;
            double[][] corner = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
            for (int c = 0; c < 4; c++) {
                double s = smin + corner[c][0] * ds, tt = tmin + corner[c][1] * dt;
                double x = def.point[0] + s * u[0] + tt * w[0];
                double y = def.point[1] + s * u[1] + tt * w[1];
                double z = def.point[2] + s * u[2] + tt * w[2];
                int o = 12 * q + 3 * c;
                r.verts[o] = (float) ((x - rl[0]) * scl + sc[0]);
                r.verts[o + 1] = (float) ((y - rl[1]) * scl + sc[1]);
                r.verts[o + 2] = (float) ((z - rl[2]) * scl * zf + sc[2]);
                cm.put(vals[p], r.colors, o);
            }
            q++;
        }
        return r;
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] normalize(double[] a) {
        double l = Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
        return l > 0 ? new double[]{a[0] / l, a[1] / l, a[2] / l} : a.clone();
    }

    /** The normal vector has length 1; the axis aligned planes use exactly the axis. */
    private static void normalizeDefinition(Plane p) {
        switch (p.type) {
            case HORIZONTAL:
                p.normal = new double[]{0, 0, 1};
                break;
            case VERTICAL_ALONG_X:
                p.normal = new double[]{0, 1, 0};
                break;
            case VERTICAL_ALONG_Y:
                p.normal = new double[]{1, 0, 0};
                break;
            default:
                p.normal = normalize(p.normal);
        }
        p.resolution = Math.max(MIN_RESOLUTION, Math.min(MAX_RESOLUTION, p.resolution));
        p.resolution2 = Math.max(MIN_RESOLUTION, Math.min(MAX_RESOLUTION, p.resolution2));
        p.opacity = Math.max(0.05, Math.min(1.0, p.opacity));
    }

    // ------------------------------------------------------------------ scene
    private void detach(Plane p) {
        if (p.node != null) {
            p.node.detach();
            p.node = null;
        }
        p.transparency = null;
    }

    /** Puts in the scene the planes that are visible (and takes away the others). */
    void applyVisibility() {
        if (holder == null) {
            return;
        }
        boolean all = data.slicesVisible3D;
        for (Plane p : planes) {
            boolean show = all && p.visible && p.quads > 0 && p.verts != null;
            if (p.node != null && (!show || p.node.getParent() == null)) {
                detach(p);
            }
            if (show && p.node == null) {
                p.node = buildNode(p);
                holder.addChild(p.node);
            }
        }
    }

    private BranchGroup buildNode(Plane p) {
        QuadArray qa = new QuadArray(p.quads * 4, GeometryArray.COORDINATES | GeometryArray.COLOR_3);
        qa.setCoordinates(0, p.verts);
        qa.setColors(0, p.colors);
        Appearance ap = new Appearance();//no material: the colors of the vertices are shown as they are
        PolygonAttributes pa = new PolygonAttributes(PolygonAttributes.POLYGON_FILL, PolygonAttributes.CULL_NONE, 0f);
        ap.setPolygonAttributes(pa);
        p.transparency = new TransparencyAttributes();
        p.transparency.setCapability(TransparencyAttributes.ALLOW_MODE_WRITE);
        p.transparency.setCapability(TransparencyAttributes.ALLOW_VALUE_WRITE);
        setTransparency(p);
        ap.setTransparencyAttributes(p.transparency);
        BranchGroup bg = new BranchGroup();
        bg.setCapability(BranchGroup.ALLOW_DETACH);
        bg.addChild(new Shape3D(qa, ap));
        return bg;
    }
}
