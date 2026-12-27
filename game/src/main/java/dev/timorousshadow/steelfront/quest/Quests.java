package dev.timorousshadow.steelfront.quest;

import com.google.gson.reflect.TypeToken;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.economy.Ware;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.QuestPackets;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Quests extends SavedData {
    public static class Goal {
        public String id, title, text, key, page;
        public int need, pay;
    }

    public record Contract(Ware ware, int count, long pay, boolean week) {
    }

    public static class State {
        public int step = -1;
        public long day, week;
        public final Set<String> paid = new HashSet<>();
        public final Map<String, Integer> done = new HashMap<>();
        public final Set<Integer> sent = new HashSet<>();
        public boolean jumped;
    }

    private static final Map<String, List<Goal>> GOALS = Specs.read("quests.json", new TypeToken<Map<String, List<Goal>>>() {}.getType());
    public static final List<Goal> STEPS = GOALS.get("steps"), MISSIONS = GOALS.get("missions");
    private final Map<UUID, State> people = new HashMap<>();

    public static Quests of(MinecraftServer server) {
        return null;
    }

    public State state(UUID player) {
        return null;
    }

    public static Quests load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static List<Contract> contracts(long day) {
        return null;
    }

    private static void pay(ServerPlayer player, State s, Goal goal, String kind) {
    }

    public static void did(ServerPlayer player, String key, int amount) {
    }

    public static void send(ServerPlayer player, String open) {
    }

    private static CompoundTag show(Goal goal, State s) {
        return null;
    }

    public static String deliver(ServerPlayer player, int which) {
        return null;
    }

    public static void order(ServerPlayer player, QuestPackets.Order o) {
    }

    private static String id(Block block) {
        return null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dug(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void placed(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent
    public static void made(PlayerEvent.ItemCraftedEvent event) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void join(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
