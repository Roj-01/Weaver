package net.weaver.api.game.event.mixin;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Instrument;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.weaver.api.game.event.player.InstrumentPlayEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Players playing goat horns and other instruments: {@link InstrumentPlayEvent}. */
@Mixin(InstrumentItem.class)
public abstract class InstrumentEventsMixin {
    @Shadow
    private static Optional<Holder<Instrument>> getInstrument(ItemStack stack) {
        throw new AssertionError();
    }

    @Inject(method = "use(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;",
            at = @At("HEAD"), cancellable = true)
    private void weaver$play(Level level, Player player, InteractionHand hand,
            CallbackInfoReturnable<InteractionResult> callback) {
        if (level.isClientSide() || !GameEvents.hasListeners(InstrumentPlayEvent.class)) {
            return;
        }
        ItemStack stack = player.getItemInHand(hand);
        Optional<Holder<Instrument>> instrument = getInstrument(stack);
        if (instrument.isEmpty()) {
            return;
        }
        if (GameEvents.canceled(GameEvents.post(new InstrumentPlayEvent(player, stack.copy(), instrument.get()), level))) {
            callback.setReturnValue(InteractionResult.FAIL);
        }
    }
}
