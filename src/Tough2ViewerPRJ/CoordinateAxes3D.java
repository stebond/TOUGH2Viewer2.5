package Tough2ViewerPRJ;

import java.awt.Font;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import javax.media.j3d.Appearance;
import javax.media.j3d.ColoringAttributes;
import javax.media.j3d.Font3D;
import javax.media.j3d.FontExtrusion;
import javax.media.j3d.Group;
import javax.media.j3d.LineArray;
import javax.media.j3d.LineAttributes;
import javax.media.j3d.OrientedShape3D;
import javax.media.j3d.PolygonAttributes;
import javax.media.j3d.Shape3D;
import javax.media.j3d.Text3D;
import javax.media.j3d.Transform3D;
import javax.media.j3d.TransformGroup;
import javax.vecmath.Color3f;
import javax.vecmath.Point3f;
import javax.vecmath.Vector3f;

/**
 * ParaView-like "cube axes": three axes drawn along three edges of the model
 * bounding box that meet in one corner, with tick marks and the real model
 * coordinates written at the ticks. The labels always face the viewer.
 * <p>
 * The static helpers keep the visibility in one place: the setting is shared by
 * the legacy and the beta 3D windows, it is saved in the .ini file and restored
 * at the next start.
 */
public class CoordinateAxes3D extends Group {

    private static final Color3f[] COLORS = {
        new Color3f(0.85f, 0.10f, 0.10f),
        new Color3f(0.00f, 0.55f, 0.00f),
        new Color3f(0.10f, 0.20f, 0.90f)};
    private static final String[] NAMES = {"X", "Y", "Z"};
    private static final int TARGET_TICKS = 5;

    private final Font3D font;
    private final float labelScale;
    private final Appearance[] textAppearance = new Appearance[3];
    private final Appearance[] lineAppearance = new Appearance[3];

    /**
     * @param s scene coordinates of the bounding box (min/max of x, y, z)
     * @param r real model coordinates of the same box (min/max of x, y, z)
     */
    public CoordinateAxes3D(float[] s, double[] r) {
        float extent = Math.max(s[1] - s[0], Math.max(s[3] - s[2], s[5] - s[4]));
        if (!(extent > 0)) {
            extent = 1.0f;
        }
        labelScale = 0.035f * extent;
        float tick = 0.02f * extent;
        float gap = 0.03f * extent;
        float offset = 0.06f * extent;
        // logical font: "Times" fails to triangulate in Text3D on newer JDKs
        font = new Font3D(new Font("Serif", Font.PLAIN, 1), new FontExtrusion());
        for (int i = 0; i < 3; i++) {
            textAppearance[i] = appearance(COLORS[i], false);
            lineAppearance[i] = appearance(COLORS[i], true);
        }
        // the three axes meet in the corner (xmin, ymin, zmin)
        float[] o = {s[0], s[2], s[4]};
        float[] end = {s[1], s[3], s[5]};
        for (int axis = 0; axis < 3; axis++) {
            int a = (axis + 1) % 3;
            int b = (axis + 2) % 3;
            // ticks and labels leave the box along the diagonal of the two other directions
            float[] dir = new float[3];
            dir[a] = -1.0f;
            dir[b] = -1.0f;
            float n = (float) Math.sqrt(2.0);
            for (int k = 0; k < 3; k++) {
                dir[k] /= n;
            }
            // the axis is moved away from the box, otherwise the blocks hide it
            float[] oa = o.clone();
            oa[a] += dir[a] * offset;
            oa[b] += dir[b] * offset;
            buildAxis(axis, oa, end[axis], r[2 * axis], r[2 * axis + 1], dir, tick, gap);
        }
    }

