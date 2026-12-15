package Tough2ViewerPRJ;

import java.awt.GraphicsEnvironment;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

/**
 * Central place where unexpected errors are logged and shown to the user.
 * <p>
 * It is installed as the default handler for uncaught exceptions (so that, for
 * example, a number that cannot be parsed in a button handler is reported instead
 * of being silently lost) and it is called explicitly from the places that used to
 * ignore an exception.
 * <p>
 * To avoid a storm of dialogs (for instance when the same error occurs for every
 * line of a file), only one dialog is shown at a time and the same message is not
 * shown again within a few seconds; every error is written to the log anyway.
 */
public final class ErrorReporter {

    private static final long SAME_MESSAGE_SECONDS = 5;
    private static final AtomicBoolean DIALOG_OPEN = new AtomicBoolean(false);
    private static volatile String lastMessage = "";
    private static volatile long lastTime = 0;

    private ErrorReporter() {
    }

    /** Makes every uncaught exception (in any thread, including the event thread) visible. */
    public static void install() {
        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            @Override
            public void uncaughtException(Thread t, Throwable e) {
                report(e);
            }
        });
    }

    public static void report(Throwable error) {
        report(error, null);
    }

    /**
     * Logs the error and shows a message to the user.
     *
     * @param error the problem (null is ignored)
     * @param context optional text saying what the program was doing
     */
    public static void report(Throwable error, String context) {
        if (error == null) {
            return;
        }
        Throwable root = unwrap(error);
        if (root instanceof InterruptedException) {
            return;
        }
        if (isSwingPaintGlitch(root)) {
            //a component changed while Swing was painting it (for example "No such child: 0"): the next repaint is correct, there is nothing for the user to do
            try {
                Tough2Viewer.toLogFile("Swing painting glitch ignored: " + root);
            } catch (Throwable ignored) {
                root.printStackTrace();
            }
            return;
        }
        final String message = describe(root, context);
        try {
            Tough2Viewer.toLogFile(message + "\n" + stackTrace(root));
        } catch (Throwable ignored) {
            root.printStackTrace();
        }
        if (GraphicsEnvironment.isHeadless()) {
            return;
        }
        long now = System.currentTimeMillis();
        if (message.equals(lastMessage) && now - lastTime < SAME_MESSAGE_SECONDS * 1000) {
            return;
        }
        if (!DIALOG_OPEN.compareAndSet(false, true)) {
            return;
        }
        lastMessage = message;
        lastTime = now;
        final int type = JOptionPane.ERROR_MESSAGE;
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                try {
                    JOptionPane.showMessageDialog(null, message, "TOUGH2Viewer - Error", type);
                } finally {
                    lastTime = System.currentTimeMillis();
                    DIALOG_OPEN.set(false);
                }
            }
        });
    }

    /** True for an exception thrown only inside the Swing painting code (no class of the program in the stack). */
    static boolean isSwingPaintGlitch(Throwable e) {
        if (!(e instanceof RuntimeException)) {
            return false;
        }
        boolean painting = false;
        for (StackTraceElement el : e.getStackTrace()) {
            String c = el.getClassName();
            if (c.startsWith("Tough2ViewerPRJ")) {
                return false;
            }
            if (c.equals("javax.swing.RepaintManager") || (c.equals("javax.swing.JComponent") && el.getMethodName().startsWith("paint"))) {
                painting = true;
            }
        }
        return painting;
    }

    private static Throwable unwrap(Throwable e) {
        Throwable t = e;
        while ((t instanceof ExecutionException || t instanceof java.lang.reflect.InvocationTargetException)
                && t.getCause() != null) {
            t = t.getCause();
        }
        return t;
    }

    static String describe(Throwable e, String context) {
        StringBuilder sb = new StringBuilder();
        if (context != null && !context.isEmpty()) {
            sb.append(context).append("\n\n");
        }
        String msg = e.getMessage();
        if (e instanceof NumberFormatException) {
            sb.append("A value that is not a valid number was found");
            if (msg != null && !msg.isEmpty()) {
                sb.append(" (").append(msg).append(")");
            }
            sb.append(".\nPlease check the values entered in the window (use the dot as decimal separator, for example 1.5), or the format of the file being read.");
        } else if (e instanceof OutOfMemoryError) {
            sb.append("Not enough memory to complete the operation.\nTry a smaller model or increase the Java memory limit.");
        } else if (e instanceof java.io.FileNotFoundException) {
            sb.append("File not found or not accessible: ").append(msg == null ? "" : msg);
        } else if (e instanceof java.io.IOException) {
            sb.append("File error: ").append(msg == null ? e.getClass().getSimpleName() : msg);
        } else if (e instanceof ArrayIndexOutOfBoundsException || e instanceof StringIndexOutOfBoundsException) {
            sb.append("The data does not have the expected format or size (").append(msg == null ? e.getClass().getSimpleName() : msg).append(").");
        } else if (e instanceof NullPointerException) {
            sb.append("Some required data is missing (null value).");
        } else {
            sb.append("Unexpected error: ").append(e.getClass().getSimpleName());
            if (msg != null && !msg.isEmpty()) {
                sb.append(": ").append(msg);
            }
        }
        String where = location(e);
        if (where != null) {
            sb.append("\n\nWhere: ").append(where);
        }
        sb.append("\n(The details have been written to the log file.)");
        return sb.toString();
    }

    private static String location(Throwable e) {
        for (StackTraceElement el : e.getStackTrace()) {
            String c = el.getClassName();
            if (c.startsWith("Tough2ViewerPRJ.") && !c.equals(ErrorReporter.class.getName())) {
                return c.substring("Tough2ViewerPRJ.".length()) + "." + el.getMethodName() + " (line " + el.getLineNumber() + ")";
            }
        }
        return null;
    }

    private static String stackTrace(Throwable e) {
        StringWriter sw = new StringWriter();
        e.printStackTrace(new PrintWriter(sw));
        return sw.toString();
    }
}
