package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.LecternBookEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Putting a book on a lectern: {@link LecternBookEvent} {@code PLACE}. */
@Mixin(LecternBlock.class)
public abstract class LecternBlockEventsMixin {
    @Inject(method = "placeBook(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private static void weaver$placeBook(LivingEntity entity, Level level, BlockPos pos, BlockState state, ItemStack book,
                                         CallbackInfo callback) {
        if (GameEvents.hasListeners(LecternBookEvent.class)
                && GameEvents.canceled(GameEvents.post(new LecternBookEvent(level, pos.immutable(), entity, book,
                LecternBookEvent.Kind.PLACE), level))) {
            callback.cancel();
        }
    }
}
