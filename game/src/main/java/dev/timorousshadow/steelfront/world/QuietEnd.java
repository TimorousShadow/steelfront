package dev.timorousshadow.steelfront.world;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.dimension.end.EndDragonFight;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

@Mod.EventBusSubscriber(modid = "steelfront")
public final class QuietEnd {
    private static final String KILLED = "f_64068_", BEFORE = "f_64069_", SCAN = "f_64071_", PORTAL = "f_64072_", CREDITS = "f_8928_";

    private QuietEnd() {
    }

    private static <T> T get(EndDragonFight fight, String field) {
        return null;
    }

    private static void set(EndDragonFight fight, String field) {
    }

    public static boolean settled(EndDragonFight fight) {
        return false;
    }

    public static boolean settle(ServerLevel level) {
        return false;
    }

    public static BlockPos portal(EndDragonFight fight) {
        return null;
    }

    public static boolean credits(ServerPlayer player) {
        return false;
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void join(EntityJoinLevelEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void leave(EntityTravelToDimensionEvent event) {
    }

    @SubscribeEvent
    public static void crystal(PlayerInteractEvent.RightClickBlock event) {
    }
}
