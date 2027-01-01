package dev.timorousshadow.steelfront.client.god;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import it.unimi.dsi.fastutil.longs.Long2DoubleOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

final class FxGeo {
    static final int SAND = 0xE6C688, DUNE = 0xC99C58, GOLD = 0xFFC93C, SUN = 0xFFE9A8, NILE = 0x2FE3CB, BLOOD = 0xFF3D12;
    static final double TAU = Math.PI * 2;

    static final class Ink extends RenderType {
        static final RenderType PAINT = of("paint", TRANSLUCENT_TRANSPARENCY, COLOR_WRITE, LEQUAL_DEPTH_TEST);
        static final RenderType SOLID = of("solid", TRANSLUCENT_TRANSPARENCY, COLOR_DEPTH_WRITE, LEQUAL_DEPTH_TEST);
        static final RenderType GLOW = of("glow", LIGHTNING_TRANSPARENCY, COLOR_WRITE, LEQUAL_DEPTH_TEST);
        static final RenderType XRAY = of("xray", TRANSLUCENT_TRANSPARENCY, COLOR_WRITE, NO_DEPTH_TEST);

        private static RenderType of(String id, TransparencyStateShard blend, WriteMaskStateShard mask, DepthTestStateShard depth) {
            return create("steelfront_god_" + id, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, false,
                CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(blend).setWriteMaskState(mask).setDepthTestState(depth).setLayeringState(VIEW_OFFSET_Z_LAYERING).setCullState(NO_CULL).createCompositeState(false));
        }

