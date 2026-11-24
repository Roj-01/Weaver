package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.component.KineticWeapon;
import net.minecraft.world.item.component.PiercingWeapon;
import net.weaver.api.game.event.living.SpearStabEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Spear jabs and charges hitting an entity: {@link SpearStabEvent}. */
@Mixin({KineticWeapon.class, PiercingWeapon.class})
public abstract class SpearEventsMixin {
    @WrapOperation(method = {"damageEntities(Lnet/minecraft/world/item/ItemStack;ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V",
            "attack(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V"},
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/LivingEntity;stabAttack(Lnet/minecraft/world/entity/EquipmentSlot;Lnet/minecraft/world/entity/Entity;FZZZ)Z"))
    private boolean weaver$stab(LivingEntity attacker, EquipmentSlot slot, Entity target, float damage, boolean hurts,
            boolean knockback, boolean dismount, Operation<Boolean> original) {
        if (!(attacker.level() instanceof ServerLevel level) || !GameEvents.hasListeners(SpearStabEvent.class)) {
            return original.call(attacker, slot, target, damage, hurts, knockback, dismount);
        }
        SpearStabEvent event = GameEvents.post(new SpearStabEvent(attacker, target, attacker.getItemBySlot(slot).copy(),
                weaver$kind(), damage, hurts, knockback, dismount), level);
        if (GameEvents.canceled(event)) {
            return false;
        }
        return original.call(attacker, slot, target, event.damage(), event.dealsDamage(), event.knockback(),
                event.dismount());
    }

    @Unique
    private SpearStabEvent.Kind weaver$kind() {
        return (Object) this instanceof PiercingWeapon ? SpearStabEvent.Kind.JAB : SpearStabEvent.Kind.CHARGE;
    }
}
