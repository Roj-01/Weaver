package net.weaver.api.game.event.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.behavior.TransportItemsBetweenContainers;
import net.weaver.api.game.event.living.MobItemTransportEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Copper golems sorting items: {@link MobItemTransportEvent}; a canceled move makes the mob look elsewhere. */
@Mixin(TransportItemsBetweenContainers.class)
public abstract class MobItemTransportEventsMixin {
    @Shadow
    protected abstract void stopTargetingCurrentTarget(PathfinderMob mob);

    @Inject(method = "pickUpItems(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/world/Container;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$pickUp(PathfinderMob mob, Container container, CallbackInfo callback) {
        weaver$move(mob, container, MobItemTransportEvent.Kind.PICK_UP, callback);
    }

    @Inject(method = "putDownItem(Lnet/minecraft/world/entity/PathfinderMob;Lnet/minecraft/world/Container;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$putDown(PathfinderMob mob, Container container, CallbackInfo callback) {
        weaver$move(mob, container, MobItemTransportEvent.Kind.PUT_DOWN, callback);
    }

    @Unique
    private void weaver$move(PathfinderMob mob, Container container, MobItemTransportEvent.Kind kind,
                             CallbackInfo callback) {
        if (GameEvents.hasListeners(MobItemTransportEvent.class)
                && GameEvents.canceled(GameEvents.post(new MobItemTransportEvent(mob, container, kind), mob.level()))) {
            stopTargetingCurrentTarget(mob);
            callback.cancel();
        }
    }
}
