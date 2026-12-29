package dev.timorousshadow.steelfront.mixin;

import com.simibubi.create.content.fluids.transfer.FluidManipulationBehaviour;
import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.fluids.transfer.FluidDrainingBehaviour", remap = false)
public abstract class DrainMixin {
    @Inject(method = "pullNext", at = @At("HEAD"), cancellable = true)
    private void steelfront$border(BlockPos root, boolean pretend, CallbackInfoReturnable<Boolean> done) {
        FluidManipulationBehaviour self = (FluidManipulationBehaviour) (Object) this;
        if (!Borders.around(self.getWorld(), self.getPos(), root, 16)) {
            done.setReturnValue(false);
        }
    }
}
