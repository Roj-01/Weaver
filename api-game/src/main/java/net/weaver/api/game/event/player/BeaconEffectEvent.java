package net.weaver.api.game.event.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.weaver.api.event.Event;

/**
 * Fired for each effect a beacon is about to give a player in range
 * ({@code BeaconBlockEntity#applyEffects}, every four seconds). The effect is
 * changeable. Cancelable: that player does not get that effect this time.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BeaconEffectEvent extends Event {
    private final Level level;
    private final BlockPos pos;
    private final Player player;
    private MobEffectInstance effect;
    private final boolean primary;

    public BeaconEffectEvent(Level level, BlockPos pos, Player player, MobEffectInstance effect, boolean primary) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.effect = effect;
        this.primary = primary;
    }

    public Level level() {
        return level;
    }

    /** The beacon. */
    public BlockPos pos() {
        return pos;
    }

    public Player player() {
        return player;
    }

    public MobEffectInstance effect() {
        return effect;
    }

    /** {@code true} for the primary power, {@code false} for the secondary. */
    public boolean primary() {
        return primary;
    }

    /** Replaces the effect; {@code null} is ignored. */
    public void setEffect(MobEffectInstance effect) {
        if (effect != null) {
            this.effect = effect;
        }
    }
}
