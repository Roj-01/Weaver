package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.FallingBlockLandEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Falling blocks landing: {@link FallingBlockLandEvent} before the block is placed. */
@Mixin(FallingBlockEntity.class)
public abstract class FallingBlockEntityEventsMixin {
    @WrapOperation(method = "tick()V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$land(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
        if (GameEvents.hasListeners(FallingBlockLandEvent.class)) {
            FallingBlockLandEvent event = new FallingBlockLandEvent(level, (FallingBlockEntity) (Object) this,
                    pos.immutable(), state);
            if (GameEvents.canceled(GameEvents.post(event, level))) {
                // Vanilla handles a failed placement: the entity breaks (and drops when allowed).
                return false;
            }
        }
        return original.call(level, pos, state);
    }
}