        private Ink() {
            super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {
            }, () -> {
            });
        }
    }

    private static final Long2DoubleOpenHashMap FLOORS = new Long2DoubleOpenHashMap();
    private static MultiBufferSource.BufferSource buffers;
    static VertexConsumer paint, solid, glow, xray;
    static Vec3 eye = Vec3.ZERO;
    static Matrix4f m = new Matrix4f();

    private FxGeo() {
    }

    static ClientLevel level() {
        return Minecraft.getInstance().level;
    }

    static void open(Matrix4f pose, Vec3 from) {
        if (buffers == null) {
            buffers = MultiBufferSource.immediateWithBuffers(ImmutableMap.of(Ink.PAINT, new BufferBuilder(65536), Ink.SOLID, new BufferBuilder(16384), Ink.GLOW, new BufferBuilder(65536), Ink.XRAY, new BufferBuilder(4096)), new BufferBuilder(256));
        }
        m = pose;
        eye = from;
        paint = buffers.getBuffer(Ink.PAINT);
        solid = buffers.getBuffer(Ink.SOLID);
        glow = buffers.getBuffer(Ink.GLOW);
        xray = buffers.getBuffer(Ink.XRAY);
    }

    static void close() {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        buffers.endBatch(Ink.SOLID);
        buffers.endBatch(Ink.PAINT);
        buffers.endBatch(Ink.GLOW);
        buffers.endBatch(Ink.XRAY);
    }

    static void forget() {
        FLOORS.clear();
    }

    static double floor(double x, double y, double z) {
        int bx = Mth.floor(x), by = Mth.floor(y), bz = Mth.floor(z);
        long key = BlockPos.asLong(bx, by, bz);
        if (FLOORS.containsKey(key)) {
            return FLOORS.get(key);
        }
        ClientLevel level = level();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        double found = y;
        for (int i = 0; i < 25; i++) {
            p.set(bx, by - 1 + ((i & 1) == 0 ? -i / 2 : i / 2 + 1), bz);
            var shape = level.getBlockState(p).getCollisionShape(level, p);
            if (!shape.isEmpty()) {
                int top = p.getY();
                p.move(0, 1, 0);
                if (level.getBlockState(p).getCollisionShape(level, p).isEmpty()) {
                    found = top + shape.max(Direction.Axis.Y);
                    break;
                }
            }
        }
        FLOORS.put(key, found);
        return found;
    }

    static Vec3 land(double x, double y, double z) {
        return new Vec3(x, floor(x, y, z), z);
    }

    static Vec3 round(double angle) {
        return new Vec3(Math.cos(angle), 0, Math.sin(angle));
    }

    static void dot(VertexConsumer out, double x, double y, double z, int colour, float alpha) {
        out.vertex(m, (float) x, (float) y, (float) z).color(colour >> 16 & 255, colour >> 8 & 255, colour & 255, Mth.clamp(Math.round(alpha * 255), 0, 255)).endVertex();
    }

    static void dot(VertexConsumer out, Vec3 v, int colour, float alpha) {
        dot(out, v.x - eye.x, v.y - eye.y, v.z - eye.z, colour, alpha);
    }

    static void ground(VertexConsumer out, Vec3 mid, double in, double to, double start, double arc, int colour, float near, float far, double lift) {
        if (to <= in || to <= 0 || near <= 0.004f && far <= 0.004f) {
            return;
        }
        in = Math.max(0, in);
        boolean close = eye.distanceToSqr(mid) < (to + 60) * (to + 60);
        int rows = Mth.clamp(Mth.ceil((to - in) / (close ? 1.4 : 3)), 1, 24);
        int cols = Mth.clamp(Mth.ceil(to * arc / (close ? 0.7 : 2.4)), Mth.ceil(arc * 3.2), 220);
        for (int j = 0; j < cols; j++) {
            double p = start + arc * j / cols, q = start + arc * (j + 1) / cols;
            double cp = Math.cos(p), sp = Math.sin(p), cq = Math.cos(q), sq = Math.sin(q), cm = Math.cos((p + q) / 2), sm = Math.sin((p + q) / 2);
            for (int i = 0; i < rows; i++) {
                double f = i / (double) rows, g = (i + 1) / (double) rows, a = Mth.lerp(f, in, to), b = Mth.lerp(g, in, to), c = (a + b) / 2;
                double y = floor(mid.x + cm * c, mid.y, mid.z + sm * c) + lift - eye.y, x = mid.x - eye.x, z = mid.z - eye.z;
                float u = (float) Mth.lerp(f, near, far), v = (float) Mth.lerp(g, near, far);
                dot(out, x + cp * a, y, z + sp * a, colour, u);
                dot(out, x + cq * a, y, z + sq * a, colour, u);
                dot(out, x + cq * b, y, z + sq * b, colour, v);
                dot(out, x + cp * b, y, z + sp * b, colour, v);
            }
        }
    }

    static void wall(VertexConsumer out, Vec3 mid, double r, double tall, int colour, float alpha) {
        int cols = Mth.clamp(Mth.ceil(r * 5), 16, 160);
        for (int j = 0; j < cols; j++) {
            double p = TAU * j / cols, q = TAU * (j + 1) / cols, c = (p + q) / 2;
            double y = floor(mid.x + Math.cos(c) * r, mid.y, mid.z + Math.sin(c) * r);
            stand(out, mid.add(Math.cos(p) * r, 0, Math.sin(p) * r), mid.add(Math.cos(q) * r, 0, Math.sin(q) * r), y, tall, colour, alpha);
        }
    }

    private static void stand(VertexConsumer out, Vec3 a, Vec3 b, double y, double tall, int colour, float alpha) {
        dot(out, a.x - eye.x, y - eye.y, a.z - eye.z, colour, alpha);
        dot(out, b.x - eye.x, y - eye.y, b.z - eye.z, colour, alpha);
        dot(out, b.x - eye.x, y + tall - eye.y, b.z - eye.z, colour, 0);
        dot(out, a.x - eye.x, y + tall - eye.y, a.z - eye.z, colour, 0);
    }

    static void rail(VertexConsumer out, Vec3 from, Vec3 way, double s, double e, double off, double tall, int colour, float alpha) {
        int n = Mth.clamp(Mth.ceil((e - s) / 1.5), 1, 90);
        for (int i = 0; i < n; i++) {
            double p = Mth.lerp(i / (double) n, s, e), q = Mth.lerp((i + 1) / (double) n, s, e), c = (p + q) / 2;
            Vec3 a = from.add(way.x * p - way.z * off, 0, way.z * p + way.x * off), b = from.add(way.x * q - way.z * off, 0, way.z * q + way.x * off);
            stand(out, a, b, floor(from.x + way.x * c - way.z * off, from.y, from.z + way.z * c + way.x * off), tall, colour, alpha);
        }
    }

    static void strip(VertexConsumer out, Vec3 from, Vec3 way, double s, double e, double left, double right, int colour, float near, float far, double lift) {
        if (e <= s || right <= left) {
            return;
        }
        int rows = Mth.clamp(Mth.ceil((e - s) / 1.3), 1, 90), cols = Mth.clamp(Mth.ceil((right - left) / 1.3), 1, 14);
        for (int i = 0; i < rows; i++) {
            double f = i / (double) rows, g = (i + 1) / (double) rows, a = Mth.lerp(f, s, e), b = Mth.lerp(g, s, e);
            float u = (float) Mth.lerp(f, near, far), v = (float) Mth.lerp(g, near, far);
            for (int j = 0; j < cols; j++) {
                double l = Mth.lerp(j / (double) cols, left, right), r = Mth.lerp((j + 1) / (double) cols, left, right);
                double ca = (a + b) / 2, cw = (l + r) / 2, x = from.x - eye.x, z = from.z - eye.z;
                double y = floor(from.x + way.x * ca - way.z * cw, from.y, from.z + way.z * ca + way.x * cw) + lift - eye.y;
                dot(out, x + way.x * a - way.z * l, y, z + way.z * a + way.x * l, colour, u);
                dot(out, x + way.x * a - way.z * r, y, z + way.z * a + way.x * r, colour, u);
                dot(out, x + way.x * b - way.z * r, y, z + way.z * b + way.x * r, colour, v);
                dot(out, x + way.x * b - way.z * l, y, z + way.z * b + way.x * l, colour, v);
            }
        }
    }

    static void ray(VertexConsumer out, Vec3 a, Vec3 b, double wide, int colour, float near, float far) {
        Vec3 p = a.subtract(eye), q = b.subtract(eye), side = q.subtract(p).cross(p.add(q).scale(0.5));
        side = (side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize()).scale(wide);
        for (int s = -1; s <= 1; s += 2) {
            dot(out, p.x + side.x * s, p.y + side.y * s, p.z + side.z * s, colour, 0);
            dot(out, p.x, p.y, p.z, colour, near);
            dot(out, q.x, q.y, q.z, colour, far);
            dot(out, q.x + side.x * s, q.y + side.y * s, q.z + side.z * s, colour, 0);
        }
    }

    static void shaft(Vec3 at, double wide, double tall, int colour, float alpha) {
        Vec3 up = at.add(0, tall, 0);
        ray(paint, at, up, wide, colour, alpha * 0.55f, 0);
        ray(glow, at, up, wide * 1.9, colour, alpha * 0.28f, 0);
        ray(paint, at, up, wide * 0.4, 0xFFF6DC, alpha * 0.9f, 0);
    }

    static void hoop(VertexConsumer out, Vec3 at, Vec3 u, Vec3 v, double in, double to, int colour, float near, float far) {
        int cols = 36;
        for (int i = 0; i < cols; i++) {
            Vec3 p = spin(u, v, TAU * i / cols), q = spin(u, v, TAU * (i + 1) / cols);
            dot(out, at.add(p.scale(in)), colour, near);
            dot(out, at.add(q.scale(in)), colour, near);
            dot(out, at.add(q.scale(to)), colour, far);
            dot(out, at.add(p.scale(to)), colour, far);
        }
    }

    static Vec3 spin(Vec3 u, Vec3 v, double a) {
        return u.scale(Math.cos(a)).add(v.scale(Math.sin(a)));
    }

    static void box(VertexConsumer out, Vec3 at, Vec3 x, Vec3 y, Vec3 z, int colour, float alpha) {
        side(out, at.add(y), x, z, colour, 1, alpha);
        side(out, at.subtract(y), x, z, colour, 0.5f, alpha);
        side(out, at.add(x), y, z, colour, 0.82f, alpha);
        side(out, at.subtract(x), y, z, colour, 0.82f, alpha);
        side(out, at.add(z), x, y, colour, 0.66f, alpha);
        side(out, at.subtract(z), x, y, colour, 0.66f, alpha);
    }

    private static void side(VertexConsumer out, Vec3 c, Vec3 u, Vec3 v, int colour, float shade, float alpha) {
        int k = (int) ((colour >> 16 & 255) * shade) << 16 | (int) ((colour >> 8 & 255) * shade) << 8 | (int) ((colour & 255) * shade);
        dot(out, c.add(u).add(v), k, alpha);
        dot(out, c.add(u).subtract(v), k, alpha);
        dot(out, c.subtract(u).subtract(v), k, alpha);
        dot(out, c.subtract(u).add(v), k, alpha);
    }

    static void frame(VertexConsumer out, Vec3 corner, double grow, double thick, int colour, float alpha) {
        double s = 1 + grow * 2;
        Vec3 at = corner.subtract(grow, grow, grow);
        for (int i = 0; i < 4; i++) {
            double a = (i & 1) * s, b = (i >> 1) * s, h = s / 2;
            box(out, at.add(h, a, b), new Vec3(h, 0, 0), new Vec3(0, thick, 0), new Vec3(0, 0, thick), colour, alpha);
            box(out, at.add(a, h, b), new Vec3(thick, 0, 0), new Vec3(0, h, 0), new Vec3(0, 0, thick), colour, alpha);
            box(out, at.add(a, b, h), new Vec3(thick, 0, 0), new Vec3(0, thick, 0), new Vec3(0, 0, h), colour, alpha);
        }
    }
}
