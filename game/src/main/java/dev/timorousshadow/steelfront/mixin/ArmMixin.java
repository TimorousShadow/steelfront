package dev.timorousshadow.steelfront.mixin;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import dev.timorousshadow.steelfront.compat.Borders;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity", remap = false)
public abstract class ArmMixin {
    @Shadow
    List<ArmInteractionPoint> inputs;

    @Shadow
    List<ArmInteractionPoint> outputs;

    @Inject(method = "initInteractionPoints", at = @At("RETURN"))
    private void steelfront$border(CallbackInfo done) {
        BlockEntity self = (BlockEntity) (Object) this;
        inputs.removeIf(p -> !Borders.may(self.getLevel(), self.getBlockPos(), p.getPos()));
        outputs.removeIf(p -> !Borders.may(self.getLevel(), self.getBlockPos(), p.getPos()));
    }
}
