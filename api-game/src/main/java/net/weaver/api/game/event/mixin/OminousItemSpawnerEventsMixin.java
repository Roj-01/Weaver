package net.weaver.api.game.event.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.OminousItemSpawner;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.OminousItemSpawnEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ominous item spawners letting go of their item: {@link OminousItemSpawnEvent}. */
@Mixin(OminousItemSpawner.class)
public abstract class OminousItemSpawnerEventsMixin {
    @Shadow
    public abstract ItemStack getItem();

    @Shadow
    private void setItem(ItemStack item) {
        throw new AssertionError();
    }

    @Inject(method = "spawnItem()V", at = @At("HEAD"), cancellable = true)
    private void weaver$spawnItem(CallbackInfo callback) {
        OminousItemSpawner self = (OminousItemSpawner) (Object) this;
        ItemStack item = getItem();
        if (item.isEmpty() || !(self.level() instanceof ServerLevel level)
                || !GameEvents.hasListeners(OminousItemSpawnEvent.class)) {
            return;
        }
        OminousItemSpawnEvent event = GameEvents.post(new OminousItemSpawnEvent(self, level, item.copy(),
                item.getItem() instanceof ProjectileItem), level);
        if (GameEvents.canceled(event)) {
            callback.cancel();
            return;
        }
        ItemStack changed = event.item();
        if (changed == null || changed.isEmpty()) {
            callback.cancel();
        } else if (!ItemStack.matches(changed, item)) {
            setItem(changed);
        }
    }
}
