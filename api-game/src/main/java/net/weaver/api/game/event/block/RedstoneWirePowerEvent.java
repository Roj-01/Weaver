package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when redstone dust is about to change its power level, with the default redstone
 * ({@code DefaultRedstoneWireEvaluator#updatePowerStrength}) and the experimental one of the
 * redstone experiments feature ({@code ExperimentalRedstoneWireEvaluator#updatePowerStrength},
 * once per wire of the update). The new power is changeable; a power kept as it is stops that
 * wire's update like vanilla does. Cancelable: the dust keeps its power.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RedstoneWirePowerEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final int oldPower;
    private int power;

    public RedstoneWirePowerEvent(Level level, BlockPos pos, int oldPower, int power) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.oldPower = oldPower;
        this.power = power;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public int oldPower() {
        return oldPower;
    }

    /** The new power. */
    public int power() {
        return power;
    }

    /** Changes it; clamped to 0..15. */
    public void setPower(int power) {
        this.power = Math.max(0, Math.min(15, power));
    }
}
