package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Peace {
    public static boolean barred(Entity entity) {
        return entity instanceof Enemy && !(entity instanceof EnderDragon);
    }

    @SubscribeEvent
    public static void join(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && barred(event.getEntity())) {
            event.setCanceled(true);
        }
    }
}
