package dev.timorousshadow.steelfront.vehicle;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import java.util.Comparator;
import java.util.function.BiConsumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Care {
    public static final int HORNS = 5;
    private static final int PAGES = 12;

    private Care() {
    }

    private static void tell(Player player, String text) {
    }

    public static boolean owns(VehicleEntity v, Player player) {
        return false;
    }

    public static boolean may(VehicleEntity v, Player player) {
        return false;
    }

    public static boolean refuse(VehicleEntity v, Player player, VehicleAction action) {
        return false;
    }

    public static void log(VehicleEntity v, String who, String what) {
    }

    public static float wear(BlockState below) {
        return 0;
    }

    public static void roll(VehicleEntity v, double metres) {
    }

    public static float hold(VehicleEntity v) {
        return 0;
    }

    public static boolean wheel(VehicleEntity v, Player player, ItemStack stack) {
        return false;
    }

    public static void tick(VehicleEntity v) {
    }

    public static dev.timorousshadow.steelfront.industry.MachineEntity.Status wash(net.minecraft.server.level.ServerLevel level, dev.timorousshadow.steelfront.industry.MachineEntity m) {
        return null;
    }

    public static void apply(VehicleEntity v, Player player, ItemStack stack) {
    }

    public static float lift(VehicleEntity v) {
        return 0;
    }

    private static boolean drives(VehicleEntity v) {
        return false;
    }

    public static void rope(VehicleEntity v, Player player, ItemStack stack) {
    }

    public static void honk(VehicleEntity v) {
    }

    public static final long WEEK = 7L * 24 * 3600 * 1000;
    public static final java.util.List<String> PATTERNS = java.util.List.of("plain", "stripes", "camo", "checks", "bands");

    public static long value(String item, int depth) {
        return 0;
    }

    public static void pay(VehicleEntity v) {
    }

    private static boolean charge(ServerPlayer p, long cost, String what) {
        return false;
    }

    private static VehicleEntity near(ServerPlayer p) {
        return null;
    }

    private static int with(CommandSourceStack source, boolean owner, BiConsumer<ServerPlayer, VehicleEntity> act) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        return 0;
    }

    private static void say(ServerPlayer p, String text) {
    }

    public static boolean claim(VehicleEntity v, Player p) {
        return false;
    }

    public static String plate(String text) {
        return null;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
