package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockIgniteEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Fire from lightning: {@link BlockIgniteEvent} {@code LIGHTNING}. */
@Mixin(LightningBolt.class)
public abstract class LightningFireEventsMixin {
    @WrapOperation(method = "spawnFire(I)V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$ignite(ServerLevel level, BlockPos pos, BlockState fire, Operation<Boolean> original) {
        if (GameEvents.hasListeners(BlockIgniteEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockIgniteEvent(level, pos.immutable(), fire,
                (LightningBolt) (Object) this, BlockIgniteEvent.Cause.LIGHTNING), level))) {
            return false;
        }
        return original.call(level, pos, fire);
    }
}
