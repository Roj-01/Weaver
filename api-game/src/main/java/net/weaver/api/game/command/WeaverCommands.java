package net.weaver.api.game.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.List;
import java.util.Locale;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.weaver.api.annotation.Internal;
import net.weaver.api.event.EventBus;
import net.weaver.api.event.events.CommandRegisterEvent;
import net.weaver.api.event.events.ServerTickEvent;
import net.weaver.api.profile.ModProfiler;

/**
 * The loader's own server commands, for operators:
 * <ul>
 *   <li>{@code /weaver lag [seconds]}: profiles every mod for a few seconds (10 by default, 1 to
 *       120) and prints which mods cost the most of each tick: their event listeners, their
 *       entities and their block entities;</li>
 *   <li>{@code /weaver lag stop}: ends a running profile early and prints it.</li>
 * </ul>
 * The report also goes to the server log as {@code [weaver] LAG} lines.
 */
@Internal
public final class WeaverCommands
{
    private static volatile boolean installed;
    private static volatile CommandSourceStack requester;
    private static volatile MinecraftServer profiled;
    private static volatile int startTick;
    private static volatile int endTick;

    private WeaverCommands()
    {
    }

    /** Registers the commands with every command dispatcher the server builds. */
    public static synchronized void install()
    {
        if (installed)
        {
            return;
        }
        installed = true;
        EventBus.GAME.addListener(CommandRegisterEvent.class, WeaverCommands::register);
        EventBus.GAME.addListener(ServerTickEvent.Post.class, event -> tick());
    }

    @SuppressWarnings("unchecked")
    private static void register(CommandRegisterEvent event)
    {
        if (!(event.dispatcher() instanceof CommandDispatcher<?> raw))
        {
            return;
        }
        CommandDispatcher<CommandSourceStack> dispatcher = (CommandDispatcher<CommandSourceStack>) raw;
        dispatcher.register(Commands.literal("weaver")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("lag")
                        .executes(context -> start(context.getSource(), 10))
                        .then(Commands.literal("stop").executes(context -> stop(context.getSource())))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(1, 120))
                                .executes(context -> start(context.getSource(),
                                        IntegerArgumentType.getInteger(context, "seconds"))))));
    }

    private static int start(CommandSourceStack source, int seconds)
    {
        if (ModProfiler.active)
        {
            source.sendFailure(Component.literal("A Weaver lag profile is already running; /weaver lag stop ends it."));
            return 0;
        }
        MinecraftServer server = source.getServer();
        requester = source;
        profiled = server;
        startTick = server.getTickCount();
        endTick = startTick + seconds * 20;
        ModProfiler.start();
        source.sendSuccess(() -> Component.literal("Weaver is profiling every mod for " + seconds
                + " s (" + seconds * 20 + " ticks)..."), true);
        return 1;
    }

    private static int stop(CommandSourceStack source)
    {
        if (!ModProfiler.active)
        {
            source.sendFailure(Component.literal("No Weaver lag profile is running."));
            return 0;
        }
        finish(source.getServer());
        return 1;
    }

    private static void tick()
    {
        MinecraftServer server = profiled;
        if (ModProfiler.active && server != null && server.getTickCount() >= endTick)
        {
            finish(server);
        }
    }

    private static synchronized void finish(MinecraftServer server)
    {
        if (!ModProfiler.active)
        {
            return;
        }
        ModProfiler.stop();
        int ticks = Math.max(1, server.getTickCount() - startTick);
        double averageTick = server.getAverageTickTimeNanos() / 1_000_000.0;
        List<String> lines = report(ModProfiler.rows(), ticks, averageTick, ModProfiler.elapsedNanos());
        CommandSourceStack source = requester;
        for (String line : lines)
        {
            System.out.println("[weaver] LAG " + line);
            if (source != null)
            {
                source.sendSuccess(() -> Component.literal(line), false);
            }
        }
        requester = null;
        profiled = null;
    }

    /** The report: a header, then one line per mod, the costliest first (at most 15). */
    public static List<String> report(List<ModProfiler.Row> rows, int ticks, double averageTickMs, long elapsedNanos)
    {
        List<String> out = new java.util.ArrayList<>();
        out.add(String.format(Locale.ROOT, "Weaver lag report: %d ticks in %.1f s, average tick %.2f ms (of 50)",
                ticks, elapsedNanos / 1e9, averageTickMs));
        if (rows.isEmpty())
        {
            out.add("Nothing measured (no events, entities or block entities ticked).");
            return out;
        }
        out.add("mod: ms per tick (events + entities + block entities), share of the average tick");
        int shown = 0;
        for (ModProfiler.Row row : rows)
        {
            if (shown++ == 15)
            {
                out.add(String.format(Locale.ROOT, "... %d more mods, each below %.3f ms", rows.size() - 15,
                        perTick(row.total(), ticks)));
                break;
            }
            double total = perTick(row.total(), ticks);
            out.add(String.format(Locale.ROOT, "%s: %.3f ms (%.3f + %.3f + %.3f), %.1f%%", row.mod(), total,
                    perTick(row.events(), ticks), perTick(row.entities(), ticks),
                    perTick(row.blockEntities(), ticks), averageTickMs <= 0 ? 0 : 100 * total / averageTickMs));
        }
        return out;
    }

    private static double perTick(long nanos, int ticks)
    {
        return nanos / 1_000_000.0 / ticks;
    }
}
