package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.CompassItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.player.LodestoneBindEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Binding a compass to a lodestone: {@link LodestoneBindEvent}; a canceled bind treats the block as no lodestone. */
@Mixin(CompassItem.class)
public abstract class LodestoneBindEventsMixin {
    @WrapOperation(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/BlockState;is(Ljava/lang/Object;)Z", ordinal = 0))
    private boolean weaver$bind(BlockState state, Object block, Operation<Boolean> original,
                                @Local(argsOnly = true) UseOnContext context) {
        if (!original.call(state, block)) {
            return false;
        }
        return context.getPlayer() == null || !GameEvents.hasListeners(LodestoneBindEvent.class)
                || !GameEvents.canceled(GameEvents.post(new LodestoneBindEvent(context.getLevel(),
                context.getClickedPos().immutable(), context.getPlayer(), context.getItemInHand()), context.getLevel()));
    }
}
