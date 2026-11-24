package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Snow layers melting next to light: {@link BlockFadeEvent} {@code SNOW_MELT}. */
@Mixin(SnowLayerBlock.class)
public abstract class SnowLayerBlockEventsMixin {
    @Inject(method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/SnowLayerBlock;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"),
            cancellable = true)
    private void weaver$melt(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                             CallbackInfo callback) {
        if (GameEvents.hasListeners(BlockFadeEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockFadeEvent(level, pos.immutable(), state,
                Blocks.AIR.defaultBlockState(), BlockFadeEvent.Cause.SNOW_MELT), level))) {
            callback.cancel();
        }
    }
}
