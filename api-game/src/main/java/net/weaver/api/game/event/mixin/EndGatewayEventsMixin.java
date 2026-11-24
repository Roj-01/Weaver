package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.EndGatewayBlock;
import net.minecraft.world.level.portal.TeleportTransition;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.EndGatewayTeleportEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** End gateway teleports: {@link EndGatewayTeleportEvent}; a canceled one has no destination. */
@Mixin(EndGatewayBlock.class)
public abstract class EndGatewayEventsMixin {
    @Inject(method = "getPortalDestination(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/portal/TeleportTransition;",
            at = @At("RETURN"), cancellable = true)
    private void weaver$teleport(ServerLevel level, Entity entity, BlockPos pos,
                                 CallbackInfoReturnable<TeleportTransition> callback) {
        TeleportTransition destination = callback.getReturnValue();
        if (destination != null && GameEvents.hasListeners(EndGatewayTeleportEvent.class)
                && GameEvents.canceled(GameEvents.post(new EndGatewayTeleportEvent(level, pos.immutable(), entity,
                destination), level))) {
            callback.setReturnValue(null);
        }
    }
}
