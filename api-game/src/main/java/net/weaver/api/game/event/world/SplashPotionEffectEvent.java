package net.weaver.api.game.event.world;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.weaver.api.event.Event;

/**
 * Fired for each effect a splash potion is about to give each entity it hits
 * ({@code ThrownSplashPotion#onHitAsPotion}: the {@code addEffect} for lasting
 * effects, {@code applyInstantaneousEffect} for instant ones such as healing and
 * harming). Cancelable: that entity does not get that effect.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SplashPotionEffectEvent extends Event {
    private final AbstractThrownPotion potion;
    private final LivingEntity target;
    private final Holder<MobEffect> effect;
    private final MobEffectInstance instance;

    public SplashPotionEffectEvent(AbstractThrownPotion potion, LivingEntity target, Holder<MobEffect> effect, MobEffectInstance instance) {
        super(true);
        this.potion = potion;
        this.target = target;
        this.effect = effect;
        this.instance = instance;
    }

    public AbstractThrownPotion potion() {
        return potion;
    }

    public LivingEntity target() {
        return target;
    }

    public Holder<MobEffect> effect() {
        return effect;
    }

    /** The scaled effect for lasting effects; {@code null} for instant ones. */
    public MobEffectInstance instance() {
        return instance;
    }
}
