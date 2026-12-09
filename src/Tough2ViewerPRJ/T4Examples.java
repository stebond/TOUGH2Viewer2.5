package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Ready-made examples of the data blocks of a TOUGH4 input file (taken from the example problems of TOUGH4)
 * and, for every block, what has to be adapted to the model.
 */
public final class T4Examples {

    /** One example: where it comes from and its lines (without the keyword line). */
    public static final class Example {

        public final String source;
        public final String[] lines;

        Example(String source, String[] lines) {
            this.source = source;
            this.lines = lines;
        }
    }

    private static final Map<String, List<Example>> EX = new HashMap<String, List<Example>>();
    private static final Map<String, String> MODIFY = new HashMap<String, String>();

    private T4Examples() {
    }

    private static void add(String kw, String source, String... lines) {
        List<Example> l = EX.get(kw);
        if (l == null) {
            l = new ArrayList<Example>();
            EX.put(kw, l);
        }
        l.add(new Example(source, lines));
    }

    static {
        add("MODDE", "Generic example (TOUGH4 test problems)", "EOS3, EOS3,                 // module name of the simulation, module of the initial conditions", "5                               // length of the gridblock name", "true, false, false             // nonisothermal, accounting_for_diffusion, brine");
        add("MULTI", "Generic example (TOUGH4 test problems)", "    3    3    3    6");
        add("SELEC", "Generic example (TOUGH4 test problems)", "    1              0                             0    0    0    0    0    0    1", "        .8   .8");
        add("ROCKS", "Generic example (TOUGH4 test problems)", "POMED          2600.       .10    1.e-13    1.e-13    1.e-13       2.0    1000.0", "");
        add("RPCAP", "Generic example (TOUGH4 test problems)", "    3            .30       .05", "    1                       1.");
        add("START", "Generic example (TOUGH4 test problems)", "----*----1 MOP: 123456789*123456789*1234 ---*----5----*----6----*----7----*----8");
        add("PARAM", "Generic example (TOUGH4 test problems)", "   2   4       1100 30 000000000711", "                           -1.          ", "      1.E2      5.E3", "", "               45.E5                  .5                250.");
        add("TIMES", "Generic example (TOUGH4 test problems)", "    1    3                2.E3", "      1.E3");
        add("OUTPU", "Generic example (TOUGH4 test problems)", "    4", "PRESSURE", "TEMPERATURE", "SATURATION              2", "MASS FRACTION           1    1");
        add("SOLVR", "Generic example (TOUGH4 test problems)", "AMGCL, GM, CP, , 1.0e-6, 200");
        add("DIFFU", "Generic example (TOUGH4 test problems)", "   2.13e-5     0.e-8", "   2.13e-5     0.e-8", "");
        add("ELEME", "Generic example (TOUGH4 test problems)", "F   1    9    1TRANS     1.0e1", "SHO 1    9    1SHOME       10.", "");
        add("CONNE", "Generic example (TOUGH4 test problems)", "F   1F   2                   1        5.        5.        1.", "F   3F   4                   1        5.        5.        1.", "");
        add("INCON", "Generic example (TOUGH4 test problems)", "F   1", "                1.E5                 20.                  1.", "F   2", "                1.E6                170.                  0.", "");
        add("INDOM", "Generic example (TOUGH4 test problems)", "RocF1", " 0.2914791867980E+08 0.0000000000000E+00 1.0000000000000E+00 0.1521650000000E+03", "RocM1", " 0.2914791867980E+08 0.0000000000000E+00 0.0000000000000E+00 0.1521650000000E+03", "");
        add("GENER", "Generic example (TOUGH4 test problems)", "F   7AIR 1                         AIR       5.E-3   9.882E4", "F   8WEL 1                         MASS    -1.5E-2", "F   9HOT 1                         HEAT       2.E6", "");
        add("FOFT ", "Generic example (TOUGH4 test problems)", "F   1", "F   7", "");
        add("GOFT ", "Generic example (TOUGH4 test problems)", "SHO 9P   9", "F   8WEL 1", "");
        add("COFT ", "Generic example (TOUGH4 test problems)", "F   1F   2", "");
        add("GASES", "Generic example (TOUGH4 test problems)", "1", "AIR");
        add("TRACR", "Generic example (TOUGH4 test problems)", "2, 2", "tr1, 200.0,1.0e9,,,", "tr2, 150.0,1.0e50,0.001,0,1");
        add("ENDCY", "Generic example (TOUGH4 test problems)");
        add("ENDFI", "Generic example (TOUGH4 test problems)");
        //alternatives of MODDE and RPCAP for other EOS modules
        add("MODDE", "EOS1 - Problem 1, case demonstration", "EOS1,EOS1,                     // module name of the simulation, module of the initial conditions",
                "5                              // length of the gridblock name", "true, false, false             // nonisothermal, accounting_for_diffusion, brine");
        add("MODDE", "EOS4 - Problem 2, heat pipe in cylindrical geometry", "EOS4,EOS4  , PR                 // module name of the simulation, module of the initial conditions, PR cubic EOS",
                "5                               // length of the gridblock name", "true, false, false             // nonisothermal, accounting_for_diffusion, brine");
        add("MODDE", "EOS6 - Problem 1, validation with EOS2", "EOS6, , PR                    // module name of the simulation, initial conditions (default), PR cubic EOS",
                "5                               // length of the gridblock name", "true, false, false             // nonisothermal, accounting_for_diffusion, brine");
        add("MODDE", "EOS7 - Problem 1, multiphase and nonisothermal", "EOS7, EOS7, pr                    // module name of the simulation, module of the initial conditions, PR cubic EOS",
                "5                               // length of the gridblock name", "true, false, true");
        add("MODDE", "EWASG - Problem 1, brine density calculation", "EWASG, EWASG,                     // module name of the simulation, module of the initial conditions",
                "5                               // length of the gridblock name", "false, false, true 	            // nonisothermal, accounting_for_diffusion, brine");
        add("MODDE", "ECO2 - Problem 1, initialization options", "ECO2, ECO2N,                       // module name of the simulation, module of the initial conditions",
                "5                                 // length of the gridblock name", "true, false, true, false, false   // nonisothermal, accounting_for_diffusion, brine, wellbore, 5th switch");
        add("RPCAP", "EOS4 - Problem 1 (IRP 3 Corey, ICP 1 linear)", "    3            .30       .05", "    1           1.E8        .2        1.");
        add("RPCAP", "EOS7 - Problem 1 (IRP 1 linear, ICP 1 linear)", "    1            .30       .05        1.        1.", "    1           5.e5       .20        1.");
        add("RPCAP", "TMVOC - Problem 2, Buckley-Leverett (IRP 36, ICP 8)", "   36", "    8");

        MODIFY.put("MODDE", "Module name of your EOS (first value), module of the initial conditions, length of the gridblock names (it must be the one of the names in ELEME) and the true/false switches (nonisothermal, diffusion, brine...).");
        MODIFY.put("MULTI", "Only NKIN matters: set it if the INCON data have a number of components different from NK.");
        MODIFY.put("SELEC", "IE(1-16) and the real values that follow: they depend on the EOS module (see the manual page of your module).");
        MODIFY.put("ROCKS", "The material names (they must be the ones used in ELEME and INDOM), density, porosity, the three permeabilities (m2), wet conductivity and specific heat.");
        MODIFY.put("RPCAP", "The relative permeability function and its parameters, and the capillary pressure function and its parameters, for your material. Use the curves of this form to check them.");
        MODIFY.put("START", "Nothing: it is only a marker. Add it if the initial conditions have to be read from ELEME/INCON.");
        MODIFY.put("PARAM", "Maximum number of time steps and of iterations, printout frequency, simulation time, initial and maximum time step, and the initial values of the primary variables that depend on the EOS.");
        MODIFY.put("TIMES", "The times (s) at which the results are printed and the way they are given.");
        MODIFY.put("OUTPU", "Which variables are printed: names and, where needed, the indexes of the components or of the phases.");
        MODIFY.put("SOLVR", "Solver library and preconditioner that your TOUGH4 build supports, convergence criterion and maximum iterations.");
        MODIFY.put("DIFFU", "Diffusion coefficients (m2/s) of every component in the gas and in the liquid phase: one row per component.");
        MODIFY.put("ELEME", "Names of the elements (their length is the one set in MODDE), the material of each element and its volume (m3); coordinates if you use them.");
        MODIFY.put("CONNE", "Names of the two elements of each connection, the distances from the interface (m), the interface area (m2) and the direction index.");
        MODIFY.put("INCON", "Names of the elements and the primary variables of your EOS (pressure, temperature, saturation, mass fractions...).");
        MODIFY.put("INDOM", "Names of the materials (as in ROCKS) and the primary variables of your EOS that they get as initial conditions.");
        MODIFY.put("GENER", "Names of the elements and of the sources, type (MASS, HEAT, COM1...) and rate: they must exist in the model.");
        MODIFY.put("FOFT ", "Names of the elements to monitor: they must exist in ELEME.");
        MODIFY.put("GOFT ", "Names of the sources to monitor: they must exist in GENER.");
        MODIFY.put("COFT ", "Names of the connections to monitor (two element names): they must exist in CONNE.");
        MODIFY.put("GASES", "Number of gases and their names.");
        MODIFY.put("TRACR", "Number of tracers and, for each, the name and its properties.");
    }

    /** Examples of the block, or an empty list. */
    public static List<Example> list(String keyword) {
        List<Example> l = EX.get(keyword);
        return l == null ? new ArrayList<Example>() : new ArrayList<Example>(l);
    }

    /** What the user has to adapt in the block. */
    public static String modify(String keyword) {
        String m = MODIFY.get(keyword);
        return m == null ? "Adapt the values to your model: see the manual page of this keyword." : m;
    }

    /** Lines of the first example of the block (without the keyword line), or null if there is no example. */
    public static String[] get(String keyword) {
        List<Example> l = EX.get(keyword);
        return l == null ? null : l.get(0).lines.clone();
    }
}
