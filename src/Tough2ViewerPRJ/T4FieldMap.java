package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.List;

/**
 * Describes the fields of the data lines of a TOUGH4 block: where each field starts and ends, what it is and which values it accepts.
 * Used by the raw text editor of EditT4 to highlight the field under the cursor and to explain it.
 */
public final class T4FieldMap {

    private T4FieldMap() {
    }

    /** A field of a data line. Columns are 0-based, "to" is exclusive. */
    public static final class Field {

        public final int from, to;
        public final String name, record, desc, range;

        Field(String record, int from, int to, String name, String desc, String range) {
            this.record = record;
            this.from = from;
            this.to = to;
            this.name = name;
            this.desc = desc;
            this.range = range;
        }

        Field moved(int f, int t) {
            return new Field(record, f, t, name, desc, range);
        }

        /** Text for the explanation box. */
        public String text(boolean fixed) {
            StringBuilder sb = new StringBuilder();
            sb.append(name).append("   (").append(record);
            if (fixed) {
                sb.append(", columns ").append(from + 1).append("-").append(to).append(", ").append(to - from).append(" characters");
            } else {
                sb.append(", free format");
            }
            sb.append(")\n").append(desc);
            if (range != null && !range.isEmpty()) {
                sb.append("\nValues: ").append(range);
            }
            return sb.toString();
        }
    }

    private static Field f(String rec, int a, int b, String name, String desc, String range) {
        return new Field(rec, a, b, name, desc, range);
    }

    /** Fields of 10 characters starting at column "start": names are name1, name2, ... */
    private static void tens(List<Field> l, String rec, int start, int n, String prefix, String desc, String range) {
        for (int i = 0; i < n; i++) {
            l.add(f(rec, start + 10 * i, start + 10 * i + 10, prefix + "(" + (i + 1) + ")", desc, range));
        }
    }

    // ------------------------------------------------------------------ records
    private static List<Field> title() {
        List<Field> l = new ArrayList<Field>();
        l.add(f("TITLE", 0, 80, "Title", "Free text that describes the simulation. It is only printed in the output files.", "any text, 80 characters at most"));
        return l;
    }

