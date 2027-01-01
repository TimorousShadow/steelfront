package dev.timorousshadow.steelfront.robot;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.economy.Bourse;
import dev.timorousshadow.steelfront.essentials.Commands;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.faction.Realm;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = dev.timorousshadow.steelfront.Steelfront.ID)
public class Robots extends SavedData {
    public static final int MOST = 12;
    public final Map<UUID, UUID> all = new HashMap<>();

    public static Robots of(MinecraftServer server) {
        return null;
    }

    public static Robots load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private void add(RobotEntity r) {
    }

    private void drop(RobotEntity r) {
    }

    private static void say(ServerPlayer player, String text) {
    }

    public static void place(ServerPlayer player, ItemStack stack, BlockPos pos) {
    }

    public static ItemStack item(RobotEntity r, boolean bag) {
        return null;
    }

    public static void broke(RobotEntity r) {
    }

    public static Faction team(RobotEntity r) {
        return null;
    }

    public static boolean friend(RobotEntity r, ServerPlayer player) {
        return false;
    }

    private static boolean officer(Faction f, ServerPlayer player) {
        return false;
    }

    public long count(Faction f) {
        return 0;
    }

    private static void adopt(RobotEntity r, ServerPlayer player) {
    }

    public static boolean manages(RobotEntity r, ServerPlayer player) {
        return false;
    }

    public static boolean command(ServerPlayer player, UUID id, Boolean work) {
        return false;
    }

    public static int room(MinecraftServer server, Faction f) {
        return 0;
    }

    public static boolean shielded(RobotEntity r, ServerPlayer player) {
        return false;
    }

    public static void touch(RobotEntity r, ServerPlayer player) {
    }

    public static String account(RobotEntity r) {
        return null;
    }

    public static long most(RobotEntity r) {
        return 0;
    }

    private static void show(ServerPlayer player, RobotEntity r, String said, boolean good) {
    }

    public static void order(ServerPlayer player, DeskPackets.Order o) {
    }

    private static String act(ServerPlayer player, RobotEntity r, DeskPackets.Order o) {
        return null;
    }

    public static String learn(RobotEntity r, int node) {
        return null;
    }

    public static void earn(RobotEntity r, int xp) {
    }

    public static void warn(RobotEntity r, String text) {
    }

    public static boolean awake(Faction f, MinecraftServer server) {
        return false;
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
    }

    public static void tick(RobotEntity r) {
    }

    private static boolean charge(RobotEntity r) {
        return false;
    }
}
