package net.weaver.api.game.event.world;

import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to put an item into an item frame
 * ({@link Kind#PLACE}) or turn the item in it ({@link Kind#ROTATE})
 * ({@code ItemFrame#interact}, server side). Cancelable: the frame stays as it
 * is and the player keeps the item.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ItemFrameChangeEvent extends Event {
    /** What the player does. */
    public enum Kind {
        PLACE,
        ROTATE
    }

    private final ItemFrame frame;
    private final Player player;
    private final Kind kind;
    private final ItemStack item;

    public ItemFrameChangeEvent(ItemFrame frame, Player player, Kind kind, ItemStack item) {
        super(true);
        this.frame = frame;
        this.player = player;
        this.kind = kind;
        this.item = item;
    }

    public ItemFrame frame() {
        return frame;
    }

    public Player player() {
        return player;
    }

    public Kind kind() {
        return kind;
    }

    /** A copy of the item placed, or of the item in the frame for {@link Kind#ROTATE}. */
    public ItemStack item() {
        return item;
    }
}
