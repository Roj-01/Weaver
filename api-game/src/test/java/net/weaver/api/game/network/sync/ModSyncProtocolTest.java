package net.weaver.api.game.network.sync;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.weaver.api.network.ModSyncPlan;
import org.junit.jupiter.api.Test;

class ModSyncProtocolTest
{
    private static final String SHA = "0123456789abcdef".repeat(4);

    @Test
    void roundTripsEveryMessage()
    {
        assertEquals(ModSyncProtocol.LIST, ModSyncProtocol.read(ModSyncProtocol.list()).type());
        List<ModSyncProtocol.Entry> entries = List.of(
                new ModSyncProtocol.Entry(ModSyncProtocol.Kind.MOD, "examplemod", "1.2.0", "examplemod-1.2.0.jar",
                        12345, SHA),
                new ModSyncProtocol.Entry(ModSyncProtocol.Kind.EXTRA_MOD, "", "", "library.jar", 7, SHA),
                new ModSyncProtocol.Entry(ModSyncProtocol.Kind.CONFIG, "", "", "examplemod/common.toml", 0, SHA));
        ModSyncProtocol.Message offer = ModSyncProtocol.read(ModSyncProtocol.offer(entries));
        assertEquals(ModSyncProtocol.OFFER, offer.type());
        assertEquals(entries, offer.entries());
        ModSyncProtocol.Message fetch = ModSyncProtocol.read(ModSyncProtocol.fetch(SHA, 262144));
        assertEquals(SHA, fetch.sha256());
        assertEquals(262144, fetch.offset());
        byte[] data = {1, 2, 3, 4, 5};
        ModSyncProtocol.Message chunk = ModSyncProtocol.read(ModSyncProtocol.chunk(SHA, 10, 15, data, 5));
        assertEquals(10, chunk.offset());
        assertEquals(15, chunk.total());
        assertArrayEquals(data, chunk.data());
        assertEquals("nope", ModSyncProtocol.read(ModSyncProtocol.error("nope")).reason());
    }

    @Test
    void aFullChunkFitsThePayload()
    {
        byte[] data = new byte[ModSyncProtocol.CHUNK_BYTES];
        byte[] body = ModSyncProtocol.chunk(SHA, 0, data.length, data, data.length);
        assertTrue(body.length <= ModSyncPayload.MAX_BODY, "chunk body " + body.length);
        new ModSyncPayload(body);
    }

    @Test
    void rejectsMalformedBodies()
    {
        byte[] fetch = ModSyncProtocol.fetch(SHA, 0);
        assertThrows(IllegalArgumentException.class, () -> ModSyncProtocol.read(Arrays.copyOf(fetch, fetch.length + 1)));
        assertThrows(IllegalArgumentException.class, () -> ModSyncProtocol.read(Arrays.copyOf(fetch, fetch.length - 1)));
        assertThrows(IllegalArgumentException.class, () -> ModSyncProtocol.read(new byte[0]));
        assertThrows(IllegalArgumentException.class, () -> ModSyncProtocol.read(new byte[] {99, 0, 0, 0, 1}));
        assertThrows(IllegalArgumentException.class, () -> ModSyncProtocol.fetch("ABC", 0));
        assertThrows(IllegalArgumentException.class, () -> new ModSyncProtocol.Entry(ModSyncProtocol.Kind.MOD,
                "x", "1", "../x.jar", 1, SHA));
        assertThrows(IllegalArgumentException.class, () -> new ModSyncProtocol.Entry(ModSyncProtocol.Kind.CONFIG,
                "", "", "/etc/passwd", 1, SHA));
        List<ModSyncProtocol.Entry> many = new ArrayList<>();
        for (int i = 0; i <= ModSyncProtocol.MAX_ENTRIES; i++)
        {
            many.add(new ModSyncProtocol.Entry(ModSyncProtocol.Kind.EXTRA_MOD, "", "", "m" + i + ".jar", 1, SHA));
        }
        assertThrows(IllegalArgumentException.class, () -> ModSyncProtocol.offer(many));
    }

    @Test
    void serverJarNamesAreSafeForEveryClient()
    {
        assertEquals("Example_Mod__1.0_.jar", ModSyncServer.jarName("Example Mod (1.0).jar"));
        assertEquals("mod.hidden.jar", ModSyncServer.jarName(".hidden.jar"));
        assertTrue(ModSyncPlan.isJarName(ModSyncServer.jarName("\u00e9t\u00e9 \u2603.jar")));
        assertTrue(ModSyncPlan.isJarName(ModSyncServer.jarName("x".repeat(300) + ".jar")));
        assertEquals("plain-1.0.jar", ModSyncServer.jarName("plain-1.0.jar"));
    }
}
