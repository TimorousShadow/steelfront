package dev.timorousshadow.steelfront.mixin;

import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.saw.SawBlockEntity", remap = false)
public abstract class SawMixin {
    @Inject(method = "canBreak", at = @At("HEAD"), cancellable = true)
    private void steelfront$border(BlockState state, float hardness, CallbackInfoReturnable<Boolean> done) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (!Borders.around(self.getLevel(), self.getBlockPos(), self.getBlockPos(), 8)) {
            done.setReturnValue(false);
        }
    }
}
