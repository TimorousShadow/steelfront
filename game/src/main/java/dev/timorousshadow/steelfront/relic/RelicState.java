package dev.timorousshadow.steelfront.relic;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = "steelfront")
public final class RelicState {
    public static final int SUIT = 1, WINGS = 2, BOOTS = 4, HELM = 8, STORM = 16, GIANT = 32, TINY = 64, FROZEN = 128;
    public static final Map<UUID, Integer> SERVER = new ConcurrentHashMap<>(), CLIENT = new ConcurrentHashMap<>();
    public static final Map<UUID, Long> SINCE = new ConcurrentHashMap<>();

    private RelicState() {
    }

    public static int mask(Player player) {
        return (player.level().isClientSide ? CLIENT : SERVER).getOrDefault(player.getUUID(), 0);
    }

    public static boolean has(Player player, int flag) {
        return (mask(player) & flag) != 0;
    }

    public static float size(Player player) {
        return has(player, GIANT) ? 5 : has(player, TINY) ? 0.2f : 1;
    }

    @SubscribeEvent
    public static void size(EntityEvent.Size event) {
        if (!(event.getEntity() instanceof Player player) || player.level() == null || SERVER.isEmpty() && CLIENT.isEmpty()) {
            return;
        }
        float size = size(player);
        if (size != 1) {
            EntityDimensions now = event.getNewSize();
            event.setNewSize(now.scale(size));
            event.setNewEyeHeight(event.getNewEyeHeight() * size);
        }
    }
}
