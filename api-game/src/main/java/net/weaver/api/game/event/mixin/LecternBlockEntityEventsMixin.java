package net.weaver.api.game.event.mixin;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.weaver.api.game.event.block.LecternPageTurnEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Lectern page changes: {@link LecternPageTurnEvent}; a canceled turn keeps the page. */
@Mixin(LecternBlockEntity.class)
public abstract class LecternBlockEntityEventsMixin {
    @Shadow
    private int page;
    @Shadow
    private int pageCount;

    @ModifyVariable(method = "setPage(I)V", at = @At("HEAD"), argsOnly = true)
    private int weaver$setPage(int requested) {
        LecternBlockEntity self = (LecternBlockEntity) (Object) this;
        Level level = self.getLevel();
        if (level == null || !GameEvents.hasListeners(LecternPageTurnEvent.class)) {
            return requested;
        }
        int clamped = Mth.clamp(requested, 0, Math.max(0, pageCount - 1));
        if (clamped == page) {
            return requested;
        }
        LecternPageTurnEvent event = GameEvents.post(new LecternPageTurnEvent(level, self.getBlockPos(), page, clamped),
                level);
        return GameEvents.canceled(event) ? page : event.page();
    }
}
