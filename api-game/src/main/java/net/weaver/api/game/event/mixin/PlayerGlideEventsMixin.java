package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.player.Player;
import net.weaver.api.game.event.player.ElytraGlideEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Starting to glide: {@link ElytraGlideEvent} before {@code startFallFlying}. */
@Mixin(Player.class)
public abstract class PlayerGlideEventsMixin {
    @Inject(method = "tryToStartFallFlying()Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startFallFlying()V"),
            cancellable = true)
    private void weaver$glide(CallbackInfoReturnable<Boolean> callback) {
        Player self = (Player) (Object) this;
        if (GameEvents.hasListeners(ElytraGlideEvent.class)
                && GameEvents.canceled(GameEvents.post(new ElytraGlideEvent(self), self.level()))) {
            callback.setReturnValue(false);
        }
    }
}
