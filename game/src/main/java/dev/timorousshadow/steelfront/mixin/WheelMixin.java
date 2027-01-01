package dev.timorousshadow.steelfront.mixin;

import com.simibubi.create.content.kinetics.base.GeneratingKineticBlockEntity;
import dev.timorousshadow.steelfront.compat.Wheels;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.waterwheel.WaterWheelBlockEntity", remap = false)
public abstract class WheelMixin extends GeneratingKineticBlockEntity {
    @Unique
    private int steelfront$push;

    private WheelMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Shadow
    protected abstract Set<BlockPos> getOffsetsToCheck();

    @Inject(method = "determineAndApplyFlowScore", at = @At("TAIL"))
    private void steelfront$fans(CallbackInfo done) {
        if (getLevel() == null || getLevel().isClientSide) {
            return;
        }
        int now = Wheels.push(getLevel(), getBlockPos(), getOffsetsToCheck());
        if (now != Math.max(1, steelfront$push)) {
            steelfront$push = now;
            updateGeneratedRotation();
        }
    }

    @Inject(method = "getGeneratedSpeed", at = @At("RETURN"), cancellable = true)
    private void steelfront$faster(CallbackInfoReturnable<Float> speed) {
        if (steelfront$push > 1) {
            speed.setReturnValue(speed.getReturnValueF() * steelfront$push);
        }
    }

    @Override
    public float calculateAddedStressCapacity() {
        float each = super.calculateAddedStressCapacity() / Math.max(1, steelfront$push);
        lastCapacityProvided = each;
        return each;
    }
}
