package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.HangingBreakEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Paintings, item frames and leash knots breaking: {@link HangingBreakEvent}. */
@Mixin(BlockAttachedEntity.class)
public abstract class BlockAttachedEntityEventsMixin {
    @WrapOperation(method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/decoration/BlockAttachedEntity;survives()Z"))
    private boolean weaver$survives(BlockAttachedEntity self, Operation<Boolean> original) {
        boolean survives = original.call(self);
        if (!survives && GameEvents.hasListeners(HangingBreakEvent.class)
                && GameEvents.canceled(GameEvents.post(new HangingBreakEvent(self,
                HangingBreakEvent.Cause.OBSTRUCTION, null), self.level()))) {
            return true;
        }
        return survives;
    }

    @Inject(method = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/decoration/BlockAttachedEntity;kill(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;)V"),
            cancellable = true)
    private void weaver$hurt(ServerLevel level, DamageSource source, float amount,
                             CallbackInfoReturnable<Boolean> callback) {
        BlockAttachedEntity self = (BlockAttachedEntity) (Object) this;
        if (GameEvents.hasListeners(HangingBreakEvent.class)
                && GameEvents.canceled(GameEvents.post(new HangingBreakEvent(self, HangingBreakEvent.Cause.DAMAGE,
                source), level))) {
            callback.setReturnValue(false);
        }
    }
}
