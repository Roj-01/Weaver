package net.weaver.api.game.event.living;

import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.weaver.api.event.Event;

/**
 * Fired when the ender dragon is about to switch to another phase
 * ({@code EnderDragonPhaseManager#setPhase}): circling, strafing, charging, landing, breathing
 * and so on. The new phase is changeable. Cancelable: the dragon stays in its phase.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class DragonPhaseChangeEvent extends Event {
    private final EnderDragon dragon;
    private final EnderDragonPhase<?> oldPhase;
    private EnderDragonPhase<?> phase;

    public DragonPhaseChangeEvent(EnderDragon dragon, EnderDragonPhase<?> oldPhase, EnderDragonPhase<?> phase) {
        super(true);
        this.dragon = dragon;
        this.oldPhase = oldPhase;
        this.phase = phase;
    }

    public EnderDragon dragon() {
        return dragon;
    }

    /** The phase now, or {@code null} before the first one. */
    public EnderDragonPhase<?> oldPhase() {
        return oldPhase;
    }

    /** The new phase. */
    public EnderDragonPhase<?> phase() {
        return phase;
    }

    /** Changes it; {@code null} is ignored. */
    public void setPhase(EnderDragonPhase<?> phase) {
        if (phase != null) {
            this.phase = phase;
        }
    }
}
