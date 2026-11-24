package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a falling attacker hits with a mace and the smash attack adds damage for the fall
 * ({@code MaceItem#getAttackDamageBonus}, after Density). The bonus is changeable. Cancelable:
 * the hit gets no fall bonus.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class MaceSmashEvent extends Event {
    private final LivingEntity attacker;
    private final Entity target;
    private final double fallDistance;
    private float bonus;

    public MaceSmashEvent(LivingEntity attacker, Entity target, double fallDistance, float bonus) {
        super(true);
        this.attacker = attacker;
        this.target = target;
        this.fallDistance = fallDistance;
        this.bonus = bonus;
    }

    public LivingEntity attacker() {
        return attacker;
    }

    public Entity target() {
        return target;
    }

    /** How far the attacker fell. */
    public double fallDistance() {
        return fallDistance;
    }

    /** Damage added to the hit for the fall. */
    public float bonus() {
        return bonus;
    }

    /** Changes it. */
    public void setBonus(float bonus) {
        this.bonus = bonus;
    }
}
