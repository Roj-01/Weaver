package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CarvedPumpkinBlock;
import net.minecraft.world.level.block.state.pattern.BlockPattern;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.GolemBuildEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Building golems from a carved pumpkin: {@link GolemBuildEvent}; a canceled build finds no pattern. */
@Mixin(CarvedPumpkinBlock.class)
public abstract class GolemBuildEventsMixin {
    @ModifyExpressionValue(method = "trySpawnGolem(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/pattern/BlockPattern;find(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;",
                    ordinal = 0))
    private BlockPattern.BlockPatternMatch weaver$snowGolem(BlockPattern.BlockPatternMatch match,
                                                            @Local(argsOnly = true) Level level,
                                                            @Local(argsOnly = true) BlockPos pos) {
        return weaver$build(match, level, pos, EntityTypes.SNOW_GOLEM);
    }

    @ModifyExpressionValue(method = "trySpawnGolem(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/pattern/BlockPattern;find(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;",
                    ordinal = 1))
    private BlockPattern.BlockPatternMatch weaver$ironGolem(BlockPattern.BlockPatternMatch match,
                                                            @Local(argsOnly = true) Level level,
                                                            @Local(argsOnly = true) BlockPos pos) {
        return weaver$build(match, level, pos, EntityTypes.IRON_GOLEM);
    }

    @ModifyExpressionValue(method = "trySpawnGolem(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/state/pattern/BlockPattern;find(Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/pattern/BlockPattern$BlockPatternMatch;",
                    ordinal = 2))
    private BlockPattern.BlockPatternMatch weaver$copperGolem(BlockPattern.BlockPatternMatch match,
                                                              @Local(argsOnly = true) Level level,
                                                              @Local(argsOnly = true) BlockPos pos) {
        return weaver$build(match, level, pos, EntityTypes.COPPER_GOLEM);
    }

    @Unique
    private static BlockPattern.BlockPatternMatch weaver$build(BlockPattern.BlockPatternMatch match, Level level,
                                                               BlockPos pos, EntityType<?> type) {
        if (match == null || !GameEvents.hasListeners(GolemBuildEvent.class)) {
            return match;
        }
        return GameEvents.canceled(GameEvents.post(new GolemBuildEvent(level, pos.immutable(), type, match), level))
                ? null : match;
    }
}
