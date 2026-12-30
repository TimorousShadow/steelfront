package dev.timorousshadow.steelfront.world;

import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.GravePacket;
import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Graves extends SavedData {
    public static final long LAST = 30 * 60_000L;

    public static final class Grave {
        public UUID id, owner;
        public String name, world;
        public BlockPos at;
        public long until;
        public int xp;
        public final List<ItemStack> items = new ArrayList<>();
        GraveEntity stone;
    }

    private static final Map<UUID, int[]> LOOSE = new java.util.HashMap<>();
    public final Map<UUID, Grave> all = new LinkedHashMap<>();

    public static Graves of(MinecraftServer server) {
        return null;
    }

    public static Graves load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private static BlockPos rest(ServerLevel level, BlockPos from) {
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void drops(LivingDropsEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void experience(LivingExperienceDropEvent event) {
    }

    private static boolean covered(ServerLevel level, BlockPos at) {
        return false;
    }

    public static BlockPos beside(ServerLevel level, BlockPos from) {
        return null;
    }

    private void shift(ServerLevel level, Grave g) {
    }

    private void stand(ServerLevel level, Grave g) {
    }

    private static int minutes(Grave g) {
        return 0;
    }

    public static void open(ServerPlayer p, UUID id) {
    }

    public void end(MinecraftServer server, Grave g) {
    }

    public static void tell(ServerPlayer p) {
    }

    public void sweep(MinecraftServer server, long now) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }
}
