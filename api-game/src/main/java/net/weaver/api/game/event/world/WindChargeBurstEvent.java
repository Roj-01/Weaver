package net.weaver.api.game.event.world;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.event.Event;

/**
 * Fired when a wind charge is about to burst, from a player's throw or a dispenser or from a
 * breeze: when it hits an entity or a block, or when it bursts on its own
 * ({@code AbstractWindCharge#explode}). The burst position is changeable. Cancelable: no burst
 * and no knockback; the charge is still used up.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WindChargeBurstEvent extends Event {
    /** Who made the charge. */
    public enum Kind {
        /** A wind charge item (thrown or dispensed). */
        THROWN,
        /** A breeze shot it. */
        BREEZE
    }

    private final Entity charge;
    private final Entity owner;
    private Vec3 position;
    private final Kind kind;

    public WindChargeBurstEvent(Entity charge, Entity owner, Vec3 position, Kind kind) {
        super(true);
        this.charge = charge;
        this.owner = owner;
        this.position = position;
        this.kind = kind;
    }

    /** The wind charge entity. */
    public Entity charge() {
        return charge;
    }

    /** Who threw or shot it, or {@code null}. */
    public Entity owner() {
        return owner;
    }

    /** Where it bursts. */
    public Vec3 position() {
        return position;
    }

    /** Changes it; {@code null} is ignored. */
    public void setPosition(Vec3 position) {
        if (position != null) {
            this.position = position;
        }
    }

    public Kind kind() {
        return kind;
    }
}
