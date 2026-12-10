package Tough2ViewerPRJ;

import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.Hashtable;
import javax.swing.JLabel;
import javax.swing.JSlider;
import javax.swing.plaf.basic.BasicSliderUI;

/**
 * Sets readable labels and ticks on a time-step slider: a limited number of
 * labels at "round" step values (1, 2, 5, 10, 20, 50, ...), the first and the
 * last value are always labelled.
 */
public final class SliderLabels {

    /** Maximum number of intervals between the first and the last label. */
    private static final int MAX_INTERVALS = 8;

    private SliderLabels() {
    }

    /** Round step (1, 2, 5 x 10^k) giving at most MAX_INTERVALS intervals. */
    static int niceStep(int range) {
        int step = 1;
        int[] mult = {1, 2, 5};
        int k = 0;
        while (range / (double) step > MAX_INTERVALS) {
            k++;
            step = mult[k % 3] * (int) Math.pow(10, k / 3);
        }
        return step;
    }

    /** Applies ticks and labels using the current minimum and maximum of the slider. */
    public static void apply(JSlider slider) {
        int min = slider.getMinimum();
        int max = slider.getMaximum();
        int range = Math.max(max - min, 0);
        int step = niceStep(range);
        Hashtable<Integer, JLabel> table = new Hashtable<Integer, JLabel>();
        int last = min;
        for (int i = min; i <= max; i += step) {
            table.put(i, new JLabel(String.valueOf(i)));
            last = i;
        }
        if (last != max) {
            // keep the last value; drop the previous label if it would overlap
            if (max - last < step / 2.0 + 0.5 && last != min) {
                table.remove(last);
            }
            table.put(max, new JLabel(String.valueOf(max)));
        }
        slider.setMajorTickSpacing(step);
        slider.setMinorTickSpacing(1); // every time step must stay selectable (snap to ticks)
        slider.setPaintTicks(true);
        slider.setLabelTable(table);
        slider.setPaintLabels(true);
    }

    /** Text shown in the tooltip for a time step: step number, simulated time and its unit. */
    public static String timeText(int step) {
        try {
            if (step >= 0 && step < Tough2Viewer.dataobj.get_TimeSteps()) {
                return "Step " + step + ": time = " + Tough2Viewer.dataobj.get_Times(step)
                        + " " + String.valueOf(Tough2Viewer.dataobj.time_UM).trim();
            }
        } catch (RuntimeException ex) {
            // data not available: fall through
        }
        return "Step " + step;
    }

    /**
     * Same as {@link #apply(JSlider)} and, in addition, the tooltip always tells which
     * simulated time belongs to the slider position (under the mouse while hovering,
     * the current position otherwise).
     */
    public static void applyTime(final JSlider slider) {
        apply(slider);
        slider.setToolTipText(timeText(slider.getValue()));
        slider.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent e) {
                slider.setToolTipText(timeText(slider.getValue()));
            }
        });
        slider.addMouseMotionListener(new MouseAdapter() {
            public void mouseMoved(MouseEvent e) {
                int v = slider.getValue();
                try {
                    if (slider.getUI() instanceof BasicSliderUI) {
                        BasicSliderUI ui = (BasicSliderUI) slider.getUI();
                        v = slider.getOrientation() == JSlider.HORIZONTAL
                                ? ui.valueForXPosition(e.getX()) : ui.valueForYPosition(e.getY());
                    }
                } catch (RuntimeException ex) {
                    v = slider.getValue();
                }
                slider.setToolTipText(timeText(v));
            }
        });
    }
}
