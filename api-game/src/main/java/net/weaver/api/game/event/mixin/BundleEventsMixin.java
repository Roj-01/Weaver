package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import net.weaver.api.game.event.player.BundleChangeEvent;
import net.weaver.api.game.event.support.BundleEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Bundles in inventories: {@link BundleChangeEvent} before an item goes in or comes out. */
@Mixin(BundleItem.class)
public abstract class BundleEventsMixin {
    /** Bundle on the cursor, clicked on a slot's item: that item goes in. */
    @WrapOperation(method = "overrideStackedOnOther(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickAction;Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents$Mutable;tryTransfer(Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/entity/player/Player;)I"))
    private int weaver$transferIn(BundleContents.Mutable contents, Slot slot, Player player, Operation<Integer> original,
                                  @Local(argsOnly = true, ordinal = 0) ItemStack bundle) {
        return BundleEvents.allowInsert(player, bundle, slot.getItem()) ? original.call(contents, slot, player) : 0;
    }

    /** An item on the cursor, clicked on a bundle in a slot: the item goes in. */
    @WrapOperation(method = "overrideOtherStackedOnMe(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickAction;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/SlotAccess;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents$Mutable;tryInsert(Lnet/minecraft/world/item/ItemStack;)I"))
    private int weaver$insert(BundleContents.Mutable contents, ItemStack item, Operation<Integer> original,
                              @Local(argsOnly = true, ordinal = 0) ItemStack bundle, @Local(argsOnly = true) Player player) {
        return BundleEvents.allowInsert(player, bundle, item) ? original.call(contents, item) : 0;
    }

    @WrapOperation(method = "overrideStackedOnOther(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickAction;Lnet/minecraft/world/entity/player/Player;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents$Mutable;removeOne()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$removeToSlot(BundleContents.Mutable contents, Operation<ItemStack> original,
                                          @Local(argsOnly = true, ordinal = 0) ItemStack bundle,
                                          @Local(argsOnly = true) Player player) {
        return BundleEvents.remove(contents, original, player, bundle);
    }

    @WrapOperation(method = "overrideOtherStackedOnMe(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/inventory/Slot;Lnet/minecraft/world/inventory/ClickAction;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/SlotAccess;)Z",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents$Mutable;removeOne()Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$removeToCursor(BundleContents.Mutable contents, Operation<ItemStack> original,
                                            @Local(argsOnly = true, ordinal = 0) ItemStack bundle,
                                            @Local(argsOnly = true) Player player) {
        return BundleEvents.remove(contents, original, player, bundle);
    }

    @WrapOperation(method = "removeOneItemFromBundle(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/component/BundleContents;)Ljava/util/Optional;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/component/BundleContents$Mutable;removeOne()Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack weaver$drop(BundleContents.Mutable contents, Operation<ItemStack> original,
                                         @Local(argsOnly = true) ItemStack bundle, @Local(argsOnly = true) Player player) {
        return BundleEvents.remove(contents, original, player, bundle);
    }
}
