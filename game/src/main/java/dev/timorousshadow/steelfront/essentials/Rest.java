package dev.timorousshadow.steelfront.essentials;

import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.SleepStatus;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

import java.util.List;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Rest extends SleepStatus {
    @Override
    public boolean update(List<ServerPlayer> players) {
        return false;
    }

    @SubscribeEvent
    public static void load(LevelEvent.Load event) {
    }
}
