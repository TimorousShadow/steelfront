package dev.timorousshadow.steelfront.sea;

import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.net.LightPacket;
import dev.timorousshadow.steelfront.net.Net;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public class Lights extends SavedData {
    public final Map<Long, Boolean> all = new HashMap<>();

    public static Lights of(ServerLevel level) {
        return null;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        return null;
    }

    public void set(BlockPos pos, boolean tower) {
    }

    public void clear(BlockPos pos) {
    }

    public LightPacket near(BlockPos at) {
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
    }
}
