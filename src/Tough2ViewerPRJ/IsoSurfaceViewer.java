package Tough2ViewerPRJ;

import com.sun.j3d.utils.behaviors.vp.OrbitBehavior;
import com.sun.j3d.utils.universe.SimpleUniverse;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GraphicsConfiguration;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import javax.media.j3d.*;
import javax.swing.*;
import javax.vecmath.*;

/**
 * Interactive 3D isosurfaces (Java 3D, no other library): several isosurfaces at the same time, each with its own level, color and
 * opacity; the variable and the time step can be changed while the surfaces are shown. Regular grids use the centers of the blocks
 * as points (no interpolation); the other grids are first resampled on a regular grid. The surfaces are computed by IsoMesher.
 */
public class IsoSurfaceViewer extends JFrame {

    private static final Color[] PALETTE = {new Color(220, 50, 47), new Color(38, 139, 210), new Color(60, 160, 60),
        new Color(235, 150, 20), new Color(140, 80, 190), new Color(30, 170, 180), new Color(180, 120, 60)};
    private static final double[] FRACTIONS = {0.5, 0.25, 0.75, 0.1, 0.9, 0.4, 0.6};

    private final GlobalVariables data = Tough2Viewer.dataobj;
    private final String[] varNames = data.getVariableName();
    private final int timeSteps = data.get_TimeSteps();
    private final boolean regular;

    // grid (before the refinement of the smoothing)
    private int bnx, bny, bnz;
    private float[][] baseCoords;
    private final Object gridLock = new Object();
    private float[][][] resampled = null;//[variable][time][n] of the resampled grid (not regular models)
    private int resNx = 16, resNy = 16, resNz = 10, resNeigh = 10;
    private final java.util.Map<Integer, float[][]> refinedCoordsCache = new java.util.HashMap<Integer, float[][]>();
    private float[] valuesCache = null;
    private String valuesKey = "";
    private final double[][] rangeCache;//[variable][2] over all the time steps

    // state of the display
    private int var;
    private int step;
    private int smooth = 1;
    private final List<IsoEntry> entries = new ArrayList<IsoEntry>();
    private volatile boolean closed = false;

