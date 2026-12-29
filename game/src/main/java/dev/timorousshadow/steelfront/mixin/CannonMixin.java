package dev.timorousshadow.steelfront.mixin;

import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity", remap = false)
public abstract class CannonMixin {
    @Inject(method = "shouldPlace", at = @At("HEAD"), cancellable = true)
    private void steelfront$border(BlockPos pos, BlockState state, BlockEntity be, BlockState old, BlockState other, boolean normal, CallbackInfoReturnable<Boolean> done) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (!Borders.may(self.getLevel(), self.getBlockPos(), pos)) {
            done.setReturnValue(false);
        }
    }
}
