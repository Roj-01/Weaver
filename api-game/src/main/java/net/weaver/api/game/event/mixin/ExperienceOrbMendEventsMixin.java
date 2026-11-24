package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.player.ItemMendEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mending: {@link ItemMendEvent} with the repair vanilla computed. With no repair vanilla would
 * still use the experience up, so a canceled (or zero) repair returns the whole amount to the player.
 */
@Mixin(ExperienceOrb.class)
public abstract class ExperienceOrbMendEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$refused = ThreadLocal.withInitial(() -> false);
    private static final String REPAIR = "repairPlayerItems(Lnet/minecraft/server/level/ServerPlayer;I)I";

    @WrapOperation(method = REPAIR, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/enchantment/EnchantmentHelper;modifyDurabilityToRepairFromXp(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;I)I"))
    private int weaver$mend(ServerLevel level, ItemStack item, int experience, Operation<Integer> original,
                            @Local(argsOnly = true) ServerPlayer player) {
        int repair = original.call(level, item, experience);
        if (!GameEvents.hasListeners(ItemMendEvent.class)) {
            return repair;
        }
        ItemMendEvent event = GameEvents.post(new ItemMendEvent(player, item, experience, repair), level);
        int result = GameEvents.canceled(event) ? 0 : event.repair();
        if (result <= 0) {
            weaver$refused.set(true);
            return 0;
        }
        return result;
    }

    @Inject(method = REPAIR, at = @At("RETURN"), cancellable = true)
    private void weaver$giveBack(ServerPlayer player, int amount, CallbackInfoReturnable<Integer> callback) {
        if (weaver$refused.get()) {
            weaver$refused.set(false);
            callback.setReturnValue(amount);
        }
    }
}
