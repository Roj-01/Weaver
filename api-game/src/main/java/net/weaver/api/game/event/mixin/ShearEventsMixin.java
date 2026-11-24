package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.golem.CopperGolem;
import net.minecraft.world.entity.animal.golem.SnowGolem;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.monster.cubemob.SulfurCube;
import net.minecraft.world.entity.monster.skeleton.Bogged;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.EntityShearEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Shearing: {@link EntityShearEvent} at the entry of every vanilla {@code Shearable#shear}. */
@Mixin({Sheep.class, MushroomCow.class, SnowGolem.class, Bogged.class, CopperGolem.class, SulfurCube.class})
public abstract class ShearEventsMixin {
    @Inject(method = "shear(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/sounds/SoundSource;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$shear(ServerLevel level, SoundSource source, ItemStack tool, CallbackInfo callback) {
        if (GameEvents.hasListeners(EntityShearEvent.class)
                && GameEvents.canceled(GameEvents.post(new EntityShearEvent((Entity) (Object) this, level, source,
                tool), level))) {
            callback.cancel();
        }
    }
}
