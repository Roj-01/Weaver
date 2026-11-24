package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.HoneycombItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockWaxEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Waxing with honeycomb: {@link BlockWaxEvent}; a canceled wax leaves the block and the honeycomb alone. */
@Mixin(HoneycombItem.class)
public abstract class HoneycombItemEventsMixin {
    @ModifyExpressionValue(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/item/HoneycombItem;getWaxed(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/Optional;"))
    private Optional<BlockState> weaver$wax(Optional<BlockState> waxed, @Local(argsOnly = true) UseOnContext context) {
        if (waxed.isEmpty() || !GameEvents.hasListeners(BlockWaxEvent.class)) {
            return waxed;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockWaxEvent event = GameEvents.post(new BlockWaxEvent(level, pos.immutable(), context.getPlayer(),
                context.getItemInHand(), level.getBlockState(pos), waxed.get()), level);
        return GameEvents.canceled(event) ? Optional.empty() : Optional.of(event.waxedState());
    }
}
