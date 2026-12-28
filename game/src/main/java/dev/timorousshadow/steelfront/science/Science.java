package dev.timorousshadow.steelfront.science;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.industry.Fluids;
import dev.timorousshadow.steelfront.industry.MachineBlock;
import dev.timorousshadow.steelfront.industry.MachineEntity;
import dev.timorousshadow.steelfront.industry.MachineEntity.Status;
import dev.timorousshadow.steelfront.net.EventPacket;
import dev.timorousshadow.steelfront.nuclear.Fallout;
import dev.timorousshadow.steelfront.nuclear.Radiation;
import dev.timorousshadow.steelfront.nuclear.ReactorEntity;
import dev.timorousshadow.steelfront.quest.Progress;
import dev.timorousshadow.steelfront.world.Events;
import dev.timorousshadow.steelfront.world.NpcEntity;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.items.ItemHandlerHelper;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Science extends SavedData {
    private static final long MINUTE = 60_000, DAY = 86_400_000;
    private static final int RADIUS = 8, SAMPLE = 15, FUSION = 300;
    private final CompoundTag visits;

    private Science(CompoundTag visits) {
        this.visits = visits;
    }

    public static Science of(MinecraftServer server) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    private static Faction owner(ServerLevel level, BlockPos pos) {
        return null;
    }

    private static void tell(MinecraftServer server, Faction f, String text) {
    }

    private static boolean pay(MachineEntity m) {
        return false;
    }

    public static Status work(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status lake(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    public static List<BlockPos> shell(BlockPos middle, Direction front) {
        return null;
    }

    private static Status dome(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status rescue(ServerLevel level, MachineEntity m) {
        return null;
    }

    private static Status clean(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status vault(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    public static int magnets(ServerLevel level, BlockPos at) {
        return 0;
    }

    private static Status fusion(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status detect(ServerLevel level, MachineEntity m) {
        return null;
    }

    private static void warn(ServerLevel level, MachineEntity m, String what, long when) {
    }

    private static Status weather(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    private static Status observe(ServerLevel level, MachineEntity m, int ticks) {
        return null;
    }

    public static void studied(ServerLevel level, BlockPos pos) {
    }

    private static float corner(long seed, int x, int z) {
        return 0;
    }

    public static float soil(ServerLevel level, int chunkX, int chunkZ) {
        return 0;
    }

    public static ItemStack cure(ServerPlayer patient, ItemStack stack) {
        return null;
    }

    public static List<String> faults(ServerLevel level, ReactorEntity r) {
        return null;
    }

    private static void inspect(MinecraftServer server) {
    }

    private static void visit(ServerLevel level, BlockPos pos) {
    }

    @SubscribeEvent
    public static void clock(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
