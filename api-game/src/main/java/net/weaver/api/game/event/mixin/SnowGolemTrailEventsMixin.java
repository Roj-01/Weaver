package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFormEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Snow golems leaving snow: {@link BlockFormEvent} {@code SNOW_GOLEM}. */
@Mixin(SnowGolem.class)
public abstract class SnowGolemTrailEventsMixin {
    @WrapOperation(method = "aiStep()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$trail(Level level, BlockPos pos, BlockState snow, Operation<Boolean> original) {
        if (!GameEvents.hasListeners(BlockFormEvent.class)) {
            return original.call(level, pos, snow);
        }
        BlockFormEvent event = GameEvents.post(new BlockFormEvent(level, pos.immutable(), level.getBlockState(pos), snow,
                (SnowGolem) (Object) this, BlockFormEvent.Cause.SNOW_GOLEM), level);
        return !GameEvents.canceled(event) && original.call(level, pos, event.newState());
    }
}
