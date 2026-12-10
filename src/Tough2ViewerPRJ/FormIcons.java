package Tough2ViewerPRJ;

import java.awt.AWTEvent;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.HierarchyEvent;
import java.awt.event.WindowEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JDialog;
import javax.swing.JFrame;

/**
 * Icons of the windows (the icon at the left of the title bar and in the task bar).
 * Every form has its own icon: a white symbol that tells what the form does, on a coloured rounded square;
 * the main window has the icon of TOUGH2Viewer. The icons are drawn by the program (Java 2D), so there are no image files to maintain.
 * {@link #install()} (called once at the start of the program) sets the icon of every window when it is shown.
 */
public final class FormIcons {

    private FormIcons() {
    }

    private static final int[] SIZES = {16, 24, 32, 48, 64, 128};
    private static final String MAIN_ICON = "/Tough2ViewerPRJ/resources/Tough2Viewer_icon.png";

    /** Class of the form -> symbol and colour. */
    private static final Map<String, String[]> TABLE = new LinkedHashMap<String, String[]>();

    private static void t(String symbol, String colour, String... classes) {
        for (String c : classes) {
            TABLE.put(c, new String[]{symbol, colour});
        }
    }

    static {
        //colours: blue 2F6DB5, navy 27408B, teal 138D90, green 2E8B57, olive 7A8B1F, orange E07B00, brown 8D6E3F, red C0392B, pink C2477F, purple 7B52AB, grey 5C6670, cyan 1E88C8
        t("gear", "5C6670", "OptionFrame1");
        t("info", "2F6DB5", "AboutBoxFrame");
        t("certificate", "8D6E3F", "LicenseFrame");
        t("cube", "2F6DB5", "BlockModel3D_BETA");
        t("cube", "138D90", "BlockModel3D_BETA_TESTING");
        t("cubeselect", "27408B", "AdvancedBlockSelection3D");
        t("voronoicube", "7B52AB", "VoronoiBlockModel3D");
        t("voronoicube", "C2477F", "VoroPlusPlus3D");
        t("arrow3d", "E07B00", "FluxModel3DArrow");
        t("flowarrows", "1E88C8", "FlowVector2D");
        t("blob", "138D90", "IsoSurfaceControlFrame");
        t("blob", "7B52AB", "IsoSurfaceProperties");
        t("sliders", "27408B", "SurfaceControl");
        t("sliders", "2E8B57", "SurfaceControlBM3DB");
        t("sliders", "E07B00", "PropertyModifier_Jform");
        t("colorbar", "C2477F", "ScaleFrame");
        t("contour", "2E8B57", "JContourFrm");
        t("chart", "2E8B57", "PlotXYvari");
        t("chart", "1E88C8", "PlotXYvari1");
        t("monitor", "27408B", "MonitoringLINEQFile");
        t("curves", "2F6DB5", "BoastCurvesFrame");
        t("scatter", "E07B00", "XYScatterDirectional");
        t("scatter", "7B52AB", "XYScatterPlotVoronoi");
        t("scatter", "C2477F", "XYScatterPlotVoronoiFlux");
        t("variogram", "7A8B1F", "GeoStatTool");
        t("histogram", "138D90", "GetStatistics");
        t("clock", "8D6E3F", "TimeStepInfo_frm");
        t("document", "E07B00", "EditT4Frame");
        t("table", "E07B00", "CONNE_Editor");
        t("table", "27408B", "GENER_frm");
        t("tiles", "C0392B", "INCON_Generator");
        t("folder", "8D6E3F", "OpenInconFrm");
        t("folder", "2F6DB5", "MeshGen.SelectProjectFolder");
        t("magnifier", "5C6670", "FindBlockDialog");
        t("magnifier", "7B52AB", "FindBlockVoronoi3D");
        t("font", "5C6670", "FontChooser");
        t("font", "2F6DB5", "JFontChooser");
        t("picture", "138D90", "ImageDisplayer");
        t("camera", "5C6670", "AutoSnap");
        t("map", "2E8B57", "JMapFrame");
        t("map", "1E88C8", "ShapeFilePreview");
        t("map", "7A8B1F", "ShapeFilePreview3D");
        t("importmap", "8D6E3F", "ImportShapeFrame");
        t("importmap", "2F6DB5", "LoadShpFiles");
        t("mesh", "2F6DB5", "InputBoxStructured");
        t("mesh", "C0392B", "InputBoxBOAST");
        t("voronoi", "7B52AB", "InputBoxVoronoi");
        t("voronoi", "C2477F", "InputBoxVoroPlusPlus");
        t("voronoi", "138D90", "SetVoi");
        t("layers", "1E88C8", "InputMODFLOW6");
        t("well", "27408B", "InputWellsFrm");
        t("well", "7A8B1F", "MeshGen.ImportWellPath");
        t("mesh", "138D90", "MeshGen.MeshGenerator3D");
        t("mesh", "27408B", "MeshGen.MeshGenerator3D_1");
        t("mesh", "7A8B1F", "MeshGen.NewClass");
        t("mesh", "E07B00", "MeshGen.NewJFrame");
        t("sliders", "8D6E3F", "MeshGen.SetBounds");
        t("wall", "C0392B", "MeshGen.Wall_List_Generator_frame");
        t("mesh", "5C6670", "MeshGen.temp");
        t("stack", "2E8B57", "MultiSimulations");
        t("check", "2E8B57", "NewOkCancelDialog");
        t("ball", "C2477F", "BallaFrm");
        t("flask", "7A8B1F", "TestCube");
        t("flask", "C0392B", "TestFrame");
        t("flask", "7B52AB", "TestToolBars");
    }

