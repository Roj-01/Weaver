package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.level.LevelAccessor;
import net.weaver.api.event.Event;

/**
 * Fired when a jukebox song stops, because it ended or the disc was taken out
 * ({@code JukeboxSongPlayer#stop}).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class JukeboxStopEvent extends Event {
    private final LevelAccessor level;
    private final BlockPos pos;
    private final Holder<JukeboxSong> song;

    public JukeboxStopEvent(LevelAccessor level, BlockPos pos, Holder<JukeboxSong> song) {
        super(false);
        this.level = level;
        this.pos = pos;
        this.song = song;
    }

    public LevelAccessor level() {
        return level;
    }

    /** The jukebox. */
    public BlockPos pos() {
        return pos;
    }

    public Holder<JukeboxSong> song() {
        return song;
    }
}
