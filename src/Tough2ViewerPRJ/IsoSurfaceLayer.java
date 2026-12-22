package Tough2ViewerPRJ;

import java.awt.Color;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.media.j3d.Appearance;
import javax.media.j3d.BranchGroup;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.Group;
import javax.media.j3d.IndexedTriangleArray;
import javax.media.j3d.Material;
import javax.media.j3d.PolygonAttributes;
import javax.media.j3d.Shape3D;
import javax.media.j3d.TransparencyAttributes;
import javax.swing.SwingUtilities;
import javax.vecmath.Color3f;

/**
 * Isosurfaces of the variable shown in a 3D model window (legacy or beta): N levels evenly spaced between the minimum and the
 * maximum of the variable (over all the time steps), computed on a regular grid with the marching tetrahedra of IsoMesher and
 * drawn in the coordinates of the scene (like the pathlines). The levels follow the variable and the time step of the window:
 * call {@link #refresh()} every time they change. A variable with a constant value has no isosurfaces.
 */
final class IsoSurfaceLayer {

    static final int MAX_LEVELS = 60;
    private static final int DEFAULT_GRID = 18;//points of the resampled grid (unstructured models) along the longest side
    static final int MAX_GRID = 36;
    private static final int MIN_GRID = 5;

    /** One isosurface. */
    static final class Level {

        double value;
        Color color;
        boolean visible = true;
        Color scaleColor;//color of the color scale of the Viewer for this level
        boolean customColor = false;//color chosen by the user
        double opacity = -1;//chosen by the user (0..1); negative: automatic
        IsoMesher.Mesh mesh;
        BranchGroup node;
    }

    private final GlobalVariables data = Tough2Viewer.dataobj;
    private final List<Runnable> listeners = new ArrayList<Runnable>();
    private final List<Level> levels = new ArrayList<Level>();
    private int count = 0;
    private int levelVar = -1;//variable and number of levels the current levels were computed for
    private int levelCount = -1;
    private int meshStep = -1;//time step of the current meshes
    private volatile int generation = 0;
    private String status = "";

    // scene
    private Group holder;
    private double[] real = {0, 0, 0};
    private float[] scene = {0, 0, 0};
    private float scale = 1;
    private double zFactor = 1;

    // grid (built the first time it is needed)
    private boolean gridChecked = false;
    private boolean gridOk = false;
    private boolean regular;
    private int bnx, bny, bnz;
    private float[][] baseCoords;
    private final Map<Integer, float[][]> resampled = new HashMap<Integer, float[][]>();//variable -> [time][point]
    private final Map<Integer, double[]> ranges = new HashMap<Integer, double[]>();
    private int smooth = 2;//refinement of the grid of the display (1 = none): more points, smoother surfaces
    private int gridMax = DEFAULT_GRID;
    private int refSmooth = 1;
    private float[][] refCoords;
    private int rx, ry, rz;

