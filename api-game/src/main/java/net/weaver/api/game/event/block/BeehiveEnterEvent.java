package net.weaver.api.game.event.block;

import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a bee is about to go into a beehive or bee nest
 * ({@code BeehiveBlockEntity#addOccupant}). Cancelable: the bee stays outside.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BeehiveEnterEvent extends Event {
    private final BeehiveBlockEntity hive;
    private final Bee bee;

    public BeehiveEnterEvent(BeehiveBlockEntity hive, Bee bee) {
        super(true);
        this.hive = hive;
        this.bee = bee;
    }

    public BeehiveBlockEntity hive() {
        return hive;
    }

    public Bee bee() {
        return bee;
    }
}
