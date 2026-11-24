package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RedstoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.ExperimentalRedstoneWireEvaluator;
import net.weaver.api.game.event.block.RedstoneWirePowerEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Experimental redstone: {@link RedstoneWirePowerEvent} for each wire the update changes. The hook changes
 * the power vanilla compares with the wire's current power, so a kept power drops that wire from the update
 * (and from its neighbor updates) exactly as an unchanged power does.
 */
@Mixin(ExperimentalRedstoneWireEvaluator.class)
public abstract class ExperimentalRedstoneEventsMixin {
    @ModifyExpressionValue(method = "updatePowerStrength(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/redstone/Orientation;Z)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/redstone/ExperimentalRedstoneWireEvaluator;unpackPower(I)I"))
    private int weaver$power(int power, @Local(argsOnly = true) Level level, @Local(ordinal = 1) BlockPos pos) {
        if (level.isClientSide() || !GameEvents.hasListeners(RedstoneWirePowerEvent.class)) {
            return power;
        }
        BlockState state = level.getBlockState(pos);
        if (!state.hasProperty(RedstoneWireBlock.POWER)) {
            return power;
        }
        int oldPower = state.getValue(RedstoneWireBlock.POWER);
        if (oldPower == power) {
            return power;
        }
        RedstoneWirePowerEvent event = GameEvents.post(new RedstoneWirePowerEvent(level, pos.immutable(), oldPower, power),
                level);
        return GameEvents.canceled(event) ? oldPower : event.power();
    }
}
