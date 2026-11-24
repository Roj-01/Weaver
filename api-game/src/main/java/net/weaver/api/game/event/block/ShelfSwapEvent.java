package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a player swaps items with a shelf: one slot with the held item, or the whole
 * hotbar with the shelf row ({@code ShelfBlock#swapSingleItem}, {@code #swapHotbar}).
 * Cancelable: nothing moves.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ShelfSwapEvent extends Event {
    /** What is swapped. */
    public enum Kind {
        /** One shelf slot and the held item. */
        SINGLE,
        /** The hotbar and the connected shelves. */
        HOTBAR
    }

    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final Kind kind;
    private final int slot;
    private final ItemStack held;

    public ShelfSwapEvent(Level level, BlockPos pos, Player player, Kind kind, int slot, ItemStack held) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.kind = kind;
        this.slot = slot;
        this.held = held;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Player player() {
        return player;
    }

    public Kind kind() {
        return kind;
    }

    /** The shelf slot for {@code SINGLE}; -1 for {@code HOTBAR}. */
    public int slot() {
        return slot;
    }

    /** A copy of the held item. */
    public ItemStack held() {
        return held;
    }
}
