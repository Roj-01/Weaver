package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a spear is about to hit an entity: a jab, or a charge where the damage comes from
 * how fast the attacker moves ({@code PiercingWeapon#attack},
 * {@code KineticWeapon#damageEntities}, before {@code LivingEntity#stabAttack}). Damage,
 * knockback and dismounting are changeable. Cancelable: the entity is not hit.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SpearStabEvent extends Event {
    /** How the spear hits. */
    public enum Kind {
        /** A quick jab (attack). */
        JAB,
        /** A charge while using the spear; damage from speed. */
        CHARGE
    }

    private final LivingEntity attacker;
    private final Entity target;
    private final ItemStack weapon;
    private final Kind kind;
    private float damage;
    private boolean dealsDamage;
    private boolean knockback;
    private boolean dismount;

    public SpearStabEvent(LivingEntity attacker, Entity target, ItemStack weapon, Kind kind, float damage,
            boolean dealsDamage, boolean knockback, boolean dismount) {
        super(true);
        this.attacker = attacker;
        this.target = target;
        this.weapon = weapon;
        this.kind = kind;
        this.damage = damage;
        this.dealsDamage = dealsDamage;
        this.knockback = knockback;
        this.dismount = dismount;
    }

    public LivingEntity attacker() {
        return attacker;
    }

    public Entity target() {
        return target;
    }

    public ItemStack weapon() {
        return weapon;
    }

    public Kind kind() {
        return kind;
    }

    /** Base damage of the hit (for a charge, already scaled by speed). */
    public float damage() {
        return damage;
    }

    /** Changes it. */
    public void setDamage(float damage) {
        this.damage = damage;
    }

    /** Whether the hit hurts. */
    public boolean dealsDamage() {
        return dealsDamage;
    }

    /** Changes it. */
    public void setDealsDamage(boolean dealsDamage) {
        this.dealsDamage = dealsDamage;
    }

    /** Whether the hit knocks back. */
    public boolean knockback() {
        return knockback;
    }

    /** Changes it. */
    public void setKnockback(boolean knockback) {
        this.knockback = knockback;
    }

    /** Whether the hit knocks a rider off. */
    public boolean dismount() {
        return dismount;
    }

    /** Changes it. */
    public void setDismount(boolean dismount) {
        this.dismount = dismount;
    }
}
