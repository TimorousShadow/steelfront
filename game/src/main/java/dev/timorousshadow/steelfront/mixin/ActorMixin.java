package dev.timorousshadow.steelfront.mixin;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import dev.timorousshadow.steelfront.compat.Borders;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.simibubi.create.content.contraptions.AbstractContraptionEntity", remap = false)
public abstract class ActorMixin {
    @Inject(method = "isActorActive", at = @At("HEAD"), cancellable = true)
    private void steelfront$border(MovementContext context, MovementBehaviour actor, CallbackInfoReturnable<Boolean> done) {
        if (context.position != null && context.contraption != null && !Borders.around(context.world, context.contraption.anchor, BlockPos.containing(context.position), 2)) {
            done.setReturnValue(false);
        }
    }
}
