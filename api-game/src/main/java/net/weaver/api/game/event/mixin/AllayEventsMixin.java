package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.animal.allay.Allay;
import net.weaver.api.game.event.living.AllayDuplicateEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Allay duplication: {@link AllayDuplicateEvent}. */
@Mixin(Allay.class)
public abstract class AllayEventsMixin {
    @Inject(method = "duplicateAllay()V", at = @At("HEAD"), cancellable = true)
    private void weaver$duplicate(CallbackInfo callback) {
        Allay self = (Allay) (Object) this;
        if (GameEvents.hasListeners(AllayDuplicateEvent.class)
                && GameEvents.canceled(GameEvents.post(new AllayDuplicateEvent(self), self.level()))) {
            callback.cancel();
        }
    }
}
