package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.timorousshadow.steelfront.client.ui.Draw;
import dev.timorousshadow.steelfront.client.ui.Draw.Face;
import dev.timorousshadow.steelfront.client.ui.Theme;
import dev.timorousshadow.steelfront.net.RelicPackets;
import dev.timorousshadow.steelfront.net.RelicPackets.Fx;
import dev.timorousshadow.steelfront.relic.RelicState;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "steelfront", value = Dist.CLIENT)
public final class RelicFx {
    private record Live(Fx fx, long start) {
    }

    static final class Light extends RenderType {
        static final RenderType GLOW = create("steelfront_relic_glow", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, true,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(LIGHTNING_TRANSPARENCY).setWriteMaskState(COLOR_WRITE).setCullState(NO_CULL).createCompositeState(false));
        static final RenderType SOLID = create("steelfront_relic_solid", DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, 65536, false, true,
            CompositeState.builder().setShaderState(POSITION_COLOR_SHADER).setTransparencyState(TRANSLUCENT_TRANSPARENCY).setCullState(NO_CULL).createCompositeState(false));

        private Light() {
            super("", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> {
            }, () -> {
            });
        }
    }

    private static final List<Live> LIVE = new ArrayList<>();
    private static ClientLevel world;

    private RelicFx() {
    }

    public static void start() {
        Fx.listener = fx -> {
            if (fx.kind().ordinal() > Fx.Kind.BURST.ordinal()) {
                RelicShow.play(fx);
                return;
            }
            if (LIVE.size() < 160) {
                LIVE.add(new Live(fx, Util.getMillis()));
            }
            burst(fx);
        };
        RelicPackets.State.changed = id -> {
            Minecraft mc = Minecraft.getInstance();
            Player p = mc.level == null ? null : mc.level.getPlayerByUUID(id);
            if (p != null) {
                p.refreshDimensions();
            }
        };
        RelicPackets.Verdict.listener = name -> Minecraft.getInstance().setScreen(ModScreen.about(name));
    }

