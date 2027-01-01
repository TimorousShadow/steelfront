package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import dev.timorousshadow.steelfront.vehicle.Care;
import dev.timorousshadow.steelfront.vehicle.VehicleAction;
import dev.timorousshadow.steelfront.vehicle.VehicleEntity;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;

public class LiftBlock extends DecorBlock {
    public static final int REACH = 64;
    private final boolean heavy;

    public LiftBlock(boolean heavy) {
        super(Block.box(0, 0, 0, 16, 4, 16), 0);
        this.heavy = heavy;
    }

    public BlockPos stop(Level level, BlockPos pos, boolean up) {
        for (int i = 1; i <= REACH; i++) {
            BlockPos at = up ? pos.above(i) : pos.below(i);
            if (level.isOutsideBuildHeight(at)) {
                return null;
            }
            if (level.getBlockState(at).is(this)) {
                return at;
            }
        }
        return null;
    }

    public static boolean fits(Level level, Entity e, double dy) {
        return level.noCollision(e, e.getBoundingBox().move(0, dy, 0).deflate(0.05).move(0, 0.06, 0));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockPos to = stop(level, pos, !player.isShiftKeyDown());
        if (to == null) {
            player.displayClientMessage(Component.literal(player.isShiftKeyDown() ? "No floor below" : "No floor above. Sneak to go down"), true);
            return InteractionResult.CONSUME;
        }
        Entity load = player;
        if (heavy) {
            load = level.getEntitiesOfClass(VehicleEntity.class, new AABB(pos).inflate(1.5, 1, 1.5), v -> v.speed() == 0 && v.puller == null && v.trailer == null).stream()
                .min(Comparator.comparingDouble(v -> v.distanceToSqr(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))).orElse(null);
            if (load == null) {
                player.displayClientMessage(Component.literal("Park a vehicle on the lift first"), true);
                return InteractionResult.CONSUME;
            }
            if (Care.refuse((VehicleEntity) load, player, VehicleAction.ENTER)) {
                return InteractionResult.CONSUME;
            }
        }
        double dy = to.getY() - pos.getY();
        if (!fits(level, load, dy)) {
            player.displayClientMessage(Component.literal("Something is in the way on that floor"), true);
            return InteractionResult.CONSUME;
        }
        if (heavy) {
            load.setPos(load.getX(), load.getY() + dy, load.getZ());
        } else {
            player.teleportTo(to.getX() + 0.5, to.getY() + 0.26, to.getZ() + 0.5);
            player.fallDistance = 0;
        }
        level.playSound(null, to, SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.7f, 0.7f);
        return InteractionResult.CONSUME;
    }
}
