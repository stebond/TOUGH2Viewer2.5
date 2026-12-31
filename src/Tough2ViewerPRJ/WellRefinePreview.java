package Tough2ViewerPRJ;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * 2D preview of the points made by {@link WellRefine}: a slice of the points is drawn with the same scale on both axes. Views:
 * 0 = section across the wells (across, z), 1 = top view (across, along), 2 = side view along the wells (along, z).
 * "along" is the direction of the wells, "across" the horizontal direction perpendicular to them. Wheel: zoom; drag: move.
 */
final class WellRefinePreview extends JPanel {

    static final String[] VIEWS = {"Section across the wells (across, z)", "Top view (across, along)", "Side view along the wells (along, z)"};
    private static final Color[] ROCK = {new Color(0x1f77b4), new Color(0x2ca02c), new Color(0x9467bd), new Color(0x17becf), new Color(0x8c564b),
        new Color(0xe377c2), new Color(0xbcbd22)};

    interface Status {
        void text(String s);
    }

    private WellRefine.Model model;
    private int view;
    /** centre of the slice (the third coordinate) and half thickness of the slice, m */
    private double slabCentre;
    private double slabTol = 1.0;
    /** centre of the window and half width, m */
    private double cu;
    private double cv;
    private double half = 20;
    private boolean showGrid = true;
    private boolean showAdded = true;
    private boolean showRings = true;
    private Status status;
    private int dragX;
    private int dragY;
    private int nShown;

