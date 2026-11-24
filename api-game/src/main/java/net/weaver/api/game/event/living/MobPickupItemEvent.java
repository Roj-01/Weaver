package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a mob that picks up loot is about to pick up an item lying next
 * to it ({@code Mob#aiStep}, the call to {@code pickUpItem}, after the mob said
 * it wants the item). Covers zombies, skeletons, piglins, foxes, villagers,
 * allays and every other mob through that call. Cancelable: the item stays on
 * the ground.
 *
 * <p>Not a NeoForge event (NeoForge's pickup events are for players only).</p>
 */
public final class MobPickupItemEvent extends Event {
    private final Mob mob;
    private final ItemEntity item;

    public MobPickupItemEvent(Mob mob, ItemEntity item) {
        super(true);
        this.mob = mob;
        this.item = item;
    }

    public Mob mob() {
        return mob;
    }

    public ItemEntity item() {
        return item;
    }
}
