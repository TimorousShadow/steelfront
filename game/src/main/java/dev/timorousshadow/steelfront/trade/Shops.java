package dev.timorousshadow.steelfront.trade;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import java.util.UUID;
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

    public static Container box(Level level, BlockPos pos) {
        return null;
    }

    private static BlockPos half(Level level, BlockPos pos) {
        return null;
    }

    private static ShopEntity above(Level level, BlockPos pos) {
        return null;
    }

    public static ShopEntity over(Level level, BlockPos pos) {
        return null;
    }

    private static Faction team(MinecraftServer server, ShopEntity shop) {
        return null;
    }

    private static boolean officer(Faction faction, UUID player) {
        return false;
    }

    public static boolean runs(ServerPlayer player, ShopEntity shop) {
        return false;
    }

    public static boolean opens(ServerPlayer player, ShopEntity shop) {
        return false;
    }

    public static boolean closed(ServerLevel level, BlockPos pos, UUID robots) {
        return false;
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

    private static boolean guard(Player player, ShopEntity shop) {
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void dig(BlockEvent.BreakEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void open(PlayerInteractEvent.RightClickBlock event) {
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void build(BlockEvent.EntityPlaceEvent event) {
    }

    @SubscribeEvent
    public static void explode(ExplosionEvent.Detonate event) {
    }
}