    // ------------------------------------------------------------------ installation
    private static boolean installed = false;
    private static final Map<String, List<Image>> CACHE = new HashMap<String, List<Image>>();

    /** Sets the icons of all the windows of the program, now and when they are shown. Call it once, at the start. */
    public static synchronized void install() {
        if (installed) {
            return;
        }
        installed = true;
        Toolkit.getDefaultToolkit().addAWTEventListener(new AWTEventListener() {
            public void eventDispatched(AWTEvent e) {
                try {
                    if (e.getID() == HierarchyEvent.HIERARCHY_CHANGED && e.getSource() instanceof Window) {
                        HierarchyEvent h = (HierarchyEvent) e;
                        if ((h.getChangeFlags() & HierarchyEvent.SHOWING_CHANGED) != 0) {
                            apply((Window) e.getSource());
                        }
                    } else if (e.getID() == WindowEvent.WINDOW_OPENED && e.getSource() instanceof Window) {
                        apply((Window) e.getSource());
                    }
                } catch (RuntimeException ex) {
                    //an icon is never worth an error
                }
            }
        }, AWTEvent.HIERARCHY_EVENT_MASK | AWTEvent.WINDOW_EVENT_MASK);
    }

    /** Sets the icon of the window (only for the forms: the standard dialogs of Swing keep theirs). */
    public static void apply(Window w) {
        if (!(w instanceof JFrame) && !(w instanceof JDialog)) {
            return;
        }
        if (w instanceof JDialog && !GuiSnapshot.isForm(w)) {
            return;
        }
        List<Image> imgs = imagesFor(w);
        if (imgs != null && !imgs.isEmpty()) {
            w.setIconImages(imgs);
        }
    }

    /** Key of the class in the table: the class name without the package "Tough2ViewerPRJ." */
    static String key(Class<?> c) {
        String n = c.getName();
        return n.startsWith("Tough2ViewerPRJ.") ? n.substring("Tough2ViewerPRJ.".length()) : n;
    }

