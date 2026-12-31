package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.world.Current;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

@Mod.EventBusSubscriber(modid = "steelfront", value = Dist.CLIENT)
public final class CurrentFx {
    private static final class Streak {
        double x, y, z, ox, oz, vx, vz;
        int age, life;
        float wide;
    }

    private static final List<Streak> FOAM = new ArrayList<>();
    private static ClientLevel world;

    private CurrentFx() {
    }

    @SubscribeEvent
    public static void player(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.player instanceof LocalPlayer me) || me != Minecraft.getInstance().player || me.isSpectator()) {
            return;
        }
        if (me.getVehicle() instanceof Boat boat) {
            if (boat.getControllingPassenger() == me && boat.isInWater()) {
                Current.carry(boat, 0.1);
            }
        } else if (!me.isPassenger() && me.isInWater() && !me.getAbilities().flying) {
            Current.carry(me, me.isSprinting() ? 0.1 : 0.2);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.isPaused()) {
            return;
        }
        if (mc.level != world) {
            world = mc.level;
            FOAM.clear();
        }
        if (mc.level == null || mc.player == null) {
            return;
        }
        if (mc.player.tickCount % 2 == 0) {
            Current.items(mc.level, mc.player);
        }
        FOAM.removeIf(s -> ++s.age >= s.life);
        for (Streak s : FOAM) {
            s.ox = s.x;
            s.oz = s.z;
            if (s.age % 4 == 0) {
                Vec3 flow = Current.at(mc.level, new Vec3(s.x, s.y - 0.3, s.z));
                if (flow.lengthSqr() < 1.0E-4) {
                    s.age = Math.max(s.age, s.life - 6);
                } else {
                    s.vx += (flow.x - s.vx) * 0.5;
                    s.vz += (flow.z - s.vz) * 0.5;
                }
            }
            s.x += s.vx;
            s.z += s.vz;
        }
        ParticleStatus amount = mc.options.particles().get();
        int most = amount == ParticleStatus.ALL ? 420 : amount == ParticleStatus.DECREASED ? 180 : 50;
        RandomSource random = mc.level.random;
        Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
        for (int i = 0; i < 40 && FOAM.size() < most; i++) {
            spawn(mc.level, eye.x + (random.nextDouble() - 0.5) * 64, mc.level.getSeaLevel() - 1, eye.z + (random.nextDouble() - 0.5) * 64, random);
        }
        for (int i = 0; i < 24 && FOAM.size() < most; i++) {
            spawn(mc.level, eye.x + (random.nextDouble() - 0.5) * 24, Mth.floor(eye.y + (random.nextDouble() - 0.6) * 12), eye.z + (random.nextDouble() - 0.5) * 24, random);
        }
        for (BlockPos fan : Current.fans(mc.level)) {
            var state = mc.level.getBlockState(fan);
            if (fan.distToCenterSqr(eye) > 48 * 48 || !state.hasProperty(MachineBlock.LIT) || !state.getValue(MachineBlock.LIT) || amount == ParticleStatus.MINIMAL && random.nextInt(4) > 0) {
                continue;
            }
            Direction to = state.getValue(MachineBlock.FACING);
            int far = Current.open(mc.level, fan, to);
            for (int i = 0; i < 8 && far > 0; i++) {
                double along = 0.7 + random.nextDouble() * (far - 0.5), a = random.nextDouble() * Math.PI * 2, r = random.nextDouble() * 0.8;
                double side = Math.cos(a) * r, x = fan.getX() + 0.5 + to.getStepX() * along + to.getStepZ() * side, y = fan.getY() + 0.6 + Math.sin(a) * r, z = fan.getZ() + 0.5 + to.getStepZ() * along + to.getStepX() * side;
                double speed = 0.45 * (1 - along / 20);
                mc.level.addParticle(ParticleTypes.BUBBLE, x, y, z, to.getStepX() * speed, 0, to.getStepZ() * speed);
            }
        }
    }

    private static void spawn(ClientLevel level, double x, int y, double z, RandomSource random) {
        BlockPos at = BlockPos.containing(x, y, z);
        var water = level.getFluidState(at);
        if (!water.is(FluidTags.WATER) || !level.getBlockState(at.above()).isAir()) {
            return;
        }
        double top = y + water.getHeight(level, at);
        Vec3 flow = Current.at(level, new Vec3(x, top - 0.3, z));
        double speed = flow.horizontalDistance();
        if (speed < 0.02) {
            return;
        }
        Streak s = new Streak();
        s.x = s.ox = x;
        s.y = top + 0.012;
        s.z = s.oz = z;
        s.vx = flow.x;
        s.vz = flow.z;
        s.life = speed > 0.12 && !water.isSource() ? 12 + random.nextInt(8) : 40 + random.nextInt(40);
        s.wide = 0.03f + random.nextFloat() * 0.06f;
        FOAM.add(s);
        if (!water.isSource() && speed > 0.12) {
            level.addParticle(ParticleTypes.SPLASH, x, top + 0.05, z, flow.x, 0.05, flow.z);
        }
    }

    @SubscribeEvent
    public static void draw(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || FOAM.isEmpty()) {
            return;
        }
        Vec3 eye = event.getCamera().getPosition();
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        VertexConsumer out = buffers.getBuffer(RelicFx.Light.GLOW);
        var stack = event.getPoseStack();
        stack.pushPose();
        stack.translate(-eye.x, -eye.y, -eye.z);
        Matrix4f m = stack.last().pose();
        float partial = event.getPartialTick();
        for (Streak s : FOAM) {
            double speed = Math.hypot(s.vx, s.vz);
            if (speed < 1.0E-3) {
                continue;
            }
            float show = Mth.sin(Mth.PI * Math.min(1, (s.age + partial) / s.life)) * (float) Math.min(0.65, 0.25 + speed * 2);
            double x = Mth.lerp(partial, s.ox, s.x), z = Mth.lerp(partial, s.oz, s.z), dx = s.vx / speed, dz = s.vz / speed, half = 0.15 + speed * 3.5;
            float wx = (float) (-dz * s.wide), wz = (float) (dx * s.wide), y = (float) s.y;
            float ax = (float) (x - dx * half), az = (float) (z - dz * half), bx = (float) (x + dx * half), bz = (float) (z + dz * half);
            out.vertex(m, ax - wx, y, az - wz).color(0.85f, 0.95f, 1, 0).endVertex();
            out.vertex(m, ax + wx, y, az + wz).color(0.85f, 0.95f, 1, 0).endVertex();
            out.vertex(m, bx + wx, y, bz + wz).color(0.85f, 0.95f, 1, show).endVertex();
            out.vertex(m, bx - wx, y, bz - wz).color(0.85f, 0.95f, 1, show).endVertex();
        }
        stack.popPose();
        buffers.endBatch(RelicFx.Light.GLOW);
    }
}
