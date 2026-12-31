package dev.timorousshadow.steelfront.power;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Industry;
import dev.timorousshadow.steelfront.industry.Links;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.industry.MachineEntity.Status;
import dev.timorousshadow.steelfront.tool.Tools;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Grid extends SavedData {
    private static final int TRIP = 600, BLACKOUT = 2400, BILL = 1200;
    private static final Map<UUID, BlockPos> SPOOL = new HashMap<>();
    public final Set<String> shared = new HashSet<>();

    public static Grid of(MinecraftServer server) {
        return null;
    }

    public static Grid load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static int plant(ItemStack stack) {
        return 0;
    }

    public static Status work(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status dam(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status tide(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status fan(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status lava(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status track(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status light(ServerLevel level, MachineEntity m) {
        return null;
    }

    private static int push(ServerLevel level, MachineEntity m, Direction side, int most) {
        return 0;
    }

    private static Status gate(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static void tell(ServerLevel level, MachineEntity m, String text) {
    }

    private static void tell(MinecraftServer server, Faction f, String text) {
    }

    public static void bill(ServerLevel level, MachineEntity m) {
    }

    public static void wire(ServerPlayer player, BlockPos pos) {
    }

    public static String join(ServerPlayer player, PylonEntity a, PylonEntity b, ItemStack held) {
        return null;
    }

    private static void say(ServerPlayer player, String text) {
    }

    private static String pair(UUID a, UUID b) {
        return null;
    }

    private static Faction officer(ServerPlayer player) {
        return null;
    }

    public static String share(ServerPlayer player, String name) {
        return null;
    }

    public static void level(MachineEntity a, MachineEntity b, int most) {
    }

    @SubscribeEvent
    public static void clock(TickEvent.ServerTickEvent event) {
    }

    private static MachineEntity meter(ServerPlayer player) {
        return null;
    }

    public static String price(ServerPlayer player, MachineEntity m, int price) {
        return null;
    }

    public static String accept(ServerPlayer player, MachineEntity m) {
        return null;
    }

    private static int meter(ServerPlayer player, java.util.function.Function<MachineEntity, String> act) {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
