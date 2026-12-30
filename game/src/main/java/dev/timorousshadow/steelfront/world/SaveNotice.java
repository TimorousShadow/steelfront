package dev.timorousshadow.steelfront.world;

import dev.timorousshadow.steelfront.Steelfront;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class SaveNotice {
    public static final int EVERY = 6000, AHEAD = 60;

    private SaveNotice() {
    }

    public static boolean due(int tick) {
        return false;
    }

    public static void warn(MinecraftServer server) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void command(CommandEvent event) {
    }
}
