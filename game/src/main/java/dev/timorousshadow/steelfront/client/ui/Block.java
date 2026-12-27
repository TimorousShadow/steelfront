package dev.timorousshadow.steelfront.client.ui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import org.joml.Matrix4f;

final class Block {
    private static final int[] ROWS = {3, 1, 1, 2, 1, 1, 3};
    private static final int[][] COLUMNS = {{}, {3}, {2, 2}, {2, 1, 2}, {2, 1, 1, 2}, {2, 1, 2, 1, 2}, {2, 1, 1, 1, 1, 2}, {2, 1, 1, 2, 1, 1, 2}};
    private static final Map<Character, String[]> GLYPHS = new HashMap<>();

    static {
        add("A", "11111/11.11/11.11/11111/11.11/11.11/11.11");
        add("B", "1111./11.11/11.11/1111./11.11/11.11/1111.");
        add("C", "11111/11.11/11.../11.../11.../11.11/11111");
        add("D", "1111./11.11/11.11/11.11/11.11/11.11/1111.");
        add("E", "11111/11.../11.../1111./11.../11.../11111");
        add("F", "11111/11.../11.../1111./11.../11.../11...");
        add("G", "11111/11.../11.../11.11/11.11/11.11/11111");
        add("H", "11.11/11.11/11.11/11111/11.11/11.11/11.11");
        add("I", "1/1/1/1/1/1/1");
        add("J", "...11/...11/...11/...11/11.11/11.11/11111");
        add("K", "11.11/11.11/11.11/1111./11.11/11.11/11.11");
        add("L", "11.../11.../11.../11.../11.../11.../11111");
        add("M", "11...11/111.111/1111111/1111111/11.1.11/11...11/11...11");
        add("N", "11..11/111.11/111.11/111111/11.111/11.111/11..11");
        add("O0", "11111/11.11/11.11/11.11/11.11/11.11/11111");
        add("P", "11111/11.11/11.11/11111/11.../11.../11...");
        add("Q", "11111/11.11/11.11/11.11/11.11/11111/...11");
        add("R", "1111./11.11/11.11/1111./11.11/11.11/11.11");
        add("S5", "11111/11.../11.../11111/...11/...11/11111");
        add("T", "11111/.111./.111./.111./.111./.111./.111.");
        add("U", "11.11/11.11/11.11/11.11/11.11/11.11/11111");
        add("V", "11.11/11.11/11.11/11.11/11.11/11111/.111.");
        add("W", "11...11/11...11/11.1.11/1111111/1111111/1111111/111.111");
        add("X", "11.11/11.11/11111/.111./11111/11.11/11.11");
        add("Y", "11.11/11.11/11.11/11111/.111./.111./.111.");
        add("Z", "11111/...11/..111/.111./111../11.../11111");
        add("1", "111/.11/.11/.11/.11/.11/.11");
        add("2", "11111/...11/...11/11111/11.../11.../11111");
        add("3", "11111/...11/...11/.1111/...11/...11/11111");
        add("4", "11.11/11.11/11.11/11111/...11/...11/...11");
        add("6", "11111/11.../11.../11111/11.11/11.11/11111");
        add("7", "11111/...11/...11/...11/...11/...11/...11");
        add("8", "11111/11.11/11.11/11111/11.11/11.11/11111");
        add("9", "11111/11.11/11.11/11111/...11/...11/11111");
        add("-–", ".../.../.../111/.../.../...");
        add(".,", "././././././1");
        add("/", "...11/...11/..11./..1../.11../11.../11...");
        add("%", "11.11/11.1./...1./..1../.1.../.1.11/11.11");
        add(":", "./1/1/./1/1/.");
        add("(", ".11/11./11./11./11./11./.11");
        add(")", "11./.11/.11/.11/.11/.11/11.");
        add("'’", "1/1/1/./././.");
        add("×", "...../11.11/11111/.111./11111/11.11/.....");
        add("?", "11111/...11/...11/.1111/.11../...../.11..");
        add("!", "1/1/1/1/1/./1");
        add("+", "...../.111./.111./11111/.111./.111./.....");
        add("&", "1111./11.1./1111./.1111/11.11/11.11/11111");
        add("°", "111/1.1/111/.../.../.../...");
    }

    private Block() {
    }

    private static void add(String names, String rows) {
        for (char c : names.toCharArray()) {
            GLYPHS.put(c, rows.split("/"));
        }
    }

    private static char upper(char c) {
        return Character.toUpperCase(c);
    }

    static boolean known(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) != ' ' && !GLYPHS.containsKey(upper(text.charAt(i)))) {
                return false;
            }
        }
        return true;
    }

    private static int advance(char c) {
        if (c == ' ') {
            return 5;
        }
        int w = 1;
        for (int n : COLUMNS[GLYPHS.get(upper(c))[0].length()]) {
            w += n;
        }
        return w;
    }

    static float width(String text, float size) {
        int w = -1;
        for (int i = 0; i < text.length(); i++) {
            w += advance(text.charAt(i));
        }
        return Math.max(0, w) * size / 12;
    }

    static float draw(VertexConsumer out, Matrix4f pose, String text, float x, float y, float size, int colour) {
        float u = size / 12;
        float at = x;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c != ' ') {
                glyph(out, pose, GLYPHS.get(upper(c)), at, y, u, colour);
            }
            at += advance(c) * u;
        }
        return at - x - u;
    }

    private static void glyph(VertexConsumer out, Matrix4f pose, String[] rows, float x, float y, float u, int colour) {
        int[] columns = COLUMNS[rows[0].length()];
        float top = y;
        for (int r = 0; r < 7; ) {
            int last = r;
            float h = ROWS[r] * u;
            while (last < 6 && rows[last + 1].equals(rows[r])) {
                h += ROWS[++last] * u;
            }
            float left = x;
            float from = 0;
            boolean open = false;
            for (int c = 0; c <= columns.length; c++) {
                boolean on = c < columns.length && rows[r].charAt(c) == '1';
                if (on && !open) {
                    from = left;
                } else if (!on && open) {
                    out.vertex(pose, from, top, 0).color(colour).endVertex();
                    out.vertex(pose, from, top + h, 0).color(colour).endVertex();
                    out.vertex(pose, left, top + h, 0).color(colour).endVertex();
                    out.vertex(pose, left, top, 0).color(colour).endVertex();
                }
                open = on;
                left += c < columns.length ? columns[c] * u : 0;
            }
            top += h;
            r = last + 1;
        }
    }
}
