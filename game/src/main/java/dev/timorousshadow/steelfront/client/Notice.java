package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.NoticePacket;
import java.util.ArrayDeque;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

public final class Notice {
    public static final float WIDE = 250, HIGH = 66;
    private static final ArrayDeque<NoticePacket> QUEUE = new ArrayDeque<>();
    private static NoticePacket now;
    private static int age;

    private Notice() {
    }

    private static boolean shown(NoticePacket packet) {
        return Layout.on("alert") && (packet.kind() == NoticePacket.Kind.EVENT && (packet.title().equals("Supply drop") || packet.title().equals("Aircraft down"))
            || packet.kind() == NoticePacket.Kind.WARNING && packet.title().equals("Radiation storm") && packet.text().startsWith("It starts"));
    }

    public static void receive(NoticePacket packet) {
        if (shown(packet)) {
            boolean storm = packet.kind() == NoticePacket.Kind.WARNING;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(storm ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_CHIME.value(), storm ? 0.7f : 1.1f, 0.8f));
            return;
        }
        if (QUEUE.size() < 5) {
            QUEUE.add(packet);
        }
    }

    public static void tick() {
        if (now != null && ++age > now.ticks()) {
            now = null;
        }
        if (now == null && !QUEUE.isEmpty()) {
            now = QUEUE.poll();
            age = 0;
            boolean grave = now.kind() == NoticePacket.Kind.WARNING || now.kind() == NoticePacket.Kind.RESTART;
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(grave ? SoundEvents.NOTE_BLOCK_BELL.value() : SoundEvents.NOTE_BLOCK_CHIME.value(), grave ? 0.7f : 1.1f, 0.8f));
        }
    }

    public static void clear() {
        QUEUE.clear();
        now = null;
    }

    private static int colour(NoticePacket.Kind kind) {
        return switch (kind) {
            case NEWS -> 0xFF4257E8;
            case EVENT -> 0xFFE0A21E;
            case WARNING -> Theme.RED;
            case RESTART -> 0xFFE8702A;
        };
    }

    public static void render(GuiGraphics g, float partial, float w, float h) {
        if (now == null) {
            return;
        }
        Layout.draw(g, "notice", w, h, () -> {
            float[] at = Layout.ALL.get("notice").spot().at(w, h);
            float in = Mth.clamp((age + partial) / 9, 0, 1);
            float out = Mth.clamp((now.ticks() - age - partial) / 9, 0, 1);
            float ease = (1 - (1 - in) * (1 - in) * (1 - in)) * out * out;
            List<String> lines = Draw.wrap(Face.TEXT, now.text(), 7.4f, WIDE - 28);
            int rows = Math.min(3, lines.size());
            float high = 38 + rows * 10;
            float x = at[0];
            float y = at[1] - (1 - ease) * 16;
            int colour = colour(now.kind());
            Theme.plate(g, x, y, WIDE, high, Math.max(0.05f, ease * 0.96f));
            Draw.window(g, x, y, WIDE, high);
            Draw.glow(g, x + WIDE / 2, y + 2, WIDE * 0.5f, 26, Draw.fade(colour, 0.3f * ease));
            Draw.unwindow(g);
            float size = Math.min(13, 13 * (WIDE - 60) / Math.max(1, Draw.width(Face.TITLE, now.title(), 13)));
            float wide = Draw.width(Face.TITLE, now.title(), size);
            Theme.title(g, now.title(), x + WIDE / 2 - wide / 2, y + 9, size, Draw.fade(Draw.mix(colour, 0xFFFFFFFF, 0.25f), ease));
            for (int side = -1; side <= 1; side += 2) {
                Draw.diamond(g, x + WIDE / 2 + side * (wide / 2 + 12), y + 9 + size / 2, 3.2f, Draw.fade(colour, ease));
            }
            for (int i = 0; i < rows; i++) {
                String line = i == 2 && lines.size() > 3 ? Draw.clip(Face.TEXT, lines.get(i) + " " + lines.get(3), 7.4f, WIDE - 28) : lines.get(i);
                Draw.centre(g, Face.TEXT, line, x + WIDE / 2, y + 30 + i * 10, 7.4f, Draw.fade(0xFFE6E4DC, ease));
            }
            float left = 1 - (age + partial) / now.ticks();
            Draw.rect(g, x + 14, y + high - 5, WIDE - 28, 1.6f, Draw.fade(0xFF2A2B33, ease));
            Draw.rect(g, x + WIDE / 2 - (WIDE - 28) * left / 2, y + high - 5, (WIDE - 28) * left, 1.6f, Draw.fade(colour, ease));
        });
    }
}
