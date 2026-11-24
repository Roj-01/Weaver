package net.weaver.api.game.event.support;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.SculkSpreader;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.SculkSpreadEvent;

/** Shared by the sculk spreading mixins: {@link SculkSpreadEvent} around the block change. */
public final class SculkEvents {
    private SculkEvents() {
    }

    /** Posts the event outside world generation, then sets the (possibly changed) state unless canceled. */
    public static boolean spread(LevelAccessor accessor, BlockPos pos, BlockState state, Operation<Boolean> original,
                                 SculkSpreader spreader, SculkSpreadEvent.Kind kind) {
        if (spreader.isWorldGeneration() || !(accessor instanceof Level level) || level.isClientSide()
                || !GameEvents.hasListeners(SculkSpreadEvent.class)) {
            return original.call(accessor, pos, state);
        }
        SculkSpreadEvent event = GameEvents.post(new SculkSpreadEvent(level, pos.immutable(), level.getBlockState(pos), state,
                kind), level);
        return !GameEvents.canceled(event) && original.call(accessor, pos, event.newState());
    }
}
