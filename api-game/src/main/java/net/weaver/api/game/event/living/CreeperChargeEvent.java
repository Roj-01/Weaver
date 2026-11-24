package net.weaver.api.game.event.living;

import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.monster.Creeper;
import net.weaver.api.event.Event;

/**
 * Fired when lightning is about to charge a creeper ({@code Creeper#thunderHit},
 * after the strike's damage and fire). Cancelable: the creeper stays uncharged.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CreeperChargeEvent extends Event {
    private final Creeper creeper;
    private final LightningBolt bolt;

    public CreeperChargeEvent(Creeper creeper, LightningBolt bolt) {
        super(true);
        this.creeper = creeper;
        this.bolt = bolt;
    }

    public Creeper creeper() {
        return creeper;
    }

    public LightningBolt bolt() {
        return bolt;
    }
}
