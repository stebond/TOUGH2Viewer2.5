package Tough2ViewerPRJ;

import java.util.List;
import javax.media.j3d.Appearance;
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
    private final List<PathLineData> files;

    PathLines3D(List<PathLineData> files, String colorKey, double[] range, double[] real, float[] scene, float scale, double zFactor, float width) {
        super();
        this.files = files;
        fileSwitch.setCapability(Switch.ALLOW_SWITCH_READ);
        fileSwitch.setCapability(Switch.ALLOW_SWITCH_WRITE);
        addChild(fileSwitch);
        double[] rg = range;
        if (colorKey != null && rg == null) {
            rg = PathLineData.range(files, colorKey);
        }
        for (int f = 0; f < files.size(); f++) {
            PathLineData d = files.get(f);
            if (d.nLines() == 0) {
                fileSwitch.addChild(new Group());//keeps the index of the file
                continue;
            }
            int total = 0;
            int[] counts = new int[d.nLines()];
            for (int i = 0; i < counts.length; i++) {
                counts[i] = d.lines[i].length;
                total += counts[i];
            }
            double[] val = colorKey == null ? null : d.pointValues(colorKey);
            float[] fc = FILE_COLORS[f % FILE_COLORS.length];
            LineStripArray geo = new LineStripArray(total, GeometryArray.COORDINATES | GeometryArray.COLOR_3, counts);
            int k = 0;
            Point3f p = new Point3f();
            Color3f c = new Color3f(fc[0], fc[1], fc[2]);
            for (int[] line : d.lines) {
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
