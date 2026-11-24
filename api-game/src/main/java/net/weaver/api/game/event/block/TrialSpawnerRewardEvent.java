package net.weaver.api.game.event.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.event.Event;

/**
 * Fired when a trial spawner is about to eject its reward ({@code TrialSpawner#ejectReward}).
 * The item list can be changed. Cancelable: nothing is ejected.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class TrialSpawnerRewardEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final ResourceKey<LootTable> lootTable;
    private final List<ItemStack> items;

    public TrialSpawnerRewardEvent(ServerLevel level, BlockPos pos, ResourceKey<LootTable> lootTable,
            List<ItemStack> items) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.lootTable = lootTable;
        this.items = items;
    }

    public ServerLevel level() {
        return level;
    }

    /** The spawner. */
    public BlockPos pos() {
        return pos;
    }

    public ResourceKey<LootTable> lootTable() {
        return lootTable;
    }

    /** The items; add, remove or change them. */
    public List<ItemStack> items() {
        return items;
    }
}
