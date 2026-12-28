package dev.timorousshadow.steelfront.faction;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.essentials.Records;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Civics extends SavedData {
    public static final Set<String> INCOME = Set.of("Shop sale", "Contract", "Job", "Mission");
    public static final int MOST_TAX = 20, PRESS = 20;
    private static final long DAY = 86_400_000L;

    public static class Hall {
        public int tax;
        public final int[] wage = new int[4];
        public final Map<UUID, Long> paid = new HashMap<>();
        public final Map<UUID, String[]> asked = new LinkedHashMap<>();
        public final Map<UUID, UUID> votes = new HashMap<>();
        public boolean elections;
        public String advert = "";
        public long week, earned;
        public boolean reached;
    }

    public record Story(String by, String text, long when) {
    }

    public final Map<UUID, Hall> halls = new HashMap<>();
    public final List<Story> press = new ArrayList<>();
    private final Map<UUID, Long> wrote = new HashMap<>();

    public static Civics of(MinecraftServer server) {
        return null;
    }

    public Hall hall(Faction f) {
        return null;
    }

    public static Civics load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static long target(Faction f) {
        return 0;
    }

    public static void income(Bank bank, String from, String to, long amount, String kind) {
    }

    private static void tell(MinecraftServer server, Faction f, String text) {
    }

    private static void say(ServerPlayer p, String text) {
    }

    public static void wages(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    public static UUID winner(Faction f, Hall h) {
        return null;
    }

    public static void crown(Faction f, UUID next) {
    }

    private static boolean muted(ServerPlayer p) {
        return false;
    }

    private interface Act {
        void run(ServerPlayer p, Faction f, Hall h);
    }

    private static int with(CommandSourceStack source, Faction.Role least, Act act) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return 0;
    }

    private static UUID member(Faction f, String name) {
        return null;
    }

    private static String clean(String text, int most) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> answer(String word, boolean yes) {
        return null;
    }
}
