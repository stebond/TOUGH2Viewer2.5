package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;

/**
 * Groups of variables in the combo boxes of the 3D windows (Legacy and Beta).
 * <p>
 * The combo box "Block Appearance" has the items Variable and Rock types and, if the model has them, GENER and GOFT
 * (data of the blocks GENER and GOFT of the TOUGH input file, see T4Sections). When an item that is a group is chosen,
 * the combo box of the variables shows only the variables of that group: GENER has several variables (rate, enthalpy... of
 * every type of source). When Variable is chosen again, the other variables come back.
 */
final class VariableGroupSupport {

    private VariableGroupSupport() {
    }

    /** Group of an item of the appearance combo box (index of GlobalVariables.VARIABLE_GROUPS), or -1 if it is not a group (rock types). */
    static int groupOf(Object item) {
        if (item == null) {
            return -1;
        }
        String s = item.toString().trim();
        for (int g = 0; g < GlobalVariables.VARIABLE_GROUPS.length; g++) {
            if (GlobalVariables.VARIABLE_GROUPS[g].equalsIgnoreCase(s)) {
                return g;
            }
        }
        return -1;
    }

    /** True if the blocks are colored by the value of a variable (item Variable, GENER or GOFT), false for the rock types. */
    static boolean colorByVariable(JComboBox appearance) {
        return groupOf(appearance.getSelectedItem()) >= 0;
    }

    /**
     * Items of the appearance combo box: Variable, the item of the rock types and the groups that the model has.
     * The item that was selected stays selected if it still exists.
     */
    static void refreshAppearance(JComboBox appearance, String rockItem) {
        Object old = appearance.getSelectedItem();
        List<String> items = new ArrayList<String>();
        items.add(GlobalVariables.VARIABLE_GROUPS[0]);
        items.add(rockItem);
        for (int g = 1; g < GlobalVariables.VARIABLE_GROUPS.length; g++) {
            if (Tough2Viewer.dataobj.hasVariableGroup(g)) {
                items.add(GlobalVariables.VARIABLE_GROUPS[g]);
            }
        }
        appearance.setModel(new DefaultComboBoxModel(items.toArray()));
        appearance.setSelectedIndex(old != null && items.contains(old.toString()) ? items.indexOf(old.toString()) : 0);
    }

    /** The variables of a group in the combo box of the variables (the first one is selected). */
    static void showGroup(JComboBox variables, int group) {
        String[] names = Tough2Viewer.dataobj.getVariableNamesOfGroup(group);
        if (names.length == 0) {
            names = Tough2Viewer.dataobj.getVariableName();
        }
        variables.setModel(new DefaultComboBoxModel(names));
        if (names.length > 0) {
            variables.setSelectedIndex(0);
        }
    }

    /** Index in the model of the variable selected in the combo box (by name: the combo box can show one group only). */
    static int variableIndex(JComboBox variables) {
        int i = Tough2Viewer.dataobj.indexOfVariableName((String) variables.getSelectedItem());
        return i >= 0 ? i : Math.max(variables.getSelectedIndex(), 0);
    }
}
