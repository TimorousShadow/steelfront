package dev.timorousshadow.steelfront.build;

import dev.timorousshadow.steelfront.faction.Faction;
import dev.timorousshadow.steelfront.faction.Factions;
import dev.timorousshadow.steelfront.tech.ScreenBlock;
import dev.timorousshadow.steelfront.tech.ScreenEntity;
import dev.timorousshadow.steelfront.tool.Tools;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SignBlock extends ScreenBlock {
    public final boolean flag;

    public SignBlock(boolean flag) {
        this.flag = flag;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return flag ? box(6, 0, 6, 10, 16, 10) : super.getShape(state, level, pos, context);
    }

    private static void fly(Level level, BlockPos pos) {
        if (level.getServer() != null && level.getBlockEntity(pos) instanceof ScreenEntity sign) {
            Faction f = Factions.of(level.getServer()).at(level, pos);
            sign.text[0] = f == null ? "" : f.tag;
            sign.tint(f == null ? 0xE8E8EC : f.colour);
        }
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
        if (flag) {
            fly(level, pos);
        }
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (flag) {
            if (player instanceof ServerPlayer p && Tools.allowed(p, pos)) {
                fly(level, pos);
                p.displayClientMessage(Component.literal("Flag updated"), true);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (held.getItem() instanceof DyeItem dye) {
            if (player instanceof ServerPlayer p && Tools.allowed(p, pos) && level.getBlockEntity(pos) instanceof ScreenEntity sign) {
                float[] c = dye.getDyeColor().getTextureDiffuseColors();
                sign.tint(net.minecraft.util.Mth.color(c[0], c[1], c[2]));
                if (!p.getAbilities().instabuild) {
                    held.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}
