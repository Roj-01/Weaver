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

/** Endermen picking up blocks: {@link EndermanBlockEvent} {@code TAKE}; a refused block is not carried either. */
@Mixin(targets = "net.minecraft.world.entity.monster.Enderman$EndermanTakeBlockGoal")
public abstract class EndermanTakeBlockEventsMixin {
    @Shadow
    @Final
    private Enderman enderman;
    @Unique
    private boolean weaver$refused;

    @WrapOperation(method = "tick()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z"))
    private boolean weaver$take(Level level, BlockPos pos, boolean moved, Operation<Boolean> original) {
        weaver$refused = false;
        BlockState state = level.getBlockState(pos);
        if (GameEvents.hasListeners(EndermanBlockEvent.class)
                && GameEvents.canceled(GameEvents.post(new EndermanBlockEvent(enderman, pos.immutable(), state,
                EndermanBlockEvent.Kind.TAKE), level))) {
            weaver$refused = true;
            return false;
        }
        return original.call(level, pos, moved);
    }

    @WrapWithCondition(method = "tick()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/monster/Enderman;setCarriedBlock(Lnet/minecraft/world/level/block/state/BlockState;)V"))
    private boolean weaver$carry(Enderman self, BlockState state) {
        boolean refused = weaver$refused;
        weaver$refused = false;
        return !refused;
    }
}
