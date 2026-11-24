package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.weaver.api.game.event.block.ChiseledBookshelfEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Chiseled bookshelves: {@link ChiseledBookshelfEvent} before a book goes in or comes out. */
@Mixin(ChiseledBookShelfBlock.class)
public abstract class ChiseledBookshelfEventsMixin {
    @Inject(method = "addBook(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/entity/ChiseledBookShelfBlockEntity;Lnet/minecraft/world/item/ItemStack;I)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$add(Level level, BlockPos pos, Player player, ChiseledBookShelfBlockEntity shelf,
                                   ItemStack book, int slot, CallbackInfo callback) {
        if (!level.isClientSide() && GameEvents.hasListeners(ChiseledBookshelfEvent.class)
                && GameEvents.canceled(GameEvents.post(new ChiseledBookshelfEvent(level, pos.immutable(), player, slot,
                book, ChiseledBookshelfEvent.Kind.ADD), level))) {
            callback.cancel();
        }
    }

    @Inject(method = "removeBook(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/entity/ChiseledBookShelfBlockEntity;I)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$remove(Level level, BlockPos pos, Player player, ChiseledBookShelfBlockEntity shelf,
                                      int slot, CallbackInfo callback) {
        if (!level.isClientSide() && GameEvents.hasListeners(ChiseledBookshelfEvent.class)
                && GameEvents.canceled(GameEvents.post(new ChiseledBookshelfEvent(level, pos.immutable(), player, slot,
                shelf.getItem(slot).copy(), ChiseledBookshelfEvent.Kind.REMOVE), level))) {
            callback.cancel();
        }
    }
}
