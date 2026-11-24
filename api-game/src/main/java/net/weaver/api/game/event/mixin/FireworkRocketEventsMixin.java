package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.FireworkExplodeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Firework bursts: {@link FireworkExplodeEvent}; a canceled rocket is removed without its burst. */
@Mixin(FireworkRocketEntity.class)
public abstract class FireworkRocketEventsMixin {
    @Inject(method = "explode(Lnet/minecraft/server/level/ServerLevel;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$explode(ServerLevel level, CallbackInfo callback) {
        FireworkRocketEntity self = (FireworkRocketEntity) (Object) this;
        if (GameEvents.hasListeners(FireworkExplodeEvent.class)
                && GameEvents.canceled(GameEvents.post(new FireworkExplodeEvent(level, self), level))) {
            // explode() is also what removes the rocket; without it the rocket would retry every tick.
            self.discard();
            callback.cancel();
        }
    }
}
