package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.DefaultRedstoneWireEvaluator;
import net.weaver.api.game.event.block.RedstoneWirePowerEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Redstone dust power changes: {@link RedstoneWirePowerEvent}. The hook changes the strength vanilla
 * computes, before vanilla compares it with the current power, so a kept power stops the update (and
 * the neighbor updates) exactly as an unchanged power does.
 */
@Mixin(DefaultRedstoneWireEvaluator.class)
public abstract class RedstoneWireEventsMixin {
    @WrapOperation(method = "updatePowerStrength(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/redstone/Orientation;Z)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/redstone/DefaultRedstoneWireEvaluator;calculateTargetStrength(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)I"))
    private int weaver$power(DefaultRedstoneWireEvaluator self, Level level, BlockPos pos, Operation<Integer> original,
                             @Local(argsOnly = true) BlockState state) {
        int target = original.call(self, level, pos);
        if (level.isClientSide() || !GameEvents.hasListeners(RedstoneWirePowerEvent.class)
                || !state.hasProperty(RedstoneWireBlock.POWER)) {
            return target;
        }
        int oldPower = state.getValue(RedstoneWireBlock.POWER);
        if (oldPower == target) {
            return target;
        }
        RedstoneWirePowerEvent event = GameEvents.post(new RedstoneWirePowerEvent(level, pos.immutable(), oldPower, target),
                level);
        return GameEvents.canceled(event) ? oldPower : event.power();
    }
}
