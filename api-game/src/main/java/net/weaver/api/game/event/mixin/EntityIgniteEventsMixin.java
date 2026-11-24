package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.EntityIgniteEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Setting entities on fire: {@link EntityIgniteEvent} around {@code igniteForTicks} in {@code igniteForSeconds}. */
@Mixin(Entity.class)
public abstract class EntityIgniteEventsMixin {
    @WrapOperation(method = "igniteForSeconds(F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;igniteForTicks(I)V"))
    private void weaver$ignite(Entity self, int ticks, Operation<Void> original,
                               @Local(argsOnly = true) float seconds) {
        if (self.level().isClientSide() || !GameEvents.hasListeners(EntityIgniteEvent.class)) {
            original.call(self, ticks);
            return;
        }
        EntityIgniteEvent event = GameEvents.post(new EntityIgniteEvent(self, seconds), self.level());
        if (GameEvents.canceled(event)) {
            return;
        }
        original.call(self, event.seconds() == seconds ? ticks : Mth.floor(event.seconds() * 20.0F));
    }
}
