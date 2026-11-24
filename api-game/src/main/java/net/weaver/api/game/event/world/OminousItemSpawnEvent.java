package net.weaver.api.game.event.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when an ominous item spawner (from an ominous trial spawner) is about to drop its item
 * or fire it as a projectile ({@code OminousItemSpawner#spawnItem}). The item is changeable.
 * Cancelable: nothing comes out (the spawner still disappears).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class OminousItemSpawnEvent extends Event {
    private final Entity spawner;
    private final ServerLevel level;
    private ItemStack item;
    private final boolean projectile;

    public OminousItemSpawnEvent(Entity spawner, ServerLevel level, ItemStack item, boolean projectile) {
        super(true);
        this.spawner = spawner;
        this.level = level;
        this.item = item;
        this.projectile = projectile;
    }

    /** The ominous item spawner entity. */
    public Entity spawner() {
        return spawner;
    }

    public ServerLevel level() {
        return level;
    }

    /** What comes out. */
    public ItemStack item() {
        return item;
    }

    /** Changes it; {@code null} is ignored. */
    public void setItem(ItemStack item) {
        if (item != null) {
            this.item = item;
        }
    }

    /** Whether the item flies as a projectile (arrows, potions, wind charges) instead of dropping. */
    public boolean projectile() {
        return projectile;
    }
}
