package dev.timorousshadow.steelfront.lock;

import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.Util;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.DEDICATED_SERVER)
public final class Linger {
    private static final long MOST = 85_000;
    private static final Field TIME = ObfuscationReflectionHelper.findField(ServerGamePacketListenerImpl.class, "f_9747_");
    private static final Field WAITING = ObfuscationReflectionHelper.findField(ServerGamePacketListenerImpl.class, "f_9748_");
    private static final Map<UUID, Long> QUIET = new HashMap<>();

    private Linger() {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    public static void hold(ServerGamePacketListenerImpl to, UUID who, String name, long now) {
    }

    @SubscribeEvent
    public static void enter(PlayerEvent.PlayerLoggedInEvent event) {
    }

    @SubscribeEvent
    public static void leave(PlayerEvent.PlayerLoggedOutEvent event) {
    }
}
