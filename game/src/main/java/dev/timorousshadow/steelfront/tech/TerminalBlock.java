package dev.timorousshadow.steelfront.tech;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class TerminalBlock extends DecorBlock {
    public TerminalBlock() {
        super(Block.box(1, 0, 3, 15, 16, 14), 4);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            Office.terminal(p, pos, p.getMainHandItem());
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
