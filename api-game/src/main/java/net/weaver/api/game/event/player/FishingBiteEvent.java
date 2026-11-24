package net.weaver.api.game.event.player;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.weaver.api.event.Event;

/**
 * Fired when a fish is about to bite a fishing hook ({@code FishingHook#catchingFish}).
 * Cancelable: the fish swims off and the hook starts waiting for the next one.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class FishingBiteEvent extends Event {
    private final FishingHook hook;
    private final Player angler;

    public FishingBiteEvent(FishingHook hook, Player angler) {
        super(true);
        this.hook = hook;
        this.angler = angler;
    }

    public FishingHook hook() {
        return hook;
    }

    /** The player fishing, or {@code null}. */
    public Player angler() {
        return angler;
    }
}
