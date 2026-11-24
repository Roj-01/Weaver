package net.weaver.api.game.event.world;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a minecart or boat is about to take damage
 * ({@code VehicleEntity#hurtServer} entry). Vehicles are not living entities,
 * so the living damage events never see them. Cancelable: no damage.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class VehicleDamageEvent extends Event {
    private final VehicleEntity vehicle;
    private final DamageSource source;
    private final float originalAmount;
    private float amount;

    public VehicleDamageEvent(VehicleEntity vehicle, DamageSource source, float amount) {
        super(true);
        this.vehicle = vehicle;
        this.source = source;
        this.originalAmount = amount;
        this.amount = amount;
    }

    public VehicleEntity vehicle() {
        return vehicle;
    }

    public DamageSource source() {
        return source;
    }

    public float originalAmount() {
        return originalAmount;
    }

    public float amount() {
        return amount;
    }

    /** Changes the damage; NaN, infinite and negative values are ignored. */
    public void setAmount(float amount) {
        if (Float.isFinite(amount) && amount >= 0.0F) {
            this.amount = amount;
        }
    }
}
