package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.timorousshadow.steelfront.net.FieldPacket;
import dev.timorousshadow.steelfront.world.RepulsorBlock;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class Fields {
    private record Hit(BlockPos pos, int range, Vec3 at, long start) {
    }

    private static final class Wall {
        final int range;
        final long start = Util.getMillis();
        final float[] ground;
        long read;

        Wall(int range) {
            this.range = range;
            ground = new float[Math.max(96, range * 3) + 1];
        }
    }

    private static final class Glow extends RenderType {
        static final RenderType TYPE = create("steelfront_field", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 262144, false, true,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));

        private Glow() {
            super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {
            }, () -> {
            });
        }
    }

    private static final float[] ROWS = {0, 0.35f, 1.6f, 3.4f, 5.6f, 8};
    private static final float[] FADE = {1, 0.5f, 0.36f, 0.25f, 0.13f, 0};
    private static final int STAY = 14000, WAVE = 1500, FLASH = 900;
    private static final Map<BlockPos, Wall> WALLS = new HashMap<>();
    private static final Map<BlockPos, Long> POSTS = new HashMap<>();
    private static final List<Hit> HITS = new ArrayList<>();
    private static ClientLevel world;

    private Fields() {
    }

    public static void receive(FieldPacket p) {
        if (p.hit() == null) {
            WALLS.put(p.pos(), new Wall(p.range()));
        } else if (HITS.size() < 40) {
            HITS.add(new Hit(p.pos(), p.range(), p.hit(), Util.getMillis()));
        }
    }

    public static void seen(BlockPos pos) {
        if (POSTS.size() < 64 || POSTS.containsKey(pos)) {
            POSTS.put(pos, Util.getMillis());
        }
    }

    private static float ground(ClientLevel level, double x, double z, float none) {
        int bx = Mth.floor(x), bz = Mth.floor(z);
        if (!level.getChunkSource().hasChunk(bx >> 4, bz >> 4)) {
            return none;
        }
        int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz);
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos(bx, top - 1, bz);
        for (int i = 0; i < 24; i++) {
            BlockState state = level.getBlockState(at);
            if (!state.isAir() && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS)) {
                break;
            }
            at.move(0, -1, 0);
            top--;
        }
        return top;
    }

    private static float base(ClientLevel level, BlockPos pos) {
        return ground(level, pos.getX(), pos.getZ(), pos.getY()) - pos.getY() > 12 ? pos.getY() : Float.NaN;
    }

    private static float height(ClientLevel level, double x, double z, BlockPos pos, float deep) {
        return Float.isNaN(deep) ? ground(level, x, z, Float.NaN) : deep;
    }

    private static void corner(VertexConsumer out, Matrix4f m, double x, double y, double z, float alpha, float white) {
        out.vertex(m, (float) x, (float) y, (float) z).color(0.24f + 0.7f * white, 0.95f, 0.3f + 0.6f * white, Mth.clamp(alpha, 0, 1)).endVertex();
    }

    private static void ring(VertexConsumer out, Matrix4f m, Vec3 at, double inner, double outer, float near, float far) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48, b = Math.PI * 2 * (i + 1) / 48;
            corner(out, m, at.x + Math.cos(a) * inner, at.y, at.z + Math.sin(a) * inner, near, 0);
            corner(out, m, at.x + Math.cos(b) * inner, at.y, at.z + Math.sin(b) * inner, near, 0);
            corner(out, m, at.x + Math.cos(b) * outer, at.y, at.z + Math.sin(b) * outer, far, 0.2f);
            corner(out, m, at.x + Math.cos(a) * outer, at.y, at.z + Math.sin(a) * outer, far, 0.2f);
        }
    }

    private static void wall(VertexConsumer out, Matrix4f m, Vec3 mid, double radius, float[] ground, Vec3 camera, float tall, float strength, double time) {
        int n = ground.length - 1;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
            if (Float.isNaN(ground[i]) || Float.isNaN(ground[i + 1])) {
                continue;
            }
            double ax = mid.x + Math.cos(a) * radius, az = mid.z + Math.sin(a) * radius, bx = mid.x + Math.cos(b) * radius, bz = mid.z + Math.sin(b) * radius;
            double ay = ground[i] - camera.y, by = ground[i + 1] - camera.y;
            float sa = strength * (0.72f + 0.28f * (float) Math.sin(a * radius * 0.35 + time * 2.4)), sb = strength * (0.72f + 0.28f * (float) Math.sin(b * radius * 0.35 + time * 2.4));
            for (int r = 0; r + 1 < ROWS.length; r++) {
                float lo = ROWS[r] * tall, hi = ROWS[r + 1] * tall, white = r == 0 ? 0.55f : 0;
                corner(out, m, ax, ay + lo, az, FADE[r] * sa, white);
                corner(out, m, bx, by + lo, bz, FADE[r] * sb, white);
                corner(out, m, bx, by + hi, bz, FADE[r + 1] * sb, 0);
                corner(out, m, ax, ay + hi, az, FADE[r + 1] * sa, 0);
            }
            if (i % 2 == 0) {
                double lx = (bx - ax) * 0.07, lz = (bz - az) * 0.07;
                corner(out, m, ax, ay, az, 0.95f * sa, 0.6f);
                corner(out, m, ax + lx, ay, az + lz, 0.95f * sa, 0.6f);
                corner(out, m, ax + lx, ay + 8 * tall, az + lz, 0, 0.2f);
                corner(out, m, ax, ay + 8 * tall, az, 0, 0.2f);
            }
            for (int r = 1; r <= 3; r++) {
                double at = r * 1.9 * tall;
                float line = strength * (0.7f - r * 0.16f);
                corner(out, m, ax, ay + at, az, line, 0.4f);
                corner(out, m, bx, by + at, bz, line, 0.4f);
                corner(out, m, bx, by + at + 0.09, bz, line, 0.4f);
                corner(out, m, ax, ay + at + 0.09, az, line, 0.4f);
            }
            float up = (float) ((time * 0.45) % 1) * 7 * tall, thin = 0.5f * strength * (1 - up / (8 * tall));
            corner(out, m, ax, ay + up, az, 0, 0);
            corner(out, m, bx, by + up, bz, 0, 0);
            corner(out, m, bx, by + up + 0.3, bz, thin, 0.4f);
            corner(out, m, ax, ay + up + 0.3, az, thin, 0.4f);
        }
    }

    private static void patch(VertexConsumer out, Matrix4f m, Hit hit, Vec3 camera, float age) {
        double cx = hit.pos.getX() + 0.5, cz = hit.pos.getZ() + 0.5, turn = Math.atan2(hit.at.z - cz, hit.at.x - cx), y = hit.at.y + 1;
        double size = 1 + 3.2 * Math.sqrt(age);
        float glow = (1 - age) * (1 - age);
        int n = 24;
        for (int ring = 0; ring < 2; ring++) {
            double in = ring == 0 ? 0 : size * 0.72, on = ring == 0 ? size * 0.72 : size;
            float near = ring == 0 ? 0.8f * glow : 0.45f * glow, far = ring == 0 ? 0.45f * glow : glow;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * i / n, b = Math.PI * 2 * (i + 1) / n;
                double[][] at = {{Math.cos(a) * in, Math.sin(a) * in}, {Math.cos(b) * in, Math.sin(b) * in}, {Math.cos(b) * on, Math.sin(b) * on}, {Math.cos(a) * on, Math.sin(a) * on}};
                for (int k = 0; k < 4; k++) {
                    double t = turn + at[k][0] / hit.range;
                    corner(out, m, cx + Math.cos(t) * hit.range - camera.x, y + at[k][1] - camera.y, cz + Math.sin(t) * hit.range - camera.z, k < 2 ? near : far, 0.5f);
                }
            }
        }
    }

    public static void world(PoseStack stack, Vec3 camera) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != world) {
            world = mc.level;
            WALLS.clear();
            POSTS.clear();
            HITS.clear();
        }
        if (mc.level == null || WALLS.isEmpty() && POSTS.isEmpty() && HITS.isEmpty()) {
            return;
        }
        long now = Util.getMillis();
        double time = now % 1000000 / 1000.0;
        WALLS.entrySet().removeIf(e -> now - e.getValue().start > STAY || mc.level.isLoaded(e.getKey()) && !(mc.level.getBlockState(e.getKey()).getBlock() instanceof RepulsorBlock));
        HITS.removeIf(h -> now - h.start >= FLASH);
        POSTS.entrySet().removeIf(e -> now - e.getValue() > 6000 || !(mc.level.getBlockState(e.getKey()).getBlock() instanceof RepulsorBlock));
        var buffers = mc.renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(Glow.TYPE);
        Matrix4f m = stack.last().pose();
        WALLS.forEach((pos, w) -> {
            Vec3 mid = pos.getCenter().subtract(camera);
            float age = now - w.start, deep = base(mc.level, pos);
            if (now - w.read > 1000) {
                w.read = now;
                int n = w.ground.length - 1;
                for (int i = 0; i <= n; i++) {
                    double a = Math.PI * 2 * i / n;
                    w.ground[i] = height(mc.level, pos.getX() + 0.5 + Math.cos(a) * w.range, pos.getZ() + 0.5 + Math.sin(a) * w.range, pos, deep);
                }
            }
            if (age < WAVE) {
                float k = age / WAVE;
                double radius = Math.max(0.5, w.range * (1 - (1 - k) * (1 - k)));
                float[] low = new float[97];
                for (int i = 0; i < 97; i++) {
                    double a = Math.PI * 2 * i / 96;
                    low[i] = height(mc.level, pos.getX() + 0.5 + Math.cos(a) * radius, pos.getZ() + 0.5 + Math.sin(a) * radius, pos, deep);
                }
                wall(out, m, mid, radius, low, camera, 0.55f, 1, time);
                double back = Math.max(0, radius - 5 - w.range * 0.12);
                float[] last = null;
                for (int step = 0; step <= 4; step++) {
                    double here = back + (radius - back) * step / 4, was = back + (radius - back) * (step - 1) / 4;
                    float[] next = step == 4 ? low : new float[97];
                    for (int i = 0; i < 97 && step < 4; i++) {
                        double a = Math.PI * 2 * i / 96;
                        next[i] = height(mc.level, pos.getX() + 0.5 + Math.cos(a) * here, pos.getZ() + 0.5 + Math.sin(a) * here, pos, deep);
                    }
                    for (int i = 0; i < 96 && last != null; i++) {
                        float top = Math.max(Math.max(last[i], last[i + 1]), Math.max(next[i], next[i + 1])), bottom = Math.min(Math.min(last[i], last[i + 1]), Math.min(next[i], next[i + 1]));
                        if (!(top - bottom < 5)) {
                            continue;
                        }
                        double a = Math.PI * 2 * i / 96, b = Math.PI * 2 * (i + 1) / 96;
                        float from = 0.75f * (step - 1) / 4, to = 0.75f * step / 4;
                        corner(out, m, mid.x + Math.cos(a) * was, last[i] - camera.y + 0.12, mid.z + Math.sin(a) * was, from, 0);
                        corner(out, m, mid.x + Math.cos(b) * was, last[i + 1] - camera.y + 0.12, mid.z + Math.sin(b) * was, from, 0);
                        corner(out, m, mid.x + Math.cos(b) * here, next[i + 1] - camera.y + 0.12, mid.z + Math.sin(b) * here, to, 0.2f);
                        corner(out, m, mid.x + Math.cos(a) * here, next[i] - camera.y + 0.12, mid.z + Math.sin(a) * here, to, 0.2f);
                    }
                    last = next;
                }
            }
            float in = Mth.clamp((age - WAVE * 0.8f) / 700, 0, 1), away = Mth.clamp((STAY - age) / 2500, 0, 1);
            if (in > 0) {
                wall(out, m, mid, w.range, w.ground, camera, in, away, time);
            }
        });
        HITS.forEach(h -> patch(out, m, h, camera, (now - h.start) / (float) FLASH));
        POSTS.keySet().forEach(pos -> {
            BlockState state = mc.level.getBlockState(pos);
            int tier = state.getValue(RepulsorBlock.TIER);
            Vec3 mid = pos.getCenter().subtract(camera);
            double beat = (time / 2.6 + (pos.asLong() & 7) / 8.0) % 1;
            double r = 0.7 + beat * (2 + tier * 1.4);
            float glow = (float) ((1 - beat) * (0.35 + tier * 0.08));
            ring(out, m, mid.add(0, -0.44, 0), Math.max(0.6, r - 0.8), r, 0, glow);
            double top = mid.y - 0.5 + RepulsorBlock.tip(tier);
            double up = 0.6 + tier * 0.5, wide = 0.05 + tier * 0.02;
            float beam = 0.35f + 0.12f * (float) Math.sin(time * 3);
            for (int s = 0; s < 2; s++) {
                double dx = s == 0 ? wide : 0, dz = s == 0 ? 0 : wide;
                corner(out, m, mid.x - dx, top, mid.z - dz, beam, 0.4f);
                corner(out, m, mid.x + dx, top, mid.z + dz, beam, 0.4f);
                corner(out, m, mid.x + dx, top + up, mid.z + dz, 0, 0);
                corner(out, m, mid.x - dx, top + up, mid.z - dz, 0, 0);
            }
        });
        buffers.endBatch(Glow.TYPE);
    }
}
