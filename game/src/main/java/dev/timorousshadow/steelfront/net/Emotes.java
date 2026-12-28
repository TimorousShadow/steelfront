package dev.timorousshadow.steelfront.net;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Emotes {
    public static final List<String> ALL;
    private static final int FLAG = 0xF0000, LETTER = 0x1F1E6;
    private static final int[] CODES;
    private static final Map<Integer, Integer> BY_CODE = new HashMap<>();
    private static final Map<String, Integer> BY_NAME = new HashMap<>();
    private static final Pattern CODE = Pattern.compile(":([a-z0-9_]{2,80}):");
    private static final Pattern PAGE = Pattern.compile("https://(?:www\\.)?giphy\\.com/gifs/(?:[A-Za-z0-9-]*-)?([A-Za-z0-9]{8,32})/?");
    private static final Pattern FILE = Pattern.compile("https://(?:i\\.giphy\\.com|media[0-9]?\\.giphy\\.com|media[0-9]?\\.tenor\\.com|c\\.tenor\\.com|static\\.klipy\\.com)/[A-Za-z0-9/_.%=-]{1,200}\\.gif(?:\\?[A-Za-z0-9&=_.%-]{0,200})?");

    static {
        List<String> names = new ArrayList<>();
        List<Integer> codes = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(Emotes.class.getResourceAsStream("/assets/steelfront/emoji.txt"), StandardCharsets.UTF_8))) {
            for (String line = in.readLine(); line != null; line = in.readLine()) {
                String[] part = line.split(" ");
                BY_CODE.put(Integer.parseInt(part[0], 16), names.size());
                BY_NAME.put(part[1], names.size());
                codes.add(Integer.parseInt(part[0], 16));
                names.add(part[1]);
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        ALL = List.copyOf(names);
        CODES = codes.stream().mapToInt(Integer::intValue).toArray();
    }

    private Emotes() {
    }

    public static boolean emote(int c) {
        return c > 0x2300 && BY_CODE.containsKey(c);
    }

    public static int index(int c) {
        return BY_CODE.getOrDefault(c, 0);
    }

    public static List<Integer> find(String part) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < ALL.size(); i++) {
            if (ALL.get(i).startsWith(part)) {
                out.add(i);
            }
        }
        for (int i = 0; !part.isEmpty() && i < ALL.size(); i++) {
            if (ALL.get(i).indexOf(part) > 0) {
                out.add(i);
            }
        }
        return out;
    }

    public static String web(String text) {
        String all = text.trim();
        Matcher page = PAGE.matcher(all);
        return page.matches() ? "https://i.giphy.com/" + page.group(1) + ".gif" : FILE.matcher(all).matches() ? all : null;
    }

    private static boolean letter(int c) {
        return c >= LETTER && c < LETTER + 26;
    }

    public static String signs(String text) {
        int[] in = text.codePoints().filter(c -> c < FLAG).toArray();
        StringBuilder out = new StringBuilder();
        boolean after = false;
        for (int i = 0; i < in.length; i++) {
            int c = in[i];
            if (letter(c) && i + 1 < in.length && letter(in[i + 1]) && emote(FLAG + (c - LETTER) * 26 + in[i + 1] - LETTER)) {
                out.appendCodePoint(FLAG + (c - LETTER) * 26 + in[++i] - LETTER);
                after = true;
            } else if (!after || c != 0xFE0F && c != 0x200D && (c < 0x1F3FB || c > 0x1F3FF)) {
                out.appendCodePoint(c);
                after = emote(c);
            }
        }
        return CODE.matcher(out).replaceAll(m -> Matcher.quoteReplacement(BY_NAME.containsKey(m.group(1)) ? Character.toString(CODES[BY_NAME.get(m.group(1))]) : m.group()));
    }

    public static String words(String text) {
        StringBuilder out = new StringBuilder();
        text.codePoints().forEach(c -> {
            if (c >= FLAG && emote(c)) {
                out.appendCodePoint(LETTER + (c - FLAG) / 26).appendCodePoint(LETTER + (c - FLAG) % 26);
            } else {
                out.appendCodePoint(c);
            }
        });
        return out.toString();
    }
}