    // Java 3D
    private Canvas3D canvas;
    private SimpleUniverse universe;
    private TransformGroup modelTG;
    private OrbitBehavior orbit;
    private Transform3D homeTransform;
    private double cx, cy, cz, scale;
    private double zExag = 1;
    private final ExecutorService exec = Executors.newSingleThreadExecutor(new ThreadFactory() {
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "IsoSurfaceViewer");
            t.setDaemon(true);
            return t;
        }
    });

    // flow vectors (cones), when the model has flows between the blocks
    private final int flowVars = data.vectorFlowCount();
    private TransformGroup vecTG;
    private BranchGroup vecNode;
    /** Pathlines (imported from TOUGH2Path), built in display units like the arrows. */
    private BranchGroup pathNode;
    private JCheckBox pathShow;
    private JLabel pathInfo;
    private volatile int vecGen = 0;
    private JCheckBox vecShow, vecProportional;
    private JComboBox<String> vecVarCombo, vecDensityCombo;
    private JSlider vecLength;
    private static final int[] VEC_DENSITY = {1, 2, 3, 4, 6, 8};
    private static final int MAX_ARROWS = 20000;

    // controls
    private JComboBox<String> varCombo;
    private JSlider timeSlider;
    private JLabel timeLabel;
    private JLabel statusLabel;
    private JPanel listPanel;
    private JComboBox<String> smoothCombo;
    private JToggleButton playButton;
    private javax.swing.Timer playTimer;
    private JTextField fNx, fNy, fNz, fNeigh;
    private JSpinner zSpinner;

    private final class IsoEntry {

        double level;
        Color color;
        double opacity = 1;
        boolean visible = true;
        int gen = 0;
        IsoMesher.Mesh mesh;
        BranchGroup node;
        JPanel panel;
        JCheckBox show;
        JTextField levelField;
        JSlider levelSlider;
        JButton colorButton;
        JSlider opacitySlider;
        boolean adjusting = false;
    }

    public IsoSurfaceViewer() {
        super("3D isosurfaces");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        int[] size = data.regularGridSize();
        regular = size != null;
        rangeCache = new double[varNames.length][];
        var = Math.max(0, Math.min(varNames.length - 1, data.get_actualVariableToPlot()));
        step = Math.max(0, timeSteps - 1);//the first time step is often the uniform initial state
        if (regular) {
            bnx = size[0];
            bny = size[1];
            bnz = size[2];
            baseCoords = data.regularGridSamples();
        } else {
            buildResampledCoords();
        }
        computeModelFrame();
        buildScene();
        buildControls();
        addIsoSurface();
        rebuildPaths();
        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                shutdown();
            }
        });
        setSize(1100, 760);
        setLocationRelativeTo(null);
    }

    // ------------------------------------------------------------------ grid and values
    /** Grid of the resampled model: regular grid between the limits of the model. */
    private void buildResampledCoords() {
        double x0 = data.get_xmin(), x1 = data.get_xmax(), y0 = data.get_ymin(), y1 = data.get_ymax(), z0 = data.get_zmin(), z1 = data.get_zmax();
        bnx = resNx;
        bny = resNy;
        bnz = resNz;
        int n = bnx * bny * bnz;
        baseCoords = new float[3][n];
        for (int k = 0; k < bnz; k++) {
            for (int j = 0; j < bny; j++) {
                for (int i = 0; i < bnx; i++) {
                    int id = i + bnx * (j + bny * k);
                    baseCoords[0][id] = (float) (x0 + (x1 - x0) * i / Math.max(1, bnx - 1));
                    baseCoords[1][id] = (float) (y0 + (y1 - y0) * j / Math.max(1, bny - 1));
                    baseCoords[2][id] = (float) (z0 + (z1 - z0) * k / Math.max(1, bnz - 1));
                }
            }
        }
        synchronized (gridLock) {
            resampled = new float[varNames.length][][];
            refinedCoordsCache.clear();
            valuesKey = "";
            java.util.Arrays.fill(rangeCache, null);
        }
    }

    /** Smoothing factor really used: the refined grid has at most 4 million points. */
    private int effectiveSmooth(int sm) {
        while (sm > 1 && (double) GridRefine.refinedLength(bnx, sm) * GridRefine.refinedLength(bny, sm)
                * GridRefine.refinedLength(bnz, sm) > 4.0e6) {
            sm /= 2;
        }
        return Math.max(1, sm);
    }

    private float[][] coordsFor(int sm) {
        synchronized (gridLock) {
            float[][] c = refinedCoordsCache.get(sm);
            if (c == null) {
                c = GridRefine.coords(baseCoords, bnx, bny, bnz, sm);
                refinedCoordsCache.put(sm, c);
            }
            return c;
        }
    }

    /** Values [time][n] of the resampled grid for a variable (computed once). */
    private float[][] resampledData(int v) {
        synchronized (gridLock) {
            if (resampled[v] == null) {
                int old = data.get_actualVariableToPlot();
                data.set_actualVariableToPlot(v);
                try {
                    double[] stat = new double[4];
                    double[][][][] temp = data.makeTough2Data4D(resNeigh, bnx, bny, bnz, stat);//[iy][ix][iz][t]
                    float[][] r = new float[timeSteps][bnx * bny * bnz];
                    for (int t = 0; t < timeSteps; t++) {
                        for (int k = 0; k < bnz; k++) {
                            for (int j = 0; j < bny; j++) {
                                for (int i = 0; i < bnx; i++) {
                                    r[t][i + bnx * (j + bny * k)] = (float) temp[j][i][k][t];
                                }
                            }
                        }
                    }
                    resampled[v] = r;
                } finally {
                    data.set_actualVariableToPlot(old);
                }
            }
            return resampled[v];
        }
    }

    private float[] baseValues(int v, int t) {
        return regular ? data.regularGridValues(t, v) : resampledData(v)[t];
    }

    /** Values on the grid of the display (refined when the smoothing is on). */
    private float[] valuesFor(int v, int t, int sm) {
        String key = v + "/" + t + "/" + sm;
        synchronized (gridLock) {
            if (valuesCache != null && key.equals(valuesKey)) {
                return valuesCache;
            }
        }
        float[] r = GridRefine.values(baseValues(v, t), bnx, bny, bnz, sm);
        synchronized (gridLock) {
            valuesCache = r;
            valuesKey = key;
        }
        return r;
    }

    /** Range of a variable over all the time steps, so that a level means the same at every time. */
    private double[] rangeOf(int v) {
        synchronized (gridLock) {
            if (rangeCache[v] == null) {
                double lo = Double.MAX_VALUE, hi = -Double.MAX_VALUE;
                for (int t = 0; t < timeSteps; t++) {
                    for (float x : baseValues(v, t)) {
                        if (x == x) {
                            lo = Math.min(lo, x);
                            hi = Math.max(hi, x);
                        }
                    }
                }
                if (lo > hi) {
                    lo = 0;
                    hi = 1;
                }
                rangeCache[v] = new double[]{lo, hi};
            }
            return rangeCache[v];
        }
    }

    // ------------------------------------------------------------------ scene
    private double xmin, xmax, ymin, ymax, zmin, zmax;

    private void computeModelFrame() {
        xmin = ymin = zmin = Double.MAX_VALUE;
        xmax = ymax = zmax = -Double.MAX_VALUE;
        for (int i = 0; i < baseCoords[0].length; i++) {
            xmin = Math.min(xmin, baseCoords[0][i]);
            xmax = Math.max(xmax, baseCoords[0][i]);
            ymin = Math.min(ymin, baseCoords[1][i]);
            ymax = Math.max(ymax, baseCoords[1][i]);
            zmin = Math.min(zmin, baseCoords[2][i]);
            zmax = Math.max(zmax, baseCoords[2][i]);
        }
        cx = 0.5 * (xmin + xmax);
        cy = 0.5 * (ymin + ymax);
        cz = 0.5 * (zmin + zmax);
        double lmax = Math.max(xmax - xmin, Math.max(ymax - ymin, zmax - zmin));
        if (lmax <= 0) {
            lmax = 1;
        }
        scale = 2.0 / lmax;
        double lz = zmax - zmin;
        zExag = lz > 0 ? Math.max(1.0, 0.2 * lmax / lz) : 1.0;//thin models are stretched in the vertical direction
        zExag = Math.round(zExag * 10) / 10.0;
    }

    private void updateModelTransform() {
        Transform3D rot = new Transform3D();
        rot.rotX(-Math.PI / 2);//z up
        Transform3D sc = new Transform3D();
        sc.setScale(new Vector3d(scale, scale, scale * zExag));
        Transform3D tr = new Transform3D();
        tr.setTranslation(new Vector3d(-cx, -cy, -cz));
        Transform3D all = new Transform3D(rot);
        all.mul(sc);
        all.mul(tr);
        modelTG.setTransform(all);
    }

    private void buildScene() {
        GraphicsConfiguration gc = SimpleUniverse.getPreferredConfiguration();
        canvas = new FirstFrameCanvas3D(gc);
        canvas.setPreferredSize(new Dimension(760, 700));
        universe = new SimpleUniverse(canvas);
        BranchGroup root = new BranchGroup();
        BoundingSphere bounds = new BoundingSphere(new Point3d(0, 0, 0), 100);
        Background bg = new Background(new Color3f(1f, 1f, 1f));
        bg.setApplicationBounds(bounds);
        root.addChild(bg);
        AmbientLight amb = new AmbientLight(new Color3f(0.45f, 0.45f, 0.45f));
        amb.setInfluencingBounds(bounds);
        root.addChild(amb);
        DirectionalLight l1 = new DirectionalLight(new Color3f(0.75f, 0.75f, 0.75f), new Vector3f(-1f, -1.2f, -1f));
        l1.setInfluencingBounds(bounds);
        root.addChild(l1);
        DirectionalLight l2 = new DirectionalLight(new Color3f(0.35f, 0.35f, 0.35f), new Vector3f(1f, 0.4f, 0.8f));
        l2.setInfluencingBounds(bounds);
        root.addChild(l2);

        modelTG = new TransformGroup();
        modelTG.setCapability(TransformGroup.ALLOW_TRANSFORM_WRITE);
        modelTG.setCapability(TransformGroup.ALLOW_CHILDREN_EXTEND);
        modelTG.setCapability(TransformGroup.ALLOW_CHILDREN_WRITE);
        updateModelTransform();
        modelTG.addChild(buildBox());
        root.addChild(modelTG);
        // the arrows are built already in the units of the display (with the vertical scale), so their shape is not deformed
        vecTG = new TransformGroup();
        Transform3D vrot = new Transform3D();
        vrot.rotX(-Math.PI / 2);
        vecTG.setTransform(vrot);
        vecTG.setCapability(TransformGroup.ALLOW_CHILDREN_EXTEND);
        vecTG.setCapability(TransformGroup.ALLOW_CHILDREN_WRITE);
        root.addChild(vecTG);

        ViewingPlatform_setup(bounds);
        universe.addBranchGraph(root);
    }

    private void ViewingPlatform_setup(BoundingSphere bounds) {
        homeTransform = new Transform3D();
        homeTransform.lookAt(new Point3d(2.4, 2.2, 3.8), new Point3d(0, 0, 0), new Vector3d(0, 1, 0));
        homeTransform.invert();
        universe.getViewingPlatform().getViewPlatformTransform().setTransform(homeTransform);
        orbit = new OrbitBehavior(canvas, OrbitBehavior.REVERSE_ALL);
        orbit.setSchedulingBounds(bounds);
        orbit.setHomeTransform(homeTransform);
        universe.getViewingPlatform().setViewPlatformBehavior(orbit);
        View view = universe.getViewer().getView();
        view.setFrontClipDistance(0.02);
        view.setBackClipDistance(100);
    }

    private BranchGroup buildBox() {
        float[] c = {(float) xmin, (float) ymin, (float) zmin, (float) xmax, (float) ymax, (float) zmax};
        int[][] edges = {{0, 0, 0, 1, 0, 0}, {0, 1, 0, 1, 1, 0}, {0, 0, 1, 1, 0, 1}, {0, 1, 1, 1, 1, 1},
        {0, 0, 0, 0, 1, 0}, {1, 0, 0, 1, 1, 0}, {0, 0, 1, 0, 1, 1}, {1, 0, 1, 1, 1, 1},
        {0, 0, 0, 0, 0, 1}, {1, 0, 0, 1, 0, 1}, {0, 1, 0, 0, 1, 1}, {1, 1, 0, 1, 1, 1}};
        float[] p = new float[edges.length * 6];
        float[] col = new float[edges.length * 6];
        for (int e = 0; e < edges.length; e++) {
            for (int q = 0; q < 2; q++) {
                for (int a = 0; a < 3; a++) {
                    p[e * 6 + q * 3 + a] = c[edges[e][q * 3 + a] * 3 + a];
                    col[e * 6 + q * 3 + a] = 0.45f;
                }
            }
        }
        LineArray la = new LineArray(edges.length * 2, GeometryArray.COORDINATES | GeometryArray.COLOR_3);
        la.setCoordinates(0, p);
        la.setColors(0, col);
        BranchGroup bg = new BranchGroup();
        bg.addChild(new Shape3D(la));
        return bg;
    }

    private BranchGroup buildNode(IsoEntry e) {
        IsoMesher.Mesh m = e.mesh;
        if (m == null || m.triangleCount() == 0) {
            return null;
        }
        IndexedTriangleArray ta = new IndexedTriangleArray(m.vertexCount(),
                GeometryArray.COORDINATES | GeometryArray.NORMALS | GeometryArray.USE_COORD_INDEX_ONLY, m.indices.length);
        ta.setCoordinates(0, m.vertices);
        ta.setNormals(0, m.normals);
        ta.setCoordinateIndices(0, m.indices);
        Appearance ap = new Appearance();
        Color3f c = new Color3f(e.color);
        Material mat = new Material(new Color3f(c.x * 0.35f, c.y * 0.35f, c.z * 0.35f), new Color3f(0f, 0f, 0f), c,
                new Color3f(0.3f, 0.3f, 0.3f), 40f);
        mat.setLightingEnable(true);
        ap.setMaterial(mat);
        PolygonAttributes pa = new PolygonAttributes(PolygonAttributes.POLYGON_FILL, PolygonAttributes.CULL_NONE, 0f);
        pa.setBackFaceNormalFlip(true);
        ap.setPolygonAttributes(pa);
        if (e.opacity < 0.999) {
            ap.setTransparencyAttributes(new TransparencyAttributes(TransparencyAttributes.NICEST, (float) (1 - e.opacity)));
        }
        BranchGroup bg = new BranchGroup();
        bg.setCapability(BranchGroup.ALLOW_DETACH);
        bg.addChild(new Shape3D(ta, ap));
        return bg;
    }

    /** Puts in the scene the mesh of the entry (after a change of mesh, color, opacity or visibility). */
    private void refreshNode(IsoEntry e) {
        if (e.node != null) {
            e.node.detach();
            e.node = null;
        }
        if (e.visible) {
            e.node = buildNode(e);
            if (e.node != null) {
                modelTG.addChild(e.node);
            }
        }
    }

    // ------------------------------------------------------------------ computation (background)
    /** Recomputes the meshes of the entries with the current variable, time step and smoothing. */
    private void recompute(final List<IsoEntry> list) {
        if (list.isEmpty()) {
            return;
        }
        final int v = var;
        final int t = step;
        final int sm = effectiveSmooth(smooth);
        final int n = list.size();
        final IsoEntry[] es = list.toArray(new IsoEntry[n]);
        final int[] gens = new int[n];
        final double[] levels = new double[n];
        for (int i = 0; i < n; i++) {
            gens[i] = ++es[i].gen;
            levels[i] = es[i].level;
        }
        statusLabel.setText("Computing...");
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR));
        exec.submit(new Runnable() {
            public void run() {
                try {
                    boolean stale = true;
                    for (int i = 0; i < n; i++) {
                        if (es[i].gen == gens[i]) {
                            stale = false;
                        }
                    }
                    if (stale || closed) {
                        return;
                    }
                    final long t0 = System.nanoTime();
                    float[] vals = valuesFor(v, t, sm);
                    float[][] xyz = coordsFor(sm);
                    int rx = GridRefine.refinedLength(bnx, sm);
                    int ry = GridRefine.refinedLength(bny, sm);
                    int rz = GridRefine.refinedLength(bnz, sm);
                    final IsoMesher.Mesh[] meshes = new IsoMesher.Mesh[n];
                    for (int i = 0; i < n; i++) {
                        if (es[i].gen == gens[i]) {
                            meshes[i] = IsoMesher.build(xyz, rx, ry, rz, vals, (float) levels[i]);
                        }
                    }
                    final long ms = (System.nanoTime() - t0) / 1000000L;
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (closed) {
                                return;
                            }
                            for (int i = 0; i < n; i++) {
                                if (meshes[i] != null && es[i].gen == gens[i] && entries.contains(es[i])) {
                                    es[i].mesh = meshes[i];
                                    refreshNode(es[i]);
                                }
                            }
                            updateStatus(ms);
                            setCursor(java.awt.Cursor.getDefaultCursor());
                        }
                    });
                } catch (final Throwable ex) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            setCursor(java.awt.Cursor.getDefaultCursor());
                            statusLabel.setText("Error: " + ex);
                            ErrorReporter.report(ex);
                        }
                    });
                }
            }
        });
    }

    private void updateStatus(long ms) {
        long tri = 0;
        for (IsoEntry e : entries) {
            if (e.mesh != null && e.visible) {
                tri += e.mesh.triangleCount();
            }
        }
        statusLabel.setText(tri + " triangles, " + ms + " ms");
    }

    // ------------------------------------------------------------------ controls
    private void buildControls() {
        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));

        JPanel pv = new JPanel(new BorderLayout(6, 0));
        pv.add(new JLabel("Variable"), BorderLayout.WEST);
        varCombo = new JComboBox<String>(varNames);
        varCombo.setSelectedIndex(var);
        varCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                changeVariable(varCombo.getSelectedIndex());
            }
        });
        pv.add(varCombo, BorderLayout.CENTER);
        top.add(pv);
        top.add(javax.swing.Box.createVerticalStrut(6));

        timeLabel = new JLabel();
        timeSlider = new JSlider(0, Math.max(0, timeSteps - 1), step);
        timeSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent ev) {
                if (timeSlider.getValue() != step) {
                    step = timeSlider.getValue();
                    updateTimeLabel();
                    recompute(new ArrayList<IsoEntry>(entries));
                    rebuildVectors();
                }
            }
        });
        playButton = new JToggleButton("Play");
        playTimer = new javax.swing.Timer(400, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                timeSlider.setValue(timeSlider.getValue() >= timeSlider.getMaximum() ? 0 : timeSlider.getValue() + 1);
            }
        });
        playButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                if (playButton.isSelected()) {
                    playTimer.start();
                } else {
                    playTimer.stop();
                }
            }
        });
        JPanel pt = new JPanel(new BorderLayout(6, 0));
        pt.add(timeLabel, BorderLayout.CENTER);
        pt.add(playButton, BorderLayout.EAST);
        top.add(pt);
        top.add(timeSlider);
        updateTimeLabel();
        top.add(javax.swing.Box.createVerticalStrut(6));

        JPanel ps = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        ps.add(new JLabel("Smoothing"));
        smoothCombo = new JComboBox<String>(new String[]{"None", "x2", "x4", "x8"});
        smoothCombo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                smooth = new int[]{1, 2, 4, 8}[smoothCombo.getSelectedIndex()];
                recompute(new ArrayList<IsoEntry>(entries));
            }
        });
        ps.add(smoothCombo);
        ps.add(new JLabel("Z scale"));
        zSpinner = new JSpinner(new SpinnerNumberModel(zExag, 0.01, 1000.0, 0.5));
        ((JSpinner.DefaultEditor) zSpinner.getEditor()).getTextField().setColumns(4);
        zSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent ev) {
                zExag = ((Number) zSpinner.getValue()).doubleValue();
                updateModelTransform();
                rebuildVectors();
                rebuildPaths();
            }
        });
        ps.add(zSpinner);
        top.add(ps);
        top.add(buildVectorPanel());
        top.add(buildPathPanel());

        if (regular) {
            JLabel info = new JLabel("Regular grid: the points are the centers of the blocks");
            info.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
            top.add(info);
        } else {
            JPanel pg = new JPanel();
            pg.setLayout(new BoxLayout(pg, BoxLayout.Y_AXIS));
            pg.setBorder(BorderFactory.createTitledBorder("Resampling of the model"));
            fNx = new JTextField(Integer.toString(resNx), 3);
            fNy = new JTextField(Integer.toString(resNy), 3);
            fNz = new JTextField(Integer.toString(resNz), 3);
            fNeigh = new JTextField(Integer.toString(resNeigh), 3);
            JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
            row1.add(new JLabel("nx"));
            row1.add(fNx);
            row1.add(new JLabel("ny"));
            row1.add(fNy);
            row1.add(new JLabel("nz"));
            row1.add(fNz);
            row1.add(new JLabel("neigh."));
            row1.add(fNeigh);
            JButton apply = new JButton("Apply");
            apply.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent ev) {
                    applyResampling();
                }
            });
            JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
            row2.add(apply);
            row1.setAlignmentX(0f);
            row2.setAlignmentX(0f);
            pg.add(row1);
            pg.add(row2);
            top.add(pg);
        }
        left.add(top, BorderLayout.NORTH);

        listPanel = new JPanel();
        listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.add(listPanel, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(wrap);
        sp.setBorder(BorderFactory.createTitledBorder("Isosurfaces"));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        left.add(sp, BorderLayout.CENTER);

        JPanel bottom = new JPanel();
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
        JPanel pb = new JPanel(new java.awt.GridLayout(0, 2, 6, 6));
        JButton addMany = new JButton("Add N levels...");
        addMany.setToolTipText("Evenly spaced isosurfaces between the minimum and the maximum, colored with the color scale of the Viewer");
        addMany.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                askAndAddLevels();
            }
        });
        JButton recolor = new JButton("Colors from scale");
        recolor.setToolTipText("Colors every isosurface with the color scale now selected in the Viewer");
        recolor.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                for (IsoEntry e : entries) {
                    applyScaleColor(e);
                    refreshNode(e);
                }
                rebuildVectors();
            }
        });
        JButton add = new JButton("Add one");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                addIsoSurface();
            }
        });
        JButton home = new JButton("Reset view");
        home.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                universe.getViewingPlatform().getViewPlatformTransform().setTransform(homeTransform);
                orbit.goHome();
            }
        });
        JButton close = new JButton("Close");
        close.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                dispose();
            }
        });
        pb.add(addMany);
        pb.add(add);
        pb.add(recolor);
        JButton export = new JButton("Export PLY...");
        export.setToolTipText("Saves the shown isosurfaces (real coordinates of the model) as PLY files");
        export.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                exportPly();
            }
        });
        pb.add(export);
        pb.add(home);
        pb.add(close);
        bottom.add(pb);
        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        bottom.add(statusLabel);
        JLabel help = new JLabel("Left: rotate - Wheel or middle: zoom - Right: pan");
        help.setFont(help.getFont().deriveFont(10f));
        bottom.add(help);
        left.add(bottom, BorderLayout.SOUTH);
        left.setPreferredSize(new Dimension(340, 700));

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(left, BorderLayout.WEST);
        getContentPane().add(canvas, BorderLayout.CENTER);
    }

    private JPanel buildVectorPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Flow vectors"));
        vecShow = new JCheckBox("Show flow vectors");
        JPanel l2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        String[] names = flowVars > 0 ? data.getFLOWName() : new String[]{"-"};
        int nn = flowVars > 0 ? Math.min(flowVars, names.length) : 1;
        vecVarCombo = new JComboBox<String>(java.util.Arrays.copyOf(names, nn));
        vecDensityCombo = new JComboBox<String>(new String[]{"All blocks", "1 of 2", "1 of 3", "1 of 4", "1 of 6", "1 of 8"});
        vecDensityCombo.setToolTipText("One block every N in each direction");
        vecLength = new JSlider(20, 300, 100);
        vecLength.setToolTipText("Length of the arrows (100% = distance between the arrows shown)");
        vecProportional = new JCheckBox("Length proportional to the magnitude");
        l2.add(new JLabel("Variable"));
        l2.add(vecVarCombo);
        JPanel l3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        l3.add(new JLabel("Density"));
        l3.add(vecDensityCombo);
        JPanel l4 = new JPanel(new BorderLayout(4, 0));
        l4.add(new JLabel("Length"), BorderLayout.WEST);
        l4.add(vecLength, BorderLayout.CENTER);
        p.add(vecShow);
        p.add(l2);
        p.add(l3);
        p.add(l4);
        p.add(vecProportional);
        if (flowVars == 0) {
            vecShow.setEnabled(false);
            vecShow.setToolTipText("This model has no flows between the blocks");
            vecVarCombo.setEnabled(false);
            vecDensityCombo.setEnabled(false);
            vecLength.setEnabled(false);
            vecProportional.setEnabled(false);
            JLabel no = new JLabel("Not available: the model has no flows between the blocks");
            no.setFont(no.getFont().deriveFont(10f));
            p.add(no);
        }
        java.awt.event.ActionListener al = new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                rebuildVectors();
            }
        };
        vecShow.addActionListener(al);
        vecVarCombo.addActionListener(al);
        vecDensityCombo.addActionListener(al);
        vecProportional.addActionListener(al);
        vecLength.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent ev) {
                if (!vecLength.getValueIsAdjusting()) {
                    rebuildVectors();
                }
            }
        });
        return p;
    }

    private JPanel buildPathPanel() {
        JPanel p = new JPanel();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createTitledBorder("Pathlines"));
        pathShow = new JCheckBox("Show pathlines");
        pathInfo = new JLabel(" ");
        pathInfo.setFont(pathInfo.getFont().deriveFont(10f));
        JButton imp = new JButton("Import...");
        imp.setToolTipText("Imports VTP files written by TOUGH2Path");
        JButton set = new JButton("Settings...");
        set.setToolTipText("Colour, width and cones of the pathlines");
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        row.add(imp);
        row.add(set);
        pathShow.setAlignmentX(0f);
        row.setAlignmentX(0f);
        pathInfo.setAlignmentX(0f);
        p.add(pathShow);
        p.add(row);
        p.add(pathInfo);
        pathShow.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                data.pathVisible = pathShow.isSelected();
                PathLinesImporter.refresh3D();
            }
        });
        imp.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                PathLinesImporter.importFiles(IsoSurfaceViewer.this);
            }
        });
        set.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                PathLinesDialog.open(Tough2Viewer.tough2viewerGUI != null ? Tough2Viewer.tough2viewerGUI : IsoSurfaceViewer.this);
            }
        });
        updatePathControls();
        return p;
    }

    private void updatePathControls() {
        boolean any = !data.pathLines.isEmpty();
        pathShow.setEnabled(any);
        pathShow.setSelected(any && data.pathVisible);
        if (any) {
            int nl = 0;
            for (PathLineData f : data.pathLines) {
                nl += f.nLines();
            }
            pathInfo.setText(data.pathLines.size() + " file(s), " + nl + " lines");
        } else {
            pathInfo.setText("No pathlines loaded (Import...)");
        }
    }

    /** Called when the pathlines or their settings change (also from the other windows): updates the controls and the scene. */
    void refreshPathLines() {
        if (pathShow == null) {
            return;
        }
        updatePathControls();
        rebuildPaths();
    }

    private void removePaths() {
        if (pathNode != null) {
            pathNode.detach();
            pathNode = null;
        }
    }

    /** Draws the pathlines (and their cones) in the units of the display, with the vertical scale of the window. */
    private void rebuildPaths() {
        removePaths();
        if (vecTG == null || data.pathLines.isEmpty() || !data.pathVisible) {
            return;
        }
        try {
            PathLines3D pl = new PathLines3D(data.pathLines, data.pathColorKey, data.pathRange, new double[]{cx, cy, cz},
                    new float[]{0f, 0f, 0f}, (float) scale, zExag, data.pathLineWidth);
            BranchGroup bg = new BranchGroup();
            bg.setCapability(BranchGroup.ALLOW_DETACH);
            bg.addChild(pl);
            vecTG.addChild(bg);
            pathNode = bg;
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("Pathlines not created in the isosurface window: " + ex);
        }
    }

    private void removeVectors() {
        vecGen++;
        if (vecNode != null) {
            vecNode.detach();
            vecNode = null;
        }
    }

    /** Shows (or hides) the arrows of the flows with the current variable, time step and settings. */
    private void rebuildVectors() {
        if (flowVars == 0 || vecShow == null || !vecShow.isSelected()) {
            removeVectors();
            return;
        }
        final int gen = ++vecGen;
        final int it = step;
        final int iv = Math.max(0, vecVarCombo.getSelectedIndex());
        final int dens = VEC_DENSITY[Math.max(0, vecDensityCombo.getSelectedIndex())];
        final double lenFactor = vecLength.getValue() / 100.0;
        final boolean prop = vecProportional.isSelected();
        final double zex = zExag;
        statusLabel.setText("Computing the vectors...");
        exec.submit(new Runnable() {
            public void run() {
                try {
                    if (gen != vecGen || closed) {
                        return;
                    }
                    if (!data.prepareVectorData()) {
                        SwingUtilities.invokeLater(new Runnable() {
                            public void run() {
                                statusLabel.setText("This model has no flows between the blocks");
                            }
                        });
                        return;
                    }
                    final FlowArrowMesh mesh = buildArrows(it, iv, dens, lenFactor, prop, zex);
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            if (gen != vecGen || closed) {
                                return;
                            }
                            if (vecNode != null) {
                                vecNode.detach();
                                vecNode = null;
                            }
                            if (mesh != null) {
                                vecNode = buildArrowNode(mesh);
                                vecTG.addChild(vecNode);
                                statusLabel.setText(mesh.indices.length / 3 + " triangles of vectors");
                            } else {
                                statusLabel.setText("No flow in this time step");
                            }
                        }
                    });
                } catch (final Throwable ex) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() {
                            statusLabel.setText("Error: " + ex);
                            ErrorReporter.report(ex);
                        }
                    });
                }
            }
        });
    }

    /** Arrows of the blocks (vector of the block: sum of the flows of its connections), in the units of the display. */
    private FlowArrowMesh buildArrows(int it, int iv, int dens, double lenFactor, boolean prop, double zex) {
        int nb = data.get_nxyz();
        int[] gx = null, gy = null, gz = null;
        int[] size = data.regularGridSize();
        if (size != null) {
            int[] order = data.regularGridBlockOrder();
            gx = new int[nb];
            gy = new int[nb];
            gz = new int[nb];
            for (int i = 0; i < order.length; i++) {
                int b = order[i];
                gx[b] = i % size[0];
                gy[b] = (i / size[0]) % size[1];
                gz[b] = i / (size[0] * size[1]);
            }
        }
        float vmax = data.get_VectorModuleStatistics(iv);
        if (!(vmax > 0)) {
            vmax = 1;
        }
        int[] sel = new int[nb];
        int ns = 0;
        long d3 = (long) dens * dens * dens;
        for (int b = 0; b < nb; b++) {
            boolean keep = gx != null ? (gx[b] % dens == 0 && gy[b] % dens == 0 && gz[b] % dens == 0) : (b % d3 == 0);
            if (!keep) {
                continue;
            }
            double vx = data.get_VectorDataArray(b, it, iv * 3), vy = data.get_VectorDataArray(b, it, iv * 3 + 1),
                    vz = data.get_VectorDataArray(b, it, iv * 3 + 2);
            double mod = Math.sqrt(vx * vx + vy * vy + vz * vz);
            if (mod > 0 && mod < Double.POSITIVE_INFINITY) {
                sel[ns++] = b;
            }
        }
        if (ns == 0) {
            return null;
        }
        int skip = (int) Math.ceil(ns / (double) MAX_ARROWS);//too many arrows are not readable (and heavy)
        int n = (ns + skip - 1) / skip;
        float[] pos = new float[n * 3], dir = new float[n * 3], len = new float[n], rgb = new float[n * 3];
        // distance between the arrows in the units of the display
        double lx = Math.max((xmax - xmin) * scale, 0.1), ly = Math.max((ymax - ymin) * scale, 0.1);
        double lz = Math.max((zmax - zmin) * scale * zex, 0.1);
        double spacing = Math.cbrt(lx * ly * lz / Math.max(1, nb)) * dens * Math.sqrt(skip);
        Color[] sc = null;
        try {
            sc = data.getColorScale();
        } catch (Throwable ignore) {
        }
        int k = 0;
        for (int i = 0; i < ns && k < n; i += skip, k++) {
            int b = sel[i];
            double vx = data.get_VectorDataArray(b, it, iv * 3), vy = data.get_VectorDataArray(b, it, iv * 3 + 1),
                    vz = data.get_VectorDataArray(b, it, iv * 3 + 2) * zex;
            double mod = Math.sqrt(vx * vx + vy * vy + vz * vz);
            double mod0 = Math.sqrt(vx * vx + vy * vy + Math.pow(vz / zex, 2));
            pos[k * 3] = (float) ((data.get_Xo(b) - cx) * scale);
            pos[k * 3 + 1] = (float) ((data.get_Yo(b) - cy) * scale);
            pos[k * 3 + 2] = (float) ((data.get_Zo(b) - cz) * scale * zex);
            dir[k * 3] = (float) (vx / mod);
            dir[k * 3 + 1] = (float) (vy / mod);
            dir[k * 3 + 2] = (float) (vz / mod);
            double f = Math.min(1.0, mod0 / vmax);
            len[k] = (float) (spacing * lenFactor * (prop ? Math.max(0.12, f) : 1.0));
            Color col = (sc != null && sc.length > 0) ? sc[(int) Math.round(f * (sc.length - 1))] : Color.getHSBColor((float) (0.66 * (1 - f)), 1f, 1f);
            rgb[k * 3] = col.getRed() / 255f;
            rgb[k * 3 + 1] = col.getGreen() / 255f;
            rgb[k * 3 + 2] = col.getBlue() / 255f;
        }
        if (k < n) {
            pos = java.util.Arrays.copyOf(pos, k * 3);
            dir = java.util.Arrays.copyOf(dir, k * 3);
            len = java.util.Arrays.copyOf(len, k);
            rgb = java.util.Arrays.copyOf(rgb, k * 3);
        }
        return FlowArrowMesh.build(pos, dir, len, rgb, k > 2000 ? 6 : 10);
    }

    private BranchGroup buildArrowNode(FlowArrowMesh m) {
        IndexedTriangleArray ta = new IndexedTriangleArray(m.vertices.length / 3,
                GeometryArray.COORDINATES | GeometryArray.NORMALS | GeometryArray.COLOR_3 | GeometryArray.USE_COORD_INDEX_ONLY,
                m.indices.length);
        ta.setCoordinates(0, m.vertices);
        ta.setNormals(0, m.normals);
        ta.setColors(0, m.colors);
        ta.setCoordinateIndices(0, m.indices);
        Appearance ap = new Appearance();
        Material mat = new Material(new Color3f(0.3f, 0.3f, 0.3f), new Color3f(0f, 0f, 0f), new Color3f(0.8f, 0.8f, 0.8f),
                new Color3f(0.25f, 0.25f, 0.25f), 30f);
        mat.setLightingEnable(true);
        ap.setMaterial(mat);
        PolygonAttributes pa = new PolygonAttributes(PolygonAttributes.POLYGON_FILL, PolygonAttributes.CULL_NONE, 0f);
        pa.setBackFaceNormalFlip(true);
        ap.setPolygonAttributes(pa);
        BranchGroup bg = new BranchGroup();
        bg.setCapability(BranchGroup.ALLOW_DETACH);
        bg.addChild(new Shape3D(ta, ap));
        return bg;
    }

    private void updateTimeLabel() {
        timeLabel.setText("Time step " + (step + 1) + "/" + timeSteps + "   t = " + data.get_Times(step));
    }

    private void changeVariable(int newVar) {
        if (newVar == var) {
            return;
        }
        double[] oldR = rangeOf(var);
        var = newVar;
        double[] newR = rangeOf(var);
        // every level keeps its position inside the range of the variable
        for (IsoEntry e : entries) {
            double f = oldR[1] > oldR[0] ? (e.level - oldR[0]) / (oldR[1] - oldR[0]) : 0.5;
            f = Math.max(0, Math.min(1, f));
            setLevel(e, newR[0] + f * (newR[1] - newR[0]), false);
        }
        recompute(new ArrayList<IsoEntry>(entries));
    }

    private void applyResampling() {
        try {
            resNx = Math.max(2, Integer.parseInt(fNx.getText().trim()));
            resNy = Math.max(2, Integer.parseInt(fNy.getText().trim()));
            resNz = Math.max(2, Integer.parseInt(fNz.getText().trim()));
            resNeigh = Math.max(1, Integer.parseInt(fNeigh.getText().trim()));
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "nx, ny, nz and neigh. must be integer numbers");
            return;
        }
        buildResampledCoords();
        recompute(new ArrayList<IsoEntry>(entries));
    }

    private void addIsoSurface() {
        final IsoEntry e = new IsoEntry();
        int idx = entries.size();
        double[] r = rangeOf(var);
        e.level = r[0] + FRACTIONS[idx % FRACTIONS.length] * (r[1] - r[0]);
        e.color = PALETTE[idx % PALETTE.length];
        applyScaleColor(e);
        buildRow(e);
        entries.add(e);
        listPanel.add(e.panel);
        listPanel.revalidate();
        listPanel.repaint();
        setLevel(e, e.level, false);
        recompute(java.util.Collections.singletonList(e));
    }

    /** Color of the color scale of the Viewer at a position 0..1 of the range of the variable. */
    private Color scaleColor(double f, Color fallback) {
        Color[] sc = null;
        try {
            sc = data.getColorScale();
        } catch (Throwable ignore) {
        }
        if (sc == null || sc.length == 0) {
            return fallback;
        }
        f = Math.max(0, Math.min(1, f));
        return sc[(int) Math.round(f * (sc.length - 1))];
    }

    private void applyScaleColor(IsoEntry e) {
        double[] r = rangeOf(var);
        double f = r[1] > r[0] ? (e.level - r[0]) / (r[1] - r[0]) : 0.5;
        e.color = scaleColor(f, e.color);
        if (e.colorButton != null) {
            e.colorButton.setBackground(e.color);
        }
    }

    private void askAndAddLevels() {
        JSpinner n = new JSpinner(new SpinnerNumberModel(10, 1, 60, 1));
        JCheckBox replace = new JCheckBox("Replace the isosurfaces already present", true);
        JPanel p = new JPanel(new java.awt.GridLayout(0, 1, 0, 6));
        p.add(new JLabel("Number of isosurfaces (evenly spaced between minimum and maximum):"));
        p.add(n);
        p.add(replace);
        if (JOptionPane.showConfirmDialog(this, p, "Add isosurfaces", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE)
                == JOptionPane.OK_OPTION) {
            addLevels(((Number) n.getValue()).intValue(), replace.isSelected());
        }
    }

    /**
     * Isosurfaces at regular intervals inside the range of the variable (the extremes are left out: there the surface would be
     * empty or reduced to points), colored with the color scale of the Viewer. Several nested surfaces are semi-transparent
     * so the inner ones can be seen.
     */
    private void addLevels(int count, boolean replace) {
        if (replace) {
            for (IsoEntry e : entries) {
                if (e.node != null) {
                    e.node.detach();
                    e.node = null;
                }
                e.gen++;
            }
            entries.clear();
            listPanel.removeAll();
        }
        double[] r = rangeOf(var);
        List<IsoEntry> created = new ArrayList<IsoEntry>();
        for (int i = 0; i < count; i++) {
            IsoEntry e = new IsoEntry();
            double f = (i + 1.0) / (count + 1.0);
            e.level = r[0] + f * (r[1] - r[0]);
            e.color = scaleColor(f, PALETTE[i % PALETTE.length]);
            e.opacity = count > 1 ? 0.35 : 1.0;
            buildRow(e);
            e.opacitySlider.setValue((int) Math.round(e.opacity * 100));
            entries.add(e);
            listPanel.add(e.panel);
            setLevel(e, e.level, false);
            created.add(e);
        }
        listPanel.revalidate();
        listPanel.repaint();
        recompute(created);
    }

    private void setLevel(IsoEntry e, double level, boolean fromSlider) {
        double[] r = rangeOf(var);
        e.level = level;
        e.adjusting = true;
        e.levelField.setText(String.format(java.util.Locale.US, "%.5g", level));
        if (!fromSlider) {
            e.levelSlider.setValue((int) Math.round(1000 * (r[1] > r[0] ? (level - r[0]) / (r[1] - r[0]) : 0.5)));
        }
        e.adjusting = false;
    }

    private void buildRow(final IsoEntry e) {
        e.panel = new JPanel();
        e.panel.setLayout(new BoxLayout(e.panel, BoxLayout.Y_AXIS));
        e.panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEtchedBorder(),
                BorderFactory.createEmptyBorder(3, 5, 3, 5)));
        JPanel l1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        e.show = new JCheckBox("Show", true);
        e.show.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                e.visible = e.show.isSelected();
                refreshNode(e);
                updateStatus(0);
            }
        });
        e.levelField = new JTextField(8);
        e.levelField.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                try {
                    double v = Double.parseDouble(e.levelField.getText().trim().replace(',', '.'));
                    setLevel(e, v, false);
                    recompute(java.util.Collections.singletonList(e));
                } catch (NumberFormatException ex) {
                    setLevel(e, e.level, false);
                }
            }
        });
        e.colorButton = new JButton("   ");
        e.colorButton.setBackground(e.color);
        e.colorButton.setToolTipText("Color");
        e.colorButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                Color c = JColorChooser.showDialog(IsoSurfaceViewer.this, "Isosurface color", e.color);
                if (c != null) {
                    e.color = c;
                    e.colorButton.setBackground(c);
                    refreshNode(e);
                }
            }
        });
        JButton rm = new JButton("X");
        rm.setToolTipText("Remove this isosurface");
        rm.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent ev) {
                if (e.node != null) {
                    e.node.detach();
                    e.node = null;
                }
                entries.remove(e);
                listPanel.remove(e.panel);
                listPanel.revalidate();
                listPanel.repaint();
                updateStatus(0);
            }
        });
        l1.add(e.show);
        l1.add(new JLabel("Level"));
        l1.add(e.levelField);
        l1.add(e.colorButton);
        l1.add(rm);
        e.panel.add(l1);
        e.levelSlider = new JSlider(0, 1000, 500);
        e.levelSlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent ev) {
                if (e.adjusting) {
                    return;
                }
                double[] r = rangeOf(var);
                setLevel(e, r[0] + e.levelSlider.getValue() / 1000.0 * (r[1] - r[0]), true);
                recompute(java.util.Collections.singletonList(e));
            }
        });
        e.panel.add(e.levelSlider);
        JPanel l3 = new JPanel(new BorderLayout(4, 0));
        l3.add(new JLabel("Opacity"), BorderLayout.WEST);
        e.opacitySlider = new JSlider(5, 100, 100);
        e.opacitySlider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent ev) {
                e.opacity = e.opacitySlider.getValue() / 100.0;
                if (!e.opacitySlider.getValueIsAdjusting()) {
                    refreshNode(e);
                }
            }
        });
        l3.add(e.opacitySlider, BorderLayout.CENTER);
        e.panel.add(l3);
    }

    private java.io.File lastDir = null;

    private static String clean(String t) {
        return t.replaceAll("[^A-Za-z0-9._-]+", "_");
    }

    /** Saves the isosurfaces that are shown: all in one PLY file, or one PLY file for each surface. */
    private void exportPly() {
        final List<IsoEntry> list = new ArrayList<IsoEntry>();
        for (IsoEntry e : entries) {
            if (e.visible && e.mesh != null && e.mesh.triangleCount() > 0) {
                list.add(e);
            }
        }
        if (list.isEmpty()) {
            JOptionPane.showMessageDialog(this, "There are no isosurfaces to export (surfaces with no triangles are skipped)");
            return;
        }
        String[] options = {"One file with all the surfaces", "One file for each surface", "Cancel"};
        int choice = JOptionPane.showOptionDialog(this, list.size() + " isosurfaces will be exported.", "Export PLY",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, options, options[0]);
        if (choice != 0 && choice != 1) {
            return;
        }
        JFileChooser fc = new JFileChooser(lastDir);
        fc.setDialogTitle(choice == 0 ? "PLY file" : "Base name of the PLY files (a number and the level are added)");
        String base = clean(varNames[var]) + "_t" + data.get_Times(step);
        fc.setSelectedFile(new java.io.File(lastDir != null ? lastDir : fc.getCurrentDirectory(), base + ".ply"));
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("PLY files", "ply"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        java.io.File f = fc.getSelectedFile();
        lastDir = f.getParentFile();
        String name = f.getName();
        if (name.toLowerCase().endsWith(".ply")) {
            name = name.substring(0, name.length() - 4);
        }
        try {
            String comment = "TOUGH2Viewer isosurfaces of " + varNames[var] + ", time " + data.get_Times(step);
            if (choice == 0) {
                java.io.File out = new java.io.File(lastDir, name + ".ply");
                if (!confirmOverwrite(out)) {
                    return;
                }
                writePly(out, list, comment);
                statusLabel.setText("Saved " + out.getName());
            } else {
                int k = 1;
                for (IsoEntry e : list) {
                    java.io.File out = new java.io.File(lastDir, name + "_" + String.format("%02d", k++) + "_"
                            + clean(String.format(java.util.Locale.US, "%.5g", e.level)) + ".ply");
                    if (!confirmOverwrite(out)) {
                        return;
                    }
                    writePly(out, java.util.Collections.singletonList(e), comment);
                }
                statusLabel.setText("Saved " + list.size() + " files in " + lastDir.getName());
            }
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be written: " + ex.getMessage());
        }
    }

    private boolean confirmOverwrite(java.io.File f) {
        return !f.exists() || JOptionPane.showConfirmDialog(this, f.getName() + " already exists. Overwrite it?", "Export PLY",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /**
     * Binary little endian PLY: position, normal and color of each vertex, the level of the surface (scalar "iso_level") and the
     * triangles. The surfaces are written in the real coordinates of the model (no vertical exaggeration).
     */
    private void writePly(java.io.File file, List<IsoEntry> list, String comment) throws java.io.IOException {
        int nv = 0;
        int nt = 0;
        for (IsoEntry e : list) {
            nv += e.mesh.vertexCount();
            nt += e.mesh.triangleCount();
        }
        StringBuilder h = new StringBuilder();
        h.append("ply\nformat binary_little_endian 1.0\ncomment ").append(comment.replace('\n', ' ')).append('\n');
        h.append("element vertex ").append(nv).append('\n');
        h.append("property float x\nproperty float y\nproperty float z\n");
        h.append("property float nx\nproperty float ny\nproperty float nz\n");
        h.append("property uchar red\nproperty uchar green\nproperty uchar blue\nproperty uchar alpha\n");
        h.append("property float iso_level\n");
        h.append("element face ").append(nt).append('\n');
        h.append("property list uchar int vertex_indices\nend_header\n");
        java.io.OutputStream os = new java.io.BufferedOutputStream(new java.io.FileOutputStream(file), 1 << 16);
        try {
            os.write(h.toString().getBytes("US-ASCII"));
            java.nio.ByteBuffer bb = java.nio.ByteBuffer.allocate(40).order(java.nio.ByteOrder.LITTLE_ENDIAN);
            for (IsoEntry e : list) {
                IsoMesher.Mesh m = e.mesh;
                byte alpha = (byte) Math.round(255 * e.opacity);
                for (int i = 0; i < m.vertexCount(); i++) {
                    bb.clear();
                    for (int c = 0; c < 3; c++) {
                        bb.putFloat(m.vertices[i * 3 + c]);
                    }
                    for (int c = 0; c < 3; c++) {
                        bb.putFloat(m.normals[i * 3 + c]);
                    }
                    bb.put((byte) e.color.getRed()).put((byte) e.color.getGreen()).put((byte) e.color.getBlue()).put(alpha);
                    bb.putFloat((float) e.level);
                    os.write(bb.array(), 0, bb.position());
                }
            }
            java.nio.ByteBuffer fb = java.nio.ByteBuffer.allocate(13).order(java.nio.ByteOrder.LITTLE_ENDIAN);
            int offset = 0;
            for (IsoEntry e : list) {
                IsoMesher.Mesh m = e.mesh;
                for (int t = 0; t < m.indices.length; t += 3) {
                    fb.clear();
                    fb.put((byte) 3).putInt(offset + m.indices[t]).putInt(offset + m.indices[t + 1]).putInt(offset + m.indices[t + 2]);
                    os.write(fb.array(), 0, fb.position());
                }
                offset += m.vertexCount();
            }
        } finally {
            os.close();
        }
    }

    private void shutdown() {
        closed = true;
        if (playTimer != null) {
            playTimer.stop();
        }
        exec.shutdownNow();
        try {
            universe.cleanup();
        } catch (Throwable ignore) {
        }
    }
}
