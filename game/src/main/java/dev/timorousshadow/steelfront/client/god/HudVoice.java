package dev.timorousshadow.steelfront.client.god;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

final class HudVoice {
    private static final float ROOM = 264, SIZE = 9.4f, PITCH = 13.4f, STAY = 1.3f, FADE = 0.9f;
    private static final Map<String, Script> SCRIPTS = new HashMap<>();
    private static Script now;
    private static Voice voice;
    private static String note = "";
    private static long noted;
    private static long since;
    private static float duck = 1;

    record Word(String text, float at, boolean loud) {
    }

    record Script(String id, String mood, List<Word> words, float start, float end) {
    }

    private record Look(int ink, int loud, float fade, float shake, float wave, float sink, float pop) {
    }

    private static final class Voice extends AbstractTickableSoundInstance {
        private boolean cut;

        Voice(SoundEvent sound) {
            super(sound, SoundSource.VOICE, SoundInstance.createUnseededRandom());
            relative = true;
            attenuation = Attenuation.NONE;
            volume = 1;
        }

        @Override
        public void tick() {
            if (cut) {
                volume = Math.max(0, volume - 0.14f);
                if (volume <= 0) {
                    stop();
                }
            }
        }

        @Override
        public boolean canStartSilent() {
            return true;
        }
    }
    private HudVoice() {
    }

    static void load() {
        try (var in = HudVoice.class.getResourceAsStream("/steelfront/god_lines.json")) {
            JsonObject root = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), JsonObject.class);
            root.entrySet().forEach(e -> SCRIPTS.put(e.getKey(), script(e.getKey(), e.getValue().getAsJsonObject())));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static float weight(String word) {
        return word.replaceAll("[^A-Za-z]", "").length() + 1.5f + (word.endsWith("...") ? 7 : word.matches(".*[.?!]") ? 5 : word.endsWith(",") ? 3 : 0);
    }

    private static Script script(String id, JsonObject o) {
        float start = o.get("start").getAsFloat(), end = o.get("end").getAsFloat(), all = 0, at = 0;
        String[] raw = o.get("text").getAsString().split(" ");
        for (int i = 0; i < raw.length; i++) {
            all += i == raw.length - 1 ? raw[i].length() : weight(raw[i]);
        }
        List<Word> words = new ArrayList<>();
        for (String w : raw) {
            String letters = w.replaceAll("[^A-Za-z]", "");
            words.add(new Word(w, start + (end - start) * at / all, letters.length() > 1 && letters.equals(letters.toUpperCase(java.util.Locale.ROOT))));
            at += weight(w);
        }
        return new Script(id, o.get("mood").getAsString(), words, start, end);
    }

    static void say(String line) {
        if (line.startsWith("!")) {
            note = line.substring(1);
            noted = System.currentTimeMillis();
            return;
        }
        Script next = SCRIPTS.get(line);
        if (next == null) {
            return;
        }
        if (voice != null) {
            voice.cut = true;
        }
        now = next;
        since = System.currentTimeMillis();
        voice = new Voice(Content.sound("god_" + line));
        GodHud.line = line;
        Minecraft.getInstance().getSoundManager().play(voice);
    }

    static void clear() {
        if (voice != null) {
            Minecraft.getInstance().getSoundManager().stop(voice);
        }
        voice = null;
        now = null;
        duck = 1;
        note = "";
        GodHud.speaking = false;
        GodHud.line = "";
    }

    static void hold(long gone) {
        since += gone;
    }

    static float duck() {
        return duck;
    }

    static void tick(Minecraft mc, long time) {
        float t = (time - since) / 1000f;
        boolean heard = now != null && t < now.end + 0.8f;
        duck = heard ? Math.max(0.22f, duck - 0.08f) : Math.min(1, duck + 0.04f);
        if (heard) {
            GodHud.hush(mc);
        }
        GodHud.speaking = now != null && t >= now.start - 0.05f && t <= now.end + 0.15f;
        if (now != null && t > now.end + STAY + FADE) {
            now = null;
            GodHud.line = "";
        }
    }

    static boolean shown(long time) {
        return now != null || time - noted < 3000 && !note.isEmpty();
    }

    private static Look look(String mood) {
        return switch (mood) {
            case "dread" -> new Look(0xFFE8DCC2, 0xFFFFC65A, 0.85f, 0, 0, -3, 0.25f);
            case "pride" -> new Look(0xFFFFE9B4, 0xFFFFC22E, 0.35f, 0, 0, 3, 0.5f);
            case "contempt" -> new Look(0xFFD8D2BC, 0xFFFFD98A, 0.3f, 0, 0, 0, 0.35f);
            case "command" -> new Look(0xFFFFF2D2, 0xFF58F0DE, 0.14f, 0.25f, 0, 0, 0.8f);
            case "anger" -> new Look(0xFFFFD2A8, 0xFFFF7A2E, 0.14f, 0.7f, 0, 0, 0.7f);
            case "fury" -> new Look(0xFFFFB49C, 0xFFFF3A22, 0.08f, 1.5f, 0, 0, 1);
            case "grief" -> new Look(0xFF9DB6CC, 0xFFC2D6E8, 0.95f, 0, 0, 4, 0.1f);
            case "fear" -> new Look(0xFFE2E8D4, 0xFFFFFFFF, 0.18f, 0.9f, 0, 0, 0.3f);
            case "tired" -> new Look(0xFFCDBB98, 0xFFEBCB88, 0.9f, 0, 0, 3, 0.15f);
            case "joy" -> new Look(0xFFFFE08A, 0xFFFFB81E, 0.25f, 0, 1.3f, 0, 0.6f);
            default -> new Look(0xFFEAD9B4, 0xFFFFD070, 0.45f, 0, 0, -1, 0.3f);
        };
    }

