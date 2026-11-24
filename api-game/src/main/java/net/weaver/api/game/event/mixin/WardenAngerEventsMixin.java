package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.weaver.api.game.event.living.WardenAngerEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Warden anger: {@link WardenAngerEvent}; a changed amount re-runs the increase. */
@Mixin(Warden.class)
public abstract class WardenAngerEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);

    @Inject(method = "increaseAngerAt(Lnet/minecraft/world/entity/Entity;IZ)V", at = @At("HEAD"), cancellable = true)
    private void weaver$anger(Entity target, int amount, boolean playSound, CallbackInfo callback) {
        Warden self = (Warden) (Object) this;
        if (weaver$reinvoking.get() || self.level().isClientSide()
                || !GameEvents.hasListeners(WardenAngerEvent.class)) {
            return;
        }
        WardenAngerEvent event = GameEvents.post(new WardenAngerEvent(self, target, amount), self.level());
        if (GameEvents.canceled(event)) {
            callback.cancel();
        } else if (event.amount() != amount) {
            callback.cancel();
            weaver$reinvoking.set(true);
            try {
                self.increaseAngerAt(target, event.amount(), playSound);
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }
}
