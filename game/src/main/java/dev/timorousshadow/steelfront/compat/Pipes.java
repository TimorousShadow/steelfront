package dev.timorousshadow.steelfront.compat;

import com.simibubi.create.content.fluids.FluidPropagator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraftforge.fml.ModList;

public final class Pipes {
    private static Boolean here;

    private Pipes() {
    }

    public static boolean opens(BlockGetter level, BlockPos pos, Direction side) {
        if (here == null) {
            here = ModList.get() != null && ModList.get().isLoaded("create");
        }
        return here && Inner.opens(level, pos, side);
    }

    private static final class Inner {
        private static boolean opens(BlockGetter level, BlockPos pos, Direction side) {
            var state = level.getBlockState(pos);
            var pipe = state.hasBlockEntity() ? FluidPropagator.getPipe(level, pos) : null;
            return pipe != null && pipe.canHaveFlowToward(state, side);
        }
    }
}
