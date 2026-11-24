package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.AnvilDamageEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Anvils damaged by landing: {@link AnvilDamageEvent} {@code FALL}; a canceled one lands as it was. */
@Mixin(FallingBlockEntity.class)
public abstract class FallingAnvilEventsMixin {
    @WrapOperation(method = "causeFallDamage(DFLnet/minecraft/world/damagesource/DamageSource;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/AnvilBlock;damage(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState weaver$damage(BlockState state, Operation<BlockState> original) {
        BlockState damaged = original.call(state);
        FallingBlockEntity self = (FallingBlockEntity) (Object) this;
        if (self.level().isClientSide() || !GameEvents.hasListeners(AnvilDamageEvent.class)) {
            return damaged;
        }
        AnvilDamageEvent event = GameEvents.post(new AnvilDamageEvent(self.level(), self.blockPosition(), state, damaged,
                self, AnvilDamageEvent.Cause.FALL), self.level());
        return GameEvents.canceled(event) ? state : event.newState();
    }
}
