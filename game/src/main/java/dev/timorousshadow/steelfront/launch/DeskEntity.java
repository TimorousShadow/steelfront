package dev.timorousshadow.steelfront.launch;

import dev.timorousshadow.steelfront.industry.Industry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

public class DeskEntity extends BlockEntity {
    private final LazyOptional<Signal> signal = LazyOptional.of(() -> new Signal() {
    });

    public DeskEntity(BlockPos pos, BlockState state) {
        super(Industry.DESK.get(), pos, state);
    }

    @Override
    public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        return cap == Signal.PORT && side == getBlockState().getValue(HorizontalDirectionalBlock.FACING).getOpposite() ? signal.cast() : super.getCapability(cap, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        signal.invalidate();
    }
}
