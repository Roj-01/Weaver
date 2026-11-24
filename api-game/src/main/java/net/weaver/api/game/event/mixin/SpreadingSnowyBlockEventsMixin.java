package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SpreadingSnowyBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.block.BlockSpreadEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Grass and mycelium: the first {@code setBlockAndUpdate} in {@code randomTick} turns a covered
 * block back to dirt ({@link BlockFadeEvent} {@code GRASS_DECAY}), the second spreads onto nearby
 * dirt ({@link BlockSpreadEvent}).
 */
@Mixin(SpreadingSnowyBlock.class)
public abstract class SpreadingSnowyBlockEventsMixin {
    private static final String RANDOM_TICK = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V";
    private static final String SET_BLOCK = "Lnet/minecraft/server/level/ServerLevel;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z";

    @WrapOperation(method = RANDOM_TICK, at = @At(value = "INVOKE", target = SET_BLOCK, ordinal = 0))
    private boolean weaver$decay(ServerLevel level, BlockPos pos, BlockState dirt, Operation<Boolean> original,
                                 @Local(argsOnly = true) BlockState state) {
        if (GameEvents.hasListeners(BlockFadeEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockFadeEvent(level, pos.immutable(), state, dirt,
                BlockFadeEvent.Cause.GRASS_DECAY), level))) {
            return false;
        }
        return original.call(level, pos, dirt);
    }

    @WrapOperation(method = RANDOM_TICK, at = @At(value = "INVOKE", target = SET_BLOCK, ordinal = 1))
    private boolean weaver$spread(ServerLevel level, BlockPos target, BlockState newState, Operation<Boolean> original,
                                  @Local(argsOnly = true) BlockPos source) {
        if (GameEvents.hasListeners(BlockSpreadEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockSpreadEvent(level, source.immutable(),
                target.immutable(), newState), level))) {
            return false;
        }
        return original.call(level, target, newState);
    }
}
