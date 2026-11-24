package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.weaver.api.game.event.living.CopperGolemStatueEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copper golems freezing into statues: {@link CopperGolemStatueEvent} ({@code TO_STATUE}). */
@Mixin(CopperGolem.class)
public abstract class CopperGolemStatueEventsMixin {
    @Inject(method = "turnToStatue(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$toStatue(ServerLevel level, CallbackInfo callback) {
        if (!GameEvents.hasListeners(CopperGolemStatueEvent.class)) {
            return;
        }
        CopperGolem golem = (CopperGolem) (Object) this;
        CopperGolemStatueEvent event = GameEvents.post(new CopperGolemStatueEvent(level, golem.blockPosition(),
                CopperGolemStatueEvent.Kind.TO_STATUE, golem, null), level);
        if (GameEvents.canceled(event)) {
            callback.cancel();
        }
    }
}
