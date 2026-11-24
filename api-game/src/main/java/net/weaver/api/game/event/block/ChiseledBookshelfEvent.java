package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to put a book into a chiseled bookshelf slot or take one out
 * ({@code ChiseledBookShelfBlock#addBook}, {@code #removeBook}). Cancelable: the slot stays as
 * it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ChiseledBookshelfEvent extends Event {
    /** Which way the book goes. */
    public enum Kind {
        /** Into the shelf. */
        ADD,
        /** Out of the shelf. */
        REMOVE
    }

    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final int slot;
    private final ItemStack book;
    private final Kind kind;

    public ChiseledBookshelfEvent(Level level, BlockPos pos, Player player, int slot, ItemStack book, Kind kind) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.slot = slot;
        this.book = book;
        this.kind = kind;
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

    /** The shelf slot (0 to 5). */
    public int slot() {
        return slot;
    }

    /** The book going in or coming out. */
    public ItemStack book() {
        return book;
    }

    public Kind kind() {
        return kind;
    }
}
