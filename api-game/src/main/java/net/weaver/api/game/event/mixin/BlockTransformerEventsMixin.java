package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.BlockTransformer;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockTransformEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Tool block transforms (strip, scrape, wax off, path, till, data-driven): {@link BlockTransformEvent}.
 * A canceled transform yields no state, so vanilla moves on to the next transform of the tool.
 */
@Mixin(BlockTransformer.class)
public abstract class BlockTransformerEventsMixin {
    @ModifyExpressionValue(method = "transformBlock(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/levelgen/feature/stateproviders/BlockStateProvider;getOptionalState(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/util/RandomSource;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private BlockState weaver$transform(BlockState newState, @Local(argsOnly = true) UseOnContext context,
                                        @Local BlockTransformer.BlockTransformData transform) {
        if (newState == null || !GameEvents.hasListeners(BlockTransformEvent.class)) {
            return newState;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockTransformEvent event = GameEvents.post(new BlockTransformEvent(level, pos.immutable(), context.getPlayer(),
                context.getItemInHand(), transform, level.getBlockState(pos), newState), level);
        return GameEvents.canceled(event) ? null : event.newState();
    }
}
