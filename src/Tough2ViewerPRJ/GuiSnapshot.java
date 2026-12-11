package Tough2ViewerPRJ;

import java.awt.AWTEvent;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dialog;
import java.awt.Frame;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.Window;
import java.awt.event.AWTEventListener;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.File;
import java.lang.ref.WeakReference;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import javax.imageio.ImageIO;
import javax.swing.AbstractButton;
import javax.swing.JColorChooser;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Developer tool for the user manual: it saves silently a snapshot of the forms (JFrame or JDialog) as PNG files in the
 * folder "figures" of the project. Three independent modes:
 * <ul>
 * <li>opening: a snapshot when the form is opened (one file per form, overwritten at every opening);</li>
 * <li>closing: a snapshot when the form is closed (it overwrites the file of the opening);</li>
 * <li>changes: a numbered snapshot every time the form changes (selection of a combo box, a check box, a tab, a button,
 * a new plot...). The file name has the form, the sequence number and what was touched, e.g.
 * "MonitoringLINEQFile - 003 - combo Pressure.png". A snapshot is saved only if the picture is really different from the last one.</li>
 * </ul>
 */
public final class GuiSnapshot {

    /** Folder of the images, relative to the working directory (the NetBeans project folder). */
    public static final String FOLDER = "figures";
    /** Time between the opening of the form and the snapshot (ms): the form must be drawn and filled with data. */
    private static final int DELAY_MS = 1500;
    /** Mode "changes": time after the last action of the user, and second look for the slow updates (plots) (ms). */
    private static final int SETTLE_MS = 1000;
    private static final int SLOW_MS = 2500;
    /** Mode "changes": number of pixels that must differ to consider a picture new (a blinking cursor is much smaller). */
    private static final int MIN_DIFF = 300;
    private static final int MIN_DIFF_ACTION = 40;

    private static boolean enabled = false;
    private static boolean onClose = false;
    private static boolean onChange = false;
    private static boolean onDoubleClick = false;
    private static AWTEventListener listener = null;
    /** Windows that already have the closing listener, and windows whose snapshot of the closing has been saved. */
    private static final Set<Window> watched = Collections.newSetFromMap(new WeakHashMap<Window, Boolean>());
    private static final Set<Window> closedSaved = Collections.newSetFromMap(new WeakHashMap<Window, Boolean>());
    private static final Map<Window, Watch> changes = new WeakHashMap<Window, Watch>();
    private static final Map<String, Integer> counters = new HashMap<String, Integer>();

    private GuiSnapshot() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static boolean isOnClose() {
        return onClose;
    }

    public static boolean isOnChange() {
        return onChange;
    }

    public static boolean isOnDoubleClick() {
        return onDoubleClick;
    }

    /** Snapshot of the form every time the user double clicks on it (numbered files). */
    public static synchronized void setOnDoubleClick(boolean on) {
        onDoubleClick = on;
        update();
    }

    /** Folder where the snapshots are saved. */
    public static File folder() {
        return new File(System.getProperty("user.dir"), FOLDER);
    }

    /** Snapshot when the form is opened. */
    public static synchronized void setEnabled(boolean on) {
        enabled = on;
        update();
    }

    /** Snapshot when the form is closed (the file of the opening is overwritten: it shows the final state of the form). */
    public static synchronized void setOnClose(boolean on) {
        onClose = on;
        update();
    }

    /** Numbered snapshots every time the form changes. */
    public static synchronized void setOnChange(boolean on) {
        onChange = on;
        if (!on) {
            for (Watch w : changes.values()) {
                w.timer.stop();
            }
            changes.clear();
        }
        update();
    }

    private static void update() {
        boolean need = enabled || onClose || onChange || onDoubleClick;
        if (need && listener == null) {
            listener = new AWTEventListener() {
                public void eventDispatched(AWTEvent e) {
                    handle(e);
                }
            };
            Toolkit.getDefaultToolkit().addAWTEventListener(listener, AWTEvent.WINDOW_EVENT_MASK | AWTEvent.ACTION_EVENT_MASK
                    | AWTEvent.ITEM_EVENT_MASK | AWTEvent.MOUSE_EVENT_MASK | AWTEvent.KEY_EVENT_MASK);
        } else if (!need && listener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(listener);
            listener = null;
        }
    }

