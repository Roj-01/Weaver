package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a book is about to be put on a lectern ({@code LecternBlock#placeBook}) or taken
 * off it from the lectern screen ({@code LecternMenu#clickMenuButton}). Cancelable: the book
 * stays where it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class LecternBookEvent extends Event {
    /** Which way the book goes. */
    public enum Kind {
        /** Put on the lectern. */
        PLACE,
        /** Taken off the lectern. */
        TAKE
    }

    private final Level level;
    private final BlockPos pos;
    private final LivingEntity entity;
    private final ItemStack book;
    private final Kind kind;

    public LecternBookEvent(Level level, BlockPos pos, LivingEntity entity, ItemStack book, Kind kind) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.entity = entity;
        this.book = book;
        this.kind = kind;
    }

    public Level level() {
        return level;
    }

    /** The lectern. */
    public BlockPos pos() {
        return pos;
    }

    /** Who places or takes the book, or {@code null}. */
    public LivingEntity entity() {
        return entity;
    }

    /** The book (for a placement, the stack in hand). */
    public ItemStack book() {
        return book;
    }

    public Kind kind() {
        return kind;
    }
}
