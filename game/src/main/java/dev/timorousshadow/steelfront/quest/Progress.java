package dev.timorousshadow.steelfront.quest;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.economy.Look;
import dev.timorousshadow.steelfront.economy.Wardrobe;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.ProgressPackets;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.world.Blueprint;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.Tags;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Progress extends SavedData {
    public static class Person {
        public String name = "";
        public final int[] xp = new int[Job.values().length];
        public int season;
        public double air, road;
        public final int[] term = new int[Job.values().length];
    }

    public static final long SEASON = 30 * Bank.DAY;
    private static final long[] PRIZES = {5000, 3000, 1500};
    public final Map<UUID, Person> people = new HashMap<>();
    public final Map<UUID, Integer> teams = new HashMap<>();
    public final List<String> winners = new ArrayList<>();
    public int number = 1;
    public long start = System.currentTimeMillis();

    public static Progress of(MinecraftServer server) {
        return null;
    }

    public static Progress load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public Person person(ServerPlayer player) {
        return null;
    }

    public static int level(ServerPlayer player, Job job) {
        return 0;
    }

    public static void work(ServerPlayer player, Job job, int amount) {
    }

    public static void grant(MinecraftServer server, Faction mine, int amount) {
    }

    private static void tell(MinecraftServer server, Faction f, String text) {
    }

    public static void unlock(ServerPlayer player, int node) {
    }

    public static String learn(ServerPlayer player, int node) {
        return null;
    }

    public static final int MASTER = 200;

    public UUID master(Job job) {
        return null;
    }

    public static float skill(MinecraftServer server, UUID who, Job job) {
        return 0;
    }

    public static void sold(MinecraftServer server, UUID seller, long tax) {
    }

    public static int studied(ServerLevel level, BlockPos pos, Faction mine) {
        return 0;
    }

    public static float bonus(ServerLevel level, BlockPos pos, Research kind) {
        return 0;
    }

    public static float thrift(VehicleEntity v) {
        return 0;
    }

    public static int points(Blueprint made, int times) {
        return 0;
    }

    public static void crafted(ServerPlayer player, Blueprint made, int times) {
    }

    public static void treated(ServerPlayer medic, ServerPlayer patient) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dug(BlockEvent.BreakEvent event) {
    }

    public static boolean ripe(net.minecraft.world.level.block.state.BlockState state) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void harvest(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void fished(net.minecraftforge.event.entity.player.ItemFishedEvent event) {
    }

    public static boolean repaired(ServerPlayer player) {
        return false;
    }

    @SubscribeEvent
    public static void fly(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent
    public static void clock(TickEvent.ServerTickEvent event) {
    }

    private List<Map.Entry<UUID, Person>> players() {
        return null;
    }

    private List<Faction> sides(MinecraftServer server) {
        return null;
    }

    public void finish(MinecraftServer server) {
    }

    public static void send(ServerPlayer player, int tab) {
    }

    private static CompoundTag row(String name, int points, boolean own) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
