package net.weaver.api.game.event.player;

import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.weaver.api.event.Event;

/**
 * Fired when a player is about to save or sign a book and quill
 * ({@code ServerGamePacketListenerImpl#updateBookContents} and {@code #signBook}).
 * The pages and the title are editable. Cancelable: the book stays as it was.
 *
 * <p>Not a NeoForge event.</p>
 */
public final class BookEditEvent extends Event {
    private final ServerPlayer player;
    private final int slot;
    private final List<String> pages;
    private String title;

    public BookEditEvent(ServerPlayer player, int slot, List<String> pages, String title) {
        super(true);
        this.player = player;
        this.slot = slot;
        this.pages = pages;
        this.title = title;
    }

    public ServerPlayer player() {
        return player;
    }

    /** The inventory slot of the book. */
    public int slot() {
        return slot;
    }

    /** The pages, editable. */
    public List<String> pages() {
        return pages;
    }

    /** The title when signing, otherwise {@code null}. */
    public String title() {
        return title;
    }

    /** Whether the player is signing the book. */
    public boolean signing() {
        return title != null;
    }

    /** Changes the title of a book being signed; ignored when not signing or {@code null}. */
    public void setTitle(String title) {
        if (this.title != null && title != null) {
            this.title = title;
        }
    }
}
