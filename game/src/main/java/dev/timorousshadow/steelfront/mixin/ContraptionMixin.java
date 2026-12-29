package dev.timorousshadow.steelfront.mixin;

import com.simibubi.create.content.contraptions.Contraption;
import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.contraptions.Contraption", remap = false)
public abstract class ContraptionMixin {
    @Shadow
    public BlockPos anchor;

    @Shadow
    protected abstract boolean customBlockPlacement(LevelAccessor level, BlockPos pos, BlockState state);

    @Inject(method = "movementAllowed", at = @At("HEAD"), cancellable = true)
    private void steelfront$border(BlockState state, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> done) {
        if (!Borders.may(level, anchor, pos)) {
            done.setReturnValue(false);
        }
    }

    @Redirect(method = "addBlocksToWorld", at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/contraptions/Contraption;customBlockPlacement(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean steelfront$land(Contraption self, LevelAccessor level, BlockPos pos, BlockState state) {
        if (level instanceof Level world && !Borders.may(world, anchor, pos)) {
            Block.dropResources(state, world, pos);
            return true;
        }
        return customBlockPlacement(level, pos, state);
    }
}
