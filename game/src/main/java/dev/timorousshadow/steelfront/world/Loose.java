package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Loose {
    private static final Set<String> NAMES = Set.of("starved_stalker_aggro", "the_starved_stalker", "haggardfish");
    private static final Map<EntityType<?>, Boolean> KNOWN = new ConcurrentHashMap<>();

    private Loose() {
    }

    public static boolean is(EntityType<?> type) {
        return KNOWN.computeIfAbsent(type, t -> {
            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(t);
            return key != null && key.getNamespace().equals("the_starved_stalker") && NAMES.contains(key.getPath());
        });
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void tick(LivingEvent.LivingTickEvent event) {
        LivingEntity m = event.getEntity();
        if (!is(m.getType())) {
            return;
        }
        if (m.level().isClientSide) {
            m.noPhysics = true;
            return;
        }
        if (!m.isInWall()) {
            return;
        }
        double y = m.getY();
        for (int i = 1; i <= 24; i++) {
            m.setPos(m.getX(), y + i * 0.5, m.getZ());
            if (!m.isInWall()) {
                return;
            }
        }
        m.discard();
        event.setCanceled(true);
    }
}