    /** Icons (several sizes) of the window. */
    public static synchronized List<Image> imagesFor(Window w) {
        String k = key(w.getClass());
        String title = w instanceof JFrame ? ((JFrame) w).getTitle() : w instanceof JDialog ? ((JDialog) w).getTitle() : "";
        String ck = k + "|" + (TABLE.containsKey(k) || k.startsWith("TOUGH2ViewerGUI") ? "" : guess(k, title));
        List<Image> l = CACHE.get(ck);
        if (l != null) {
            return l;
        }
        BufferedImage main = null;
        String[] spec = TABLE.get(k);
        if (spec == null) {
            if (k.equals("TOUGH2ViewerGUI") || k.equals("Tough2Viewer")) {
                spec = null;
            } else {
                String g = guess(k, title);
                spec = g.isEmpty() ? null : new String[]{g, "5C6670"};
                if (spec != null && g.equals("chart")) {
                    spec[1] = "2E8B57";
                }
            }
        }
        l = new ArrayList<Image>();
        if (spec == null) {
            main = loadMain();
            if (main == null) {
                return null;
            }
            for (int s : SIZES) {
                l.add(scale(main, s));
            }
        } else {
            for (int s : SIZES) {
                l.add(render(spec[0], Color.decode("#" + spec[1]), s));
            }
        }
        CACHE.put(ck, l);
        return l;
    }

    /** Symbol for the windows that are not in the table (for example the windows of the charts). */
    private static String guess(String cls, String title) {
        String s = (cls + " " + title).toLowerCase();
        if (s.contains("chart") || s.contains("plot") || s.contains("graph")) {
            return "chart";
        }
        if (s.contains("option") || s.contains("setting") || s.contains("preferences")) {
            return "gear";
        }
        return "";
    }

    private static BufferedImage loadMain() {
        try {
            URL u = FormIcons.class.getResource(MAIN_ICON);
            return u == null ? null : ImageIO.read(u);
        } catch (IOException e) {
            return null;
        }
    }

    /** Downscales in steps of a half: the result is smooth, also for the 16x16 icon. */
    private static BufferedImage scale(BufferedImage src, int size) {
        BufferedImage cur = src;
        int w = src.getWidth();
        while (w / 2 >= size) {
            w /= 2;
            cur = step(cur, w);
        }
        return w == size ? cur : step(cur, size);
    }

    private static BufferedImage step(BufferedImage src, int size) {
        BufferedImage o = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = o.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.drawImage(src, 0, 0, size, size, null);
        g.dispose();
        return o;
    }

    // ------------------------------------------------------------------ drawing
    /** All the symbols of the table, without repetitions (for tests and previews). */
    public static List<String> symbols() {
        List<String> l = new ArrayList<String>();
        for (String[] v : TABLE.values()) {
            if (!l.contains(v[0])) {
                l.add(v[0]);
            }
        }
        return l;
    }

    public static Map<String, String[]> table() {
        return TABLE;
    }

