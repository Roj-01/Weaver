package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.event.Event;

/**
 * Fired when an enchantment is about to push an entity, as Lunge does on a spear and any
 * data-driven {@code apply_impulse} effect does ({@code ApplyEntityImpulse#apply}). The push is
 * changeable. Cancelable: no push.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EnchantmentImpulseEvent extends Event {
    private final Entity entity;
    private final ItemStack item;
    private final int enchantmentLevel;
    private Vec3 impulse;

    public EnchantmentImpulseEvent(Entity entity, ItemStack item, int enchantmentLevel, Vec3 impulse) {
        super(true);
        this.entity = entity;
        this.item = item;
        this.enchantmentLevel = enchantmentLevel;
        this.impulse = impulse;
    }

    /** The entity pushed (usually the one holding the item). */
    public Entity entity() {
        return entity;
    }

    /** The enchanted item. */
    public ItemStack item() {
        return item;
    }

    public int enchantmentLevel() {
        return enchantmentLevel;
    }

    /** The push added to the movement. */
    public Vec3 impulse() {
        return impulse;
    }

    /** Changes it; {@code null} is ignored. */
    public void setImpulse(Vec3 impulse) {
        if (impulse != null) {
            this.impulse = impulse;
        }
    }
}
