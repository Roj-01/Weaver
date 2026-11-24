package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.EnderEyeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.EndPortalCreateEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** End portals opening: {@link EndPortalCreateEvent}; a canceled one finds no complete frame. */
@Mixin(EnderEyeItem.class)
public abstract class EndPortalCreateEventsMixin {
    @ModifyExpressionValue(method = "useOn(Lnet/minecraft/world/item/context/UseOnContext;)Lnet/minecraft/world/InteractionResult;",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/pattern/BlockPattern;find(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;"))
    private BlockPattern.BlockPatternMatch weaver$portal(BlockPattern.BlockPatternMatch frame,
                                                         @Local(argsOnly = true) UseOnContext context) {
        if (frame == null || !GameEvents.hasListeners(EndPortalCreateEvent.class)) {
            return frame;
        }
        return GameEvents.canceled(GameEvents.post(new EndPortalCreateEvent(context.getLevel(),
                context.getClickedPos().immutable(), context.getPlayer(), frame), context.getLevel())) ? null : frame;
    }
}
