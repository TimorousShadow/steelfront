package dev.timorousshadow.steelfront.mixin;

import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.fluids.FluidStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.fluids.OpenEndedPipe", remap = false)
public abstract class SpoutMixin {
    @Shadow
    private BlockPos pos;

    @Shadow
    private BlockPos outputPos;

    @Shadow
    public abstract Level getWorld();

    @Inject(method = "removeFluidFromSpace", at = @At("HEAD"), cancellable = true)
    private void steelfront$draw(boolean pretend, CallbackInfoReturnable<FluidStack> done) {
        if (!Borders.may(getWorld(), pos, outputPos)) {
            done.setReturnValue(FluidStack.EMPTY);
        }
    }

    @Inject(method = "provideFluidToSpace", at = @At("HEAD"), cancellable = true)
    private void steelfront$pour(FluidStack fluid, boolean pretend, CallbackInfoReturnable<Boolean> done) {
        if (!Borders.may(getWorld(), pos, outputPos)) {
            done.setReturnValue(false);
        }
    }
}
