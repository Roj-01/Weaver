package net.weaver.api.game.event.world;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.weaver.api.event.Event;

/**
 * Fired when damage is about to break a minecart or boat
 * ({@code VehicleEntity#hurtServer}, before it is destroyed or, for a creative
 * player, removed). Cancelable: the vehicle stays (with its damage).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class VehicleDestroyEvent extends Event {
    private final VehicleEntity vehicle;
    private final DamageSource source;

    public VehicleDestroyEvent(VehicleEntity vehicle, DamageSource source) {
        super(true);
        this.vehicle = vehicle;
        this.source = source;
    }

    public VehicleEntity vehicle() {
        return vehicle;
    }

    public DamageSource source() {
        return source;
    }
}
