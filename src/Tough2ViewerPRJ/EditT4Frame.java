package Tough2ViewerPRJ;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.DefaultTableModel;

/**
 * Simple editor of a TOUGH4 input file (INFILE).
 * <p>
 * Left: the blocks of the file. Right: a short explanation of the selected block, a guided form
 * (for the blocks that have one) and the raw text of the block. Blocks that are not modified are
 * saved exactly as they were read.
 */
public class EditT4Frame extends JFrame {

    private static final int MAX_RAW_LINES = 20000;
    private static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 12);

    private final T4Input input;
    private final File sourceFile;
    /** Open editors, to update the grid of a file that is being edited. */
    private static final java.util.List<EditT4Frame> OPEN = new java.util.ArrayList<EditT4Frame>();
    /** File written by the Save button: the loaded one, then the last one written with Save as. */
    private File saveTarget;
    private final DefaultListModel<String> listModel = new DefaultListModel<String>();
    private final JList<String> list = new JList<String>(listModel);
    private final JTextArea helpArea = new JTextArea();
    private final JTabbedPane tabs = new JTabbedPane();
    private final JPanel guidedHolder = new JPanel(new BorderLayout());
    /** Field of the raw text under the cursor (highlighted in yellow) and the line where it is. */
    private T4FieldMap.Field hotField = null;
    private int hotLine = -1;
    private final JTextArea fieldHelp = new JTextArea();
    private static final String FIELD_HELP_DEFAULT = "Move the text cursor or the mouse over a value: its name, meaning, number of characters and allowed values are shown here, "
            + "and the columns of the field are highlighted.";
    private final JTextArea rawArea = new JTextArea() {
        @Override
        protected void paintComponent(java.awt.Graphics g) {
            g.setColor(getBackground());
            g.fillRect(0, 0, getWidth(), getHeight());
            if (hotField != null && hotLine >= 0 && hotLine < getLineCount()) {
                try {
                    java.awt.Rectangle r = modelToView(getLineStartOffset(hotLine));
                    int cw = getFontMetrics(getFont()).charWidth('m');
                    if (r != null) {
                        g.setColor(new Color(255, 235, 90));
                        g.fillRect(r.x + hotField.from * cw, r.y, Math.max(1, (hotField.to - hotField.from) * cw), r.height);
                    }
                } catch (javax.swing.text.BadLocationException e) {
                    //the line does not exist any more: nothing to highlight
                }
            }
            super.paintComponent(g);
        }
    };
    private final JLabel statusLabel = new JLabel(" ");
    private T4Input.Block cur = null;
    /** Blocks that were in the file when it was opened. */
    private final java.util.Set<T4Input.Block> originalBlocks = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<T4Input.Block, Boolean>());
    private GuidedEditor guided = null;
    private boolean guidedDirty = false;
    private boolean rawDirty = false;
    private boolean loading = false;
    private boolean rawTooLarge = false;
    private boolean fileModified = false;
    private int fontSize = 17;//large: the editor is used also by people who do not see well

    // ------------------------------------------------------------------ help texts
    private static final Map<String, String[]> INFO = new LinkedHashMap<String, String[]>();

    private static void info(String kw, String title, String help) {
        INFO.put(kw, new String[]{title, help});
    }

    static {
        info("TITLE", "Title", "First line of the file: a free text that describes the simulation. It is only printed in the output files.");
        info("ROCKS", "Rock types (materials)",
                "Defines the materials (domains) of the model. One record per material, closed by a blank line.\n"
                + "Main record: name (5 characters), NAD, DROK = grain density (kg/m3), POR = porosity, PER(1-3) = absolute permeability along the three axes (m2), CWET = wet heat conductivity (W/m/C), SPHT = grain specific heat (J/kg/C).\n"
                + "NAD = number of additional records: 1 = compressibility, expansivity, dry conductivity...; 2 = also relative permeability (IRP) and capillary pressure (ICP) functions of that material.\n"
                + "The name given here is the one used in the ELEME block to assign the material to each block. Special names: SEED (permeability modifiers), REFCO, GEOTH, QLOSS. A very large DROK (1.0E50) gives a constant-temperature boundary.");
        info("MODDE", "Model design",
                "Defines the problem to solve (it replaces MULTI). Place it before PARAM.\n"
                + "Record 1: module (EOS1, EOS3, EOS7, ECO2, TMVOC, EWASG...), type of initial conditions (blank = default), cubic equation of state (PR, RK, SRK; EOS7 and EWASG only).\n"
                + "Record 2: length of the element names (3 to 10, default 5).\n"
                + "Record 3: five switches: non-isothermal, diffusion, brine/salt/second water, wellbore model, two-phase ECO2.");
        info("START", "START", "Optional keyword: the initial conditions are read from the ELEME/INCON data and the porosity of the INCON elements can be taken from ROCKS. The following lines are usually only comments.");
        info("PARAM", "Computation parameters",
                "Controls the run. Records:\n"
                + "PARAM.1: NOITE (max Newton-Raphson iterations), KDATA (printout level), MCYC (max time steps), MSEC (max CPU seconds), MCYPR (printout every n steps) and the 24 option switches MOP(1-24).\n"
                + "PARAM.2: TSTART, TIMAX (end time, s), DELTEN (initial time step; -N means that N step sizes follow), DELTMX (max time step), ELST, GF (gravity, m/s2), REDLT, SCALE.\n"
                + "PARAM.3: convergence and solver parameters (RE1, RE2, WUP, WNR, DFAC, FOR, AMRES, ...). PARAM.4/5: default initial conditions (primary variables) of the blocks.\n"
                + "The fixed format has columns of fixed width: use the ruler of the 'Raw text' tab.");
        info("RPCAP", "Relative permeability and capillary pressure",
                "Functions used by all the materials that have no data in ROCKS.1.2 and ROCKS.1.3.\n"
                + "Record 1: IRP (function of relative permeability, Appendix A of the manual) and parameters RP(1-10).\n"
                + "Record 2: ICP (function of capillary pressure, Appendix B) and parameters CP(1-13).\n"
                + "In the guided form choose the function: the parameters are explained and the curves (relative permeability and capillary pressure as a function of the liquid and of the gas saturation, with Sl + Sg = 1) are drawn while you edit.");
        info("ELEME", "Elements (grid blocks)",
                "One record per grid block: name, number of additional blocks (NSEQ, NADD), material (MA12, name defined in ROCKS), volume VOLX (m3), heat exchange area AHTX (m2), permeability modifier PMX and the coordinates X, Y, Z of the block center (m). Closed by a blank line.\n"
                + "Usually generated by a mesh generator: edit it with care and use the raw text.");
        info("CONNE", "Connections between blocks",
                "One record per connection: the names of the two elements, ISOT (1, 2, 3 = permeability direction), D1 and D2 (distances from the centers to the interface, m), AREAX (interface area, m2), BETAX (cosine of the angle with gravity), SIGX (radiation factor). Closed by a blank line.");
        info("INCON", "Initial conditions",
                "Element-specific initial conditions: for every element one record with the name, porosity and optional permeabilities, followed by the primary variables (their meaning depends on the EOS module). Overrides the default conditions of PARAM.5. Closed by a blank line.");
        info("INDOM", "Initial conditions by domain", "Initial conditions assigned to all the elements of a material (domain), instead of element by element.");
        info("GENER", "Sinks and sources",
                "Wells and sources. One record per source: element, source name, number of table points (LTAB), TYPE (COM1, HEAT, MASS, DELV, ...), ITAB, GX (rate: positive = injection, negative = production), EX (enthalpy, J/kg) ... Optional tables of rate versus time follow. Closed by a blank line.");
        info("TIMES", "Printout times",
                "Additional times (s) at which the results are printed.\n"
                + "Record 1: ITI (number of listed times), ITE (total number of times, default ITI), DELAF (max time step after the last time), TINTER (time increment for the times from ITI to ITE).\n"
                + "Next records: the ITI times in ascending order, 20 values per line at most.");
        info("OUTPU", "Output variables", "Selects the variables to be printed (it overrides the default set of KDATA). Number of variables, then one line per variable: name (PRESSURE, TEMPERATURE, SATURATION, MASS FRACTION...) and two optional integers (phase, component).");
        info("SOLVR", "Linear solver",
                "Linear equation solver. Free format with six values: library (1 AMGCL, 2 PETSC, 3 FASP, 4 VIENNACL, 5 TRILINOS, 6 AMGX, 7 ROCALUTION), method (GM = GMRES, BC = BiCGSTAB), preconditioner (JA Jacobi, IL ILU, CP AMG-CPR, AS additive Schwarz, DC domain decomposition, AM AMG, DR CPR-DRS), RITMAX (not used), CLOSUR (convergence criterion, 1e-12 to 1e-6), maximum number of iterations.");
        info("SELEC", "Selection of options", "Integer parameters IE(1-16) and real parameters FE used by the EOS modules and by some program options. Individual values can also be set with lines such as IE(17)=2.");
        info("MOMOP", "More options (obsolete)", "26 integer switches MOP2(1-26). Obsolete in TOUGH4: use SELEC (IE(101)-IE(126)).");
        info("MULTI", "Number of components (obsolete)", "Obsolete: use MODDE. It is needed only to run a TOUGH3 input file in TOUGH4 and to set NKIN (the number of mass components in the INCON data; default NKIN = NK).\nRecord 1: NK, NEQ, NPH, NB, NKIN (format 5I5 or free). The first four are not used any more.");
        info("DIFFU", "Diffusion coefficients", "Diffusion coefficients of the components in the gas and in the aqueous phases.");
        info("FOFT ", "Time series of elements", "Elements for which the time evolution of the variables is written to a file.");
        info("COFT ", "Time series of connections", "Connections for which the time evolution of the flows is written to a file.");
        info("GOFT ", "Time series of sources", "Sinks/sources for which the time evolution of the rates is written to a file.");
        info("ROFT ", "Time series of rocks", "Time series of the variables averaged over a material.");
        info("ENDCY", "End of the data", "Closes the input data: the lines that follow are ignored.");
        info("ENDFI", "End of the file", "Closes the input data: the lines that follow are ignored.");
        info("TIMBC", "Time-dependent boundary conditions", "Table of time-dependent boundary conditions (pressure, temperature...).");
        info("CHEMP", "Chemical properties", "Properties of the chemical components (TMVOC and EOS7).");
        info("MESHM", "Mesh maker", "Internal mesh generation (rectilinear or radial grids).");
        info("TRACR", "Tracers", "Tracer parameters.");
        info("WELLB", "Wellbore", "Parameters of the wellbore model.");
        info("HYSTE", "Hysteresis", "Parameters of the hysteresis of relative permeability and capillary pressure.");
        info("GASES", "Gases", "Gas components.");
        info("BIODG", "Biodegradation", "Biodegradation parameters.");
        info("COUPL", "Coupling", "Optional block of the TOUGH4 input for the coupling with other codes. See the TOUGH4 manual page of this keyword.");
        info("FLAC ", "FLAC", "Optional block of the TOUGH4 input (coupling with FLAC). See the TOUGH4 manual page of this keyword.");
        info("FORCH", "FORCH", "Optional block of the TOUGH4 input. See the TOUGH4 manual page of this keyword.");
        info("CBMDA", "CBMDA", "Optional block of the TOUGH4 input. See the TOUGH4 manual page of this keyword.");
        info("FNIST", "FNIST", "Optional block of the TOUGH4 input. See the TOUGH4 manual page of this keyword.");
        info("SPAVA", "Spatially variable data", "Values of the parameters that vary in space.");
    }

    private static String titleOf(String kw) {
        String[] i = INFO.get(kw);
        return i == null ? "" : i[0];
    }

    // ------------------------------------------------------------------ helpers for fixed format
    static String get(String line, int a, int b) {
        if (line.length() <= a) {
            return "";
        }
        return line.substring(a, Math.min(b, line.length())).trim();
    }

    static String put(String line, int a, int b, String val, boolean right, String name) {
        val = val.trim();
        if (val.length() > b - a) {
            throw new IllegalArgumentException(name + ": at most " + (b - a) + " characters (" + val + ")");
        }
        StringBuilder sb = new StringBuilder(line);
        while (sb.length() < b) {
            sb.append(' ');
        }
        StringBuilder pad = new StringBuilder();
        int n = (b - a) - val.length();
        if (right) {
            for (int i = 0; i < n; i++) {
                pad.append(' ');
            }
            pad.append(val);
        } else {
            pad.append(val);
            for (int i = 0; i < n; i++) {
                pad.append(' ');
            }
        }
        sb.replace(a, b, pad.toString());
        int end = sb.length();
        while (end > 0 && sb.charAt(end - 1) == ' ') {
            end--;
        }
        return sb.substring(0, end);
    }

    static void check(String v, char kind, String name) {
        v = v.trim();
        if (v.isEmpty() || kind == 's') {
            return;
        }
        try {
            if (kind == 'i') {
                Integer.parseInt(v);
            } else if (kind == 'c') {
                if (v.length() != 1 || !Character.isDigit(v.charAt(0))) {
                    throw new NumberFormatException();
                }
            } else {
                Double.parseDouble(v.replace('d', 'e').replace('D', 'E'));
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + ": '" + v + "' is not a valid " + (kind == 'i' ? "integer" : kind == 'c' ? "digit" : "number"));
        }
    }

    // ------------------------------------------------------------------ guided editors
    interface GuidedEditor {

        JComponent component();

        /** Loads the data of the block; false if the block cannot be edited with this form. */
        boolean load(T4Input.Block b);

        /** Writes the data of the form in the block. */
        void commit(T4Input.Block b);
    }

    private static class Spec {

        final int line;
        final String name;
        final int from, to;
        final char kind;
        final boolean right;
        final String desc;
        JTextField tf;
        String orig = "";

        Spec(int line, String name, int from, int to, char kind, String desc) {
            this.line = line;
            this.name = name;
            this.from = from;
            this.to = to;
            this.kind = kind;
            this.right = kind != 's';
            this.desc = desc;
        }
    }

    private static class Section {

        final String title;
        final List<Spec> specs = new ArrayList<Spec>();

        Section(String title) {
            this.title = title;
        }

        Section add(Spec s) {
            specs.add(s);
            return this;
        }
    }

    /** Form for the records of fixed format: one text field for every column range. */
    private static class FixedForm implements GuidedEditor {

        final List<Section> sections = new ArrayList<Section>();
        final JPanel panel = new JPanel(new BorderLayout());
        final JTextArea tail = new JTextArea();
        final int tailFrom;
        final String tailTitle;
        final Runnable changed;
        boolean loading = false;
        final int minLines;

        FixedForm(Runnable changed, int minLines, int tailFrom, String tailTitle) {
            this.changed = changed;
            this.minLines = minLines;
            this.tailFrom = tailFrom;
            this.tailTitle = tailTitle;
        }

        FixedForm section(Section s) {
            sections.add(s);
            return this;
        }

        FixedForm build() {
            JPanel box = new JPanel();
            box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
            DocumentListener dl = new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    fire();
                }

                public void removeUpdate(DocumentEvent e) {
                    fire();
                }

                public void changedUpdate(DocumentEvent e) {
                    fire();
                }
            };
            for (Section s : sections) {
                JPanel p = new JPanel(new GridBagLayout());
                p.setBorder(BorderFactory.createTitledBorder(s.title));
                GridBagConstraints c = new GridBagConstraints();
                c.insets = new Insets(1, 4, 1, 4);
                c.anchor = GridBagConstraints.WEST;
                int row = 0;
                for (Spec sp : s.specs) {
                    sp.tf = new JTextField(sp.kind == 'c' ? 2 : 10);
                    sp.tf.setFont(MONO);
                    sp.tf.setToolTipText(sp.desc);
                    sp.tf.getDocument().addDocumentListener(dl);
                    c.gridy = row++;
                    c.gridx = 0;
                    JLabel l = new JLabel(sp.name);
                    l.setToolTipText(sp.desc);
                    p.add(l, c);
                    c.gridx = 1;
                    p.add(sp.tf, c);
                    c.gridx = 2;
                    c.weightx = 1;
                    JLabel d = new JLabel("<html>" + sp.desc + "</html>");
                    p.add(d, c);
                    c.weightx = 0;
                }
                box.add(p);
            }
            if (tailFrom >= 0) {
                JPanel p = new JPanel(new BorderLayout());
                p.setBorder(BorderFactory.createTitledBorder(tailTitle));
                tail.setFont(MONO);
                tail.setRows(8);
                tail.getDocument().addDocumentListener(dl);
                p.add(new JScrollPane(tail), BorderLayout.CENTER);
                box.add(p);
            }
            panel.add(new JScrollPane(box), BorderLayout.CENTER);
            return this;
        }

        void fire() {
            if (!loading) {
                changed.run();
            }
        }

        public JComponent component() {
            return panel;
        }

        public boolean load(T4Input.Block b) {
            if (b.lines.size() < minLines) {
                return false;
            }
            for (int i = 0; i < minLines; i++) {
                if (b.lines.get(i).contains(",") || b.lines.get(i).contains("//")) {
                    return false;//free format: not handled by this form
                }
            }
            loading = true;
            for (Section s : sections) {
                for (Spec sp : s.specs) {
                    String v = get(b.lines.get(sp.line), sp.from, sp.to);
                    sp.orig = v;
                    sp.tf.setText(v);
                }
            }
            if (tailFrom >= 0) {
                StringBuilder sb = new StringBuilder();
                for (int i = tailFrom; i < b.lines.size(); i++) {
                    sb.append(b.lines.get(i)).append("\n");
                }
                tail.setText(sb.toString());
                tail.setCaretPosition(0);
            }
            loading = false;
            return true;
        }

        public void commit(T4Input.Block b) {
            List<String> lines = new ArrayList<String>(b.lines);
            for (Section s : sections) {
                for (Spec sp : s.specs) {
                    String v = sp.tf.getText().trim();
                    if (v.equals(sp.orig)) {
                        continue;
                    }
                    check(v, sp.kind, sp.name);
                    lines.set(sp.line, put(lines.get(sp.line), sp.from, sp.to, v, sp.right, sp.name));
                }
            }
            if (tailFrom >= 0) {
                while (lines.size() > tailFrom) {
                    lines.remove(lines.size() - 1);
                }
                String t = tail.getText();
                if (!t.isEmpty()) {
                    for (String l : t.split("\r?\n", -1)) {
                        lines.add(l);
                    }
                    if (lines.size() > 0 && lines.get(lines.size() - 1).isEmpty() && t.endsWith("\n")) {
                        lines.remove(lines.size() - 1);
                    }
                }
            }
            b.lines = lines;
            for (Section s : sections) {
                for (Spec sp : s.specs) {
                    sp.orig = sp.tf.getText().trim();
                }
            }
        }
    }

    static final String[] MOP_DESC = {
        "Short printout for non-converged iterations (nonzero)",
        "Debug printout: time stepping",
        "Debug printout: mass accumulation and flux",
        "Unused",
        "Debug printout: equation of state",
        "Unused",
        "Print the input data (nonzero)",
        "Reduces the fracture-matrix interface area when ISOT < 0",
        "Composition of the produced fluid (MASS option): 0 relative mobilities, 1 same as the producing element",
        "Heat conductivity vs. saturation: 0 square root of Sl, 1 linear in Sl",
        "Interface mobility/permeability: 0 upstream, 1 mobility averaged, 2 permeability harmonic, 3 both, 4 both harmonic",
        "Time-dependent sinks/sources: 0 linear interpolation, 1 step function, 2 rigorous rate conservation",
        "INCON/SAVE: 0 standard, 1 writes the user initial conditions to SAVE, 2 reads hysteresis parameters",
        "Void",
        "Heat exchange with confining beds: 0 off, 1 or 2 linear, 5 or 6 radial wellbore-formation",
        "Automatic time stepping: 0 saturation change, 1 iteration count, >1 doubles the step if converged within MOP(16) iterations (2-4 recommended)",
        "After linear solver failure: 0 reduce the time step, >0 do not reduce",
        "Interface density: 0 upstream, >0 averaged",
        "Primary variable conversion switch (EOS3, EOS4, EOS6)",
        "EOS4: 1 suppresses the vapor pressure lowering",
        "Void", "Void", "Void",
        "Diffusive flux weighting: 0 harmonic coupled, 1 harmonic separate for gas and liquid"
    };

    private FixedForm paramForm() {
        FixedForm f = new FixedForm(changedCallback, 2, 2, "Other PARAM records: PARAM.2.1 (time steps if DELTEN < 0), PARAM.3 (RE1, RE2, U, WUP, WNR, DFAC, FOR, AMRES, ...), PARAM.4 and PARAM.5 (default initial conditions)");
        Section a = new Section("PARAM.1 - computation control (format 2I2, 3I4, 24I1, 3E10.4, 2I5)");
        a.add(new Spec(0, "NOITE", 0, 2, 'i', "Maximum number of Newton-Raphson iterations per time step (default 8)"));
        a.add(new Spec(0, "KDATA", 2, 4, 'i', "Printout level: 0/1 elements, 2 adds connections, 3 adds sources/sinks; +10 prints at every iteration"));
        a.add(new Spec(0, "MCYC", 4, 8, 'i', "Maximum number of time steps"));
        a.add(new Spec(0, "MSEC", 8, 12, 'i', "Maximum CPU seconds of the run (blank = infinite)"));
        a.add(new Spec(0, "MCYPR", 12, 16, 'i', "Printout every MCYPR time steps"));
        a.add(new Spec(0, "DIFFU0", 40, 50, 'd', "Base gas-phase diffusion coefficient (not used)"));
        a.add(new Spec(0, "TEXP", 50, 60, 'd', "Temperature exponent of the gas-phase diffusion"));
        a.add(new Spec(0, "BE", 60, 70, 'd', "Optional: if not zero it replaces the vapor-diffusion parameter group"));
        a.add(new Spec(0, "SAVE_Fq", 70, 75, 'i', "A SAVE file is written every SAVE_Fq time steps"));
        a.add(new Spec(0, "TimeS_Fq", 75, 80, 'i', "Time series are written every TimeS_Fq time steps (default 1)"));
        f.section(a);
        Section m = new Section("Option switches MOP(1) - MOP(24)  (one digit each)");
        for (int i = 0; i < 24; i++) {
            m.add(new Spec(0, "MOP(" + (i + 1) + ")", 16 + i, 17 + i, 'c', MOP_DESC[i]));
        }
        f.section(m);
        Section t = new Section("PARAM.2 - time and run control (format 4E10.4, A5, 5X, 3E10.4)");
        t.add(new Spec(1, "TSTART", 0, 10, 'd', "Start time (s), default 0"));
        t.add(new Spec(1, "TIMAX", 10, 20, 'd', "Stop time (s), default infinite"));
        t.add(new Spec(1, "DELTEN", 20, 30, 'd', "Initial time step (s); -N (with the decimal point) means that N step sizes follow in PARAM.2.1"));
        t.add(new Spec(1, "DELTMX", 30, 40, 'd', "Maximum time step (s), default infinite"));
        t.add(new Spec(1, "ELST", 40, 45, 's', "Name of an element to follow during the run"));
        t.add(new Spec(1, "GF", 50, 60, 'd', "Gravitational acceleration (m/s2); blank or zero = no gravity"));
        t.add(new Spec(1, "REDLT", 60, 70, 'd', "Time step reduction factor after a failure (default 4)"));
        t.add(new Spec(1, "SCALE", 70, 80, 'd', "Mesh size scale factor (default 1)"));
        f.section(t);
        return f.build();
    }

    private FixedForm timesForm() {
        FixedForm f = new FixedForm(changedCallback, 1, 1, "TIMES.2 ...: printout times (s) in ascending order, up to 20 values per line");
        Section a = new Section("TIMES.1 (format 2I5, 2E10.4)");
        a.add(new Spec(0, "ITI", 0, 5, 'i', "Number of times listed in the following records"));
        a.add(new Spec(0, "ITE", 5, 10, 'i', "Total number of printout times (>= ITI, max 100); default ITI"));
        a.add(new Spec(0, "DELAF", 10, 20, 'd', "Maximum time step after all the prescribed times (default infinite)"));
        a.add(new Spec(0, "TINTER", 20, 30, 'd', "Time increment for the times with index from ITI to ITE"));
        f.section(a);
        return f.build();
    }

    /** Title: the first line of the file. */
    private class TitleEditor implements GuidedEditor {

        final JTextField tf = new JTextField();
        final JPanel p = new JPanel(new BorderLayout());
        String orig = "";

        TitleEditor() {
            p.setBorder(BorderFactory.createTitledBorder("Title of the simulation"));
            tf.setFont(MONO);
            p.add(tf, BorderLayout.NORTH);
            tf.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    fire();
                }

                public void removeUpdate(DocumentEvent e) {
                    fire();
                }

                public void changedUpdate(DocumentEvent e) {
                    fire();
                }
            });
        }

        void fire() {
            if (!loading) {
                changedCallback.run();
            }
        }

        public JComponent component() {
            return p;
        }

        public boolean load(T4Input.Block b) {
            tf.setText(b.lines.isEmpty() ? "" : b.lines.get(0));
            orig = tf.getText();
            return true;
        }

        public void commit(T4Input.Block b) {
            if (tf.getText().equals(orig)) {
                return;
            }
            if (b.lines.isEmpty()) {
                b.lines.add(tf.getText());
            } else {
                b.lines.set(0, tf.getText());
            }
            orig = tf.getText();
        }
    }

    /** MODDE: module, element name length and the five switches. */
    private class ModdeEditor implements GuidedEditor {

        final JPanel p = new JPanel(new GridBagLayout());
        final JComboBox<String> module = new JComboBox<String>(new String[]{"EOS1", "EOS2", "EOS3", "EOS4", "EOS6", "EOS7", "EOS7C", "EOS7CA", "EOS9", "ECO2", "EWASG", "TMVOC", "T4WELL"});
        final JComboBox<String> init = new JComboBox<String>(new String[]{"", "EOS1", "EOS3", "EOS7", "EOS7R", "EOS7CA", "ECO2N", "ECO2M", "ECO2NV2", "2LINES", "3LINES", "4LINES"});
        final JComboBox<String> cubic = new JComboBox<String>(new String[]{"", "PR", "RK", "SRK"});
        final JSpinner nameLen = new JSpinner(new SpinnerNumberModel(5, 3, 10, 1));
        final JCheckBox[] sw = {new JCheckBox("Non-isothermal (n_isoth)"), new JCheckBox("Diffusion (af_diff)"),
            new JCheckBox("Brine (EOS7) / salt (ECO2) / second water (EOS1) (hBSW)"), new JCheckBox("Wellbore model (hWBM)"),
            new JCheckBox("ECO2 in two phases (r2PH)")};
        int[] idx = new int[3];
        int nBool = 3;
        String origState = "";

        String state() {
            StringBuilder sb = new StringBuilder();
            sb.append(module.getSelectedItem()).append('|').append(init.getSelectedItem()).append('|').append(cubic.getSelectedItem()).append('|').append(nameLen.getValue());
            for (JCheckBox c : sw) {
                sb.append('|').append(c.isSelected());
            }
            return sb.toString();
        }

        ModdeEditor() {
            module.setEditable(true);
            init.setEditable(true);
            cubic.setEditable(true);
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(3, 6, 3, 6);
            c.anchor = GridBagConstraints.WEST;
            row(c, 0, "Module (ModuleName)", module, "EOS module to run");
            row(c, 1, "Initial conditions (InitCType)", init, "Type of initial conditions; blank = default");
            row(c, 2, "Cubic EOS (EOSTypeS)", cubic, "PR (default), RK or SRK: only EOS7 and EWASG");
            row(c, 3, "Element name length", nameLen, "From 3 to 10 characters (default 5)");
            for (int i = 0; i < 5; i++) {
                c.gridx = 0;
                c.gridy = 4 + i;
                c.gridwidth = 2;
                p.add(sw[i], c);
            }
            c.gridy = 9;
            c.weighty = 1;
            p.add(Box.createVerticalGlue(), c);
            java.awt.event.ActionListener al = new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (!loading) {
                        changedCallback.run();
                    }
                }
            };
            module.addActionListener(al);
            init.addActionListener(al);
            cubic.addActionListener(al);
            for (JCheckBox s : sw) {
                s.addActionListener(al);
            }
            nameLen.addChangeListener(new ChangeListener() {
                public void stateChanged(ChangeEvent e) {
                    if (!loading) {
                        changedCallback.run();
                    }
                }
            });
        }

        void row(GridBagConstraints c, int r, String label, JComponent comp, String tip) {
            c.gridy = r;
            c.gridx = 0;
            c.gridwidth = 1;
            p.add(new JLabel(label), c);
            c.gridx = 1;
            comp.setToolTipText(tip);
            p.add(comp, c);
            c.gridx = 2;
            p.add(new JLabel("<html>" + tip + "</html>"), c);
        }

        public JComponent component() {
            return p;
        }

        String[] tokens(String line) {
            int k = line.indexOf("//");
            if (k >= 0) {
                line = line.substring(0, k);
            }
            return line.split("[,;]", -1);
        }

        public boolean load(T4Input.Block b) {
            int n = 0;
            for (int i = 0; i < b.lines.size() && n < 3; i++) {
                String l = b.lines.get(i);
                int k = l.indexOf("//");
                String data = (k >= 0 ? l.substring(0, k) : l).trim();
                if (data.isEmpty()) {
                    continue;
                }
                idx[n++] = i;
            }
            if (n < 3) {
                return false;
            }
            try {
                String[] t1 = tokens(b.lines.get(idx[0]));
                module.setSelectedItem(t1[0].trim());
                init.setSelectedItem(t1.length > 1 ? t1[1].trim() : "");
                cubic.setSelectedItem(t1.length > 2 ? t1[2].trim() : "");
                nameLen.setValue(Integer.parseInt(tokens(b.lines.get(idx[1]))[0].trim()));
                String[] t3 = tokens(b.lines.get(idx[2]));
                List<String> bools = new ArrayList<String>();
                for (String s : t3) {
                    if (!s.trim().isEmpty()) {
                        bools.add(s.trim());
                    }
                }
                nBool = Math.max(3, bools.size());
                boolean[] def = {false, false, true, false, false};
                for (int i = 0; i < 5; i++) {
                    if (i < bools.size()) {
                        String s = bools.get(i).toLowerCase();
                        if (!s.equals("true") && !s.equals("false")) {
                            return false;
                        }
                        sw[i].setSelected(s.equals("true"));
                    } else {
                        sw[i].setSelected(def[i]);
                    }
                }
            } catch (RuntimeException e) {
                return false;
            }
            origState = state();
            return true;
        }

        public void commit(T4Input.Block b) {
            if (state().equals(origState)) {
                return;//nothing changed: the lines (and their comments) stay as they are
            }
            String m = String.valueOf(module.getSelectedItem()).trim().toUpperCase();
            if (m.isEmpty()) {
                throw new IllegalArgumentException("MODDE: the module name is empty");
            }
            String in = String.valueOf(init.getSelectedItem()).trim();
            String cu = String.valueOf(cubic.getSelectedItem()).trim();
            b.lines.set(idx[0], m + ", " + in + (cu.isEmpty() ? "," : ", " + cu) + "    // module, initial conditions, cubic EOS");
            b.lines.set(idx[1], nameLen.getValue() + "    // length of the element names");
            int nb = nBool;
            if (sw[3].isSelected() || sw[4].isSelected()) {
                nb = 5;
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < nb; i++) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(sw[i].isSelected() ? "true" : "false");
            }
            sb.append("    // non-isothermal, diffusion, brine/salt/water2, wellbore, two-phase ECO2");
            b.lines.set(idx[2], sb.toString());
            origState = state();
        }
    }

    /** SOLVR: free format, six values. */
    private class SolvrEditor implements GuidedEditor {

        final JPanel p = new JPanel(new GridBagLayout());
        final String[] libs = {"AMGCL", "PETSC", "FASP", "VIENNACL", "TRILINOS", "AMGX", "ROCALUTION", "TOUGH"};
        final JComboBox<String> lib = new JComboBox<String>(libs);
        final JComboBox<String> method = new JComboBox<String>(new String[]{"GM", "BC"});
        final JComboBox<String> pcm = new JComboBox<String>();
        final JTextField ritmax = new JTextField(8);
        final JComboBox<String> closur = new JComboBox<String>(new String[]{"1.0e-6", "1.0e-7", "1.0e-8", "1.0e-9", "1.0e-10", "1.0e-12"});
        final JComboBox<String> maxIt = new JComboBox<String>(new String[]{"50", "100", "200", "500", "1000"});
        final JTextArea warn = new JTextArea();
        int line = 0;
        String origState = "";
        boolean building = false;

        String state() {
            return lib.getSelectedItem() + "|" + method.getSelectedItem() + "|" + pcm.getSelectedItem() + "|" + ritmax.getText().trim() + "|"
                    + closur.getSelectedItem() + "|" + maxIt.getSelectedItem();
        }

        JTextArea note(String text) {
            JTextArea t = new JTextArea(text);
            t.setLineWrap(true);
            t.setWrapStyleWord(true);
            t.setEditable(false);
            t.setOpaque(false);
            t.setFocusable(false);
            t.setBorder(null);
            t.setName("note");
            t.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
            return t;
        }

        /** Preconditioners that the selected library accepts. */
        void fillPcm() {
            String old = String.valueOf(pcm.getSelectedItem());
            String l = String.valueOf(lib.getSelectedItem()).trim().toUpperCase();
            building = true;
            pcm.removeAllItems();
            String[] all = {"JA", "IL", "AS", "DC", "AM"};
            for (String x : all) {
                pcm.addItem(x);
            }
            if (l.equals("AMGCL") || l.equals("FASP")) {
                pcm.addItem("CP");
            }
            if (l.equals("AMGCL")) {
                pcm.addItem("DR");
            }
            pcm.setSelectedItem(old);
            building = false;
        }

        void updateWarning() {
            String l = String.valueOf(lib.getSelectedItem()).trim().toUpperCase();
            String c = String.valueOf(pcm.getSelectedItem()).trim().toUpperCase();
            String w = "";
            if (c.equals("CP") && !(l.equals("AMGCL") || l.equals("FASP"))) {
                w = "CP (AMG-CPR) is valid only for AMGCL and FASP.";
            } else if (c.equals("DR") && !l.equals("AMGCL")) {
                w = "DR (CPR-DRS) is valid only for AMGCL.";
            } else if (l.equals("TOUGH")) {
                w = "The TOUGH series solver (8) is not used in the current version of TOUGH4.";
            }
            warn.setText(w);
        }

        SolvrEditor() {
            lib.setEditable(true);
            method.setEditable(true);
            pcm.setEditable(true);
            closur.setEditable(true);
            maxIt.setEditable(true);
            warn.setLineWrap(true);
            warn.setWrapStyleWord(true);
            warn.setEditable(false);
            warn.setOpaque(false);
            warn.setFocusable(false);
            warn.setBorder(null);
            warn.setName("note");
            warn.setForeground(new java.awt.Color(176, 0, 0));
            fillPcm();
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(4, 8, 4, 8);
            c.anchor = GridBagConstraints.NORTHWEST;
            int row = 0;
            c.gridy = row++;
            c.gridx = 0;
            c.gridwidth = 2;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            p.add(note("Parameters of the linear equation solver (record SOLVR.1, free format: library, method, PCM, RITMAX, CLOSUR, maximum iterations). "
                    + "With PETSC more options can be given in a PETSc option file (.petscrc)."), c);
            row = add(c, row, "Matrix solver library", lib, "AMGCL (1), PETSC (2), FASP (3), VIENNACL (4), TRILINOS (5), AMGX (6), ROCALUTION (7), TOUGH (8: TOUGH series solver, not used in the current version). The number can be typed instead of the name.");
            row = add(c, row, "Solving method", method, "GM = GMRES, BC = BiCGSTAB.");
            row = add(c, row, "Preconditioner (PCM)", pcm, "JA = Jacobi, IL = ILU, AS = additive Schwarz, DC = domain decomposition, AM = AMG, "
                    + "CP = AMG-CPR (only AMGCL and FASP), DR = CPR-DRS (only AMGCL). The list shows the ones that the selected library accepts.");
            row = add(c, row, "RITMAX", ritmax, "Not used: it can stay empty.");
            row = add(c, row, "CLOSUR", closur, "Convergence criterion of the linear iterations: from 1.0e-12 to 1.0e-6 (default 1.0e-6).");
            row = add(c, row, "Maximum iterations", maxIt, "Maximum number of iterations of the linear solver.");
            c.gridy = row++;
            c.gridx = 0;
            c.gridwidth = 2;
            p.add(warn, c);
            JButton typical = new JButton("Load typical values");
            typical.setToolTipText("AMGCL, GMRES, AMG-CPR, CLOSUR 1.0e-6, 200 iterations (example of the manual)");
            typical.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    lib.setSelectedItem("AMGCL");
                    method.setSelectedItem("GM");
                    fillPcm();
                    pcm.setSelectedItem("CP");
                    ritmax.setText("");
                    closur.setSelectedItem("1.0e-6");
                    maxIt.setSelectedItem("200");
                    updateWarning();
                    edited();
                }
            });
            c.gridy = row++;
            c.gridwidth = 1;
            c.fill = GridBagConstraints.NONE;
            p.add(typical, c);
            c.gridy = row;
            c.weighty = 1;
            p.add(Box.createVerticalGlue(), c);
            java.awt.event.ActionListener al = new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    if (building) {
                        return;
                    }
                    if (e != null && e.getSource() == lib) {
                        fillPcm();
                    }
                    updateWarning();
                    edited();
                }
            };
            lib.addActionListener(al);
            method.addActionListener(al);
            pcm.addActionListener(al);
            closur.addActionListener(al);
            maxIt.addActionListener(al);
            ritmax.getDocument().addDocumentListener(new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    edited();
                }

                public void removeUpdate(DocumentEvent e) {
                    edited();
                }

                public void changedUpdate(DocumentEvent e) {
                    edited();
                }
            });
        }

        int add(GridBagConstraints c, int row, String label, JComponent comp, String tip) {
            c.gridwidth = 1;
            c.gridy = row++;
            c.gridx = 0;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            p.add(new JLabel(label), c);
            c.gridx = 1;
            c.weightx = 1;
            p.add(comp, c);
            c.gridy = row++;
            c.gridx = 0;
            c.gridwidth = 2;
            c.fill = GridBagConstraints.HORIZONTAL;
            p.add(note(tip), c);
            return row;
        }

        void edited() {
            if (!loading) {
                changedCallback.run();
            }
        }

        public JComponent component() {
            return p;
        }

        public boolean load(T4Input.Block b) {
            for (int i = 0; i < b.lines.size(); i++) {
                String l = b.lines.get(i);
                if (l.trim().isEmpty() || l.startsWith("//")) {
                    continue;
                }
                int k = l.indexOf("//");
                String[] t = (k >= 0 ? l.substring(0, k) : l).split(",", -1);
                if (t.length < 2 || t.length > 6) {
                    return false;
                }
                String[] v = new String[6];
                for (int j = 0; j < 6; j++) {
                    v[j] = j < t.length ? t[j].trim() : "";
                }
                line = i;
                building = true;
                String lb = v[0];
                if (lb.length() == 1 && lb.charAt(0) >= '1' && lb.charAt(0) <= '8') {
                    lb = libs[lb.charAt(0) - '1'];
                }
                lib.setSelectedItem(lb);
                fillPcm();
                method.setSelectedItem(v[1]);
                pcm.setSelectedItem(v[2]);
                ritmax.setText(v[3]);
                closur.setSelectedItem(v[4]);
                maxIt.setSelectedItem(v[5]);
                building = false;
                updateWarning();
                origState = state();
                return true;
            }
            return false;
        }

        public void commit(T4Input.Block b) {
            if (state().equals(origState)) {
                return;
            }
            check(String.valueOf(closur.getSelectedItem()), 'd', "CLOSUR");
            check(String.valueOf(maxIt.getSelectedItem()), 'i', "Maximum iterations");
            b.lines.set(line, String.valueOf(lib.getSelectedItem()).trim() + ", " + String.valueOf(method.getSelectedItem()).trim() + ", "
                    + String.valueOf(pcm.getSelectedItem()).trim() + ", " + ritmax.getText().trim() + ", "
                    + String.valueOf(closur.getSelectedItem()).trim() + ", " + String.valueOf(maxIt.getSelectedItem()).trim());
            origState = state();
        }
    }

    /** MULTI (obsolete): NK, NEQ, NPH, NB, NKIN in format 5I5 (or free format). */
    private class MultiEditor implements GuidedEditor {

        final JPanel p = new JPanel(new GridBagLayout());
        final String[] names = {"NK", "NEQ", "NPH", "NB", "NKIN"};
        final String[] labels = {"Number of mass components (NK)", "Number of equations per element (NEQ)", "Number of phases (NPH)",
            "Number of secondary parameters (NB)", "Components in the INCON data (NKIN)"};
        final String[] tips = {"Not used by TOUGH4: the flow system is defined in MODDE. Kept only for TOUGH3 input files.",
            "Not used by TOUGH4 (it comes from MODDE). Kept only for TOUGH3 input files.",
            "Not used by TOUGH4 (it comes from MODDE). Kept only for TOUGH3 input files.",
            "Not used by TOUGH4 (it comes from MODDE). Kept only for TOUGH3 input files.",
            "The only value that TOUGH4 uses: number of mass components of the primary variables in the INCON block. Empty = NK. "
            + "Example: to start a TOUGH3/EOS7R run (NK = 4 or 5) from INCON data written by TOUGH3/EOS7 (NK = 2 or 3) set the number of components of those data."};
        final JTextField[] f = new JTextField[5];
        int line = 0;
        String origState = "";

        String state() {
            StringBuilder sb = new StringBuilder();
            for (JTextField t : f) {
                sb.append(t.getText().trim()).append('|');
            }
            return sb.toString();
        }

        private JTextArea note(String text) {
            JTextArea t = new JTextArea(text);
            t.setLineWrap(true);
            t.setWrapStyleWord(true);
            t.setEditable(false);
            t.setOpaque(false);
            t.setFocusable(false);
            t.setBorder(null);
            t.setName("note");
            t.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
            return t;
        }

        MultiEditor() {
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(4, 8, 4, 8);
            c.anchor = GridBagConstraints.NORTHWEST;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.weightx = 1;
            int row = 0;
            String mod = eosModule();
            c.gridy = row++;
            c.gridx = 0;
            c.gridwidth = 2;
            p.add(note("MULTI is an obsolete block. TOUGH4 defines the flow system in the MODDE block"
                    + (mod.isEmpty() ? "" : " (this model: " + mod + ")") + ". MULTI is read only to run TOUGH3 input files and to set NKIN."), c);
            DocumentListener dl = new DocumentListener() {
                public void insertUpdate(DocumentEvent e) {
                    edited();
                }

                public void removeUpdate(DocumentEvent e) {
                    edited();
                }

                public void changedUpdate(DocumentEvent e) {
                    edited();
                }
            };
            for (int i = 0; i < 5; i++) {
                f[i] = new JTextField(6);
                f[i].getDocument().addDocumentListener(dl);
                f[i].setToolTipText(tips[i]);
                c.gridwidth = 1;
                c.gridy = row;
                c.gridx = 0;
                c.weightx = 0;
                c.fill = GridBagConstraints.NONE;
                p.add(new JLabel(labels[i]), c);
                c.gridx = 1;
                c.weightx = 1;
                p.add(f[i], c);
                row++;
                c.gridy = row++;
                c.gridx = 0;
                c.gridwidth = 2;
                c.fill = GridBagConstraints.HORIZONTAL;
                p.add(note(tips[i]), c);
            }
            JButton same = new JButton("NKIN = NK");
            same.setToolTipText("Use the default: the INCON data have the same number of components as NK");
            same.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    f[4].setText(f[0].getText().trim());
                }
            });
            c.gridy = row++;
            c.gridx = 0;
            c.gridwidth = 1;
            c.fill = GridBagConstraints.NONE;
            p.add(same, c);
            c.gridy = row;
            c.weighty = 1;
            p.add(Box.createVerticalGlue(), c);
        }

        void edited() {
            if (!loading) {
                changedCallback.run();
            }
        }

        public JComponent component() {
            return p;
        }

        public boolean load(T4Input.Block b) {
            for (int i = 0; i < b.lines.size(); i++) {
                String l = b.lines.get(i);
                if (l.trim().isEmpty() || l.startsWith("//") || l.startsWith("#")) {
                    continue;
                }
                int k = l.indexOf("//");
                String[] t = (k >= 0 ? l.substring(0, k) : l).trim().split("[,\\s]+");
                if (t.length > 5) {
                    return false;
                }
                for (String x : t) {
                    try {
                        Integer.parseInt(x);
                    } catch (NumberFormatException e) {
                        return false;
                    }
                }
                line = i;
                for (int j = 0; j < 5; j++) {
                    f[j].setText(j < t.length ? t[j] : "");
                }
                origState = state();
                return true;
            }
            return false;
        }

        public void commit(T4Input.Block b) {
            if (state().equals(origState)) {
                return;
            }
            String out = "";
            for (int j = 0; j < 5; j++) {
                String v = f[j].getText().trim();
                check(v, 'i', names[j]);
                if (v.isEmpty() && j == 4) {
                    break;
                }
                out = put(out, 5 * j, 5 * j + 5, v.isEmpty() ? "0" : v, true, names[j]);
            }
            b.lines.set(line, out);
            origState = state();
        }
    }

    /** ROCKS: one row for every material (main record). The additional records are kept as they are. */
    private class RocksEditor implements GuidedEditor {

        final String[] cols = {"Name", "NAD", "DROK (kg/m3)", "POR", "PER(1) (m2)", "PER(2) (m2)", "PER(3) (m2)", "CWET (W/m/C)", "SPHT (J/kg/C)", "Extra records"};
        final int[][] pos = {{0, 5}, {5, 10}, {10, 20}, {20, 30}, {30, 40}, {40, 50}, {50, 60}, {60, 70}, {70, 80}};
        final DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return c != 1 && c != 9;
            }
        };
        final JTable table = new JTable(model);
        final JPanel p = new JPanel(new BorderLayout());
        final List<String> origLines = new ArrayList<String>();
        final List<List<String>> extras = new ArrayList<List<String>>();
        final List<String[]> origCells = new ArrayList<String[]>();
        List<String> tail = new ArrayList<String>();

        RocksEditor() {
            p.add(new JScrollPane(table), BorderLayout.CENTER);
            JPanel bt = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JButton add = new JButton("Add material");
            JButton del = new JButton("Remove selected");
            bt.add(add);
            bt.add(del);
            bt.add(new JLabel("<html>Materials with additional records (NAD &gt; 0: compressibility, relative permeability, capillary pressure...) keep them: edit them in the raw text.</html>"));
            p.add(bt, BorderLayout.SOUTH);
            add.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    origLines.add("");
                    extras.add(new ArrayList<String>());
                    origCells.add(new String[]{"", "", "", "", "", "", "", "", ""});
                    model.addRow(new Object[]{"NEWRK", "0", "2650.", ".10", "1.E-13", "1.E-13", "1.E-13", "2.5", "1000.", "0"});
                    changedCallback.run();
                }
            });
            del.addActionListener(new java.awt.event.ActionListener() {
                public void actionPerformed(java.awt.event.ActionEvent e) {
                    int r = table.getSelectedRow();
                    if (r >= 0) {
                        if (table.isEditing()) {
                            table.getCellEditor().stopCellEditing();
                        }
                        model.removeRow(r);
                        origLines.remove(r);
                        extras.remove(r);
                        origCells.remove(r);
                        changedCallback.run();
                    }
                }
            });
            model.addTableModelListener(new TableModelListener() {
                public void tableChanged(TableModelEvent e) {
                    if (!loading && e.getType() == TableModelEvent.UPDATE) {
                        changedCallback.run();
                    }
                }
            });
            table.setFont(MONO);
        }

        public JComponent component() {
            return p;
        }

        int extraCount(List<String> lines, int mainIdx, int nad) {
            if (nad <= 0) {
                return 0;
            }
            if (nad == 1) {
                return 1;
            }
            //NAD >= 2: ROCKS.1.1, ROCKS.1.2 (+1.2.1), ROCKS.1.3 (+1.3.1), ROCKS.1.4 (+1.4.1)
            int n = 3;
            int irp = 0, icp = 0;
            int a = mainIdx + 2;//ROCKS.1.2
            int cIdx = mainIdx + 3;//ROCKS.1.3 if no 1.2.1
            if (a >= lines.size()) {
                return -1;
            }
            try {
                irp = Integer.parseInt(get(lines.get(a), 0, 5));
            } catch (NumberFormatException e) {
                return -1;
            }
            if (irp == 12 || irp == 41) {
                n++;
                cIdx++;
            }
            if (cIdx >= lines.size()) {
                return -1;
            }
            try {
                icp = Integer.parseInt(get(lines.get(cIdx), 0, 5));
            } catch (NumberFormatException e) {
                return -1;
            }
            if (icp == 12 || icp == 41) {
                n++;
            }
            if (irp == 40 && icp == 40) {
                int s = mainIdx + n + 1;
                if (s >= lines.size()) {
                    return -1;
                }
                try {
                    int nsg = Integer.parseInt(lines.get(s).trim().split("[ ,]+")[0]);
                    n += 1 + nsg;
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
            return n;
        }

        public boolean load(T4Input.Block b) {
            origLines.clear();
            extras.clear();
            origCells.clear();
            model.setRowCount(0);
            tail = new ArrayList<String>();
            int i = 0;
            List<String> lines = b.lines;
            while (i < lines.size() && !lines.get(i).trim().isEmpty()) {
                String l = lines.get(i);
                if (l.startsWith("//") || l.contains(",")) {
                    return false;
                }
                int nad;
                try {
                    String s = get(l, 5, 10);
                    nad = s.isEmpty() ? 0 : Integer.parseInt(s);
                } catch (NumberFormatException e) {
                    return false;
                }
                int ne = extraCount(lines, i, nad);
                if (ne < 0 || i + ne >= lines.size()) {
                    return false;
                }
                List<String> ex = new ArrayList<String>(lines.subList(i + 1, i + 1 + ne));
                String[] cells = new String[9];
                Object[] row = new Object[10];
                for (int c = 0; c < 9; c++) {
                    cells[c] = get(l, pos[c][0], pos[c][1]);
                    row[c] = cells[c];
                }
                if (cells[1].isEmpty()) {
                    row[1] = "0";
                }
                row[9] = String.valueOf(ne);
                origLines.add(l);
                extras.add(ex);
                origCells.add(cells);
                model.addRow(row);
                i += 1 + ne;
            }
            for (; i < lines.size(); i++) {
                tail.add(lines.get(i));
            }
            return true;
        }

        public void commit(T4Input.Block b) {
            if (table.isEditing()) {
                table.getCellEditor().stopCellEditing();
            }
            List<String> out = new ArrayList<String>();
            for (int r = 0; r < model.getRowCount(); r++) {
                String l = origLines.get(r);
                String[] oc = origCells.get(r);
                for (int c = 0; c < 9; c++) {
                    String v = String.valueOf(model.getValueAt(r, c)).trim();
                    if (c == 1) {
                        continue;//NAD cannot be edited here
                    }
                    if (v.equals(oc[c])) {
                        continue;
                    }
                    String name = cols[c] + " of the material " + (r + 1);
                    if (c == 0) {
                        if (v.isEmpty()) {
                            throw new IllegalArgumentException("ROCKS: the name of the material " + (r + 1) + " is empty");
                        }
                    } else {
                        check(v, 'd', name);
                    }
                    l = put(l, pos[c][0], pos[c][1], v, c != 0, name);
                }
                out.add(l);
                out.addAll(extras.get(r));
            }
            if (tail.isEmpty()) {
                out.add("");//blank record that closes ROCKS
            } else {
                out.addAll(tail);
            }
            b.lines = out;
            for (int r = 0; r < model.getRowCount(); r++) {
                origLines.set(r, out.get(indexOfRow(r)));
            }
        }

        int indexOfRow(int r) {
            int k = 0;
            for (int i = 0; i < r; i++) {
                k += 1 + extras.get(i).size();
            }
            return k;
        }
    }

    // ------------------------------------------------------------------ frame
    private final Runnable changedCallback = new Runnable() {
        public void run() {
            if (!loading) {
                guidedDirty = true;
            }
        }
    };

    public EditT4Frame(File f) throws java.io.IOException {
        super("Edit TOUGH4 input - " + f.getName());
        this.sourceFile = f;
        this.saveTarget = f;
        this.input = T4Input.read(f);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                closeWindow();
            }

            @Override
            public void windowClosed(java.awt.event.WindowEvent e) {
                OPEN.remove(EditT4Frame.this);
            }
        });
        OPEN.add(this);
        originalBlocks.addAll(input.blocks);
        buildGui();
        for (T4Input.Block b : input.blocks) {
            listModel.addElement(label(b));
        }
        if (listModel.size() > 0) {
            list.setSelectedIndex(input.blocks.size() > 1 ? 1 : 0);
        }
        T4RpcapPanel.chartFont = fontSize - 2;
        applyFonts(getContentPane());
        setSize(1400, 880);
        setLocationRelativeTo(null);
    }

    private String label(T4Input.Block b) {
        String kw = b.keyword.trim();
        String t = titleOf(b.keyword);
        return kw + (t.isEmpty() ? "" : "  -  " + t) + "  (" + b.lines.size() + " lines)";
    }

    private void buildGui() {
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new DefaultListCellRenderer());
        list.addListSelectionListener(new ListSelectionListener() {
            public void valueChanged(ListSelectionEvent e) {
                if (!e.getValueIsAdjusting() && !loading) {
                    selectBlock(list.getSelectedIndex());
                }
            }
        });
        JScrollPane ls = new JScrollPane(list);
        ls.setPreferredSize(new Dimension(300, 100));
        ls.setBorder(BorderFactory.createTitledBorder("Blocks of the file"));

        helpArea.setEditable(false);
        helpArea.setLineWrap(true);
        helpArea.setWrapStyleWord(true);
        helpArea.setBackground(new Color(255, 255, 225));
        helpArea.setRows(8);
        JScrollPane hs = new JScrollPane(helpArea);
        hs.setBorder(BorderFactory.createTitledBorder("What is this block?"));

        rawArea.setFont(MONO);
        rawArea.setOpaque(false);//the background is painted by rawArea itself, to show the highlighted field
        rawArea.addCaretListener(new javax.swing.event.CaretListener() {
            public void caretUpdate(javax.swing.event.CaretEvent e) {
                updateHot(rawArea.getCaretPosition(), -1);
            }
        });
        rawArea.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            @Override
            public void mouseMoved(java.awt.event.MouseEvent e) {
                int cw = rawArea.getFontMetrics(rawArea.getFont()).charWidth('m');
                int col = Math.max(0, (e.getX() - rawArea.getInsets().left) / Math.max(1, cw));
                updateHot(rawArea.viewToModel(e.getPoint()), col);
            }
        });
        rawArea.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                updateHot(rawArea.getCaretPosition(), -1);
            }
        });
        fieldHelp.setEditable(false);
        fieldHelp.setLineWrap(true);
        fieldHelp.setWrapStyleWord(true);
        fieldHelp.setName("note");
        fieldHelp.setRows(5);
        fieldHelp.setBackground(new Color(255, 255, 225));
        fieldHelp.setText(FIELD_HELP_DEFAULT);
        rawArea.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                rawChanged();
            }

            public void removeUpdate(DocumentEvent e) {
                rawChanged();
            }

            public void changedUpdate(DocumentEvent e) {
                rawChanged();
            }
        });
        JScrollPane rs = new JScrollPane(rawArea);
        rs.setColumnHeaderView(new JLabel(ruler()));
        rs.getColumnHeader().getView().setName("ruler");

        tabs.addTab("Guided form", guidedHolder);
        JPanel rawPanel = new JPanel(new BorderLayout());
        rawPanel.add(rs, BorderLayout.CENTER);
        JScrollPane fh = new JScrollPane(fieldHelp);
        fh.setBorder(BorderFactory.createTitledBorder("Value under the cursor"));
        rawPanel.add(fh, BorderLayout.SOUTH);
        tabs.addTab("Raw text (columns of 10 characters)", rawPanel);
        tabs.addChangeListener(new ChangeListener() {
            int last = 0;

            public void stateChanged(ChangeEvent e) {
                if (loading) {
                    last = tabs.getSelectedIndex();
                    return;
                }
                int now = tabs.getSelectedIndex();
                if (!commitCurrent(last)) {
                    loading = true;
                    tabs.setSelectedIndex(last);
                    loading = false;
                    return;
                }
                refreshViews(false);
                last = now;
            }
        });

        JPanel right = new JPanel(new BorderLayout());
        right.add(hs, BorderLayout.NORTH);
        right.add(tabs, BorderLayout.CENTER);
        JSplitPane sp = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, ls, right);
        sp.setDividerLocation(300);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add block...");
        add.setToolTipText("Adds an empty block that is missing in the file: you can fill it and save it");
        add.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                addBlock();
            }
        });
        JButton del = new JButton("Delete block");
        del.setToolTipText("Removes the selected block from the file");
        del.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                deleteBlock();
            }
        });
        JButton example = new JButton("Insert example");
        example.setToolTipText("Fills the selected block with an example taken from the TOUGH4 test problems");
        example.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                insertExample();
            }
        });
        JButton check = new JButton("Check");
        check.setToolTipText("Looks for the most common problems of the input file");
        check.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                checkInput();
            }
        });
        final JButton saveBtn = new JButton("Save");
        saveBtn.setToolTipText("Saves the file (a numbered backup copy of the previous one, .001bak, .002bak, ..., is kept)");
        saveBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                saveOverwrite();
            }
        });
        JButton save = new JButton("Save as...");
        save.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                save();
            }
        });
        JButton close = new JButton("Close");
        close.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                closeWindow();
            }
        });
        JButton smaller = new JButton("A-");
        smaller.setToolTipText("Smaller text");
        smaller.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                setFontSize(fontSize - 2);
            }
        });
        JButton larger = new JButton("A+");
        larger.setToolTipText("Larger text");
        larger.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                setFontSize(fontSize + 2);
            }
        });
        bottom.add(smaller);
        bottom.add(larger);
        bottom.add(add);
        bottom.add(del);
        bottom.add(example);
        bottom.add(check);
        bottom.add(saveBtn);
        bottom.add(save);
        bottom.add(close);
        bottom.add(statusLabel);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(sp, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);
    }

    /** Module of the simulation (first value of MODDE), empty if unknown. */
    private String eosModule() {
        T4Input.Block m = input.find("MODDE");
        if (m != null) {
            for (String l : m.lines) {
                int k = l.indexOf("//");
                String d = (k >= 0 ? l.substring(0, k) : l).trim();
                if (!d.isEmpty()) {
                    return d.split("[,;]", -1)[0].trim().toUpperCase();
                }
            }
        }
        return "";
    }

    private void setFontSize(int size) {
        fontSize = Math.max(11, Math.min(32, size));
        T4RpcapPanel.chartFont = fontSize - 2;
        if (guided instanceof T4RpcapPanel) {
            ((T4RpcapPanel) guided).refreshCharts();
        }
        applyFonts(getContentPane());
        getContentPane().revalidate();
        getContentPane().repaint();
    }

    /** Sets the size of the text of the component and of all its children (monospaced for the data fields). */
    private void applyFonts(java.awt.Component c) {
        boolean mono = (c instanceof JTextField) || (c instanceof JTable) || (c instanceof JTextArea && c != helpArea && !"note".equals(c.getName()))
                || (c instanceof JLabel && "ruler".equals(c.getName()));
        Font f = c.getFont();
        if (f != null) {
            c.setFont(mono ? new Font(Font.MONOSPACED, Font.PLAIN, fontSize) : new Font(f.getFamily(), f.getStyle(), fontSize));
        }
        if (c instanceof JTable) {
            JTable t = (JTable) c;
            t.setRowHeight(fontSize + 10);
            t.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        }
        if (c instanceof JList) {
            ((JList) c).setFixedCellHeight(fontSize + 10);
        }
        if (c instanceof JComponent) {
            javax.swing.border.Border b = ((JComponent) c).getBorder();
            if (b instanceof javax.swing.border.TitledBorder) {
                ((javax.swing.border.TitledBorder) b).setTitleFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
            }
        }
        if (c instanceof java.awt.Container) {
            for (java.awt.Component k : ((java.awt.Container) c).getComponents()) {
                applyFonts(k);
            }
        }
    }

    private static String ruler() {
        StringBuilder t = new StringBuilder("<html><pre style='margin:0'>");
        StringBuilder a = new StringBuilder();
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < 160; i++) {
            a.append(i % 10 == 0 ? String.valueOf((i / 10) % 10) : " ");
            b.append(i % 10);
        }
        t.append(a).append("\n").append(b).append("</pre></html>");
        return t.toString();
    }

    private void rawChanged() {
        if (!loading) {
            rawDirty = true;
        }
    }

    /** Writes in the block the changes of the tab that was active (index 0 = form, 1 = raw text). */
    private boolean commitCurrent(int tab) {
        if (cur == null) {
            return true;
        }
        try {
            if (tab == 0 && guidedDirty && guided != null) {
                guided.commit(cur);
                guidedDirty = false;
                fileModified = true;
            } else if (tab == 1 && rawDirty && !rawTooLarge) {
                String t = rawArea.getText();
                List<String> l = new ArrayList<String>();
                if (!t.isEmpty()) {
                    for (String s : t.split("\r?\n", -1)) {
                        l.add(s);
                    }
                    if (t.endsWith("\n")) {
                        l.remove(l.size() - 1);
                    }
                }
                cur.lines = l;
                rawDirty = false;
                fileModified = true;
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Invalid value", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        int i = input.blocks.indexOf(cur);
        if (i >= 0) {
            listModel.set(i, label(cur));
        }
        return true;
    }

    /** Usual order of the blocks in a TOUGH4 input file (used to place a new block). */
    private static final String[] ORDER = {"TITLE", "MODDE", "MULTI", "SELEC", "MOMOP", "ROCKS", "RPCAP", "HYSTE", "START", "PARAM", "TIMES",
        "OUTPU", "SOLVR", "DIFFU", "CHEMP", "GASES", "BIODG", "TRACR", "WELLB", "MESHM", "ELEME", "CONNE", "INDOM", "INCON", "SPAVA",
        "GENER", "TIMBC", "FOFT ", "COFT ", "GOFT ", "ROFT ", "COUPL", "FLAC ", "FORCH", "CBMDA", "FNIST", "ENDCY", "ENDFI"};
    /** Blocks made of a list of records closed by a blank line. */
    private static final java.util.Set<String> LIST_BLOCKS = new java.util.HashSet<String>(java.util.Arrays.asList(
            "ROCKS", "ELEME", "CONNE", "INCON", "INDOM", "GENER", "FOFT ", "COFT ", "GOFT ", "ROFT ", "TIMBC", "SPAVA", "CHEMP", "DIFFU"));

    static int orderOf(String kw) {
        for (int i = 0; i < ORDER.length; i++) {
            if (ORDER[i].equals(kw)) {
                return i;
            }
        }
        return ORDER.length;
    }

    /** Adds an empty block that is not in the file yet (the user can fill it in the raw text and save). */
    private void addBlock() {
        if (cur != null && !commitCurrent(tabs.getSelectedIndex())) {
            return;
        }
        java.util.Set<String> present = new java.util.HashSet<String>();
        for (T4Input.Block b : input.blocks) {
            present.add(b.keyword);
        }
        DefaultListModel<String> lm = new DefaultListModel<String>();
        final List<String> kws = new ArrayList<String>();
        for (String kw : ORDER) {
            if (!present.contains(kw)) {
                kws.add(kw);
                String t = titleOf(kw);
                lm.addElement(kw.trim() + (t.isEmpty() ? "" : "  -  " + t));
            }
        }
        if (kws.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All the blocks are already in the file.", "Add block", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JList<String> pick = new JList<String>(lm);
        pick.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        pick.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
        pick.setVisibleRowCount(Math.min(14, kws.size()));
        pick.setSelectedIndex(0);
        JScrollPane sc = new JScrollPane(pick);
        int r = JOptionPane.showConfirmDialog(this, sc, "Add a block (only the blocks missing in the file are listed)", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        int k = pick.getSelectedIndex();
        if (r != JOptionPane.OK_OPTION || k < 0) {
            return;
        }
        String kw = kws.get(k);
        if (kw.equals("ELEME") || kw.equals("CONNE")) {
            T4MeshGenerator.Result mr = T4MeshDialog.show(this, sourceFile, fontSize, defaultMaterial());
            if (mr == null) {
                return;
            }
            if (mr.mode.equals("data")) {
                applyMesh(mr);
                return;
            }
            T4Input.Block nb = createBlock(kw);
            select(nb);
            if (mr.mode.equals("example")) {
                skipMeshDialog = true;
                try {
                    insertExample();
                } finally {
                    skipMeshDialog = false;
                }
            }
            return;
        }
        select(createBlock(kw));
    }

    private boolean skipMeshDialog = false;

    /** Name of the first material of ROCKS (default material of the generated grids). */
    private String defaultMaterial() {
        T4Input.Block rk = input.find("ROCKS");
        if (rk != null) {
            for (String l : rk.lines) {
                if (!l.trim().isEmpty() && !l.startsWith("//")) {
                    String n = get(l, 0, 5);
                    if (!n.isEmpty()) {
                        return n;
                    }
                    break;
                }
            }
        }
        return "ROCK1";
    }

    /** Creates an empty block in the usual position and adds it to the list. */
    private T4Input.Block createBlock(String kw) {
        T4Input.Block nb = new T4Input.Block(kw, kw + "----1----*----2----*----3----*----4----*----5----*----6----*----7----*----8");
        if (LIST_BLOCKS.contains(kw)) {
            nb.lines.add("");
        }
        //position: after the last block that comes before it in the usual order, otherwise after the title
        int ko = orderOf(kw);
        int pos = -1;
        int best = -1;
        for (int i = 0; i < input.blocks.size(); i++) {
            int o = orderOf(input.blocks.get(i).keyword);
            if (o < ko && o > best) {
                best = o;
                pos = i + 1;
            }
        }
        if (pos < 0) {
            pos = 1;
        }
        input.blocks.add(pos, nb);
        listModel.add(pos, label(nb));
        fileModified = true;
        return nb;
    }

    private void select(T4Input.Block b) {
        int pos = input.blocks.indexOf(b);
        list.setSelectedIndex(pos);
        list.ensureIndexIsVisible(pos);
        tabs.setSelectedIndex(1);
    }

    /** Puts the generated or read ELEME and CONNE data in the blocks (they are created if they are missing). */
    private void applyMesh(T4MeshGenerator.Result mr) {
        applyMesh(mr, true);
    }

    /** As applyMesh, asking the user before replacing existing data only if ask is true. Returns false if the user declined. */
    private boolean applyMesh(T4MeshGenerator.Result mr, boolean ask) {
        T4Input.Block e = input.find("ELEME");
        T4Input.Block c = input.find("CONNE");
        boolean hasData = false;
        for (T4Input.Block b : new T4Input.Block[]{e, c}) {
            if (b != null) {
                for (String l : b.lines) {
                    if (!l.trim().isEmpty()) {
                        hasData = true;
                    }
                }
            }
        }
        if (ask && hasData && JOptionPane.showConfirmDialog(this, "The existing ELEME and CONNE data will be replaced by the grid (" + mr.description
                + ").\nThe model will change: the connections, the volumes and the names of the elements are used by INCON, GENER and the other blocks.\nContinue?",
                "ELEME and CONNE", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return false;
        }
        if (e == null) {
            e = createBlock("ELEME");
        }
        if (c == null) {
            c = createBlock("CONNE");
        }
        e.lines.clear();
        e.lines.addAll(mr.eleme);
        c.lines.clear();
        c.lines.addAll(mr.conne);
        for (T4Input.Block b : new T4Input.Block[]{e, c}) {
            int i = input.blocks.indexOf(b);
            listModel.set(i, label(b));
        }
        fileModified = true;
        select(e);
        refreshViews(false);
        statusLabel.setText("ELEME and CONNE: " + mr.description + " (" + (mr.eleme.size() - 1) + " elements, " + (mr.conne.size() - 1) + " connections)");
        return true;
    }

    /** Open editor of the file, or null. */
    static EditT4Frame frameFor(File f) {
        try {
            String key = f.getCanonicalPath();
            for (EditT4Frame fr : new java.util.ArrayList<EditT4Frame>(OPEN)) {
                if (fr.isDisplayable() && (fr.sourceFile.getCanonicalPath().equals(key) || fr.saveTarget.getCanonicalPath().equals(key))) {
                    return fr;
                }
            }
        } catch (java.io.IOException e) {
            //no editor found
        }
        return null;
    }

    /** True if the ELEME and CONNE blocks of this editor hold exactly these data lines. */
    boolean meshEquals(List<String> eleme, List<String> conne) {
        T4Input.Block e = input.find("ELEME");
        T4Input.Block c = input.find("CONNE");
        return e != null && c != null && T4GridSync.normalize(e.lines).equals(T4GridSync.normalize(eleme))
                && T4GridSync.normalize(c.lines).equals(T4GridSync.normalize(conne));
    }

    /** Puts ELEME and CONNE data lines in this editor (from any thread). Returns false if nothing was done. */
    boolean replaceMesh(final List<String> eleme, final List<String> conne, final String description, final boolean ask) {
        final boolean[] done = {false};
        Runnable run = new Runnable() {
            public void run() {
                if (!commitCurrent(tabs.getSelectedIndex())) {
                    return;
                }
                done[0] = applyMesh(new T4MeshGenerator.Result("data", new ArrayList<String>(eleme), new ArrayList<String>(conne), description), ask);
            }
        };
        if (java.awt.EventQueue.isDispatchThread()) {
            run.run();
        } else {
            try {
                java.awt.EventQueue.invokeAndWait(run);
            } catch (Exception ex) {
                return false;
            }
        }
        return done[0];
    }

    /** Blocks without which the model cannot run (given the other blocks of the file). */
    private boolean isEssential(T4Input.Block b) {
        java.util.Set<String> present = new java.util.HashSet<String>();
        for (T4Input.Block x : input.blocks) {
            if (x != b) {
                present.add(x.keyword);
            }
        }
        String k = b.keyword;
        if (k.equals("ROCKS") || k.equals("PARAM")) {
            return true;
        }
        if (k.equals("ELEME") || k.equals("CONNE")) {
            return !present.contains("MESHM");
        }
        if (k.equals("MODDE")) {
            return !present.contains("MULTI");
        }
        if (k.equals("MULTI")) {
            return !present.contains("MODDE");
        }
        if (k.equals("ENDCY")) {
            return !present.contains("ENDFI");
        }
        if (k.equals("ENDFI")) {
            return !present.contains("ENDCY");
        }
        return false;
    }

    private void deleteBlock() {
        if (cur == null || cur.isTitle()) {
            JOptionPane.showMessageDialog(this, "The title cannot be deleted: edit it instead.", "Delete block", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        T4Input.Block b = cur;
        String name = b.keyword.trim() + " (" + titleOf(b.keyword) + ")";
        String msg;
        int type = JOptionPane.WARNING_MESSAGE;
        if (!originalBlocks.contains(b)) {
            msg = "Delete the block " + name + " that you added?";
            type = JOptionPane.QUESTION_MESSAGE;
        } else if (isEssential(b)) {
            msg = "WARNING: the block " + name + " was in the original file and it is INDISPENSABLE: without it TOUGH4 cannot run the model "
                    + "(or it will run a different one).\nDelete it anyway?";
        } else {
            msg = "WARNING: the block " + name + " was in the original file. Deleting it CHANGES THE RUN: TOUGH4 will use the default values "
                    + "or it will not use the data of this block.\nDelete it anyway?";
        }
        Object[] opts = {"Delete", "Cancel"};
        int r = JOptionPane.showOptionDialog(this, msg, "Delete block", JOptionPane.YES_NO_OPTION, type, null, opts, opts[1]);
        if (r != 0) {
            return;
        }
        int i = input.blocks.indexOf(b);
        loading = true;
        cur = null;
        guidedDirty = false;
        rawDirty = false;
        input.blocks.remove(i);
        listModel.remove(i);
        loading = false;
        fileModified = true;
        if (listModel.size() > 0) {
            list.setSelectedIndex(Math.min(i, listModel.size() - 1));
        }
        statusLabel.setText("Block " + b.keyword.trim() + " deleted");
    }

    /** Asks for another TOUGH4 input file and returns the lines of the block with the given keyword (null if cancelled or not found). */
    private String[] linesFromFile(String kw, StringBuilder name) {
        JFileChooser fc = new JFileChooser(sourceFile == null ? null : sourceFile.getParentFile());
        fc.setDialogTitle("Take the " + kw.trim() + " block from this TOUGH4 input file");
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = fc.getSelectedFile();
        try {
            T4Input other = T4Input.read(f);
            T4Input.Block b = other.find(kw);
            if (b == null) {
                JOptionPane.showMessageDialog(this, "The file " + f.getName() + " has no " + kw.trim() + " block.", "Insert example", JOptionPane.INFORMATION_MESSAGE);
                return null;
            }
            name.append("File: ").append(f.getName());
            return b.lines.toArray(new String[0]);
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be read:\n" + ex.getMessage(), "Insert example", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    private void insertExample() {
        if (cur == null || cur.isTitle()) {
            return;
        }
        final String kw = cur.keyword;
        if (!skipMeshDialog && (kw.equals("ELEME") || kw.equals("CONNE"))) {
            T4MeshGenerator.Result mr = T4MeshDialog.show(this, sourceFile, fontSize, defaultMaterial());
            if (mr == null || mr.mode.equals("empty")) {
                return;
            }
            if (mr.mode.equals("data")) {
                applyMesh(mr);
                return;
            }
        }
        final List<T4Examples.Example> exs = T4Examples.list(kw);
        if (exs.size() == 1 && exs.get(0).lines.length == 0) {
            JOptionPane.showMessageDialog(this, "The block " + kw.trim() + " has no data lines: the keyword line is enough.", "Insert example", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        if (!commitCurrent(tabs.getSelectedIndex())) {
            return;
        }
        final String other = "Another TOUGH4 input file...";
        final List<String[]> data = new ArrayList<String[]>();
        final DefaultComboBoxModel<String> cm = new DefaultComboBoxModel<String>();
        for (T4Examples.Example e : exs) {
            cm.addElement(e.source);
            data.add(e.lines);
        }
        cm.addElement(other);
        final JComboBox<String> src = new JComboBox<String>(cm);
        final JTextArea preview = new JTextArea(14, 90);
        preview.setEditable(false);
        preview.setFont(new Font(Font.MONOSPACED, Font.PLAIN, Math.max(12, fontSize - 3)));
        final int[] lastGood = {0};
        if (exs.isEmpty()) {
            StringBuilder nm = new StringBuilder();
            String[] ls = linesFromFile(kw, nm);
            if (ls == null) {
                return;
            }
            cm.insertElementAt(nm.toString(), 0);
            data.add(0, ls);
        }
        src.setSelectedIndex(0);
        src.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent e) {
                int i = src.getSelectedIndex();
                if (i == cm.getSize() - 1) {//another file
                    StringBuilder nm = new StringBuilder();
                    String[] ls = linesFromFile(kw, nm);
                    if (ls == null) {
                        src.setSelectedIndex(lastGood[0]);
                        return;
                    }
                    cm.insertElementAt(nm.toString(), cm.getSize() - 1);
                    data.add(ls);
                    src.setSelectedIndex(cm.getSize() - 2);
                    return;
                }
                lastGood[0] = i;
                StringBuilder sb = new StringBuilder();
                for (String l : data.get(i)) {
                    sb.append(l).append('\n');
                }
                preview.setText(sb.toString());
                preview.setCaretPosition(0);
            }
        });
        src.getActionListeners()[src.getActionListeners().length - 1].actionPerformed(null);
        JTextArea mod = new JTextArea("What to modify: " + T4Examples.modify(kw));
        mod.setLineWrap(true);
        mod.setWrapStyleWord(true);
        mod.setEditable(false);
        mod.setOpaque(false);
        mod.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
        src.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, fontSize));
        JPanel top = new JPanel(new BorderLayout(6, 6));
        JLabel sl = new JLabel("Source of the example:");
        sl.setFont(new Font(Font.SANS_SERIF, Font.BOLD, fontSize));
        top.add(sl, BorderLayout.WEST);
        top.add(src, BorderLayout.CENTER);
        JPanel panel = new JPanel(new BorderLayout(6, 8));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(preview), BorderLayout.CENTER);
        panel.add(mod, BorderLayout.SOUTH);
        panel.setPreferredSize(new Dimension(900, 460));
        int r = JOptionPane.showConfirmDialog(this, panel, "Insert example in " + kw.trim(), JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (r != JOptionPane.OK_OPTION || src.getSelectedIndex() < 0 || src.getSelectedIndex() >= data.size()) {
            return;
        }
        String[] ex = data.get(src.getSelectedIndex());
        boolean hasData = false;
        for (String l : cur.lines) {
            if (!l.trim().isEmpty()) {
                hasData = true;
            }
        }
        if (hasData && JOptionPane.showConfirmDialog(this, "The data of the block " + kw.trim()
                + " will be replaced by the example.\nContinue?", "Insert example", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE) != JOptionPane.YES_OPTION) {
            return;
        }
        cur.lines.clear();
        for (String l : ex) {
            cur.lines.add(l);
        }
        fileModified = true;
        int i = input.blocks.indexOf(cur);
        if (i >= 0) {
            listModel.set(i, label(cur));
        }
        refreshViews(false);
        statusLabel.setText("Example inserted. To modify: " + T4Examples.modify(kw));
    }

    private void selectBlock(int i) {
        if (i < 0) {
            return;
        }
        if (cur != null && !commitCurrent(tabs.getSelectedIndex())) {
            loading = true;
            list.setSelectedIndex(input.blocks.indexOf(cur));
            loading = false;
            return;
        }
        cur = input.blocks.get(i);
        guidedDirty = false;
        rawDirty = false;
        refreshViews(true);
    }

    /**
     * Highlights the field of the raw text under the cursor and explains it.
     *
     * @param offset position in the text of the raw area
     * @param col column of the mouse, or -1 to use the column of the offset (text cursor)
     */
    private void updateHot(int offset, int col) {
        T4FieldMap.Field fld = null;
        int line = -1;
        boolean[] fixed = {false};
        if (cur != null && !loading && !rawTooLarge && rawArea.isEditable()) {
            try {
                line = rawArea.getLineOfOffset(Math.max(0, Math.min(offset, rawArea.getDocument().getLength())));
                if (col < 0) {
                    col = offset - rawArea.getLineStartOffset(line);
                }
                final int n = rawArea.getLineCount();
                java.util.List<String> view = new java.util.AbstractList<String>() {
                    @Override
                    public String get(int i) {
                        try {
                            int a = rawArea.getLineStartOffset(i);
                            int b = rawArea.getLineEndOffset(i);
                            String t = rawArea.getText(a, b - a);
                            return t.endsWith("\n") ? t.substring(0, t.length() - 1).replace("\r", "") : t.replace("\r", "");
                        } catch (javax.swing.text.BadLocationException e) {
                            return "";
                        }
                    }

                    @Override
                    public int size() {
                        return n;
                    }
                };
                fld = T4FieldMap.at(cur.keyword, view, line, col, fixed);
            } catch (javax.swing.text.BadLocationException | RuntimeException e) {
                fld = null;
            }
        }
        boolean same = (fld == null && hotField == null) || (fld != null && hotField != null && line == hotLine && fld.from == hotField.from
                && fld.to == hotField.to && fld.name.equals(hotField.name) && fld.record.equals(hotField.record));
        if (same) {
            return;
        }
        hotField = fld;
        hotLine = line;
        fieldHelp.setText(fld == null ? FIELD_HELP_DEFAULT : fld.text(fixed[0]));
        fieldHelp.setCaretPosition(0);
        rawArea.repaint();
    }

    private void refreshViews(boolean newBlock) {
        loading = true;
        String[] info = INFO.get(cur.keyword);
        helpArea.setText(info == null ? cur.keyword + ": block without a guided description. Edit it in the raw text. See the TOUGH4 user manual." : info[1]);
        helpArea.setCaretPosition(0);
        //raw text
        rawTooLarge = cur.lines.size() > MAX_RAW_LINES;
        if (rawTooLarge) {
            rawArea.setText("The block has " + cur.lines.size() + " lines and it is not shown here: it will be saved without changes.");
            rawArea.setEditable(false);
        } else {
            StringBuilder sb = new StringBuilder();
            for (String l : cur.lines) {
                sb.append(l).append("\n");
            }
            rawArea.setText(sb.toString());
            rawArea.setEditable(true);
            rawArea.setCaretPosition(0);
        }
        //guided form
        guidedHolder.removeAll();
        guided = createGuided(cur.keyword);
        boolean ok = guided != null && !rawTooLarge && guided.load(cur);
        if (ok) {
            guidedHolder.add(guided.component(), BorderLayout.CENTER);
            tabs.setEnabledAt(0, true);
        } else {
            guided = null;
            JLabel l = new JLabel("<html><br>&nbsp;&nbsp;" + (INFO.containsKey(cur.keyword) && createGuided(cur.keyword) != null
                    ? "The block uses a format that the guided form does not handle (free format or unusual records)."
                    : "This block has no guided form.") + " Use the 'Raw text' tab.</html>");
            guidedHolder.add(l, BorderLayout.NORTH);
        }
        applyFonts(guidedHolder);
        guidedHolder.revalidate();
        guidedHolder.repaint();
        if (!ok) {
            tabs.setSelectedIndex(1);
        } else if (newBlock) {
            tabs.setSelectedIndex(0);
        }
        loading = false;
        guidedDirty = false;
        rawDirty = false;
        hotField = null;
        updateHot(0, -1);
    }

    private GuidedEditor createGuided(String kw) {
        if (kw.equals("TITLE")) {
            return new TitleEditor();
        }
        if (kw.equals("PARAM")) {
            return paramForm();
        }
        if (kw.equals("TIMES")) {
            return timesForm();
        }
        if (kw.equals("MODDE")) {
            return new ModdeEditor();
        }
        if (kw.equals("SOLVR")) {
            return new SolvrEditor();
        }
        if (kw.equals("MULTI")) {
            return new MultiEditor();
        }
        if (kw.equals("ROCKS")) {
            return new RocksEditor();
        }
        if (kw.equals("RPCAP")) {
            return new T4RpcapPanel(changedCallback, eosModule());
        }
        return null;
    }

    // ------------------------------------------------------------------ check and save
    private void checkInput() {
        if (!commitCurrent(tabs.getSelectedIndex())) {
            return;
        }
        List<String> w = new ArrayList<String>();
        for (String k : new String[]{"ROCKS", "MODDE", "PARAM", "ELEME", "CONNE"}) {
            if (input.find(k) == null) {
                w.add("The block " + k + " is missing.");
            }
        }
        T4Input.Block en = input.find("ENDCY");
        if (en == null && input.find("ENDFI") == null) {
            w.add("The block ENDCY (or ENDFI) that closes the data is missing.");
        }
        int im = input.blocks.indexOf(input.find("MODDE"));
        int ip = input.blocks.indexOf(input.find("PARAM"));
        if (im >= 0 && ip >= 0 && im > ip) {
            w.add("MODDE must be placed before PARAM.");
        }
        T4Input.Block ro = input.find("ROCKS");
        if (ro != null) {
            java.util.Map<String, Integer> count = new java.util.LinkedHashMap<String, Integer>();
            for (String n : MeshVariables.rockNames(ro)) {
                count.put(n, count.containsKey(n) ? count.get(n) + 1 : 1);
            }
            List<String> rep = new ArrayList<String>();
            for (java.util.Map.Entry<String, Integer> e : count.entrySet()) {
                if (e.getValue() > 1) {
                    rep.add(e.getKey() + " (" + e.getValue() + " times)");
                }
            }
            if (!rep.isEmpty()) {
                w.add("ROCKS defines the same material name more than once: " + join(rep, ", ") + ". Names must be unique.");
            }
        }
        T4Input.Block el = input.find("ELEME");
        if (ro != null && el != null) {
            Set<String> names = new HashSet<String>();
            for (int i = 0; i < ro.lines.size(); i++) {
                String l = ro.lines.get(i);
                if (l.trim().isEmpty()) {
                    break;
                }
                if (!l.startsWith("//") && get(l, 0, 5).length() > 0 && Character.isLetterOrDigit(l.charAt(0))) {
                    names.add(get(l, 0, 5));
                }
            }
            Set<String> unknown = new HashSet<String>();
            for (String l : el.lines) {
                if (l.trim().isEmpty()) {
                    break;
                }
                if (l.length() >= 20 && !l.contains(",") && !l.startsWith("//")) {
                    String m = get(l, 15, 20);
                    if (!m.isEmpty() && !names.contains(m)) {
                        unknown.add(m);
                    }
                }
            }
            if (!unknown.isEmpty()) {
                w.add("ELEME uses materials that are not defined in ROCKS: " + unknown);
            }
        }
        T4Input.Block ge = input.find("GENER");
        if (el != null && ge != null) {
            List<String> missing = generElementsNotInEleme(ge, elementKeys(el));
            if (!missing.isEmpty()) {
                int n = missing.size();
                w.add("GENER has sources in elements that are not in ELEME (" + n + "): " + join(missing.subList(0, Math.min(n, 10)), ", ") + (n > 10 ? ", ..." : ""));
            }
        }
        T4Input.Block inc = input.find("INCON");
        if (el != null && inc != null) {
            w.addAll(inconProblems(inc, elementKeys(el)));
        }
        T4Input.Block pa = input.find("PARAM");
        if (pa != null && pa.lines.size() >= 2 && !pa.lines.get(0).contains(",")) {
            String s = get(pa.lines.get(1), 10, 20);
            if (s.isEmpty()) {
                w.add("PARAM.2: TIMAX (end time) is empty: the simulation does not have an end time.");
            }
        }
        JOptionPane.showMessageDialog(this, w.isEmpty() ? "No problem found." : "Problems found:\n- " + join(w, "\n- "),
                "Check of the input", w.isEmpty() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
    }

    /** Name of an element without blanks, to compare names written with different spacing ("F   7" and "F7"). */
    private static String key(String name) {
        return name.trim();//blanks inside the name count: in the names of MeshMaker 'A1 10' and 'A11 0' are two different elements
    }

    /** Names of the elements of the ELEME block (the ones added with NSEQ and NADD included). */
    private static Set<String> elementKeys(T4Input.Block eleme) {
        Set<String> names = new HashSet<String>();
        for (String l : eleme.lines) {
            if (l.trim().isEmpty()) {
                break;
            }
            if (l.startsWith("//")) {
                continue;
            }
            String n;
            int nseq, nadd;
            if (l.indexOf(',') >= 0) {
                String[] t = l.split(",", -1);
                n = t[0];
                nseq = t.length > 1 ? intOf(t[1]) : 0;
                nadd = t.length > 2 ? intOf(t[2]) : 0;
            } else {
                n = get(l, 0, 5);
                nseq = intOf(get(l, 5, 10));
                nadd = intOf(get(l, 10, 15));
            }
            if (!key(n).isEmpty()) {
                names.addAll(expandNames(n, nseq, nadd));//ELEME also defines the elements added with NSEQ and NADD
            }
        }
        return names;
    }

    private static boolean isNumber(String s) {
        try {
            Double.parseDouble(s.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private static int intOf(String s) {
        try {
            return Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** The name of an element and the ones that NSEQ and NADD add to it (the number at the end of the name grows by NADD, keeping its width). */
    private static List<String> expandNames(String el, int nseq, int nadd) {
        List<String> names = new ArrayList<String>();
        names.add(key(el));
        String raw = el.trim();
        int e = raw.length();
        int b = e;
        while (b > 0 && Character.isDigit(raw.charAt(b - 1))) {
            b--;
        }
        if (nseq > 0 && b < e && e - b <= 9) {
            int num = Integer.parseInt(raw.substring(b));
            int bb = b;//blanks before the digits (names like 'A1  9') belong to the number, which keeps its width
            while (bb > 0 && raw.charAt(bb - 1) == ' ') {
                bb--;
            }
            String prefix = raw.substring(0, bb);
            int width = bb < b ? e - bb : 0;
            for (int k = 1; k <= nseq && k <= 100000; k++) {
                String number = String.valueOf(num + (long) k * nadd);
                while (number.length() < width) {
                    number = " " + number;
                }
                names.add(prefix + number);
            }
        }
        return names;
    }

    /** True if the text is a number (Fortran D exponent accepted). */
    private static boolean looksNumeric(String t) {
        try {
            Double.parseDouble(t.trim().replace('D', 'E').replace('d', 'e'));
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Checks the INCON block: elements that are not in ELEME (also the ones added with NSEQ and NADD), elements given twice, records without
     * the line of the primary variables and primary variables that are not numbers. Every record is the name line followed by the lines of
     * the values (a line is of values if its first characters are empty or a decimal number).
     */
    private static List<String> inconProblems(T4Input.Block incon, Set<String> eleme) {
        List<String> problems = new ArrayList<String>();
        List<String> notIn = new ArrayList<String>();
        List<String> twice = new ArrayList<String>();
        List<String> noValues = new ArrayList<String>();
        List<String> badValues = new ArrayList<String>();
        Set<String> seen = new HashSet<String>();
        List<String> lines = incon.lines;
        int i = 0;
        while (i < lines.size()) {
            String l = lines.get(i);
            if (l.trim().isEmpty()) {
                break;
            }
            if (l.startsWith("//")) {
                i++;
                continue;
            }
            boolean free = l.indexOf(',') >= 0;
            String[] t = free ? l.split(",", -1) : null;
            String el = free ? t[0].trim() : get(l, 0, 5);
            boolean valueLine = el.isEmpty() || el.indexOf('.') >= 0 || (free && looksNumeric(el) && el.matches(".*[.eEdD].*"));
            if (valueLine) {
                i++;//values of the previous record (more than 4 primary variables) or a line that does not belong to any element
                continue;
            }
            int nseq = free ? (t.length > 1 ? intOf(t[1]) : 0) : intOf(get(l, 5, 10));
            int nadd = free ? (t.length > 2 ? intOf(t[2]) : 0) : intOf(get(l, 10, 15));
            // the lines of values that follow
            int j = i + 1;
            int nvalues = 0;
            while (j < lines.size()) {
                String v = lines.get(j);
                if (v.trim().isEmpty() || v.startsWith("//")) {
                    break;
                }
                boolean vfree = v.indexOf(',') >= 0;
                String first = vfree ? v.split(",", -1)[0].trim() : get(v, 0, 5);
                boolean isValues = first.isEmpty() || first.indexOf('.') >= 0 || (vfree && looksNumeric(first) && first.matches(".*[.eEdD].*"));
                if (!isValues && nvalues > 0) {
                    break;
                }
                if (!isValues && nvalues == 0 && j > i + 1) {
                    break;
                }
                if (!isValues) {
                    // the line after the name line is always its values, also if it begins with an integer
                    if (!(vfree ? looksNumeric(first) : looksNumeric(get(v, 0, 20)))) {
                        break;
                    }
                }
                List<String> fields = new ArrayList<String>();
                if (vfree) {
                    for (String f : v.split(",", -1)) {
                        fields.add(f.trim());
                    }
                } else {
                    for (int c = 0; c < v.length(); c += 20) {
                        fields.add(get(v, c, c + 20));
                    }
                }
                for (String f : fields) {
                    if (f.isEmpty()) {
                        continue;
                    }
                    nvalues++;
                    if (!looksNumeric(f) && badValues.size() < 10 && !badValues.contains(key(el))) {
                        badValues.add(key(el));
                    }
                }
                j++;
            }
            if (nvalues == 0) {
                noValues.add(key(el));
            }
            for (String n : expandNames(el, nseq, nadd)) {
                if (!eleme.contains(n)) {
                    notIn.add(n);
                }
                if (!seen.add(n)) {
                    twice.add(n);
                }
            }
            i = Math.max(j, i + 1);
        }
        if (!notIn.isEmpty()) {
            problems.add("INCON has elements that are not in ELEME (" + notIn.size() + "): " + join(notIn.subList(0, Math.min(notIn.size(), 10)), ", ") + (notIn.size() > 10 ? ", ..." : ""));
        }
        if (!twice.isEmpty()) {
            problems.add("INCON gives the initial conditions of an element more than once (" + twice.size() + "): " + join(twice.subList(0, Math.min(twice.size(), 10)), ", ") + (twice.size() > 10 ? ", ..." : ""));
        }
        if (!noValues.isEmpty()) {
            problems.add("INCON: no primary variables after the element(s) " + join(noValues.subList(0, Math.min(noValues.size(), 10)), ", ") + (noValues.size() > 10 ? ", ..." : ""));
        }
        if (!badValues.isEmpty()) {
            problems.add("INCON: the primary variables of the element(s) " + join(badValues, ", ") + " are not numbers.");
        }
        return problems;
    }

    /**
     * Elements named in the sources of GENER (also the additional ones made with NSEQ and NADD) that do not exist in ELEME,
     * as "element (source name)". The table lines of the sources with a variable rate are skipped.
     */
    private static List<String> generElementsNotInEleme(T4Input.Block gener, Set<String> eleme) {
        List<String> missing = new ArrayList<String>();
        Set<String> seen = new HashSet<String>();
        List<String> lines = gener.lines;
        int i = 0;
        while (i < lines.size()) {
            String l = lines.get(i);
            if (l.trim().isEmpty()) {
                break;
            }
            if (l.startsWith("//")) {
                i++;
                continue;
            }
            String el, sl;
            int nseq, nadd, rows = 0;
            if (l.indexOf(',') >= 0) {//free format: the table lines start with a number
                String[] t = l.split(",", -1);
                if (isNumber(t[0])) {
                    i++;
                    continue;
                }
                el = t[0];
                sl = t.length > 1 ? t[1] : "";
                nseq = t.length > 2 ? intOf(t[2]) : 0;
                nadd = t.length > 3 ? intOf(t[3]) : 0;
            } else {
                el = get(l, 0, 5);
                sl = get(l, 5, 10);
                nseq = intOf(get(l, 10, 15));
                nadd = intOf(get(l, 15, 20));
                int ltab = intOf(get(l, 25, 30));
                boolean enth = !get(l, 39, 40).isEmpty();
                rows = ltab > 1 ? ((ltab + 3) / 4) * (enth ? 3 : 2) : 0;
            }
            if (!key(el).isEmpty()) {
                List<String> names = expandNames(el, nseq, nadd);
                for (String n : names) {
                    if (!eleme.contains(n) && seen.add(n)) {
                        missing.add(n + " (" + (sl.trim().isEmpty() ? "no source name" : sl.trim()) + ")");
                    }
                }
            }
            i += 1 + rows;
        }
        return missing;
    }

    private static String join(List<String> l, String sep) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < l.size(); i++) {
            if (i > 0) {
                sb.append(sep);
            }
            sb.append(l.get(i));
        }
        return sb.toString();
    }

    /** Copies an existing file to the first free backup name: NAME.001bak, NAME.002bak, ... Returns the copy (null if the file does not exist). */
    static File backup(File f) throws java.io.IOException {
        if (!f.isFile()) {
            return null;
        }
        for (int n = 1; n <= 999; n++) {
            File b = new File(f.getParentFile(), f.getName() + "." + String.format("%03d", n) + "bak");
            if (!b.exists()) {
                java.nio.file.Files.copy(f.toPath(), b.toPath());
                return b;
            }
        }
        throw new java.io.IOException("There are already 999 backup copies of " + f.getName());
    }

    /** Writes the input on the file of the Save button, after saving a numbered backup copy of the file that is there. */
    private boolean saveOverwrite() {
        if (!commitCurrent(tabs.getSelectedIndex())) {
            return false;
        }
        File out = saveTarget;
        try {
            File b = backup(out);
            input.write(out);
            fileModified = false;
            statusLabel.setText("Saved: " + out.getAbsolutePath() + (b == null ? "" : "   (backup: " + b.getName() + ")"));
            return true;
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be written:\n" + ex.getMessage(), "Save error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private boolean save() {
        if (!commitCurrent(tabs.getSelectedIndex())) {
            return false;
        }
        JFileChooser fc = new JFileChooser(sourceFile.getParentFile());
        fc.setDialogTitle("Save the TOUGH4 input file");
        fc.setSelectedFile(new File(sourceFile.getParentFile(), sourceFile.getName() + "_edited"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return false;
        }
        File out = fc.getSelectedFile();
        if (out.exists()) {
            if (out.equals(sourceFile)) {
                if (JOptionPane.showConfirmDialog(this, "This is the file that was loaded. Overwrite it? (a backup copy is kept)", "Overwrite", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                    return false;
                }
            } else if (JOptionPane.showConfirmDialog(this, out.getName() + " already exists. Overwrite it? (a backup copy is kept)", "Overwrite", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return false;
            }
        }
        try {
            File b = backup(out);//an existing file is never lost: a numbered copy is kept
            input.write(out);
            saveTarget = out;
            fileModified = false;
            statusLabel.setText("Saved: " + out.getAbsolutePath() + (b == null ? "" : "   (backup: " + b.getName() + ")"));
            return true;
        } catch (java.io.IOException ex) {
            JOptionPane.showMessageDialog(this, "The file cannot be written:\n" + ex.getMessage(), "Save error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void closeWindow() {
        if (fileModified || guidedDirty || rawDirty) {
            int r = JOptionPane.showConfirmDialog(this, "The input has been modified and not saved. Close without saving?", "Close", JOptionPane.YES_NO_OPTION);
            if (r != JOptionPane.YES_OPTION) {
                return;
            }
        }
        dispose();
    }

    /** Opens the editor for a TOUGH4 input file. */
    public static void open(final File f) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    new EditT4Frame(f).setVisible(true);
                } catch (java.io.IOException ex) {
                    JOptionPane.showMessageDialog(null, "The file cannot be read:\n" + f.getAbsolutePath() + "\n" + ex.getMessage(), "Edit TOUGH4 input", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }
}
