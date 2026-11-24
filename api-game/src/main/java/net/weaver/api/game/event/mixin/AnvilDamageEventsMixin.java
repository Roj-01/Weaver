package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.AnvilDamageEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Anvils wearing out from use: {@link AnvilDamageEvent} {@code USE}; a canceled one keeps its state. */
@Mixin(AnvilMenu.class)
public abstract class AnvilDamageEventsMixin {
    @WrapOperation(method = "lambda$onTake$0(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/block/AnvilBlock;damage(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/state/BlockState;"))
    private static BlockState weaver$damage(BlockState state, Operation<BlockState> original,
                                            @Local(argsOnly = true) Player player, @Local(argsOnly = true) Level level,
                                            @Local(argsOnly = true) BlockPos pos) {
        BlockState damaged = original.call(state);
        if (!GameEvents.hasListeners(AnvilDamageEvent.class)) {
            return damaged;
        }
        AnvilDamageEvent event = GameEvents.post(new AnvilDamageEvent(level, pos.immutable(), state, damaged, player,
                AnvilDamageEvent.Cause.USE), level);
        return GameEvents.canceled(event) ? state : event.newState();
    }
}