    private void buildAxis(int axis, float[] o, float sEnd, double r0, double r1,
            float[] dir, float tick, float gap) {
        float s0 = o[axis];
        double range = r1 - r0;
        double[] values;
        if (range > 0 && !Double.isInfinite(range)) {
            double step = niceStep(range / TARGET_TICKS);
            long first = (long) Math.ceil(r0 / step - 1e-9);
            long last = (long) Math.floor(r1 / step + 1e-9);
            int count = (int) Math.max(1, last - first + 1);
            values = new double[count];
            for (int i = 0; i < count; i++) {
                values[i] = (first + i) * step;
            }
            if (last < first) {
                values = new double[]{r0};
            }
            labelFormat(step, Math.max(Math.abs(r0), Math.abs(r1)));
        } else {
            values = new double[]{r0};
            labelFormat(Math.max(Math.abs(r0), 1.0) , Math.abs(r0));
        }
        // axis line + tick marks in a single LineArray
        LineArray lines = new LineArray(2 + 2 * values.length, LineArray.COORDINATES);
        float[] p = o.clone();
        lines.setCoordinate(0, new Point3f(p[0], p[1], p[2]));
        p[axis] = sEnd;
        lines.setCoordinate(1, new Point3f(p[0], p[1], p[2]));
        for (int i = 0; i < values.length; i++) {
            float pos = (range > 0) ? (float) (s0 + (values[i] - r0) / range * (sEnd - s0)) : s0;
            float[] t0 = o.clone();
            t0[axis] = pos;
            float[] t1 = t0.clone();
            for (int k = 0; k < 3; k++) {
                t1[k] += dir[k] * tick;
            }
            lines.setCoordinate(2 + 2 * i, new Point3f(t0[0], t0[1], t0[2]));
            lines.setCoordinate(3 + 2 * i, new Point3f(t1[0], t1[1], t1[2]));
            label(format(values[i]), t1, dir, gap, axis, 1.0f);
        }
        addChild(new Shape3D(lines, lineAppearance[axis]));
        // axis name, beyond the end of the axis
        float[] mid = o.clone();
        mid[axis] = sEnd + 3.0f * gap;
        label(NAMES[axis], mid, new float[]{0, 0, 0}, 0.0f, axis, 1.6f);
    }

    private void label(String text, float[] at, float[] dir, float gap, int axis, float size) {
        Text3D t3d = new Text3D(font, text, new Point3f(0, 0, 0), Text3D.ALIGN_CENTER, Text3D.PATH_RIGHT);
        OrientedShape3D shape = new OrientedShape3D();
        shape.setGeometry(t3d);
        shape.setAppearance(textAppearance[axis]);
        shape.setAlignmentMode(OrientedShape3D.ROTATE_ABOUT_POINT);
        shape.setRotationPoint(new Point3f(0, 0, 0));
        Transform3D tr = new Transform3D();
        tr.setScale(labelScale * size);
        tr.setTranslation(new Vector3f(at[0] + dir[0] * gap, at[1] + dir[1] * gap, at[2] + dir[2] * gap));
        TransformGroup tg = new TransformGroup(tr);
        tg.addChild(shape);
        addChild(tg);
    }

    private static Appearance appearance(Color3f color, boolean line) {
        Appearance ap = new Appearance();
        ColoringAttributes ca = new ColoringAttributes();
        ca.setColor(color);
        ca.setShadeModel(ColoringAttributes.SHADE_FLAT);
        ap.setColoringAttributes(ca);
        if (line) {
            LineAttributes la = new LineAttributes();
            la.setLineWidth(1.5f);
            ap.setLineAttributes(la);
        } else {
            PolygonAttributes pa = new PolygonAttributes();
            pa.setCullFace(PolygonAttributes.CULL_NONE);
            ap.setPolygonAttributes(pa);
        }
        return ap;
    }

    // ------------------------------------------------------------------
    // tick values and number format
    // ------------------------------------------------------------------
    /** Rounds a raw step to 1, 2 or 5 times a power of ten. */
    static double niceStep(double raw) {
        if (!(raw > 0)) {
            return 1.0;
        }
        double pow = Math.pow(10.0, Math.floor(Math.log10(raw)));
        double f = raw / pow;
        double nice = f < 1.5 ? 1.0 : f < 3.5 ? 2.0 : f < 7.5 ? 5.0 : 10.0;
        return nice * pow;
    }

