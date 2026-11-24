package net.weaver.api.game.event.world;

import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to hang a painting, item frame or glow item frame
 * ({@code HangingEntityItem#useOn}, server side, after the entity fits there).
 * Cancelable: nothing is placed and the item is kept.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class HangingPlaceEvent extends Event {
    private final HangingEntity entity;
    private final Player player;
    private final ItemStack item;

    public HangingPlaceEvent(HangingEntity entity, Player player, ItemStack item) {
        super(true);
        this.entity = entity;
        this.player = player;
        this.item = item;
    }

    /** The entity that would be placed, not in the level yet. */
    public HangingEntity entity() {
        return entity;
    }

    /** The player, or {@code null}. */
    public Player player() {
        return player;
    }

    /** A copy of the item used. */
    public ItemStack item() {
        return item;
    }
}
