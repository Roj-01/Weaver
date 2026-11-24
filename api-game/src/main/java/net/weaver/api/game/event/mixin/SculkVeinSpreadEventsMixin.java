package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.SculkVeinBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.SculkSpreadEvent;
import net.weaver.api.game.event.support.SculkEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Blocks turning into sculk under a vein: {@link SculkSpreadEvent} {@code SCULK}. */
@Mixin(SculkVeinBlock.class)
public abstract class SculkVeinSpreadEventsMixin {
    @WrapOperation(method = "attemptPlaceSculk(Lnet/minecraft/world/level/block/SculkSpreader;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/LevelAccessor;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$sculk(LevelAccessor level, BlockPos pos, BlockState state, Operation<Boolean> original,
                                 @Local(argsOnly = true) SculkSpreader spreader) {
        return SculkEvents.spread(level, pos, state, original, spreader, SculkSpreadEvent.Kind.SCULK);
    }
}