    private final ExecutorService exec = Executors.newSingleThreadExecutor(new ThreadFactory() {
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "IsoSurfaceLayer");
            t.setDaemon(true);
            return t;
        }
    });

    // ------------------------------------------------------------------ API
    /** Called (in the event thread) when the list of levels changes: the tree of the scene must be rebuilt. */
    void addListener(Runnable r) {
        listeners.add(r);
    }

    void removeListener(Runnable r) {
        listeners.remove(r);
    }

    int getSmooth() {
        return smooth;
    }

    /** Refinement of the grid (1, 2, 4 or 8): the surfaces are computed on more points, so they are smoother and more detailed. */
    void setSmooth(int sm) {
        if (sm != smooth) {
            smooth = Math.max(1, Math.min(8, sm));
            meshStep = -1;
            update();
        }
    }

    int getGridMax() {
        return gridMax;
    }

    /** True if the model is a regular grid: the surfaces use the blocks themselves (the resolution of the grid cannot be changed). */
    boolean isRegularGrid() {
        checkGrid();
        return regular;
    }

    /** Points of the grid on which the values of an unstructured model are interpolated, along the longest side of the model. */
    void setGridMax(int n) {
        n = Math.max(MIN_GRID, Math.min(MAX_GRID, n));
        if (n == gridMax) {
            return;
        }
        gridMax = n;
        gridChecked = false;
        refCoords = null;
        resampled.clear();
        ranges.clear();
        levelVar = -1;//the range of the variable depends on the grid: the levels are computed again
        update();
    }

    int getCount() {
        return count;
    }

    /** Sets the number of isosurfaces (0 removes them) and recomputes them for the variable and time step of the window. */
    void setCount(int n) {
        count = Math.max(0, Math.min(MAX_LEVELS, n));
        update();
    }

    int levelCount() {
        return levels.size();
    }

    /** Text of the level for the tree of the scene: variable and value. */
    String levelLabel(int i) {
        Level l = levels.get(i);
        String name = "";
        try {
            name = data.get_variables_name(levelVar);
        } catch (RuntimeException ex) {
            //the name is only a label
        }
        return (name == null || name.isEmpty() ? "level" : name) + " = " + String.format(java.util.Locale.US, "%.5g", l.value);
    }

    /** Triangles of the mesh of a level (0 while it is being computed). */
    int levelTriangles(int i) {
        IsoMesher.Mesh m = levels.get(i).mesh;
        return m == null ? 0 : m.triangleCount();
    }

    /** Opacity (0..1) of a level: the one chosen by the user or, by default, semi-transparent when the surfaces are nested. */
    double getLevelOpacity(int i) {
        return opacityOf(levels.get(i));
    }

    private double opacityOf(Level l) {
        return l.opacity >= 0 ? l.opacity : (count > 1 ? 0.45 : 1.0);
    }

    void setLevelOpacity(int i, double opacity) {
        levels.get(i).opacity = Math.max(0.05, Math.min(1.0, opacity));
        redrawLevel(levels.get(i));
    }

    void setLevelColor(int i, Color c) {
        Level l = levels.get(i);
        l.color = c;
        l.customColor = true;
        redrawLevel(l);
    }

    /** Color of the color scale and automatic opacity again. */
    void resetLevel(int i) {
        Level l = levels.get(i);
        l.color = l.scaleColor;
        l.customColor = false;
        l.opacity = -1;
        redrawLevel(l);
    }

    private void redrawLevel(Level l) {
        if (l.node != null) {
            l.node.detach();
            l.node = null;
        }
        applyVisibility();
    }

    Color levelColor(int i) {
        return levels.get(i).color;
    }

    boolean isLevelVisible(int i) {
        return levels.get(i).visible;
    }

    void setLevelVisible(int i, boolean visible) {
        levels.get(i).visible = visible;
        applyVisibility();
    }

    /** What the layer shows now (variable, range), for the settings window. */
    String getStatus() {
        return status;
    }

    /** Shows or hides all the isosurfaces in the open 3D windows (check box of the Option window, eye of the tree). */
    static void applyVisibilityAll(boolean visible) {
        Tough2Viewer.dataobj.isoVisible3D = visible;
        if (Tough2Viewer.tough2viewerGUI != null) {
            VoronoiBlockModel3D legacy = Tough2Viewer.tough2viewerGUI.VoronoiModel3D;
            if (legacy != null && legacy.getIsoLayer() != null) {
                legacy.getIsoLayer().applyVisibility();
            }
            BlockModel3D_BETA beta = Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta;
            if (beta != null && beta.getIsoLayer() != null) {
                beta.getIsoLayer().applyVisibility();
            }
        }
    }

    /**
     * Node of the layer for a (new) scene: the scene is rebuilt, for instance, when the Z factor changes. The meshes already
     * computed are drawn again in the new node.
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
        for (Level l : levels) {
            l.node = null;
        }
        if (moved) {
            meshStep = -1;//the meshes are in the coordinates of the old scene
            for (Level l : levels) {
                l.mesh = null;
            }
        }
        applyVisibility();
        if (moved && !levels.isEmpty()) {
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
        if (count == 0) {
            return;
        }
        if (data.get_actualVariableToPlot() == levelVar && count == levelCount && data.get_actualTimeToPlot() == meshStep) {
            return;
        }
        update();
    }

    // ------------------------------------------------------------------ levels and meshes
    private void update() {
        final int v = data.get_actualVariableToPlot();
        final int t = Math.max(0, Math.min(data.get_TimeSteps() - 1, data.get_actualTimeToPlot()));
        boolean newLevels = v != levelVar || count != levelCount;
        if (newLevels) {
            rebuildLevels(v);
        }
        generation++;
        final int gen = generation;
        if (levels.isEmpty()) {
            applyVisibility();
            if (newLevels) {
                fireChanged();
            }
            return;
        }
        final float[] base;
        try {
            base = baseValues(v, t);
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("Isosurfaces: " + ex);
            return;
        }
        final int sm = effectiveSmooth(smooth);
        final float[][] xyz = coordsFor(sm);
        final int nx = rx, ny = ry, nz = rz;
        final Level[] ls = levels.toArray(new Level[0]);
        final double[] values = new double[ls.length];
        for (int i = 0; i < ls.length; i++) {
            values[i] = ls[i].value;
        }
        final double[] rl = real.clone();
        final float[] sc = scene.clone();
        final float scl = scale;
        final double zf = zFactor;
        final int step = t;
        if (newLevels) {
            fireChanged();
        }
        exec.submit(new Runnable() {
            public void run() {
                try {
                    final float[] vals = GridRefine.values(base, bnx, bny, bnz, sm);
                    final IsoMesher.Mesh[] meshes = new IsoMesher.Mesh[ls.length];
                    for (int i = 0; i < ls.length && gen == generation; i++) {
                        IsoMesher.Mesh m = IsoMesher.build(xyz, nx, ny, nz, vals, (float) values[i]);
                        toScene(m, rl, sc, scl, zf);
                        meshes[i] = m;
                    }
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (gen != generation) {
                                return;
                            }
                            for (int i = 0; i < ls.length; i++) {
                                ls[i].mesh = meshes[i];
                                if (ls[i].node != null) {//the node still has the mesh of the previous time step
                                    ls[i].node.detach();
                                    ls[i].node = null;
                                }
                            }
                            meshStep = step;
                            applyVisibility();
                        }
                    });
                } catch (Throwable ex) {
                    Tough2Viewer.toLogFile("Isosurfaces: " + ex);
                }
            }
        });
    }

    private void fireChanged() {
        for (Runnable r : new ArrayList<Runnable>(listeners)) {
            try {
                r.run();
            } catch (RuntimeException ex) {
                Tough2Viewer.toLogFile("Isosurfaces: " + ex);
            }
        }
    }

    /** New levels for the variable v: evenly spaced inside the range of the variable (the extremes give empty surfaces). */
    private void rebuildLevels(int v) {
        for (Level l : levels) {
            if (l.node != null) {
                l.node.detach();
                l.node = null;
            }
        }
        List<Level> old = new ArrayList<Level>(levels);//the choices of the user (visibility, opacity, color) stay with the position
        levels.clear();
        levelVar = v;
        levelCount = count;
        meshStep = -1;
        String[] names = data.getVariableName();
        String vn = (v >= 0 && v < names.length) ? names[v] : "variable";
        if (count == 0) {
            status = "No isosurfaces.";
            return;
        }
        if (!checkGrid()) {
            status = "Isosurfaces need a model with more than one block in x, y and z.";
            return;
        }
        double[] r;
        try {
            r = rangeOf(v);
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("Isosurfaces: " + ex);
            status = "The values of " + vn + " cannot be read.";
            return;
        }
        double span = r[1] - r[0];
        if (!(span > 1e-12 * Math.max(1.0, Math.max(Math.abs(r[0]), Math.abs(r[1]))))) {
            status = vn + " has the same value everywhere: no isosurfaces.";
            return;
        }
        Color[] scaleColors = null;
        try {
            scaleColors = data.getColorScale();
        } catch (RuntimeException ignore) {
            //the default colors are used
        }
        for (int i = 0; i < count; i++) {
            Level l = new Level();
            double f = (i + 1.0) / (count + 1.0);
            l.value = r[0] + f * span;
            l.color = (scaleColors == null || scaleColors.length == 0) ? Color.getHSBColor((float) (0.66 * (1 - f)), 0.85f, 0.95f)
                    : scaleColors[(int) Math.round(f * (scaleColors.length - 1))];
            l.scaleColor = l.color;
            if (i < old.size()) {
                Level o = old.get(i);
                l.visible = o.visible;
                l.opacity = o.opacity;
                if (o.customColor) {
                    l.color = o.color;
                    l.customColor = true;
                }
            }
            levels.add(l);
        }
        status = vn + ": " + count + " isosurface" + (count > 1 ? "s" : "") + " between "
                + String.format(java.util.Locale.US, "%.5g and %.5g", r[0], r[1]) + ".";
    }

    // ------------------------------------------------------------------ scene
    /** Puts in the scene the meshes of the visible levels (and takes away the others). */
    void applyVisibility() {
        if (holder == null) {
            return;
        }
        boolean all = data.isoVisible3D;
        for (Level l : levels) {
            boolean show = all && l.visible && l.mesh != null && l.mesh.triangleCount() > 0;
            if (l.node != null && (!show || l.node.getParent() == null)) {
                l.node.detach();
                l.node = null;
            }
            if (show && l.node == null) {
                l.node = buildNode(l);
                holder.addChild(l.node);
            }
        }
    }

    private BranchGroup buildNode(Level l) {
        IsoMesher.Mesh m = l.mesh;
        IndexedTriangleArray ta = new IndexedTriangleArray(m.vertexCount(),
                GeometryArray.COORDINATES | GeometryArray.NORMALS | GeometryArray.USE_COORD_INDEX_ONLY, m.indices.length);
        ta.setCoordinates(0, m.vertices);
        ta.setNormals(0, m.normals);
        ta.setCoordinateIndices(0, m.indices);
        Appearance ap = new Appearance();
        Color3f c = new Color3f(l.color);
        Material mat = new Material(new Color3f(c.x * 0.35f, c.y * 0.35f, c.z * 0.35f), new Color3f(0f, 0f, 0f), c,
                new Color3f(0.3f, 0.3f, 0.3f), 40f);
        mat.setLightingEnable(true);
        ap.setMaterial(mat);
        PolygonAttributes pa = new PolygonAttributes(PolygonAttributes.POLYGON_FILL, PolygonAttributes.CULL_NONE, 0f);
        pa.setBackFaceNormalFlip(true);
        ap.setPolygonAttributes(pa);
        double opacity = opacityOf(l);
        if (opacity < 0.999) {
            ap.setTransparencyAttributes(new TransparencyAttributes(TransparencyAttributes.NICEST, (float) (1 - opacity)));
        }
        BranchGroup bg = new BranchGroup();
        bg.setCapability(BranchGroup.ALLOW_DETACH);
        bg.addChild(new Shape3D(ta, ap));
        return bg;
    }

    /** Converts the mesh (real coordinates) to the coordinates of the scene; the normals follow the vertical stretch. */
    private static void toScene(IsoMesher.Mesh m, double[] real, float[] scene, float scale, double zFactor) {
        float[] p = m.vertices;
        for (int i = 0; i + 2 < p.length; i += 3) {
            p[i] = (float) ((p[i] - real[0]) * scale + scene[0]);
            p[i + 1] = (float) ((p[i + 1] - real[1]) * scale + scene[1]);
            p[i + 2] = (float) ((p[i + 2] - real[2]) * scale * zFactor + scene[2]);
        }
        if (zFactor != 1.0) {
            float[] n = m.normals;
            for (int i = 0; i + 2 < n.length; i += 3) {
                n[i + 2] = (float) (n[i + 2] / zFactor);
                double len = Math.sqrt((double) n[i] * n[i] + (double) n[i + 1] * n[i + 1] + (double) n[i + 2] * n[i + 2]);
                if (len > 0) {
                    n[i] /= len;
                    n[i + 1] /= len;
                    n[i + 2] /= len;
                }
            }
        }
    }

    // ------------------------------------------------------------------ grid and values
    /** Regular grid of the model (structured models) or a grid resampled between the limits of the model. */
    private boolean checkGrid() {
        if (gridChecked) {
            return gridOk;
        }
        gridChecked = true;
        try {
            int[] size = data.regularGridSize();
            regular = size != null;
            if (regular) {
                bnx = size[0];
                bny = size[1];
                bnz = size[2];
                baseCoords = data.regularGridSamples();
            } else {
                double x0 = data.get_xmin(), x1 = data.get_xmax(), y0 = data.get_ymin(), y1 = data.get_ymax(), z0 = data.get_zmin(), z1 = data.get_zmax();
                double lm = Math.max(x1 - x0, Math.max(y1 - y0, z1 - z0));
                if (!(lm > 0) || !(z1 > z0) || !(x1 > x0) || !(y1 > y0)) {
                    gridOk = false;
                    return false;
                }
                bnx = gridPoints(x1 - x0, lm);
                bny = gridPoints(y1 - y0, lm);
                bnz = gridPoints(z1 - z0, lm);
                int n = bnx * bny * bnz;
                baseCoords = new float[3][n];
                for (int k = 0; k < bnz; k++) {
                    for (int j = 0; j < bny; j++) {
                        for (int i = 0; i < bnx; i++) {
                            int id = i + bnx * (j + bny * k);
                            baseCoords[0][id] = (float) (x0 + (x1 - x0) * i / (bnx - 1));
                            baseCoords[1][id] = (float) (y0 + (y1 - y0) * j / (bny - 1));
                            baseCoords[2][id] = (float) (z0 + (z1 - z0) * k / (bnz - 1));
                        }
                    }
                }
            }
            gridOk = bnx >= 2 && bny >= 2 && bnz >= 2 && baseCoords != null;
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("Isosurfaces: grid not built: " + ex);
            gridOk = false;
        }
        return gridOk;
    }

    private int gridPoints(double length, double longest) {
        return Math.max(MIN_GRID, Math.min(gridMax, (int) Math.round(gridMax * length / longest)));
    }

    /** Smoothing factor really used: the refined grid has at most 2 million points. */
    private int effectiveSmooth(int sm) {
        while (sm > 1 && (double) GridRefine.refinedLength(bnx, sm) * GridRefine.refinedLength(bny, sm)
                * GridRefine.refinedLength(bnz, sm) > 2.0e6) {
            sm /= 2;
        }
        return Math.max(1, sm);
    }

    private float[][] coordsFor(int sm) {
        if (refCoords == null || refSmooth != sm) {
            refCoords = GridRefine.coords(baseCoords, bnx, bny, bnz, sm);
            refSmooth = sm;
        }
        rx = GridRefine.refinedLength(bnx, sm);
        ry = GridRefine.refinedLength(bny, sm);
        rz = GridRefine.refinedLength(bnz, sm);
        return refCoords;
    }

    /** Values [time][point] of a variable on the resampled grid (unstructured models): computed once, in the event thread. */
    private float[][] resampledData(int v) {
        float[][] r = resampled.get(v);
        if (r == null) {
            int steps = data.get_TimeSteps();
            int old = data.get_actualVariableToPlot();
            data.set_actualVariableToPlot(v);
            try {
                double[] stat = new double[4];
                double[][][][] temp = data.makeTough2Data4D(10, bnx, bny, bnz, stat);//[iy][ix][iz][t]
                r = new float[steps][bnx * bny * bnz];
                for (int t = 0; t < steps; t++) {
                    for (int k = 0; k < bnz; k++) {
                        for (int j = 0; j < bny; j++) {
                            for (int i = 0; i < bnx; i++) {
                                r[t][i + bnx * (j + bny * k)] = (float) temp[j][i][k][t];
                            }
                        }
                    }
                }
            } finally {
                data.set_actualVariableToPlot(old);
            }
            resampled.put(v, r);
        }
        return r;
    }

    private float[] baseValues(int v, int t) {
        return regular ? data.regularGridValues(t, v) : resampledData(v)[t];
    }

    /** Minimum and maximum of a variable over all the time steps, so that a level means the same at every time. */
    private double[] rangeOf(int v) {
        double[] r = ranges.get(v);
        if (r == null) {
            double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
            for (int t = 0; t < data.get_TimeSteps(); t++) {
                for (float x : baseValues(v, t)) {
                    if (x == x && !Float.isInfinite(x)) {
                        lo = Math.min(lo, x);
                        hi = Math.max(hi, x);
                    }
                }
            }
            if (lo > hi) {
                lo = hi = 0;
            }
            r = new double[]{lo, hi};
            ranges.put(v, r);
        }
        return r;
    }
}
