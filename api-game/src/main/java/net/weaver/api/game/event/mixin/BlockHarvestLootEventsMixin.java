package net.weaver.api.game.event.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.game.event.block.BlockHarvestLootEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Block-interaction loot: {@link BlockHarvestLootEvent}. The roll runs once into a list, the event
 * edits it, and what is left goes to vanilla's own drop consumer.
 */
@Mixin(Block.class)
public abstract class BlockHarvestLootEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$rolling = ThreadLocal.withInitial(() -> false);

    @Inject(method = "dropFromBlockInteractLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/item/ItemInstance;Lnet/minecraft/world/entity/Entity;Ljava/util/function/BiConsumer;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$harvest(ServerLevel level, ResourceKey<LootTable> table, BlockPos pos, BlockState state,
                                       BlockEntity blockEntity, ItemInstance tool, Entity entity,
                                       BiConsumer<ServerLevel, ItemStack> consumer,
                                       CallbackInfoReturnable<Boolean> callback) {
        if (weaver$rolling.get() || !GameEvents.hasListeners(BlockHarvestLootEvent.class)) {
            return;
        }
        List<ItemStack> drops = new ArrayList<>();
        boolean result;
        weaver$rolling.set(true);
        try {
            result = Block.dropFromBlockInteractLootTable(level, table, pos, state, blockEntity, tool, entity,
                    (rolledLevel, stack) -> drops.add(stack));
        } finally {
            weaver$rolling.set(false);
        }
        BlockHarvestLootEvent event = GameEvents.post(new BlockHarvestLootEvent(level, pos.immutable(), state, entity,
                table, drops), level);
        if (!GameEvents.canceled(event)) {
            for (ItemStack stack : event.drops()) {
                if (stack != null && !stack.isEmpty()) {
                    consumer.accept(level, stack);
                }
            }
        }
        callback.setReturnValue(result);
    }
}
