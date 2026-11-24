package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityReference;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileDeflection;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.ProjectileDeflectEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Projectiles deflected by breezes or hit away by players: {@link ProjectileDeflectEvent}. */
@Mixin(Projectile.class)
public abstract class ProjectileDeflectEventsMixin {
    @Inject(method = "deflect(Lnet/minecraft/world/entity/projectile/ProjectileDeflection;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/EntityReference;ZLnet/minecraft/world/phys/Vec3;)Z",
            at = @At("HEAD"), cancellable = true)
    private void weaver$deflect(ProjectileDeflection deflection, Entity deflector, EntityReference<Entity> owner,
            boolean byAttack, Vec3 direction, CallbackInfoReturnable<Boolean> callback) {
        Projectile projectile = (Projectile) (Object) this;
        if (projectile.level().isClientSide() || deflection == ProjectileDeflection.NONE
                || !GameEvents.hasListeners(ProjectileDeflectEvent.class)) {
            return;
        }
        if (GameEvents.canceled(GameEvents.post(new ProjectileDeflectEvent(projectile, deflector, byAttack),
                projectile.level()))) {
            callback.setReturnValue(false);
        }
    }
}
