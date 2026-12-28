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

    static final java.util.Set<String> SHOWN = new java.util.HashSet<>();
    static final float EMOTE = 9.4f;
    private static final int ACROSS = 42, DOWN = (dev.timorousshadow.steelfront.net.Emotes.ALL.size() + ACROSS - 1) / ACROSS;
    private static final net.minecraft.resources.ResourceLocation SHEET = new net.minecraft.resources.ResourceLocation("steelfront", "textures/emoji.png");

    static boolean secret(Style style) {
        return style.getInsertion() != null && style.getInsertion().startsWith("sf:hide") && !SHOWN.contains(style.getInsertion());
    }

    static void picture(GuiGraphics g, net.minecraft.resources.ResourceLocation from, float x, float y, float w, float h, float u, float v, float uw, float vh, float alpha) {
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
        com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, from);
        com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, alpha);
        var at = g.pose().last().pose();
        var b = com.mojang.blaze3d.vertex.Tesselator.getInstance().getBuilder();
        b.begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
        b.vertex(at, x, y + h, 0).uv(u, v + vh).endVertex();
        b.vertex(at, x + w, y + h, 0).uv(u + uw, v + vh).endVertex();
        b.vertex(at, x + w, y, 0).uv(u + uw, v).endVertex();
        b.vertex(at, x, y, 0).uv(u, v).endVertex();
        com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(b.end());
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    static void emote(GuiGraphics g, int i, float x, float y, float size, float alpha) {
        picture(g, SHEET, x, y, size, size, i % ACROSS / (float) ACROSS, i / ACROSS / (float) DOWN, 1f / ACROSS, 1f / DOWN, alpha);
    }

    private static float advance(int c, Style style) {
        if (dev.timorousshadow.steelfront.net.Emotes.emote(c)) {
            return EMOTE;
        }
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
            if (dev.timorousshadow.steelfront.net.Emotes.emote(c)) {
                out.run();
                if (secret(s)) {
                    Draw.rect(g, at[0], y - 1, EMOTE, SIZE + 1.6f, Draw.fade(0xFF75768A, alpha));
                } else {
                    emote(g, dev.timorousshadow.steelfront.net.Emotes.index(c), at[0] + 0.2f, y - 1.2f, EMOTE - 0.4f, alpha);
                }
                at[0] += EMOTE;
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
        if (secret(style)) {
            w = ours ? Draw.width(face(style), text, SIZE) : Minecraft.getInstance().font.width(Component.literal(text).withStyle(style)) * SIZE / 9;
            Draw.rect(g, x, y - 1, w, SIZE + 1.6f, Draw.fade(0xFF75768A, alpha));
            return w;
        }
        if ("sf:code".equals(style.getInsertion())) {
            float cw = ours ? Draw.width(face(style), text, SIZE) : Minecraft.getInstance().font.width(Component.literal(text).withStyle(style)) * SIZE / 9;
            Draw.rect(g, x - 0.8f, y - 1, cw + 1.6f, SIZE + 1.6f, Draw.fade(0xB0101116, alpha));
        }
        if (ours) {
            if (style.isItalic()) {
                g.flush();
                g.pose().pushPose();
                g.pose().translate(x, y + SIZE * 0.8f, 0);
                g.pose().mulPoseMatrix(new org.joml.Matrix4f().m10(-0.22f));
                Draw.shaded(g, face(style), text, 0, -SIZE * 0.8f, SIZE, colour);
                g.flush();
                g.pose().popPose();
            } else {
                Draw.shaded(g, face(style), text, x, y, SIZE, colour);
            }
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
        if (style.isUnderlined()) {
            Draw.rect(g, x, y + SIZE * 0.9f, w, 0.6f, colour);
        }
        if (style.isStrikethrough()) {
            Draw.rect(g, x, y + SIZE * 0.42f, w, 0.6f, colour);
        }
        return w;
    }
}
