package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.weaver.api.game.event.living.MobPickupItemEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Mobs picking up loot: {@link MobPickupItemEvent} at the {@code pickUpItem} call in {@code aiStep}
 * (the call site, so every subclass override is covered).
 */
@Mixin(Mob.class)
public abstract class MobPickupEventsMixin {
    @WrapWithCondition(method = "aiStep()V", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Mob;pickUpItem(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/item/ItemEntity;)V"))
    private boolean weaver$pickup(Mob self, ServerLevel level, ItemEntity item) {
        return !GameEvents.hasListeners(MobPickupItemEvent.class)
                || !GameEvents.canceled(GameEvents.post(new MobPickupItemEvent(self, item), level));
    }
}
