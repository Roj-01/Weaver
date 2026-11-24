package net.weaver.api.game.event.mixin;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.weaver.api.game.event.block.FurnaceCookTimeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Cook times: {@link FurnaceCookTimeEvent} at the exit of the recipe-based {@code getTotalCookTime}. */
@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class FurnaceCookTimeEventsMixin {
    @Inject(method = "getTotalCookTime(Lnet/minecraft/world/item/crafting/RecipeHolder;Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;)I",
            at = @At("RETURN"), cancellable = true)
    private static void weaver$cookTime(RecipeHolder<?> recipe, AbstractFurnaceBlockEntity furnace,
                                        CallbackInfoReturnable<Integer> callback) {
        if (furnace.getLevel() == null || furnace.getLevel().isClientSide()
                || !GameEvents.hasListeners(FurnaceCookTimeEvent.class)) {
            return;
        }
        int time = callback.getReturnValue();
        int changed = GameEvents.post(new FurnaceCookTimeEvent(furnace, time), furnace.getLevel()).cookTime();
        if (changed != time) {
            callback.setReturnValue(changed);
        }
    }
}
