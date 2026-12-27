package dev.timorousshadow.steelfront.economy;

import dev.timorousshadow.steelfront.Steelfront;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Wardrobe extends SavedData {
    public final Map<UUID, Set<String>> owned = new HashMap<>();
    public final Map<UUID, Map<Look.Kind, String>> worn = new HashMap<>();

    public static Wardrobe of(MinecraftServer server) {
        return null;
    }

    public static Wardrobe load(CompoundTag tag) {
        return null;
    }

    private static ListTag list(Iterable<String> all) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public List<String> wears(UUID who) {
        return null;
    }

    public boolean has(UUID who, String id) {
        return false;
    }

    public static long progress(ServerPlayer player, String stat) {
        return 0;
    }

    public void grant(UUID who, Look look) {
    }

    private void put(UUID who, Look look) {
    }

    public String buy(ServerPlayer player, Bank bank, String id) {
        return null;
    }

    public String wear(ServerPlayer player, String id) {
        return null;
    }

    public static MutableComponent name(ServerPlayer player, int plain) {
        return null;
    }

    private static void sound(ServerLevel level, Vec3 at, SoundEvent sound, float volume, float pitch) {
    }

    public static void burst(ServerLevel level, Vec3 at, String style) {
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
    }
}
