package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired when an active conduit is about to give a player in range Conduit Power
 * ({@code ConduitBlockEntity#applyEffects}). The effect is changeable. Cancelable: that player
 * gets nothing.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class ConduitEffectEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private MobEffectInstance effect;

    public ConduitEffectEvent(Level level, BlockPos pos, Player player, MobEffectInstance effect) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.effect = effect;
    }

    public Level level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Player player() {
        return player;
    }

    public MobEffectInstance effect() {
        return effect;
    }

    /** Changes it; {@code null} is ignored. */
    public void setEffect(MobEffectInstance effect) {
        if (effect != null) {
            this.effect = effect;
        }
    }
}
