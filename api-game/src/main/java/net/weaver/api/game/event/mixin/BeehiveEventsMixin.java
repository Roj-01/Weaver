package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.animal.bee.Bee;
import net.minecraft.world.level.block.entity.BeehiveBlockEntity;
import net.weaver.api.game.event.block.BeehiveEnterEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bees entering hives: {@link BeehiveEnterEvent}. */
@Mixin(BeehiveBlockEntity.class)
public abstract class BeehiveEventsMixin {
    @Inject(method = "addOccupant(Lnet/minecraft/world/entity/animal/bee/Bee;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$enter(Bee bee, CallbackInfo callback) {
        BeehiveBlockEntity self = (BeehiveBlockEntity) (Object) this;
        if (GameEvents.hasListeners(BeehiveEnterEvent.class)
                && GameEvents.canceled(GameEvents.post(new BeehiveEnterEvent(self, bee), bee.level()))) {
            callback.cancel();
        }
    }
}
