package dev.timorousshadow.steelfront.client.god;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.client.Quality;
import dev.timorousshadow.steelfront.client.fx.Fx;
import dev.timorousshadow.steelfront.client.fx.Puff;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;

final class FxSand {
    private static final class Bit {
        BlockState state;
        Vec3 at, old, go;
        float scale, spin, turn, turnO;
        int life, age, wait;
        double floor;
        boolean hop;
    }

    private static final List<Bit> BITS = new ArrayList<>();
    static final RandomSource R = RandomSource.create();

    private FxSand() {
    }

    static void clear() {
        BITS.clear();
    }

    private static int most() {
        return Quality.now() == Quality.LOW ? 110 : Quality.now() == Quality.MEDIUM ? 300 : 560;
    }

    static double away(Vec3 at) {
        return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(at);
    }

    static int few(Vec3 at, double n) {
        double far = away(at);
        double k = (Quality.now() == Quality.LOW ? 0.4 : Quality.now() == Quality.MEDIUM ? 0.7 : 1) * Mth.clamp(1.6 - far / 130, 0, 1);
        return (int) (n * k + R.nextDouble() * 0.999);
    }

    static void shake(Vec3 at, double power, double reach) {
        float s = (float) Mth.clamp(power * (1 - away(at) / reach), 0, 6);
        if (s > 0.02f) {
            Fx.addShake(s);
        }
    }

    static Vec3 any(double spread) {
        return new Vec3(R.nextGaussian() * spread, R.nextGaussian() * spread, R.nextGaussian() * spread);
    }

    static double turn() {
        return R.nextDouble() * FxGeo.TAU;
    }

    static BlockState look(Vec3 on) {
        BlockPos pos = BlockPos.containing(on.x, on.y - 0.3, on.z);
        BlockState state = FxGeo.level().getBlockState(pos);
        return state.getRenderShape() == RenderShape.MODEL && !state.hasBlockEntity() && state.getFluidState().isEmpty() ? state : Blocks.SAND.defaultBlockState();
    }

    static BlockState mix(Block... blocks) {
        return blocks[R.nextInt(blocks.length)].defaultBlockState();
    }

    private static Bit bit(BlockState state, Vec3 at, Vec3 go, float scale, int life) {
        Bit b = new Bit();
        b.state = state;
        b.at = b.old = at;
        b.go = go;
        b.scale = scale;
        b.life = life;
        if (BITS.size() < most()) {
            BITS.add(b);
        }
        return b;
    }

    static void hop(Vec3 on, int wait, double power) {
        BlockPos pos = BlockPos.containing(on.x, on.y - 0.3, on.z);
        if (!FxGeo.level().getBlockState(pos).isCollisionShapeFullBlock(FxGeo.level(), pos)) {
            return;
        }
        Bit b = bit(look(on), Vec3.atLowerCornerOf(pos).add(0, 0.02, 0), new Vec3(0, power, 0), 1.004f, 60);
        b.hop = true;
        b.wait = wait;
        b.floor = pos.getY();
    }

    static void fling(BlockState state, Vec3 at, Vec3 go, float scale, int life) {
        Bit b = bit(state, at.subtract(scale / 2, 0, scale / 2), go, scale, life);
        b.spin = 8 + R.nextFloat() * 22;
        b.floor = FxGeo.floor(at.x, at.y, at.z);
    }

    static void spray(Vec3 mid, double size, int count, double out, double up, float scale, Block... blocks) {
        for (int i = few(mid, count); i > 0; i--) {
            Vec3 way = FxGeo.round(turn());
            Vec3 at = mid.add(way.scale(R.nextDouble() * size));
            Vec3 on = FxGeo.land(at.x, at.y, at.z);
            fling(blocks.length == 0 ? look(on) : mix(blocks), new Vec3(at.x, Math.max(at.y, on.y + 0.1), at.z), way.scale(out * (0.4 + R.nextDouble() * 0.8)).add(0, up * (0.5 + R.nextDouble() * 0.7), 0), scale * (0.5f + R.nextFloat() * 0.8f), 60 + R.nextInt(40));
        }
    }

