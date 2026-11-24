package net.weaver.api.game.event.living;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to put equipment straight onto a mob: a saddle, horse or wolf
 * armor, a llama carpet, a happy ghast harness ({@code Equippable#equipOnTarget}). Cancelable:
 * the player keeps the item.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class MobEquipEvent extends Event {
    private final Player player;
    private final LivingEntity mob;
    private final EquipmentSlot slot;
    private final ItemStack item;

    public MobEquipEvent(Player player, LivingEntity mob, EquipmentSlot slot, ItemStack item) {
        super(true);
        this.player = player;
        this.mob = mob;
        this.slot = slot;
        this.item = item;
    }

    public Player player() {
        return player;
    }

    public LivingEntity mob() {
        return mob;
    }

    public EquipmentSlot slot() {
        return slot;
    }

    /** A copy of the item put on. */
    public ItemStack item() {
        return item;
    }
}
