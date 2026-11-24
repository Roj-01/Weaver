package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.animal.sheep.Sheep;
import net.weaver.api.game.event.living.SheepRegrowWoolEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Wool regrowing after eating grass: {@link SheepRegrowWoolEvent}. */
@Mixin(Sheep.class)
public abstract class SheepEventsMixin {
    @Inject(method = "ate()V", at = @At("HEAD"), cancellable = true)
    private void weaver$ate(CallbackInfo callback) {
        Sheep self = (Sheep) (Object) this;
        if (GameEvents.hasListeners(SheepRegrowWoolEvent.class)
                && GameEvents.canceled(GameEvents.post(new SheepRegrowWoolEvent(self), self.level()))) {
            callback.cancel();
        }
    }
}
