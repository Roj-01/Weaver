package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockFormEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Concrete powder hardening: {@link BlockFormEvent} {@code CONCRETE_POWDER} where it lands, is placed or touches water. */
@Mixin(ConcretePowderBlock.class)
public abstract class ConcretePowderEventsMixin {
    @Shadow
    @Final
    private Block concrete;

    @WrapOperation(method = "onLand(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/entity/item/FallingBlockEntity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;setBlockAndUpdate(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
    private boolean weaver$land(Level level, BlockPos pos, BlockState hardened, Operation<Boolean> original) {
        BlockState formed = weaver$form(level, pos, level.getBlockState(pos), hardened);
        return formed != null && original.call(level, pos, formed);
    }

    @Inject(method = "getStateForPlacement(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("RETURN"), cancellable = true)
    private void weaver$place(BlockPlaceContext context, CallbackInfoReturnable<BlockState> callback) {
        BlockState result = callback.getReturnValue();
        if (result != null && result.is(concrete)) {
            BlockState formed = weaver$form(context.getLevel(), context.getClickedPos(),
                    ((Block) (Object) this).defaultBlockState(), result);
            callback.setReturnValue(formed != null ? formed : ((Block) (Object) this).defaultBlockState());
        }
    }

    @Inject(method = "updateShape(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/LevelReader;Lnet/minecraft/world/level/ScheduledTickAccess;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/util/RandomSource;)Lnet/minecraft/world/level/block/state/BlockState;",
            at = @At("RETURN"), cancellable = true)
    private void weaver$touch(BlockState state, LevelReader reader, ScheduledTickAccess ticks, BlockPos pos,
                              Direction direction, BlockPos neighborPos, BlockState neighbor, RandomSource random,
                              CallbackInfoReturnable<BlockState> callback) {
        BlockState result = callback.getReturnValue();
        if (result != null && result.is(concrete) && reader instanceof Level level) {
            BlockState formed = weaver$form(level, pos, state, result);
            callback.setReturnValue(formed != null ? formed : state);
        }
    }

    /** Posts the event; the state to use, or {@code null} when canceled. */
    @Unique
    private static BlockState weaver$form(Level level, BlockPos pos, BlockState state, BlockState hardened) {
        if (level.isClientSide() || !GameEvents.hasListeners(BlockFormEvent.class)) {
            return hardened;
        }
        BlockFormEvent event = GameEvents.post(new BlockFormEvent(level, pos.immutable(), state, hardened, null,
                BlockFormEvent.Cause.CONCRETE_POWDER), level);
        return GameEvents.canceled(event) ? null : event.newState();
    }
}
