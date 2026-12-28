package dev.timorousshadow.steelfront.tool;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.MarkPackets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class FlareGun {
    public static final int BURN = 600, SEEN = 500, GLOW = 128;

    public static class Shot {
        public ServerLevel level;
        public Vec3 at, move;
        public int age, tint;
        public boolean open, down;
        public final Set<BlockPos> lit = new HashSet<>();
    }

    public static final List<Shot> LIVE = new ArrayList<>();

    private FlareGun() {
    }

    public static boolean use(ServerPlayer player, ItemStack gun) {
        return false;
    }

    public static boolean step(Shot s) {
        return false;
    }

    private static void show(Shot s) {
    }

    private static void tell(Shot s, BlockPos at, boolean on) {
    }

    private static void light(Shot s, boolean on) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void stopped(ServerStoppedEvent event) {
    }
}
