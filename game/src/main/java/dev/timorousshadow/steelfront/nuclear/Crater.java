package dev.timorousshadow.steelfront.nuclear;

import dev.timorousshadow.steelfront.world.SafeZone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.slf4j.LoggerFactory;

final class Crater {
    static final double WIDE = 280, DEEP = 110;
    private static final long BUDGET = 14_000_000;
    private static final int WAIT = 20 * 150;
    private static final TicketType<ChunkPos> TICKET = TicketType.create("steelfront_crater", Comparator.comparingLong(ChunkPos::toLong), WAIT + 200);
    private final ServerLevel level;
    private Vec3 at;
    private boolean grounded;
    private final double r, deep;
    private final List<ChunkPos> left = new ArrayList<>();
    private final Map<BlockState, Boolean> soft = new IdentityHashMap<>();
    private final long began = System.nanoTime();
    private long blocks, worst;
    private int age, low = Integer.MAX_VALUE, done;

    Crater(ServerLevel level, Vec3 at, double yield) {
        this.level = level;
        this.at = at;
        this.r = WIDE * Math.cbrt(yield);
        this.deep = DEEP * Math.cbrt(yield);
        ChunkPos mid = new ChunkPos(BlockPos.containing(at));
        int reach = Mth.ceil(r / 16) + 1;
        for (int x = -reach; x <= reach; x++) {
            for (int z = -reach; z <= reach; z++) {
                ChunkPos c = new ChunkPos(mid.x + x, mid.z + z);
                if (far(c) < r && !SafeZone.covers(level, c.x, c.z) && !dev.timorousshadow.steelfront.god.God.lies(level, c.x, c.z)) {
                    left.add(c);
                    level.getChunkSource().addRegionTicket(TICKET, c, 0, c);
                }
            }
        }
        left.sort(Comparator.comparingDouble(this::far));
    }

    private double far(ChunkPos c) {
        return 0;
    }

    boolean step() {
        return false;
    }

    private boolean soft(BlockState state) {
        return false;
    }

    private void dig(LevelChunk chunk) {
    }
}
