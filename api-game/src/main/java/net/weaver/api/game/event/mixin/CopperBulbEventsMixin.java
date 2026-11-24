package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.CopperBulbBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.CopperBulbToggleEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copper bulbs switching on or off from a redstone pulse: {@link CopperBulbToggleEvent}. */
@Mixin(CopperBulbBlock.class)
public abstract class CopperBulbEventsMixin {
    @Inject(method = "checkAndFlip(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$flip(BlockState state, ServerLevel level, BlockPos pos, CallbackInfo callback) {
        if (!GameEvents.hasListeners(CopperBulbToggleEvent.class) || state.getValue(CopperBulbBlock.POWERED)
                || !level.hasNeighborSignal(pos)) {
            return;
        }
        boolean lit = !state.getValue(CopperBulbBlock.LIT);
        if (GameEvents.canceled(GameEvents.post(new CopperBulbToggleEvent(level, pos, state, lit), level))) {
            // the bulb still records the signal, so the same pulse does not flip it later
            level.setBlock(pos, state.setValue(CopperBulbBlock.POWERED, true), 3);
            callback.cancel();
        }
    }
}
