package dev.timorousshadow.steelfront.works;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.ItemHandlerHelper;

public class ConveyorBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 4, 16);

    public ConveyorBlock() {
        super(Properties.of().strength(1.5f, 4).sound(SoundType.METAL).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection());
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        carry(state, level, pos, entity);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        carry(state, level, pos, entity);
    }

    private void carry(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.isShiftKeyDown() || !entity.onGround() || level.hasNeighborSignal(pos)) {
            return;
        }
        Direction way = state.getValue(FACING);
        Vec3 mid = Vec3.atCenterOf(pos);
        boolean alongX = way.getAxis() == Direction.Axis.X;
        double pull = alongX ? mid.z - entity.getZ() : mid.x - entity.getX();
        double speed = 0.1;
        Vec3 now = entity.getDeltaMovement();
        entity.setDeltaMovement(alongX ? way.getStepX() * speed : pull * 0.2, now.y, alongX ? pull * 0.2 : way.getStepZ() * speed);
        if (!level.isClientSide && entity instanceof ItemEntity item && item.isAlive()) {
            item.setExtendedLifetime();
            BlockEntity end = level.getBlockEntity(pos.relative(way));
            double gone = alongX ? (item.getX() - mid.x) * way.getStepX() : (item.getZ() - mid.z) * way.getStepZ();
            if (end != null && gone > 0.2) {
                end.getCapability(ForgeCapabilities.ITEM_HANDLER, way.getOpposite()).ifPresent(to -> {
                    ItemStack left = ItemHandlerHelper.insertItemStacked(to, item.getItem().copy(), false);
                    if (left.isEmpty()) {
                        item.discard();
                    } else {
                        item.setItem(left);
                    }
                });
            }
        }
    }
}
