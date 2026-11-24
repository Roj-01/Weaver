package net.weaver.api.game.event.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.ContainerLootFillEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Containers filled from loot tables: {@link ContainerLootFillEvent}. */
@Mixin(LootTable.class)
public abstract class LootFillEventsMixin {
    @Inject(method = "fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$fill(Container container, LootParams params, long seed, CallbackInfo callback) {
        if (GameEvents.hasListeners(ContainerLootFillEvent.class)
                && GameEvents.canceled(GameEvents.post(new ContainerLootFillEvent(container, (LootTable) (Object) this,
                params), params.getLevel()))) {
            callback.cancel();
        }
    }
}
