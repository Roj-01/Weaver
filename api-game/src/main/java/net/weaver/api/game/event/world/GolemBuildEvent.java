package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.weaver.api.event.Event;

/**
 * Fired when a built block pattern is about to become a mob: a snow golem, an iron golem or a
 * copper golem from a carved pumpkin ({@code CarvedPumpkinBlock#trySpawnGolem}), or a wither
 * from wither skeleton skulls ({@code WitherSkullBlock#checkSpawn}). Cancelable: the blocks
 * stay and nothing spawns.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class GolemBuildEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final EntityType<?> type;
    private final BlockPattern.BlockPatternMatch match;

    public GolemBuildEvent(Level level, BlockPos pos, EntityType<?> type, BlockPattern.BlockPatternMatch match) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.type = type;
        this.match = match;
    }

    public Level level() {
        return level;
    }

    /** The pumpkin or skull that completed the pattern. */
    public BlockPos pos() {
        return pos;
    }

    /** The mob that would spawn. */
    public EntityType<?> type() {
        return type;
    }

    /** The matched blocks. */
    public BlockPattern.BlockPatternMatch match() {
        return match;
    }
}
