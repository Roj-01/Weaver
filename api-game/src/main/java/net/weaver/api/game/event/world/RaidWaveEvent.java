package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.raid.Raid;
import net.weaver.api.event.Event;

/**
 * Fired after a raid spawned a wave of raiders ({@code Raid#spawnGroup} exit).
 * Not cancelable: listen to entity joins to change the raiders.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RaidWaveEvent extends Event {
    private final ServerLevel level;
    private final Raid raid;
    private final BlockPos spawnPos;

    public RaidWaveEvent(ServerLevel level, Raid raid, BlockPos spawnPos) {
        super(false);
        this.level = level;
        this.raid = raid;
        this.spawnPos = spawnPos;
    }

    public ServerLevel level() {
        return level;
    }

    public Raid raid() {
        return raid;
    }

    /** Where the wave spawned. */
    public BlockPos spawnPos() {
        return spawnPos;
    }

    /** The wave number, starting at 1. */
    public int wave() {
        return raid.getGroupsSpawned();
    }
}
