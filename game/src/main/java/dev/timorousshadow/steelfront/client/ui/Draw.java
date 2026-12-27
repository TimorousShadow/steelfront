package dev.timorousshadow.steelfront.client.ui;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.client.MeshModel;
import dev.timorousshadow.steelfront.client.VehicleRenderer;
import java.io.IOException;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class Draw {
    public enum Face { TEXT, BOLD, PIXEL, TITLE }

    private record Glyph(float advance, float[] box) {
    }

    private record FaceData(float cap, Map<Character, Glyph> glyphs) {
    }

    private static final class Layer extends RenderType {
        static final RenderType SDF = create("steelfront_sdf", DefaultVertexFormat.POSITION_COLOR_TEX, VertexFormat.Mode.QUADS, 2048, false, true,
            CompositeState.builder().setShaderState(new ShaderStateShard(() -> shader)).setTextureState(new RenderStateShard.TextureStateShard(Steelfront.id("ui/glyphs.png"), true, false))
                .setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).createCompositeState(false));
        static final RenderType SHAPE = create("steelfront_shape", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 2048, false, true,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).createCompositeState(false));

        private Layer() {
            super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {
            }, () -> {
            });
        }
    }

    public static ShaderInstance shader;
    private static final Map<Face, FaceData> FACES = new HashMap<>();
    public static float scale = 1;
    private static RenderType last;

    private Draw() {
    }

    public static void load() {
        FACES.clear();
        try (Reader reader = Minecraft.getInstance().getResourceManager().openAsReader(Steelfront.id("ui/glyphs.json"))) {
            JsonObject root = new Gson().fromJson(reader, JsonObject.class);
            for (Face face : List.of(Face.TEXT, Face.BOLD, Face.PIXEL)) {
                JsonObject data = root.getAsJsonObject("faces").getAsJsonObject(face.name().toLowerCase());
                Map<Character, Glyph> glyphs = new HashMap<>();
                data.getAsJsonObject("glyphs").entrySet().forEach(e -> {
                    float[] v = floats(e.getValue().getAsJsonArray());
                    glyphs.put(e.getKey().charAt(0), new Glyph(v[0], v.length > 1 ? java.util.Arrays.copyOfRange(v, 1, 9) : null));
                });
                FACES.put(face, new FaceData(data.get("cap").getAsFloat(), glyphs));
            }
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    private static float[] floats(JsonArray array) {
        float[] out = new float[array.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = array.get(i).getAsFloat();
        }
        return out;
    }

    private static boolean known(FaceData face, String text) {
        for (int i = 0; i < text.length(); i++) {
            if (!face.glyphs.containsKey(text.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean knows(Face face, char c) {
        FaceData data = FACES.get(face);
        return data != null && data.glyphs.containsKey(c);
    }

    private static String plain(String text) {
        return text.indexOf('\u00A7') < 0 ? text : net.minecraft.ChatFormatting.stripFormatting(text);
    }

    public static float width(Face face, String raw, float size) {
        String text = plain(raw);
        if (face == Face.TITLE) {
            return Block.known(text) ? Block.width(text, size) : width(Face.PIXEL, text, size * 1.3f);
        }
        FaceData data = FACES.get(face);
        if (!known(data, text)) {
            return Minecraft.getInstance().font.width(text) * size / 9;
        }
        float w = 0;
        for (int i = 0; i < text.length(); i++) {
            w += data.glyphs.get(text.charAt(i)).advance;
        }
        return (face == Face.PIXEL && w > 0 ? w - 0.125f : w) * size;
    }

    public static float text(GuiGraphics g, Face face, String raw, float x, float y, float size, int colour) {
        String text = plain(raw);
        note(g, "T", x, y, width(face, text, size), half(face, size) * 2, colour, face + " " + text);
        if (face == Face.TITLE) {
            return Block.known(text) ? Block.draw(shapes(g), g.pose().last().pose(), text, x, y, size, colour) : text(g, Face.PIXEL, text, x, y + size * 0.1f, size * 1.3f, colour);
        }
        FaceData data = FACES.get(face);
        if (!known(data, text)) {
            g.pose().pushPose();
            g.pose().translate(x, y, 0);
            g.pose().scale(size / 9, size / 9, 1);
            g.drawString(Minecraft.getInstance().font, text, 0, 0, colour, false);
            g.pose().popPose();
            return width(face, text, size);
        }
        VertexConsumer out = layer(g, Layer.SDF);
        Matrix4f pose = g.pose().last().pose();
        float base = y + data.cap * size;
        float at = x;
        for (int i = 0; i < text.length(); i++) {
            Glyph glyph = data.glyphs.get(text.charAt(i));
            float[] b = glyph.box;
            if (b != null) {
                sprite(out, pose, at + b[0] * size, base + b[1] * size, at + b[2] * size, base + b[3] * size, b[4], b[5], b[6], b[7], colour);
            }
            at += glyph.advance * size;
        }
        return at - x;
    }

    public static void right(GuiGraphics g, Face face, String text, float x, float y, float size, int colour) {
        text(g, face, text, x - width(face, text, size), y, size, colour);
    }

    public static float half(Face face, float size) {
        return size * switch (face) {
            case TITLE -> 0.5f;
            case PIXEL -> 0.3125f;
            default -> 0.35f;
        };
    }

    public static void mid(GuiGraphics g, Face face, String text, float x, float y, float size, int colour) {
        centre(g, face, text, x, y - half(face, size), size, colour);
    }

    public static List<String> audit;

    private static void note(GuiGraphics g, String kind, float x, float y, float w, float h, int colour, String text) {
        if (audit == null) {
            return;
        }
        Matrix4f m = g.pose().last().pose();
        String site = StackWalker.getInstance().walk(s -> s.filter(f -> !f.getClassName().contains(".ui.") && !f.getMethodName().contains("lambda$lift")).findFirst().map(f -> f.getFileName() + ":" + f.getLineNumber()).orElse("?"));
        String via = StackWalker.getInstance().walk(s -> s.filter(f -> !f.getClassName().endsWith(".Draw")).findFirst().map(f -> f.getMethodName() + ":" + f.getLineNumber()).orElse("?"));
        audit.add(String.join("\t", kind, String.valueOf(m.m30() + x * m.m00()), String.valueOf(m.m31() + y * m.m11()), String.valueOf(w * m.m00()), String.valueOf(h * m.m11()), String.valueOf(m.m00()), Integer.toHexString(colour), site, via, text.replace('\n', ' ')));
    }

    public static void centre(GuiGraphics g, Face face, String text, float x, float y, float size, int colour) {
        text(g, face, text, x - width(face, text, size) / 2, y, size, colour);
    }

    public static void shaded(GuiGraphics g, Face face, String text, float x, float y, float size, int colour) {
        text(g, face, text, x + 0.6f, y + 0.6f, size, fade(0xD0000000, (colour >>> 24) / 255f));
        text(g, face, text, x, y, size, colour);
    }

    public static String clip(Face face, String raw, float size, float width) {
        String text = net.minecraft.ChatFormatting.stripFormatting(raw);
        if (width(face, text, size) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty() && width(face, cut + "...", size) > width) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut.stripTrailing() + "...";
    }

    public static List<String> wrap(Face face, String text, float size, float width) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (!line.isEmpty() && width(face, line + " " + word, size) > width) {
                lines.add(line.toString());
                line.setLength(0);
            }
            line.append(line.isEmpty() ? "" : " ").append(word);
        }
        lines.add(line.toString());
        return lines;
    }

    private static void sprite(VertexConsumer out, Matrix4f pose, float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int c) {
        out.vertex(pose, x0, y0, 0).color(c).uv(u0, v0).endVertex();
        out.vertex(pose, x0, y1, 0).color(c).uv(u0, v1).endVertex();
        out.vertex(pose, x1, y1, 0).color(c).uv(u1, v1).endVertex();
        out.vertex(pose, x1, y0, 0).color(c).uv(u1, v0).endVertex();
    }

    public static void window(GuiGraphics g, float x, float y, float w, float h) {
        g.flush();
        com.mojang.blaze3d.platform.Window screen = Minecraft.getInstance().getWindow();
        org.joml.Matrix4f pose = g.pose().last().pose();
        double unit = screen.getGuiScale();
        int left = (int) Math.round((pose.m00() * x + pose.m30()) * unit);
        int top = (int) Math.round((pose.m11() * y + pose.m31()) * unit);
        int right = (int) Math.round((pose.m00() * (x + w) + pose.m30()) * unit);
        int bottom = (int) Math.round((pose.m11() * (y + h) + pose.m31()) * unit);
        com.mojang.blaze3d.systems.RenderSystem.enableScissor(left, screen.getHeight() - bottom, Math.max(0, right - left), Math.max(0, bottom - top));
    }

    public static void unwindow(GuiGraphics g) {
        g.flush();
        com.mojang.blaze3d.systems.RenderSystem.disableScissor();
    }

    public static void lift(GuiGraphics g, float z, Runnable draw) {
        g.flush();
        g.pose().pushPose();
        g.pose().translate(0, 0, z);
        draw.run();
        g.flush();
        g.pose().popPose();
    }

    public static int fade(int colour, float alpha) {
        return Math.round((colour >>> 24) * Math.max(0, Math.min(1, alpha))) << 24 | colour & 0xFFFFFF;
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s < 32; s += 8) {
            int p = a >>> s & 255;
            int q = b >>> s & 255;
            out |= Math.round(p + (q - p) * t) << s;
        }
        return out;
    }

    private static float pixel() {
        return 0.5f / ((float) Minecraft.getInstance().getWindow().getGuiScale() * scale);
    }

    private static VertexConsumer shapes(GuiGraphics g) {
        return layer(g, Layer.SHAPE);
    }

    private static VertexConsumer layer(GuiGraphics g, RenderType type) {
        if (last != type) {
            g.flush();
            last = type;
        }
        return g.bufferSource().getBuffer(type);
    }

    private static void quad(VertexConsumer out, Matrix4f pose, float ax, float ay, int ac, float bx, float by, int bc, float cx, float cy, int cc, float dx, float dy, int dc) {
        out.vertex(pose, ax, ay, 0).color(ac).endVertex();
        out.vertex(pose, bx, by, 0).color(bc).endVertex();
        out.vertex(pose, cx, cy, 0).color(cc).endVertex();
        out.vertex(pose, dx, dy, 0).color(dc).endVertex();
    }

    public static void rect(GuiGraphics g, float x, float y, float w, float h, int colour) {
        note(g, "R", x, y, w, h, colour, "");
        quad(shapes(g), g.pose().last().pose(), x, y, colour, x, y + h, colour, x + w, y + h, colour, x + w, y, colour);
    }

    public static void vertical(GuiGraphics g, float x, float y, float w, float h, int top, int bottom) {
        note(g, "R", x, y, w, h, top, "");
        quad(shapes(g), g.pose().last().pose(), x, y, top, x, y + h, bottom, x + w, y + h, bottom, x + w, y, top);
    }

    public static void sideways(GuiGraphics g, float x, float y, float w, float h, int left, int right) {
        quad(shapes(g), g.pose().last().pose(), x, y, left, x, y + h, left, x + w, y + h, right, x + w, y, right);
    }

    public static void diamond(GuiGraphics g, float x, float y, float r, int colour) {
        convex(g, colour, x, y - r, x + r, y, x, y + r, x - r, y);
    }

    public static void rhomb(GuiGraphics g, float x, float y, float r, float t, int colour) {
        line(g, x, y - r, x + r, y, t, colour);
        line(g, x + r, y, x, y + r, t, colour);
        line(g, x, y + r, x - r, y, t, colour);
        line(g, x - r, y, x, y - r, t, colour);
    }

    public static void glow(GuiGraphics g, float x, float y, float rx, float ry, int colour) {
        VertexConsumer out = shapes(g);
        Matrix4f pose = g.pose().last().pose();
        for (int ring = 0; ring < 6; ring++) {
            float a = ring / 6f;
            float b = (ring + 1) / 6f;
            int inner = fade(colour, (1 - a) * (1 - a));
            int outer = fade(colour, (1 - b) * (1 - b));
            for (int i = 0; i < 28; i++) {
                double p = Math.PI * 2 * i / 28;
                double q = Math.PI * 2 * (i + 1) / 28;
                float pc = (float) Math.cos(p) * rx;
                float ps = (float) Math.sin(p) * ry;
                float qc = (float) Math.cos(q) * rx;
                float qs = (float) Math.sin(q) * ry;
                quad(out, pose, x + pc * a, y + ps * a, inner, x + pc * b, y + ps * b, outer, x + qc * b, y + qs * b, outer, x + qc * a, y + qs * a, inner);
            }
        }
    }

    public static void ellipse(GuiGraphics g, float x, float y, float rx, float ry, float t, int colour) {
        for (int i = 0; i < 40; i++) {
            double a = Math.PI * 2 * i / 40;
            double b = Math.PI * 2 * (i + 1) / 40;
            line(g, x + (float) Math.cos(a) * rx, y + (float) Math.sin(a) * ry, x + (float) Math.cos(b) * rx, y + (float) Math.sin(b) * ry, t, colour);
        }
    }

    public static void frame(GuiGraphics g, float x, float y, float w, float h, float t, int colour) {
        rect(g, x, y, w, t, colour);
        rect(g, x, y + h - t, w, t, colour);
        rect(g, x, y + t, t, h - 2 * t, colour);
        rect(g, x + w - t, y + t, t, h - 2 * t, colour);
    }

    public static void convex(GuiGraphics g, int colour, float... p) {
        VertexConsumer out = shapes(g);
        Matrix4f pose = g.pose().last().pose();
        int n = p.length / 2;
        float cx = 0;
        float cy = 0;
        for (int i = 0; i < n; i++) {
            cx += p[i * 2] / n;
            cy += p[i * 2 + 1] / n;
        }
        float f = pixel();
        int clear = colour & 0xFFFFFF;
        float[] in = new float[p.length];
        float[] ex = new float[p.length];
        for (int i = 0; i < n; i++) {
            float dx = p[i * 2] - cx;
            float dy = p[i * 2 + 1] - cy;
            float d = Math.max(0.001f, (float) Math.hypot(dx, dy));
            in[i * 2] = p[i * 2] - dx / d * f;
            in[i * 2 + 1] = p[i * 2 + 1] - dy / d * f;
            ex[i * 2] = p[i * 2] + dx / d * f;
            ex[i * 2 + 1] = p[i * 2 + 1] + dy / d * f;
        }
        for (int i = 0; i < n; i++) {
            int a = i * 2;
            int b = (i + 1) % n * 2;
            quad(out, pose, cx, cy, colour, in[a], in[a + 1], colour, in[b], in[b + 1], colour, cx, cy, colour);
            quad(out, pose, in[a], in[a + 1], colour, ex[a], ex[a + 1], clear, ex[b], ex[b + 1], clear, in[b], in[b + 1], colour);
        }
    }

    public static void round(GuiGraphics g, float x, float y, float w, float h, float r, int colour) {
        int steps = 5;
        float[] p = new float[(steps + 1) * 8];
        int k = 0;
        float[][] corners = {{x + w - r, y + h - r, 0}, {x + r, y + h - r, 90}, {x + r, y + r, 180}, {x + w - r, y + r, 270}};
        for (float[] c : corners) {
            for (int i = 0; i <= steps; i++) {
                double a = Math.toRadians(c[2] + 90.0 * i / steps);
                p[k++] = c[0] + (float) Math.cos(a) * r;
                p[k++] = c[1] + (float) Math.sin(a) * r;
            }
        }
        convex(g, colour, p);
    }

    public static void disc(GuiGraphics g, float x, float y, float r, int colour) {
        int n = Math.max(20, (int) (r * 3));
        float[] p = new float[n * 2];
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n;
            p[i * 2] = x + (float) Math.cos(a) * r;
            p[i * 2 + 1] = y + (float) Math.sin(a) * r;
        }
        convex(g, colour, p);
    }

    public static void arc(GuiGraphics g, float x, float y, float r0, float r1, float from, float to, int colour) {
        if (to <= from) {
            return;
        }
        VertexConsumer out = shapes(g);
        Matrix4f pose = g.pose().last().pose();
        int n = Math.max(3, (int) ((to - from) / 360 * Mth.clamp(r1 * 4, 40, 200)));
        float f = pixel();
        int clear = colour & 0xFFFFFF;
        for (int i = 0; i < n; i++) {
            double a = Math.toRadians(from + (to - from) * i / n - 90);
            double b = Math.toRadians(from + (to - from) * (i + 1) / n - 90);
            float ac = (float) Math.cos(a);
            float as = (float) Math.sin(a);
            float bc = (float) Math.cos(b);
            float bs = (float) Math.sin(b);
            ring(out, pose, x, y, ac, as, bc, bs, r0 - f, clear, r0 + f, colour);
            ring(out, pose, x, y, ac, as, bc, bs, r0 + f, colour, r1 - f, colour);
            ring(out, pose, x, y, ac, as, bc, bs, r1 - f, colour, r1 + f, clear);
        }
    }

    private static void ring(VertexConsumer out, Matrix4f pose, float x, float y, float ac, float as, float bc, float bs, float r0, int c0, float r1, int c1) {
        quad(out, pose, x + ac * r0, y + as * r0, c0, x + ac * r1, y + as * r1, c1, x + bc * r1, y + bs * r1, c1, x + bc * r0, y + bs * r0, c0);
    }

    public static void line(GuiGraphics g, float x0, float y0, float x1, float y1, float w, int colour) {
        float d = (float) Math.hypot(x1 - x0, y1 - y0);
        if (d < 0.001f) {
            return;
        }
        float nx = -(y1 - y0) / d;
        float ny = (x1 - x0) / d;
        float f = pixel();
        float in = Math.max(0, w / 2 - f);
        float ex = w / 2 + f;
        int clear = colour & 0xFFFFFF;
        VertexConsumer out = shapes(g);
        Matrix4f pose = g.pose().last().pose();
        quad(out, pose, x0 + nx * in, y0 + ny * in, colour, x1 + nx * in, y1 + ny * in, colour, x1 - nx * in, y1 - ny * in, colour, x0 - nx * in, y0 - ny * in, colour);
        for (int s = -1; s <= 1; s += 2) {
            quad(out, pose, x0 + nx * in * s, y0 + ny * in * s, colour, x1 + nx * in * s, y1 + ny * in * s, colour, x1 + nx * ex * s, y1 + ny * ex * s, clear, x0 + nx * ex * s, y0 + ny * ex * s, clear);
        }
    }

    public static void spoke(GuiGraphics g, float x, float y, float r0, float r1, float angle, float w, int colour) {
        double a = Math.toRadians(angle - 90);
        float c = (float) Math.cos(a);
        float s = (float) Math.sin(a);
        line(g, x + c * r0, y + s * r0, x + c * r1, y + s * r1, w, colour);
    }

    public static void model(GuiGraphics g, ItemStack stack, float x, float y, float scale, float pitch, float yaw, float roll) {
        g.flush();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 120);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.ZP.rotationDegrees(roll));
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        Lighting.setupForFlatItems();
        Minecraft mc = Minecraft.getInstance();
        mc.getItemRenderer().renderStatic(stack, stack.getItem().getClass().getName().startsWith("com.tacz.") ? ItemDisplayContext.FIXED : ItemDisplayContext.NONE, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, pose, g.bufferSource(), mc.level, 0);
        g.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }

    public static void item(GuiGraphics g, ItemStack stack, float x, float y, float size) {
        note(g, "I", x, y, size, size, -1, stack.getItem().toString());
        g.flush();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(size / 16, size / 16, 1);
        g.renderItem(stack, 0, 0);
        g.pose().popPose();
    }

    public static void vehicle(GuiGraphics g, String id, float x, float y, float scale, float pitch, float yaw, float turret, float gun, float tint) {
        if (dev.timorousshadow.steelfront.client.Vault.sealed()) {
            return;
        }
        MeshModel mesh = MeshModel.get(id);
        g.flush();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 100);
        pose.scale(scale, -scale, scale);
        pose.mulPose(Axis.XP.rotationDegrees(pitch));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
        pose.translate(0, -20, -20);
        Lighting.setupForFlatItems();
        VertexConsumer out = g.bufferSource().getBuffer(mesh.layer);
        VehicleRenderer.draw(mesh, pose, out, LightTexture.FULL_BRIGHT, tint, turret, gun, 0, 0, 0);
        if (mesh.track != null) {
            mesh.renderTrack(-1, 0, pose, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tint);
            mesh.renderTrack(1, 0, pose, out, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, tint);
        }
        g.flush();
        Lighting.setupFor3DItems();
        pose.popPose();
    }
}
