package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.ChangeOverTimeBlock;
import net.minecraft.world.level.block.WeatheringCopperBarsBlock;
import net.minecraft.world.level.block.WeatheringCopperBulbBlock;
import net.minecraft.world.level.block.WeatheringCopperChainBlock;
import net.minecraft.world.level.block.WeatheringCopperChestBlock;
import net.minecraft.world.level.block.WeatheringCopperDoorBlock;
import net.minecraft.world.level.block.WeatheringCopperFullBlock;
import net.minecraft.world.level.block.WeatheringCopperGolemStatueBlock;
import net.minecraft.world.level.block.WeatheringCopperGrateBlock;
import net.minecraft.world.level.block.WeatheringCopperSlabBlock;
import net.minecraft.world.level.block.WeatheringCopperStairBlock;
import net.minecraft.world.level.block.WeatheringCopperTrapDoorBlock;
import net.minecraft.world.level.block.WeatheringLanternBlock;
import net.minecraft.world.level.block.WeatheringLightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.game.event.block.BlockWeatheringEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Copper weathering: {@link BlockWeatheringEvent}. {@code ChangeOverTimeBlock#changeOverTime} is an
 * interface method, so the hook sits on the random tick of every vanilla block that calls it. With a
 * listener present the hook runs the same roll ({@code 0.05688889}) and next-state lookup itself, so
 * the event can see and change the new state; without one vanilla runs untouched.
 */
@Mixin({WeatheringCopperBarsBlock.class, WeatheringCopperBulbBlock.class, WeatheringCopperChainBlock.class,
        WeatheringCopperChestBlock.class, WeatheringCopperDoorBlock.class, WeatheringCopperFullBlock.class,
        WeatheringCopperGolemStatueBlock.class, WeatheringCopperGrateBlock.class, WeatheringCopperSlabBlock.class,
        WeatheringCopperStairBlock.class, WeatheringCopperTrapDoorBlock.class, WeatheringLanternBlock.class,
        WeatheringLightningRodBlock.class})
public abstract class CopperWeatheringEventsMixin {
    @Inject(method = "randomTick(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V",
            at = @At(value = "INVOKE",
                    target = "changeOverTime(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)V"),
            cancellable = true)
    private void weaver$changeOverTime(BlockState state, ServerLevel level, BlockPos pos, RandomSource random,
                                       CallbackInfo callback) {
        if (!GameEvents.hasListeners(BlockWeatheringEvent.class)) {
            return;
        }
        callback.cancel();
        if (random.nextFloat() >= 0.05688889F) {
            return;
        }
        ((ChangeOverTimeBlock<?>) (Object) this).getNextState(state, level, pos, random).ifPresent(next -> {
            BlockWeatheringEvent event = GameEvents.post(new BlockWeatheringEvent(level, pos.immutable(), state, next),
                    level);
            if (!GameEvents.canceled(event)) {
                level.setBlockAndUpdate(pos, event.newState());
            }
        });
    }
}
