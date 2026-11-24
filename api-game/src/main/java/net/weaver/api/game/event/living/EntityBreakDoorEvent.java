package net.weaver.api.game.event.living;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a mob (zombies on hard difficulty, vindicators in raids) is about to
 * break down a door it has been hitting ({@code BreakDoorGoal#tick}). Cancelable:
 * the door stays (the breaking sound has already played).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class EntityBreakDoorEvent extends Event {
    private final Mob mob;
    private final BlockPos pos;
    private final BlockState door;

    public EntityBreakDoorEvent(Mob mob, BlockPos pos, BlockState door) {
        super(true);
        this.mob = mob;
        this.pos = pos;
        this.door = door;
    }

    public Mob mob() {
        return mob;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState door() {
        return door;
    }
}
