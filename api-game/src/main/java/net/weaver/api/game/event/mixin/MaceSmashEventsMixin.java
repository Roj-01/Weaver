package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.MaceItem;
import net.weaver.api.game.event.living.MaceSmashEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** The mace smash attack's fall bonus: {@link MaceSmashEvent}. */
@Mixin(MaceItem.class)
public abstract class MaceSmashEventsMixin {
    @ModifyReturnValue(method = "getAttackDamageBonus(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;)F",
            at = @At("RETURN"))
    private float weaver$smash(float bonus, Entity target, float baseDamage, DamageSource source) {
        if (bonus <= 0.0F || !(source.getDirectEntity() instanceof LivingEntity attacker)
                || attacker.level().isClientSide() || !GameEvents.hasListeners(MaceSmashEvent.class)) {
            return bonus;
        }
        MaceSmashEvent event = GameEvents.post(new MaceSmashEvent(attacker, target, attacker.fallDistance, bonus),
                attacker.level());
        if (GameEvents.canceled(event)) {
            return 0.0F;
        }
        return Math.max(0.0F, event.bonus());
    }
}