    static void dust(Vec3 at, Vec3 go, float from, float to, int life, float alpha) {
        Puff.at(at, Puff.DUST).move(go).size(from, to).life(life).ramp(0xF0D7A0, FxGeo.SAND, 0xB99868).alpha(alpha, 0.08f).forces(0.91f, 0.0012f).spin(0.07f).add();
    }

    static void spark(Vec3 at, Vec3 go, float size, int life, int a, int b) {
        Puff.at(at, Puff.STREAK).move(go).size(size, size * 0.3f).life(life).ramp(0xFFFFF0, a, b).bright().forces(0.93f, -0.014f).streak().add();
    }

    static void mote(Vec3 at, Vec3 go, float size, int life, int colour, float rise) {
        Puff.at(at, Puff.SQUARE).move(go).size(size, size * 0.3f).life(life).ramp(0xFFFFFF, colour, colour).bright().forces(0.97f, rise).spin(0.3f).add();
    }

    static void glare(Vec3 at, float from, float to, int life, int colour, float alpha) {
        Puff.at(at, Puff.GLOW).size(from, to).life(life).colour(colour).alpha(alpha, 0.02f).hot().add();
    }

    static void crumbs(Vec3 at, int count, double spread, Vec3 go, BlockState state) {
        put(new BlockParticleOption(ParticleTypes.BLOCK, state), at, count, spread, go, 0.12);
    }

    static void put(ParticleOptions what, Vec3 at, int count, double spread, Vec3 go, double wild) {
        for (int i = few(at, count); i > 0; i--) {
            Vec3 p = at.add(any(spread)), v = go.add(any(wild));
            FxGeo.level().addParticle(what, true, p.x, p.y, p.z, v.x, v.y, v.z);
        }
    }

    static void tick() {
        BITS.removeIf(FxSand::gone);
    }

    private static boolean gone(Bit b) {
        b.old = b.at;
        b.turnO = b.turn;
        if (b.wait > 0) {
            b.wait--;
            return false;
        }
        b.age++;
        b.turn += b.spin;
        b.go = new Vec3(b.go.x * 0.98, b.go.y - 0.055, b.go.z * 0.98);
        b.at = b.at.add(b.go);
        if (b.go.y < 0 && !b.hop && b.spin > 0) {
            b.floor = FxGeo.floor(b.at.x, b.floor, b.at.z);
        }
        if (b.go.y < 0 && b.at.y <= b.floor) {
            if (b.hop) {
                return true;
            }
            if (b.spin > 0 && b.scale > 0.35f && R.nextInt(3) == 0) {
                dust(new Vec3(b.at.x, b.floor + 0.2, b.at.z), any(0.03), 0.3f, 1.5f, 18, 0.5f);
            }
            b.at = new Vec3(b.at.x, b.floor, b.at.z);
            b.go = Vec3.ZERO;
            b.spin = 0;
            b.life = Math.min(b.life, b.age + 22);
        }
        return b.age > b.life;
    }

    static void render(PoseStack stack, Vec3 eye, float partial) {
        if (BITS.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        var buffers = mc.renderBuffers().bufferSource();
        for (Bit b : BITS) {
            if (b.wait > 0) {
                continue;
            }
            Vec3 p = b.old.lerp(b.at, partial);
            if (p.add(b.scale / 2, b.scale / 2, b.scale / 2).distanceTo(eye) < 1.7 + b.scale) {
                continue;
            }
            float s = b.scale * Mth.clamp((b.life - b.age) / 8f, 0, 1);
            stack.pushPose();
            stack.translate(p.x - eye.x, p.y - eye.y, p.z - eye.z);
            if (!b.hop) {
                float turn = Mth.lerp(partial, b.turnO, b.turn);
                stack.translate(b.scale / 2, b.scale / 2, b.scale / 2);
                stack.mulPose(Axis.YP.rotationDegrees(turn));
                stack.mulPose(Axis.XP.rotationDegrees(turn * 0.7f));
                stack.translate(-s / 2, -s / 2, -s / 2);
            }
            stack.scale(s, s, s);
            int light = LevelRenderer.getLightColor(FxGeo.level(), BlockPos.containing(p.x + 0.5, p.y + 1, p.z + 0.5));
            mc.getBlockRenderer().renderSingleBlock(b.state, stack, buffers, light, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
            stack.popPose();
        }
        buffers.endBatch();
    }
}
