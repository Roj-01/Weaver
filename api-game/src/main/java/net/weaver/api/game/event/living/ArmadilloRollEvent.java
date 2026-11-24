package net.weaver.api.game.event.living;

import net.minecraft.world.entity.animal.armadillo.Armadillo;
import net.weaver.api.event.Event;

/**
 * Fired when an armadillo is about to roll up because it is scared, or to unroll again
 * ({@code Armadillo#rollUp}, {@code #rollOut}). Cancelable: it stays as it is.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ArmadilloRollEvent extends Event {
    private final Armadillo armadillo;
    private final boolean rollingUp;

    public ArmadilloRollEvent(Armadillo armadillo, boolean rollingUp) {
        super(true);
        this.armadillo = armadillo;
        this.rollingUp = rollingUp;
    }

    public Armadillo armadillo() {
        return armadillo;
    }

    /** Whether it rolls up ({@code false}: it unrolls). */
    public boolean rollingUp() {
        return rollingUp;
    }
}
