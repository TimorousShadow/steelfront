package dev.timorousshadow.steelfront.world;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.timorousshadow.steelfront.Steelfront;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Steelfront.ID)
public final class Raise {
    private static final long SLICE = 15_000_000L;
    private static final int AHEAD = 6;
    private static final TicketType<ChunkPos> HOLD = TicketType.create("steelfront_raise", Comparator.comparingLong(ChunkPos::toLong));
    private static Raise now;

    public final ServerLevel level;
    public final BlockPos origin;
    public final Plant.Plan plan;
    public long longest, spent;
    public int ticks;
    private final BlockState[] states;
    private final short[] cells;
    private final List<ChunkPos> chunks = new ArrayList<>();
    private final List<BlockPos> shaped = new ArrayList<>();
    private final Runnable then;
    private int chunk, cell, held, shape, thing;
    private boolean swept;

    public Raise(ServerLevel level, BlockPos origin, Plant.Plan plan, Runnable then) {
        this.level = level;
        this.origin = origin;
        this.plan = plan;
        this.then = then;
        states = plan.palette.stream().map(text -> {
            try {
                return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(), text, false).blockState();
            } catch (CommandSyntaxException e) {
                throw new IllegalStateException(text, e);
            }
        }).toArray(BlockState[]::new);
        cells = new short[plan.size[0] * plan.size[1] * plan.size[2]];
        int at = 0;
        for (int i = 0; i < plan.runs.length; i += 2) {
            java.util.Arrays.fill(cells, at, at + plan.runs[i + 1], (short) plan.runs[i]);
            at += plan.runs[i + 1];
        }
        ChunkPos low = new ChunkPos(origin);
        ChunkPos high = new ChunkPos(origin.offset(plan.size[0] - 1, 0, plan.size[2] - 1));
        for (int x = low.x; x <= high.x; x++) {
            for (int z = low.z; z <= high.z; z++) {
                chunks.add(new ChunkPos(x, z));
            }
        }
    }

    public static boolean busy() {
        return false;
    }

    public static void start(Raise raise) {
    }

    public int percent() {
        return 0;
    }

    public BlockState planned(int x, int y, int z) {
        return null;
    }

    private boolean blocks(long until) {
        return false;
    }

    public boolean step(long until) {
        return false;
    }

    private void back(int i) {
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
    }

    @SubscribeEvent
    public static void stop(ServerStoppedEvent event) {
    }
}
