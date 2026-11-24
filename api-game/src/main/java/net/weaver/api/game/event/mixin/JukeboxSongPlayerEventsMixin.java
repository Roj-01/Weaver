package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.JukeboxSongPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.weaver.api.event.Event;
import net.weaver.api.event.LogicalSide;
import net.weaver.api.game.event.block.JukeboxPlayEvent;
import net.weaver.api.game.event.block.JukeboxStopEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Jukebox songs: {@link JukeboxPlayEvent} before one starts, {@link JukeboxStopEvent} when one stops. */
@Mixin(JukeboxSongPlayer.class)
public abstract class JukeboxSongPlayerEventsMixin {
    @Shadow
    private Holder<JukeboxSong> song;
    @Shadow
    @Final
    private BlockPos blockPos;

    @Inject(method = "play(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/core/Holder;)V", at = @At("HEAD"),
            cancellable = true)
    private void weaver$play(LevelAccessor level, Holder<JukeboxSong> next, CallbackInfo callback) {
        if (GameEvents.hasListeners(JukeboxPlayEvent.class)
                && GameEvents.canceled(weaver$post(new JukeboxPlayEvent(level, blockPos, next), level))) {
            callback.cancel();
        }
    }

    @Inject(method = "stop(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/level/block/state/BlockState;)V",
            at = @At("HEAD"))
    private void weaver$stop(LevelAccessor level, BlockState state, CallbackInfo callback) {
        if (song != null && GameEvents.hasListeners(JukeboxStopEvent.class)) {
            weaver$post(new JukeboxStopEvent(level, blockPos, song), level);
        }
    }

    @Unique
    private static <E extends Event> E weaver$post(E event, LevelAccessor level) {
        return level instanceof Level real ? GameEvents.post(event, real)
                : GameEvents.post(event, level.isClientSide() ? LogicalSide.CLIENT : LogicalSide.SERVER);
    }
}
