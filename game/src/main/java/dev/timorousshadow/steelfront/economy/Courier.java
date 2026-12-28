package dev.timorousshadow.steelfront.economy;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.quest.Job;
import dev.timorousshadow.steelfront.quest.Progress;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.random.RandomGenerator;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Courier extends SavedData {
    public static final int DAILY = 5, NEAR = 600, FAR = 2500, REACH = 16, FASTEST = 40;

    public static class Trip {
        public int x, z, count, far;
        public long start, day, pay;
        public boolean open;
    }

    public final Map<UUID, Trip> trips = new HashMap<>();

    public static Courier of(MinecraftServer server) {
        return null;
    }

    public static Courier load(CompoundTag tag) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static long pay(int far) {
        return 0;
    }

    public String take(Level level, UUID who, BlockPos from, long now, RandomGenerator random) {
        return null;
    }

    public String arrive(MinecraftServer server, UUID who, Level level, BlockPos at, long now) {
        return null;
    }

    public static void use(ServerPlayer p, ItemStack stack) {
    }

    private static int say(ServerPlayer p, String text) {
        return 0;
    }

    @SubscribeEvent
    public static void commands(RegisterCommandsEvent event) {
    }
}
