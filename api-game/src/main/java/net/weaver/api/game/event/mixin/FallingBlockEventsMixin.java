package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFallEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Falling blocks: {@link BlockFallEvent} before the falling entity replaces the block. */
@Mixin(FallingBlock.class)
public abstract class FallingBlockEventsMixin {
    @Inject(method = "tick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/item/FallingBlockEntity;fall(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/entity/item/FallingBlockEntity;"),
            cancellable = true)
    private void weaver$fall(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                             CallbackInfo callback) {
        if (GameEvents.hasListeners(BlockFallEvent.class)
                && GameEvents.canceled(GameEvents.post(new BlockFallEvent(level, pos.immutable(), state), level))) {
            callback.cancel();
        }
    }
}
