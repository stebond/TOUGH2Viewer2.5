package Tough2ViewerPRJ;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Relative permeability (IRP) and capillary pressure (ICP) functions of TOUGH4
 * (TOUGH4 user manual, Appendix A and Appendix B): description of the parameters and calculation of the curves
 * for two-phase conditions (liquid and gas, Sl + Sg = 1).
 */
public final class T4Curves {

    private T4Curves() {
    }

    /** Description of one function (IRP or ICP). */
    public static class Func {

        public final int id;
        public final String name;
        public final String desc;
        public final boolean drawable;
        public final boolean threePhase;
        /** Index (0-based) of the parameter in the RP or CP array. */
        public final List<Integer> index = new ArrayList<Integer>();
        public final List<String> pname = new ArrayList<String>();
        public final List<String> pdesc = new ArrayList<String>();
        /** Typical values, in the same order as the parameters (empty if none). */
        public final List<String> defaults = new ArrayList<String>();

        Func(int id, String name, String desc, boolean drawable, boolean threePhase) {
            this.id = id;
            this.name = name;
            this.desc = desc;
            this.drawable = drawable;
            this.threePhase = threePhase;
        }

        Func p(int idx1, String name, String d) {
            index.add(idx1 - 1);
            pname.add(name);
            pdesc.add(d);
            return this;
        }

