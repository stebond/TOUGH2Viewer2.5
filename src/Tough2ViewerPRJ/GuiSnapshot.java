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
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JColorChooser;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.Timer;

/**
 * Developer tool for the user manual: when it is enabled, a snapshot of every form (JFrame or JDialog) is saved
 * silently as a PNG file in the folder "figures" of the project every time the form is opened.
 * The file name is made of the class of the form and its title, so the same form always overwrites its own file
 * and the folder contains the latest image of every form.
 */
public final class GuiSnapshot {

    /** Folder of the images, relative to the working directory (the NetBeans project folder). */
    public static final String FOLDER = "figures";
    /** Time between the opening of the form and the snapshot (ms): the form must be drawn and filled with data. */
    private static final int DELAY_MS = 1500;

    private static boolean enabled = false;
    private static AWTEventListener listener = null;

    private GuiSnapshot() {
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /** Folder where the snapshots are saved. */
    public static File folder() {
        return new File(System.getProperty("user.dir"), FOLDER);
    }

    public static synchronized void setEnabled(boolean on) {
        if (on == enabled) {
            return;
        }
        enabled = on;
        if (on) {
            listener = new AWTEventListener() {
                public void eventDispatched(AWTEvent e) {
                    if (e.getID() == WindowEvent.WINDOW_OPENED && e.getSource() instanceof Window) {
                        schedule((Window) e.getSource());
                    }
                }
            };
            Toolkit.getDefaultToolkit().addAWTEventListener(listener, AWTEvent.WINDOW_EVENT_MASK);
        } else if (listener != null) {
            Toolkit.getDefaultToolkit().removeAWTEventListener(listener);
            listener = null;
        }
    }

    private static boolean isForm(Window w) {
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

    private static void schedule(final Window w) {
        if (!enabled || !isForm(w)) {
            return;
        }
        Timer t = new Timer(DELAY_MS, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (enabled && w.isShowing()) {
                    save(w);
                }
            }
        });
        t.setRepeats(false);
        t.start();
    }

    /** Name of the file: class of the form and title of the window, only with safe characters. */
    static String fileName(Window w) {
        String cls = w.getClass().getSimpleName();
        if (cls.isEmpty()) {
            String n = w.getClass().getName();
            cls = n.substring(n.lastIndexOf('.') + 1);
        }
        String title = w instanceof Frame ? ((Frame) w).getTitle() : w instanceof Dialog ? ((Dialog) w).getTitle() : "";
        title = title == null ? "" : title.replaceAll("[^\\p{L}\\p{N} ._-]", " ").replaceAll("\\s+", " ").trim();
        if (title.length() > 50) {
            title = title.substring(0, 50).trim();
        }
        String name = title.isEmpty() || title.equals(cls) ? cls : cls + " - " + title;
        return name + ".png";
    }

    private static void save(Window w) {
        try {
            Rectangle r = w.getBounds();
            if (r.width < 10 || r.height < 10) {
                return;
            }
            BufferedImage img = null;
            try {
                //the screen shows also the 3D canvases and the borders of the window
                img = new Robot().createScreenCapture(r);
            } catch (Exception | Error e) {
                img = null;
            }
            if (img == null) {
                img = new BufferedImage(r.width, r.height, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = img.createGraphics();
                g.setColor(Color.WHITE);
                g.fillRect(0, 0, r.width, r.height);
                w.paintAll(g);
                g.dispose();
            }
            File dir = folder();
            if (!dir.isDirectory() && !dir.mkdirs()) {
                return;
            }
            ImageIO.write(img, "png", new File(dir, fileName(w)));
        } catch (Exception | Error e) {
            //silent: a failed snapshot must never disturb the user
            System.err.println("GuiSnapshot: " + e);
        }
    }
}
