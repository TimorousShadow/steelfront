package dev.timorousshadow.steelfront.faction;

import dev.timorousshadow.steelfront.tech.DecorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class GuardBlock extends DecorBlock {
    private final boolean vault;

    public GuardBlock(boolean vault) {
        super(vault ? Block.box(0, 0, 0, 16, 16, 16) : Block.box(2, 0, 2, 14, 16, 14), vault ? 0 : 7);
        this.vault = vault;
    }

    public static void note(ServerLevel level, BlockPos pos, boolean here) {
    }

    @Override
    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moving) {
        super.onPlace(state, level, pos, old, moving);
        if (!vault && level instanceof ServerLevel s && !old.is(this)) {
            note(s, pos, true);
        }
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        if (!vault && level instanceof ServerLevel s && !next.is(this)) {
            note(s, pos, false);
        }
        super.onRemove(state, level, pos, next, moving);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            if (vault) {
                Realm.vault(p, pos);
            } else {
                note(p.serverLevel(), pos, true);
                p.displayClientMessage(net.minecraft.network.chat.Component.literal(Factions.of(p.server).at(level, pos) == null ? "Place the guard post on your faction's land" : "This post reports strangers within 96 blocks on this land"), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