    private static float wide(Word w) {
        return w.loud ? Draw.width(Face.TITLE, w.text, SIZE * 0.94f) : Draw.width(Face.BOLD, w.text, SIZE);
    }

    static void draw(GuiGraphics g, float w, float bottom, long time) {
        float age = (time - noted) / 1000f;
        if (!note.isEmpty() && age < 3) {
            float in = Mth.clamp(age / 0.2f, 0, 1) * Mth.clamp((3 - age) / 0.4f, 0, 1), wide = Draw.width(Face.BOLD, note, 7.4f);
            GodHud.band(g, w / 2, bottom + 1, wide / 2 + 24, 12, Draw.fade(0xC0101115, in));
            Draw.centre(g, Face.BOLD, note, w / 2, bottom + 3.4f, 7.4f, Draw.fade(Theme.WHITE, in));
        }
        if (now != null) {
            draw(g, w, bottom, now, (time - since) / 1000f, time);
        }
    }

    private static float width(List<Word> line, float gap) {
        float w = -gap;
        for (Word word : line) {
            w += gap + wide(word);
        }
        return w;
    }

    private static List<List<Word>> lines(Script s, float gap, float room) {
        List<List<Word>> lines = new ArrayList<>();
        lines.add(new ArrayList<>());
        for (Word word : s.words) {
            List<Word> line = lines.get(lines.size() - 1);
            if (!line.isEmpty() && width(line, gap) + gap + wide(word) > room) {
                lines.add(line = new ArrayList<>());
            }
            line.add(word);
        }
        return lines;
    }

    static Script script(String id) {
        return SCRIPTS.get(id);
    }

    static void draw(GuiGraphics g, float w, float bottom, Script s, float t, long time) {
        float out = 1 - Mth.clamp((t - s.end - STAY) / FADE, 0, 1), in = Mth.clamp((t - s.start + 0.5f) / 0.5f, 0, 1) * out;
        if (in <= 0) {
            return;
        }
        float gap = Draw.width(Face.BOLD, " ", SIZE) + 0.6f;
        List<List<Word>> lines = lines(s, gap, ROOM);
        for (float room = ROOM - 6; room > 60; room -= 6) {
            List<List<Word>> tight = lines(s, gap, room);
            if (tight.size() > lines.size()) {
                break;
            }
            lines = tight;
        }
        List<Float> widths = lines.stream().map(l -> width(l, gap)).toList();
        Look look = look(s.mood);
        float cx = w / 2, high = lines.size() * PITCH + 9, top = bottom - high, most = widths.stream().max(Float::compare).orElse(0f) / 2 + 24;
        GodHud.band(g, cx, top - 4, most, high + 4, Draw.fade(0xB4100B06, in));
        String who = s.id.equals("omen") ? "A voice under the sand" : "Osiris";
        float ww = Draw.width(Face.PIXEL, who, 6) / 2;
        Draw.centre(g, Face.PIXEL, who, cx, top, 6, Draw.fade(0xFFD9A441, in));
        for (int side = -1; side <= 1; side += 2) {
            Draw.diamond(g, cx + side * (ww + 6), top + 1.9f, 1.6f, Draw.fade(0xFF2FB9AC, in));
        }
        for (int i = 0; i < lines.size(); i++) {
            float x = cx - widths.get(i) / 2, base = top + 9 + i * PITCH + 7.6f;
            for (Word word : lines.get(i)) {
                float age = t - word.at + 0.06f, wide = wide(word);
                if (age > 0) {
                    word(g, word, look, x, base, wide, age, out, time);
                }
                x += wide + gap;
            }
        }
    }

    private static void word(GuiGraphics g, Word word, Look look, float x, float base, float wide, float age, float out, long time) {
        float in = Mth.clamp(age / look.fade, 0, 1), soft = 1 - (1 - in) * (1 - in), alpha = soft * out;
        float fresh = Math.max(0, 1 - age / 0.9f), shake = look.shake * (word.loud ? 1.5f : 1) * (0.25f + 0.75f * fresh);
        long seed = time / 33 * 31 + (long) (word.at * 100);
        float dx = (GodHud.roll(seed) - 0.5f) * 2 * shake, dy = (GodHud.roll(seed + 7) - 0.5f) * 2 * shake + (1 - soft) * look.sink - (float) Math.sin(time % 100_000 / 260.0 + word.at * 2.4) * look.wave * 0.6f;
        float grow = word.loud ? 1 + look.pop * 0.55f * (float) Math.pow(Math.max(0, 1 - age / 0.28f), 2) : 1;
        Face face = word.loud ? Face.TITLE : Face.BOLD;
        float size = word.loud ? SIZE * 0.94f : SIZE, cap = word.loud ? size : size * 0.7f, mid = x + wide / 2, lift = base - cap / 2;
        int ink = word.loud ? Draw.mix(look.loud, 0xFFFFFFFF, fresh * 0.5f) : look.ink;
        if (word.loud) {
            Draw.glow(g, mid, lift, wide * 0.72f + 5, 11, Draw.fade(look.loud, (0.2f + 0.3f * fresh) * alpha));
        }
        float s = size * grow, tx = mid - wide * grow / 2 + dx, ty = lift - cap * grow / 2 + dy;
        Draw.text(g, face, word.text, tx + 0.7f, ty + 0.8f, s, Draw.fade(0xE0000000, alpha));
        Draw.text(g, face, word.text, tx, ty, s, Draw.fade(ink, alpha));
    }
}
