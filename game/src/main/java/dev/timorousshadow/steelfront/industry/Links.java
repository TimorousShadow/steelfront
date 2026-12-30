package dev.timorousshadow.steelfront.industry;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class Links {
    public enum Type {
        POWER(() -> ForgeCapabilities.ENERGY), FLUID(() -> ForgeCapabilities.FLUID_HANDLER), ITEM(() -> ForgeCapabilities.ITEM_HANDLER), SIGNAL(() -> dev.timorousshadow.steelfront.launch.Signal.PORT);

        private final Supplier<Capability<?>> capability;

        Type(Supplier<Capability<?>> capability) {
            this.capability = capability;
        }

        public Capability<?> capability() {
            return capability.get();
        }
    }

    public record End(BlockPos pos, Direction side) {
    }

    private static final int LIMIT = 4096;

    private Links() {
    }

    public static boolean joins(BlockGetter level, BlockPos pos, Direction side, Type type) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ConduitBlock conduit) {
            return conduit.type == type;
        }
        BlockEntity be = level.getBlockEntity(pos);
        return be != null && be.getCapability(type.capability(), side).isPresent();
    }

    public static boolean cut(BlockGetter level, BlockPos pos, Direction side) {
        return level.getBlockState(pos).getBlock() instanceof ConduitBlock && level.getBlockEntity(pos) instanceof ConduitEntity e && e.cut(side);
    }

    private static boolean tile(BlockGetter level, BlockPos pos, Type type) {
        return type == Type.POWER && level.getBlockState(pos).getBlock() instanceof MachineBlock block && block == Industry.BLOCK.get("solar_tile").get();
    }

    private static boolean station(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() == Industry.BLOCK.get("transformer_station").get();
    }

    public static List<End> find(Level level, BlockPos from, Type type) {
        return find(level, from, type, null);
    }

    public static List<End> find(Level level, BlockPos from, Type type, Direction only) {
        List<End> ends = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>(Set.of(from));
        ArrayDeque<BlockPos> open = new ArrayDeque<>(List.of(from));
        while (!open.isEmpty() && seen.size() < LIMIT) {
            BlockPos at = open.poll();
            boolean pylon = type == Type.POWER && level.getBlockEntity(at) instanceof dev.timorousshadow.steelfront.power.PylonEntity;
            if (pylon) {
                for (BlockPos far : ((dev.timorousshadow.steelfront.power.PylonEntity) level.getBlockEntity(at)).lines) {
                    if (level.isLoaded(far) && level.getBlockEntity(far) instanceof dev.timorousshadow.steelfront.power.PylonEntity && seen.add(far)) {
                        open.add(far);
                    }
                }
            }
            for (Direction side : Direction.values()) {
                if (only != null && at.equals(from) && side != only) {
                    continue;
                }
                BlockPos next = at.relative(side);
                if (seen.contains(next) || !level.isLoaded(next) || cut(level, at, side) || cut(level, next, side.getOpposite())) {
                    continue;
                }
                if (type == Type.POWER && level.getBlockEntity(next) instanceof dev.timorousshadow.steelfront.power.PylonEntity) {
                    if (at.equals(from) && station(level, at)) {
                        seen.add(next);
                        open.add(next);
                    }
                } else if (pylon && !station(level, next)) {
                    continue;
                } else if (tile(level, next, type)) {
                    seen.add(next);
                    open.add(next);
                } else if (level.getBlockState(next).getBlock() instanceof ConduitBlock conduit) {
                    if (conduit.type == type) {
                        seen.add(next);
                        open.add(next);
                    }
                } else if (joins(level, next, side.getOpposite(), type)) {
                    seen.add(next);
                    ends.add(new End(next, side.getOpposite()));
                }
            }
        }
        return ends;
    }
}
