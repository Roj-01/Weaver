package net.weaver.api.game.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import net.weaver.api.profile.ModProfiler;
import org.junit.jupiter.api.Test;

class WeaverCommandsTest
{
    @Test
    void reportShowsMsPerTickAndShare()
    {
        List<String> lines = WeaverCommands.report(List.of(
                new ModProfiler.Row("heavymod", 2_000_000, 38_000_000, 0),
                new ModProfiler.Row("minecraft", 0, 100_000_000, 20_000_000)), 20, 10.0, 1_000_000_000L);
        assertTrue(lines.get(0).startsWith("Weaver lag report: 20 ticks in 1.0 s, average tick 10.00 ms"), lines.get(0));
        assertEquals("heavymod: 2.000 ms (0.100 + 1.900 + 0.000), 20.0%", lines.get(2));
        assertEquals("minecraft: 6.000 ms (0.000 + 5.000 + 1.000), 60.0%", lines.get(3));
    }

    @Test
    void longReportsAreCut()
    {
        List<ModProfiler.Row> rows = new ArrayList<>();
        for (int i = 0; i < 20; i++)
        {
            rows.add(new ModProfiler.Row("mod" + i, 1_000_000L * (20 - i), 0, 0));
        }
        List<String> lines = WeaverCommands.report(rows, 1, 50.0, 50_000_000L);
        assertEquals(2 + 15 + 1, lines.size());
        assertEquals("... 5 more mods, each below 5.000 ms", lines.get(lines.size() - 1));
    }

    @Test
    void emptyReport()
    {
        List<String> lines = WeaverCommands.report(List.of(), 200, 3.0, 10_000_000_000L);
        assertEquals(2, lines.size());
    }
}
