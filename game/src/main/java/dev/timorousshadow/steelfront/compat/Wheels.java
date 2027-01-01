package dev.timorousshadow.steelfront.compat;

import dev.timorousshadow.steelfront.world.Current;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class Wheels {
    public static final int MOST = 4, FALL = 4;

    private Wheels() {
    }

    public static int push(Level level, BlockPos wheel, Set<BlockPos> around) {
        if (level == null || level.isClientSide || Current.fans(level).isEmpty()) {
            return 1;
        }
        double best = 0;
        for (BlockPos each : around) {
            BlockPos at = wheel.offset(each);
            for (int up = 0; up <= FALL && level.isLoaded(at.above(up)) && level.getFluidState(at.above(up)).is(FluidTags.WATER); up++) {
                best = Math.max(best, Current.made(level, Vec3.atCenterOf(at.above(up))).length());
            }
        }
        return best < 0.03 ? 1 : (int) Math.min(MOST, 2 + Math.floor(best * 10));
    }
}
