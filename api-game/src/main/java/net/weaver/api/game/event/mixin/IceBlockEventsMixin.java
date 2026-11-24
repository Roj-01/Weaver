package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFadeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ice melting (light, frosted ice): {@link BlockFadeEvent} {@code ICE_MELT}. */
@Mixin(IceBlock.class)
public abstract class IceBlockEventsMixin {
    @Inject(method = "melt(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$melt(BlockState state, Level level, BlockPos pos, CallbackInfo callback) {
        if (GameEvents.hasListeners(BlockFadeEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockFadeEvent(level, pos.immutable(), state,
                IceBlock.meltsInto(), BlockFadeEvent.Cause.ICE_MELT), level))) {
            callback.cancel();
        }
    }
}