    WellRefinePreview() {
        setPreferredSize(new Dimension(520, 420));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createLineBorder(Color.GRAY));
        MouseAdapter ma = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragX = e.getX();
                dragY = e.getY();
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                double s = scale();
                cu -= (e.getX() - dragX) / s;
                cv += (e.getY() - dragY) / s;
                dragX = e.getX();
                dragY = e.getY();
                repaint();
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                if (status != null) {
                    double s = scale();
                    double u = cu + (e.getX() - getWidth() / 2.0) / s;
                    double v = cv - (e.getY() - getHeight() / 2.0) / s;
                    status.text(String.format(Locale.ROOT, "%s = %.4g m,  %s = %.4g m", axisName(0), u, axisName(1), v));
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                double s = scale();
                double u = cu + (e.getX() - getWidth() / 2.0) / s;
                double v = cv - (e.getY() - getHeight() / 2.0) / s;
                double f = Math.pow(1.2, e.getWheelRotation());
                half = Math.max(0.05, Math.min(1.0e6, half * f));
                double s2 = scale();
                cu = u - (e.getX() - getWidth() / 2.0) / s2;
                cv = v + (e.getY() - getHeight() / 2.0) / s2;
                repaint();
            }
        };
        addMouseListener(ma);
        addMouseMotionListener(ma);
        addMouseWheelListener(ma);
    }

    void setStatus(Status s) {
        status = s;
    }

    void setModel(WellRefine.Model m) {
        model = m;
        repaint();
    }

    void setView(int v) {
        view = v;
    }

    void setSlab(double centre, double tol) {
        slabCentre = centre;
        slabTol = Math.max(0.0, tol);
        repaint();
    }

    void setWindow(double u, double v, double halfWidth) {
        cu = u;
        cv = v;
        half = Math.max(0.05, halfWidth);
        repaint();
    }

    double[] window() {
        return new double[]{cu, cv, half};
    }

    void setShow(boolean grid, boolean added, boolean rings) {
        showGrid = grid;
        showAdded = added;
        showRings = rings;
        repaint();
    }

    private String axisName(int k) {
        boolean x = model != null && model.par.alongX;
        String across = x ? "y" : "x";
        String along = x ? "x" : "y";
        switch (view) {
            case 0:
                return k == 0 ? across : "z";
            case 1:
                return k == 0 ? across : along;
            default:
                return k == 0 ? along : "z";
        }
    }

    private double scale() {
        return Math.min(getWidth(), getHeight()) / (2.0 * half) * (getWidth() >= getHeight() ? 1.0 : 1.0);
    }

    /** across, along, z of a point */
    private double[] split(double[] p) {
        boolean x = model.par.alongX;
        return new double[]{x ? p[1] : p[0], x ? p[0] : p[1], p[2]};
    }

    /** u, v and the coordinate of the slice of a point in the current view */
    private double[] project(double[] p) {
        double[] s = split(p);
        switch (view) {
            case 0:
                return new double[]{s[0], s[2], s[1]};
            case 1:
                return new double[]{s[0], s[1], s[2]};
            default:
                return new double[]{s[1], s[2], s[0]};
        }
    }

    /** Fits the window to the points of the slice. */
    void fit() {
        if (model == null) {
            return;
        }
        double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE};
        double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE};
        boolean any = false;
        for (List<double[]> src : java.util.Arrays.asList(model.wells, model.pipes, model.added, model.grid)) {
            for (double[] p : src) {
                double[] q = project(p);
                if (Math.abs(q[2] - slabCentre) > slabTol) {
                    continue;
                }
                any = true;
                lo[0] = Math.min(lo[0], q[0]);
                hi[0] = Math.max(hi[0], q[0]);
                lo[1] = Math.min(lo[1], q[1]);
                hi[1] = Math.max(hi[1], q[1]);
            }
        }
        if (!any) {
            return;
        }
        cu = 0.5 * (lo[0] + hi[0]);
        cv = 0.5 * (lo[1] + hi[1]);
        double w = Math.max(hi[0] - lo[0], (hi[1] - lo[1]) * getWidth() / Math.max(1.0, getHeight()));
        half = Math.max(0.05, 0.55 * w);
        repaint();
    }

    private static double niceStep(double raw) {
        double e = Math.pow(10, Math.floor(Math.log10(raw)));
        double f = raw / e;
        return (f < 1.5 ? 1 : f < 3.5 ? 2 : f < 7.5 ? 5 : 10) * e;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 11));
        if (model == null) {
            g.setColor(Color.GRAY);
            g.drawString("Press \"Preview\" to see the points.", 12, 22);
            g.dispose();
            return;
        }
        double s = scale();
        double uMin = cu - w / 2.0 / s;
        double uMax = cu + w / 2.0 / s;
        double vMin = cv - h / 2.0 / s;
        double vMax = cv + h / 2.0 / s;
        // grid lines
        double step = niceStep(80.0 / s);
        g.setStroke(new BasicStroke(1f));
        FontMetrics fm = g.getFontMetrics();
        for (double u = Math.ceil(uMin / step) * step; u <= uMax; u += step) {
            int px = (int) Math.round(w / 2.0 + (u - cu) * s);
            g.setColor(Math.abs(u) < step * 1e-6 ? new Color(200, 200, 200) : new Color(236, 236, 236));
            g.drawLine(px, 0, px, h);
            g.setColor(Color.DARK_GRAY);
            g.drawString(label(u, step), px + 2, h - 4);
        }
        for (double v = Math.ceil(vMin / step) * step; v <= vMax; v += step) {
            int py = (int) Math.round(h / 2.0 - (v - cv) * s);
            g.setColor(Math.abs(v) < step * 1e-6 ? new Color(200, 200, 200) : new Color(236, 236, 236));
            g.drawLine(0, py, w, py);
            g.setColor(Color.DARK_GRAY);
            g.drawString(label(v, step), 3, py - 2);
        }
        // circles of the rings around the wells (section across the wells)
        if (showRings && view == 0) {
            g.setColor(new Color(215, 190, 150));
            for (double xw : model.par.positions) {
                for (double r : model.radii) {
                    double px = w / 2.0 + (xw - cu) * s;
                    double py = h / 2.0 - (model.par.z - cv) * s;
                    double pr = r * s;
                    if (pr > 1.5 && px + pr > 0 && px - pr < w && py + pr > 0 && py - pr < h) {
                        g.draw(new Ellipse2D.Double(px - pr, py - pr, 2 * pr, 2 * pr));
                    }
                }
            }
        }
        nShown = 0;
        if (showGrid) {
            draw(g, model.grid, s, w, h, uMin, uMax, vMin, vMax, 0, 4.0);
        }
        if (showAdded) {
            draw(g, model.added, s, w, h, uMin, uMax, vMin, vMax, 1, 4.5);
        }
        draw(g, model.pipes, s, w, h, uMin, uMax, vMin, vMax, 2, 5.0);
        draw(g, model.wells, s, w, h, uMin, uMax, vMin, vMax, 3, 8.0);
        // text
        g.setColor(new Color(255, 255, 255, 210));
        String t1 = VIEWS[view] + ": " + nShown + " points";
        String t2 = String.format(Locale.ROOT, "slice %s = %.4g +/- %.3g m   (wheel: zoom, drag: move)", sliceName(), slabCentre, slabTol);
        int tw = Math.max(fm.stringWidth(t1), fm.stringWidth(t2)) + 10;
        g.fillRect(4, 4, tw, 34);
        g.setColor(Color.BLACK);
        g.drawString(t1, 8, 17);
        g.drawString(t2, 8, 32);
        // legend
        String[] names = {"well", "pipe", "added", "grid"};
        Color[] cols = {Color.RED, new Color(240, 140, 0), ROCK[3], new Color(120, 120, 120)};
        int lx = w - 70;
        g.setColor(new Color(255, 255, 255, 210));
        g.fillRect(lx - 6, 4, 70, 4 + 15 * names.length);
        for (int i = 0; i < names.length; i++) {
            g.setColor(cols[i]);
            g.fill(new Ellipse2D.Double(lx, 11 + 15 * i, 7, 7));
            g.setColor(Color.BLACK);
            g.drawString(names[i], lx + 12, 18 + 15 * i);
        }
        g.dispose();
    }

    private String sliceName() {
        boolean x = model.par.alongX;
        return view == 0 ? (x ? "x" : "y") : view == 1 ? "z" : (x ? "y" : "x");
    }

    private static String label(double v, double step) {
        int dec = Math.max(0, (int) Math.ceil(-Math.log10(step) - 1e-9));
        if (Math.abs(v) < step * 1e-6) {
            return "0";
        }
        return String.format(Locale.ROOT, "%." + Math.min(dec, 6) + "f", v);
    }

    /** kind: 0 grid, 1 added (coloured by rock type), 2 pipe, 3 well */
    private void draw(Graphics2D g, List<double[]> pts, double s, int w, int h, double uMin, double uMax, double vMin, double vMax, int kind, double size) {
        double d = Math.max(2.5, Math.min(size, size * Math.sqrt(s) * 0.6));
        for (double[] p : pts) {
            double[] q = project(p);
            if (Math.abs(q[2] - slabCentre) > slabTol || q[0] < uMin || q[0] > uMax || q[1] < vMin || q[1] > vMax) {
                continue;
            }
            double px = w / 2.0 + (q[0] - cu) * s;
            double py = h / 2.0 - (q[1] - cv) * s;
            switch (kind) {
                case 0:
                    g.setColor(new Color(120, 120, 120));
                    break;
                case 1:
                    int rk = (int) Math.round(p[3]);
                    g.setColor(ROCK[((rk % ROCK.length) + ROCK.length) % ROCK.length]);
                    break;
                case 2:
                    g.setColor(new Color(240, 140, 0));
                    break;
                default:
                    g.setColor(Color.RED);
                    break;
            }
            g.fill(new Ellipse2D.Double(px - d / 2, py - d / 2, d, d));
            nShown++;
        }
    }
}
