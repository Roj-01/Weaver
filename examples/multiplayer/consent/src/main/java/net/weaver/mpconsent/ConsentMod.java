package net.weaver.mpconsent;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.weaver.api.ModContext;
import net.weaver.api.WeaverMod;
import net.weaver.api.event.EventBus;
import net.weaver.api.game.client.gui.ModSyncScreen;
import net.weaver.api.game.event.client.ScreenInitEvent;

/**
 * Stands in for the player in the mod sync test: when the "this server uses mods
 * you don't have" screen opens, it presses Download or Don't download with the
 * Enter key, as a player would, according to {@code WEAVER_MP_SYNC_ANSWER}
 * ({@code accept} or {@code decline}). A client-only mod, so the server never
 * asks for it.
 */
public final class ConsentMod implements WeaverMod {
    @Override
    public void onInitialize(ModContext context) {
        String answer = System.getenv().getOrDefault("WEAVER_MP_SYNC_ANSWER", "accept");
        EventBus.GAME.addListener(ScreenInitEvent.class, event -> {
            if (event.phase() != ScreenInitEvent.Phase.POST || !(event.screen() instanceof ModSyncScreen screen)) {
                return;
            }
            System.out.println("MP SYNC SCREEN shown server=" + screen.job().server() + " files="
                    + screen.job().lines().size() + " bytes=" + screen.job().totalBytes() + " lines="
                    + screen.job().lines().stream().map(line -> line.text()).toList());
            String key = "accept".equals(answer) ? "weaver.sync.download" : "weaver.sync.cancel";
            // press on the next frame, after the screen is shown, the way a player would
            Minecraft.getInstance().execute(() -> {
                for (var child : screen.children()) {
                    if (child instanceof Button button && button.getMessage().getContents()
                            instanceof TranslatableContents contents && contents.getKey().equals(key)) {
                        System.out.println("MP SYNC ANSWER " + answer + " button=" + button.getMessage().getString());
                        button.keyPressed(new KeyEvent(40, 40, 0));
                        return;
                    }
                }
                System.out.println("MP SYNC ANSWER missing-button key=" + key);
            });
        });
    }
}
