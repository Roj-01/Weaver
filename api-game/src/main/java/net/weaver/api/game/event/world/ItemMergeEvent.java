package net.weaver.api.game.event.world;

import net.minecraft.world.entity.item.ItemEntity;
import net.weaver.api.event.Event;

/**
 * Fired when two dropped item entities that can stack are about to merge
 * ({@code ItemEntity#tryToMerge}). Cancelable: both stay as they are.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ItemMergeEvent extends Event {
    private final ItemEntity entity;
    private final ItemEntity other;

    public ItemMergeEvent(ItemEntity entity, ItemEntity other) {
        super(true);
        this.entity = entity;
        this.other = other;
    }

    /** The entity looking for neighbors to merge with. */
    public ItemEntity entity() {
        return entity;
    }

    /** The neighbor it would merge with. */
    public ItemEntity other() {
        return other;
    }
}
