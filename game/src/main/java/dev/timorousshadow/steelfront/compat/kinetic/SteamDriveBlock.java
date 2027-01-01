package dev.timorousshadow.steelfront.compat.kinetic;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import dev.timorousshadow.steelfront.compat.Drives;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class SteamDriveBlock extends DirectionalKineticBlock implements IBE<SteamDriveEntity> {
    public SteamDriveBlock() {
        super(Properties.of().strength(4, 12).sound(SoundType.METAL).noOcclusion().requiresCorrectToolForDrops());
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<SteamDriveEntity> getBlockEntityClass() {
        return SteamDriveEntity.class;
    }

    @Override
    @SuppressWarnings("unchecked")
    public BlockEntityType<? extends SteamDriveEntity> getBlockEntityType() {
        return (BlockEntityType<SteamDriveEntity>) Drives.type.get();
    }
}
