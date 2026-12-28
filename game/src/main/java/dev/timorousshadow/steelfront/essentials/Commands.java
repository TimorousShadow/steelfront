package dev.timorousshadow.steelfront.essentials;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.essentials.Records.Person;
import dev.timorousshadow.steelfront.essentials.Records.Place;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.faction.Ranks;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.medical.Medical;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.UserBanListEntry;
import net.minecraft.stats.Stats;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.loading.FMLPaths;

public final class Commands {
    private interface Act {
        String run(ServerPlayer player, Records records, CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }

    record Ask(UUID from, boolean here, long at) {
    }

    private record Kit(long rest, String note, Map<Object, Integer> items) {
    }

    static final Map<UUID, Ask> ASKED = new HashMap<>();
    private static final Map<String, Double> RADIATION = new LinkedHashMap<>();
    private static final long HOUR = 3_600_000;
    private static final Map<String, Kit> KITS = new LinkedHashMap<>();
    private static final List<String[]> HELP = new ArrayList<>(), STAFF = new ArrayList<>();

    static {
        RADIATION.put("low", 0.6);
        RADIATION.put("dangerous", 4.0);
        RADIATION.put("lethal", 20.0);
        KITS.put("starter", new Kit(-1, "once", Map.of(Items.IRON_SWORD, 1, Items.IRON_PICKAXE, 1, Items.IRON_AXE, 1, Items.BREAD, 16, "bandage", 4, "binoculars", 1)));
        KITS.put("daily", new Kit(24 * HOUR, "every 24 h", Map.of(Items.BREAD, 16, Items.IRON_INGOT, 8, Items.COAL, 16, "bandage", 2)));
        KITS.put("medic", new Kit(12 * HOUR, "every 12 h", Map.of("bandage", 4, "splint", 2, "tourniquet", 2)));
    }

    private Commands() {
    }

    private static boolean rank(CommandSourceStack source, Ranks.Rank least) {
        return false;
    }

    public static boolean staff(ServerPlayer player) {
        return false;
    }

    static String span(long ms) {
        return null;
    }

    private static void tell(ServerPlayer player, String text) {
    }

    private static void line(ServerPlayer player, String name, String text) {
    }

    private static void team(MinecraftServer server, String text) {
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> act(Act act) {
        return null;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> word(String name) {
        return null;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> word(String name, Ranks.Rank least) {
        return null;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, ?> who() {
        return null;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> name(Function<CommandSourceStack, Collection<String>> known) {
        return null;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> text() {
        return null;
    }

    private static RequiredArgumentBuilder<CommandSourceStack, Integer> minutes() {
        return null;
    }

    private static ServerPlayer target(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        return null;
    }

    private static String text(CommandContext<CommandSourceStack> c) {
        return null;
    }

    private static int contaminate(CommandContext<CommandSourceStack> c, String level, int minutes) throws CommandSyntaxException {
        return 0;
    }

    private static String called(ServerPlayer player) {
        return null;
    }

    private static Collection<String> homes(CommandSourceStack source) {
        return null;
    }

    private static int homesAllowed(ServerPlayer player) {
        return 0;
    }

    private static String blocked(ServerPlayer player, Place place) {
        return null;
    }

    private static String setHome(ServerPlayer player, Records records, String name) {
        return null;
    }

    private static String goHome(ServerPlayer player, Records records, String name) {
        return null;
    }

    private static Item item(Object of) {
        return null;
    }

    private static String kit(ServerPlayer player, Records records, String name) {
        return null;
    }

    private static String ask(ServerPlayer player, ServerPlayer to, boolean here) {
        return null;
    }

    private static String answer(ServerPlayer player, boolean yes) {
        return null;
    }

    private static List<String> rules() {
        return null;
    }

    private static void perf(CommandSourceStack source) {
    }

    private static String mute(ServerPlayer by, ServerPlayer to, int minutes) {
        return null;
    }

    private static void help(boolean staff, String use, String what) {
    }

    public static void register(CommandDispatcher<CommandSourceStack> d) {
    }

    private static String power(ServerPlayer by, ServerPlayer to, String what) {
        return null;
    }

    private static int announce(net.minecraft.commands.CommandSourceStack source, dev.timorousshadow.steelfront.net.NoticePacket.Kind kind, String raw) {
        return 0;
    }
}
