package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SculkBlock;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.SculkSpreadEvent;
import net.weaver.api.game.event.support.SculkEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Sensors and shriekers growing on sculk: {@link SculkSpreadEvent} {@code GROWTH}. */
@Mixin(SculkBlock.class)
public abstract class SculkGrowthEventsMixin {
    @WrapOperation(method = "attemptUseCharge(Lnet/minecraft/world/level/block/SculkSpreader$ChargeCursor;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;Lnet/minecraft/world/level/block/SculkSpreader;Z)I",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/LevelAccessor;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$growth(LevelAccessor level, BlockPos pos, BlockState state, Operation<Boolean> original,
                                  @Local(argsOnly = true) SculkSpreader spreader) {
        return SculkEvents.spread(level, pos, state, original, spreader, SculkSpreadEvent.Kind.GROWTH);
    }
}