    /** Icon of the given symbol and colour, size x size pixels. */
    public static BufferedImage render(String symbol, Color base, int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.scale(size / 64.0, size / 64.0);
        g.setPaint(new GradientPaint(0, 0, base.brighter(), 0, 64, base.darker()));
        g.fill(new RoundRectangle2D.Double(1.5, 1.5, 61, 61, 16, 16));
        g.setColor(new Color(255, 255, 255, 90));
        g.setStroke(new BasicStroke(1.2f));
        g.draw(new RoundRectangle2D.Double(2, 2, 60, 60, 15, 15));
        g.setColor(Color.WHITE);
        g.setStroke(new BasicStroke(size <= 24 ? 5f : 4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        draw(g, symbol, base);
        g.dispose();
        return img;
    }

    private static final Color SOFT = new Color(255, 255, 255, 150);

    private static Path2D poly(double... p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) {
            path.lineTo(p[i], p[i + 1]);
        }
        path.closePath();
        return path;
    }

    private static Path2D line(double... p) {
        Path2D.Double path = new Path2D.Double();
        path.moveTo(p[0], p[1]);
        for (int i = 2; i < p.length; i += 2) {
            path.lineTo(p[i], p[i + 1]);
        }
        return path;
    }

    private static void axes(Graphics2D g) {
        g.draw(new Line2D.Double(14, 12, 14, 50));
        g.draw(new Line2D.Double(14, 50, 52, 50));
    }

    private static void draw(Graphics2D g, String s, Color base) {
        if (s.equals("gear")) {
            for (int i = 0; i < 8; i++) {
                AffineTransform at = g.getTransform();
                g.rotate(Math.PI / 4 * i, 32, 32);
                g.fill(new RoundRectangle2D.Double(27.5, 8, 9, 14, 3, 3));
                g.setTransform(at);
            }
            g.fill(new Ellipse2D.Double(14, 14, 36, 36));
            g.setColor(base.darker());
            g.fill(new Ellipse2D.Double(24, 24, 16, 16));
        } else if (s.equals("info")) {
            g.setStroke(new BasicStroke(4f));
            g.draw(new Ellipse2D.Double(10, 10, 44, 44));
            g.fill(new Ellipse2D.Double(29, 17, 6, 6));
            g.setStroke(new BasicStroke(6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(32, 28, 32, 46));
        } else if (s.equals("certificate")) {
            g.setStroke(new BasicStroke(3.5f));
            g.draw(new RoundRectangle2D.Double(11, 14, 42, 30, 4, 4));
            g.draw(new Line2D.Double(18, 23, 46, 23));
            g.draw(new Line2D.Double(18, 30, 36, 30));
            g.fill(new Ellipse2D.Double(37, 33, 14, 14));
            g.fill(poly(40, 46, 37, 56, 44, 52, 51, 56, 48, 46));
        } else if (s.equals("cube") || s.equals("cubeselect")) {
            cube(g, 32, 32, 20);
            if (s.equals("cubeselect")) {
                g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{4f, 3f}, 0f));
                g.draw(new RoundRectangle2D.Double(6, 6, 52, 52, 4, 4));
            }
        } else if (s.equals("voronoicube")) {
            cube(g, 32, 32, 22);
            g.setColor(base.darker());
            g.setStroke(new BasicStroke(2f));
            g.draw(new Line2D.Double(32, 32, 32, 54));
            g.draw(new Line2D.Double(32, 32, 14, 22));
            g.draw(new Line2D.Double(32, 32, 50, 22));
            g.draw(new Line2D.Double(23, 38, 23, 24));
            g.draw(new Line2D.Double(41, 38, 41, 24));
        } else if (s.equals("arrow3d")) {
            g.fill(poly(8, 26, 36, 26, 36, 14, 58, 32, 36, 50, 36, 38, 8, 38));
        } else if (s.equals("flowarrows")) {
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    double x = 14 + c * 18, y = 14 + r * 18;
                    double a = -0.5 + 0.5 * r - 0.3 * c;
                    arrow(g, x - 6 * Math.cos(a), y - 6 * Math.sin(a), x + 6 * Math.cos(a), y + 6 * Math.sin(a));
                }
            }
        } else if (s.equals("blob")) {
            Path2D.Double p = new Path2D.Double();
            p.moveTo(10, 36);
            p.curveTo(6, 18, 24, 8, 38, 14);
            p.curveTo(56, 14, 60, 34, 50, 46);
            p.curveTo(42, 58, 18, 56, 10, 36);
            g.fill(p);
            g.setColor(base.darker());
            g.setStroke(new BasicStroke(2.5f));
            g.draw(new Ellipse2D.Double(20, 22, 22, 18));
        } else if (s.equals("sliders")) {
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            double[] kx = {22, 42, 30};
            for (int i = 0; i < 3; i++) {
                double y = 16 + i * 16;
                g.setColor(SOFT);
                g.draw(new Line2D.Double(10, y, 54, y));
                g.setColor(Color.WHITE);
                g.fill(new Ellipse2D.Double(kx[i] - 6, y - 6, 12, 12));
            }
        } else if (s.equals("colorbar")) {
            for (int i = 0; i < 6; i++) {
                g.setColor(new Color(255, 255, 255, 70 + i * 37));
                g.fill(new java.awt.geom.Rectangle2D.Double(10 + i * 7.5, 12, 7.5, 40));
            }
            g.setColor(Color.WHITE);
            g.setStroke(new BasicStroke(3f));
            g.draw(new java.awt.geom.Rectangle2D.Double(10, 12, 45, 40));
        } else if (s.equals("contour")) {
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 4; i++) {
                double w = 46 - i * 12, h = 36 - i * 9;
                AffineTransform at = g.getTransform();
                g.rotate(-0.4, 32, 32);
                g.draw(new Ellipse2D.Double(32 - w / 2, 32 - h / 2, w, h));
                g.setTransform(at);
            }
        } else if (s.equals("chart") || s.equals("monitor")) {
            if (s.equals("monitor")) {
                g.setStroke(new BasicStroke(3.5f));
                g.draw(new RoundRectangle2D.Double(7, 10, 50, 36, 5, 5));
                g.draw(new Line2D.Double(24, 54, 40, 54));
                g.draw(new Line2D.Double(32, 46, 32, 54));
                g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.draw(line(14, 36, 24, 26, 32, 32, 42, 18, 50, 22));
            } else {
                axes(g);
                Path2D.Double p = new Path2D.Double();
                p.moveTo(18, 42);
                p.lineTo(28, 30);
                p.lineTo(36, 36);
                p.lineTo(46, 16);
                p.lineTo(52, 22);
                g.draw(p);
            }
        } else if (s.equals("curves")) {
            axes(g);
            Path2D.Double a = new Path2D.Double();
            a.moveTo(16, 46);
            a.curveTo(30, 46, 34, 16, 52, 14);
            g.draw(a);
            g.setColor(SOFT);
            Path2D.Double b = new Path2D.Double();
            b.moveTo(16, 14);
            b.curveTo(32, 16, 36, 46, 52, 46);
            g.draw(b);
        } else if (s.equals("scatter")) {
            axes(g);
            double[][] p = {{22, 40}, {28, 30}, {34, 36}, {40, 24}, {47, 18}, {44, 34}, {24, 24}, {36, 44}};
            for (double[] q : p) {
                g.fill(new Ellipse2D.Double(q[0] - 3.5, q[1] - 3.5, 7, 7));
            }
        } else if (s.equals("variogram")) {
            axes(g);
            Path2D.Double a = new Path2D.Double();
            a.moveTo(15, 46);
            a.curveTo(24, 20, 34, 16, 52, 16);
            g.draw(a);
            g.setColor(SOFT);
            g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10f, new float[]{3f, 3f}, 0f));
            g.draw(new Line2D.Double(15, 16, 52, 16));
        } else if (s.equals("histogram")) {
            double[] h = {16, 28, 38, 24, 12};
            for (int i = 0; i < 5; i++) {
                g.fill(new java.awt.geom.Rectangle2D.Double(10 + i * 9.5, 52 - h[i], 8, h[i]));
            }
        } else if (s.equals("clock")) {
            g.setStroke(new BasicStroke(4f));
            g.draw(new Ellipse2D.Double(10, 10, 44, 44));
            g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(32, 32, 32, 17));
            g.draw(new Line2D.Double(32, 32, 43, 38));
        } else if (s.equals("document")) {
            g.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(poly(12, 8, 40, 8, 50, 18, 50, 56, 12, 56));
            g.draw(new Line2D.Double(19, 24, 38, 24));
            g.draw(new Line2D.Double(19, 33, 42, 33));
            g.draw(new Line2D.Double(19, 42, 30, 42));
            g.fill(poly(54, 28, 60, 34, 38, 56, 31, 57, 32, 50));
        } else if (s.equals("table")) {
            g.setStroke(new BasicStroke(3f));
            g.draw(new RoundRectangle2D.Double(9, 12, 46, 40, 4, 4));
            g.draw(new Line2D.Double(9, 24, 55, 24));
            g.draw(new Line2D.Double(9, 38, 55, 38));
            g.draw(new Line2D.Double(26, 12, 26, 52));
            g.fill(new java.awt.geom.Rectangle2D.Double(9, 12, 46, 12));
        } else if (s.equals("tiles")) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 3; c++) {
                    g.setColor(new Color(255, 255, 255, 80 + (r * 3 + c) * 21));
                    g.fill(new RoundRectangle2D.Double(10 + c * 15, 10 + r * 15, 13, 13, 3, 3));
                }
            }
        } else if (s.equals("folder")) {
            g.fill(poly(8, 20, 8, 52, 56, 52, 56, 24, 30, 24, 26, 16, 12, 16));
            g.setColor(base.darker());
            g.setStroke(new BasicStroke(2f));
            g.draw(new Line2D.Double(8, 28, 56, 28));
        } else if (s.equals("magnifier")) {
            g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Ellipse2D.Double(10, 10, 32, 32));
            g.setStroke(new BasicStroke(7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new Line2D.Double(38, 38, 54, 54));
        } else if (s.equals("font")) {
            g.setFont(new Font(Font.SERIF, Font.BOLD, 40));
            FontMetrics fm = g.getFontMetrics();
            g.drawString("Aa", 32 - fm.stringWidth("Aa") / 2, 46);
        } else if (s.equals("picture")) {
            g.setStroke(new BasicStroke(3.5f));
            g.draw(new RoundRectangle2D.Double(8, 12, 48, 40, 5, 5));
            g.fill(poly(12, 48, 26, 28, 36, 40, 42, 34, 52, 48));
            g.fill(new Ellipse2D.Double(40, 17, 9, 9));
        } else if (s.equals("camera")) {
            g.fill(new RoundRectangle2D.Double(7, 18, 50, 34, 8, 8));
            g.fill(poly(22, 18, 26, 11, 38, 11, 42, 18));
            g.setColor(base.darker());
            g.fill(new Ellipse2D.Double(20, 24, 24, 24));
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(26, 30, 12, 12));
        } else if (s.equals("map") || s.equals("importmap")) {
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(poly(8, 16, 22, 11, 42, 17, 56, 12, 56, 48, 42, 53, 22, 47, 8, 52));
            g.draw(new Line2D.Double(22, 11, 22, 47));
            g.draw(new Line2D.Double(42, 17, 42, 53));
            if (s.equals("importmap")) {
                g.setColor(base.darker());
                g.fill(poly(26, 10, 38, 10, 38, 22, 44, 22, 32, 36, 20, 22, 26, 22));
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(2f));
                g.draw(poly(26, 10, 38, 10, 38, 22, 44, 22, 32, 36, 20, 22, 26, 22));
            }
        } else if (s.equals("mesh")) {
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            for (int i = 0; i < 4; i++) {
                g.draw(new Line2D.Double(10 + i * 14.67, 10, 10 + i * 14.67, 54));
                g.draw(new Line2D.Double(10, 10 + i * 14.67, 54, 10 + i * 14.67));
            }
        } else if (s.equals("voronoi")) {
            g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new RoundRectangle2D.Double(9, 9, 46, 46, 4, 4));
            double[][] l = {{9, 28, 24, 24}, {24, 24, 34, 9}, {24, 24, 30, 38}, {30, 38, 9, 46}, {30, 38, 42, 55}, {30, 38, 46, 32},
                {46, 32, 34, 9}, {46, 32, 55, 26}, {46, 32, 42, 55}};
            for (double[] q : l) {
                g.draw(new Line2D.Double(q[0], q[1], q[2], q[3]));
            }
        } else if (s.equals("layers")) {
            for (int i = 0; i < 3; i++) {
                g.setColor(i == 0 ? Color.WHITE : new Color(255, 255, 255, 190 - i * 50));
                double y = 14 + i * 12;
                g.fill(poly(32, y, 56, y + 10, 32, y + 20, 8, y + 10));
                g.setColor(base.darker());
                g.setStroke(new BasicStroke(1.5f));
                g.draw(poly(32, y, 56, y + 10, 32, y + 20, 8, y + 10));
            }
        } else if (s.equals("well")) {
            g.fill(new java.awt.geom.Rectangle2D.Double(29, 6, 6, 30));
            g.setColor(SOFT);
            g.fill(new java.awt.geom.Rectangle2D.Double(8, 36, 48, 20));
            g.setColor(Color.WHITE);
            g.fill(poly(24, 36, 40, 36, 32, 48));
        } else if (s.equals("wall")) {
            g.setStroke(new BasicStroke(3f));
            for (int r = 0; r < 4; r++) {
                double y = 10 + r * 11;
                g.draw(new Line2D.Double(8, y, 56, y));
                double off = r % 2 == 0 ? 0 : 12;
                for (double x = 8 + 12 + off; x < 56; x += 24) {
                    g.draw(new Line2D.Double(x, y, x, y + 11));
                }
            }
            g.draw(new Line2D.Double(8, 54, 56, 54));
        } else if (s.equals("stack")) {
            for (int i = 2; i >= 0; i--) {
                g.setColor(i == 0 ? Color.WHITE : new Color(255, 255, 255, 140));
                g.fill(new RoundRectangle2D.Double(8 + i * 8, 8 + i * 8, 36, 28, 5, 5));
                g.setColor(base.darker());
                g.fill(new java.awt.geom.Rectangle2D.Double(8 + i * 8, 14 + i * 8, 36, 3));
            }
        } else if (s.equals("check")) {
            g.setStroke(new BasicStroke(8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(line(14, 34, 27, 46, 51, 18));
        } else if (s.equals("ball")) {
            g.fill(new Ellipse2D.Double(10, 10, 44, 44));
            g.setColor(new Color(0, 0, 0, 60));
            g.fill(new java.awt.geom.Area(new Ellipse2D.Double(10, 10, 44, 44)) {
                {
                    subtract(new java.awt.geom.Area(new Ellipse2D.Double(4, 2, 44, 44)));
                }
            });
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(17, 15, 12, 9));
        } else if (s.equals("flask")) {
            g.fill(poly(26, 8, 38, 8, 38, 26, 54, 52, 10, 52, 26, 26));
            g.setColor(base.darker());
            g.fill(new Ellipse2D.Double(24, 40, 7, 7));
            g.fill(new Ellipse2D.Double(34, 44, 5, 5));
        } else {
            g.fill(new Ellipse2D.Double(14, 14, 36, 36));
        }
    }

    private static void arrow(Graphics2D g, double x1, double y1, double x2, double y2) {
        g.draw(new Line2D.Double(x1, y1, x2, y2));
        double a = Math.atan2(y2 - y1, x2 - x1);
        Point2D p = new Point2D.Double(x2, y2);
        for (int k = -1; k <= 1; k += 2) {
            g.draw(new Line2D.Double(p.getX(), p.getY(), p.getX() - 6 * Math.cos(a + k * 0.6), p.getY() - 6 * Math.sin(a + k * 0.6)));
        }
    }

    /** Isometric cube with three shades of white. */
    private static void cube(Graphics2D g, double cx, double cy, double r) {
        double h = r * 0.5;
        g.setColor(new Color(255, 255, 255, 255));
        g.fill(poly(cx, cy - r, cx + r * 0.87, cy - h, cx, cy, cx - r * 0.87, cy - h));
        g.setColor(new Color(255, 255, 255, 190));
        g.fill(poly(cx - r * 0.87, cy - h, cx, cy, cx, cy + r, cx - r * 0.87, cy + h));
        g.setColor(new Color(255, 255, 255, 120));
        g.fill(poly(cx + r * 0.87, cy - h, cx, cy, cx, cy + r, cx + r * 0.87, cy + h));
    }
}
