package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ApplyEntityImpulse;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.game.event.living.EnchantmentImpulseEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Enchantments pushing an entity (Lunge, {@code apply_impulse} effects): {@link EnchantmentImpulseEvent}. */
@Mixin(ApplyEntityImpulse.class)
public abstract class EnchantmentImpulseEventsMixin {
    @WrapOperation(method = "apply(Lnet/minecraft/server/level/ServerLevel;ILnet/minecraft/world/item/enchantment/EnchantedItemInUse;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;addDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V"))
    private void weaver$impulse(Entity entity, Vec3 impulse, Operation<Void> original, ServerLevel level,
            int enchantmentLevel, EnchantedItemInUse item, Entity target, Vec3 origin) {
        if (!GameEvents.hasListeners(EnchantmentImpulseEvent.class)) {
            original.call(entity, impulse);
            return;
        }
        EnchantmentImpulseEvent event = GameEvents.post(new EnchantmentImpulseEvent(entity, item.itemStack().copy(),
                enchantmentLevel, impulse), level);
        if (GameEvents.canceled(event)) {
            return;
        }
        original.call(entity, event.impulse() == null ? impulse : event.impulse());
    }
}
