package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;

/**
 * Fired when a sculk sensor or a calibrated sculk sensor is about to activate from a vibration
 * ({@code SculkSensorBlock#activate}). The output power is changeable. Cancelable: the sensor
 * stays inactive.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class SculkSensorActivateEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final BlockState state;
    private final Entity source;
    private int power;
    private final int frequency;

    public SculkSensorActivateEvent(Level level, BlockPos pos, BlockState state, Entity source, int power,
            int frequency) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.source = source;
        this.power = power;
        this.frequency = frequency;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState state() {
        return state;
    }

    /** What made the vibration, or {@code null}. */
    public Entity source() {
        return source;
    }

    /** The redstone power it will output. */
    public int power() {
        return power;
    }

    /** Changes it; clamped to 1..15. */
    public void setPower(int power) {
        this.power = Math.max(1, Math.min(15, power));
    }

    /** The vibration frequency (1 to 15). */
    public int frequency() {
        return frequency;
    }
}
