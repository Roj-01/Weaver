package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ShelfBlock;
import net.minecraft.world.level.block.entity.ShelfBlockEntity;
import net.weaver.api.game.event.block.ShelfSwapEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Players swapping items with shelves: {@link ShelfSwapEvent}. */
@Mixin(ShelfBlock.class)
public abstract class ShelfEventsMixin {
    @Inject(method = "swapSingleItem(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/entity/ShelfBlockEntity;ILnet/minecraft/world/entity/player/Inventory;)Z",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$single(ItemStack held, Player player, ShelfBlockEntity shelf, int slot, Inventory inventory,
            CallbackInfoReturnable<Boolean> callback) {
        Level level = shelf.getLevel();
        if (level == null || level.isClientSide() || !GameEvents.hasListeners(ShelfSwapEvent.class)) {
            return;
        }
        ShelfSwapEvent event = GameEvents.post(new ShelfSwapEvent(level, shelf.getBlockPos(), player,
                ShelfSwapEvent.Kind.SINGLE, slot, held.copy()), level);
        if (GameEvents.canceled(event)) {
            callback.setReturnValue(false);
        }
    }

    @Inject(method = "swapHotbar(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Inventory;)Z",
            at = @At("HEAD"), cancellable = true)
    private void weaver$hotbar(Level level, BlockPos pos, Inventory inventory, CallbackInfoReturnable<Boolean> callback) {
        if (level.isClientSide() || !GameEvents.hasListeners(ShelfSwapEvent.class)) {
            return;
        }
        ShelfSwapEvent event = GameEvents.post(new ShelfSwapEvent(level, pos, inventory.player, ShelfSwapEvent.Kind.HOTBAR,
                -1, inventory.getSelectedItem().copy()), level);
        if (GameEvents.canceled(event)) {
            callback.setReturnValue(false);
        }
    }
}
