package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TntBlock;
import net.weaver.api.game.event.block.TntPrimeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** TNT priming: {@link TntPrimeEvent} before the primed TNT entity is created. */
@Mixin(TntBlock.class)
public abstract class TntBlockEventsMixin {
    @Inject(method = "prime(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At(value = "NEW", target = "net/minecraft/world/entity/item/PrimedTnt"), cancellable = true)
    private static void weaver$prime(Level level, BlockPos pos, LivingEntity igniter, ItemStack stack,
                                     CallbackInfoReturnable<Boolean> callback) {
        if (GameEvents.hasListeners(TntPrimeEvent.class)
                && GameEvents.canceled(GameEvents.post(new TntPrimeEvent(level, pos.immutable(), igniter), level))) {
            // Callers remove the block only when prime returns true.
            callback.setReturnValue(false);
        }
    }
}
