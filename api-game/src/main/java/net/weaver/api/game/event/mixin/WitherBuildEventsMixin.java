package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WitherSkullBlock;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.GolemBuildEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Building the wither: {@link GolemBuildEvent} with the wither type; a canceled build finds no pattern. */
@Mixin(WitherSkullBlock.class)
public abstract class WitherBuildEventsMixin {
    @ModifyExpressionValue(method = "checkSpawn(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/entity/SkullBlockEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/pattern/BlockPattern;find(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;"))
    private static BlockPattern.BlockPatternMatch weaver$wither(BlockPattern.BlockPatternMatch match,
                                                                @Local(argsOnly = true) Level level,
                                                                @Local(argsOnly = true) BlockPos pos) {
        if (match == null || !GameEvents.hasListeners(GolemBuildEvent.class)) {
            return match;
        }
        return GameEvents.canceled(GameEvents.post(new GolemBuildEvent(level, pos.immutable(), EntityTypes.WITHER, match),
                level)) ? null : match;
    }
}
