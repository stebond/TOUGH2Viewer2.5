package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.List;

/**
 * Elements in the fixed state (boundary elements, with a given thermodynamic state): in the ELEME block of the TOUGH input file
 * (or of the MESH file) their volume is 0 or larger than 1.0E20.
 * <p>
 * If the model has such elements, the variable "Fixed state" (1 = fixed state, 0 = normal element) is added to the results, in the group
 * "Fixed state": the item of the "Block Appearance" combo box of the 3D windows that shows only this variable in the combo box of the variables.
 */
public final class FixedState {

    /** Elements with a volume larger than or equal to this value are in the fixed state (as the volume 0). */
    public static final double MIN_VOLUME = 1.0e20;
    /** Name of the variable. */
    public static final String VARIABLE_NAME = "Fixed state (1 = yes, 0 = no)";
    /** Index of the group in GlobalVariables.VARIABLE_GROUPS. */
    static final int GROUP = 3;

    private FixedState() {
    }

    /** True for the volume of an element in the fixed state: 0 or larger than 1.0E20. */
    public static boolean isFixed(double volume) {
        return volume == 0.0 || volume >= MIN_VOLUME;
    }

    /** Adds the variable to the model (not if no element is in the fixed state). Returns the number of elements in the fixed state. */
    public static int append(GlobalVariables d) {
        if (d == null || d.get_nxyz() <= 0) {
            return 0;
        }
        try {
            int n = d.get_nxyz();
            double[] v = new double[n];
            int count = 0;
            for (int i = 0; i < n; i++) {
                if (isFixed(d.get_BlockVolume(i))) {
                    v[i] = 1.0;
                    count++;
                }
            }
            if (count == 0) {
                return 0;
            }
            List<GlobalVariables.NewVariable> vars = new ArrayList<GlobalVariables.NewVariable>();
            vars.add(new GlobalVariables.NewVariable(VARIABLE_NAME, "-", v, GROUP));
            d.appendVariables(vars);
            return count;
        } catch (RuntimeException e) {
            Tough2Viewer.toLogFile("The variable Fixed state could not be added: " + e);
            return 0;
        }
    }
}
