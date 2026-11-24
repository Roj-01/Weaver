package net.weaver.api.game.event.block;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to write a sign side
 * ({@code SignBlockEntity#updateSignText}, after the edit permission check).
 * Cancelable: the sign keeps its old text. The lines are editable: what a
 * listener leaves in {@link #lines()} is written instead.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SignChangeEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final boolean front;
    private final List<String> original;
    private final List<String> lines;

    public SignChangeEvent(Level level, BlockPos pos, Player player, boolean front, List<String> lines) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.front = front;
        this.original = List.copyOf(lines);
        this.lines = new ArrayList<>(lines);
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

    /** {@code true} for the front side, {@code false} for the back. */
    public boolean front() {
        return front;
    }

    /** The lines as the player sent them. */
    public List<String> originalLines() {
        return original;
    }

    /**
     * The lines to write, editable. Missing lines are written empty; lines
     * past the sign's line count are ignored; {@code null} lines become empty.
     */
    public List<String> lines() {
        return lines;
    }

    /** Whether a listener changed the lines. */
    public boolean linesChanged() {
        return !original.equals(lines);
    }
}
