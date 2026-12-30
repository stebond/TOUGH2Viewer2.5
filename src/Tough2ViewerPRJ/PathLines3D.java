package Tough2ViewerPRJ;

import java.util.List;
import javax.media.j3d.Appearance;
import javax.media.j3d.PolygonAttributes;
import javax.media.j3d.TriangleArray;
import javax.media.j3d.GeometryArray;
import javax.media.j3d.Group;
import javax.media.j3d.LineAttributes;
import javax.media.j3d.LineStripArray;
import javax.media.j3d.Switch;
import javax.media.j3d.Shape3D;
import javax.vecmath.Color3f;
import javax.vecmath.Point3f;

/**
 * Pathlines (see PathLineData) in the 3D scene: one Shape3D per file, with a strip of segments for every line. The colour is a single
 * colour per file, or follows a quantity of the file (see PathLineData.colorNames) with a rainbow colour map.
 * The coordinates are changed like the ones of the imported shapes: (X - xminReal) * scale + xminScene.
 */
final class PathLines3D extends Group {

    private static final float[][] FILE_COLORS = {
        {0.90f, 0.20f, 0.20f}, {0.15f, 0.45f, 0.90f}, {0.15f, 0.65f, 0.25f}, {0.95f, 0.65f, 0.10f}, {0.60f, 0.30f, 0.75f}, {0.10f, 0.70f, 0.75f}};

    /**
     * @param files the pathlines
     * @param colorKey quantity that gives the colour (null: one colour per file)
     * @param range range of the quantity (min, max), null to compute it
     * @param real real coordinates of the origin of the model (x, y, z)
     * @param scene coordinates of the same point in the scene (x, y, z)
     * @param scale scale of the scene (x and y; z is also multiplied by zFactor)
     * @param width width of the lines in pixels
     */
    private final Switch fileSwitch = new Switch(Switch.CHILD_MASK);
    /** Cones that show the direction of the flow: one child for every file, like fileSwitch. */
    private final Switch vectorSwitch = new Switch(Switch.CHILD_MASK);
    private static final int CONE_SIDES = 12;
    private static final int MAX_CONES = 20000;
    private final List<PathLineData> files;

    PathLines3D(List<PathLineData> files, String colorKey, double[] range, double[] real, float[] scene, float scale, double zFactor, float width) {
        super();
        this.files = files;
        fileSwitch.setCapability(Switch.ALLOW_SWITCH_READ);
        fileSwitch.setCapability(Switch.ALLOW_SWITCH_WRITE);
        addChild(fileSwitch);
        vectorSwitch.setCapability(Switch.ALLOW_SWITCH_READ);
        vectorSwitch.setCapability(Switch.ALLOW_SWITCH_WRITE);
        addChild(vectorSwitch);
        double[] rg = range;
        if (colorKey != null && rg == null) {
            rg = PathLineData.range(files, colorKey);
        }
        for (int f = 0; f < files.size(); f++) {
            PathLineData d = files.get(f);
            int nValid = d.nDrawableLines();
            if (nValid == 0) {
                fileSwitch.addChild(new Group());//keeps the index of the file
                vectorSwitch.addChild(new Group());
                continue;
            }
            int total = 0;
            int[] counts = new int[nValid];
            int ic = 0;
            for (int[] line : d.lines) {
                if (line.length >= 2) {//a strip with fewer than 2 vertices is an error of Java 3D and would hide the lines of all the files
                    counts[ic++] = line.length;
                    total += line.length;
                }
            }
            double[] val = colorKey == null ? null : d.pointValues(colorKey);
            float[] fc = FILE_COLORS[f % FILE_COLORS.length];
            LineStripArray geo = new LineStripArray(total, GeometryArray.COORDINATES | GeometryArray.COLOR_3, counts);
            int k = 0;
            Point3f p = new Point3f();
            Color3f c = new Color3f(fc[0], fc[1], fc[2]);
            for (int[] line : d.lines) {
                if (line.length < 2) {
                    continue;
                }
                for (int pt : line) {
                    p.x = (float) ((d.xyz[3 * pt] - real[0]) * scale + scene[0]);
                    p.y = (float) ((d.xyz[3 * pt + 1] - real[1]) * scale + scene[1]);
                    p.z = (float) ((d.xyz[3 * pt + 2] - real[2]) * scale * zFactor + scene[2]);
                    geo.setCoordinate(k, p);
                    if (val != null && rg != null) {
                        colorMap(val[pt], rg[0], rg[1], c);
                    } else {
                        c.set(fc[0], fc[1], fc[2]);
                    }
                    geo.setColor(k, c);
                    k++;
                }
            }
            LineAttributes la = new LineAttributes();
            la.setLineWidth(width);
            la.setLineAntialiasingEnable(true);
            Appearance app = new Appearance();
            app.setLineAttributes(la);
            Shape3D s = new Shape3D(geo, app);
            fileSwitch.addChild(s);
            vectorSwitch.addChild(cones(d, val, rg, fc, real, scene, scale, zFactor));
        }
        applyVisibility();
    }

