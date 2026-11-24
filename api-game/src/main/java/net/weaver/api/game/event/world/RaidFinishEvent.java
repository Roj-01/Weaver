package net.weaver.api.game.event.world;

import net.minecraft.world.entity.raid.Raid;
import net.weaver.api.event.Event;

/**
 * Fired once when a raid ends: won by the village ({@link Outcome#VICTORY}),
 * lost ({@link Outcome#LOSS}), both from {@code Raid#tick}, or stopped
 * ({@link Outcome#STOPPED}, {@code Raid#stop}, for example on peaceful
 * difficulty or with the raids game rule off). A raid that already ended is
 * not reported again when vanilla stops it afterwards. Not cancelable.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RaidFinishEvent extends Event {
    /** How the raid ended. */
    public enum Outcome {
        VICTORY,
        LOSS,
        STOPPED
    }

    private final Raid raid;
    private final Outcome outcome;

    public RaidFinishEvent(Raid raid, Outcome outcome) {
        super(false);
        this.raid = raid;
        this.outcome = outcome;
    }

    public Raid raid() {
        return raid;
    }

    public Outcome outcome() {
        return outcome;
    }
}
