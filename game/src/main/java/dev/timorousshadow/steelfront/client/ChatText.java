package dev.timorousshadow.steelfront.client;

import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.StringSplitter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;

final class ChatText {
    static final float SIZE = 6.8f;
    static final int PAD = 0xF8F0;
    private static float pad;
    private static final StringSplitter SPLIT = new StringSplitter(ChatText::advance);

    private ChatText() {
    }

    private static Face face(Style style) {
        return style.isBold() ? Face.BOLD : Face.TEXT;
    }

    private static boolean ours(int c, Style style) {
        return style.getFont().equals(Style.DEFAULT_FONT) && c < 0x10000 && Draw.knows(face(style), (char) c);
    }

    private static float advance(int c, Style style) {
        if (c == PAD) {
            return pad;
        }
        return ours(c, style) ? Draw.width(face(style), String.valueOf((char) c), SIZE) : Minecraft.getInstance().font.width(FormattedCharSequence.codepoint(c, style)) * SIZE / 9;
    }

    static List<FormattedCharSequence> wrap(Component text, float width, float first) {
        pad = first;
        return Language.getInstance().getVisualOrder(SPLIT.splitLines(text, Math.max(40, (int) width), Style.EMPTY));
    }

    static Style at(FormattedCharSequence line, float x, float first) {
        pad = first;
        return x < 0 || x > SPLIT.stringWidth(line) ? null : SPLIT.componentStyleAtWidth(line, (int) x);
    }

    static float width(FormattedCharSequence line, float first) {
        pad = first;
        return SPLIT.stringWidth(line);
    }

    static void draw(GuiGraphics g, FormattedCharSequence line, float x, float y, float first, int plain, float alpha) {
        StringBuilder run = new StringBuilder();
        Style[] style = {Style.EMPTY};
        boolean[] ours = {true};
        float[] at = {x};
        Runnable out = () -> {
            if (!run.isEmpty()) {
                at[0] += run(g, run.toString(), style[0], ours[0], at[0], y, plain, alpha);
                run.setLength(0);
            }
        };
        line.accept((i, s, c) -> {
            if (c == PAD) {
                out.run();
                at[0] += first;
                return true;
            }
            boolean mine = ours(c, s);
            if (mine != ours[0] || !s.equals(style[0])) {
                out.run();
                ours[0] = mine;
                style[0] = s;
            }
            run.appendCodePoint(c);
            return true;
        });
        out.run();
    }

    private static float run(GuiGraphics g, String text, Style style, boolean ours, float x, float y, int plain, float alpha) {
        int colour = Draw.fade(0xFF000000 | (style.getColor() == null ? plain : style.getColor().getValue() == 0x5555FF ? 0x7FB2FF : style.getColor().getValue()), alpha);
        float w;
        if (ours) {
            Draw.shaded(g, face(style), text, x, y, SIZE, colour);
            w = Draw.width(face(style), text, SIZE);
        } else {
            var font = Minecraft.getInstance().font;
            Component part = Component.literal(text).withStyle(style);
            w = font.width(part) * SIZE / 9;
            g.flush();
            g.pose().pushPose();
            g.pose().translate(x, y - 0.8f, 0);
            g.pose().scale(SIZE / 9, SIZE / 9, 1);
            g.drawString(font, part, 0, 0, Draw.fade(0xFF000000 | plain, alpha), true);
            g.pose().popPose();
            g.flush();
        }
        if (style.isUnderlined() || style.isStrikethrough()) {
            Draw.rect(g, x, y + (style.isUnderlined() ? SIZE * 0.86f : SIZE * 0.36f), w, 0.6f, colour);
        }
        return w;
    }
}
