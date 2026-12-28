package dev.timorousshadow.steelfront.essentials;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.world.SafeZone;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Wild {
    public static final int NEAR = 600, FAR = 4000, REST = 6000, TRIES = 8, PATIENCE = 400;
    private static final TicketType<ChunkPos> LOOK = TicketType.create("steelfront_wild", Comparator.comparingLong(ChunkPos::toLong), 600);
    private static final Map<UUID, Search> ASKED = new HashMap<>();
    private static final Map<UUID, Integer> USED = new HashMap<>();

    private static final class Search {
        ChunkPos at;
        int tries, since;
    }

    private Wild() {
    }

    public static String ask(ServerPlayer p) {
        return null;
    }

    private static boolean next(ServerLevel level, Search s, int now) {
        return false;
    }

    public static boolean free(ServerLevel level, ChunkPos at) {
        return false;
    }

    public static BlockPos ground(ServerLevel level, ChunkPos at) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void stopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
    }
}
