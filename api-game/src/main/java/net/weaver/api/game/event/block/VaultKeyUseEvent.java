package net.weaver.api.game.event.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player uses an item on a vault, before the vault checks it
 * ({@code VaultBlockEntity.Server#tryInsertKey}). Says whether the item is this vault's key and
 * whether the player was rewarded by it before; {@link #setRewardAgain} lets a rewarded player
 * be rewarded again. Cancelable: the vault ignores the item.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class VaultKeyUseEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Player player;
    private final ItemStack key;
    private final boolean validKey;
    private final boolean alreadyRewarded;
    private boolean rewardAgain;

    public VaultKeyUseEvent(ServerLevel level, BlockPos pos, Player player, ItemStack key, boolean validKey,
            boolean alreadyRewarded, boolean rewardAgain) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.key = key;
        this.validKey = validKey;
        this.alreadyRewarded = alreadyRewarded;
        this.rewardAgain = rewardAgain;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public Player player() {
        return player;
    }

    /** The item used (the vault takes it only if it is a valid key). */
    public ItemStack key() {
        return key;
    }

    /** Whether the item is this vault's key. */
    public boolean validKey() {
        return validKey;
    }

    /** Whether this vault already rewarded the player. */
    public boolean alreadyRewarded() {
        return alreadyRewarded;
    }

    /** Reward the player even though this vault already did. */
    public boolean rewardAgain() {
        return rewardAgain;
    }

    /** Changes it. */
    public void setRewardAgain(boolean rewardAgain) {
        this.rewardAgain = rewardAgain;
    }
}
