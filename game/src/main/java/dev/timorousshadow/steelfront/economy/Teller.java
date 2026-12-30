package dev.timorousshadow.steelfront.economy;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Panel;
import dev.timorousshadow.steelfront.essentials.Records;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Teller {
    public static final int MOST = 2304;

    private static final Set<String> LIGHT = Set.of("warn", "mute", "unmute", "kick", "freeze", "message", "spawn", "dismiss"), HEAVY = Set.of("ban", "unban", "heal", "feed", "clearwarnings");
    private static final Map<ServerPlayer, long[]> PACE = new WeakHashMap<>();

    private Teller() {
    }

    private static boolean busy(ServerPlayer player) {
        return false;
    }

    private static Faction officer(ServerPlayer player) {
        return null;
    }

    private static String find(MinecraftServer server, String name) {
        return null;
    }

    private static boolean controls(ServerPlayer player, String key) {
        return false;
    }

    public static void order(ServerPlayer player, DeskPackets.Order o) {
    }

    public static String act(ServerPlayer player, DeskPackets.Order o) {
        return null;
    }

    private static int room(ServerPlayer player, ItemStack sample) {
        return 0;
    }

    private static String done(String problem, String good) {
        return null;
    }

    private static JsonArray lines(MinecraftServer server, Bank bank, Predicate<Bank.Entry> filter, String own, int limit) {
        return null;
    }

    public static void send(ServerPlayer player, String open, String said, boolean good) {
    }

    private static int level(ServerPlayer player) {
        return 0;
    }

    private static void moderate(ServerPlayer player, DeskPackets.Order o) {
    }

    private static void send(ServerPlayer player, String said, boolean good, boolean open) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    private static int show(CommandSourceStack source, String tab) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return 0;
    }

    private static int say(CommandSourceStack source, String said) {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