    private static void burst(Fx fx) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        RandomSource r = level.random;
        if (fx.kind() == Fx.Kind.FIRE) {
            Vec3 way = fx.to().subtract(fx.from()).normalize();
            for (int i = 0; i < 170; i++) {
                Vec3 v = way.scale(0.9 + r.nextDouble() * 1.1).add(r.nextGaussian() * 0.13, r.nextGaussian() * 0.13, r.nextGaussian() * 0.13);
                level.addParticle(i % 5 == 0 ? ParticleTypes.LARGE_SMOKE : i % 5 == 1 ? ParticleTypes.DRAGON_BREATH : i % 9 == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, true, fx.from().x, fx.from().y, fx.from().z, v.x, v.y, v.z);
            }
        } else if (fx.kind() == Fx.Kind.BURST) {
            for (int i = 0; i < 70; i++) {
                level.addParticle(ParticleTypes.END_ROD, true, fx.from().x, fx.from().y, fx.from().z, r.nextGaussian() * 0.25, r.nextGaussian() * 0.25, r.nextGaussian() * 0.25);
            }
        }
    }

    static void dot(VertexConsumer out, Matrix4f m, Vec3 v, int colour, float alpha) {
        out.vertex(m, (float) v.x, (float) v.y, (float) v.z).color(colour >> 16 & 255, colour >> 8 & 255, colour & 255, Mth.clamp(Math.round(alpha * 255), 0, 255)).endVertex();
    }

    static void beam(VertexConsumer out, Matrix4f m, Vec3 a, Vec3 b, double wide, int colour, float alpha) {
        Vec3 way = b.subtract(a), side = way.cross(a.add(b).scale(0.5));
        side = side.lengthSqr() < 1e-6 ? new Vec3(1, 0, 0) : side.normalize();
        for (int layer = 0; layer < 3; layer++) {
            Vec3 w = side.scale(wide * (layer == 0 ? 2.6 : layer == 1 ? 1.2 : 0.45));
            int c = layer == 2 ? 0xFFFFFF : colour;
            float k = alpha * (layer == 0 ? 0.3f : layer == 1 ? 0.55f : 0.95f);
            dot(out, m, a.add(w), c, 0);
            dot(out, m, a, c, k);
            dot(out, m, b, c, k);
            dot(out, m, b.add(w), c, 0);
            dot(out, m, a.subtract(w), c, 0);
            dot(out, m, a, c, k);
            dot(out, m, b, c, k);
            dot(out, m, b.subtract(w), c, 0);
        }
    }

    static void ring(VertexConsumer out, Matrix4f m, Vec3 at, Vec3 u, Vec3 v, double inner, double outer, int colour, float near, float far) {
        for (int i = 0; i < 48; i++) {
            double a = Math.PI * 2 * i / 48, b = Math.PI * 2 * (i + 1) / 48;
            Vec3 p = u.scale(Math.cos(a)).add(v.scale(Math.sin(a))), q = u.scale(Math.cos(b)).add(v.scale(Math.sin(b)));
            dot(out, m, at.add(p.scale(inner)), colour, near);
            dot(out, m, at.add(q.scale(inner)), colour, near);
            dot(out, m, at.add(q.scale(outer)), colour, far);
            dot(out, m, at.add(p.scale(outer)), colour, far);
        }
    }

    static void ball(VertexConsumer out, Matrix4f m, Vec3 at, double r, int colour, float alpha, boolean edge) {
        int rows = 14, cols = 24;
        for (int i = 0; i < rows; i++) {
            double a = Math.PI * i / rows - Math.PI / 2, b = Math.PI * (i + 1) / rows - Math.PI / 2;
            for (int j = 0; j < cols; j++) {
                double s = Math.PI * 2 * j / cols, t = Math.PI * 2 * (j + 1) / cols;
                for (double[] k : new double[][]{{a, s}, {b, s}, {b, t}, {a, t}}) {
                    Vec3 n = new Vec3(Math.cos(k[0]) * Math.cos(k[1]), Math.sin(k[0]), Math.cos(k[0]) * Math.sin(k[1])), p = at.add(n.scale(r));
                    float rim = edge ? (float) Math.pow(1 - Math.abs(n.dot(p.normalize())), 2) : alpha >= 1 ? 1 : (float) Math.pow(n.dot(p.normalize()), 2);
                    dot(out, m, p, colour, alpha * (edge ? 0.24f + 0.76f * rim : rim));
                }
            }
        }
    }

    private static void bolt(VertexConsumer out, Matrix4f m, Vec3 a, Vec3 b, long seed, double wide, int colour, float alpha, int forks) {
        RandomSource r = RandomSource.create(seed);
        int n = Math.max(5, (int) (a.distanceTo(b) / 2.4));
        double sway = a.distanceTo(b) / n * 0.55;
        Vec3 last = a;
        for (int i = 1; i <= n; i++) {
            Vec3 next = i == n ? b : a.lerp(b, i / (double) n).add(r.nextGaussian() * sway, r.nextGaussian() * sway * 0.4, r.nextGaussian() * sway);
            beam(out, m, last, next, wide, colour, alpha);
            if (forks > 0 && r.nextInt(3) == 0) {
                Vec3 off = next.add(r.nextGaussian() * sway * 3, (b.y - a.y) / n * 2.5, r.nextGaussian() * sway * 3);
                bolt(out, m, next, off, r.nextLong(), wide * 0.45, colour, alpha * 0.8f, 0);
            }
            last = next;
        }
    }

    @SubscribeEvent
    public static void world(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != world) {
            world = mc.level;
            LIVE.clear();
        }
        if (LIVE.isEmpty()) {
            return;
        }
        long now = Util.getMillis();
        LIVE.removeIf(l -> now - l.start >= l.fx.life());
        Vec3 eye = event.getCamera().getPosition();
        var buffers = mc.renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(Light.GLOW);
        Matrix4f m = event.getPoseStack().last().pose();
        Vec3 x = new Vec3(1, 0, 0), y = new Vec3(0, 1, 0), z = new Vec3(0, 0, 1);
        for (Live l : LIVE) {
            Fx f = l.fx;
            float k = (now - l.start) / (float) f.life(), fade = 1 - k;
            Vec3 a = f.from().subtract(eye), b = f.to().subtract(eye);
            switch (f.kind()) {
                case BEAM -> beam(out, m, a, b, f.size() * (0.5 + 0.5 * fade), f.colour(), fade);
                case BOLT -> bolt(out, m, a, b, l.start + (now - l.start) / 70, 0.22 * f.size(), f.colour(), fade * (0.7f + 0.3f * Mth.sin(now * 0.09f)), 3);
                case RING -> {
                    double r = f.size() * (1 - (1 - k) * (1 - k));
                    ring(out, m, a, x, z, Math.max(0, r - f.size() * 0.25), r, f.colour(), 0, fade);
                    ring(out, m, a, x, z, r, r + 0.15, f.colour(), fade, 0);
                }
                case SHIELD -> {
                    Vec3 n = a.subtract(b).normalize(), u = n.cross(y).normalize(), v = n.cross(u);
                    for (int row = -2; row <= 2; row++) {
                        for (int col = -2; col <= 2; col++) {
                            double px = (col + (row & 1) * 0.5) * 0.42, py = row * 0.36, d = Math.sqrt(px * px + py * py);
                            float g = fade * Mth.clamp(1.2f - (float) Math.abs(d - k * 1.4), 0, 1);
                            if (d < 1.05) {
                                Vec3 c = a.add(u.scale(px)).add(v.scale(py)).subtract(n.scale(d * d * 0.35));
                                for (int s = 0; s < 6; s++) {
                                    double p = Math.PI / 3 * s + Math.PI / 6, q = p + Math.PI / 3;
                                    Vec3 e = u.scale(Math.cos(p)).add(v.scale(Math.sin(p))), h = u.scale(Math.cos(q)).add(v.scale(Math.sin(q)));
                                    dot(out, m, c, f.colour(), g * 0.2f);
                                    dot(out, m, c, f.colour(), g * 0.2f);
                                    dot(out, m, c.add(h.scale(0.22)), f.colour(), g);
                                    dot(out, m, c.add(e.scale(0.22)), f.colour(), g);
                                }
                            }
                        }
                    }
                }
                case DOME -> {
                    float in = Math.min(1, (now - l.start) / 500f), off = Math.min(1, (f.life() - (now - l.start)) / 400f);
                    ball(out, m, a, f.size() * (1 - (1 - in) * (1 - in)), f.colour(), 0.4f * off, true);
                    for (int i = 0; i < 3; i++) {
                        double lat = ((now % 6000) / 6000.0 + i / 3.0) % 1 * Math.PI / 2, r = Math.cos(lat) * f.size() * in;
                        ring(out, m, a.add(0, Math.sin(lat) * f.size() * in, 0), x, z, r - 0.12, r + 0.12, f.colour(), 0.5f * off, 0.5f * off);
                    }
                }
                case FIRE -> {
                    Vec3 way = b.subtract(a);
                    for (int i = 0; i < 22; i++) {
                        double at = i / 21.0 * Math.min(1, k * 2.6), r = f.size() * (0.12 + 0.8 * at);
                        Vec3 c = a.add(way.scale(at)).add(Mth.sin(now * 0.02f + i * 2) * r * 0.2, Mth.cos(now * 0.017f + i * 3) * r * 0.2, 0);
                        ball(out, m, c, r, i < 7 ? 0xFFC060 : 0xFF6A20, 0.4f * fade, false);
                        ball(out, m, c, r * 0.55, 0xFFE8A0, 0.35f * fade, false);
                    }
                }
                case BURST -> {
                    double r = f.size() * Math.sqrt(k);
                    ball(out, m, a, r, f.colour(), 0.8f * fade * fade, true);
                    ball(out, m, a, r * 0.6, 0xFFFFFF, 0.35f * fade * fade * fade, false);
                }
                default -> {
                }
            }
        }
        buffers.endBatch(Light.GLOW);
    }

    @SubscribeEvent
    public static void input(MovementInputUpdateEvent event) {
        if (RelicState.has(event.getEntity(), RelicState.FROZEN)) {
            var in = event.getInput();
            in.forwardImpulse = in.leftImpulse = 0;
            in.jumping = in.shiftKeyDown = in.up = in.down = in.left = in.right = false;
            event.getEntity().setDeltaMovement(Vec3.ZERO);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !event.player.level().isClientSide || RelicState.CLIENT.isEmpty()) {
            return;
        }
        Player p = event.player;
        int mask = RelicState.mask(p);
        if (mask == 0) {
            return;
        }
        var level = p.level();
        RandomSource r = level.random;
        float size = RelicState.size(p);
        if ((mask & RelicState.BOOTS) != 0) {
            if (p instanceof LocalPlayer me && !me.getAbilities().flying) {
                Vec3 now = me.getDeltaMovement();
                BlockPos under = BlockPos.containing(me.getX(), me.getY() - 0.12, me.getZ());
                if (!me.isShiftKeyDown() && !level.getFluidState(under).isEmpty() && level.getFluidState(under.above()).isEmpty() && !me.isEyeInFluidType(level.getFluidState(under).getFluidType())) {
                    double top = under.getY() + level.getFluidState(under).getHeight(level, under);
                    if (me.getY() < top + 0.14) {
                        me.setDeltaMovement(now.x, me.input.jumping ? 0.45 : Math.max(0, (top + 0.05 - me.getY()) * 0.6), now.z);
                        me.setOnGround(true);
                    }
                }
                if (me.horizontalCollision && me.input.forwardImpulse > 0) {
                    me.setDeltaMovement(now.x, 0.5, now.z);
                }
            }
            if (p.walkAnimation.speed() > 0.3f) {
                boolean wet = !level.getFluidState(BlockPos.containing(p.getX(), p.getY() - 0.2, p.getZ())).isEmpty();
                for (int i = 0; i < 6; i++) {
                    level.addParticle(wet ? ParticleTypes.SPLASH : ParticleTypes.CLOUD, p.getRandomX(0.6), p.getY() + 0.1, p.getRandomZ(0.6), 0, wet ? 0.3 : 0.02, 0);
                }
                level.addParticle(ParticleTypes.END_ROD, p.getRandomX(0.4), p.getY() + 0.1, p.getRandomZ(0.4), 0, 0.01, 0);
            }
        }
        if ((mask & RelicState.WINGS) != 0 && !p.onGround()) {
            Vec3 back = Vec3.directionFromRotation(0, p.yBodyRot), side = Vec3.directionFromRotation(0, p.yBodyRot + 90);
            for (int s = -1; s <= 1; s += 2) {
                Vec3 at = p.position().add(0, 1.3 * size, 0).subtract(back.scale(0.4)).add(side.scale(s * (0.6 + r.nextDouble() * 1.4)));
                level.addParticle(r.nextInt(3) == 0 ? ParticleTypes.LAVA : ParticleTypes.FLAME, at.x, at.y + r.nextDouble() * 0.5, at.z, 0, -0.04, 0);
            }
        }
        if ((mask & RelicState.STORM) != 0) {
            Vec3 at = p.position().add(0, p.getBbHeight() + 1.5, 0);
            for (int i = 0; i < 6; i++) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, at.x + r.nextGaussian() * 1.2, at.y - r.nextDouble() * 2.5, at.z + r.nextGaussian() * 1.2, 0, 0, 0);
                level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x + r.nextGaussian() * 0.5, at.y + r.nextGaussian() * 0.12, at.z + r.nextGaussian() * 0.5, 0, 0, 0);
            }
            level.addParticle(ParticleTypes.FALLING_WATER, at.x + r.nextGaussian() * 0.6, at.y - 0.2, at.z + r.nextGaussian() * 0.6, 0, 0, 0);
            if (r.nextInt(28) == 0) {
                Fx.listener.accept(new Fx(Fx.Kind.BOLT, at, at.add(r.nextGaussian() * 0.9, -1.2, r.nextGaussian() * 0.9), 0.14f, 220, 0xC8B8FF));
            }
        }
        if ((mask & RelicState.SUIT) != 0 && !p.onGround() && p.getAbilities().flying | !(p instanceof LocalPlayer)) {
            Vec3 side = Vec3.directionFromRotation(0, p.yBodyRot + 90).scale(0.15);
            for (int s = -1; s <= 1; s += 2) {
                level.addParticle(ParticleTypes.SOUL_FIRE_FLAME, p.getX() + side.x * s, p.getY(), p.getZ() + side.z * s, 0, -0.22, 0);
            }
        }
    }

    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void grow(RenderPlayerEvent.Pre event) {
        float size = event.isCanceled() ? 1 : RelicState.size(event.getEntity());
        event.getPoseStack().pushPose();
        event.getPoseStack().scale(size, size, size);
        if (event.isCanceled()) {
            event.getPoseStack().popPose();
        }
    }

    @SubscribeEvent
    public static void grow(RenderPlayerEvent.Post event) {
        event.getPoseStack().popPose();
    }

    private static void corner(GuiGraphics g, float x, float y, int sx, int sy, int colour) {
        Draw.rect(g, sx > 0 ? x : x - 26, sy > 0 ? y : y - 1.4f, 26, 1.4f, colour);
        Draw.rect(g, sx > 0 ? x : x - 1.4f, sy > 0 ? y : y - 16, 1.4f, 16, colour);
    }

    public static void hud(GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer p = mc.player;
        if (p == null || mc.options.hideGui && !Boolean.getBoolean("steelfront.relichud")) {
            return;
        }
        if (RelicState.has(p, RelicState.FROZEN)) {
            g.fill(0, 0, w, h, 0x409FE8FF);
            Draw.centre(g, Face.TITLE, "Time is stopped", w / 2f, h * 0.3f, 18, 0xFFFFFFFF);
        }
        if (!RelicState.has(p, RelicState.SUIT)) {
            return;
        }
        float in = Mth.clamp((System.currentTimeMillis() - RelicState.SINCE.getOrDefault(p.getUUID(), 0L) - 900) / 500f, 0, 1);
        if (in <= 0) {
            return;
        }
        int c = Draw.fade(0xFF66F0E0, in), dim = Draw.fade(0x9066F0E0, in);
        float cx = w / 2f, cy = h / 2f, sx = 118 + 40 * (1 - in), sy = 66 + 20 * (1 - in);
        corner(g, cx - sx, cy - sy, 1, 1, c);
        corner(g, cx + sx, cy - sy, -1, 1, c);
        corner(g, cx - sx, cy + sy, 1, -1, c);
        corner(g, cx + sx, cy + sy, -1, -1, c);
        Vec3 v = p.getDeltaMovement();
        int speed = (int) Math.round(p.position().distanceTo(new Vec3(p.xo, p.yo, p.zo)) * 20);
        Draw.text(g, Face.PIXEL, "SPEED", cx - sx + 5, cy - 9, 6, dim);
        Draw.text(g, Face.BOLD, speed + " m/s", cx - sx + 5, cy - 1, 9, c);
        Draw.right(g, Face.PIXEL, "HEIGHT", cx + sx - 5, cy - 9, 6, dim);
        Draw.right(g, Face.BOLD, p.getBlockY() + " m", cx + sx - 5, cy - 1, 9, c);
        int deg = Math.floorMod(Math.round(p.getYRot()) + 180, 360);
        for (int i = -4; i <= 4; i++) {
            int mark = Math.floorMod((deg / 15 + i) * 15, 360);
            float x = cx + i * 20 - deg % 15 * 20 / 15f;
            boolean main = mark % 90 == 0;
            Draw.rect(g, x, cy - sy + 3, 0.8f, main ? 6 : 3, main ? c : dim);
            if (main) {
                Draw.centre(g, Face.PIXEL, new String[]{"N", "E", "S", "W"}[mark / 90], x, cy - sy + 11, 7, c);
            }
        }
        if (mc.crosshairPickEntity instanceof net.minecraft.world.entity.LivingEntity e) {
            String text = e.getName().getString() + "  " + Math.round(e.getHealth()) + "/" + Math.round(e.getMaxHealth());
            Draw.centre(g, Face.PIXEL, text, cx, cy + sy - 12, 7, c);
        } else {
            Draw.centre(g, Face.PIXEL, "SHIELD UP", cx, cy + sy - 12, 6, dim);
        }
    }
}
