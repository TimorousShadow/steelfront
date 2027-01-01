package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.essentials.Staff;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.net.TechPackets;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Network extends SavedData {
    public static final int ORDERS = 3, DAYS = 7, NOTICE = 120, SAVE = 0, GUARD = 1, EJECT = 2;
    private static final long DAY = 86_400_000L, RECENT = 600_000L;

    public static class Order {
        public String item = "";
        public int need, done;
    }

    public record Seen(String name, int x, int z, long when) {
    }

    public static class Hub {
        public double xp;
        public final int[] modules = new int[Module.values().length];
        public final boolean[] auto = new boolean[3];
        public final int[] week = new int[DAYS];
        public final Map<String, Integer> today = new HashMap<>();
        public final List<Order> orders = new ArrayList<>();
        public final Set<Mainframe.Spot> decoys = new HashSet<>();
        public final Map<UUID, Seen> seen = new HashMap<>();
        public String notice = "", by = "";
        public long day, trapped;
        public boolean saving, hot;

        public int level() {
            return Module.level((int) xp);
        }

        public int used() {
            return java.util.Arrays.stream(modules).sum();
        }
    }

    public final Map<UUID, Hub> hubs = new HashMap<>();

    public static Network of(MinecraftServer server) {
        return null;
    }

    public static Network load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public Hub hub(Faction f) {
        return null;
    }

    public static int module(MinecraftServer server, Faction f, Module kind) {
        return 0;
    }

    private static void tell(MinecraftServer server, Faction f, NoticePacket.Kind kind, String text) {
    }

    public static boolean officer(Faction f, ServerPlayer p) {
        return false;
    }

    public static long pay(MinecraftServer server, Faction f) {
        return 0;
    }

    public static void made(Level level, BlockPos pos, Industry.Process p) {
    }

    private static String name(String item) {
        return null;
    }

    private void gain(MinecraftServer server, Faction f, Hub h, double amount) {
    }

    public void turn(MinecraftServer server, Faction f, Hub h) {
    }

    public static String fit(ServerPlayer p, Faction f, int which, boolean in) {
        return null;
    }

    public static String toggle(ServerPlayer p, Faction f, int which) {
        return null;
    }

    public static String write(ServerPlayer p, Faction f, String text) {
        return null;
    }

    private static void show(ServerPlayer p, Hub h) {
    }

    public static boolean trap(MinecraftServer server, Faction target) {
        return false;
    }

    public static void decoy(ServerLevel level, BlockPos pos, boolean there) {
    }

    static void view(ServerPlayer player, Faction land, int page, CompoundTag out) {
    }

    public static void run(MinecraftServer server) {
    }

    public static boolean saving(Level level, BlockPos pos) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
    }
}
