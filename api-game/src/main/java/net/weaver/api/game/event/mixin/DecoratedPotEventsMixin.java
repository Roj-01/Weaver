package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DecoratedPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.weaver.api.game.event.block.DecoratedPotInsertEvent;
import net.weaver.api.game.event.block.DecoratedPotShatterEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Decorated pots: {@link DecoratedPotInsertEvent} and {@link DecoratedPotShatterEvent}. */
@Mixin(DecoratedPotBlock.class)
public abstract class DecoratedPotEventsMixin {
    /** The first wobble opens the insert branch; a canceled insert falls back to the empty-hand use (a no-wobble). */
    @Inject(method = "useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/entity/DecoratedPotBlockEntity;wobble(Lnet/minecraft/world/level/block/entity/DecoratedPotBlockEntity$WobbleStyle;)V",
                    ordinal = 0),
            cancellable = true)
    private void weaver$insert(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
                               InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        if (GameEvents.hasListeners(DecoratedPotInsertEvent.class)
                && GameEvents.canceled(GameEvents.post(new DecoratedPotInsertEvent(level, pos.immutable(), player, stack),
                level))) {
            callback.setReturnValue(InteractionResult.TRY_WITH_EMPTY_HAND);
        }
    }

    @Inject(method = "onProjectileHit(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/phys/BlockHitResult;Lnet/minecraft/world/entity/projectile/Projectile;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z",
                    ordinal = 0),
            cancellable = true)
    private void weaver$shatter(Level level, BlockState state, BlockHitResult hit, Projectile projectile,
                                CallbackInfo callback) {
        if (GameEvents.hasListeners(DecoratedPotShatterEvent.class)
                && GameEvents.canceled(GameEvents.post(new DecoratedPotShatterEvent(level, hit.getBlockPos().immutable(),
                projectile), level))) {
            callback.cancel();
        }
    }
}
