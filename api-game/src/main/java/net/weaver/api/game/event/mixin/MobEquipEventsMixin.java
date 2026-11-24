package net.weaver.api.game.event.mixin;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import net.weaver.api.game.event.living.MobEquipEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Players putting saddles, armor, carpets and harnesses on mobs: {@link MobEquipEvent}. */
@Mixin(Equippable.class)
public abstract class MobEquipEventsMixin {
    @Shadow
    public abstract EquipmentSlot slot();

    @Inject(method = "equipOnTarget(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void weaver$equip(Player player, LivingEntity mob, ItemStack stack, CallbackInfoReturnable<InteractionResult> callback) {
        EquipmentSlot slot = slot();
        if (player.level().isClientSide() || !GameEvents.hasListeners(MobEquipEvent.class)
                || !mob.isEquippableInSlot(stack, slot) || mob.hasItemInSlot(slot) || !mob.isAlive()) {
            return;
        }
        ItemStack item = stack.copyWithCount(1);
        if (GameEvents.canceled(GameEvents.post(new MobEquipEvent(player, mob, slot, item), player.level()))) {
            callback.setReturnValue(InteractionResult.PASS);
        }
    }
}
