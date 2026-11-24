package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.FishingBiteEvent;
import net.weaver.api.game.event.player.FishingCatchEvent;
import net.weaver.api.game.event.player.FishingPullEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Fishing: {@link FishingBiteEvent}, {@link FishingCatchEvent} and {@link FishingPullEvent}. */
@Mixin(FishingHook.class)
public abstract class FishingHookEventsMixin {
    /** The splash sound opens the bite branch; canceling there leaves the hook to wait for the next fish. */
    @Inject(method = "catchingFish(Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/FishingHook;playSound(Lnet/minecraft/sounds/SoundEvent;FF)V"),
            cancellable = true)
    private void weaver$bite(BlockPos pos, CallbackInfo callback) {
        FishingHook self = (FishingHook) (Object) this;
        if (GameEvents.hasListeners(FishingBiteEvent.class)
                && GameEvents.canceled(GameEvents.post(new FishingBiteEvent(self, self.getPlayerOwner()), self.level()))) {
            callback.cancel();
        }
    }

    @ModifyExpressionValue(method = "retrieve(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;"))
    private ObjectArrayList<ItemStack> weaver$catch(ObjectArrayList<ItemStack> items,
                                                    @Local(argsOnly = true) ItemStack rod) {
        FishingHook self = (FishingHook) (Object) this;
        Player angler = self.getPlayerOwner();
        if (angler == null || !GameEvents.hasListeners(FishingCatchEvent.class)) {
            return items;
        }
        FishingCatchEvent event = GameEvents.post(new FishingCatchEvent(self, angler, rod, items), self.level());
        if (GameEvents.canceled(event)) {
            return new ObjectArrayList<>();
        }
        items.removeIf(stack -> stack == null || stack.isEmpty());
        return items;
    }

    @Inject(method = "pullEntity(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$pull(Entity entity, CallbackInfo callback) {
        FishingHook self = (FishingHook) (Object) this;
        if (GameEvents.hasListeners(FishingPullEvent.class)
                && GameEvents.canceled(GameEvents.post(new FishingPullEvent(self, self.getPlayerOwner(), entity),
                self.level()))) {
            callback.cancel();
        }
    }
}
