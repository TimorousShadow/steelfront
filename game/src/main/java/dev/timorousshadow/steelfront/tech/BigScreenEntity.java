package dev.timorousshadow.steelfront.tech;

import dev.timorousshadow.steelfront.industry.Industry;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public class BigScreenEntity extends BlockEntity {
    public static final int WIDE = 15, HIGH = 9;

    public record Wall(BlockPos corner, int wide, int high) {
    }

    private Wall wall;
    private long checked = -100;

    public BigScreenEntity(BlockPos pos, BlockState state) {
        super(Industry.BIG_SCREEN.get(), pos, state);
    }

    public Wall wall() {
        if (wall == null || level.getGameTime() - checked > 20 || level.getGameTime() < checked) {
            checked = level.getGameTime();
            wall = find(level, worldPosition);
        }
        return wall;
    }

    public static Wall find(Level level, BlockPos from) {
        BlockState state = level.getBlockState(from);
        Direction right = state.getValue(BigScreenBlock.FACING).getCounterClockWise();
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<BlockPos> todo = new ArrayDeque<>(seen);
        int left = 0, most = 0, low = 0, top = 0;
        while (!todo.isEmpty()) {
            BlockPos at = todo.poll();
            BlockPos d = at.subtract(from);
            int side = d.getX() * right.getStepX() + d.getZ() * right.getStepZ();
            left = Math.min(left, side);
            most = Math.max(most, side);
            low = Math.min(low, d.getY());
            top = Math.max(top, d.getY());
            if (seen.size() > WIDE * HIGH) {
                return new Wall(from, 1, 1);
            }
            for (Direction way : new Direction[]{right, right.getOpposite(), Direction.UP, Direction.DOWN}) {
                BlockPos next = at.relative(way);
                if (level.isLoaded(next) && level.getBlockState(next) == state && seen.add(next)) {
                    todo.add(next);
                }
            }
        }
        int wide = most - left + 1, high = top - low + 1;
        return wide * high == seen.size() && wide <= WIDE && high <= HIGH ? new Wall(from.relative(right, left).above(top).immutable(), wide, high) : new Wall(from, 1, 1);
    }

    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(WIDE);
    }
}
