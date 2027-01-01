package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Mainframe extends SavedData {
    public static final int BEST = 4, EXTRA = 5;
    public static final long GRACE = 24 * 3_600_000L, PLUGGED = 30 * 60_000L;

    public record Spot(String world, long at) {
        static Spot of(Level level, BlockPos pos) {
            return new Spot(level.dimension().location().toString(), pos.asLong());
        }

        ServerLevel level(MinecraftServer server) {
        return null;
    }
    }

    public record Plug(UUID from, Spot spot, long until) {
    }

    public final Map<UUID, Set<Spot>> racks = new HashMap<>();
    public final Map<UUID, Long> given = new HashMap<>();
    public final Map<UUID, Plug> plugs = new HashMap<>();
    public final Set<UUID> people = new HashSet<>();
    public static final Map<UUID, Long> ASLEEP = new HashMap<>();

    public static Mainframe of(MinecraftServer server) {
        return null;
    }

    public static Mainframe load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public int count(Faction f) {
        return 0;
    }

    public boolean online(Faction f) {
        return false;
    }

    public static boolean ready(Level level, BlockPos pos) {
        return false;
    }

    public static float boost(Level level, BlockPos pos) {
        return 0;
    }

    public static List<MachineEntity> machines(MinecraftServer server, Faction f) {
        return null;
    }

    private static List<ServerPlayer> online(MinecraftServer server, Faction f) {
        return null;
    }

    private static void tell(MinecraftServer server, Faction f, NoticePacket.Kind kind, String text) {
    }

    public static void see(RackEntity rack) {
    }

    public static void forget(ServerLevel level, BlockPos pos) {
    }

    private void tidy(MinecraftServer server) {
    }

    private static BlockPos room(ServerLevel level, Faction f) {
        return null;
    }

    public void grant(ServerPlayer player, Faction f) {
    }

    public Plug plug(Faction land) {
        return null;
    }

    public static String insert(ServerPlayer player, RackEntity rack) {
        return null;
    }

    public boolean spend(Faction from, Faction target) {
        return false;
    }

    public static boolean eject(ServerPlayer player, Faction land) {
        return false;
    }

    public static long asleep(Faction f) {
        return 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }
}
