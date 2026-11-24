package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.panda.Panda;
import net.weaver.api.game.event.living.PandaSneezeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Pandas sneezing: {@link PandaSneezeEvent}. */
@Mixin(Panda.class)
public abstract class PandaSneezeEventsMixin {
    @Inject(method = "afterSneeze()V", at = @At("HEAD"), cancellable = true)
    private void weaver$sneeze(CallbackInfo callback) {
        Panda panda = (Panda) (Object) this;
        if (panda.level() instanceof ServerLevel level && GameEvents.hasListeners(PandaSneezeEvent.class)
                && GameEvents.canceled(GameEvents.post(new PandaSneezeEvent(panda, level), level))) {
            callback.cancel();
        }
    }
}
