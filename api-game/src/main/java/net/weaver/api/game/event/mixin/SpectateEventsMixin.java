package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.weaver.api.game.event.player.PlayerSpectateEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Spectator camera changes: {@link PlayerSpectateEvent}. */
@Mixin(ServerPlayer.class)
public abstract class SpectateEventsMixin {
    @Inject(method = "setCamera(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$spectate(Entity entity, CallbackInfo callback) {
        ServerPlayer self = (ServerPlayer) (Object) this;
        Entity current = self.getCamera();
        Entity target = entity == null ? self : entity;
        if (target != current && GameEvents.hasListeners(PlayerSpectateEvent.class)
                && GameEvents.canceled(GameEvents.post(new PlayerSpectateEvent(self, current, target), self.level()))) {
            callback.cancel();
        }
    }
}
