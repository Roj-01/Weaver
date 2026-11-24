package net.weaver.api.game.event.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.weaver.api.game.event.support.GameEvents;
import net.weaver.api.game.event.world.ItemFrameChangeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Item frames: {@link ItemFrameChangeEvent} before an item is put in or turned. */
@Mixin(ItemFrame.class)
public abstract class ItemFrameEventsMixin {
    private static final String INTERACT = "interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/InteractionResult;";

    @Inject(method = INTERACT, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/decoration/ItemFrame;setItem(Lnet/minecraft/world/item/ItemStack;)V"),
            cancellable = true)
    private void weaver$place(Player player, InteractionHand hand, Vec3 location,
                              CallbackInfoReturnable<InteractionResult> callback) {
        weaver$post(player, ItemFrameChangeEvent.Kind.PLACE, player.getItemInHand(hand), callback);
    }

    @Inject(method = INTERACT, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/decoration/ItemFrame;setRotation(I)V"),
            cancellable = true)
    private void weaver$rotate(Player player, InteractionHand hand, Vec3 location,
                               CallbackInfoReturnable<InteractionResult> callback) {
        weaver$post(player, ItemFrameChangeEvent.Kind.ROTATE, ((ItemFrame) (Object) this).getItem(), callback);
    }

    @Unique
    private void weaver$post(Player player, ItemFrameChangeEvent.Kind kind, ItemStack item,
                             CallbackInfoReturnable<InteractionResult> callback) {
        ItemFrame self = (ItemFrame) (Object) this;
        if (!self.level().isClientSide() && GameEvents.hasListeners(ItemFrameChangeEvent.class)
                && GameEvents.canceled(GameEvents.post(new ItemFrameChangeEvent(self, player, kind, item.copy()),
                self.level()))) {
            callback.setReturnValue(InteractionResult.PASS);
        }
    }
}
