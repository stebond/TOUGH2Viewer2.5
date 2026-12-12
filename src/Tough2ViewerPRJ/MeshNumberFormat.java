package Tough2ViewerPRJ;

import java.util.Locale;

/**
 * Numbers of the fixed-format ELEME block written by Tough2Viewer.
 * <p>
 * The TOUGH2 fixed format has fields of 10 characters (E10.4). When the number contains the decimal point the reader ignores the
 * digits of the format, so the whole field can be used: 3.90625 and 18616.2109 are read exactly, while the old output
 * (3.906e+00, 1.8620e+04) lost 3-4 digits. A loss of this kind makes the blocks of a regular grid not touch each other
 * (e.g. a gap of 0.008 m between two blocks of 7.8125 m) and the faces are no longer shared.
 * <p>
 * The fields of 20 characters (TMGAS) are written as before.
 */
public final class MeshNumberFormat {

    /** Width of the field of the fixed format. */
    public static final int WIDTH = 10;

    private MeshNumberFormat() {
    }

    /**
     * Writes a number with the format given by the old code. The old formats of 10 characters ("%10.4e", "%10.3e", "%10.4f") are
     * replaced by the number with the largest number of digits that fits in 10 characters; the other formats are used as they are.
     */
    public static String fmt(String format, double v) {
        if (format != null && format.startsWith("%10.")) {
            return field10(v);
        }
        return String.format(Locale.ROOT, format, v);
    }

    /** The number with the largest number of significant digits that fits in a field of 10 characters, aligned to the right. */
    public static String field10(double v) {
        String s;
        if (Double.isNaN(v)) {
            s = "0.0";
        } else if (Double.isInfinite(v)) {
            s = v > 0 ? "1.0E+50" : "-1.0E+50";
        } else if (v == 0.0) {
            s = "0.0";
        } else {
            s = null;
            double a = Math.abs(v);
            if (a >= 1.0e-3 && a < 1.0e9) {
                for (int d = 9; d >= 0 && s == null; d--) {
                    String p = trimZeros(String.format(Locale.ROOT, "%." + d + "f", v));
                    if (p.length() <= WIDTH) {
                        s = p;
                    }
                }
            }
            if (s == null) {
                for (int p = 8; p >= 0 && s == null; p--) {
                    String e = String.format(Locale.ROOT, "%." + p + "E", v);
                    if (e.length() <= WIDTH) {
                        s = e;
                    }
                }
            }
            if (s == null) {
                s = String.format(Locale.ROOT, "%.0E", v);
            }
        }
        StringBuilder b = new StringBuilder();
        for (int i = s.length(); i < WIDTH; i++) {
            b.append(' ');
        }
        return b.append(s).toString();
    }

    /** Removes the zeros at the end of the decimals; the number keeps at least one decimal ("5.0"). */
    private static String trimZeros(String s) {
        if (s.indexOf('.') < 0) {
            return s + ".0";
        }
        int e = s.length();
        while (e > 0 && s.charAt(e - 1) == '0') {
            e--;
        }
        if (s.charAt(e - 1) == '.') {
            e++;
        }
        return s.substring(0, e);
    }

    /** The value of a float with the digits it was written with (3.906 and not 3.9059998989105225). */
    public static double cleanFloat(float f) {
        return Double.parseDouble(Float.toString(f));
    }
}
