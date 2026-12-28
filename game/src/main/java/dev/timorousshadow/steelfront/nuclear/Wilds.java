package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.Content;
import dev.timorousshadow.steelfront.Steelfront;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.net.EventPacket;
import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Wilds {
    public static final int CELL = 1200, CLEAR = 700;
    private static final String INSIDE = "SteelfrontWild";
    private static final DustParticleOptions DUST = new DustParticleOptions(new Vector3f(0.72f, 0.86f, 0.2f), 1.1f);

    public record Zone(int x, int z, int radius, double strength) {
    }

    private Wilds() {
    }

    public static Zone zone(long seed, int cx, int cz) {
        return null;
    }

    public static List<Zone> around(ServerLevel level, double x, double z, double range) {
        return null;
    }

    public static double open(Zone zone, double x, double z) {
        return 0;
    }

    public static double rate(ServerLevel level, BlockPos pos) {
        return 0;
    }

    public static List<EventPacket.Mark> marks(ServerPlayer player) {
        return null;
    }

    @SubscribeEvent
    public static void walk(TickEvent.PlayerTickEvent event) {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void dig(BlockEvent.BreakEvent event) {
    }

    public static Vec3 middle(ServerLevel level, Zone zone) {
        return null;
    }
}
