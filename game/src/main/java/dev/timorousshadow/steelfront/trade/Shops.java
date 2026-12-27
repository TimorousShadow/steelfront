package dev.timorousshadow.steelfront.trade;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.economy.Bank;
import dev.timorousshadow.steelfront.net.TradePackets;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Shops {
    private Shops() {
    }

    private static int room(ServerPlayer player, ItemStack item) {
        return 0;
    }

    private static void give(ServerPlayer player, ItemStack item, int count) {
    }

    public static void order(ServerPlayer player, TradePackets.Shop o) {
    }

    public static String act(ServerPlayer player, ShopEntity shop, TradePackets.Shop o) {
        return null;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void dig(BlockEvent.BreakEvent event) {
    }
}
