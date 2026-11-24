package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.LavaFluid;
import net.weaver.api.game.event.block.BlockIgniteEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Lava setting things alight on a random tick: {@link BlockIgniteEvent} {@code LAVA}. */
@Mixin(LavaFluid.class)
public abstract class LavaIgniteEventsMixin {
    @WrapOperation(method = "randomTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$ignite(ServerLevel level, BlockPos pos, BlockState fire, Operation<Boolean> original) {
        if (GameEvents.hasListeners(BlockIgniteEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockIgniteEvent(level, pos.immutable(), fire, null,
                BlockIgniteEvent.Cause.LAVA), level))) {
            return false;
        }
        return original.call(level, pos, fire);
    }
}
