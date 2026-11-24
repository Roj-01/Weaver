package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.weaver.api.event.Event;

/**
 * Fired when a trial spawner is about to add a mob it spawned ({@code TrialSpawner#spawnMob}).
 * Cancelable: the mob is not added and the spawner tries again later.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class TrialSpawnerSpawnEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Entity entity;
    private final boolean ominous;

    public TrialSpawnerSpawnEvent(ServerLevel level, BlockPos pos, Entity entity, boolean ominous) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.entity = entity;
        this.ominous = ominous;
    }

    public ServerLevel level() {
        return level;
    }

    /** The spawner. */
    public BlockPos pos() {
        return pos;
    }

    /** The new mob. */
    public Entity entity() {
        return entity;
    }

    /** Whether the spawner is ominous. */
    public boolean ominous() {
        return ominous;
    }
}
