package net.weaver.api.game.event.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.event.Event;

/**
 * Fired when a player opens a vault with a trial key and the vault rolled its
 * rewards ({@code VaultBlockEntity.Server#tryInsertKey}, the resolved items). The
 * rewards are editable. Cancelable: no rewards; as vanilla does for an empty roll,
 * the vault refuses the key and the player keeps it.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class VaultRewardEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final Player player;
    private final List<ItemStack> rewards;

    public VaultRewardEvent(ServerLevel level, BlockPos pos, Player player, List<ItemStack> rewards) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.player = player;
        this.rewards = rewards;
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

    /** What the vault ejects, editable. */
    public List<ItemStack> rewards() {
        return rewards;
    }
}
