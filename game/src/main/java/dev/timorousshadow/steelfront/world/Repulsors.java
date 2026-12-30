package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Repulsors extends SavedData {
    private static final int EDGE = 6;
    private final Map<String, Map<Long, Integer>> posts = new ConcurrentHashMap<>();

    public static Repulsors of(MinecraftServer server) {
        return null;
    }

    private static Repulsors load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private Map<Long, Integer> world(String id) {
        return null;
    }

    private static String name(Level level) {
        return null;
    }

    public static void put(ServerLevel level, BlockPos pos, int tier) {
    }

    public static BlockPos holding(ServerLevel level, Vec3 at) {
        return null;
    }

    private static boolean moves(Mob mob) {
        return false;
    }

    @SubscribeEvent
    public static void spawn(MobSpawnEvent.FinalizeSpawn event) {
    }

    @SubscribeEvent
    public static void tick(LivingEvent.LivingTickEvent event) {
    }

    public static boolean repel(Mob mob) {
        return false;
    }

    public static void ring(ServerPlayer player, BlockPos pos, int range) {
    }

    private static void flash(ServerLevel level, Mob mob, BlockPos post, int range) {
    }
}
