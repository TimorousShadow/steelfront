package dev.timorousshadow.steelfront.economy;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Records;
import dev.timorousshadow.steelfront.tool.Tools;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Market extends SavedData {
    public static final Map<String, Integer> NOTES = new LinkedHashMap<>();
    public static final int ORDERS = 5, PRIZE = 1000, FRIENDS = 50;

    static {
        NOTES.put("banknote_1000", 1000);
        NOTES.put("banknote_100", 100);
        NOTES.put("banknote_10", 10);
    }

    public static class Order {
        public int id, left;
        public UUID buyer;
        public String name = "";
        public ItemStack item = ItemStack.EMPTY;
        public long each;
    }

    public final Map<Integer, Order> orders = new java.util.TreeMap<>();
    public final Map<UUID, Set<UUID>> friends = new HashMap<>();
    public final Set<UUID> tickets = new HashSet<>();
    public long day;
    private int next = 1;

    public static Market of(MinecraftServer server) {
        return null;
    }

    public static Market load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private static void say(ServerPlayer p, String text) {
    }

    public static int worth(ItemStack stack) {
        return 0;
    }

    public static void cashMachine(ServerPlayer p, ItemStack held) {
    }

    public static String withdraw(ServerPlayer p, int amount) {
        return null;
    }

    public String order(MinecraftServer server, UUID buyer, String name, ItemStack like, int count, long each) {
        return null;
    }

    public String fill(MinecraftServer server, UUID seller, ItemStack held, int id) {
        return null;
    }

    public String cancel(MinecraftServer server, UUID who, int id) {
        return null;
    }

    public static int score(Bank bank, String key) {
        return 0;
    }

    public UUID draw(long today, java.util.random.RandomGenerator random) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    public static void sort(Container box, int from, int to) {
    }

    private static UUID known(MinecraftServer server, String name) {
        return null;
    }

    private interface Act {
        String run(ServerPlayer p, com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c);
    }

    private static com.mojang.brigadier.Command<net.minecraft.commands.CommandSourceStack> act(Act act) {
        return null;
    }

    private static int n(com.mojang.brigadier.context.CommandContext<?> c, String name) {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> friend(String word, boolean add) {
        return null;
    }
}
