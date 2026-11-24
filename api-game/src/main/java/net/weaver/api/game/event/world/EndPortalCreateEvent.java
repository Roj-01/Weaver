package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.weaver.api.event.Event;

/**
 * Fired when the last eye of ender completes an end portal frame and the portal is about to
 * open ({@code EnderEyeItem#useOn}). Cancelable: the eye is placed but no portal opens.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EndPortalCreateEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private final BlockPattern.BlockPatternMatch frame;

    public EndPortalCreateEvent(Level level, BlockPos pos, Player player, BlockPattern.BlockPatternMatch frame) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.frame = frame;
    }

    public Level level() {
        return level;
    }

    /** The frame block the eye went into. */
    public BlockPos pos() {
        return pos;
    }

    /** The player, or {@code null}. */
    public Player player() {
        return player;
    }

    /** The matched frame. */
    public BlockPattern.BlockPatternMatch frame() {
        return frame;
    }
}
