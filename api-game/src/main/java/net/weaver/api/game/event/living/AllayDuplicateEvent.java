package net.weaver.api.game.event.living;

import net.minecraft.world.entity.animal.allay.Allay;
import net.weaver.api.event.Event;

/**
 * Fired when a dancing allay given an amethyst shard is about to duplicate
 * ({@code Allay#duplicateAllay}). Cancelable: no new allay (the shard is still used).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class AllayDuplicateEvent extends Event {
    private final Allay allay;

    public AllayDuplicateEvent(Allay allay) {
        super(true);
        this.allay = allay;
    }

    public Allay allay() {
        return allay;
    }
}