    private static void handle(AWTEvent e) {
        try {
            int id = e.getID();
            if (id == WindowEvent.WINDOW_OPENED && e.getSource() instanceof Window) {
                Window w = (Window) e.getSource();
                if (isForm(w)) {
                    closedSaved.remove(w);
                    if (enabled) {
                        schedule(w);
                    }
                    if (onClose) {
                        watch(w);
                    }
                    if (onChange) {
                        touch(w, w, true, "open");
                    }
                }
                return;
            }
            if (onDoubleClick && id == MouseEvent.MOUSE_CLICKED && e instanceof MouseEvent && ((MouseEvent) e).getClickCount() == 2
                    && e.getSource() instanceof Component) {
                Window dw = formOf((Component) e.getSource());
                if (dw != null && dw.isShowing()) {
                    scheduleDoubleClick(dw);
                }
            }
            if (!onChange || !(e.getSource() instanceof Component)) {
                return;
            }
            boolean action = id == ActionEvent.ACTION_PERFORMED || id == ItemEvent.ITEM_STATE_CHANGED;
            if (action || id == MouseEvent.MOUSE_RELEASED || id == KeyEvent.KEY_RELEASED) {
                Component c = (Component) e.getSource();
                Window w = formOf(c);
                if (w != null && w.isShowing()) {
                    touch(w, c, action, null);
                }
            }
        } catch (RuntimeException ex) {
            //silent: the snapshots must never disturb the user
        }
    }

    // ------------------------------------------------------------------ forms
    static boolean isForm(Window w) {
        if (!(w instanceof JFrame) && !(w instanceof JDialog)) {
            return false;
        }
        if (w instanceof JDialog) {
            //standard dialogs (messages, file and colour choosers) are not forms of the program
            return !contains(((JDialog) w).getContentPane(), JOptionPane.class, JFileChooser.class, JColorChooser.class);
        }
        return true;
    }

    private static boolean contains(Container c, Class... types) {
        for (Component k : c.getComponents()) {
            for (Class t : types) {
                if (t.isInstance(k)) {
                    return true;
                }
            }
            if (k instanceof Container && contains((Container) k, types)) {
                return true;
            }
        }
        return false;
    }

    /** Form that contains the component (pop-ups of the combo boxes belong to the form of their owner), or null. */
    private static Window formOf(Component c) {
        Window w = c instanceof Window ? (Window) c : SwingUtilities.getWindowAncestor(c);
        while (w != null && !(w instanceof JFrame) && !(w instanceof JDialog)) {
            w = w.getOwner();
        }
        return w != null && isForm(w) ? w : null;
    }

