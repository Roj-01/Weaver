package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.block.CrafterBlock;
import net.weaver.api.game.event.block.CrafterCraftEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Crafters: {@link CrafterCraftEvent} with the assembled result. */
@Mixin(CrafterBlock.class)
public abstract class CrafterEventsMixin {
    @WrapOperation(method = "dispenseFrom(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/crafting/CraftingRecipe;assemble(Lnet/minecraft/world/item/crafting/RecipeInput;)Lnet/minecraft/world/item/ItemStack;"))
    private ItemStack weaver$craft(CraftingRecipe recipe, RecipeInput input, Operation<ItemStack> original,
                                   @Local(argsOnly = true) ServerLevel level, @Local(argsOnly = true) BlockPos pos) {
        ItemStack result = original.call(recipe, input);
        if (result.isEmpty() || !GameEvents.hasListeners(CrafterCraftEvent.class)) {
            return result;
        }
        CrafterCraftEvent event = GameEvents.post(new CrafterCraftEvent(level, pos.immutable(), result), level);
        return GameEvents.canceled(event) ? ItemStack.EMPTY : event.result();
    }
}
