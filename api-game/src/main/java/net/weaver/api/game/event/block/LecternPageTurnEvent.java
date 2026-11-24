package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when the page a lectern shows is about to change ({@code LecternBlockEntity#setPage}),
 * from the lectern screen. The new page is changeable; the lectern clamps it to the book.
 * Cancelable: the page stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class LecternPageTurnEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final int oldPage;
    private int page;

    public LecternPageTurnEvent(Level level, BlockPos pos, int oldPage, int page) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.oldPage = oldPage;
        this.page = page;
    }

    public Level level() {
        return level;
    }

    /** The lectern. */
    public BlockPos pos() {
        return pos;
    }

    public int oldPage() {
        return oldPage;
    }

    /** The new page. */
    public int page() {
        return page;
    }

    /** Changes it; clamped to 0..2147483647. */
    public void setPage(int page) {
        this.page = Math.max(0, Math.min(2147483647, page));
    }
}
