package net.weaver.api.game.event.block;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.event.Event;

/**
 * Fired when a block interaction drops loot from its block-interaction loot table
 * ({@code Block#dropFromBlockInteractLootTable}): picking sweet berries or glow
 * berries, shearing a beehive for honeycomb, carving a pumpkin, and scraping and
 * other block transformations. The drops are editable. Cancelable: nothing drops
 * (the block still changes as vanilla makes it, for example berries are still picked).
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BlockHarvestLootEvent extends Event {
    private final ServerLevel level;
    private final BlockPos pos;
    private final BlockState state;
    private final Entity entity;
    private final ResourceKey<LootTable> lootTable;
    private final List<ItemStack> drops;

    public BlockHarvestLootEvent(ServerLevel level, BlockPos pos, BlockState state, Entity entity, ResourceKey<LootTable> lootTable, List<ItemStack> drops) {
        super(true);
        this.level = level;
        this.pos = pos;
        this.state = state;
        this.entity = entity;
        this.lootTable = lootTable;
        this.drops = drops;
    }

    public ServerLevel level() {
        return level;
    }

    public BlockPos pos() {
        return pos;
    }

    public BlockState state() {
        return state;
    }

    /** Who interacted, or {@code null}. */
    public Entity entity() {
        return entity;
    }

    public ResourceKey<LootTable> lootTable() {
        return lootTable;
    }

    /** What drops, editable; {@code null} and empty stacks are skipped. */
    public List<ItemStack> drops() {
        return drops;
    }
}
