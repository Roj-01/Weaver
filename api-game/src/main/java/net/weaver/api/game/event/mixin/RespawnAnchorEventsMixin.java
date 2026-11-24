package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.RespawnAnchorChargeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Charging a respawn anchor: {@link RespawnAnchorChargeEvent}. */
@Mixin(RespawnAnchorBlock.class)
public abstract class RespawnAnchorEventsMixin {
    @Inject(method = "charge(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$charge(Entity entity, Level level, BlockPos pos, BlockState state, CallbackInfo callback) {
        if (GameEvents.hasListeners(RespawnAnchorChargeEvent.class)
                && GameEvents.canceled(GameEvents.post(new RespawnAnchorChargeEvent(level, pos.immutable(), state, entity,
                state.getValue(RespawnAnchorBlock.CHARGE) + 1), level))) {
            callback.cancel();
        }
    }
}
