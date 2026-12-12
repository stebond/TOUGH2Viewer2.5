package Tough2ViewerPRJ;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.BufferedWriter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Block-structured representation of a TOUGH4 input file (INFILE).
 * <p>
 * The file is split in blocks, each one starting with a keyword (ROCKS, PARAM, ELEME, ...).
 * The lines of every block are kept exactly as they are in the file, so a block that the user
 * does not modify is written back unchanged (comments and spacing included).
 */
public class T4Input {

    /** One block of the input file: a keyword line followed by its data lines. */
    public static class Block {
        /** Keyword in capital letters (5 characters), or "TITLE" for the lines before the first keyword. */
        public String keyword;
        /** Complete keyword line as written in the file (null for the title block). */
        public String header;
        /** Data lines, without the line terminator. */
        public List<String> lines = new ArrayList<String>();

        public Block(String keyword, String header) {
            this.keyword = keyword;
            this.header = header;
        }

        public boolean isTitle() {
            return header == null;
        }
    }

    /** Keywords of the TOUGH4 input blocks (TOUGH4 user manual, "Keywords and input data"). */
    public static final Set<String> KEYWORDS = new HashSet<String>(Arrays.asList(
            "TITLE", "BIODG", "CHEMP", "COFT ", "CONNE", "DIFFU", "ELEME", "ENDCY", "ENDFI", "FOFT ",
            "GASES", "GENER", "GOFT ", "HYSTE", "INCON", "INDOM", "MESHM", "MODDE", "MOMOP", "MULTI",
            "OUTPU", "PARAM", "ROCKS", "ROFT ", "RPCAP", "SELEC", "SOLVR", "SPAVA", "START", "TIMBC",
            "TIMES", "TRACR", "WELLB", "COUPL", "FLAC ", "FORCH", "CBMDA", "FNIST"));

    public List<Block> blocks = new ArrayList<Block>();
    public File file;
    private String lineSeparator = "\n";
    private boolean finalNewline = true;
    private static final Charset CHARSET = Charset.forName("ISO-8859-1");//keeps every byte unchanged

    /** True when the line is the keyword line of a block. */
    static String keywordOf(String line) {
        if (line.length() < 5 || line.startsWith("//") || line.charAt(0) == ' ' || line.charAt(0) == '\t') {
            return null;
        }
        String k = line.substring(0, 5).toUpperCase();
        if (!KEYWORDS.contains(k)) {
            return null;
        }
        if (line.length() > 5) {
            char c = line.charAt(5);
            if (c != ' ' && c != '-' && c != '.' && c != '\t' && c != ':') {
                return null;
            }
        }
        return k;
    }

    public static T4Input read(File f) throws IOException {
        T4Input in = new T4Input();
        in.file = f;
        Block cur = new Block("TITLE", null);
        in.blocks.add(cur);
        BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), CHARSET));
        try {
            String line;
            boolean first = true;
            while ((line = r.readLine()) != null) {
                String k = keywordOf(line);
                if (k != null) {
                    cur = new Block(k, line);
                    in.blocks.add(cur);
                } else {
                    cur.lines.add(line);
                }
                first = false;
            }
        } finally {
            r.close();
        }
        //line terminator of the file: CRLF if the file contains it
        in.finalNewline = true;
        if (f.length() > 0) {
            java.io.RandomAccessFile raf = new java.io.RandomAccessFile(f, "r");
            try {
                raf.seek(f.length() - 1);
                int last = raf.read();
                in.finalNewline = (last == '\n' || last == '\r');
            } finally {
                raf.close();
            }
        }
        byte[] head = new byte[(int) Math.min(f.length(), 65536)];
        FileInputStream fis = new FileInputStream(f);
        try {
            int n = fis.read(head);
            for (int i = 0; i + 1 < n; i++) {
                if (head[i] == '\r' && head[i + 1] == '\n') {
                    in.lineSeparator = "\r\n";
                    break;
                }
                if (head[i] == '\n') {
                    break;
                }
            }
        } finally {
            fis.close();
        }
        return in;
    }

    public void write(File f) throws IOException {
        StringBuilder sb = new StringBuilder();
        for (Block b : blocks) {
            if (b.header != null) {
                sb.append(b.header).append(lineSeparator);
            }
            for (String l : b.lines) {
                sb.append(l).append(lineSeparator);
            }
        }
        if (!finalNewline && sb.length() >= lineSeparator.length()) {
            sb.setLength(sb.length() - lineSeparator.length());
        }
        BufferedWriter w = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(f), CHARSET));
        try {
            w.write(sb.toString());
        } finally {
            w.close();
        }
    }

    public Block find(String keyword) {
        for (Block b : blocks) {
            if (b.keyword.equals(keyword)) {
                return b;
            }
        }
        return null;
    }
}
