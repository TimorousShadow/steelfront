package dev.timorousshadow.steelfront.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.timorousshadow.steelfront.net.RelicPackets.Fx;
import dev.timorousshadow.steelfront.relic.RelicEntity;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = "steelfront", value = Dist.CLIENT)
public final class RelicShow {
    public static final int GOLD = 0xFFD23C, FEATHERS = 0, GUST = 1, SOULS = 2, TOTEM = 3, BREATH = 4, STARS = 5;
    private static final int MOST = 700;

    private static final class Chunk {
        BlockState state;
        Vec3 at, old, go;
        Vec3 pull;
        float scale = 1, spin, turn, turnO;
        int wait, life, age;
        double floor;
        boolean hop, hover;
    }

    private static final List<Chunk> CHUNKS = new ArrayList<>();
    private static final List<Vec3> LANDED = new ArrayList<>();
    private static ClientLevel world;
    private static int bolts = -900000;

    private RelicShow() {
    }

    private static ClientLevel level() {
        return Minecraft.getInstance().level;
    }

    private static void put(ParticleOptions what, double x, double y, double z, double vx, double vy, double vz) {
        level().addParticle(what, true, x, y, z, vx, vy, vz);
    }

    private static BlockPos ground(double x, double y, double z) {
        ClientLevel level = level();
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(Mth.floor(x), Mth.floor(y) + 4, Mth.floor(z));
        for (int i = 0; i < 12; i++) {
            if (level.getBlockState(p).isCollisionShapeFullBlock(level, p) && !level.getBlockState(p.above()).isCollisionShapeFullBlock(level, p.above())) {
                return p.immutable();
            }
            p.move(0, -1, 0);
        }
        return null;
    }

    private static BlockState look(BlockPos pos) {
        BlockState state = level().getBlockState(pos);
        return state.getRenderShape() == RenderShape.MODEL ? state : Blocks.STONE.defaultBlockState();
    }

    private static Chunk chunk(BlockState state, Vec3 at, Vec3 go, int life) {
        Chunk c = new Chunk();
        c.state = state;
        c.at = c.old = at;
        c.go = go;
        c.life = life;
        c.floor = -1000;
        if (CHUNKS.size() < MOST) {
            CHUNKS.add(c);
        }
        return c;
    }

    private static void shake(Vec3 at, double size) {
        double far = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceTo(at);
        dev.timorousshadow.steelfront.client.fx.Fx.addShake((float) Mth.clamp(size * 0.45 * (1 - far / (size * 5 + 20)), 0, 6));
    }

    private static void hop(Vec3 mid, double x, double z, int wait, double power, BlockState as) {
        BlockPos pos = ground(x, mid.y, z);
        if (pos == null) {
            return;
        }
        Chunk c = chunk(as == null ? look(pos) : as, Vec3.atLowerCornerOf(pos).add(0, 0.02, 0), new Vec3(0, power, 0), 60);
        c.hop = true;
        c.wait = wait;
        c.floor = pos.getY();
        c.scale = 1.004f;
    }

