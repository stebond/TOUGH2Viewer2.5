import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Generates the 32x32 toolbar icons of the 3D block model window
 * (src/Tough2ViewerPRJ/resources/tb_*.png).
 *
 * Every push button gets  tb_xxx.png (normal) and tb_xxx_pressed.png (pressed);
 * every toggle button gets tb_xxx.png (off, grey LED) and tb_xxx_on.png
 * (selected: tinted sunken tile and green LED).
 * The generated files are normal PNG resources: they can be assigned in the
 * NetBeans designer (icon, pressedIcon, selectedIcon) and replaced at will.
 *
 * Usage: java ToolbarIconGenerator.java <resources folder> [contact sheet.png]
 */
public class ToolbarIconGenerator {

    static final int SS = 8;                 // super-sampling factor
    static final Color OUT = new Color(33, 52, 96);
    static final Color ACC = new Color(240, 128, 16);
    static final Color ACC_D = new Color(176, 82, 0);
    static final Color RED = new Color(214, 40, 48);
    static final Color GREEN = new Color(36, 158, 78);
    static final Color BLUE = new Color(46, 112, 206);
    static final Color FACE = new Color(196, 214, 240);

    // ---------------------------------------------------------------- 3D helper
    static class Cam {
        double az, el, persp, scale, cx = 16, cy = 16;
        Cam(double az, double el, double persp, double scale) {
            this.az = Math.toRadians(az); this.el = Math.toRadians(el);
            this.persp = persp; this.scale = scale;
        }
        double[] rot(double[] p) {
            double x1 = p[0] * Math.cos(az) - p[1] * Math.sin(az);
            double y1 = p[0] * Math.sin(az) + p[1] * Math.cos(az);
            double sy = p[2] * Math.cos(el) + y1 * Math.sin(el);
            double d = y1 * Math.cos(el) - p[2] * Math.sin(el);
            return new double[]{x1, sy, d};
        }
        Point2D.Double pr(double x, double y, double z) {
            double[] r = rot(new double[]{x, y, z});
            double f = persp > 0 ? persp / (persp + r[2]) : 1;
            return new Point2D.Double(cx + r[0] * f * scale, cy - r[1] * f * scale);
        }
        double depth(double[] p) { return rot(p)[2]; }
        boolean visible(double[] n) { return rot(n)[2] < -1e-9; }
    }

    // faces: normal, then 4 vertices (unit cube centred on origin, half size h)
    static double[][][] cubeFaces(double h) {
        return new double[][][]{
            {{1, 0, 0}, {h, -h, -h}, {h, h, -h}, {h, h, h}, {h, -h, h}},
            {{-1, 0, 0}, {-h, h, -h}, {-h, -h, -h}, {-h, -h, h}, {-h, h, h}},
            {{0, 1, 0}, {h, h, -h}, {-h, h, -h}, {-h, h, h}, {h, h, h}},
            {{0, -1, 0}, {-h, -h, -h}, {h, -h, -h}, {h, -h, h}, {-h, -h, h}},
            {{0, 0, 1}, {-h, -h, h}, {h, -h, h}, {h, h, h}, {-h, h, h}},
            {{0, 0, -1}, {-h, h, -h}, {h, h, -h}, {h, -h, -h}, {-h, -h, -h}}};
    }

    static Path2D poly(Cam c, double[][] f, double ox, double oy, double oz) {
        Path2D.Double p = new Path2D.Double();
        for (int i = 1; i <= 4; i++) {
            Point2D.Double q = c.pr(f[i][0] + ox, f[i][1] + oy, f[i][2] + oz);
            if (i == 1) p.moveTo(q.x, q.y); else p.lineTo(q.x, q.y);
        }
        p.closePath();
        return p;
    }

    static Color shade(double[] n, Color base) {
        double l = 0.74 + 0.16 * n[2] + 0.07 * n[0] - 0.06 * n[1];   // simple fixed light
        l = Math.max(0.55, Math.min(1.08, l));
        return new Color(clamp(base.getRed() * l), clamp(base.getGreen() * l), clamp(base.getBlue() * l), base.getAlpha());
    }
    static int clamp(double v) { return (int) Math.max(0, Math.min(255, v)); }

