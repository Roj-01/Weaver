package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BrushableBlockEntity;
import net.weaver.api.game.event.block.BrushCompleteEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Finished brushing: {@link BrushCompleteEvent}. The hook rolls the loot table first (vanilla does it in
 * {@code dropContent}, and a rolled table is not rolled twice) so the event can show and change the item.
 */
@Mixin(BrushableBlockEntity.class)
public abstract class BrushCompleteEventsMixin {
    @Shadow
    private ItemStack item;

    @Shadow
    private void unpackLootTable(ServerLevel level, LivingEntity entity, ItemInstance tool) {
        throw new AssertionError();
    }

    @Inject(method = "brushingCompleted(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$completed(ServerLevel level, LivingEntity entity, ItemStack tool, CallbackInfo callback) {
        if (!GameEvents.hasListeners(BrushCompleteEvent.class)) {
            return;
        }
        unpackLootTable(level, entity, tool);
        BrushableBlockEntity self = (BrushableBlockEntity) (Object) this;
        BrushCompleteEvent event = GameEvents.post(new BrushCompleteEvent(level, self.getBlockPos(), self.getBlockState(),
                entity, item), level);
        if (GameEvents.canceled(event)) {
            callback.cancel();
            return;
        }
        item = event.item();
    }
}
