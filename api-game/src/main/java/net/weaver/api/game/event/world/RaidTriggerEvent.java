package net.weaver.api.game.event.world;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.weaver.api.event.Event;

/**
 * Fired when a player's Raid Omen is about to start a raid on a village, or to
 * raise the level of the raid already there ({@code Raids#createOrExtendRaid},
 * after vanilla's game rule, attribute and village checks). Cancelable: no raid
 * starts and the running one is not extended.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class RaidTriggerEvent extends Event {
    private final ServerLevel level;
    private final ServerPlayer player;
    private final BlockPos pos;

    public RaidTriggerEvent(ServerLevel level, ServerPlayer player, BlockPos pos) {
        super(true);
        this.level = level;
        this.player = player;
        this.pos = pos;
    }

    public ServerLevel level() {
        return level;
    }

    public ServerPlayer player() {
        return player;
    }

    /** Where the omen triggered; the raid centers on the village around it. */
    public BlockPos pos() {
        return pos;
    }
}
