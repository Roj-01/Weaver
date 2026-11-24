package net.weaver.api.game.event.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.LecternMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.weaver.api.game.event.block.LecternBookEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Taking the book off a lectern from its screen: {@link LecternBookEvent} {@code TAKE}. */
@Mixin(LecternMenu.class)
public abstract class LecternMenuEventsMixin {
    @Shadow
    @Final
    private Container lectern;

    @Inject(method = "clickMenuButton(Lnet/minecraft/world/entity/player/Player;I)Z",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;removeItemNoUpdate(I)Lnet/minecraft/world/item/ItemStack;"),
            cancellable = true)
    private void weaver$takeBook(Player player, int button, CallbackInfoReturnable<Boolean> callback) {
        if (!GameEvents.hasListeners(LecternBookEvent.class)) {
            return;
        }
        LecternBlockEntity owner = lectern instanceof LecternContainerAccessor accessor ? accessor.weaver$lectern() : null;
        BlockPos pos = owner != null ? owner.getBlockPos() : player.blockPosition();
        Level level = player.level();
        if (GameEvents.canceled(GameEvents.post(new LecternBookEvent(level, pos, player, lectern.getItem(0),
                LecternBookEvent.Kind.TAKE), level))) {
            callback.setReturnValue(false);
        }
    }
}
