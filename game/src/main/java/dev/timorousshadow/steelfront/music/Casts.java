package dev.timorousshadow.steelfront.music;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.essentials.Talks;
import dev.timorousshadow.steelfront.net.MusicPackets;
import dev.timorousshadow.steelfront.net.Net;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Casts {
    private static final int NEAR = 20, FAR = 24;
    private static final Map<UUID, Cast> ALL = new HashMap<>();

    private static final class Cast {
        String song = "";
        long start, beat;
        int entity, volume;
        List<Integer> tone = Equalizer.FLAT;
        boolean fresh;
        final Set<UUID> ears = new HashSet<>();
    }

    private Casts() {
    }

    public static Set<UUID> hearing(ServerPlayer p) {
        return null;
    }

    public static void cast(ServerPlayer p, MusicPackets.Cast m) {
    }

    private static void send(ServerPlayer to, Cast c, Music.Track t) {
    }

    private static void stop(MinecraftServer server, UUID who) {
    }

    public static void step(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }
}
