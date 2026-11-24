package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.VehicleDamageEvent;
import net.weaver.api.game.event.world.VehicleDestroyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Minecarts and boats: {@link VehicleDamageEvent} at {@code hurtServer} entry (a changed amount
 * re-runs the method with it), {@link VehicleDestroyEvent} before the vehicle breaks or a creative
 * player's hit removes it.
 */
@Mixin(VehicleEntity.class)
public abstract class VehicleEntityEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);
    private static final String HURT = "hurtServer(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;F)Z";

    @Inject(method = HURT, at = @At("HEAD"), cancellable = true)
    private void weaver$damage(ServerLevel level, DamageSource source, float amount,
                               CallbackInfoReturnable<Boolean> callback) {
        VehicleEntity self = (VehicleEntity) (Object) this;
        if (weaver$reinvoking.get() || self.isRemoved() || !GameEvents.hasListeners(VehicleDamageEvent.class)) {
            return;
        }
        VehicleDamageEvent event = GameEvents.post(new VehicleDamageEvent(self, source, amount), level);
        if (GameEvents.canceled(event)) {
            callback.setReturnValue(false);
            return;
        }
        if (event.amount() != amount) {
            weaver$reinvoking.set(true);
            try {
                callback.setReturnValue(self.hurtServer(level, source, event.amount()));
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }

    @WrapWithCondition(method = HURT, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/VehicleEntity;destroy(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V"))
    private boolean weaver$destroy(VehicleEntity self, ServerLevel level, DamageSource source) {
        return weaver$allowDestroy(self, level, source);
    }

    @WrapWithCondition(method = HURT, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/vehicle/VehicleEntity;discard()V"))
    private boolean weaver$remove(VehicleEntity self, @Local(argsOnly = true) ServerLevel level,
                                  @Local(argsOnly = true) DamageSource source) {
        return weaver$allowDestroy(self, level, source);
    }

    @Unique
    private static boolean weaver$allowDestroy(VehicleEntity vehicle, ServerLevel level, DamageSource source) {
        return !GameEvents.hasListeners(VehicleDestroyEvent.class)
                || !GameEvents.canceled(GameEvents.post(new VehicleDestroyEvent(vehicle, source), level));
    }
}
