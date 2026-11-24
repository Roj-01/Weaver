package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.weaver.api.event.Event;

/**
 * Fired when an armadillo is about to drop a scute, on its own over time
 * ({@code Armadillo#customServerAiStep}) or when brushed ({@code Armadillo#brushOffScute}).
 * Cancelable: no scute drops.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ArmadilloScuteEvent extends Event {
    /** Why the scute drops. */
    public enum Cause {
        /** It sheds one over time. */
        TIME,
        /** Someone brushes it. */
        BRUSH
    }

    private final Armadillo armadillo;
    private final Entity brusher;
    private final Cause cause;

    public ArmadilloScuteEvent(Armadillo armadillo, Entity brusher, Cause cause) {
        super(true);
        this.armadillo = armadillo;
        this.brusher = brusher;
        this.cause = cause;
    }

    public Armadillo armadillo() {
        return armadillo;
    }

    /** Who brushes it, or {@code null}. */
    public Entity brusher() {
        return brusher;
    }

    public Cause cause() {
        return cause;
    }
}
