package dev.timorousshadow.steelfront.world;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.bomb.BombItem;
import dev.timorousshadow.steelfront.essentials.Records;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.faction.Ranks;
import dev.timorousshadow.steelfront.industry.OilField;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.zip.GZIPInputStream;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Build extends SavedData {
    private static final int KEEP = 5, DEEP = 24;

    private record Undo(ServerLevel level, BlockPos from, int[] size, List<BlockState> palette, int[] cells, Map<BlockPos, CompoundTag> data, String name) {
    }

    private static final Map<UUID, Deque<Undo>> UNDO = new HashMap<>();
    private static Map<String, Plant.Plan> plans;
    private static boolean switching;
    private final Map<UUID, CompoundTag> away = new HashMap<>();

    public static Build of(MinecraftServer server) {
        return null;
    }

    private static Build load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static boolean on(Player player) {
        return false;
    }

    public static boolean allowed(ServerPlayer player) {
        return false;
    }

    public static Map<String, Plant.Plan> plans() {
        return null;
    }

    private static void note(ServerPlayer player, String text) {
    }

    private static void tell(ServerPlayer player, String text) {
    }

    private static void mode(ServerPlayer player, GameType type) {
    }

    public static String enter(ServerPlayer player) {
        return null;
    }

    public static void leave(ServerPlayer player) {
    }

    public static BlockPos origin(ServerPlayer player, Plant.Plan plan) {
        return null;
    }

    public static String place(ServerPlayer player, String name, boolean running) {
        return null;
    }

    private static void remember(UUID who, Undo undo) {
    }

    private static Undo snap(ServerLevel level, BlockPos origin, Plant.Plan plan, String name) {
        return null;
    }

    private static BlockPos spot(BlockPos from, int[] size, int i) {
        return null;
    }

    public static String undo(ServerPlayer player) {
        return null;
    }

    private interface Act {
        String run(ServerPlayer player);
    }

    private static Command<CommandSourceStack> act(boolean inside, Act act) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent
    public static void change(PlayerEvent.PlayerChangeGameModeEvent event) {
    }

    @SubscribeEvent
    public static void quit(PlayerEvent.PlayerLoggedOutEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void toss(ItemTossEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pick(EntityItemPickupEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void drops(LivingDropsEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void harm(LivingAttackEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void board(EntityMountEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void open(PlayerInteractEvent.RightClickBlock event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void use(PlayerInteractEvent.RightClickItem event) {
    }
}
