package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import net.weaver.api.game.event.player.PlayerRiptideEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Riptide launches: {@link PlayerRiptideEvent} before the push. */
@Mixin(TridentItem.class)
public abstract class RiptideEventsMixin {
    @Inject(method = "releaseUsing(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;I)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;push(DDD)V"), cancellable = true)
    private void weaver$riptide(ItemStack trident, Level level, LivingEntity entity, int remaining,
                                CallbackInfoReturnable<Boolean> callback, @Local(ordinal = 0) float strength) {
        if (entity instanceof Player player && GameEvents.hasListeners(PlayerRiptideEvent.class)
                && GameEvents.canceled(GameEvents.post(new PlayerRiptideEvent(player, trident, strength), level))) {
            callback.setReturnValue(false);
        }
    }
}
