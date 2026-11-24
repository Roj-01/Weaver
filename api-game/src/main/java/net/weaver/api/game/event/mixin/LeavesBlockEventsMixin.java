package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.LeavesDecayEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Leaves decay: {@link LeavesDecayEvent} before the drops and removal. */
@Mixin(LeavesBlock.class)
public abstract class LeavesBlockEventsMixin {
    @Inject(method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/LeavesBlock;dropResources(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V"),
            cancellable = true)
    private void weaver$decay(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                              CallbackInfo callback) {
        if (GameEvents.hasListeners(LeavesDecayEvent.class)
                && GameEvents.canceled(GameEvents.post(new LeavesDecayEvent(level, pos.immutable(), state), level))) {
            callback.cancel();
        }
    }
}
