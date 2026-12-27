package dev.timorousshadow.steelfront.client;

import com.mojang.logging.LogUtils;
import dev.timorousshadow.steelfront.Steelfront;
import io.netty.channel.Channel;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.Connection;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID, value = Dist.CLIENT)
public final class Wake {
    private static int waited;

    private Wake() {
    }

    private static Connection of(Screen screen) {
        for (Field field : ConnectScreen.class.getDeclaredFields()) {
            if (field.getType() == Connection.class) {
                try {
                    field.setAccessible(true);
                    return (Connection) field.get(screen);
                } catch (IllegalAccessException e) {
                    return null;
                }
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!(Minecraft.getInstance().screen instanceof ConnectScreen screen)) {
            waited = 0;
            return;
        }
        if (++waited % 20 == 0) {
            Connection connection = of(screen);
            Channel channel = connection == null ? null : connection.channel();
            if (channel != null && channel.isOpen()) {
                boolean auto = channel.config().isAutoRead();
                LogUtils.getLogger().debug("Waiting for the server, {} ticks, auto read {}", waited, auto);
                if (auto) {
                    channel.eventLoop().execute(channel::read);
                }
            }
        }
    }
}
