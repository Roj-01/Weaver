package net.weaver.api.profile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.weaver.api.event.Event;
import net.weaver.api.event.EventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

class ModProfilerTest
{
    static final class Ping extends Event
    {
    }

    @AfterEach
    void stop()
    {
        ModProfiler.stop();
    }

    @Test
    void listenerTimeGoesToTheListenersOwnerOnlyWhileActive()
    {
        EventBus bus = new EventBus("profiler-test");
        AtomicInteger calls = new AtomicInteger();
        bus.addListener(Ping.class, event -> {
            calls.incrementAndGet();
            long until = System.nanoTime() + 200_000;
            while (System.nanoTime() < until)
            {
                Thread.onSpinWait();
            }
        });
        ModProfiler.start();
        ModProfiler.stop();
        bus.post(new Ping());
        assertTrue(ModProfiler.rows().isEmpty(), "nothing is measured while no profile runs");

        ModProfiler.start();
        bus.post(new Ping());
        bus.post(new Ping());
        ModProfiler.stop();
        bus.post(new Ping());

        assertEquals(4, calls.get());
        List<ModProfiler.Row> rows = ModProfiler.rows();
        assertEquals(1, rows.size());
        // the listener is a lambda in this test, which lives in Weaver's own package
        assertEquals("weaver", rows.get(0).mod());
        assertTrue(rows.get(0).events() >= 400_000, "two calls of at least 0.2 ms: " + rows.get(0).events());
        assertEquals(0, rows.get(0).entities());
        assertTrue(ModProfiler.nested() >= 400_000);
    }

    @Test
    void ownersOfTheGameAndTheLoader()
    {
        assertEquals("minecraft", ModProfiler.ownerOf(String.class));
        assertEquals("weaver", ModProfiler.ownerOf(EventBus.class));
        assertEquals("minecraft", ModProfiler.ownerOf((Object) null));
    }

    @Test
    void rowsAreSortedByTotal()
    {
        ModProfiler.start();
        ModProfiler.add("small", ModProfiler.ENTITIES, 10);
        ModProfiler.add("big", ModProfiler.BLOCK_ENTITIES, 1_000);
        ModProfiler.add("big", ModProfiler.EVENTS, 5);
        ModProfiler.add("ignored", ModProfiler.EVENTS, 0);
        List<ModProfiler.Row> rows = ModProfiler.rows();
        assertEquals("big", rows.get(0).mod());
        assertEquals(1_005, rows.get(0).total());
        assertEquals("small", rows.get(1).mod());
        assertFalse(rows.stream().anyMatch(row -> row.mod().equals("ignored")));
    }
}