    private DecimalFormat fmt = new DecimalFormat("0");

    private void labelFormat(double step, double maxAbs) {
        DecimalFormatSymbols sym = DecimalFormatSymbols.getInstance(Locale.US);
        if (maxAbs >= 1.0e7 || (step < 1.0e-3 && step > 0)) {
            fmt = new DecimalFormat("0.###E0", sym);
            return;
        }
        int decimals = step >= 1.0 ? 0 : (int) Math.min(6, Math.ceil(-Math.log10(step) - 1e-9));
        StringBuilder pattern = new StringBuilder("0");
        if (decimals > 0) {
            pattern.append('.');
            for (int i = 0; i < decimals; i++) {
                pattern.append('0');
            }
        }
        fmt = new DecimalFormat(pattern.toString(), sym);
    }

    private String format(double v) {
        if (Math.abs(v) < 1.0e-12) {
            v = 0.0;
        }
        return fmt.format(v);
    }

    // ------------------------------------------------------------------
    // shared setting: both 3D windows, the check box, the scene tree and the .ini file
    // ------------------------------------------------------------------
    /** Real extent of the loaded model measured on the block faces: xmin, xmax, ymin, ymax, zmin, zmax. */
    static double[] realBox() {
        return Tough2Viewer.dataobj.get_blockExtent();
    }

    /**
     * Converts a real box to scene coordinates. The scene places the centre of the first block
     * (real xmin, ymin, zmin of the centres) at sx0, sy0, sz0.
     */
    static float[] sceneBox(double[] real, float sx0, float sy0, float sz0, float riduzione, double zfactor) {
        GlobalVariables d = Tough2Viewer.dataobj;
        double xc = d.get_xmin(), yc = d.get_ymin(), zc = d.get_zmin();
        return new float[]{
            (float) (sx0 + (real[0] - xc) * riduzione), (float) (sx0 + (real[1] - xc) * riduzione),
            (float) (sy0 + (real[2] - yc) * riduzione), (float) (sy0 + (real[3] - yc) * riduzione),
            (float) (sz0 + (real[4] - zc) * riduzione * zfactor), (float) (sz0 + (real[5] - zc) * riduzione * zfactor)};
    }

    /**
     * Shows or hides the bound (box around the blocks) in every open 3D window
     * and saves the choice in the .ini file. Never throws.
     */
    static void applyBoundVisibility(boolean visible) {
        try {
            Tough2Viewer.dataobj.boundVisible3D = visible;
            if (Tough2Viewer.tough2viewerGUI != null) {
                if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
                    Tough2Viewer.tough2viewerGUI.VoronoiModel3D.setBoundVisibility(visible);
                }
                if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta != null) {
                    Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta.setBoundVisible(visible);
                }
            }
            Tough2Viewer.dataobj.write_tough2viewer_settings();
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("CoordinateAxes3D.applyBoundVisibility: " + ex);
        }
    }

    /**
     * Shows or hides the axes with coordinates in every open 3D window and
     * saves the choice in the .ini file. Never throws.
     */
    static void applyVisibility(boolean visible) {
        try {
            Tough2Viewer.dataobj.axisCoordVisible = visible;
            if (Tough2Viewer.tough2viewerGUI != null) {
                if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D != null) {
                    Tough2Viewer.tough2viewerGUI.VoronoiModel3D.setCoordAxesVisibility(visible);
                }
                if (Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta != null) {
                    Tough2Viewer.tough2viewerGUI.VoronoiModel3D_beta.setCoordAxesVisibility(visible);
                }
            }
            Tough2Viewer.dataobj.write_tough2viewer_settings();
        } catch (RuntimeException ex) {
            Tough2Viewer.toLogFile("CoordinateAxes3D.applyVisibility: " + ex);
        }
    }
}
