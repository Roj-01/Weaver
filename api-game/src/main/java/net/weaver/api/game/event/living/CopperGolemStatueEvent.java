package net.weaver.api.game.event.living;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.player.Player;
import net.weaver.api.event.Event;

/**
 * Fired when a fully oxidized copper golem is about to freeze into a statue
 * ({@code CopperGolem#turnToStatue}), or a player is about to bring an unaffected statue back
 * to life with an axe ({@code WeatheringCopperGolemStatueBlock#useItemOn}). Cancelable: the
 * golem stays a golem, or the statue stays a statue.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class CopperGolemStatueEvent extends Event {
    /** Which way it turns. */
    public enum Kind {
        /** A golem becomes a statue. */
        TO_STATUE,
        /** A statue becomes a golem again. */
        REVIVE
    }

    private final ServerLevel level;
    private final BlockPos pos;
    private final Kind kind;
    private final CopperGolem golem;
    private final Player player;

    public CopperGolemStatueEvent(ServerLevel level, BlockPos pos, Kind kind, CopperGolem golem, Player player) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.kind = kind;
        this.golem = golem;
        this.player = player;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Kind kind() {
        return kind;
    }

    /** The golem for {@code TO_STATUE}; {@code null} for {@code REVIVE} (it is made after this event). */
    public CopperGolem golem() {
        return golem;
    }

    /** The player with the axe for {@code REVIVE}; {@code null} for {@code TO_STATUE}. */
    public Player player() {
        return player;
    }
}
