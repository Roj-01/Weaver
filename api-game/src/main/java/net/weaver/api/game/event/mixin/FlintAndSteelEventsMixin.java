package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockIgniteEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Flint and steel: {@link BlockIgniteEvent} {@code FLINT_AND_STEEL}. Placing fire is checked where vanilla
 * asks whether fire fits, so a canceled placement uses nothing; lighting a campfire or candle is checked
 * at the block change.
 */
@Mixin(FlintAndSteelItem.class)
public abstract class FlintAndSteelEventsMixin {
    @WrapOperation(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
                    ordinal = 0))
    private boolean weaver$light(Level level, BlockPos pos, BlockState lit, int flags, Operation<Boolean> original,
                                 @Local(argsOnly = true) UseOnContext context) {
        if (GameEvents.hasListeners(BlockIgniteEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockIgniteEvent(level, pos.immutable(), lit,
                context.getPlayer(), BlockIgniteEvent.Cause.FLINT_AND_STEEL), level))) {
            return false;
        }
        return original.call(level, pos, lit, flags);
    }

    @WrapOperation(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/BaseFireBlock;canBePlacedAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z"))
    private boolean weaver$fire(Level level, BlockPos pos, Direction direction, Operation<Boolean> original,
                                @Local(argsOnly = true) UseOnContext context) {
        if (!original.call(level, pos, direction)) {
            return false;
        }
        return !GameEvents.hasListeners(BlockIgniteEvent.class)
                || !GameEvents.canceled(GameEvents.post(new BlockIgniteEvent(level, pos.immutable(),
                BaseFireBlock.getState(level, pos), context.getPlayer(), BlockIgniteEvent.Cause.FLINT_AND_STEEL), level));
    }
}
