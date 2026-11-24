package net.weaver.api.game.event.world;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.weaver.api.event.Event;

/**
 * Fired when a lingering potion breaks and is about to leave its effect cloud
 * ({@code ThrownLingeringPotion#onHitAsPotion}, before the cloud is added).
 * Cancelable: no cloud.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class LingeringPotionEvent extends Event {
    private final AbstractThrownPotion potion;
    private final AreaEffectCloud cloud;

    public LingeringPotionEvent(AbstractThrownPotion potion, AreaEffectCloud cloud) {
        super(true);
        this.potion = potion;
        this.cloud = cloud;
    }

    public AbstractThrownPotion potion() {
        return potion;
    }

    /** The cloud, not in the level yet; it can be changed. */
    public AreaEffectCloud cloud() {
        return cloud;
    }
}
