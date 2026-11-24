package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SnifferEggBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockEggHatchEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sniffer eggs: {@link BlockEggHatchEvent} {@code SNIFFER}. A canceled step schedules the next try with
 * the same delay vanilla uses when the egg is placed (a third of 24000 ticks, 12000 on moss, plus up to 300).
 */
@Mixin(SnifferEggBlock.class)
public abstract class SnifferEggEventsMixin {
    @Inject(method = "tick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$hatch(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                              CallbackInfo callback) {
        if (!GameEvents.hasListeners(BlockEggHatchEvent.class)) {
            return;
        }
        int stage = state.getValue(SnifferEggBlock.HATCH);
        if (GameEvents.canceled(GameEvents.post(new BlockEggHatchEvent(level, pos.immutable(), state, stage,
                stage >= SnifferEggBlock.MAX_HATCH_LEVEL, BlockEggHatchEvent.Kind.SNIFFER), level))) {
            callback.cancel();
            int delay = (SnifferEggBlock.hatchBoost(level, pos) ? 12000 : 24000) / 3;
            level.scheduleTick(pos, (Block) (Object) this, delay + level.getRandom().nextInt(300));
        }
    }
}
