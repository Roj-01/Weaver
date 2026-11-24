package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BellBlock;
import net.weaver.api.game.event.block.BellRingEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Bells: {@link BellRingEvent} before the bell block entity rings. */
@Mixin(BellBlock.class)
public abstract class BellBlockEventsMixin {
    @Inject(method = "attemptToRing(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/BellBlockEntity;onHit(Lnet/minecraft/core/Direction;)V"),
            cancellable = true)
    private void weaver$ring(Entity ringer, Level level, BlockPos pos, Direction direction,
                             CallbackInfoReturnable<Boolean> callback) {
        if (GameEvents.hasListeners(BellRingEvent.class)
                && GameEvents.canceled(GameEvents.post(new BellRingEvent(level, pos.immutable(), direction, ringer),
                level))) {
            callback.setReturnValue(false);
        }
    }
}
