package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 * Asks whether to load the files written by MODFLOW 6 that are in the folder of tough2viewer.dat. For every type of file the combo box
 * has the files found (the most probable first); another file can be chosen with the button "...".
 */
final class ModflowFilesDialog extends JDialog {

    private final Map<ModflowFiles.Type, JCheckBox> checks = new LinkedHashMap<ModflowFiles.Type, JCheckBox>();
    private final Map<ModflowFiles.Type, JComboBox<File>> combos = new LinkedHashMap<ModflowFiles.Type, JComboBox<File>>();
    private final File folder;
    private Map<String, File> result = null;

    private ModflowFilesDialog(Window owner, File folder, Map<ModflowFiles.Type, List<File>> found) {
        super(owner, "MODFLOW files of the model", ModalityType.APPLICATION_MODAL);
        this.folder = folder;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 6, 10));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(2, 4, 2, 4);
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 4;
        p.add(new JLabel("<html>Files written by MODFLOW found in<br><b>" + folder.getAbsolutePath() + "</b><br>"
                + "Load the selected files? When there are several files of the same type, the first one is the most probable<br>"
                + "(the one used by the flow model); choose another one or use \"...\" to look for a different file.</html>"), c);
        int row = 1;
        for (final ModflowFiles.Type t : ModflowFiles.TYPES) {
            List<File> l = found.get(t);
            final JComboBox<File> cb = new JComboBox<File>(new DefaultComboBoxModel<File>());
            if (l != null) {
                for (File f : l) {
                    cb.addItem(f);
                }
            }
            cb.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                    Component r = super.getListCellRendererComponent(list, value, index, sel, focus);
                    if (value instanceof File) {
                        setText(((File) value).getName());
                        setToolTipText(((File) value).getAbsolutePath());
                    }
                    return r;
                }
            });
            final JCheckBox ch = new JCheckBox(t.label, l != null);
            ch.setEnabled(l != null);
            cb.setEnabled(l != null);
            cb.setPrototypeDisplayValue(new File("a_name_of_a_file_with_a_long_name.disu.grb"));
            JButton browse = new JButton("...");
            browse.addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    choose(t, cb, ch);
                }
            });
            c.gridy = row++;
            c.gridwidth = 1;
            c.gridx = 0;
            p.add(ch, c);
            c.gridx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            p.add(cb, c);
            c.fill = GridBagConstraints.NONE;
            c.weightx = 0;
            c.gridx = 2;
            p.add(browse, c);
            c.gridx = 3;
            p.add(new JLabel(l == null ? "not found" : l.size() > 1 ? l.size() + " files" : "1 file"), c);
            checks.put(t, ch);
            combos.put(t, cb);
        }
        JPanel bt = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));
        JButton ok = new JButton("Load the selected files");
        JButton skip = new JButton("Skip");
        bt.add(ok);
        bt.add(skip);
        ok.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                collect();
                dispose();
            }
        });
        skip.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                result = null;
                dispose();
            }
        });
        getRootPane().setDefaultButton(ok);
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(p, BorderLayout.CENTER);
        getContentPane().add(bt, BorderLayout.SOUTH);
        pack();
        setMinimumSize(new Dimension(560, getHeight()));
        setLocationRelativeTo(owner);
    }

    private void choose(ModflowFiles.Type t, JComboBox<File> cb, JCheckBox ch) {
        JFileChooser fc = LastFolders.chooser(LastFolders.MODFLOW, folder);
        fc.setDialogTitle(t.label);
        fc.setAcceptAllFileFilterUsed(true);
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = LastFolders.selected(LastFolders.MODFLOW, fc);
            boolean there = false;
            for (int i = 0; i < cb.getItemCount(); i++) {
                if (cb.getItemAt(i).equals(f)) {
                    there = true;
                }
            }
            if (!there) {
                cb.addItem(f);
            }
            cb.setSelectedItem(f);
            cb.setEnabled(true);
            ch.setEnabled(true);
            ch.setSelected(true);
        }
    }

    private void collect() {
        result = new LinkedHashMap<String, File>();
        for (ModflowFiles.Type t : ModflowFiles.TYPES) {
            JCheckBox ch = checks.get(t);
            Object f = combos.get(t).getSelectedItem();
            if (ch.isSelected() && ch.isEnabled() && f instanceof File) {
                result.put(t.key, (File) f);
            }
        }
    }

    /**
     * Shows the window if the folder has MODFLOW files. Returns the files chosen, by type (in the order of loading), or null if there are no
     * files or the user skips.
     */
    static Map<String, File> ask(Component parent, File folder) {
        Map<ModflowFiles.Type, List<File>> found = ModflowFiles.scan(folder);
        if (found.isEmpty()) {
            return null;
        }
        Window w = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (w == null && parent instanceof Window) {
            w = (Window) parent;
        }
        ModflowFilesDialog d = new ModflowFilesDialog(w, folder, found);
        d.setVisible(true);
        return d.result;
    }
}
