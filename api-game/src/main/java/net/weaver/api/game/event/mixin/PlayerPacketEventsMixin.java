package net.weaver.api.game.event.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.FilteredText;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.weaver.api.game.event.player.BookEditEvent;
import net.weaver.api.game.event.player.PlayerToggleSneakEvent;
import net.weaver.api.game.event.player.PlayerToggleSprintEvent;
import net.weaver.api.game.event.support.GameEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Packet-driven player actions: {@link PlayerToggleSprintEvent}, {@link PlayerToggleSneakEvent} and
 * {@link BookEditEvent} (changed pages or title re-run the update with the new text).
 */
@Mixin(ServerGamePacketListenerImpl.class)
public abstract class PlayerPacketEventsMixin {
    @Unique
    private static final ThreadLocal<Boolean> weaver$reinvoking = ThreadLocal.withInitial(() -> false);

    @Shadow
    public ServerPlayer player;

    @Shadow
    private void updateBookContents(List<FilteredText> pages, int slot) {
        throw new AssertionError("shadow");
    }

    @Shadow
    private void signBook(FilteredText title, List<FilteredText> pages, int slot) {
        throw new AssertionError("shadow");
    }

    @WrapWithCondition(method = "handlePlayerCommand(Lnet/minecraft/network/protocol/game/ServerboundPlayerCommandPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setSprinting(Z)V"))
    private boolean weaver$sprint(ServerPlayer self, boolean sprinting) {
        return self.isSprinting() == sprinting || !GameEvents.hasListeners(PlayerToggleSprintEvent.class)
                || !GameEvents.canceled(GameEvents.post(new PlayerToggleSprintEvent(self, sprinting), self.level()));
    }

    @WrapWithCondition(method = "handlePlayerInput(Lnet/minecraft/network/protocol/game/ServerboundPlayerInputPacket;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;setShiftKeyDown(Z)V"))
    private boolean weaver$sneak(ServerPlayer self, boolean sneaking) {
        return self.isShiftKeyDown() == sneaking || !GameEvents.hasListeners(PlayerToggleSneakEvent.class)
                || !GameEvents.canceled(GameEvents.post(new PlayerToggleSneakEvent(self, sneaking), self.level()));
    }

    @Inject(method = "updateBookContents(Ljava/util/List;I)V", at = @At("HEAD"), cancellable = true)
    private void weaver$edit(List<FilteredText> pages, int slot, CallbackInfo callback) {
        BookEditEvent event = weaver$book(pages, slot, null, callback);
        if (event != null) {
            weaver$reinvoking.set(true);
            try {
                updateBookContents(weaver$pages(event), slot);
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }

    @Inject(method = "signBook(Lnet/minecraft/server/network/FilteredText;Ljava/util/List;I)V", at = @At("HEAD"),
            cancellable = true)
    private void weaver$sign(FilteredText title, List<FilteredText> pages, int slot, CallbackInfo callback) {
        BookEditEvent event = weaver$book(pages, slot, title, callback);
        if (event != null) {
            weaver$reinvoking.set(true);
            try {
                signBook(FilteredText.passThrough(event.title()), weaver$pages(event), slot);
            } finally {
                weaver$reinvoking.set(false);
            }
        }
    }

    /** Posts the event; returns it when the text changed (the caller re-runs), otherwise {@code null}. */
    @Unique
    private BookEditEvent weaver$book(List<FilteredText> pages, int slot, FilteredText title, CallbackInfo callback) {
        if (weaver$reinvoking.get() || player == null || !GameEvents.hasListeners(BookEditEvent.class)) {
            return null;
        }
        List<String> raw = new ArrayList<>(pages.size());
        for (FilteredText page : pages) {
            raw.add(page == null ? "" : page.raw());
        }
        String originalTitle = title == null ? null : title.raw();
        BookEditEvent event = GameEvents.post(new BookEditEvent(player, slot, new ArrayList<>(raw), originalTitle),
                player.level());
        if (GameEvents.canceled(event)) {
            callback.cancel();
            return null;
        }
        boolean changed = !raw.equals(event.pages())
                || (originalTitle != null && !originalTitle.equals(event.title()));
        if (!changed) {
            return null;
        }
        callback.cancel();
        return event;
    }

    @Unique
    private static List<FilteredText> weaver$pages(BookEditEvent event) {
        List<FilteredText> out = new ArrayList<>(event.pages().size());
        for (String page : event.pages()) {
            out.add(FilteredText.passThrough(page == null ? "" : page));
        }
        return out;
    }
}
