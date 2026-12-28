package dev.timorousshadow.steelfront.air;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.tool.Tools;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Airmail extends SavedData {
    public static final int LOAD = 9, FAR = 3000;

    public record Trip(BlockPos to, long due, List<ItemStack> items) {
    }

    public final List<Trip> trips = new ArrayList<>();

    public static Airmail of(ServerLevel level) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public static InteractionResult use(ServerPlayer p, ItemStack drone, UseOnContext context) {
        return null;
    }

    public void step(ServerLevel level) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
    }

    private static void tell(ServerPlayer p, String text) {
    }
}
