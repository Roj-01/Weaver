package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.border.WorldBorder;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.support.WorldBorderOwner;
import net.weaver.api.game.event.world.WorldBorderChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** World border moves and resizes on a server level's border: {@link WorldBorderChangeEvent}. */
@Mixin(WorldBorder.class)
public abstract class WorldBorderEventsMixin implements WorldBorderOwner {
    @Unique
    private ServerLevel weaver$owner;

    @Override
    public ServerLevel weaver$level() {
        return weaver$owner;
    }

    @Override
    public void weaver$setLevel(ServerLevel level) {
        weaver$owner = level;
    }

    @Inject(method = "setCenter(DD)V", at = @At("HEAD"), cancellable = true)
    private void weaver$center(double x, double z, CallbackInfo callback) {
        WorldBorder self = (WorldBorder) (Object) this;
        if (weaver$canceled(WorldBorderChangeEvent.Kind.CENTER, x, z, self.getSize(), 0L)) {
            callback.cancel();
        }
    }

    @Inject(method = "setSize(D)V", at = @At("HEAD"), cancellable = true)
    private void weaver$size(double size, CallbackInfo callback) {
        WorldBorder self = (WorldBorder) (Object) this;
        if (weaver$canceled(WorldBorderChangeEvent.Kind.SIZE, self.getCenterX(), self.getCenterZ(), size, 0L)) {
            callback.cancel();
        }
    }

    @Inject(method = "lerpSizeBetween(DDJJ)V", at = @At("HEAD"), cancellable = true)
    private void weaver$lerp(double from, double to, long time, long gameTime, CallbackInfo callback) {
        WorldBorder self = (WorldBorder) (Object) this;
        if (weaver$canceled(WorldBorderChangeEvent.Kind.LERP, self.getCenterX(), self.getCenterZ(), to, time)) {
            callback.cancel();
        }
    }

    @Unique
    private boolean weaver$canceled(WorldBorderChangeEvent.Kind kind, double x, double z, double size, long time) {
        ServerLevel level = weaver$owner;
        return level != null && GameEvents.hasListeners(WorldBorderChangeEvent.class)
                && GameEvents.canceled(GameEvents.post(new WorldBorderChangeEvent(level, (WorldBorder) (Object) this, kind,
                x, z, size, time), level));
    }
}
