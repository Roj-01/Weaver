package net.weaver.api.game.event.world;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LightningBolt;
import net.weaver.api.event.Event;

/**
 * Fired when a thunderstorm is about to strike lightning in a loaded chunk
 * ({@code ServerLevel#tickThunder}, before the bolt is added). Cancelable: no
 * bolt (a skeleton trap horse rolled for the same strike still appears, as
 * vanilla spawns it first).
 *
 * <p>Not a NeoForge event (NeoForge only reports entities a bolt hits).</p>
 */
public final class LightningStrikeEvent extends Event {
    private final ServerLevel level;
    private final LightningBolt bolt;

    public LightningStrikeEvent(ServerLevel level, LightningBolt bolt) {
        super(true);
        this.level = level;
        this.bolt = bolt;
    }

    public ServerLevel level() {
        return level;
    }

    /** The bolt, positioned; {@code isVisualOnly()} is true for a skeleton trap. */
    public LightningBolt bolt() {
        return bolt;
    }
}
