package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * "Model > New T4 Model...": creates a new TOUGH4 input file, either from scratch (the blocks of a
 * model, ready to be filled in) or from an example (the generic example, one of the examples for a
 * given EOS module, or another TOUGH4 input file). The new file becomes the current TOUGH4 input file of the
 * program (it stays in memory) and is opened in the TOUGH4 input editor.
 */
public final class T4NewModel {

    private static final String RULER = "----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8";
    /** Blocks of a new model, in the usual order of the input file. */
    private static final String[] MODEL_BLOCKS = {"MODDE", "ROCKS", "RPCAP", "START", "PARAM", "SOLVR", "TIMES", "OUTPU",
        "ELEME", "CONNE", "GENER", "INCON", "ENDCY"};
    private static final String ANOTHER_FILE = "Another TOUGH4 input file...";

    private T4NewModel() {
    }

    /** Asks how to start, builds the model, asks where to save it and opens it in the editor. */
    public static void start(Component parent) {
        // ---- step 1: from scratch or from an example
        final JRadioButton scratch = new JRadioButton("From scratch: the blocks of a model, still empty, to be filled in", true);
        final JRadioButton example = new JRadioButton("From an example: I will choose which one in the next step");
        ButtonGroup bg = new ButtonGroup();
        bg.add(scratch);
        bg.add(example);
        JTextField title = new JTextField("New TOUGH4 model", 40);
        JPanel p = new JPanel(new BorderLayout(0, 6));
        JPanel radios = new JPanel(new java.awt.GridLayout(0, 1, 0, 2));
        radios.add(new JLabel("How do you want to start the new model?"));
        radios.add(scratch);
        radios.add(example);
        p.add(radios, BorderLayout.CENTER);
        JPanel t = new JPanel(new BorderLayout(6, 0));
        t.add(new JLabel("Title of the model:"), BorderLayout.WEST);
        t.add(title, BorderLayout.CENTER);
        p.add(t, BorderLayout.SOUTH);
        if (JOptionPane.showConfirmDialog(parent, p, "New TOUGH4 model", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        T4Input model;
        if (scratch.isSelected()) {
            model = fromScratch(title.getText());
        } else {
            model = fromExample(parent, title.getText());
            if (model == null) {
                return;
            }
        }
        // ---- step 2: where to save it
        File f = chooseFile(parent);
        if (f == null) {
            return;
        }
        try {
            model.write(f);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "The file cannot be written:\n" + f.getAbsolutePath() + "\n" + ex.getMessage(), "New TOUGH4 model", JOptionPane.ERROR_MESSAGE);
            return;
        }
        T4ModelLoader.setCurrentInput(f);//the new model stays loaded: Edit T4 works on it
        EditT4Frame.open(f);
    }

    // ------------------------------------------------------------------ building the model
    private static T4Input.Block titleBlock(String title) {
        T4Input.Block b = new T4Input.Block("TITLE", null);
        b.lines.add(title == null || title.trim().isEmpty() ? "New TOUGH4 model" : title.trim());
        return b;
    }

    private static T4Input.Block keywordBlock(String kw) {
        return new T4Input.Block(kw, kw + RULER);
    }

    private static boolean isList(String kw) {
        return kw.equals("ROCKS") || kw.equals("ELEME") || kw.equals("CONNE") || kw.equals("INCON") || kw.equals("GENER");
    }

    private static T4Input fromScratch(String title) {
        T4Input in = new T4Input();
        in.blocks.add(titleBlock(title));
        for (String kw : MODEL_BLOCKS) {
            T4Input.Block b = keywordBlock(kw);
            if (isList(kw)) {
                b.lines.add("");//list closed by a blank line
            }
            in.blocks.add(b);
        }
        return in;
    }

    /** Model made with the examples of every block; MODDE and RPCAP are taken from the example of the chosen EOS module. */
    private static T4Input fromExampleSet(String title, String eos) {
        T4Input in = new T4Input();
        in.blocks.add(titleBlock(title));
        for (String kw : MODEL_BLOCKS) {
            T4Input.Block b = keywordBlock(kw);
            List<T4Examples.Example> ex = T4Examples.list(kw);
            String[] lines = ex.isEmpty() ? new String[0] : ex.get(0).lines;
            if (eos != null && (kw.equals("MODDE") || kw.equals("RPCAP"))) {
                for (T4Examples.Example e : ex) {
                    if (e.source.startsWith(eos + " ")) {
                        lines = e.lines;
                        break;
                    }
                }
            }
            for (String l : lines) {
                b.lines.add(l);
            }
            in.blocks.add(b);
        }
        return in;
    }

    private static T4Input fromExample(Component parent, final String title) {
        // choices: generic example and one example for every EOS module found in the examples of MODDE
        final List<String> labels = new ArrayList<String>();
        final List<String> eos = new ArrayList<String>();
        labels.add("Generic example (EOS3, 9 elements)");
        eos.add(null);
        for (T4Examples.Example e : T4Examples.list("MODDE")) {
            int k = e.source.indexOf(" - ");
            if (k > 0) {
                labels.add("Example for " + e.source.substring(0, k) + " (" + e.source.substring(k + 3) + ")");
                eos.add(e.source.substring(0, k));
            }
        }
        labels.add(ANOTHER_FILE);
        eos.add(null);
        final JComboBox<String> combo = new JComboBox<String>(labels.toArray(new String[0]));
        final JTextArea preview = new JTextArea(22, 90);
        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        final T4Input[] current = new T4Input[1];
        final int[] lastGood = {0};
        final Component par = parent;
        combo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int i = combo.getSelectedIndex();
                T4Input in;
                if (i == labels.size() - 1) {
                    in = fromOtherFile(par, title);
                    if (in == null) {
                        combo.setSelectedIndex(lastGood[0]);
                        return;
                    }
                } else {
                    in = fromExampleSet(title, eos.get(i));
                    lastGood[0] = i;
                }
                current[0] = in;
                StringBuilder sb = new StringBuilder();
                for (T4Input.Block b : in.blocks) {
                    if (b.header != null) {
                        sb.append(b.header).append('\n');
                    }
                    for (String l : b.lines) {
                        sb.append(l).append('\n');
                    }
                }
                preview.setText(sb.toString());
                preview.setCaretPosition(0);
            }
        });
        combo.setSelectedIndex(0);
        combo.getActionListeners()[0].actionPerformed(null);
        JPanel p = new JPanel(new BorderLayout(0, 6));
        JPanel top = new JPanel(new BorderLayout(6, 0));
        top.add(new JLabel("Which example?"), BorderLayout.WEST);
        top.add(combo, BorderLayout.CENTER);
        p.add(top, BorderLayout.NORTH);
        JScrollPane sp = new JScrollPane(preview);
        sp.setBorder(BorderFactory.createTitledBorder("The new input file (adapt the values in the editor)"));
        sp.setPreferredSize(new Dimension(900, 420));
        p.add(sp, BorderLayout.CENTER);
        if (JOptionPane.showConfirmDialog(parent, p, "New TOUGH4 model - choose the example", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return null;
        }
        return current[0];
    }

    /** Takes the blocks of another TOUGH4 input file as starting point (null if the user cancels or the file is not valid). */
    private static T4Input fromOtherFile(Component parent, String title) {
        JFileChooser fc = new JFileChooser(startFolder());
        fc.setDialogTitle("Choose a TOUGH4 input file to start from");
        if (fc.showOpenDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        try {
            T4Input in = T4Input.read(fc.getSelectedFile());
            if (in.blocks.size() < 2) {
                JOptionPane.showMessageDialog(parent, "The file has no TOUGH4 blocks (ROCKS, PARAM, ELEME, ...).", "New TOUGH4 model", JOptionPane.INFORMATION_MESSAGE);
                return null;
            }
            in.file = null;
            return in;
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(parent, "The file cannot be read:\n" + ex.getMessage(), "New TOUGH4 model", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private static File startFolder() {
        File f = Tough2Viewer.dataobj == null ? null : Tough2Viewer.dataobj.t4InputFile;
        if (f != null && f.getParentFile() != null) {
            return f.getParentFile();
        }
        return new File(System.getProperty("user.dir"));
    }

    private static File chooseFile(Component parent) {
        JFileChooser fc = new JFileChooser(startFolder());
        fc.setDialogTitle("Save the new TOUGH4 input file as");
        fc.setSelectedFile(new File(startFolder(), "INFILE"));
        fc.addChoosableFileFilter(new FileNameExtensionFilter("TOUGH4 input files (*.inp, *.in, *.dat)", "inp", "in", "dat"));
        while (fc.showSaveDialog(parent) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            if (!f.exists() || JOptionPane.showConfirmDialog(parent, "The file " + f.getName() + " already exists. Replace it?", "New TOUGH4 model",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.YES_OPTION) {
                return f;
            }
        }
        return null;
    }
}
