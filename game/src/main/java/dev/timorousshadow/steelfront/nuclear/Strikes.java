package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.bomb.BombEntity;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.StrikePacket;
import dev.timorousshadow.steelfront.net.StrikePacket.State;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Strikes extends SavedData {
    public static final int FLIGHT = 6000, SHOT = 100, FALL = 50, REACH = 192;
    private static final long REST = 30 * 60_000L;

    public static class Strike {
        public UUID id, from, target;
        public String by, name, bomb, world;
        public int x, z, left = FLIGHT;
        public boolean stopped;
    }

    public final List<Strike> live = new ArrayList<>();
    private final Map<UUID, Long> rested = new HashMap<>();
    private final Map<String, Set<Long>> batteries = new HashMap<>();

    public static Strikes of(MinecraftServer server) {
        return null;
    }

    public static Strikes load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static void station(ServerLevel level, BlockPos pos) {
    }

    public String refuse(MinecraftServer server, Factions factions, Faction mine, Faction target) {
        return null;
    }

    public static String warhead(ItemStack stack) {
        return null;
    }

    public Strike launch(MinecraftServer server, String by, UUID from, Faction target, Factions.Spot at, String bomb) {
        return null;
    }

    private void tell(MinecraftServer server, Strike k, State state, ServerPlayer only) {
    }

    private int ready(MinecraftServer server, Strike k) {
        return 0;
    }

    public static final int COST = 5000;

    public static int cost(MachineEntity m) {
        return 0;
    }

    public static int reach(MachineEntity m) {
        return 0;
    }

    private static boolean near(MachineEntity m, double x, double z) {
        return false;
    }

    private static boolean guards(ServerLevel level, BlockPos pos, Faction target) {
        return false;
    }

    public static boolean spend(MachineEntity m) {
        return false;
    }

    public static int rounds(MachineEntity m) {
        return 0;
    }

    public static double chance(double purity) {
        return 0;
    }

    public static double chance(MachineEntity m, double purity) {
        return 0;
    }

    private record Round(MachineEntity from, boolean hit) {
    }

    private List<MachineEntity> guarding(ServerLevel level, Vec3 at, Faction target) {
        return null;
    }

    public boolean intercept(ServerLevel level, Vec3 at, double purity, Faction target) {
        return false;
    }

    public boolean intercept(ServerLevel level, java.util.function.Supplier<Vec3> at, double purity, Faction target, Runnable boom) {
        return false;
    }

    private void step(MinecraftServer server, Strike k) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }
}
