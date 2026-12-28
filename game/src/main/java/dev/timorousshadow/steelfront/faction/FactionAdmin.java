package dev.timorousshadow.steelfront.faction;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.timorousshadow.steelfront.essentials.Staff;
import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;

public final class FactionAdmin {
    private interface Act {
        String run(CommandContext<CommandSourceStack> c, Factions factions, Faction f) throws CommandSyntaxException;
    }

    private static final SuggestionProvider<CommandSourceStack> TAGS = (c, b) -> null;
    private static final SuggestionProvider<CommandSourceStack> MEMBERS = (c, b) -> null;
    private static final SuggestionProvider<CommandSourceStack> ONLINE = (c, b) -> null;

    private FactionAdmin() {
    }

    private static com.mojang.brigadier.Command<CommandSourceStack> act(boolean record, Act act) {
        return null;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> plain(String word, boolean record, Act act) {
        return null;
    }

    private static ArgumentBuilder<CommandSourceStack, ?> member(String word, Act act) {
        return null;
    }

    private static Map.Entry<UUID, Faction.Member> who(CommandContext<CommandSourceStack> c, Faction f) {
        return null;
    }

    private static void lead(Faction f, UUID id) {
    }

    private static String free(Factions factions, Faction f, String text) {
        return null;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
    }
}
