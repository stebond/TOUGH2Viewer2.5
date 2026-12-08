package Tough2ViewerPRJ;

import java.util.HashMap;
import java.util.Map;

/**
 * Ready-made examples of the data blocks of a TOUGH4 input file (taken from the example problems of TOUGH4).
 * They are examples of the format: the values must be adapted to the model.
 */
public final class T4Examples {

    private static final Map<String, String[]> EX = new HashMap<String, String[]>();

    private T4Examples() {
    }

    static {
        EX.put("MODDE", new String[]{"EOS3, EOS3,                 // module name of the simulation, module of the initial conditions", "5                               // length of the gridblock name", "true, false, false             // nonisothermal, accounting_for_diffusion, brine"});
        EX.put("MULTI", new String[]{"    3    3    3    6"});
        EX.put("SELEC", new String[]{"    1              0                             0    0    0    0    0    0    1", "        .8   .8"});
        EX.put("ROCKS", new String[]{"POMED          2600.       .10    1.e-13    1.e-13    1.e-13       2.0    1000.0", ""});
        EX.put("RPCAP", new String[]{"    3            .30       .05", "    1                       1."});
        EX.put("START", new String[]{"----*----1 MOP: 123456789*123456789*1234 ---*----5----*----6----*----7----*----8"});
        EX.put("PARAM", new String[]{"   2   4       1100 30 000000000711", "                           -1.          ", "      1.E2      5.E3", "", "               45.E5                  .5                250."});
        EX.put("TIMES", new String[]{"    1    3                2.E3", "      1.E3"});
        EX.put("OUTPU", new String[]{"    4", "PRESSURE", "TEMPERATURE", "SATURATION              2", "MASS FRACTION           1    1"});
        EX.put("SOLVR", new String[]{"AMGCL, GM, CP, , 1.0e-6, 200"});
        EX.put("DIFFU", new String[]{"   2.13e-5     0.e-8", "   2.13e-5     0.e-8", ""});
        EX.put("ELEME", new String[]{"F   1    9    1TRANS     1.0e1", "SHO 1    9    1SHOME       10.", ""});
        EX.put("CONNE", new String[]{"F   1F   2                   1        5.        5.        1.", "F   3F   4                   1        5.        5.        1.", ""});
        EX.put("INCON", new String[]{"F   1", "                1.E5                 20.                  1.", "F   2", "                1.E6                170.                  0.", ""});
        EX.put("INDOM", new String[]{"RocF1", " 0.2914791867980E+08 0.0000000000000E+00 1.0000000000000E+00 0.1521650000000E+03", "RocM1", " 0.2914791867980E+08 0.0000000000000E+00 0.0000000000000E+00 0.1521650000000E+03", ""});
        EX.put("GENER", new String[]{"F   7AIR 1                         AIR       5.E-3   9.882E4", "F   8WEL 1                         MASS    -1.5E-2", "F   9HOT 1                         HEAT       2.E6", ""});
        EX.put("FOFT ", new String[]{"F   1", "F   7", ""});
        EX.put("GOFT ", new String[]{"SHO 9P   9", "F   8WEL 1", ""});
        EX.put("COFT ", new String[]{"F   1F   2", ""});
        EX.put("GASES", new String[]{"1", "AIR"});
        EX.put("TRACR", new String[]{"2, 2", "tr1, 200.0,1.0e9,,,", "tr2, 150.0,1.0e50,0.001,0,1"});
        EX.put("ENDCY", new String[]{});
        EX.put("ENDFI", new String[]{});
    }

    /** Lines of the example of the block (without the keyword line), or null if there is no example. */
    public static String[] get(String keyword) {
        String[] e = EX.get(keyword);
        return e == null ? null : e.clone();
    }
}
