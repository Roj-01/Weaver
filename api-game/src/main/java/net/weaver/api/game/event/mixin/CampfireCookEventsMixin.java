package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.CampfireBlockEntity;
import net.weaver.api.game.event.block.ItemCookEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Campfire results: {@link ItemCookEvent} {@code CAMPFIRE} before the cooked item drops. */
@Mixin(CampfireBlockEntity.class)
public abstract class CampfireCookEventsMixin {
    @WrapOperation(method = "cookTick(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/CampfireBlockEntity;Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/Containers;dropItemStack(Lnet/minecraft/world/level/Level;DDDLnet/minecraft/world/item/ItemStack;)V"))
    private static void weaver$cook(Level level, double x, double y, double z, ItemStack result,
                                    Operation<Void> original, @Local(argsOnly = true) ServerLevel serverLevel,
                                    @Local(argsOnly = true) BlockPos pos, @Local(ordinal = 0) ItemStack input) {
        if (!GameEvents.hasListeners(ItemCookEvent.class)) {
            original.call(level, x, y, z, result);
            return;
        }
        ItemCookEvent event = GameEvents.post(new ItemCookEvent(serverLevel, pos.immutable(),
                ItemCookEvent.Source.CAMPFIRE, input.copy(), result.copy()), serverLevel);
        if (!GameEvents.canceled(event) && !event.result().isEmpty()) {
            original.call(level, x, y, z, event.result());
        }
    }
}
