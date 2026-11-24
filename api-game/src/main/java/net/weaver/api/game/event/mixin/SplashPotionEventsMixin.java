package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownSplashPotion;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.SplashPotionEffectEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Splash potions: {@link SplashPotionEffectEvent} per entity and effect. */
@Mixin(ThrownSplashPotion.class)
public abstract class SplashPotionEventsMixin {
    private static final String ON_HIT = "onHitAsPotion(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/HitResult;)V";

    @WrapOperation(method = ON_HIT, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/LivingEntity;addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean weaver$effect(LivingEntity target, MobEffectInstance effect, Entity source,
                                  Operation<Boolean> original) {
        if (GameEvents.hasListeners(SplashPotionEffectEvent.class)
                && GameEvents.canceled(GameEvents.post(new SplashPotionEffectEvent(
                (AbstractThrownPotion) (Object) this, target, effect.getEffect(), effect), target.level()))) {
            return false;
        }
        return original.call(target, effect, source);
    }

    @WrapOperation(method = ON_HIT, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/effect/MobEffect;applyInstantaneousEffect(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/LivingEntity;ID)V"))
    private void weaver$instant(MobEffect effect, ServerLevel level, Entity source, Entity owner, LivingEntity target,
                                int amplifier, double health, Operation<Void> original) {
        if (GameEvents.hasListeners(SplashPotionEffectEvent.class)) {
            Holder<MobEffect> holder = level.registryAccess()
                    .lookupOrThrow(net.minecraft.core.registries.Registries.MOB_EFFECT).wrapAsHolder(effect);
            if (GameEvents.canceled(GameEvents.post(new SplashPotionEffectEvent((AbstractThrownPotion) (Object) this,
                    target, holder, null), level))) {
                return;
            }
        }
        original.call(effect, level, source, owner, target, amplifier, health);
    }
}
