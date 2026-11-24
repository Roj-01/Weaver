package net.weaver.api.game.client.gui;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.weaver.api.annotation.Internal;
import net.weaver.api.game.network.sync.ModSyncClient;

/**
 * Asks the player whether to download the mods and settings a server shares.
 *
 * <p>Shown while joining, in place of the connecting screen, which keeps ticking
 * the connection underneath. Lists every file with its size, says where the files
 * come from, and downloads nothing until the player presses Download.</p>
 */
@Internal
public final class ModSyncScreen extends Screen
{
    private static final int WHITE = 0xFFFFFFFF;
    private static final int GREY = 0xFFA0A0A0;
    private static final int GOLD = 0xFFFFD27F;
    private static final int GREEN = 0xFF55FF55;

    private final Screen previous;
    private final ModSyncClient.Job job;
    private Button download;
    private Button cancel;

    public ModSyncScreen(Screen previous, ModSyncClient.Job job)
    {
        super(Component.translatableWithFallback("weaver.sync.title", "This server uses mods you don't have"));
        this.previous = previous;
        this.job = job;
    }

    /** The screen this one covers. */
    public Screen previous()
    {
        return previous;
    }

    /** The sync this screen asks about. */
    public ModSyncClient.Job job()
    {
        return job;
    }

    @Override
    protected void init()
    {
        int y = height - 28;
        download = Button.builder(Component.translatableWithFallback("weaver.sync.download",
                        "Download (%s)", size(job.totalBytes())), button -> job.accept())
                .bounds(width / 2 - 154, y, 150, 20).build();
        cancel = Button.builder(Component.translatableWithFallback("weaver.sync.cancel", "Don't download"),
                        button -> onClose())
                .bounds(width / 2 + 4, y, 150, 20).build();
        addRenderableWidget(download);
        addRenderableWidget(cancel);
    }

    @Override
    public void tick()
    {
        if (previous != null)
        {
            previous.tick();
        }
        if (download != null)
        {
            download.active = job.state() == ModSyncClient.Job.State.OFFERED;
            cancel.active = job.state() == ModSyncClient.Job.State.OFFERED
                    || job.state() == ModSyncClient.Job.State.DOWNLOADING;
        }
    }

    @Override
    public boolean shouldCloseOnEsc()
    {
        return job.state() == ModSyncClient.Job.State.OFFERED
                || job.state() == ModSyncClient.Job.State.DOWNLOADING;
    }

    /** Declines the offer, or stops a download that is running (which installs nothing). */
    @Override
    public void onClose()
    {
        if (job.state() == ModSyncClient.Job.State.DOWNLOADING)
        {
            job.abort();
        }
        else
        {
            job.decline();
        }
    }

    @Override
    public boolean isPauseScreen()
    {
        return false;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
    {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int textWidth = Math.min(width - 40, 420);
        int left = (width - textWidth) / 2;
        graphics.centeredText(font, title, width / 2, 12, WHITE);
        int y = 28;
        Component intro = Component.translatableWithFallback("weaver.sync.intro",
                "%s shares these files. Weaver can download them over this connection, check each one "
                        + "against its SHA-256, and install them when you restart Minecraft.", job.server());
        y = wrapped(graphics, intro, left, y, textWidth, GREY);
        y += 6;
        List<ModSyncClient.Job.Line> lines = job.lines();
        int room = Math.max(1, (height - 120 - y) / 11);
        for (int i = 0; i < lines.size() && i < room; i++)
        {
            ModSyncClient.Job.Line line = lines.get(i);
            boolean last = i == room - 1 && lines.size() > room;
            String text = last ? "... " + (lines.size() - room + 1) + " more" : line.text();
            graphics.text(font, text, left + 6, y, WHITE);
            if (!last)
            {
                String size = size(line.size());
                graphics.text(font, size, left + textWidth - font.width(size), y, GREY);
            }
            y += 11;
        }
        y += 6;
        Component warning = Component.translatableWithFallback("weaver.sync.warning",
                "Mods are programs and can do anything on your computer. Download only from servers you trust. "
                        + "Replaced mods are moved to mods-disabled and changed settings are backed up.");
        y = wrapped(graphics, warning, left, y, textWidth, GOLD);
        if (job.state() == ModSyncClient.Job.State.DOWNLOADING || job.state() == ModSyncClient.Job.State.DONE)
        {
            int barY = height - 52;
            graphics.fill(left, barY, left + textWidth, barY + 6, 0xFF303030);
            graphics.fill(left, barY, left + (int) (textWidth * job.progress()), barY + 6, GREEN);
            String status = String.format(Locale.ROOT, "%d%%  %s", (int) (job.progress() * 100), job.current());
            graphics.centeredText(font, status, width / 2, barY - 11, WHITE);
        }
    }

    private int wrapped(GuiGraphicsExtractor graphics, Component text, int x, int y, int width, int color)
    {
        for (FormattedCharSequence line : font.split(text, width))
        {
            graphics.text(font, line, x, y, color);
            y += 10;
        }
        return y;
    }

    /** A byte count for people: {@code 812 KB}, {@code 3.4 MB}. */
    public static String size(long bytes)
    {
        if (bytes < 1024)
        {
            return bytes + " B";
        }
        if (bytes < 1024 * 1024)
        {
            return (bytes + 512) / 1024 + " KB";
        }
        return String.format(Locale.ROOT, "%.1f MB", bytes / (1024.0 * 1024.0));
    }
}
