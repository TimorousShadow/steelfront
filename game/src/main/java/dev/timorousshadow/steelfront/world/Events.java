package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.god.God;
import dev.timorousshadow.steelfront.net.EventPacket;
import dev.timorousshadow.steelfront.net.EventPacket.Kind;
import dev.timorousshadow.steelfront.net.EventPacket.Mark;
import dev.timorousshadow.steelfront.net.FxPacket;
import dev.timorousshadow.steelfront.net.Net;
import dev.timorousshadow.steelfront.net.NoticePacket;
import dev.timorousshadow.steelfront.nuclear.Fallout;
import dev.timorousshadow.steelfront.trade.CrateEntity;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Events extends SavedData {
    public static class Outpost {
        public String name;
        public BlockPos pos;
        public UUID owner, taker;
        public int hold;
        public long paid;
        public boolean fight;
        public long won;
    }

    public static class Happening {
        public Kind kind;
        public BlockPos pos;
        public long start, end;
        public boolean landed, done;
    }

    public static final int HOLD = 60, REACH = 8, PAY = 50;
    private static final String OVER = dev.timorousshadow.steelfront.net.EventPacket.OVER;
    private static final long DONE = 30_000, MINUTE = 60_000, WAGE = 10 * MINUTE;
    private static final String[] NAMES = {"Radar Hill", "Old Depot", "River Post"};
    private static final Object[][] LOOT = {{"steel_plate", 12, 32}, {"circuit_board", 2, 6}, {"electronics", 2, 5}, {"copper_wire", 8, 24}, {"titanium_ingot", 2, 6}, {"aluminium_ingot", 8, 20}, {"armor_plate", 2, 6}, {"optics", 1, 2},
        {"control_unit", 1, 2}, {"jerrycan", 1, 1}, {"first_aid_kit", 1, 1}, {"bandage", 3, 8}, {"morphine", 1, 2}, {"rounds_556", 30, 60}, {"diesel_engine", 1, 1}, {"minecraft:golden_apple", 1, 2}, {"minecraft:diamond", 1, 3}};
    public final List<Outpost> outposts = new ArrayList<>();
    public final List<Happening> live = new ArrayList<>();
    private final long[] next = new long[Kind.values().length];

    public static Events of(MinecraftServer server) {
        return null;
    }

    public static Events load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static boolean near(Level level, int cx, int cz) {
        return false;
    }

    private static boolean kept(Level level, BlockPos pos) {
        return false;
    }

    public static double storm(ServerLevel level, BlockPos pos) {
        return 0;
    }

    private static BlockPos spot(ServerLevel level, int least, int most, List<BlockPos> away) {
        return null;
    }

    public static BlockPos free(ServerLevel level, Kind kind) {
        return null;
    }

    private static BlockPos ground(ServerLevel level, int x, int z) {
        return null;
    }

    public long due(Kind kind) {
        return 0;
    }

    public Outpost raise(ServerLevel level, String name, BlockPos pos) {
        return null;
    }

    private static void flag(ServerLevel level, Outpost o) {
    }

    private void notice(MinecraftServer server, NoticePacket.Kind kind, String text) {
    }

    public Happening begin(ServerLevel level, Kind kind, BlockPos pos) {
        return null;
    }

    private static void crate(ServerLevel level, BlockPos pos, int stacks) {
    }

    private static void crash(ServerLevel level, Happening h) {
    }

    public void finish(Happening h, long now) {
    }

    private static boolean cargo(ServerLevel level, BlockPos pos) {
        return false;
    }

    public void land(ServerLevel level, Happening h) {
    }

    public void second(ServerLevel level) {
    }

    private void fight(ServerLevel level, Outpost o, Factions factions) {
    }

    private void plan(ServerLevel level) {
    }

    private List<Mark> marks(ServerPlayer player) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void dig(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void build(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent
    public static void explode(ExplosionEvent.Detonate event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }

    private static int osiris(net.minecraft.commands.CommandSourceStack source, String what, int value) {
        return 0;
    }
}