    /** Shows the files marked as visible, if the pathlines are visible at all (Tough2Viewer.dataobj.pathVisible). */
    void applyVisibility() {
        java.util.BitSet mask = new java.util.BitSet();
        if (Tough2Viewer.dataobj.pathVisible) {
            for (int i = 0; i < files.size(); i++) {
                mask.set(i, files.get(i).visible);
            }
        }
        fileSwitch.setChildMask(mask);
        if (!Tough2Viewer.dataobj.pathVectorsVisible) {
            mask = new java.util.BitSet();
        }
        vectorSwitch.setChildMask(mask);
    }

    /** Length, base radius and distance between the cones (units of the model) computed from the size of the model. */
    static double[] autoCone() {
        GlobalVariables g = Tough2Viewer.dataobj;
        double size = Math.max(g.get_xmax() - g.get_xmin(), Math.max(g.get_ymax() - g.get_ymin(), g.get_zmax() - g.get_zmin()));
        if (!(size > 0)) {
            size = 1.0;
        }
        double len = size / 50.0;
        return new double[]{len, 0.3 * len, 5.0 * len};
    }

    /**
     * Cones along the lines of a file, one every "distance between the cones" of path length, pointing in the direction of the velocity
     * (the one of the file, linearly interpolated between two points; the direction of the line if the file has no velocity). All the
     * cones of the file are one Shape3D. The tip is lighter than the base, to show their shape without lights.
     */
    private Group cones(PathLineData d, double[] val, double[] rg, float[] fc, double[] real, float[] scene, float scale, double zFactor) {
        GlobalVariables gv = Tough2Viewer.dataobj;
        double[] auto = autoCone();
        double len = gv.pathConeAuto ? auto[0] : gv.pathConeLength;
        double rad = gv.pathConeAuto ? auto[1] : gv.pathConeRadius;
        double spacing = gv.pathConeAuto ? auto[2] : gv.pathConeSpacing;
        Group none = new Group();
        if (!(len > 0) || !(rad > 0) || !(spacing > 0)) {
            return none;
        }
        double[] vel = null;
        for (PathLineData.Array a : d.arrays) {
            if (!a.perLine && a.nc == 3 && a.name.toLowerCase().contains("velocity") && a.v.length >= 3 * d.nPoints) {
                vel = a.v;
                break;
            }
        }
        java.util.ArrayList<float[]> list = new java.util.ArrayList<float[]>();//cone: tip x y z, direction x y z, colour r g b
        Color3f cc = new Color3f();
        boolean full = false;
        for (int[] line : d.lines) {
            double acc = 0, next = spacing / 2.0;
            for (int j = 0; j + 1 < line.length && !full; j++) {
                int a = line[j], b = line[j + 1];
                double dx = d.xyz[3 * b] - d.xyz[3 * a], dy = d.xyz[3 * b + 1] - d.xyz[3 * a + 1], dz = d.xyz[3 * b + 2] - d.xyz[3 * a + 2];
                double seg = Math.sqrt(dx * dx + dy * dy + dz * dz);
                if (!(seg > 0)) {
                    continue;
                }
                while (next <= acc + seg) {
                    double t = (next - acc) / seg;
                    double vx = dx, vy = dy, vz = dz;//direction of the line
                    if (vel != null) {
                        double ux = vel[3 * a] + t * (vel[3 * b] - vel[3 * a]);
                        double uy = vel[3 * a + 1] + t * (vel[3 * b + 1] - vel[3 * a + 1]);
                        double uz = vel[3 * a + 2] + t * (vel[3 * b + 2] - vel[3 * a + 2]);
                        if (ux * ux + uy * uy + uz * uz > 0) {
                            vx = ux;
                            vy = uy;
                            vz = uz;
                        }
                    }
                    double sx = vx * scale, sy = vy * scale, sz = vz * scale * zFactor;//direction in the scene
                    double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
                    if (sl > 0) {
                        double px = d.xyz[3 * a] + t * dx, py = d.xyz[3 * a + 1] + t * dy, pz = d.xyz[3 * a + 2] + t * dz;
                        if (!gv.pathConeSameColor) {
                            cc.set(gv.pathConeColor.getRed() / 255f, gv.pathConeColor.getGreen() / 255f, gv.pathConeColor.getBlue() / 255f);
                        } else if (val != null && rg != null) {
                            colorMap(val[a] + t * (val[b] - val[a]), rg[0], rg[1], cc);
                        } else {
                            cc.set(fc[0], fc[1], fc[2]);
                        }
                        list.add(new float[]{(float) ((px - real[0]) * scale + scene[0]), (float) ((py - real[1]) * scale + scene[1]),
                            (float) ((pz - real[2]) * scale * zFactor + scene[2]), (float) (sx / sl), (float) (sy / sl), (float) (sz / sl),
                            cc.x, cc.y, cc.z});
                        if (list.size() >= MAX_CONES) {
                            full = true;
                            break;
                        }
                    }
                    next += spacing;
                }
                acc += seg;
            }
        }
        if (list.isEmpty()) {
            return none;
        }
        if (full) {
            Tough2Viewer.toLogFile("Pathline cones: only the first " + MAX_CONES + " cones of " + d.name + " are drawn (increase the distance between the cones).");
        }
        int nv = list.size() * CONE_SIDES * 6;
        TriangleArray geo = new TriangleArray(nv, GeometryArray.COORDINATES | GeometryArray.COLOR_3);
        float L = (float) (len * scale), R = (float) (rad * scale);
        int k = 0;
        float[] ring = new float[CONE_SIDES * 3];
        for (float[] c : list) {
            float dx = c[3], dy = c[4], dz = c[5];
            float rx = Math.abs(dz) > 0.9f ? 1f : 0f, rz = Math.abs(dz) > 0.9f ? 0f : 1f;//reference to build the base
            float ux = dy * rz - dz * 0f, uy = dz * rx - dx * rz, uz = dx * 0f - dy * rx;
            float ul = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
            ux /= ul;
            uy /= ul;
            uz /= ul;
            float wx = dy * uz - dz * uy, wy = dz * ux - dx * uz, wz = dx * uy - dy * ux;
            float tx = c[0] + dx * L / 2, ty = c[1] + dy * L / 2, tz = c[2] + dz * L / 2;//tip
            float bx = c[0] - dx * L / 2, by = c[1] - dy * L / 2, bz = c[2] - dz * L / 2;//centre of the base
            for (int i = 0; i < CONE_SIDES; i++) {
                double an = 2.0 * Math.PI * i / CONE_SIDES;
                float ca = (float) Math.cos(an) * R, sa = (float) Math.sin(an) * R;
                ring[3 * i] = bx + ca * ux + sa * wx;
                ring[3 * i + 1] = by + ca * uy + sa * wy;
                ring[3 * i + 2] = bz + ca * uz + sa * wz;
            }
            Color3f tip = new Color3f(Math.min(1f, c[6] * 1.0f), Math.min(1f, c[7] * 1.0f), Math.min(1f, c[8] * 1.0f));
            Color3f side = new Color3f(c[6] * 0.6f, c[7] * 0.6f, c[8] * 0.6f);
            Color3f cap = new Color3f(c[6] * 0.4f, c[7] * 0.4f, c[8] * 0.4f);
            for (int i = 0; i < CONE_SIDES; i++) {
                int i2 = (i + 1) % CONE_SIDES;
                geo.setCoordinate(k, new Point3f(tx, ty, tz));
                geo.setColor(k++, tip);
                geo.setCoordinate(k, new Point3f(ring[3 * i], ring[3 * i + 1], ring[3 * i + 2]));
                geo.setColor(k++, side);
                geo.setCoordinate(k, new Point3f(ring[3 * i2], ring[3 * i2 + 1], ring[3 * i2 + 2]));
                geo.setColor(k++, side);
                geo.setCoordinate(k, new Point3f(bx, by, bz));
                geo.setColor(k++, cap);
                geo.setCoordinate(k, new Point3f(ring[3 * i2], ring[3 * i2 + 1], ring[3 * i2 + 2]));
                geo.setColor(k++, cap);
                geo.setCoordinate(k, new Point3f(ring[3 * i], ring[3 * i + 1], ring[3 * i + 2]));
                geo.setColor(k++, cap);
            }
        }
        PolygonAttributes pa = new PolygonAttributes();
        pa.setCullFace(PolygonAttributes.CULL_NONE);
        Appearance app = new Appearance();
        app.setPolygonAttributes(pa);
        Group g = new Group();
        g.addChild(new Shape3D(geo, app));
        return g;
    }

    /** Rainbow from blue (minimum) to red (maximum). */
    static void colorMap(double v, double lo, double hi, Color3f out) {
        double t = hi > lo ? (v - lo) / (hi - lo) : 0.5;
        t = Math.max(0.0, Math.min(1.0, t));
        double h = t * 4.0;//0..4: blue, cyan, green, yellow, red
        double r, g, b;
        if (h < 1) {
            r = 0;
            g = h;
            b = 1;
        } else if (h < 2) {
            r = 0;
            g = 1;
            b = 2 - h;
        } else if (h < 3) {
            r = h - 2;
            g = 1;
            b = 0;
        } else {
            r = 1;
            g = 4 - h;
            b = 0;
        }
        out.set((float) r, (float) g, (float) b);
    }
}