    static void erupt(Vec3 mid, double size, int colour) {
        RandomSource r = level().random;
        BlockState as = colour == GOLD ? Blocks.GOLD_BLOCK.defaultBlockState() : null;
        int reach = Mth.ceil(size);
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                double d = Math.sqrt(x * x + z * z);
                if (d <= size) {
                    hop(mid, mid.x + x, mid.z + z, (int) (d * 1.1), 0.2 + 0.32 * (1 - d / (size + 1)), as);
                }
            }
        }
        for (int i = 0; i < size * 4; i++) {
            double a = r.nextDouble() * Math.PI * 2, far = r.nextDouble() * size * 0.45, out = 0.12 + r.nextDouble() * 0.05 * size;
            BlockPos pos = ground(mid.x + Math.cos(a) * far, mid.y, mid.z + Math.sin(a) * far);
            if (pos != null) {
                Chunk c = chunk(as == null ? look(pos) : as, Vec3.atLowerCornerOf(pos).add(0.25, 1, 0.25), new Vec3(Math.cos(a) * out, 0.35 + r.nextDouble() * 0.07 * size, Math.sin(a) * out), 60 + r.nextInt(40));
                c.scale = 0.3f + r.nextFloat() * 0.5f;
                c.spin = 8 + r.nextFloat() * 22;
                c.floor = pos.getY() + 1;
            }
        }
        BlockPos under = ground(mid.x, mid.y, mid.z);
        if (under != null) {
            var dust = new BlockParticleOption(ParticleTypes.BLOCK, as == null ? look(under) : as);
            for (int i = 0; i < size * 26; i++) {
                double a = r.nextDouble() * Math.PI * 2, far = r.nextDouble() * size;
                put(dust, mid.x + Math.cos(a) * far, under.getY() + 1.1, mid.z + Math.sin(a) * far, Math.cos(a) * 0.2, 0.3 + r.nextDouble() * 0.5, Math.sin(a) * 0.2);
            }
        }
        for (int i = 0; i < size * 5; i++) {
            double a = Math.PI * 2 * i / (size * 5), v = 0.05 * size;
            put(ParticleTypes.CLOUD, mid.x, mid.y + 0.3, mid.z, Math.cos(a) * v, 0.02, Math.sin(a) * v);
        }
        shake(mid, size);
    }

    private static void lightning(Vec3 at) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level());
        bolt.setId(bolts--);
        bolt.moveTo(at);
        bolt.setVisualOnly(true);
        level().putNonPlayerEntity(bolt.getId(), bolt);
    }

    private static void strike(Vec3 at, double size) {
        RandomSource r = level().random;
        lightning(at);
        for (int i = 0; i < size / 2.5; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = size * (0.5 + r.nextDouble() * 0.6);
            BlockPos pos = ground(at.x + Math.cos(a) * d, at.y, at.z + Math.sin(a) * d);
            if (pos != null) {
                lightning(Vec3.atBottomCenterOf(pos.above()));
            }
        }
        for (int i = 0; i < size * 22; i++) {
            put(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.5, at.z, r.nextGaussian() * 1.6, r.nextDouble() * 2, r.nextGaussian() * 1.6);
        }
        put(ParticleTypes.FLASH, at.x, at.y + 1, at.z, 0, 0, 0);
        var me = Minecraft.getInstance().player;
        if (me == null || me.position().distanceTo(at) > 5) {
            put(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.5, at.z, 0, 0, 0);
        }
        erupt(at, size, 0);
    }

    private static void nova(Vec3 at, double size) {
        RandomSource r = level().random;
        var me = Minecraft.getInstance().player;
        boolean inside = me != null && me.position().distanceTo(at) < 5;
        for (int i = 0; i < 1 + size / 3; i++) {
            double a = r.nextDouble() * Math.PI * 2, far = inside ? Math.max(7, size * 0.8) : Math.abs(r.nextGaussian()) * size * 0.3;
            put(ParticleTypes.EXPLOSION_EMITTER, at.x + Math.cos(a) * far, at.y + r.nextDouble() * size * 0.2, at.z + Math.sin(a) * far, 0, 0, 0);
        }
        put(ParticleTypes.FLASH, at.x, at.y + 1, at.z, 0, 0, 0);
        for (int i = 0; i < size * 14; i++) {
            double a = r.nextDouble() * Math.PI * 2, v = 0.1 + r.nextDouble() * 0.06 * size;
            put(i % 3 == 0 ? ParticleTypes.LAVA : i % 3 == 1 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, at.x, at.y + 0.6, at.z, Math.cos(a) * v, r.nextDouble() * 0.5, Math.sin(a) * v);
        }
        for (int i = 0; i < size * 5; i++) {
            put(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.x + r.nextGaussian() * size * 0.18, at.y + r.nextDouble() * 2, at.z + r.nextGaussian() * size * 0.18, r.nextGaussian() * 0.02, 0.06 + r.nextDouble() * 0.2, r.nextGaussian() * 0.02);
        }
        for (int i = 0; i < size * 2; i++) {
            double a = r.nextDouble() * Math.PI * 2;
            Chunk c = chunk((i % 2 == 0 ? Blocks.MAGMA_BLOCK : Blocks.BLACKSTONE).defaultBlockState(), at, new Vec3(Math.cos(a) * (0.2 + r.nextDouble() * 0.5), 0.6 + r.nextDouble() * 0.9, Math.sin(a) * (0.2 + r.nextDouble() * 0.5)), 110);
            c.scale = 0.35f + r.nextFloat() * 0.7f;
            c.spin = 14 + r.nextFloat() * 20;
            BlockPos pos = ground(at.x, at.y, at.z);
            c.floor = pos == null ? -1000 : pos.getY() + 1;
        }
        shake(at, size * 1.4);
    }

    private static void pierce(Vec3 from, Vec3 to) {
        RandomSource r = level().random;
        Vec3 way = to.subtract(from);
        double far = way.length();
        way = way.normalize();
        for (double d = 2; d < far; d += 2.5) {
            Vec3 p = from.add(way.scale(d));
            put(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 0, 0, 0);
        }
        for (double d = 0; d < far; d += 0.25) {
            Vec3 p = from.add(way.scale(d));
            put(d % 1 < 0.5 ? ParticleTypes.END_ROD : ParticleTypes.FIREWORK, p.x, p.y, p.z, r.nextGaussian() * 0.04, r.nextGaussian() * 0.04, r.nextGaussian() * 0.04);
        }
        put(ParticleTypes.FLASH, to.x, to.y, to.z, 0, 0, 0);
    }

    static void suck(Vec3 mid, double size, int count, BlockState as) {
        RandomSource r = level().random;
        for (int i = 0; i < count; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = size * (0.35 + r.nextDouble() * 0.65);
            BlockPos pos = ground(mid.x + Math.cos(a) * d, mid.y - 1, mid.z + Math.sin(a) * d);
            if (pos == null) {
                continue;
            }
            Chunk c = chunk(as == null ? look(pos) : as, Vec3.atLowerCornerOf(pos).add(0, 1, 0), new Vec3(-Math.sin(a) * 0.3, 0.32, Math.cos(a) * 0.3), 80);
            c.pull = mid;
            c.scale = 0.4f + r.nextFloat() * 0.6f;
            c.spin = 6 + r.nextFloat() * 20;
        }
        for (int i = 0; i < count * 6; i++) {
            put(ParticleTypes.PORTAL, mid.x, mid.y, mid.z, r.nextGaussian() * size * 0.4, r.nextGaussian() * size * 0.3, r.nextGaussian() * size * 0.4);
        }
    }

    private static void hover(Vec3 mid, int life) {
        RandomSource r = level().random;
        for (int i = 0; i < 90; i++) {
            double a = r.nextDouble() * Math.PI * 2, d = 3 + r.nextDouble() * 20;
            BlockPos pos = ground(mid.x + Math.cos(a) * d, mid.y, mid.z + Math.sin(a) * d);
            if (pos != null) {
                Chunk c = chunk(look(pos), Vec3.atLowerCornerOf(pos).add(0.2, 1, 0.2), new Vec3(0, 0.12 + r.nextDouble() * 0.34, 0), life + 30);
                c.hover = true;
                c.scale = 0.25f + r.nextFloat() * 0.75f;
                c.spin = r.nextFloat() * 5;
                c.floor = pos.getY() + 1;
            }
        }
        for (int i = 0; i < 260; i++) {
            put(ParticleTypes.END_ROD, mid.x + r.nextGaussian() * 11, mid.y + r.nextDouble() * 9, mid.z + r.nextGaussian() * 11, 0, 0, 0);
        }
    }

    private static void puff(Vec3 at, double size, int style) {
        RandomSource r = level().random;
        for (int i = 0; i < size * 26; i++) {
            double a = r.nextDouble() * Math.PI * 2, v = (0.1 + r.nextDouble() * 0.9) * size * 0.11, x = Math.cos(a) * v, z = Math.sin(a) * v, h = r.nextDouble() * size * 0.14;
            ParticleOptions what = switch (style) {
                case FEATHERS -> i % 4 == 0 ? ParticleTypes.FLAME : new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.FEATHER));
                case GUST -> i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.CLOUD;
                case SOULS -> i % 3 == 0 ? ParticleTypes.SOUL : i % 3 == 1 ? ParticleTypes.SQUID_INK : ParticleTypes.LARGE_SMOKE;
                case TOTEM -> ParticleTypes.TOTEM_OF_UNDYING;
                case BREATH -> i % 2 == 0 ? ParticleTypes.DRAGON_BREATH : ParticleTypes.FLAME;
                default -> i % 2 == 0 ? ParticleTypes.FIREWORK : ParticleTypes.END_ROD;
            };
            put(what, at.x + x, at.y + (style == GUST ? 0.15 : r.nextDouble() * 2), at.z + z, x, style == GUST ? h * 0.2 : h, z);
        }
    }

    private static void splash(Vec3 at, double size, Vec3 way) {
        RandomSource r = level().random;
        Vec3 side = new Vec3(-way.z, 0, way.x);
        for (int i = 0; i < size * 90; i++) {
            Vec3 p = at.add(side.scale((r.nextDouble() * 2 - 1) * size)).add(way.scale(r.nextDouble() * 4));
            ParticleOptions what = i % 5 == 0 ? ParticleTypes.CLOUD : i % 5 == 1 ? ParticleTypes.FALLING_WATER : i % 5 == 2 ? ParticleTypes.BUBBLE_POP : ParticleTypes.SPLASH;
            put(what, p.x, p.y + r.nextDouble() * size * 0.5, p.z, way.x * 0.3 + r.nextGaussian() * 0.15, 0.2 + r.nextDouble() * 0.4, way.z * 0.3 + r.nextGaussian() * 0.15);
        }
        shake(at, size);
    }

    private static void anvil(Vec3 at) {
        Chunk c = chunk(Blocks.ANVIL.defaultBlockState(), at.add(-2.5, 26, -2.5), new Vec3(0, -2.4, 0), 50);
        c.scale = 5;
        c.floor = at.y;
    }

    static void play(Fx fx) {
        if (level() == null) {
            return;
        }
        Vec3 at = fx.from();
        switch (fx.kind()) {
            case ERUPT -> erupt(at, fx.size(), fx.colour());
            case STRIKE -> strike(at, fx.size());
            case NOVA -> nova(at, fx.size());
            case PIERCE -> pierce(at, fx.to());
            case SUCK -> suck(at, fx.size(), fx.life(), fx.colour() == 0 ? null : Blocks.IRON_BLOCK.defaultBlockState());
            case HOVER -> hover(at, fx.life());
            case FALL -> CHUNKS.forEach(c -> c.hover = false);
            case PUFF -> puff(at, fx.size(), fx.colour());
            case SPLASH -> splash(at, fx.size(), fx.to().subtract(at).normalize());
            case ANVIL -> anvil(at);
            default -> {
            }
        }
    }

    private static void live(RelicEntity e) {
        RandomSource r = level().random;
        Vec3 at = e.position(), was = new Vec3(e.xo, e.yo, e.zo);
        float size = e.size();
        switch (e.kind()) {
            case HAMMER -> {
                for (int i = 0; i < 8; i++) {
                    Vec3 p = was.lerp(at, r.nextDouble());
                    put(i % 4 == 0 ? ParticleTypes.END_ROD : ParticleTypes.ELECTRIC_SPARK, p.x, p.y + 0.3, p.z, r.nextGaussian() * 0.3, r.nextGaussian() * 0.3, r.nextGaussian() * 0.3);
                }
            }
            case REST -> put(ParticleTypes.ELECTRIC_SPARK, at.x + r.nextGaussian() * 0.5, at.y + r.nextDouble(), at.z + r.nextGaussian() * 0.5, 0, 0.2, 0);
            case SPEAR -> {
                for (int i = 0; i < 6; i++) {
                    Vec3 p = was.lerp(at, r.nextDouble());
                    put(ParticleTypes.FIREWORK, p.x, p.y, p.z, r.nextGaussian() * 0.05, r.nextGaussian() * 0.05, r.nextGaussian() * 0.05);
                }
            }
            case LIGHT -> {
                Vec3 side = Vec3.directionFromRotation(0, e.getYRot() + 90);
                for (int i = -3; i <= 3; i++) {
                    Vec3 p = at.add(side.scale(i * size / 3));
                    put(i % 2 == 0 ? ParticleTypes.END_ROD : ParticleTypes.SWEEP_ATTACK, p.x, p.y, p.z, 0, 0.03, 0);
                    hop(at, p.x, p.z, Math.abs(i), 0.34, null);
                }
                shake(at, 3);
            }
            case TIDE -> {
                Vec3 way = Vec3.directionFromRotation(0, e.getYRot()), side = new Vec3(-way.z, 0, way.x);
                double tall = tall(size);
                for (int i = 0; i < size * 7; i++) {
                    double s = r.nextDouble() * 2 - 1;
                    Vec3 p = at.add(side.scale(s * size)).add(way.scale(1.5 + r.nextDouble() * 2));
                    boolean top = i % 3 != 0;
                    double h = top ? tall * (1 - s * s * 0.45) : 0.3;
                    put(i % 4 == 0 ? ParticleTypes.CLOUD : i % 4 == 1 ? ParticleTypes.FALLING_WATER : ParticleTypes.SPLASH, p.x, p.y + h, p.z, way.x * (top ? 0.5 : 0.8), top ? 0.12 : 0.3, way.z * (top ? 0.5 : 0.8));
                }
                shake(at, size * 0.6);
            }
            case HOLE -> {
                if (size > 0.5) {
                    suck(at, 13, 3, null);
                }
                for (int i = 0; i < 10; i++) {
                    put(ParticleTypes.REVERSE_PORTAL, at.x, at.y, at.z, r.nextGaussian() * 0.25, r.nextGaussian() * 0.25, r.nextGaussian() * 0.25);
                }
                shake(at, 2 * size);
            }
            case METEOR -> {
                for (int i = 0; i < 16; i++) {
                    Vec3 p = was.lerp(at, r.nextDouble()).add(r.nextGaussian(), r.nextGaussian(), r.nextGaussian());
                    put(i % 4 == 0 ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE : i % 4 == 1 ? ParticleTypes.LAVA : i % 4 == 2 ? ParticleTypes.FLAME : ParticleTypes.LARGE_SMOKE, p.x, p.y, p.z, 0, 0.04, 0);
                }
                Vec3 go = at.subtract(was);
                Chunk c = chunk((r.nextBoolean() ? Blocks.MAGMA_BLOCK : Blocks.NETHERRACK).defaultBlockState(), at.add(r.nextGaussian() * 4, r.nextGaussian() * 2, r.nextGaussian() * 4), go.scale(0.8), 60);
                c.scale = 0.4f + r.nextFloat() * 0.6f;
                c.spin = 20;
            }
            case PORTAL -> {
                for (int i = 0; i < 4; i++) {
                    put(i == 0 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.PORTAL, at.x, at.y + 1.6, at.z, r.nextGaussian() * 0.9, r.nextGaussian(), r.nextGaussian() * 0.9);
                }
            }
        }
    }

    static double tall(float size) {
        return size * 0.72;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || mc.isPaused()) {
            return;
        }
        if (mc.level != world) {
            world = mc.level;
            CHUNKS.clear();
        }
        if (mc.level == null || Vault.sealed()) {
            return;
        }
        List<RelicEntity> out = new ArrayList<>();
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof RelicEntity relic) {
                out.add(relic);
            }
        }
        out.forEach(RelicShow::live);
        CHUNKS.removeIf(RelicShow::gone);
        LANDED.forEach(at -> erupt(at, 9, 0));
        LANDED.clear();
    }

    private static boolean gone(Chunk c) {
        c.old = c.at;
        c.turnO = c.turn;
        if (c.wait > 0) {
            c.wait--;
            return false;
        }
        c.age++;
        c.turn += c.spin;
        if (c.pull != null) {
            Vec3 to = c.pull.subtract(c.at);
            double far = to.length();
            if (far < 1) {
                return true;
            }
            Vec3 in = to.normalize();
            c.go = c.go.scale(0.86).add(in.scale(0.09 + 0.3 / far)).add(new Vec3(-in.z, 0, in.x).scale(0.07));
            c.scale *= far < 4 ? 0.9f : 1;
        } else if (c.hover) {
            c.go = c.go.scale(0.9);
        } else {
            c.go = new Vec3(c.go.x * 0.98, c.go.y - 0.055, c.go.z * 0.98);
        }
        c.at = c.at.add(c.go);
        if (c.go.y < 0 && c.at.y <= c.floor) {
            if (c.hop) {
                return true;
            }
            c.at = new Vec3(c.at.x, c.floor, c.at.z);
            if (c.scale >= 4 && c.spin == 0 && c.go.y < -0.5) {
                LANDED.add(c.at.add(2.5, 0, 2.5));
                c.life = c.age + 30;
            }
            c.go = Vec3.ZERO;
            c.turnO = c.turn -= c.spin;
            c.spin = 0;
            if (c.life - c.age > 25 && c.scale < 4) {
                c.life = c.age + 25;
            }
        }
        return c.age > c.life;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES || CHUNKS.isEmpty() || level() == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        Vec3 eye = event.getCamera().getPosition();
        float partial = event.getPartialTick();
        PoseStack stack = event.getPoseStack();
        var buffers = mc.renderBuffers().bufferSource();
        for (Chunk c : CHUNKS) {
            if (c.wait > 0) {
                continue;
            }
            Vec3 p = c.old.lerp(c.at, partial);
            if (p.add(c.scale / 2, c.scale / 2, c.scale / 2).distanceTo(eye) < 1.7 + c.scale) {
                continue;
            }
            float s = c.scale * Mth.clamp((c.life - c.age) / 8f, 0, 1);
            stack.pushPose();
            stack.translate(p.x - eye.x, p.y - eye.y, p.z - eye.z);
            if (!c.hop) {
                float turn = Mth.lerp(partial, c.turnO, c.turn);
                stack.translate(c.scale / 2, c.scale / 2, c.scale / 2);
                stack.mulPose(Axis.YP.rotationDegrees(turn));
                stack.mulPose(Axis.XP.rotationDegrees(turn * 0.7f));
                stack.translate(-s / 2, -s / 2, -s / 2);
            }
            stack.scale(s, s, s);
            int light = LevelRenderer.getLightColor(level(), BlockPos.containing(p.x + 0.5, p.y + 1, p.z + 0.5));
            mc.getBlockRenderer().renderSingleBlock(c.state, stack, buffers, light, OverlayTexture.NO_OVERLAY, net.minecraftforge.client.model.data.ModelData.EMPTY, null);
            stack.popPose();
        }
        buffers.endBatch();
    }
}
