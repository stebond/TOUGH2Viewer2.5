package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Looks at the header of the connection table of a TOUGH2 output file (the table with ELEM1, ELEM2, INDEX, FLO..., VEL...) and
 * builds the header.dat file that TOUGH2Path needs: the three lines (column names, units, and a line of 1, 2 and + that marks the
 * columns of the two element names and of the velocity to be read).
 */
final class T2OutScan {

    /** One column of the table. */
    static final class Column {

        final String name;
        final int start, end;//character positions in the header line

        Column(String name, int start, int end) {
            this.name = name;
            this.start = start;
            this.end = end;
        }
    }

    String headerLine;
    String unitsLine;
    String firstData;
    /** Lines between the units and the first row of data (number_of_line_to_skip_after_measurement_units). */
    int linesToSkip;
    final List<Column> columns = new ArrayList<Column>();
    /** Columns that can be used by TOUGH2Path (velocities). */
    final List<Integer> velocityColumns = new ArrayList<Integer>();
    /** Problem found (null if the file can be used) and the way to correct the TOUGH2 input. */
    String error;
    String howToFix;
    boolean hasTimes;

    private static final int MAX_LINES = 5000000;
    private static final Pattern TOKEN = Pattern.compile("\\S+");

    static final String FIX_TEXT = "Run the TOUGH2 simulation again with the printout of the connection data enabled, then select the new output file:\n"
            + "  - TOUGH2 / TOUGH4 input: raise the printout level KDATA (PARAM.1) so that the connection table with the flow rates and the\n"
            + "    velocities (columns FLO(...) and VEL(...)) is written at every printout time (usually KDATA = 2 or 3: check the manual of\n"
            + "    your TOUGH2 version and EOS module); make sure the output is not limited to a few elements.\n"
            + "  - PetraSim: Analysis > Output Controls, enable the output of the connection data (flows and velocities) and run again.\n"
            + "  - The output file must contain the 'TOTAL TIME' blocks and the table that starts with ELEM1 ELEM2 INDEX ... VEL(LIQ.) / VEL(GAS).";

    static T2OutScan scan(File f) throws IOException {
        T2OutScan s = new T2OutScan();
        BufferedReader r = new BufferedReader(new FileReader(f), 1 << 16);
        try {
            String l;
            int n = 0;
            boolean found = false;
            while ((l = r.readLine()) != null && n++ < MAX_LINES) {
                if (!s.hasTimes && l.contains("TOTAL TIME")) {
                    s.hasTimes = true;
                }
                if (l.contains("ELEM1") && l.contains("ELEM2")) {
                    found = true;
                    s.headerLine = l;
                    s.unitsLine = r.readLine();
                    int skip = 0;
                    String d;
                    while ((d = r.readLine()) != null && d.trim().isEmpty() && skip < 10) {
                        skip++;
                    }
                    s.linesToSkip = skip;
                    s.firstData = d;
                    break;
                }
            }
            if (!found) {
                s.error = "The file " + f.getName() + " has no connection table (no line with ELEM1 and ELEM2): the flows between the blocks "
                        + "were not written by TOUGH2.";
                s.howToFix = FIX_TEXT;
                return s;
            }
        } finally {
            r.close();
        }
        Matcher m = TOKEN.matcher(s.headerLine);
        while (m.find()) {
            s.columns.add(new Column(m.group(), m.start(), m.end()));
        }
        for (int i = 0; i < s.columns.size(); i++) {
            if (s.columns.get(i).name.toUpperCase().startsWith("VEL")) {
                s.velocityColumns.add(i);
            }
        }
        if (s.firstData == null || s.firstData.trim().isEmpty()) {
            s.error = "The connection table of " + f.getName() + " is empty: no rows of data follow the header.";
            s.howToFix = FIX_TEXT;
        } else if (s.velocityColumns.isEmpty()) {
            StringBuilder names = new StringBuilder();
            for (Column c : s.columns) {
                names.append(c.name).append(' ');
            }
            s.error = "The connection table of " + f.getName() + " has no velocity column (VEL...). The columns found are: " + names.toString().trim()
                    + ".\nTOUGH2Path needs the velocities between the blocks, the flow rates alone are not enough.";
            s.howToFix = FIX_TEXT;
        } else if (!s.hasTimes) {
            s.error = "The file " + f.getName() + " has no 'TOTAL TIME' line: it does not look like a TOUGH2 output file.";
            s.howToFix = FIX_TEXT;
        }
        return s;
    }

    /** Names of the velocity columns, for the choice of the user. */
    List<String> velocityNames() {
        List<String> out = new ArrayList<String>();
        for (int i : velocityColumns) {
            out.add(columns.get(i).name);
        }
        return out;
    }

    /**
     * Content of header.dat for the velocity column number k of velocityColumns.
     * The columns of the data rows are found from the right end of the rows (the names of the elements may contain a blank).
     */
    String headerDat(int k) {
        int h = velocityColumns.get(k);
        int nHead = columns.size();
        List<int[]> tok = new ArrayList<int[]>();
        Matcher m = TOKEN.matcher(firstData);
        while (m.find()) {
            tok.add(new int[]{m.start(), m.end()});
        }
        int fromRight = nHead - 1 - h;
        int[] v = tok.get(tok.size() - 1 - fromRight);
        Column e1 = null, e2 = null;
        for (Column c : columns) {
            if (e1 == null && c.name.equals("ELEM1")) {
                e1 = c;
            } else if (e2 == null && c.name.equals("ELEM2")) {
                e2 = c;
            }
        }
        int len = Math.max(Math.max(headerLine.length(), firstData.length()), v[1]);
        char[] mark = new char[len];
        java.util.Arrays.fill(mark, ' ');
        for (int i = e1.start; i < e1.end; i++) {
            mark[i] = '1';
        }
        for (int i = e2.start; i < e2.end; i++) {
            mark[i] = '2';
        }
        for (int i = v[0]; i < v[1]; i++) {
            mark[i] = '+';
        }
        String nl = System.lineSeparator();
        return headerLine + nl + (unitsLine == null ? "" : unitsLine) + nl + new String(mark).replaceAll("\\s+$", "") + nl;
    }
}