    private static List<Field> param(List<String> lines, int idx) {
        List<Field> l = new ArrayList<Field>();
        if (idx == 0) {
            String r = "PARAM.1";
            l.add(f(r, 0, 2, "NOITE", "Maximum number of Newton-Raphson iterations per time step.", "integer, default 8"));
            l.add(f(r, 2, 4, "KDATA", "Printout level.", "0 or 1 elements; 2 adds connections; 3 adds sources/sinks; +10 prints at every iteration"));
            l.add(f(r, 4, 8, "MCYC", "Maximum number of time steps of the run.", "integer; blank = no limit"));
            l.add(f(r, 8, 12, "MSEC", "Maximum CPU time of the run (s).", "integer; blank = no limit"));
            l.add(f(r, 12, 16, "MCYPR", "A printout is written every MCYPR time steps.", "integer >= 1"));
            for (int i = 0; i < 24; i++) {
                l.add(f(r, 16 + i, 17 + i, "MOP(" + (i + 1) + ")", EditT4Frame.MOP_DESC[i], "one digit, 0 = default"));
            }
            l.add(f(r, 40, 50, "DIFFU0", "Base gas-phase diffusion coefficient (not used).", "real"));
            l.add(f(r, 50, 60, "TEXP", "Temperature exponent of the gas-phase diffusion.", "real"));
            l.add(f(r, 60, 70, "BE", "If not zero it replaces the vapor-diffusion parameter group.", "real"));
            l.add(f(r, 70, 75, "SAVE_Fq", "A SAVE file is written every SAVE_Fq time steps.", "integer"));
            l.add(f(r, 75, 80, "TimeS_Fq", "Time series are written every TimeS_Fq time steps.", "integer, default 1"));
            return l;
        }
        if (idx == 1) {
            String r = "PARAM.2";
            l.add(f(r, 0, 10, "TSTART", "Start time of the run (s).", "real, default 0"));
            l.add(f(r, 10, 20, "TIMAX", "Stop time of the run (s).", "real, default infinite"));
            l.add(f(r, 20, 30, "DELTEN", "Initial time step (s). A negative value -N (with the decimal point) means that N time steps are listed in the following PARAM.2.1 records.", "real > 0, or -N"));
            l.add(f(r, 30, 40, "DELTMX", "Maximum time step (s).", "real, default infinite"));
            l.add(f(r, 40, 45, "ELST", "Name of an element to follow during the run.", "5 characters"));
            l.add(f(r, 50, 60, "GF", "Gravitational acceleration (m/s2).", "real; blank or 0 = no gravity; 9.81 for the Earth"));
            l.add(f(r, 60, 70, "REDLT", "Time step reduction factor after a convergence failure.", "real > 1, default 4"));
            l.add(f(r, 70, 80, "SCALE", "Scale factor of the mesh sizes.", "real, default 1"));
            return l;
        }
        int next = 2;
        double dt = 0;
        try {
            dt = Double.parseDouble(EditT4Frame.get(lines.get(1), 20, 30));
        } catch (RuntimeException e) {
            dt = 0;
        }
        if (dt < 0) {
            int n = (int) Math.round(-dt);
            int rows = (n + 7) / 8;
            if (idx < next + rows) {
                tens(l, "PARAM.2.1", 0, 8, "DLT", "Time step size (s) used in sequence at the beginning of the run.", "real > 0, 8 values per record");
                return l;
            }
            next += rows;
        }
        if (idx == next) {
            String r = "PARAM.3";
            l.add(f(r, 0, 10, "RE1", "Relative convergence tolerance of the Newton-Raphson iterations.", "real > 0, default 1.0E-5"));
            l.add(f(r, 10, 20, "RE2", "Absolute convergence tolerance (used when the accumulation term is very small).", "real > 0, default 1.0"));
            l.add(f(r, 20, 30, "U", "Parameter of the PARAM.3 record: see the TOUGH4 manual.", "real"));
            l.add(f(r, 30, 40, "WUP", "Upstream weighting factor for the mobilities at the interfaces.", "real 0-1, default 1.0 (full upstream weighting)"));
            l.add(f(r, 40, 50, "WNR", "Weighting factor of the Newton-Raphson iteration.", "real, default 1.0"));
            l.add(f(r, 50, 60, "DFAC", "Increment factor used for the numerical derivatives.", "real, default 1.0E-8"));
            l.add(f(r, 60, 70, "FOR", "Parameter of the PARAM.3 record: see the TOUGH4 manual.", "real"));
            l.add(f(r, 70, 80, "AMRES", "Parameter of the PARAM.3 record: see the TOUGH4 manual.", "real"));
            return l;
        }
        if (idx == next + 1) {
            for (int i = 0; i < 4; i++) {
                l.add(f("PARAM.4", 20 * i, 20 * i + 20, "X(" + (i + 1) + ")", "Default initial condition: primary variable " + (i + 1) + " (its meaning depends on the EOS module, see MODDE).", "real (E20.14)"));
            }
            return l;
        }
        return null;
    }

    private static List<Field> eleme() {
        List<Field> l = new ArrayList<Field>();
        String r = "ELEME";
        l.add(f(r, 0, 5, "EL", "Name of the element (grid block). It must be unique; its length is set in MODDE (default 5).", "5 characters"));
        l.add(f(r, 5, 10, "NSEQ", "Number of additional elements with the same data and consecutive names.", "integer, default 0"));
        l.add(f(r, 10, 15, "NADD", "Increment of the numeric part of the name for the additional elements.", "integer, default 1"));
        l.add(f(r, 15, 20, "MA12", "Material (domain) of the element: a name defined in ROCKS.", "5 characters, it must exist in ROCKS"));
        l.add(f(r, 20, 30, "VOLX", "Volume of the element (m3). A very large value (1.0E50) gives a boundary with fixed conditions.", "real > 0"));
        l.add(f(r, 30, 40, "AHTX", "Interface area for the heat exchange with the confining beds (m2).", "real >= 0, default 0"));
        l.add(f(r, 40, 50, "PMX", "Permeability modifier of the element.", "real, default 1"));
        l.add(f(r, 50, 60, "X", "X coordinate of the center of the element (m).", "real"));
        l.add(f(r, 60, 70, "Y", "Y coordinate of the center of the element (m).", "real"));
        l.add(f(r, 70, 80, "Z", "Z coordinate (elevation) of the center of the element (m).", "real"));
        return l;
    }

