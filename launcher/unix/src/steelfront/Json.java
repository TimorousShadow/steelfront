package steelfront;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class Json {
    private final String s;
    private int i;

    private Json(String s) {
        this.s = s;
    }

    static Object read(String text) {
        Json j = new Json(text);
        Object v = j.value(0);
        j.space();
        if (j.i != text.length()) {
            throw j.bad();
        }
        return v;
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> map(Object o) {
        if (o instanceof Map<?, ?> m) {
            return (Map<String, Object>) m;
        }
        throw new IllegalArgumentException("not an object");
    }

    private IllegalArgumentException bad() {
        return new IllegalArgumentException("bad json at " + i);
    }

    private void space() {
        while (i < s.length() && " \t\r\n\uFEFF".indexOf(s.charAt(i)) >= 0) {
            i++;
        }
    }

    private char next() {
        if (i >= s.length()) {
            throw bad();
        }
        return s.charAt(i++);
    }

    private boolean take(char c) {
        space();
        if (i < s.length() && s.charAt(i) == c) {
            i++;
            return true;
        }
        return false;
    }

    private Object value(int deep) {
        if (deep > 200) {
            throw bad();
        }
        space();
        if (take('{')) {
            Map<String, Object> out = new LinkedHashMap<>();
            if (take('}')) {
                return out;
            }
            do {
                space();
                if (next() != '"') {
                    throw bad();
                }
                String key = string();
                if (!take(':')) {
                    throw bad();
                }
                out.put(key, value(deep + 1));
            } while (take(','));
            if (!take('}')) {
                throw bad();
            }
            return out;
        }
        if (take('[')) {
            List<Object> out = new ArrayList<>();
            if (take(']')) {
                return out;
            }
            do {
                out.add(value(deep + 1));
            } while (take(','));
            if (!take(']')) {
                throw bad();
            }
            return out;
        }
        if (take('"')) {
            return string();
        }
        int from = i;
        while (i < s.length() && "+-.0123456789abcdefghijklmnopqrstuvwxyzE".indexOf(s.charAt(i)) >= 0) {
            i++;
        }
        String word = s.substring(from, i);
        return switch (word) {
            case "true" -> true;
            case "false" -> false;
            case "null" -> null;
            default -> {
                try {
                    if (word.matches("-?\\d{1,18}")) {
                        yield Long.valueOf(word);
                    }
                    yield new java.math.BigDecimal(word);
                } catch (NumberFormatException e) {
                    throw bad();
                }
            }
        };
    }

    private String string() {
        StringBuilder out = new StringBuilder();
        while (true) {
            char c = next();
            if (c == '"') {
                return out.toString();
            }
            if (c != '\\') {
                out.append(c);
                continue;
            }
            c = next();
            switch (c) {
                case 'n' -> out.append('\n');
                case 't' -> out.append('\t');
                case 'r' -> out.append('\r');
                case 'b' -> out.append('\b');
                case 'f' -> out.append('\f');
                case 'u' -> {
                    if (i + 4 > s.length()) {
                        throw bad();
                    }
                    out.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                    i += 4;
                }
                case '"', '\\', '/' -> out.append(c);
                default -> throw bad();
            }
        }
    }

    static String write(Object o) {
        StringBuilder out = new StringBuilder();
        write(o, out, "\n");
        return out.toString();
    }

    private static void write(Object o, StringBuilder out, String line) {
        String deeper = line + "  ";
        if (o instanceof Map<?, ?> m) {
            String mark = "";
            out.append('{');
            for (Map.Entry<?, ?> e : m.entrySet()) {
                out.append(mark).append(deeper);
                quote((String) e.getKey(), out);
                out.append(": ");
                write(e.getValue(), out, deeper);
                mark = ",";
            }
            out.append(m.isEmpty() ? "}" : line + "}");
        } else if (o instanceof List<?> l) {
            String mark = "";
            out.append('[');
            for (Object v : l) {
                out.append(mark);
                write(v, out, deeper);
                mark = ",";
            }
            out.append(']');
        } else if (o instanceof String t) {
            quote(t, out);
        } else {
            out.append(o);
        }
    }

    private static void quote(String t, StringBuilder out) {
        out.append('"');
        for (char c : t.toCharArray()) {
            if (c == '"' || c == '\\') {
                out.append('\\').append(c);
            } else if (c < 32) {
                out.append(String.format("\\u%04x", (int) c));
            } else {
                out.append(c);
            }
        }
        out.append('"');
    }
}