    /** Draws a cube; faces whose normal index is in 'hi' are drawn in accent colour. */
    static void cube(Graphics2D g, Cam c, double h, double ox, double oy, double oz,
                     Color base, int alpha, Set<Integer> hi, boolean edgesOnly) {
        double[][][] faces = cubeFaces(h);
        List<double[][]> vis = new ArrayList<double[][]>();
        List<Integer> idx = new ArrayList<Integer>();
        for (int i = 0; i < 6; i++) {
            if (edgesOnly || c.visible(faces[i][0])) { vis.add(faces[i]); idx.add(i); }
        }
        // painter: far first
        Integer[] order = new Integer[vis.size()];
        for (int i = 0; i < order.length; i++) order[i] = i;
        final double[] dd = new double[vis.size()];
        for (int i = 0; i < dd.length; i++) {
            double[][] f = vis.get(i);
            double s = 0;
            for (int k = 1; k <= 4; k++) s += c.depth(new double[]{f[k][0], f[k][1], f[k][2]});
            dd[i] = s / 4;
        }
        Arrays.sort(order, new Comparator<Integer>() {
            public int compare(Integer a, Integer b) { return Double.compare(dd[b], dd[a]); }
        });
        for (int o : order) {
            double[][] f = vis.get(o);
            Path2D p = poly(c, f, ox, oy, oz);
            Color col = hi != null && hi.contains(idx.get(o)) ? new Color(ACC.getRed(), ACC.getGreen(), ACC.getBlue(), Math.max(alpha, 235)) : shade(f[0], new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha));
            if (!edgesOnly) { g.setColor(col); g.fill(p); }
            g.setColor(OUT);
            g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(p);
        }
    }

    static void line3(Graphics2D g, Cam c, double[] a, double[] b) {
        Point2D.Double p = c.pr(a[0], a[1], a[2]), q = c.pr(b[0], b[1], b[2]);
        g.draw(new Line2D.Double(p, q));
    }

    static void arrowHead(Graphics2D g, Point2D p, Point2D from, double len, double w) {
        double a = Math.atan2(p.getY() - from.getY(), p.getX() - from.getX());
        Path2D.Double h = new Path2D.Double();
        h.moveTo(p.getX(), p.getY());
        h.lineTo(p.getX() - len * Math.cos(a) + w * Math.sin(a), p.getY() - len * Math.sin(a) - w * Math.cos(a));
        h.lineTo(p.getX() - len * Math.cos(a) - w * Math.sin(a), p.getY() - len * Math.sin(a) + w * Math.cos(a));
        h.closePath();
        g.fill(h);
    }

    static void arrow(Graphics2D g, Point2D a, Point2D b, Color col, float w, boolean both) {
        g.setColor(col);
        g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(a, b));
        arrowHead(g, b, a, 4.2, 2.6);
        if (both) arrowHead(g, a, b, 4.2, 2.6);
    }

    static Set<Integer> set(int... v) { Set<Integer> s = new HashSet<Integer>(); for (int i : v) s.add(i); return s; }

    // ---------------------------------------------------------------- glyphs
    static void view(Graphics2D g, int face) {
        // face index: 0 +x right, 1 -x left, 2 +y back, 3 -y front, 4 top, 5 bottom
        double[][] cams = {{-62, 18}, {62, 18}, {152, 18}, {-28, 18}, {-35, 42}, {-30, -38}};
        Cam c = new Cam(cams[face][0], cams[face][1], 0, 13.5);
        cube(g, c, 0.5, 0, 0, 0, FACE, 255, set(face), false);
    }

    static void projection(Graphics2D g, boolean persp) {
        Cam c = new Cam(-35, 28, persp ? 3.0 : 0, 11);
        c.cx = 16; c.cy = 12.5;
        cube(g, c, 0.5, 0, 0, 0, FACE, 255, null, false);
        if (persp) {
            // converging rails
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(ACC);
            g.draw(new Line2D.Double(6, 30, 13.5, 23));
            g.draw(new Line2D.Double(26, 30, 18.5, 23));
            g.setColor(new Color(ACC.getRed(), ACC.getGreen(), ACC.getBlue(), 120));
            g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{1.5f, 1.5f}, 0));
            g.draw(new Line2D.Double(13.5, 23, 16, 20.6));
            g.draw(new Line2D.Double(18.5, 23, 16, 20.6));
            g.setColor(ACC_D);
            g.fill(new Ellipse2D.Double(14.8, 19.4, 2.4, 2.4));
        } else {
            g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.setColor(ACC);
            g.draw(new Line2D.Double(11, 30, 11, 22.5));
            g.draw(new Line2D.Double(21, 30, 21, 22.5));
        }
    }

    static void shift(Graphics2D g, int axis) {
        // axis 2: XY plane (normal z), 0: YZ plane (normal x), 3: XZ plane (normal -y)
        Cam c = new Cam(-35, 28, 0, 14);
        c.cy = 17;
        cube(g, c, 0.5, 0, 0, 0, FACE, 150, null, false);
        double d = 0.78, e = 0.52;
        double[][] q;
        double[] nrm;
        if (axis == 2) { q = new double[][]{{-e, -e, d}, {e, -e, d}, {e, e, d}, {-e, e, d}}; nrm = new double[]{0, 0, 1}; }
        else if (axis == 0) { q = new double[][]{{d, -e, -e}, {d, e, -e}, {d, e, e}, {d, -e, e}}; nrm = new double[]{1, 0, 0}; }
        else { q = new double[][]{{-e, -d, -e}, {e, -d, -e}, {e, -d, e}, {-e, -d, e}}; nrm = new double[]{0, -1, 0}; }
        Path2D.Double p = new Path2D.Double();
        for (int i = 0; i < 4; i++) {
            Point2D.Double s = c.pr(q[i][0], q[i][1], q[i][2]);
            if (i == 0) p.moveTo(s.x, s.y); else p.lineTo(s.x, s.y);
        }
        p.closePath();
        g.setColor(new Color(ACC.getRed(), ACC.getGreen(), ACC.getBlue(), 225));
        g.fill(p);
        g.setColor(ACC_D);
        g.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
        // arrow along the normal, through the slab
        Point2D.Double a = c.pr(nrm[0] * 0.6, nrm[1] * 0.6, nrm[2] * 0.6), b = c.pr(nrm[0] * 1.25, nrm[1] * 1.25, nrm[2] * 1.25);
        arrow(g, a, b, OUT, 1.5f, false);
    }

    static void expand(Graphics2D g, boolean z) {
        Cam c = new Cam(-35, 24, 0, 9.5);
        c.cx = z ? 18 : 14; c.cy = z ? 17.5 : 13.5;
        cube(g, c, 0.5, 0, 0, 0, FACE, 255, null, false);
        if (z) {
            Point2D.Double a = c.pr(-0.9, -0.9, -0.95), b = c.pr(-0.9, -0.9, 0.95);
            arrow(g, a, b, ACC, 2f, true);
        } else {
            Point2D.Double a = c.pr(-0.95, -0.9, -0.95), b = c.pr(1.0, -0.9, -0.95);
            arrow(g, a, b, ACC, 2f, true);
        }
    }

    static void reset(Graphics2D g) {
        Cam c = new Cam(-35, 28, 0, 10);
        cube(g, c, 0.5, 0, 0, 0, FACE, 255, null, false);
        g.setColor(GREEN);
        g.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Arc2D.Double(3.2, 3.2, 25.6, 25.6, 70, 255, Arc2D.OPEN));
        double a = Math.toRadians(70);
        Point2D.Double tip = new Point2D.Double(16 + 12.8 * Math.cos(a), 16 - 12.8 * Math.sin(a));
        arrowHead(g, new Point2D.Double(tip.x - 2.2, tip.y - 0.6), new Point2D.Double(tip.x - 6.5, tip.y + 3.5), 5.2, 3.2);
    }

    static void plot(Graphics2D g) {
        g.setColor(new Color(250, 252, 255));
        g.fill(new RoundRectangle2D.Double(3, 4, 26, 23, 3, 3));
        g.setStroke(new BasicStroke(1.0f));
        g.setColor(new Color(205, 214, 230));
        for (int i = 1; i < 4; i++) g.draw(new Line2D.Double(4, 4 + i * 5.5, 28, 4 + i * 5.5));
        g.setColor(OUT);
        g.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(5, 5, 5, 25));
        g.draw(new Line2D.Double(5, 25, 27, 25));
        g.setColor(BLUE);
        g.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double p = new Path2D.Double();
        p.moveTo(7, 21); p.lineTo(12, 13); p.lineTo(17, 17); p.lineTo(22, 8); p.lineTo(26.5, 11);
        g.draw(p);
        g.setColor(RED);
        for (double[] m : new double[][]{{12, 13}, {22, 8}}) g.fill(new Ellipse2D.Double(m[0] - 1.9, m[1] - 1.9, 3.8, 3.8));
    }

    static void voi(Graphics2D g) {
        Cam c = new Cam(-35, 28, 0, 15.5);
        c.cy = 16.5;
        cube(g, c, 0.5, 0, 0, 0, FACE, 120, null, false);
        double lo = -0.28, hi = 0.28;
        double[][] w = new double[8][];
        int k = 0;
        for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) for (int l = 0; l < 2; l++) w[k++] = new double[]{i == 0 ? lo : hi, j == 0 ? lo : hi, l == 0 ? lo : hi};
        g.setColor(RED);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int[][] edges = {{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
        for (int[] e : edges) line3(g, c, w[e[0]], w[e[1]]);
    }

    static void find(Graphics2D g) {
        Cam c = new Cam(-35, 28, 0, 9);
        c.cx = 13; c.cy = 13;
        cube(g, c, 0.5, 0, 0, 0, FACE, 255, set(4), false);
        g.setColor(new Color(255, 255, 255, 110));
        g.fill(new Ellipse2D.Double(5, 5, 17, 17));
        g.setColor(new Color(60, 70, 90));
        g.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(19.5, 19.5, 28, 28));
        g.setColor(new Color(36, 66, 128));
        g.setStroke(new BasicStroke(2.4f));
        g.draw(new Ellipse2D.Double(5, 5, 17, 17));
    }

    static void camera(Graphics2D g, double dx, double dy, boolean dim) {
        AffineTransform t = g.getTransform();
        g.translate(dx, dy);
        Color body = dim ? new Color(150, 160, 178) : new Color(58, 66, 84);
        g.setColor(body);
        g.fill(new RoundRectangle2D.Double(3, 9, 24, 16, 4, 4));
        g.fill(new RoundRectangle2D.Double(9, 6, 8, 5, 2, 2));
        g.setColor(dim ? new Color(200, 206, 218) : new Color(110, 122, 146));
        g.fill(new Rectangle2D.Double(3, 12, 24, 2.2));
        g.setColor(dim ? new Color(210, 224, 244) : new Color(220, 236, 255));
        g.fill(new Ellipse2D.Double(10, 12, 11, 11));
        g.setColor(dim ? new Color(120, 150, 200) : BLUE);
        g.fill(new Ellipse2D.Double(11.8, 13.8, 7.4, 7.4));
        g.setColor(new Color(255, 255, 255, 190));
        g.fill(new Ellipse2D.Double(13.3, 14.6, 2.4, 2.4));
        if (!dim) { g.setColor(ACC); g.fill(new Ellipse2D.Double(22.3, 10.6, 2.6, 2.6)); }
        g.setTransform(t);
    }

    static void snapshot(Graphics2D g) { camera(g, 0, 1, false); }

    static void snapshotMulti(Graphics2D g) {
        AffineTransform t = g.getTransform();
        g.scale(0.82, 0.82);
        camera(g, 5.5, 0.5, true);
        camera(g, 0.8, 6.5, false);
        g.setTransform(t);
    }

    static void cursor(Graphics2D g, double x, double y) {
        Path2D.Double p = new Path2D.Double();
        p.moveTo(x, y); p.lineTo(x, y + 11); p.lineTo(x + 3, y + 8.2); p.lineTo(x + 5.3, y + 13); p.lineTo(x + 7.2, y + 12.1);
        p.lineTo(x + 4.9, y + 7.4); p.lineTo(x + 8.8, y + 7.4); p.closePath();
        g.setColor(Color.WHITE);
        g.fill(p);
        g.setColor(new Color(20, 20, 30));
        g.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(p);
    }

    static void infoDisc(Graphics2D g, double cx, double cy, double r, Color col) {
        g.setPaint(new GradientPaint(0, (float) (cy - r), col.brighter(), 0, (float) (cy + r), col.darker()));
        g.fill(new Ellipse2D.Double(cx - r, cy - r, 2 * r, 2 * r));
        g.setColor(new Color(255, 255, 255, 235));
        g.fill(new Ellipse2D.Double(cx - 1.4, cy - r * 0.62, 2.8, 2.8));
        g.fill(new RoundRectangle2D.Double(cx - 1.4, cy - r * 0.62 + 4.2, 2.8, r * 0.95, 1.2, 1.2));
    }

    static void info(Graphics2D g) {
        infoDisc(g, 13, 13, 10, BLUE);
        cursor(g, 17.5, 16.5);
    }

    static void infoLive(Graphics2D g) {
        // speech bubble with "i" + cursor with motion trail
        g.setColor(new Color(0, 150, 160));
        Path2D.Double b = new Path2D.Double();
        b.append(new RoundRectangle2D.Double(3, 3, 21, 15, 6, 6), false);
        g.fill(b);
        Path2D.Double tail = new Path2D.Double();
        tail.moveTo(8, 17); tail.lineTo(8.5, 22); tail.lineTo(13.5, 17.5); tail.closePath();
        g.fill(tail);
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(12.2, 5.6, 2.8, 2.8));
        g.fill(new RoundRectangle2D.Double(12.2, 9.8, 2.8, 5.6, 1.2, 1.2));
        g.setColor(new Color(0, 150, 160, 150));
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{1.6f, 2.2f}, 0));
        g.draw(new Line2D.Double(17, 28, 22, 24));
        g.draw(new Line2D.Double(14, 29, 20, 25.4));
        cursor(g, 21, 18);
    }

    static void grid(Graphics2D g, boolean[][] sel, Color selCol, boolean[][] second, Color secCol) {
        double s = 7.2, gap = 1.6, o = 16 - (3 * s + 2 * gap) / 2;
        for (int r = 0; r < 3; r++) for (int c = 0; c < 3; c++) {
            double x = o + c * (s + gap), y = o + r * (s + gap);
            RoundRectangle2D.Double rr = new RoundRectangle2D.Double(x, y, s, s, 1.8, 1.8);
            Color fill = sel != null && sel[r][c] ? selCol : (second != null && second[r][c] ? secCol : FACE);
            g.setColor(fill);
            g.fill(rr);
            g.setColor(OUT);
            g.setStroke(new BasicStroke(0.9f));
            g.draw(rr);
        }
    }

    static void plusBadge(Graphics2D g, double cx, double cy, Color col) {
        g.setColor(Color.WHITE);
        g.fill(new Ellipse2D.Double(cx - 5, cy - 5, 10, 10));
        g.setColor(col);
        g.fill(new Ellipse2D.Double(cx - 4.2, cy - 4.2, 8.4, 8.4));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Line2D.Double(cx - 2.2, cy, cx + 2.2, cy));
        g.draw(new Line2D.Double(cx, cy - 2.2, cx, cy + 2.2));
    }

    static void selMulti(Graphics2D g) {
        boolean[][] s = {{true, false, false}, {false, true, false}, {false, false, true}};
        s[0][2] = true; s[2][0] = true; s[1][1] = true; s[0][0] = true; s[2][2] = false;
        grid(g, s, RED, null, null);
        plusBadge(g, 25.5, 25.5, GREEN);
    }

    static void selNeigh(Graphics2D g) {
        boolean[][] centre = new boolean[3][3];
        centre[1][1] = true;
        boolean[][] nb = {{false, true, false}, {true, false, true}, {false, true, false}};
        grid(g, centre, RED, nb, ACC);
    }

    static void selAdvanced(Graphics2D g) {
        boolean[][] s = {{false, false, false}, {false, true, true}, {false, true, true}};
        grid(g, s, RED, null, null);
        // lasso
        g.setColor(BLUE);
        g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{2.4f, 1.8f}, 0));
        Path2D.Double l = new Path2D.Double();
        l.moveTo(11, 12.5);
        l.curveTo(14, 7.5, 27, 9, 28, 17);
        l.curveTo(29, 25, 18, 29, 10.5, 24);
        l.curveTo(5, 20, 7, 14.5, 11, 12.5);
        g.draw(l);
        // sparkle
        g.setColor(ACC);
        Path2D.Double st = new Path2D.Double();
        double cx = 6, cy = 6;
        st.moveTo(cx, cy - 4); st.lineTo(cx + 1.1, cy - 1.1); st.lineTo(cx + 4, cy); st.lineTo(cx + 1.1, cy + 1.1);
        st.lineTo(cx, cy + 4); st.lineTo(cx - 1.1, cy + 1.1); st.lineTo(cx - 4, cy); st.lineTo(cx - 1.1, cy - 1.1);
        st.closePath();
        g.fill(st);
    }

    static void editSel(Graphics2D g) {
        boolean[][] s = {{true, true, false}, {true, true, false}, {false, false, false}};
        AffineTransform t = g.getTransform();
        g.translate(-2.5, -1.5);
        grid(g, s, RED, null, null);
        g.setTransform(t);
        // pencil
        AffineTransform t2 = g.getTransform();
        g.translate(16.5, 28.5);
        g.rotate(-Math.PI / 4);
        g.setColor(new Color(250, 200, 40));
        g.fill(new Rectangle2D.Double(0, -2.6, 15, 5.2));
        g.setColor(new Color(235, 150, 150));
        g.fill(new Rectangle2D.Double(15, -2.6, 3, 5.2));
        Path2D.Double tip = new Path2D.Double();
        tip.moveTo(0, -2.6); tip.lineTo(-4.5, 0); tip.lineTo(0, 2.6); tip.closePath();
        g.setColor(new Color(240, 214, 170));
        g.fill(tip);
        g.setColor(new Color(50, 50, 60));
        g.fill(new Polygon(new int[]{(int) -4.5, (int) -2.6, (int) -2.6}, new int[]{0, -1, 1}, 3));
        g.setColor(OUT);
        g.setStroke(new BasicStroke(0.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Rectangle2D.Double(0, -2.6, 18, 5.2));
        g.draw(tip);
        g.setTransform(t2);
    }

    static void surface(Graphics2D g) {
        // layered earth block with a wavy green top surface
        int n = 12;
        double x0 = 4, x1 = 24, dx = 4, dy = -4.2, ytop = 11, ybot = 25;
        // front face strata
        Color[] strata = {new Color(150, 98, 54), new Color(190, 140, 80), new Color(214, 182, 120)};
        for (int s = 0; s < 3; s++) {
            Path2D.Double p = new Path2D.Double();
            double ya = ytop + 2 + s * (ybot - ytop - 2) / 3.0, yb = ytop + 2 + (s + 1) * (ybot - ytop - 2) / 3.0;
            p.moveTo(x0, ya); p.lineTo(x1, ya); p.lineTo(x1, yb); p.lineTo(x0, yb); p.closePath();
            g.setColor(strata[s]);
            g.fill(p);
            Path2D.Double side = new Path2D.Double();
            side.moveTo(x1, ya); side.lineTo(x1 + dx, ya + dy); side.lineTo(x1 + dx, yb + dy); side.lineTo(x1, yb); side.closePath();
            g.setColor(strata[s].darker());
            g.fill(side);
        }
        // wavy top
        Path2D.Double top = new Path2D.Double();
        for (int i = 0; i <= n; i++) {
            double u = i / (double) n;
            double x = x0 + u * (x1 - x0), y = ytop + 1.2 * Math.sin(u * 2 * Math.PI * 1.1);
            if (i == 0) top.moveTo(x, y); else top.lineTo(x, y);
        }
        for (int i = n; i >= 0; i--) {
            double u = i / (double) n;
            double x = x0 + u * (x1 - x0) + dx, y = ytop + dy + 1.2 * Math.sin(u * 2 * Math.PI * 1.1 + 1.0);
            top.lineTo(x, y);
        }
        top.closePath();
        g.setPaint(new GradientPaint(0, 6, new Color(110, 205, 110), 0, 13, new Color(40, 150, 70)));
        g.fill(top);
        g.setColor(new Color(20, 90, 40));
        g.setStroke(new BasicStroke(1.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(top);
        g.setColor(OUT);
        g.draw(new Line2D.Double(x0, ytop + 2, x0, ybot));
        g.draw(new Line2D.Double(x0, ybot, x1, ybot));
        g.draw(new Line2D.Double(x1, ybot, x1 + dx, ybot + dy));
        g.draw(new Line2D.Double(x1 + dx, ybot + dy, x1 + dx, ytop + dy + 2));
        g.draw(new Line2D.Double(x1, ytop + 2, x1, ybot));
        // thin arrow indicating "control"
        g.setColor(ACC);
        arrow(g, new Point2D.Double(28.5, 20), new Point2D.Double(28.5, 6.5), ACC, 1.8f, true);
    }

    // ---------------------------------------------------------------- tiles
    static BufferedImage render(String kind, Object arg, String state, int size) {
        int S = size * SS / 32 * 4 / 4;
        BufferedImage img = new BufferedImage(32 * SS, 32 * SS, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.scale(SS, SS);
        boolean on = state.equals("on"), pressed = state.equals("pressed");
        if (on) tile(g, true);
        if (pressed) tile(g, false);
        glyph(g, kind, arg);
        if (kind.startsWith("T:")) led(g, on);
        g.dispose();
        // down-sample in halving steps
        BufferedImage cur = img;
        while (cur.getWidth() > 32) {
            int w = cur.getWidth() / 2;
            BufferedImage n = new BufferedImage(w, w, BufferedImage.TYPE_INT_ARGB);
            Graphics2D gg = n.createGraphics();
            gg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            gg.drawImage(cur, 0, 0, w, w, null);
            gg.dispose();
            cur = n;
        }
        return cur;
    }

    static void tile(Graphics2D g, boolean accent) {
        RoundRectangle2D.Double r = new RoundRectangle2D.Double(0.8, 0.8, 30.4, 30.4, 8, 8);
        if (accent) {
            g.setPaint(new GradientPaint(0, 0, new Color(255, 214, 120), 0, 32, new Color(255, 240, 200)));
        } else {
            g.setPaint(new GradientPaint(0, 0, new Color(196, 202, 214), 0, 32, new Color(222, 226, 234)));
        }
        g.fill(r);
        // inset shadow (sunken look): dark on top/left, light on bottom/right
        Shape clip = g.getClip();
        g.setClip(r);
        g.setColor(new Color(90, 60, 10, accent ? 120 : 90));
        g.setStroke(new BasicStroke(2.6f));
        g.draw(new Line2D.Double(0.8, 1.9, 31.2, 1.9));
        g.draw(new Line2D.Double(1.9, 0.8, 1.9, 31.2));
        g.setColor(new Color(255, 255, 255, 170));
        g.draw(new Line2D.Double(0.8, 30.2, 31.2, 30.2));
        g.draw(new Line2D.Double(30.2, 0.8, 30.2, 31.2));
        g.setClip(clip);
        g.setColor(accent ? new Color(196, 120, 20) : new Color(128, 136, 152));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(r);
    }

    static void led(Graphics2D g, boolean on) {
        double x = 27.6, y = 4.4, r = 2.7;
        g.setColor(new Color(255, 255, 255, 230));
        g.fill(new Ellipse2D.Double(x - r - 0.9, y - r - 0.9, 2 * r + 1.8, 2 * r + 1.8));
        if (on) {
            g.setPaint(new RadialGradientPaint(new Point2D.Double(x - 0.7, y - 0.8), (float) r * 1.4f, new float[]{0f, 1f},
                    new Color[]{new Color(190, 255, 190), new Color(20, 150, 50)}));
        } else {
            g.setColor(new Color(150, 156, 168));
        }
        g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
        g.setColor(on ? new Color(10, 90, 30) : new Color(100, 106, 120));
        g.setStroke(new BasicStroke(0.7f));
        g.draw(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
    }

    static void glyph(Graphics2D g, String kind, Object arg) {
        String k = kind.startsWith("T:") ? kind.substring(2) : kind;
        if (k.equals("view")) view(g, (Integer) arg);
        else if (k.equals("parallel")) projection(g, false);
        else if (k.equals("perspective")) projection(g, true);
        else if (k.equals("shift")) shift(g, (Integer) arg);
        else if (k.equals("expandz")) expand(g, true);
        else if (k.equals("expandx")) expand(g, false);
        else if (k.equals("reset")) reset(g);
        else if (k.equals("plot")) plot(g);
        else if (k.equals("voi")) voi(g);
        else if (k.equals("find")) find(g);
        else if (k.equals("snapshot")) snapshot(g);
        else if (k.equals("snapshots")) snapshotMulti(g);
        else if (k.equals("info")) info(g);
        else if (k.equals("infolive")) infoLive(g);
        else if (k.equals("selmulti")) selMulti(g);
        else if (k.equals("selneigh")) selNeigh(g);
        else if (k.equals("seladv")) selAdvanced(g);
        else if (k.equals("editsel")) editSel(g);
        else if (k.equals("surface")) surface(g);
    }

    static final Object[][] ICONS = {
        // name, kind, arg, toggle
        {"tb_view_top", "view", 4, false}, {"tb_view_bottom", "view", 5, false}, {"tb_view_right", "view", 0, false},
        {"tb_view_left", "view", 1, false}, {"tb_view_front", "view", 3, false}, {"tb_view_back", "view", 2, false},
        {"tb_parallel", "parallel", 0, false}, {"tb_perspective", "perspective", 0, false},
        {"tb_shift_xy", "shift", 2, true}, {"tb_shift_yz", "shift", 0, true}, {"tb_shift_xz", "shift", 3, true},
        {"tb_expand_z", "expandz", 0, false}, {"tb_expand_x", "expandx", 0, false}, {"tb_reset", "reset", 0, false},
        {"tb_plot2d", "plot", 0, true}, {"tb_voi", "voi", 0, true}, {"tb_find", "find", 0, false},
        {"tb_snapshot", "snapshot", 0, false}, {"tb_snapshots", "snapshots", 0, false},
        {"tb_info", "info", 0, true}, {"tb_info_live", "infolive", 0, true},
        {"tb_select_multi", "selmulti", 0, true}, {"tb_select_neighbours", "selneigh", 0, true},
        {"tb_select_advanced", "seladv", 0, true}, {"tb_edit_selection", "editsel", 0, false},
        {"tb_surface", "surface", 0, false}};

    public static void main(String[] a) throws Exception {
        File dir = new File(a[0]);
        List<BufferedImage[]> sheet = new ArrayList<BufferedImage[]>();
        for (Object[] ic : ICONS) {
            String name = (String) ic[0];
            boolean toggle = (Boolean) ic[3];
            String kind = (toggle ? "T:" : "") + ic[1];
            BufferedImage off = render(kind, ic[2], "off", 32);
            BufferedImage second = render(kind, ic[2], toggle ? "on" : "pressed", 32);
            ImageIO.write(off, "png", new File(dir, name + ".png"));
            ImageIO.write(second, "png", new File(dir, name + (toggle ? "_on" : "_pressed") + ".png"));
            sheet.add(new BufferedImage[]{off, second});
        }
        if (a.length > 1) {
            int cols = 6, cell = 100, rows = (sheet.size() + cols - 1) / cols;
            BufferedImage s = new BufferedImage(cols * 2 * cell + 20, rows * cell + 20, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = s.createGraphics();
            g.setColor(new Color(238, 238, 238));
            g.fillRect(0, 0, s.getWidth(), s.getHeight());
            for (int i = 0; i < sheet.size(); i++) {
                int cx = 10 + (i % cols) * 2 * cell, cy = 10 + (i / cols) * cell;
                for (int j = 0; j < 2; j++) {
                    g.drawImage(sheet.get(i)[j], cx + j * cell + 4, cy + 4, 92, 92, null);
                }
            }
            // true size strip
            g.dispose();
            ImageIO.write(s, "png", new File(a[1]));
        }
    }
}
