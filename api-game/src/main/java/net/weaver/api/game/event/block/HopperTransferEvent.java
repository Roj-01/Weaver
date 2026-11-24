package net.weaver.api.game.event.block;

import net.minecraft.world.Container;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a hopper (or hopper minecart) is about to move an item
 * ({@code HopperBlockEntity}): pushing one item into the container it faces
 * ({@link Kind#PUSH}), pulling one item out of the container above it
 * ({@link Kind#PULL}), or picking up an item entity lying on top of it
 * ({@link Kind#PICKUP}). Cancelable: nothing moves this time. Fired only while
 * a listener is registered.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class HopperTransferEvent extends Event {
    /** The kind of move. */
    public enum Kind {
        PUSH,
        PULL,
        PICKUP
    }

    private final Level level;
    private final Kind kind;
    private final Container source;
    private final Container destination;
    private final ItemStack item;
    private final ItemEntity itemEntity;

    public HopperTransferEvent(Level level, Kind kind, Container source, Container destination,
                               ItemStack item, ItemEntity itemEntity) {
        super(true);
        this.level = level;
        this.kind = kind;
        this.source = source;
        this.destination = destination;
        this.item = item;
        this.itemEntity = itemEntity;
    }

    public Level level() {
        return level;
    }

    public Kind kind() {
        return kind;
    }

    /** Where the item comes from; {@code null} for {@link Kind#PICKUP}. */
    public Container source() {
        return source;
    }

    /** Where the item goes. */
    public Container destination() {
        return destination;
    }

    /** A copy of what would move (one item for push and pull, the whole stack for pickup). */
    public ItemStack item() {
        return item;
    }

    /** The picked up entity for {@link Kind#PICKUP}, otherwise {@code null}. */
    public ItemEntity itemEntity() {
        return itemEntity;
    }
}
