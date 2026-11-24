package net.weaver.api.game.event.mixin;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.sheep.Sheep;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.weaver.api.game.event.living.SheepDyeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Dyeing sheep: {@link SheepDyeEvent} before {@code setColor} (cancel) and at its argument (color). */
@Mixin(DyeItem.class)
public abstract class SheepDyeEventsMixin {
    @Unique
    private static final ThreadLocal<SheepDyeEvent> weaver$event = new ThreadLocal<>();
    private static final String INTERACT = "interactLivingEntity(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;";
    private static final String SET_COLOR = "Lnet/minecraft/world/entity/animal/sheep/Sheep;setColor(Lnet/minecraft/world/item/DyeColor;)V";

    @Inject(method = INTERACT, at = @At(value = "INVOKE", target = SET_COLOR), cancellable = true)
    private void weaver$dye(ItemStack stack, Player player, LivingEntity target, InteractionHand hand,
                            CallbackInfoReturnable<InteractionResult> callback) {
        weaver$event.remove();
        if (!(target instanceof Sheep sheep) || !GameEvents.hasListeners(SheepDyeEvent.class)) {
            return;
        }
        DyeColor color = stack.get(net.minecraft.core.component.DataComponents.DYE);
        if (color == null) {
            return;
        }
        SheepDyeEvent event = GameEvents.post(new SheepDyeEvent(sheep, player, color), sheep.level());
        if (GameEvents.canceled(event)) {
            callback.setReturnValue(InteractionResult.PASS);
            return;
        }
        weaver$event.set(event);
    }

    @ModifyArg(method = INTERACT, at = @At(value = "INVOKE", target = SET_COLOR))
    private DyeColor weaver$color(DyeColor color) {
        SheepDyeEvent event = weaver$event.get();
        weaver$event.remove();
        return event == null ? color : event.color();
    }
}
