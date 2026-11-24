package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.monster.Creeper;
import net.weaver.api.game.event.living.CreeperIgniteEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Lighting creepers: {@link CreeperIgniteEvent}. */
@Mixin(Creeper.class)
public abstract class CreeperIgniteEventsMixin {
    @Inject(method = "ignite()V", at = @At("HEAD"), cancellable = true)
    private void weaver$ignite(CallbackInfo callback) {
        Creeper self = (Creeper) (Object) this;
        if (GameEvents.hasListeners(CreeperIgniteEvent.class)
                && GameEvents.canceled(GameEvents.post(new CreeperIgniteEvent(self), self.level()))) {
            callback.cancel();
        }
    }
}