    private static List<Field> conne() {
        List<Field> l = new ArrayList<Field>();
        String r = "CONNE";
        l.add(f(r, 0, 5, "EL1", "Name of the first element of the connection.", "5 characters, it must exist in ELEME"));
        l.add(f(r, 5, 10, "EL2", "Name of the second element of the connection.", "5 characters, it must exist in ELEME"));
        l.add(f(r, 10, 15, "NSEQ", "Number of additional connections generated in sequence.", "integer, default 0"));
        l.add(f(r, 15, 20, "NAD1", "Increment of the numeric part of the first name.", "integer"));
        l.add(f(r, 20, 25, "NAD2", "Increment of the numeric part of the second name.", "integer"));
        l.add(f(r, 25, 30, "ISOT", "Permeability direction (the permeability PER(ISOT) of ROCKS is used).", "1, 2 or 3"));
        l.add(f(r, 30, 40, "D1", "Distance from the center of the first element to the interface (m).", "real > 0"));
        l.add(f(r, 40, 50, "D2", "Distance from the center of the second element to the interface (m).", "real > 0"));
        l.add(f(r, 50, 60, "AREAX", "Area of the interface (m2).", "real > 0"));
        l.add(f(r, 60, 70, "BETAX", "Cosine of the angle between the line of the two centers and the vertical: 1.0 for a vertical connection with the second element below the first, 0 for a horizontal one.", "real from -1 to 1"));
        l.add(f(r, 70, 80, "SIGX", "Radiant emittance factor (radiative heat transfer).", "real, default 0"));
        return l;
    }

    private static boolean cont(int id) {
        return id == 12 || id == 41;
    }

    private static List<Field> rocks(List<String> lines, int idx) {
        List<Field> l = new ArrayList<Field>();
        int i = 0;
        while (i < lines.size()) {
            String s = lines.get(i);
            if (s.trim().isEmpty()) {
                return null;
            }
            int nad = Math.max(intAt(lines, i, 5, 10), 0);
            int irp = -1, icp = -1, a = i + 2, c = a + 1, end = i + 1 + Math.min(nad, 1);
            if (nad >= 2) {
                irp = intAt(lines, a, 0, 5);
                c = a + 1 + (cont(irp) ? 1 : 0);
                icp = intAt(lines, c, 0, 5);
                end = c + 1 + (cont(icp) ? 1 : 0);
            }
            if (idx < end) {
                if (idx == i) {
                    String r = "ROCKS.1";
                    l.add(f(r, 0, 5, "MAT", "Name of the material (domain). It is used in the MA12 field of ELEME.", "5 characters"));
                    l.add(f(r, 5, 10, "NAD", "Number of additional records of this material: 1 = compressibility, expansivity, dry conductivity; 2 = also relative permeability (IRP) and capillary pressure (ICP).", "0, 1 or 2"));
                    l.add(f(r, 10, 20, "DROK", "Density of the grains (kg/m3). A very large value (1.0E50) gives a boundary with constant temperature.", "real > 0"));
                    l.add(f(r, 20, 30, "POR", "Porosity.", "real from 0 to 1"));
                    l.add(f(r, 30, 40, "PER(1)", "Absolute permeability along the first direction (m2).", "real >= 0"));
                    l.add(f(r, 40, 50, "PER(2)", "Absolute permeability along the second direction (m2).", "real >= 0"));
                    l.add(f(r, 50, 60, "PER(3)", "Absolute permeability along the third (vertical) direction (m2).", "real >= 0"));
                    l.add(f(r, 60, 70, "CWET", "Heat conductivity of the saturated rock (W/m/C).", "real > 0"));
                    l.add(f(r, 70, 80, "SPHT", "Specific heat of the grains (J/kg/C).", "real > 0"));
                    return l;
                }
                if (idx == i + 1) {
                    String r = "ROCKS.1.1";
                    l.add(f(r, 0, 10, "COM", "Pore compressibility (1/Pa).", "real >= 0"));
                    l.add(f(r, 10, 20, "EXPAN", "Pore expansivity (1/C).", "real"));
                    l.add(f(r, 20, 30, "CDRY", "Heat conductivity of the dry rock (W/m/C); if zero CWET is used.", "real >= 0"));
                    l.add(f(r, 30, 40, "TORTX", "Tortuosity factor for the vapor diffusion.", "real"));
                    l.add(f(r, 40, 50, "GK", "Klinkenberg parameter (1/Pa).", "real"));
                    l.add(f(r, 50, 60, "XKD3", "Parameter of the additional record: see the TOUGH4 manual (ROCKS.1.1).", "real"));
                    l.add(f(r, 60, 70, "XKD4", "Parameter of the additional record: see the TOUGH4 manual (ROCKS.1.1).", "real"));
                    return l;
                }
                if (idx == a) {
                    return rp("ROCKS.1.2", true, irp, 0);
                }
                if (cont(irp) && idx == a + 1) {
                    return rp("ROCKS.1.2.1", true, irp, 1);
                }
                if (idx == c) {
                    return rp("ROCKS.1.3", false, icp, 0);
                }
                if (cont(icp) && idx == c + 1) {
                    return rp("ROCKS.1.3.1", false, icp, 1);
                }
                return null;
            }
            if (irp == 40 && icp == 40) {
                return null;//tables of saturation: not described
            }
            i = end;
        }
        return null;
    }

