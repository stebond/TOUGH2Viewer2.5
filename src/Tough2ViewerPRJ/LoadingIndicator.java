package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Small floating window with an indeterminate progress bar, shown while a 3D window is being built.
 * The 3D window needs time to build the scene and, once visible, to start the graphics (Java 3D with JOGL):
 * the indicator stays until the first image of the scene has been drawn (see {@link FirstFrameCanvas3D}),
 * or until the user hides it, or after a safety time.
 */
public final class LoadingIndicator {

    private static final int SAFETY_SECONDS = 180;
    private static LoadingIndicator current;

    private final JDialog dialog;
    private final JLabel timeLabel = new JLabel(" ");
    private final Timer clock;
    private final long start = System.currentTimeMillis();

    private LoadingIndicator(Component owner, String message) {
        Window w = owner == null ? null : SwingUtilities.getWindowAncestor(owner);
        if (w == null && owner instanceof Window) {
            w = (Window) owner;
        }
        dialog = new JDialog(w);
        dialog.setTitle("Please wait");
        dialog.setModal(false);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setAlwaysOnTop(true);
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(14, 16, 12, 16));
        JLabel text = new JLabel("<html><body style='width:300px'><b>" + message + "</b><br>"
                + "The window opens when the graphics are ready; with many blocks this can take some time.</body></html>");
        p.add(text, BorderLayout.NORTH);
        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        p.add(bar, BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.add(timeLabel, BorderLayout.WEST);
        JButton hide = new JButton("Hide");
        hide.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                done();
            }
        });
        south.add(hide, BorderLayout.EAST);
        p.add(south, BorderLayout.SOUTH);
        dialog.setContentPane(p);
        dialog.pack();
        dialog.setMinimumSize(new Dimension(360, dialog.getHeight()));
        dialog.setLocationRelativeTo(w);
        clock = new Timer(500, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                long s = (System.currentTimeMillis() - start) / 1000;
                timeLabel.setText(s + " s");
                if (s > SAFETY_SECONDS) {
                    done();
                }
            }
        });
    }

    /** Shows the indicator (replacing any other one); call it on the event thread. */
    public static synchronized LoadingIndicator show(Component owner, String message) {
        if (current != null) {
            current.done();
        }
        LoadingIndicator li = new LoadingIndicator(owner, message);
        current = li;
        li.clock.start();
        li.dialog.setVisible(true);
        return li;
    }

    /** Closes the indicator; it can be called from any thread, more than once. */
    public void done() {
        synchronized (LoadingIndicator.class) {
            if (current == this) {
                current = null;
            }
        }
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                clock.stop();
                dialog.dispose();
            }
        });
    }

    /** Closes the indicator that is being shown, if any (called when a 3D canvas has drawn its first image). */
    public static void closeCurrent() {
        LoadingIndicator li;
        synchronized (LoadingIndicator.class) {
            li = current;
        }
        if (li != null) {
            li.done();
        }
    }

    /**
     * Shows the indicator, lets the event thread paint it, then runs the task. If the task throws, the indicator is closed
     * and the exception is not caught here.
     */
    public static void runWithIndicator(Component owner, String message, final Runnable task) {
        final LoadingIndicator li = show(owner, message);
        Timer t = new Timer(60, new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                try {
                    task.run();
                } catch (RuntimeException ex) {
                    li.done();
                    throw ex;
                } catch (Error er) {
                    li.done();
                    throw er;
                }
            }
        });
        t.setRepeats(false);
        t.start();
    }
}
