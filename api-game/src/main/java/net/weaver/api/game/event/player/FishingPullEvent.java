package net.weaver.api.game.event.player;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.weaver.api.event.Event;

/**
 * Fired when a fishing rod is about to pull a hooked entity towards the player
 * ({@code FishingHook#pullEntity}). Cancelable: the entity is not pulled.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FishingPullEvent extends Event {
    private final FishingHook hook;
    private final Player angler;
    private final Entity entity;

    public FishingPullEvent(FishingHook hook, Player angler, Entity entity) {
        super(true);
        this.hook = hook;
        this.angler = angler;
        this.entity = entity;
    }

    public FishingHook hook() {
        return hook;
    }

    /** The player fishing, or {@code null}. */
    public Player angler() {
        return angler;
    }

    /** The hooked entity. */
    public Entity entity() {
        return entity;
    }
}
