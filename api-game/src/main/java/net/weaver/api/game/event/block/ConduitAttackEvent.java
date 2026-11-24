package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.weaver.api.event.Event;

/**
 * Fired when a fully built conduit is about to hurt a hostile mob in the water near it
 * ({@code ConduitBlockEntity#updateAndAttackTarget}). The damage is changeable. Cancelable: no
 * damage.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ConduitAttackEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final LivingEntity target;
    private float damage;

    public ConduitAttackEvent(ServerLevel level, BlockPos pos, LivingEntity target, float damage) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.target = target;
        this.damage = damage;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public LivingEntity target() {
        return target;
    }

    public float damage() {
        return damage;
    }

    /** Changes it. */
    public void setDamage(float damage) {
        this.damage = damage;
    }
}
