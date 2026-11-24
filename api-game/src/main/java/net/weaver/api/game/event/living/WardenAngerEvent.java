package net.weaver.api.game.event.living;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.weaver.api.event.Event;

/**
 * Fired when a warden is about to grow angrier at an entity ({@code Warden#increaseAngerAt}).
 * The amount is changeable. Cancelable: its anger stays.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class WardenAngerEvent extends Event {
    private final Warden warden;
    private final Entity target;
    private int amount;

    public WardenAngerEvent(Warden warden, Entity target, int amount) {
        super(true);
        this.warden = warden;
        this.target = target;
        this.amount = amount;
    }

    public Warden warden() {
        return warden;
    }

    public Entity target() {
        return target;
    }

    /** How much anger is added. */
    public int amount() {
        return amount;
    }

    /** Changes it; values below 0 become 0. */
    public void setAmount(int amount) {
        this.amount = Math.max(0, amount);
    }
}
