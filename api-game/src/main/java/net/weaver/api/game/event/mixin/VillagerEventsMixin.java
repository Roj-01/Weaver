package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerData;
import net.weaver.api.game.event.living.VillagerCareerChangeEvent;
import net.weaver.api.game.event.living.VillagerRestockEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Villagers: {@link VillagerCareerChangeEvent} when a villager in the world changes profession
 * (one not registered in its level yet is being loaded, spawned, bred or cured), and
 * {@link VillagerRestockEvent}.
 */
@Mixin(Villager.class)
public abstract class VillagerEventsMixin {
    @Inject(method = "setVillagerData(Lnet/minecraft/world/entity/npc/villager/VillagerData;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$career(VillagerData data, CallbackInfo callback) {
        Villager self = (Villager) (Object) this;
        if (!(self.level() instanceof ServerLevel level) || !GameEvents.hasListeners(VillagerCareerChangeEvent.class)) {
            return;
        }
        VillagerData current = self.getVillagerData();
        if (current == null || current.profession().equals(data.profession())
                || level.getEntity(self.getUUID()) != self) {
            return;
        }
        if (GameEvents.canceled(GameEvents.post(new VillagerCareerChangeEvent(self, current.profession(),
                data.profession()), level))) {
            callback.cancel();
        }
    }

    @Inject(method = "restock()V", at = @At("HEAD"), cancellable = true)
    private void weaver$restock(CallbackInfo callback) {
        Villager self = (Villager) (Object) this;
        if (GameEvents.hasListeners(VillagerRestockEvent.class)
                && GameEvents.canceled(GameEvents.post(new VillagerRestockEvent(self), self.level()))) {
            callback.cancel();
        }
    }
}
