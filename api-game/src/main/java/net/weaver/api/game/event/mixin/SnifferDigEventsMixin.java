package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.sniffer.Sniffer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.game.event.living.SnifferDigEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** A sniffer's dug-up seeds: {@link SnifferDigEvent} for each item of its digging loot. */
@Mixin(Sniffer.class)
public abstract class SnifferDigEventsMixin {
    @Shadow
    private BlockPos getHeadBlock() {
        throw new AssertionError();
    }

    @WrapOperation(method = "dropSeed()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/animal/sniffer/Sniffer;dropFromGiftLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/resources/ResourceKey;Ljava/util/function/BiConsumer;)Z"))
    private boolean weaver$dig(Sniffer self, ServerLevel level, ResourceKey<LootTable> table,
                               BiConsumer<ServerLevel, ItemStack> drop, Operation<Boolean> original) {
        if (!GameEvents.hasListeners(SnifferDigEvent.class)) {
            return original.call(self, level, table, drop);
        }
        BlockPos head = getHeadBlock().immutable();
        return original.call(self, level, table, (BiConsumer<ServerLevel, ItemStack>) (serverLevel, stack) -> {
            SnifferDigEvent event = GameEvents.post(new SnifferDigEvent(self, serverLevel, head, stack), serverLevel);
            if (GameEvents.canceled(event)) {
                return;
            }
            ItemStack item = event.item();
            if (item != null && !item.isEmpty()) {
                drop.accept(serverLevel, item);
            }
        });
    }
}
