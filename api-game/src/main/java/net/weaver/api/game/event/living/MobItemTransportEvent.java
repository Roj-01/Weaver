package net.weaver.api.game.event.living;

import net.minecraft.world.Container;
import net.minecraft.world.entity.PathfinderMob;
import net.weaver.api.event.Event;

/**
 * Fired when a mob sorting items between containers is about to take items out of one or put
 * the item it carries into one ({@code TransportItemsBetweenContainers#pickUpItems},
 * {@code #putDownItem}): copper golems moving items from copper chests into chests. Cancelable:
 * nothing moves and the mob stops targeting that container.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class MobItemTransportEvent extends Event {
    /** Which way the items move. */
    public enum Kind {
        /** Out of the container. */
        PICK_UP,
        /** Into the container. */
        PUT_DOWN
    }

    private final PathfinderMob mob;
    private final Container container;
    private final Kind kind;

    public MobItemTransportEvent(PathfinderMob mob, Container container, Kind kind) {
        super(true);
        this.mob = mob;
        this.container = container;
        this.kind = kind;
    }

    public PathfinderMob mob() {
        return mob;
    }

    public Container container() {
        return container;
    }

    public Kind kind() {
        return kind;
    }
}
