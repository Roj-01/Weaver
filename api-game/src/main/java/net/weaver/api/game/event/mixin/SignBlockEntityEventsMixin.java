package net.weaver.api.game.event.mixin;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.network.FilteredText;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.weaver.api.game.event.block.SignChangeEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sign editing: {@link SignChangeEvent} once the edit is allowed (same check as vanilla: not waxed,
 * and the player is the one who may edit). Changed lines re-run the update with the new text.
 */
@Mixin(SignBlockEntity.class)
public abstract class SignBlockEntityEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);

    @Shadow
    public abstract boolean isWaxed();

    @Shadow
    public abstract UUID getPlayerWhoMayEdit();

    @Shadow
    public abstract void updateSignText(Player player, SignTextSlot slot, List<FilteredText> lines);

    @Inject(method = "updateSignText(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/level/block/entity/SignTextSlot;Ljava/util/List;)V",
            at = @At("HEAD"), cancellable = true)
    private void weaver$change(Player player, SignTextSlot slot, List<FilteredText> lines, CallbackInfo callback) {
        if (weaver$reinvoking.get() || !GameEvents.hasListeners(SignChangeEvent.class)
                || isWaxed() || !player.getUUID().equals(getPlayerWhoMayEdit())) {
            return;
        }
        SignBlockEntity self = (SignBlockEntity) (Object) this;
        Level level = self.getLevel();
        List<String> raw = new ArrayList<>(lines.size());
        for (FilteredText line : lines) {
            raw.add(line == null ? "" : line.raw());
        }
        SignChangeEvent event = GameEvents.post(new SignChangeEvent(level, self.getBlockPos(), player,
                slot == SignTextSlot.FRONT, raw), level);
        if (GameEvents.canceled(event)) {
            callback.cancel();
            return;
        }
        if (!event.linesChanged()) {
            return;
        }
        List<FilteredText> replaced = new ArrayList<>(lines.size());
        for (int i = 0; i < lines.size(); i++) {
            String line = i < event.lines().size() ? event.lines().get(i) : null;
            replaced.add(FilteredText.passThrough(line == null ? "" : line));
        }
        callback.cancel();
        weaver$reinvoking.set(true);
        try {
            updateSignText(player, slot, replaced);
        } finally {
            weaver$reinvoking.set(false);
        }
    }
}
