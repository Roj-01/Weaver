package net.weaver.api.game.event.world;

import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.LivingEntity;
import net.weaver.api.event.Event;

/**
 * Fired when an area effect cloud (a lingering potion, dragon breath) is about to apply its
 * effects to an entity inside it ({@code AreaEffectCloud#serverTick}). Cancelable: that entity
 * gets no effects this time (it waits for the cloud's reapplication delay like an affected
 * one).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class AreaEffectCloudApplyEvent extends Event {
    private final AreaEffectCloud cloud;
    private final LivingEntity entity;

    public AreaEffectCloudApplyEvent(AreaEffectCloud cloud, LivingEntity entity) {
        super(true);
        this.cloud = cloud;
        this.entity = entity;
    }

    public AreaEffectCloud cloud() {
        return cloud;
    }

    public LivingEntity entity() {
        return entity;
    }
}
