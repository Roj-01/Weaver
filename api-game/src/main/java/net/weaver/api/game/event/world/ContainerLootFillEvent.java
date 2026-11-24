package net.weaver.api.game.event.world;

import net.minecraft.world.Container;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.event.Event;

/**
 * Fired when a loot table is about to fill a container: a chest, barrel, shulker
 * box, dispenser, decorated pot or chest minecart opened or broken for the first
 * time ({@code LootTable#fill}). Cancelable: the container stays empty (its loot
 * table is already used up).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ContainerLootFillEvent extends Event {
    private final Container container;
    private final LootTable lootTable;
    private final LootParams params;

    public ContainerLootFillEvent(Container container, LootTable lootTable, LootParams params) {
        super(true);
        this.container = container;
        this.lootTable = lootTable;
        this.params = params;
    }

    /** The container, often a block entity or a container entity. */
    public Container container() {
        return container;
    }

    public LootTable lootTable() {
        return lootTable;
    }

    /** The level, position and the player who opened it. */
    public LootParams params() {
        return params;
    }
}
