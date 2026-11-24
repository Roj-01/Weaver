package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.animal.nautilus.AbstractNautilus;
import net.minecraft.world.entity.player.Player;
import net.weaver.api.game.event.living.RideableJumpEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ridden jumps and dashes on the server: {@link RideableJumpEvent}. */
@Mixin({AbstractHorse.class, Camel.class, AbstractNautilus.class})
public abstract class RideableJumpEventsMixin {
    @Inject(method = "handleStartJump(I)V", at = @At("HEAD"), cancellable = true)
    private void weaver$jump(int power, CallbackInfo callback) {
        Entity self = (Entity) (Object) this;
        if (self.level().isClientSide() || !GameEvents.hasListeners(RideableJumpEvent.class)) {
            return;
        }
        Player rider = self.getControllingPassenger() instanceof Player player ? player : null;
        if (GameEvents.canceled(GameEvents.post(new RideableJumpEvent(self, rider, power), self.level()))) {
            callback.cancel();
        }
    }
}
