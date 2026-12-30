package dev.timorousshadow.steelfront.faction;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.quest.Quests;
import dev.timorousshadow.steelfront.world.Raise;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Boards extends SavedData {
    public static final int CELLS = 15;
    private static final int HALF = CELLS / 2, WHITE = 0xFFFFFF, GREY = 0xB9B8C4;
    private static final long PAUSE = 600_000L;
    private static final Object[][] PAINT = {{"red", 0x8E2020}, {"orange", 0xE06100}, {"yellow", 0xF0AF15}, {"lime", 0x5EA818}, {"green", 0x495B24}, {"cyan", 0x157788}, {"light_blue", 0x2389C6}, {"blue", 0x2C2E8F}, {"purple", 0x64209C}, {"magenta", 0xA9309F}, {"pink", 0xD5658E}, {"brown", 0x603B1F}, {"white", 0xCFD5D6}, {"gray", 0x36393D}};
    private static final Map<Entity, String> SHOWN = new WeakHashMap<>();
    private static final Map<Long, Integer> GROUND = new HashMap<>();
    private static int size;

    public String one = "", two = "";
    public int oneColour, twoColour, oneWins, twoWins;
    public long last;
    private UUID a, b;

    public static Boards of(MinecraftServer server) {
        return null;
    }

    public static Boards load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public void fell(Faction winner, Faction loser, long when) {
    }

    @SubscribeEvent
    public static void death(LivingDeathEvent event) {
    }

    private static MutableComponent line(String text, int colour) {
        return null;
    }

    private static MutableComponent title(String text, int colour) {
        return null;
    }

    public static String ago(long millis) {
        return null;
    }

    public static Component top(MinecraftServer server) {
        return null;
    }

    public static Component deals(long day) {
        return null;
    }

    public Component battle(long now) {
        return null;
    }

    public static Component map(MinecraftServer server) {
        return null;
    }

    public static String paint(int colour) {
        return null;
    }

    public static int scale(java.util.Collection<Long> claimed, ChunkPos centre) {
        return 0;
    }

    public static Map<Integer, UUID> owners(Map<Long, UUID> claims, ChunkPos centre, int s) {
        return null;
    }

    private static void put(Entity e, String text) {
    }

    private static void cell(Entity e, String block, float tall) {
    }

    private static int ground(ServerLevel level, ChunkPos centre, int i, int k, boolean ask) {
        return 0;
    }

    public static void refresh(ServerLevel level, ChunkPos centre) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
    }
}
