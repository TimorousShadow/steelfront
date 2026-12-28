package dev.timorousshadow.steelfront.tech;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Office extends SavedData {
    public static final int MAIL = 30, DATES = 20, WATCH = 12, REACH = 3;

    public static class Letter {
        public String from = "", text = "";
        public long when;
        public final Set<UUID> read = new HashSet<>();
    }

    public static class Date {
        public String text = "";
        public long when;
        public int told;
    }

    public static class Desk {
        public final List<Letter> mail = new ArrayList<>();
        public final List<Date> dates = new ArrayList<>();
        public final Map<String, Integer> watch = new HashMap<>();
        public final Set<String> low = new HashSet<>();
        public BlockPos terminal;
        public String level = "";
    }

    public final Map<UUID, Desk> desks = new HashMap<>();

    public static Office of(MinecraftServer server) {
        return null;
    }

    public Desk desk(Faction f) {
        return null;
    }

    public static Office load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static String clean(String text, int most) {
        return null;
    }

    private static void say(ServerPlayer p, String text) {
    }

    public static Map<BlockPos, Integer> find(ServerLevel level, BlockPos from, Item item) {
        return null;
    }

    public static void terminal(ServerPlayer p, BlockPos pos, ItemStack held) {
    }

    private static List<ServerPlayer> online(MinecraftServer server, Faction f) {
        return null;
    }

    public static void check(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    public static long unread(Desk d, UUID who) {
        return 0;
    }

    @SubscribeEvent
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
    }

    public static int walls(ServerLevel level, BlockPos rack, String block) {
        return 0;
    }

    public static int best(MinecraftServer server, Faction f, String block, int most) {
        return 0;
    }

    private static boolean muted(ServerPlayer p) {
        return false;
    }

    private interface Act {
        void run(ServerPlayer p, Faction f, Desk d);
    }

    private static int with(CommandSourceStack source, Act act) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return 0;
    }

    private static boolean officer(ServerPlayer p, Faction f) {
        return false;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
