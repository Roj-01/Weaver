package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownLingeringPotion;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.LingeringPotionEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Lingering potions: {@link LingeringPotionEvent} before the cloud is added. */
@Mixin(ThrownLingeringPotion.class)
public abstract class LingeringPotionEventsMixin {
    @WrapOperation(method = "onHitAsPotion(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/phys/HitResult;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean weaver$cloud(ServerLevel level, Entity entity, Operation<Boolean> original) {
        if (entity instanceof AreaEffectCloud cloud && GameEvents.hasListeners(LingeringPotionEvent.class)
                && GameEvents.canceled(GameEvents.post(new LingeringPotionEvent((AbstractThrownPotion) (Object) this,
                cloud), level))) {
            return false;
        }
        return original.call(level, entity);
    }
}
