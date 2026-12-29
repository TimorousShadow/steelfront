package dev.timorousshadow.steelfront.mixin;

import com.simibubi.create.content.fluids.transfer.FluidManipulationBehaviour;
import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.Fluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.fluids.transfer.FluidFillingBehaviour", remap = false)
public abstract class FillMixin {
    @Inject(method = "tryDeposit", at = @At("HEAD"), cancellable = true)
    private void steelfront$border(Fluid fluid, BlockPos root, boolean pretend, CallbackInfoReturnable<Boolean> done) {
        FluidManipulationBehaviour self = (FluidManipulationBehaviour) (Object) this;
        if (!Borders.around(self.getWorld(), self.getPos(), root, 16)) {
            done.setReturnValue(false);
        }
    }
}
