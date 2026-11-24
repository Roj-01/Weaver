package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.WeatheringCopperGolemStatueBlock;
import net.minecraft.world.level.block.entity.CopperGolemStatueBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.weaver.api.game.event.living.CopperGolemStatueEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Statues brought back to life with an axe: {@link CopperGolemStatueEvent} ({@code REVIVE}). */
@Mixin(WeatheringCopperGolemStatueBlock.class)
public abstract class CopperGolemReviveEventsMixin {
    @Inject(method = "useItemOn(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void weaver$revive(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player,
            InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> callback) {
        if (!(level instanceof ServerLevel server) || !GameEvents.hasListeners(CopperGolemStatueEvent.class)
                || !stack.is(ItemTags.AXES)
                || ((WeatheringCopperGolemStatueBlock) (Object) this).getAge() != WeatheringCopper.WeatherState.UNAFFECTED
                || !(level.getBlockEntity(pos) instanceof CopperGolemStatueBlockEntity)) {
            return;
        }
        CopperGolemStatueEvent event = GameEvents.post(new CopperGolemStatueEvent(server, pos,
                CopperGolemStatueEvent.Kind.REVIVE, null, player), server);
        if (GameEvents.canceled(event)) {
            callback.setReturnValue(InteractionResult.PASS);
        }
    }
}