        Func generic(int n, String prefix) {
            for (int i = 1; i <= n; i++) {
                p(i, prefix + "(" + i + ")", "See the TOUGH4 manual");
            }
            return this;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    public static final Map<Integer, Func> IRP = new LinkedHashMap<Integer, Func>();
    public static final Map<Integer, Func> ICP = new LinkedHashMap<Integer, Func>();

    private static Func irp(int id, String name, String desc, boolean draw, boolean three) {
        Func f = new Func(id, name, desc, draw, three);
        IRP.put(id, f);
        return f;
    }

    private static Func icp(int id, String name, String desc, boolean draw, boolean three) {
        Func f = new Func(id, name, desc, draw, three);
        ICP.put(id, f);
        return f;
    }

    static {
        irp(1, "Linear function", "Liquid and gas relative permeabilities increase linearly between a minimum and a maximum saturation.", true, false)
                .p(1, "RP(1)", "Minimum liquid saturation (krl = 0 below)").p(2, "RP(2)", "Minimum gas saturation (krg = 0 below)")
                .p(3, "RP(3)", "Maximum liquid saturation (krl = 1 above); > RP(1)").p(4, "RP(4)", "Maximum gas saturation (krg = 1 above); > RP(2)");
        irp(2, "Power function", "krl = Sl^RP(1) and krg = 1.", true, false)
                .p(1, "RP(1)", "Exponent applied to the liquid saturation");
        irp(3, "Corey's curves", "Corey (1954): krl = S^4, krg = (1 - S)^2 (1 - S^2), with S = (Sl - Slr) / (1 - Slr - Sgr).", true, false)
                .p(1, "RP(1) = Slr", "Residual liquid saturation").p(2, "RP(2) = Sgr", "Residual gas saturation (RP(1) + RP(2) < 1)");
        irp(4, "Grant's curve", "Grant (1977): krl = S^4 and krg = 1 - krl, with S = (Sl - Slr) / (1 - Slr - Sgr).", true, false)
                .p(1, "RP(1) = Slr", "Residual liquid saturation").p(2, "RP(2) = Sgr", "Residual gas saturation (RP(1) + RP(2) < 1)");
        irp(5, "Perfectly mobile", "krl = krg = 1 for every saturation.", true, false);
        irp(6, "Fatt and Klikoff function", "Fatt and Klikoff (1959): krl = S*^3 and krg = (1 - S*)^3, with S* = (Sl - Slr) / (1 - Slr).", true, false)
                .p(1, "RP(1) = Slr", "Residual liquid saturation (< 1)");
        irp(7, "van Genuchten-Mualem model", "Mualem-van Genuchten liquid relative permeability. Gas: krg = 1 - krl if Sgr = 0, otherwise Corey's curve.", true, false)
                .p(1, "RP(1) = lambda", "van Genuchten m = 1 - 1/n").p(2, "RP(2) = Slr", "Residual liquid saturation")
                .p(3, "RP(3) = Sls", "Maximum liquid saturation").p(4, "RP(4) = Sgr", "Residual gas saturation");
        irp(8, "Verma function", "Verma et al. (1985), steam-water flow in unconsolidated sand: krl = S*^3, krg = A + B S* + C S*^2, with S* = (Sl - Slr) / (Sls - Slr). "
                + "The formula is the one of the TOUGH2 manual (the TOUGH4 page lists only the parameters).", true, false)
                .p(1, "RP(1) = Slr", "Residual liquid saturation (0.2 in the original paper)").p(2, "RP(2) = Sls", "Maximum liquid saturation (0.895)")
                .p(3, "RP(3) = A", "Coefficient A (1.259)").p(4, "RP(4) = B", "Coefficient B (-1.7615)").p(5, "RP(5) = C", "Coefficient C (0.5089)");
        irp(10, "Modified Brooks-Corey model", "Use it together with ICP = 10 (lambda is CP(1) of the capillary pressure function). "
                + "krl = Se^((2+3 lambda)/lambda); krg = (1 - Se)^2 (1 - Se^((2+lambda)/lambda)) if RP(3) = 0, otherwise krg = 1 - krl.", true, false)
                .p(1, "RP(1) = Slrk", "Residual liquid saturation").p(2, "RP(2) = Sgr", "Residual gas saturation")
                .p(3, "RP(3)", "0: krg with the Brooks-Corey equation; not 0: krg = 1 - krl");
        irp(11, "Modified van Genuchten model", "Use it together with ICP = 11 (Active Fracture Model). The curve is not drawn: the manual page does not give the complete formula.", false, false)
                .p(1, "RP(1)", "If negative it is used for krg, its absolute value for krl").p(2, "RP(2)", "If negative it is used for krl, its absolute value for krg")
                .p(3, "RP(3)", "0: krg from the van Genuchten equation; not 0: krg = 1 - krl").p(4, "RP(4)", "Default 1/2")
                .p(5, "RP(5)", "Linear function between two values and 1.0").p(6, "RP(6)", "Fracture-matrix interaction reduction factor (Active Fracture Model)")
                .p(7, "RP(7) = zeta", "Default 1/3");
        irp(12, "Regular hysteresis", "Hysteretic van Genuchten model (Parker and Lenhard 1987, Doughty 2013). Use it together with ICP = 12. The curve depends on the history of the saturation, so it is not drawn.", false, false)
                .p(1, "RP(1)", "van Genuchten m of the liquid").p(2, "RP(2) = Slr", "Saturation below which the curve stays on the primary drainage branch")
                .p(3, "RP(3) = Sgrmax", "Maximum residual gas saturation (0 = no hysteresis)").p(4, "RP(4) = gamma", "Typically 0.33 - 0.50")
                .p(5, "RP(5) = krgmax", "Maximum gas relative permeability").p(6, "RP(6)", "Extension of krg below Slr")
                .p(7, "RP(7)", "Fraction of S* where krl leaves the van Genuchten curve (0.95 - 0.97)").p(8, "RP(8)", "Fraction of Slr where the linear and cubic parts join")
                .p(9, "RP(9)", "0: hysteresis of krl on; 1: krl on the primary drainage branch").p(10, "RP(10) = m_gas", "van Genuchten m of the gas (0 = RP(1))");
        irp(13, "Simple hysteresis", "Simple hysteresis model. The curve depends on the history of the saturation, so it is not drawn.", false, false).generic(10, "RP");
        irp(31, "Three phase perfectly mobile", "Three-phase function (TMVOC, ECO2). Not drawn.", false, true);
        irp(32, "Modified Stone's first 3-phase method", "Three-phase function (TMVOC, ECO2). Not drawn.", false, true).generic(10, "RP");
        irp(33, "Three-phase Parker's function", "Three-phase function (TMVOC, ECO2). Not drawn.", false, true).generic(10, "RP");
        irp(34, "Alternative Stone 3-phase", "Three-phase function (TMVOC, ECO2). Not drawn.", false, true).generic(10, "RP");
        irp(35, "Power-law function", "kr = ((S - Sr) / (1 - Sr))^n for every phase (liquid, NAPL, gas).", true, true)
                .p(1, "RP(1) = Slr", "Liquid residual saturation").p(2, "RP(2) = Snr", "NAPL residual saturation")
                .p(3, "RP(3) = Sgr", "Gas residual saturation").p(4, "RP(4) = n", "Exponent");
        irp(36, "Faust (two-phase Buckley-Leverett problem)", "Function without parameters for the Buckley-Leverett problem. Not drawn.", false, true);
        irp(37, "Another alternative to Stone function", "Same parameters as IRP = 32. Not drawn.", false, true).generic(10, "RP");
        irp(40, "Table lookup", "Relative permeability and capillary pressure from a table given in ROCKS.1.4. Not drawn.", false, false);
        irp(41, "User-defined function", "Function programmed by the user. Not drawn.", false, false).generic(10, "RP");

        icp(1, "Linear function", "Pc = -CP(1) for Sl <= CP(2), 0 for Sl >= CP(3), linear in between.", true, false)
                .p(1, "CP(1)", "Capillary pressure (Pa) at low saturation").p(2, "CP(2)", "Liquid saturation below which Pc = -CP(1)")
                .p(3, "CP(3)", "Liquid saturation above which Pc = 0 (> CP(2))").p(4, "CP(4)", "Not 0: Pcgn = Pcap");
        icp(2, "Function of Pickens", "Pickens et al. (1979). The curve is not drawn: the manual page does not give the formula.", false, false)
                .p(1, "CP(1)", "See the manual").p(2, "CP(2)", "0 < CP(2) < 1").p(3, "CP(3)", "CP(3) >= 1").p(4, "CP(4)", "Not 0");
        icp(3, "TRUST capillary pressure", "Narasimhan et al. (1978): Pc = -Pe - P0 [(1 - Sl) / (Sl - Slr)]^(1/eta) for Sl < 1, 0 otherwise.", true, false)
                .p(1, "CP(1) = P0", "Pressure scale (Pa)").p(2, "CP(2) = Slr", "Residual liquid saturation (>= 0)")
                .p(3, "CP(3) = eta", "Exponent (not 0)").p(4, "CP(4) = Pe", "Entry pressure (Pa)");
        icp(4, "Milly's function", "Pc = -97.783 * 10^A with A = 2.26 ((0.371 / (Sl - Slr)) - 1)^(1/4).", true, false)
                .p(1, "CP(1) = Slr", "Residual liquid saturation (>= 0)");
        icp(6, "Leverett's function", "Pc = -P0 sigma(T) f(Sl), f = 1.417 (1 - S*) - 2.120 (1 - S*)^2 + 1.263 (1 - S*)^3, S* = (Sl - Slr) / (1 - Slr). "
                + "The graph is drawn without the factor sigma(T) (surface tension), which TOUGH4 calculates internally.", true, false)
                .p(1, "CP(1) = P0", "Scaling pressure").p(2, "CP(2) = Slr", "Residual liquid saturation").p(3, "CP(3)", "Not 0: Pcgn = Pcap");
        icp(7, "van Genuchten function", "van Genuchten (1980): Pc = -P0 (S*^(-1/lambda) - 1)^(1 - lambda), -Pmax <= Pc <= 0, S* = (Sl - Slr) / (Sls - Slr).", true, false)
                .p(1, "CP(1) = lambda", "van Genuchten m = 1 - 1/n").p(2, "CP(2) = Slr", "Residual liquid saturation (smaller than the one of the relative permeability)")
                .p(3, "CP(3) = 1/P0", "Reciprocal of the scaling pressure (1/Pa)").p(4, "CP(4) = Pmax", "Maximum capillary pressure (Pa)")
                .p(5, "CP(5) = Sls", "Maximum liquid saturation");
        icp(8, "No capillary pressure", "Pc = 0.", true, false);
        icp(10, "Modified Brooks-Corey model", "Use it together with IRP = 10. Pc = -Pe Se^(-1/lambda), Se = (Sl - Slrc) / (1 - Slrc); linear extension below Slrc + epsilon.", true, false)
                .p(1, "CP(1) = lambda", "Pore size distribution index").p(2, "CP(2) = Pe", "Gas entry pressure (Pa)")
                .p(3, "CP(3)", "0: no limit; between 0 and 1: epsilon of the linear extension; >= 1: maximum |Pc| (Pa)")
                .p(6, "CP(6) = Slrc", "Residual liquid saturation");
        icp(11, "Modified van Genuchten model", "Use it together with IRP = 11. Pc = -(1/alpha) [Se^((gamma - 1)/m) - 1]^(1/n), with extensions below Slrc + epsilon.", true, false)
                .p(1, "CP(1) = n", "Pore size distribution index").p(2, "CP(2) = 1/alpha", "Pressure scale (Pa)")
                .p(3, "CP(3)", "0: no limit; 0..1: epsilon (linear); -1..0: epsilon (log-linear); >= 1: maximum |Pc| (Pa)")
                .p(4, "CP(4) = m", "0: m = 1 - 1/n; otherwise m (and n = 1/(1 - m))").p(5, "CP(5)", "Reference temperature (if negative)")
                .p(6, "CP(6) = gamma", "Active Fracture Model parameter (0 = standard van Genuchten)").p(7, "CP(7) = Slrc", "Residual liquid saturation (0 = RP(1))");
        icp(12, "Regular hysteresis", "Use it together with IRP = 12. Not drawn.", false, false).generic(13, "CP");
        icp(13, "Simple hysteresis", "Not drawn.", false, false).generic(13, "CP");
        icp(31, "Parker et al. 3-phase function", "Three-phase function (TMVOC, ECO2). Not drawn.", false, true).generic(13, "CP");
        icp(32, "Parker 3-phase function, alternative 1", "Three-phase function. Not drawn.", false, true).generic(13, "CP");
        icp(33, "Parker 3-phase function, alternative 2", "Three-phase function. Not drawn.", false, true).generic(13, "CP");
        icp(34, "Parker 3-phase function, alternative 3", "Three-phase function. Not drawn.", false, true).generic(13, "CP");
        icp(40, "Table lookup", "Capillary pressure from a table given in ROCKS.1.4. Not drawn.", false, false);
        icp(41, "User-defined function", "Function programmed by the user. Not drawn.", false, false).generic(13, "CP");
    }

    private static void def(Map<Integer, Func> m, int id, String... v) {
        Func f = m.get(id);
        for (String x : v) {
            f.defaults.add(x);
        }
    }

    static {
        def(IRP, 1, "0.1", "0.1", "0.9", "0.9");
        def(IRP, 2, "3");
        def(IRP, 3, "0.3", "0.05");
        def(IRP, 4, "0.3", "0.05");
        def(IRP, 6, "0.2");
        def(IRP, 7, "0.457", "0.15", "1.0", "0.1");
        def(IRP, 8, "0.2", "0.895", "1.259", "-1.7615", "0.5089");
        def(IRP, 10, "0.15", "0.05", "0");
        def(IRP, 35, "0.3", "0.05", "0.05", "3");
        def(ICP, 1, "1.0e5", "0.0", "1.0", "0");
        def(ICP, 3, "1.0e4", "0.1", "0.5", "0");
        def(ICP, 4, "0.1");
        def(ICP, 6, "1.0e4", "0.1", "0");
        def(ICP, 7, "0.457", "0.15", "5.0e-4", "1.0e7", "1.0");
        def(ICP, 10, "0.457", "2.0e4", "0", "0.15");
        def(ICP, 11, "1.9", "1.0e4", "0", "0", "0", "0", "0.15");
    }

    /** True if the EOS module has the three-phase functions (TMVOC and ECO2). */
    public static boolean hasThreePhase(String eos) {
        String e = eos == null ? "" : eos.toUpperCase();
        return e.startsWith("TMVOC") || e.startsWith("ECO2");
    }

    /** Functions that can be used with the EOS module. */
    public static List<Func> available(Map<Integer, Func> all, String eos) {
        List<Func> out = new ArrayList<Func>();
        boolean three = hasThreePhase(eos);
        for (Func f : all.values()) {
            if (!f.threePhase || three) {
                out.add(f);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ calculation
    private static double c01(double x) {
        return x < 0 ? 0 : (x > 1 ? 1 : x);
    }

    private static double v(double[] a, int i) {
        return i < a.length ? a[i] : 0;
    }

    private static double lin(double x, double a, double b) {
        if (b <= a) {
            return x >= b ? 1 : 0;
        }
        return c01((x - a) / (b - a));
    }

    private static double corey(double sh) {
        return (1 - sh) * (1 - sh) * (1 - sh * sh);
    }

    /** Relative permeability {krl, krg} for Sl (Sg = 1 - Sl), or null if the function cannot be calculated. */
    public static double[] kr(int irp, double[] rp, double[] cp, double sl) {
        double sg = 1 - sl;
        switch (irp) {
            case 1:
                return new double[]{lin(sl, v(rp, 0), v(rp, 2)), lin(sg, v(rp, 1), v(rp, 3))};
            case 2:
                return new double[]{Math.pow(c01(sl), v(rp, 0)), 1};
            case 3:
            case 4: {
                double d = 1 - v(rp, 0) - v(rp, 1);
                if (d <= 0) {
                    return null;
                }
                double sh = c01((sl - v(rp, 0)) / d);
                double krl = Math.pow(sh, 4);
                return new double[]{krl, irp == 3 ? corey(sh) : 1 - krl};
            }
            case 5:
                return new double[]{1, 1};
            case 6: {
                if (v(rp, 0) >= 1) {
                    return null;
                }
                double s = c01((sl - v(rp, 0)) / (1 - v(rp, 0)));
                return new double[]{s * s * s, (1 - s) * (1 - s) * (1 - s)};
            }
            case 7: {
                double lam = v(rp, 0), slr = v(rp, 1), sls = v(rp, 2), sgr = v(rp, 3);
                if (lam <= 0 || lam >= 1 || sls <= slr) {
                    return null;
                }
                double s = c01((sl - slr) / (sls - slr));
                double krl = sl >= sls ? 1 : Math.sqrt(s) * Math.pow(1 - Math.pow(1 - Math.pow(s, 1 / lam), lam), 2);
                double krg;
                if (sgr == 0) {
                    krg = 1 - krl;
                } else {
                    double d = 1 - slr - sgr;
                    krg = d <= 0 ? 0 : corey(c01((sl - slr) / d));
                }
                return new double[]{c01(krl), c01(krg)};
            }
            case 8: {
                double slr = v(rp, 0), sls = v(rp, 1);
                if (sls <= slr) {
                    return null;
                }
                double s = c01((sl - slr) / (sls - slr));
                return new double[]{s * s * s, c01(v(rp, 2) + v(rp, 3) * s + v(rp, 4) * s * s)};
            }
            case 10: {
                double lam = v(cp, 0);
                double slrk = v(rp, 0), sgr = v(rp, 1);
                double d = 1 - slrk - sgr;
                if (lam <= 0 || d <= 0) {
                    return null;
                }
                double se = c01((sl - slrk) / d);
                double krl = Math.pow(se, (2 + 3 * lam) / lam);
                double krg = v(rp, 2) == 0 ? (1 - se) * (1 - se) * (1 - Math.pow(se, (2 + lam) / lam)) : 1 - krl;
                return new double[]{c01(krl), c01(krg)};
            }
            case 35: {
                double n = v(rp, 3);
                if (v(rp, 0) >= 1 || v(rp, 2) >= 1) {
                    return null;
                }
                return new double[]{Math.pow(c01((sl - v(rp, 0)) / (1 - v(rp, 0))), n), Math.pow(c01((sg - v(rp, 2)) / (1 - v(rp, 2))), n)};
            }
            default:
                return null;
        }
    }

    /** Capillary pressure (Pa) for Sl; NaN if it cannot be calculated at this saturation; null function: use isDrawable. */
    public static double pc(int icp, double[] cp, double[] rp, double sl) {
        switch (icp) {
            case 1: {
                double a = v(cp, 1), b = v(cp, 2);
                if (sl <= a) {
                    return -v(cp, 0);
                }
                if (sl >= b || b <= a) {
                    return 0;
                }
                return -v(cp, 0) * (b - sl) / (b - a);
            }
            case 3: {
                if (sl >= 1) {
                    return 0;
                }
                double slr = v(cp, 1), eta = v(cp, 2);
                if (sl <= slr || eta == 0) {
                    return Double.NaN;
                }
                return -v(cp, 3) - v(cp, 0) * Math.pow((1 - sl) / (sl - slr), 1 / eta);
            }
            case 4: {
                double d = sl - v(cp, 0);
                if (d <= 0) {
                    return Double.NaN;
                }
                double base = 0.371 / d - 1;
                if (base < 0) {
                    return Double.NaN;
                }
                return -97.783 * Math.pow(10, 2.26 * Math.pow(base, 0.25));
            }
            case 6: {
                double slr = v(cp, 1);
                if (slr >= 1) {
                    return Double.NaN;
                }
                double s = c01((sl - slr) / (1 - slr));
                double t = 1 - s;
                return -v(cp, 0) * (1.417 * t - 2.120 * t * t + 1.263 * t * t * t);
            }
            case 7: {
                double lam = v(cp, 0), slr = v(cp, 1), p0i = v(cp, 2), pmax = v(cp, 3), sls = v(cp, 4);
                if (lam <= 0 || lam >= 1 || p0i <= 0 || sls <= slr) {
                    return Double.NaN;
                }
                double s = (sl - slr) / (sls - slr);
                if (s >= 1) {
                    return 0;
                }
                double p = s <= 0 ? -1e50 : -(1 / p0i) * Math.pow(Math.pow(s, -1 / lam) - 1, 1 - lam);
                if (pmax > 0 && p < -pmax) {
                    p = -pmax;
                }
                return p;
            }
            case 8:
                return 0;
            case 10: {
                double lam = v(cp, 0), pe = Math.abs(v(cp, 1)), c3 = v(cp, 2), slrc = v(cp, 5);
                if (lam <= 0 || pe == 0 || slrc >= 1) {
                    return Double.NaN;
                }
                double eps = -1, pmax = 1e50;
                if (c3 > 0 && c3 < 1) {
                    eps = c3;
                } else if (c3 >= 1) {
                    pmax = c3;
                }
                double p;
                if (eps > 0 && sl < slrc + eps) {
                    double r = eps / (1 - slrc);
                    p = -pe * Math.pow(r, -1 / lam) + (pe / lam) * (1 / (1 - slrc)) * Math.pow(r, -(1 + lam) / lam) * (sl - slrc - eps);
                } else {
                    double se = (sl - slrc) / (1 - slrc);
                    if (se <= 0) {
                        return -Math.min(pmax, 1e50);
                    }
                    p = -pe * Math.pow(se, -1 / lam);
                }
                return Math.max(p, -pmax);
            }
            case 11: {
                double n = v(cp, 0), ia = v(cp, 1), c3 = v(cp, 2), m = v(cp, 3), gam = v(cp, 5), slrc = v(cp, 6);
                if (slrc == 0) {
                    slrc = v(rp, 0);
                }
                if (m == 0) {
                    if (n <= 1) {
                        return Double.NaN;
                    }
                    m = 1 - 1 / n;
                } else {
                    n = 1 / (1 - m);
                }
                if (ia <= 0 || m <= 0 || slrc >= 1) {
                    return Double.NaN;
                }
                double eps = -1, pmax = 1e50;
                int ext = 0;
                if (c3 > 0 && c3 < 1) {
                    eps = c3;
                    ext = 1;
                } else if (c3 < 0 && c3 > -1) {
                    eps = -c3;
                    ext = 2;
                } else if (c3 >= 1) {
                    pmax = c3;
                }
                double se = (sl - slrc) / (1 - slrc);
                double p;
                if (ext > 0 && sl < slrc + eps) {
                    double ses = eps / (1 - slrc);
                    double base = Math.pow(ses, (gam - 1) / m) - 1;
                    if (base <= 0) {
                        return Double.NaN;
                    }
                    double pcs = -ia * Math.pow(base, 1 / n);
                    if (ext == 1) {
                        double beta = -(1 - gam) / ((1 / ia) * n * m) * (1 / (1 - slrc)) * Math.pow(base, 1 / n - 1) * Math.pow(ses, (gam - 1 - m) / m);
                        p = pcs - beta * (sl - slrc - eps);
                    } else {
                        double beta = -Math.log10(Math.E) * ((1 - m) / m * (gam - 1) / eps / (Math.pow(ses, (1 - gam) / m) - 1));
                        p = pcs * Math.pow(10, beta * (sl - slrc - eps));
                    }
                } else {
                    if (se <= 0) {
                        return -Math.min(pmax, 1e50);
                    }
                    double base = Math.pow(se, (gam - 1) / m) - 1;
                    if (base < 0) {
                        return Double.NaN;
                    }
                    p = -ia * Math.pow(base, 1 / n);
                }
                return Math.max(p, -pmax);
            }
            default:
                return Double.NaN;
        }
    }

    public static boolean pcDrawable(int icp) {
        Func f = ICP.get(icp);
        return f != null && f.drawable;
    }
}
