package dev.timorousshadow.steelfront.panel;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Specs;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.essentials.Panel;
import dev.timorousshadow.steelfront.essentials.Records;
import dev.timorousshadow.steelfront.essentials.Staff;
import dev.timorousshadow.steelfront.net.DeskPackets;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.nuclear.Fallout;
import dev.timorousshadow.steelfront.quest.Job;
import dev.timorousshadow.steelfront.quest.Progress;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import dev.timorousshadow.steelfront.net.EventPacket.Kind;
import dev.timorousshadow.steelfront.world.Events;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class DevOps {
    private static final Map<String, GameRules.Key<GameRules.BooleanValue>> RULES = new java.util.LinkedHashMap<>();
    private static final long MINUTE = 60_000;
    private static final int MOST = 6400;
    private static final long PURSE = 100_000_000L;

    static {
        RULES.put("keepInventory", GameRules.RULE_KEEPINVENTORY);
        RULES.put("mobGriefing", GameRules.RULE_MOBGRIEFING);
        RULES.put("doMobSpawning", GameRules.RULE_DOMOBSPAWNING);
        RULES.put("doDaylightCycle", GameRules.RULE_DAYLIGHT);
        RULES.put("doWeatherCycle", GameRules.RULE_WEATHER_CYCLE);
        RULES.put("doFireTick", GameRules.RULE_DOFIRETICK);
    }

    private DevOps() {
    }

    public static boolean allowed(ServerPlayer player) {
        return false;
    }

    public static void order(ServerPlayer player, DeskPackets.Order o) {
    }

    public static String outside(MinecraftServer server, String by, DeskPackets.Order o) {
        return null;
    }

    private static boolean later(String act) {
        return false;
    }

    private static String plan(MinecraftServer server, String by, DeskPackets.Order o) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    public static int boost(MinecraftServer server, String kind) {
        return 0;
    }

    private static String title(String kind) {
        return null;
    }

    private static void shout(MinecraftServer server, NoticePacket notice) {
    }

    private static List<ServerPlayer> targets(MinecraftServer server, String who) {
        return null;
    }

    private static Item item(String id) {
        return null;
    }

    private static void give(ServerPlayer to, Item item, int count) {
    }

    public static String run(MinecraftServer server, ServerPlayer player, String by, DeskPackets.Order o) {
        return null;
    }

    private static void send(ServerPlayer player, String said, boolean good) {
    }
}
