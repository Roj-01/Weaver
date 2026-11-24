package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.AbstractWindCharge;
import net.minecraft.world.entity.projectile.hurtingprojectile.windcharge.BreezeWindCharge;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.WindChargeBurstEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Wind charges bursting (on an entity, on a block, or on their own): {@link WindChargeBurstEvent}. */
@Mixin(AbstractWindCharge.class)
public abstract class WindChargeEventsMixin {
    @WrapOperation(method = {"onHitEntity(Lnet/minecraft/world/phys/EntityHitResult;)V",
            "onHitBlock(Lnet/minecraft/world/phys/BlockHitResult;)V", "tick()V"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/hurtingprojectile/windcharge/AbstractWindCharge;explode(Lnet/minecraft/world/phys/Vec3;)V"))
    private void weaver$burst(AbstractWindCharge charge, Vec3 position, Operation<Void> original) {
        if (charge.level().isClientSide() || !GameEvents.hasListeners(WindChargeBurstEvent.class)) {
            original.call(charge, position);
            return;
        }
        WindChargeBurstEvent event = GameEvents.post(new WindChargeBurstEvent(charge, charge.getOwner(), position,
                charge instanceof BreezeWindCharge ? WindChargeBurstEvent.Kind.BREEZE : WindChargeBurstEvent.Kind.THROWN),
                charge.level());
        if (GameEvents.canceled(event)) {
            return;
        }
        original.call(charge, event.position() == null ? position : event.position());
    }
}
