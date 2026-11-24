package net.weaver.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.weaver.api.ModBlame;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SafeModeTest
{
    @TempDir
    Path root;

    @Test
    void aModThatCrashedTheLastStartIsLeftOutUntilItsJarChanges() throws Exception
    {
        Path data = root.resolve("data");
        Path jar = Files.writeString(root.resolve("crashy.jar"), "crashy 1.0");
        List<String> log = new ArrayList<>();

        // boot 1: starts, then crashes with crashy blamed
        assertTrue(SafeMode.beforeDiscovery(data, log::add).isEmpty());
        Path dir = data.resolve(ModBlame.SAFE_MODE_DIR);
        assertTrue(Files.exists(dir.resolve(ModBlame.BOOTING)));
        Files.writeString(dir.resolve(ModBlame.SUSPECT), "mod=crashy\nversion=1.0\nsha256=" + SafeMode.sha256(jar)
                + "\nreason=boom\nat=crashy.Main.init\n");

        // boot 2: crashy is skipped
        Map<String, SafeMode.Skip> skipped = SafeMode.beforeDiscovery(data, log::add);
        assertEquals(1, skipped.size());
        assertTrue(SafeMode.skips(skipped, "crashy", jar, data, log::add));
        assertFalse(SafeMode.skips(skipped, "other", jar, data, log::add));
        assertFalse(Files.exists(dir.resolve(ModBlame.SUSPECT)));
        SafeMode.bootComplete(data);
        assertFalse(Files.exists(dir.resolve(ModBlame.BOOTING)));

        // boot 3: still skipped (no new crash needed)
        skipped = SafeMode.beforeDiscovery(data, log::add);
        assertTrue(SafeMode.skips(skipped, "crashy", jar, data, log::add));

        // the mod is updated: it is loaded again and forgotten
        Files.writeString(jar, "crashy 1.1");
        assertFalse(SafeMode.skips(skipped, "crashy", jar, data, log::add));
        assertTrue(SafeMode.read(dir.resolve(SafeMode.SKIPPED), log::add).isEmpty());
        assertTrue(log.stream().anyMatch(line -> line.contains("SAFE MODE re-enabled mod=crashy")));
    }

    @Test
    void aSuspectFromABootThatCompletedIsNotACrashLoop() throws Exception
    {
        Path data = root.resolve("data");
        Path jar = Files.writeString(root.resolve("crashy.jar"), "crashy");
        List<String> log = new ArrayList<>();
        SafeMode.beforeDiscovery(data, log::add);
        SafeMode.bootComplete(data);
        Path dir = data.resolve(ModBlame.SAFE_MODE_DIR);
        Files.writeString(dir.resolve(ModBlame.SUSPECT), "mod=crashy\nsha256=" + SafeMode.sha256(jar) + "\n");
        assertTrue(SafeMode.beforeDiscovery(data, log::add).isEmpty());
    }

    @Test
    void offMeansOff() throws Exception
    {
        Path data = root.resolve("data");
        System.setProperty(SafeMode.PROPERTY, "off");
        try
        {
            assertTrue(SafeMode.beforeDiscovery(data, line -> { }).isEmpty());
            assertFalse(Files.exists(data.resolve(ModBlame.SAFE_MODE_DIR).resolve(ModBlame.BOOTING)));
        }
        finally
        {
            System.clearProperty(SafeMode.PROPERTY);
        }
    }
}
