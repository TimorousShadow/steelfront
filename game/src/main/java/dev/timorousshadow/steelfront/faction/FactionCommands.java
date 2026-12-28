package dev.timorousshadow.steelfront.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.timorousshadow.steelfront.faction.Faction.Relation;
import dev.timorousshadow.steelfront.faction.Faction.Role;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class FactionCommands {
    private interface Act {
        String run(ServerPlayer player, Factions factions, Faction mine, CommandContext<CommandSourceStack> context) throws CommandSyntaxException;
    }


    public static String testFaction(net.minecraft.server.MinecraftServer server, int x, int z, String enemy, String name) {
        return null;
    }

    private FactionCommands() {
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> ruled(String rule, Act act) {
        return null;
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> act(Role least, Act act) {
        return null;
    }

    private static void tell(ServerPlayer player, String text) {
    }

    private static void everyone(ServerPlayer player, Faction faction, String text) {
    }

    private static String homeward(ServerPlayer player, Factions factions, Faction to, String label) {
        return null;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> stance(String word, Relation relation) {
        return null;
    }

    private static Map.Entry<UUID, Faction.Member> member(Faction faction, String name) {
        return null;
    }

    private static LiteralArgumentBuilder<CommandSourceStack> person(String word, Role least, java.util.function.BiFunction<Faction, Map.Entry<UUID, Faction.Member>, String> change) {
        return null;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    }
}