    // ------------------------------------------------------------------ opening and closing
    private static void schedule(final Window w) {
        Timer t = new Timer(DELAY_MS, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (enabled && w.isShowing()) {
                    write(capture(w, true), fileName(w) + ".png");
                }
            }
        });
        t.setRepeats(false);
        t.start();
    }

    /** Snapshot after a double click (a short pause lets the form react to the click first). */
    private static void scheduleDoubleClick(final Window w) {
        Timer t = new Timer(400, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (onDoubleClick && w.isShowing()) {
                    String base = fileName(w);
                    int n;
                    synchronized (counters) {
                        Integer k = counters.get(base + "|dbl");
                        n = k == null ? 1 : k + 1;
                        counters.put(base + "|dbl", n);
                    }
                    write(capture(w, true), base + String.format(" - %03d - double click.png", n));
                }
            }
        });
        t.setRepeats(false);
        t.start();
    }

    /** Name of the folder of the model that is loaded (to tell apart the snapshots of different models), or "". */
    private static String modelTag() {
        try {
            if (Tough2Viewer.dataobj == null) {
                return "";
            }
            String p = Tough2Viewer.dataobj.get_WorkingPath();
            if (p == null || p.trim().isEmpty()) {
                return "";
            }
            String n = new File(p.trim()).getName();
            return clean(n, 40);
        } catch (RuntimeException ex) {
            return "";
        }
    }

    /** Adds to the form the listener that saves the snapshot when it is closed. */
    private static void watch(final Window w) {
        if (!watched.add(w)) {
            return;
        }
        w.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                //the user closes the form with the button of the window: it is still on the screen
                if (onClose && w.isShowing() && closedSaved.add(w)) {
                    write(capture(w, true), fileName(w) + ".png");
                }
            }

            @Override
            public void windowClosed(WindowEvent e) {
                //the program closed the form (dispose): it is not on the screen any more, the components are drawn
                if (onClose && closedSaved.add(w)) {
                    write(capture(w, false), fileName(w) + ".png");
                }
            }
        });
    }

    // ------------------------------------------------------------------ changes
    private static final class Watch {

        Timer timer;
        WeakReference<Component> source;
        boolean force;
        int phase;
        int[] last;
        int width, height;
        String label;
    }

    /** The user did something in the form: look at it again when it is quiet, and once more later (slow plots). */
    private static void touch(final Window w, Component src, boolean force, String label) {
        Watch s = changes.get(w);
        if (s == null) {
            final Watch n = new Watch();
            final Window win = w;
            Timer t = new Timer(SETTLE_MS, new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    look(win, n);
                }
            });
            t.setRepeats(false);
            n.timer = t;
            changes.put(w, n);
            s = n;
        }
        s.source = new WeakReference<Component>(src);
        s.force |= force;
        s.label = label != null ? label : s.label;
        s.phase = 0;
        s.timer.setInitialDelay(SETTLE_MS);
        s.timer.restart();
    }

    private static void look(Window w, Watch s) {
        if (!onChange || !w.isShowing()) {
            return;
        }
        BufferedImage img = capture(w, true);
        if (img != null) {
            int[] px = pixels(img);
            int diff = s.last == null || s.width != img.getWidth() || s.height != img.getHeight() ? Integer.MAX_VALUE : difference(px, s.last);
            if (diff >= (s.force ? MIN_DIFF_ACTION : MIN_DIFF)) {
                s.last = px;
                s.width = img.getWidth();
                s.height = img.getHeight();
                String base = fileName(w);
                int n;
                synchronized (counters) {
                    Integer k = counters.get(base);
                    n = k == null ? 1 : k + 1;
                    counters.put(base, n);
                }
                String what = s.label != null && s.phase == 0 && s.label.equals("open") ? "open" : describe(s.source == null ? null : s.source.get());
                write(img, base + String.format(" - %03d - %s.png", n, what));
                s.label = null;
            }
        }
        s.force = false;
        if (s.phase == 0) {
            s.phase = 1;
            s.timer.setInitialDelay(SLOW_MS);
            s.timer.restart();
        }
    }

    private static int[] pixels(BufferedImage img) {
        if (img.getType() == BufferedImage.TYPE_INT_RGB || img.getType() == BufferedImage.TYPE_INT_ARGB) {
            return ((DataBufferInt) img.getRaster().getDataBuffer()).getData().clone();
        }
        return img.getRGB(0, 0, img.getWidth(), img.getHeight(), null, 0, img.getWidth());
    }

    private static int difference(int[] a, int[] b) {
        if (a.length != b.length) {
            return Integer.MAX_VALUE;
        }
        int d = 0;
        for (int i = 0; i < a.length; i++) {
            if ((a[i] & 0xFFFFFF) != (b[i] & 0xFFFFFF)) {
                d++;
            }
        }
        return d;
    }

    /** What the user touched, for the name of the file. */
    private static String describe(Component c) {
        String s = "update";
        try {
            if (c instanceof JComboBox) {
                Object o = ((JComboBox) c).getSelectedItem();
                s = "combo " + (o == null ? "" : o.toString());
            } else if (c instanceof JTabbedPane) {
                JTabbedPane t = (JTabbedPane) c;
                s = "tab " + (t.getSelectedIndex() >= 0 ? t.getTitleAt(t.getSelectedIndex()) : "");
            } else if (c instanceof AbstractButton) {
                String t = ((AbstractButton) c).getText();
                s = (c instanceof javax.swing.JCheckBox ? "check " : c instanceof javax.swing.JRadioButton ? "radio " : "button ") + (t == null ? "" : t);
            } else if (c != null && c.getName() != null && !c.getName().isEmpty()) {
                s = "update " + c.getName();
            }
        } catch (RuntimeException e) {
            s = "update";
        }
        return clean(s, 40);
    }

    // ------------------------------------------------------------------ files
    private static String clean(String t, int max) {
        t = t == null ? "" : t.replaceAll("<[^>]*>", "").replaceAll("[^\\p{L}\\p{N} ._-]", " ").replaceAll("\\s+", " ").trim();
        if (t.length() > max) {
            t = t.substring(0, max).trim();
        }
        return t;
    }

    /** Name of the file, without extension: class of the form and title of the window, only with safe characters. */
    static String fileName(Window w) {
        String cls = w.getClass().getSimpleName();
        if (cls.isEmpty()) {
            String n = w.getClass().getName();
            cls = n.substring(n.lastIndexOf('.') + 1);
        }
        String title = w instanceof Frame ? ((Frame) w).getTitle() : w instanceof Dialog ? ((Dialog) w).getTitle() : "";
        title = clean(title, 50);
        String name = title.isEmpty() || title.equals(cls) ? cls : cls + " - " + title;
        String model = modelTag();
        return model.isEmpty() ? name : name + " - " + model;//the name of the folder of the model: snapshots of different models are not overwritten
    }

    private static BufferedImage capture(Window w, boolean fromScreen) {
        try {
            Rectangle r = w.getBounds();
            if (r.width < 10 || r.height < 10) {
                return null;
            }
            BufferedImage img = null;
            if (fromScreen) {
                try {
                    //the screen shows also the 3D canvases and the borders of the window
                    img = new Robot().createScreenCapture(r);
                } catch (Exception | Error e) {
                    img = null;
                }
            }
            if (img == null) {
                img = new BufferedImage(r.width, r.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = img.createGraphics();
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, r.width, r.height);
                w.paintAll(g);
                g.dispose();
            }
            return img;
        } catch (Exception | Error e) {
            System.err.println("GuiSnapshot: " + e);
            return null;
        }
    }

    private static void write(BufferedImage img, String name) {
        if (img == null) {
            return;
        }
        try {
            File dir = folder();
            if (!dir.isDirectory() && !dir.mkdirs()) {
                return;
            }
            ImageIO.write(img, "png", new File(dir, name));
        } catch (Exception | Error e) {
            //silent: a failed snapshot must never disturb the user
            System.err.println("GuiSnapshot: " + e);
        }
    }
}