    private static int intAt(List<String> lines, int i, int a, int b) {
        if (i < 0 || i >= lines.size()) {
            return -1;
        }
        try {
            return Integer.parseInt(EditT4Frame.get(lines.get(i), a, b));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Record with a function number (IRP or ICP) and its parameters. cont = 0 first record, 1 continuation (parameters from 8 on). */
    private static List<Field> rp(String rec, boolean relperm, int id, int cont) {
        List<Field> l = new ArrayList<Field>();
        String fn = relperm ? "IRP" : "ICP";
        String pn = relperm ? "RP" : "CP";
        if (cont == 0) {
            T4Curves.Func fu = (relperm ? T4Curves.IRP : T4Curves.ICP).get(id);
            l.add(f(rec, 0, 5, fn, (relperm ? "Function of the relative permeability" : "Function of the capillary pressure") + (fu == null ? "." : ": " + fu.name + ". " + fu.desc),
                    "integer: see the " + (relperm ? "relative permeability" : "capillary pressure") + " functions of the manual (Appendix " + (relperm ? "A" : "B") + ")"));
        }
        for (int i = 0; i < 7; i++) {
            int n = i + 1 + (cont == 1 ? 7 : 0);
            String d = "Parameter " + n + " of the function.";
            T4Curves.Func fu = (relperm ? T4Curves.IRP : T4Curves.ICP).get(id);
            if (fu != null) {
                for (int k = 0; k < fu.index.size(); k++) {
                    if (fu.index.get(k) == n - 1) {
                        d = fu.pname.get(k) + ": " + fu.pdesc.get(k);
                    }
                }
            }
            l.add(f(rec, 10 + 10 * i, 20 + 10 * i, pn + "(" + n + ")", d, "real; the values depend on the function"));
        }
        return l;
    }

    private static List<Field> rpcap(List<String> lines, int idx) {
        if (idx > 1) {
            return null;
        }
        int id = intAt(lines, idx, 0, 5);
        return rp(idx == 0 ? "RPCAP.1" : "RPCAP.2", idx == 0, id, 0);
    }

    private static List<Field> times(int idx) {
        List<Field> l = new ArrayList<Field>();
        if (idx == 0) {
            l.add(f("TIMES.1", 0, 5, "ITI", "Number of times listed in the following records.", "integer >= 0"));
            l.add(f("TIMES.1", 5, 10, "ITE", "Total number of printout times.", "integer >= ITI, max 100; default ITI"));
            l.add(f("TIMES.1", 10, 20, "DELAF", "Maximum time step after all the prescribed times.", "real, default infinite"));
            l.add(f("TIMES.1", 20, 30, "TINTER", "Time increment for the times with index from ITI to ITE.", "real > 0"));
        } else {
            tens(l, "TIMES.2", 0, 8, "TIS", "Printout time (s).", "real, in ascending order, 8 per record");
        }
        return l;
    }

    private static List<Field> multi(int idx) {
        List<Field> l = new ArrayList<Field>();
        if (idx != 0) {
            return null;
        }
        String r = "MULTI.1";
        l.add(f(r, 0, 5, "NK", "Number of mass components.", "integer, e.g. 2 for water and air, 3 for water, air and heat-carrying..."));
        l.add(f(r, 5, 10, "NEQ", "Number of equations per element. Not used any more in TOUGH4.", "integer"));
        l.add(f(r, 10, 15, "NPH", "Number of phases that can be present. Not used any more.", "integer"));
        l.add(f(r, 15, 20, "NB", "Number of secondary parameters. Not used any more.", "integer"));
        l.add(f(r, 20, 25, "NKIN", "Number of mass components in the INCON data.", "integer, default NK"));
        return l;
    }

    private static List<Field> selec(int idx) {
        List<Field> l = new ArrayList<Field>();
        if (idx == 0) {
            for (int i = 0; i < 16; i++) {
                l.add(f("SELEC.1", 5 * i, 5 * i + 5, "IE(" + (i + 1) + ")", i == 0 ? "Number of additional records with the real parameters FE (8 per record)."
                        : "Integer option of the EOS module (see the manual of the module).", "integer"));
            }
        } else {
            for (int i = 0; i < 8; i++) {
                int n = 8 * (idx - 1) + i + 1;
                l.add(f("SELEC." + (idx + 1), 10 * i, 10 * i + 10, "FE(" + n + ")", "Real parameter of the EOS module (see the manual of the module).", "real"));
            }
        }
        return l;
    }

    private static List<Field> incon(List<String> lines, int idx) {
        List<Field> l = new ArrayList<Field>();
        int first = 0;
        while (first < lines.size() && lines.get(first).trim().isEmpty()) {
            first++;
        }
        if (idx < first) {
            return null;
        }
        if ((idx - first) % 2 == 0) {
            String r = "INCON.1";
            l.add(f(r, 0, 5, "EL", "Name of the element.", "5 characters, it must exist in ELEME"));
            l.add(f(r, 5, 10, "NSEQ", "Number of additional elements with the same data.", "integer, default 0"));
            l.add(f(r, 10, 15, "NADD", "Increment of the numeric part of the name.", "integer"));
            l.add(f(r, 15, 30, "PORX", "Porosity of the element; if negative the porosity of ROCKS is used.", "real"));
        } else {
            for (int i = 0; i < 4; i++) {
                l.add(f("INCON.2", 20 * i, 20 * i + 20, "X(" + (i + 1) + ")", "Initial value of the primary variable " + (i + 1) + " (see MODDE for the meaning).", "real (E20.14)"));
            }
        }
        return l;
    }

    private static List<Field> gener(List<String> lines, int idx) {
        List<Field> l = new ArrayList<Field>();
        int i = 0;
        while (i < lines.size() && i <= idx) {
            if (lines.get(i).trim().isEmpty()) {
                return null;
            }
            int ltab = Math.max(intAt(lines, i, 25, 30), 0);
            boolean enth = !EditT4Frame.get(lines.get(i), 39, 40).isEmpty();
            int rows = ltab > 1 ? ((ltab + 3) / 4) * (enth ? 3 : 2) : 0;
            if (idx == i) {
                String r = "GENER.1";
                l.add(f(r, 0, 5, "EL", "Element where the source is.", "5 characters, it must exist in ELEME"));
                l.add(f(r, 5, 10, "SL", "Name of the source.", "5 characters"));
                l.add(f(r, 10, 15, "NSEQ", "Number of additional sources.", "integer"));
                l.add(f(r, 15, 20, "NADD", "Increment of the numeric part of the element name.", "integer"));
                l.add(f(r, 20, 25, "NADS", "Increment of the numeric part of the source name.", "integer"));
                l.add(f(r, 25, 30, "LTAB", "Number of points of the table of rate versus time (0 or 1 = constant rate).", "integer"));
                l.add(f(r, 35, 39, "TYPE", "Type of the source: COM1 (component 1), COM2..., HEAT, MASS (produced mass), DELV (deliverability), WATE...", "4 characters"));
                l.add(f(r, 39, 40, "ITAB", "If not blank a table of specific enthalpy versus time follows.", "1 character"));
                l.add(f(r, 40, 50, "GX", "Generation rate: positive = injection, negative = production (kg/s or W for HEAT).", "real"));
                l.add(f(r, 50, 60, "EX", "Specific enthalpy of the injected fluid (J/kg).", "real"));
                l.add(f(r, 60, 70, "HG", "Wellbore pressure for the DELV type; thickness for MASS.", "real"));
                return l;
            }
            if (idx > i && idx <= i + rows) {
                int k = (idx - i - 1) / ((ltab + 3) / 4);
                String w = k == 0 ? "times (s)" : k == 1 ? "rates" : "enthalpies (J/kg)";
                for (int j = 0; j < 4; j++) {
                    l.add(f("GENER.2", 14 * j, 14 * j + 14, "Table " + w, "Value of the table of " + w + ", 4 per record (E14.7).", "real"));
                }
                return l;
            }
            i += 1 + rows;
        }
        return null;
    }

    private static List<Field> names(String rec, int count, String[] nm, String[] ds) {
        List<Field> l = new ArrayList<Field>();
        for (int i = 0; i < count; i++) {
            l.add(f(rec, 5 * i, 5 * i + 5, nm[i], ds[i], "5 characters"));
        }
        return l;
    }

    // ------------------------------------------------------------------ free format
    private static List<Field> solvr() {
        List<Field> l = new ArrayList<Field>();
        String r = "SOLVR";
        l.add(f(r, 0, 1, "MatrixSolver", "Library of the linear solver: 1 AMGCL, 2 PETSC, 3 FASP, 4 VIENNACL, 5 TRILINOS, 6 AMGX, 7 ROCALUTION (8 = TOUGH series solver, not used).", "1 to 7 (or the name)"));
        l.add(f(r, 0, 1, "SolvingMethod", "Iterative method: GM = GMRES, BC = BiCGSTAB.", "GM or BC"));
        l.add(f(r, 0, 1, "PCM", "Preconditioner: JA Jacobi, IL ILU, AS additive Schwarz, DC domain decomposition, AM algebraic multigrid, CP AMG-CPR (AMGCL and FASP only), DR CPR-DRS (AMGCL only).", "JA, IL, AS, DC, AM, CP, DR"));
        l.add(f(r, 0, 1, "RITMAX", "Not used.", "leave blank"));
        l.add(f(r, 0, 1, "CLOSUR", "Convergence criterion of the linear solver.", "1.0E-12 to 1.0E-6, default 1.0E-6"));
        l.add(f(r, 0, 1, "MaxNumIter", "Maximum number of iterations of the linear solver.", "integer, e.g. 200"));
        return l;
    }

    private static List<Field> modde(int idx) {
        List<Field> l = new ArrayList<Field>();
        if (idx == 0) {
            l.add(f("MODDE.1", 0, 1, "Module", "Module of the equation of state (EOS1, EOS3, EOS4, EOS7, EOS9, ECO2, ECO2N, TMVOC, EWASG...).", "name of the module"));
            l.add(f("MODDE.1", 0, 1, "IC type", "Type of initial conditions; blank = default.", "blank or as in the manual"));
            l.add(f("MODDE.1", 0, 1, "Cubic EOS", "Cubic equation of state (EOS7 and EWASG only).", "PR, RK or SRK"));
        } else if (idx == 1) {
            l.add(f("MODDE.2", 0, 1, "Name length", "Number of characters of the element names.", "integer from 3 to 10, default 5"));
        } else if (idx == 2) {
            String[] n = {"Non-isothermal", "Diffusion", "Brine / salt / second water", "Wellbore model", "Two-phase ECO2"};
            for (String s : n) {
                l.add(f("MODDE.3", 0, 1, s, "Switch: 1 = the option is active, 0 = not active.", "0 or 1"));
            }
        } else {
            return null;
        }
        return l;
    }

    // ------------------------------------------------------------------ public interface
    private static boolean freeFormat(String kw, String line) {
        if (line.indexOf(',') >= 0) {
            return true;
        }
        return kw.equals("SOLVR") || kw.equals("MODDE");
    }

    /**
     * Field under the position (line idx of the block, column col).
     *
     * @param kw keyword of the block, lines the data lines of the block (the keyword line is not included)
     * @return the field, or null if the line has no data
     */
    public static Field at(String kw, List<String> lines, int idx, int col, boolean[] fixedOut) {
        if (idx < 0 || idx >= lines.size()) {
            return null;
        }
        String line = lines.get(idx);
        if (line.startsWith("//")) {
            return f(kw, 0, line.length(), "Comment", "Lines that start with // are comments.", "any text");
        }
        if (line.trim().isEmpty() && !kw.equals("TITLE")) {
            return null;
        }
        List<Field> rec = record(kw, lines, idx);
        boolean free = freeFormat(kw, line) && !kw.equals("TITLE");
        if (rec == null) {
            if (free) {
                return tokenAt(line, col, null, kw, fixedOut);
            }
            //unknown record: fields of 10 characters
            int a = (col / 10) * 10;
            fixedOut[0] = true;
            return f(kw, a, a + 10, "Field " + (col / 10 + 1), "Field of 10 characters. See the TOUGH4 manual (keyword " + kw.trim() + ") for its meaning.", "");
        }
        if (free) {
            return tokenAt(line, col, rec, kw, fixedOut);
        }
        fixedOut[0] = true;
        for (Field x : rec) {
            if (col >= x.from && col < x.to) {
                return x;
            }
        }
        //between fields (unused columns) or beyond the last field
        int next = -1;
        int last = 0;
        for (Field x : rec) {
            last = Math.max(last, x.to);
            if (x.from > col && (next < 0 || x.from < next)) {
                next = x.from;
            }
        }
        if (next > 0) {
            int from = 0;
            for (Field x : rec) {
                if (x.to <= col) {
                    from = Math.max(from, x.to);
                }
            }
            return f(kw, from, next, "Not used", "These columns are not used in this record.", "leave blank");
        }
        return f(kw, last, Math.max(last + 1, col + 1), "Outside the fields", "These columns are beyond the data of this record.", "");
    }

    private static List<Field> record(String kw, List<String> lines, int idx) {
        String k = kw.trim();
        if (k.equals("TITLE")) {
            return title();
        }
        if (k.equals("PARAM")) {
            return param(lines, idx);
        }
        if (k.equals("ELEME")) {
            return eleme();
        }
        if (k.equals("CONNE")) {
            return conne();
        }
        if (k.equals("ROCKS")) {
            return rocks(lines, idx);
        }
        if (k.equals("RPCAP")) {
            return rpcap(lines, idx);
        }
        if (k.equals("TIMES")) {
            return times(idx);
        }
        if (k.equals("MULTI")) {
            return multi(idx);
        }
        if (k.equals("SELEC")) {
            return selec(idx);
        }
        if (k.equals("INCON")) {
            return incon(lines, idx);
        }
        if (k.equals("GENER")) {
            return gener(lines, idx);
        }
        if (k.equals("SOLVR")) {
            return solvr();
        }
        if (k.equals("MODDE")) {
            return modde(idx);
        }
        if (k.equals("FOFT")) {
            return names("FOFT", 1, new String[]{"EL"}, new String[]{"Name of the element whose time series is written."});
        }
        if (k.equals("COFT")) {
            return names("COFT", 2, new String[]{"EL1", "EL2"}, new String[]{"First element of the connection.", "Second element of the connection."});
        }
        if (k.equals("GOFT")) {
            return names("GOFT", 2, new String[]{"EL", "SL"}, new String[]{"Element of the source.", "Name of the source."});
        }
        return null;
    }

    /** Token under the column in a free-format line (separated by commas, or by blanks if there is no comma). */
    private static Field tokenAt(String line, int col, List<Field> rec, String kw, boolean[] fixedOut) {
        fixedOut[0] = false;
        boolean comma = line.indexOf(',') >= 0;
        List<int[]> tok = new ArrayList<int[]>();
        int n = line.length();
        if (comma) {
            int s = 0;
            for (int i = 0; i <= n; i++) {
                if (i == n || line.charAt(i) == ',') {
                    tok.add(new int[]{s, i});
                    s = i + 1;
                }
            }
        } else {
            int i = 0;
            while (i < n) {
                while (i < n && Character.isWhitespace(line.charAt(i))) {
                    i++;
                }
                int s = i;
                while (i < n && !Character.isWhitespace(line.charAt(i))) {
                    i++;
                }
                if (i > s) {
                    tok.add(new int[]{s, i});
                }
            }
        }
        int k = tok.size() - 1;
        for (int i = 0; i < tok.size(); i++) {
            if (col <= tok.get(i)[1]) {
                k = i;
                break;
            }
        }
        if (k < 0) {
            return null;
        }
        int[] t = tok.get(k).clone();
        while (t[0] < t[1] - 1 && Character.isWhitespace(line.charAt(t[0]))) {
            t[0]++;
        }
        int to = Math.max(t[1], t[0] + 1);
        if (rec != null && k < rec.size()) {
            return rec.get(k).moved(t[0], to);
        }
        return f(kw, t[0], to, "Item " + (k + 1), "Value " + (k + 1) + " of the free-format record. See the TOUGH4 manual (keyword " + kw.trim() + ").", "");
    }
}
