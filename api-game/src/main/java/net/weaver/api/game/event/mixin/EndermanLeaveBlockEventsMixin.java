package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.monster.Enderman;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.living.EndermanBlockEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Endermen putting blocks down: {@link EndermanBlockEvent} {@code PLACE}; a refused block stays carried. */
@Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanLeaveBlockGoal")
public abstract class EndermanLeaveBlockEventsMixin {
    @Shadow
    @Final
    private Enderman enderman;
    @Unique
    private boolean weaver$refused;

    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$place(Level level, BlockPos pos, BlockState state, Operation<Boolean> original) {
        weaver$refused = false;
        if (GameEvents.hasListeners(EndermanBlockEvent.class)
                && GameEvents.canceled(GameEvents.post(new EndermanBlockEvent(enderman, pos.immutable(), state,
                EndermanBlockEvent.Kind.PLACE), level))) {
            weaver$refused = true;
            return false;
        }
        return original.call(level, pos, state);
    }

    @WrapWithCondition(method = "tick()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/Enderman;setCarriedBlock(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private boolean weaver$drop(Enderman self, BlockState state) {
        boolean refused = weaver$refused;
        weaver$refused = false;
        return !refused;
    }
}
