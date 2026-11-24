package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.weaver.api.game.event.living.AnimalLoveEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Love mode: {@link AnimalLoveEvent}. */
@Mixin(Animal.class)
public abstract class AnimalLoveEventsMixin {
    @Inject(method = "setInLove(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"), cancellable = true)
    private void weaver$love(Player player, CallbackInfo callback) {
        Animal self = (Animal) (Object) this;
        if (GameEvents.hasListeners(AnimalLoveEvent.class)
                && GameEvents.canceled(GameEvents.post(new AnimalLoveEvent(self, player), self.level()))) {
            callback.cancel();
        }
    }
}
