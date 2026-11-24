package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownExperienceBottle;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.ExperienceBottleEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Bottles o' Enchanting: {@link ExperienceBottleEvent} before the orbs are awarded. */
@Mixin(ThrownExperienceBottle.class)
public abstract class ExperienceBottleEventsMixin {
    @WrapOperation(method = "onHit(Lnet/minecraft/world/phys/HitResult;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/ExperienceOrb;awardWithDirection(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;I)V"))
    private void weaver$award(ServerLevel level, Vec3 pos, Vec3 direction, int amount, Operation<Void> original) {
        if (!GameEvents.hasListeners(ExperienceBottleEvent.class)) {
            original.call(level, pos, direction, amount);
            return;
        }
        ExperienceBottleEvent event = GameEvents.post(
                new ExperienceBottleEvent((ThrownExperienceBottle) (Object) this, amount), level);
        if (!GameEvents.canceled(event) && event.experience() > 0) {
            original.call(level, pos, direction, event.experience());
        }
    }
}
