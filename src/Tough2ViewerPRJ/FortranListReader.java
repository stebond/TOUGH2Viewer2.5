package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads a text file the way a Fortran program does: whole lines for formatted
 * reads (headers) and "list-directed" reads (READ(unit,*)) for numbers. A
 * list-directed read takes as many values as requested, going on to the next
 * line when the current one is exhausted; values may be separated by blanks or
 * commas, a repeat count such as 5*0 is accepted, and whatever remains of the
 * last line read (usually a comment) is ignored.
 */
final class FortranListReader {

    /** Error in the structure of an input file, with the position in the file. */
    static final class FormatException extends IOException {

        FormatException(String message) {
            super(message);
        }
    }

    private final List<String> lines = new ArrayList<String>();
    private final String name;
    private int pos = 0;

    FortranListReader(File file) throws IOException {
        this.name = file.getName();
        BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.ISO_8859_1), 1 << 16);
        try {
            String s;
            while ((s = br.readLine()) != null) {
                // DOS end-of-file character (Ctrl-Z) and trailing blanks
                int cut = s.indexOf('\u001a');
                if (cut >= 0) {
                    s = s.substring(0, cut);
                }
                lines.add(s);
            }
        } finally {
            br.close();
        }
    }

    /** Number (1-based) of the line that will be read next. */
    int nextLineNumber() {
        return pos + 1;
    }

    boolean hasMoreLines() {
        return pos < lines.size();
    }

    /** Formatted read of a whole line (headers, titles). */
    String readLine() throws FormatException {
        if (pos >= lines.size()) {
            throw new FormatException("Unexpected end of file " + name + " (line " + (pos + 1) + ")");
        }
        return lines.get(pos++);
    }

    void skipLine() throws FormatException {
        readLine();
    }

    /** Reads n numbers with a list-directed read. */
    double[] readDoubles(int n) throws FormatException {
        double[] out = new double[n];
        int got = 0;
        int startLine = pos + 1;
        while (got < n) {
            if (pos >= lines.size()) {
                throw new FormatException("Unexpected end of file " + name + ": " + n
                        + " values expected starting at line " + startLine);
            }
            String line = lines.get(pos++);
            int len = line.length();
            int i = 0;
            boolean slash = false;
            while (i < len && got < n && !slash) {
                char c = line.charAt(i);
                if (c == ' ' || c == '\t' || c == ',') {
                    i++;
                    continue;
                }
                if (c == '/') {
                    slash = true;
                    break;
                }
                int j = i;
                while (j < len) {
                    char d = line.charAt(j);
                    if (d == ' ' || d == '\t' || d == ',' || d == '/') {
                        break;
                    }
                    j++;
                }
                String tok = line.substring(i, j);
                i = j;
                int star = tok.indexOf('*');
                int repeat = 1;
                String val = tok;
                if (star > 0) {
                    try {
                        repeat = Integer.parseInt(tok.substring(0, star));
                    } catch (NumberFormatException e) {
                        throw bad(tok, pos);
                    }
                    val = tok.substring(star + 1);
                }
                if (val.isEmpty()) {
                    // null values: the variables keep their value (0)
                    got = Math.min(n, got + repeat);
                    continue;
                }
                double v = parse(val, tok);
                for (int r = 0; r < repeat && got < n; r++) {
                    out[got++] = v;
                }
            }
            if (slash) {
                break; // the rest of the variables are left unchanged
            }
        }
        return out;
    }

    int[] readInts(int n) throws FormatException {
        double[] d = readDoubles(n);
        int[] out = new int[n];
        for (int i = 0; i < n; i++) {
            out[i] = (int) Math.round(d[i]);
        }
        return out;
    }

    double readDouble() throws FormatException {
        return readDoubles(1)[0];
    }

    int readInt() throws FormatException {
        return readInts(1)[0];
    }

    private double parse(String val, String tok) throws FormatException {
        try {
            return Double.parseDouble(val.replace('D', 'E').replace('d', 'e'));
        } catch (NumberFormatException e) {
            throw bad(tok, pos);
        }
    }

    private FormatException bad(String token, int line) {
        return new FormatException("Cannot read the value \"" + token + "\" in " + name + ", line " + line
                + ". Check the input file format.");
    }
}
