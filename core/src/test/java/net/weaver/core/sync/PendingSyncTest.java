package net.weaver.core.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;
import net.weaver.api.network.ModSyncPlan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PendingSyncTest
{
    @TempDir
    Path root;
    Path mods;
    Path config;
    Path data;
    Path pending;
    final List<String> log = new ArrayList<>();

    @BeforeEach
    void folders() throws IOException
    {
        mods = Files.createDirectories(root.resolve("mods"));
        config = Files.createDirectories(root.resolve("config"));
        data = Files.createDirectories(root.resolve("data"));
        pending = Files.createDirectories(PendingSync.pendingDir(data));
    }

    private String stage(String content) throws Exception
    {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        String sha = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        Files.write(pending.resolve(sha + ".bin"), bytes);
        return sha;
    }

    private static String sha(String content) throws Exception
    {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(content.getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void nothingToDoWithoutAPlan()
    {
        PendingSync.Result result = PendingSync.apply(mods, config, data, log::add);
        assertFalse(result.applied());
        assertTrue(log.isEmpty());
    }

    @Test
    void installsModsAndConfigsAndSetsTheOldOnesAside() throws Exception
    {
        Files.writeString(mods.resolve("example-1.0.jar"), "old example");
        Files.writeString(mods.resolve("taken.jar"), "someone else's jar");
        Files.createDirectories(config.resolve("example"));
        Files.writeString(config.resolve("example/common.toml"), "old = true");
        String newExample = stage("new example");
        String library = stage("library");
        String common = stage("new = true");
        ModSyncPlan.write(pending.resolve(ModSyncPlan.FILE), "host:25565", List.of(
                new ModSyncPlan.Step(ModSyncPlan.Kind.DISABLE, sha("old example"), "example-1.0.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, newExample, "example-2.0.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, library, "taken.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.CONFIG, common, "example/common.toml")));

        PendingSync.Result result = PendingSync.apply(mods, config, data, log::add);

        assertTrue(result.applied(), log.toString());
        assertEquals(2, result.mods());
        assertEquals(1, result.configs());
        assertEquals(2, result.disabled());
        assertEquals("new example", Files.readString(mods.resolve("example-2.0.jar")));
        assertEquals("library", Files.readString(mods.resolve("taken.jar")));
        assertFalse(Files.exists(mods.resolve("example-1.0.jar")));
        Path disabled = root.resolve("mods-disabled");
        assertEquals("old example", Files.readString(disabled.resolve("example-1.0.jar")));
        assertEquals("someone else's jar", Files.readString(disabled.resolve("taken.jar")));
        assertEquals("new = true", Files.readString(config.resolve("example/common.toml")));
        try (Stream<Path> backups = Files.walk(data.resolve("sync/backup")))
        {
            assertTrue(backups.anyMatch(path -> path.endsWith("example/common.toml")));
        }
        assertFalse(Files.exists(pending.resolve(ModSyncPlan.FILE)));
        assertFalse(Files.exists(pending.resolve(newExample + ".bin")));
        assertTrue(log.get(0).startsWith("[weaver] MOD SYNC APPLIED server=host:25565 mods=2 configs=1 disabled=2"));
    }

    @Test
    void aCorruptStagedFileChangesNothing() throws Exception
    {
        Files.writeString(mods.resolve("example-1.0.jar"), "old example");
        String good = stage("good");
        String bad = stage("will be corrupted");
        Files.writeString(pending.resolve(bad + ".bin"), "tampered");
        ModSyncPlan.write(pending.resolve(ModSyncPlan.FILE), "host:1", List.of(
                new ModSyncPlan.Step(ModSyncPlan.Kind.DISABLE, sha("old example"), "example-1.0.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, good, "good.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, bad, "bad.jar")));

        PendingSync.Result result = PendingSync.apply(mods, config, data, log::add);

        assertFalse(result.applied());
        assertTrue(result.reason().contains("bad.jar"), result.reason());
        assertTrue(Files.exists(mods.resolve("example-1.0.jar")));
        assertFalse(Files.exists(mods.resolve("good.jar")));
        assertFalse(Files.exists(pending.resolve(ModSyncPlan.FILE)));
        assertTrue(Files.exists(pending.resolve("plan.failed")));
        assertTrue(log.get(0).startsWith("[weaver] MOD SYNC NOT APPLIED"));
    }

    @Test
    void aJarThePlayerChangedIsLeftAlone() throws Exception
    {
        Files.writeString(mods.resolve("example-1.0.jar"), "the player's own build");
        String update = stage("update");
        ModSyncPlan.write(pending.resolve(ModSyncPlan.FILE), "host:1", List.of(
                new ModSyncPlan.Step(ModSyncPlan.Kind.DISABLE, sha("old example"), "example-1.0.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, update, "example-2.0.jar")));

        PendingSync.Result result = PendingSync.apply(mods, config, data, log::add);

        assertTrue(result.applied());
        assertEquals(0, result.disabled());
        assertEquals("the player's own build", Files.readString(mods.resolve("example-1.0.jar")));
        assertTrue(log.get(0).contains("left-alone=[example-1.0.jar]"), log.get(0));
    }

    @Test
    void anUnreadablePlanIsSetAside() throws Exception
    {
        Files.writeString(pending.resolve(ModSyncPlan.FILE), ModSyncPlan.HEADER + "\nconfig " + sha("x")
                + " ../../mods/evil.jar\n");
        PendingSync.Result result = PendingSync.apply(mods, config, data, log::add);
        assertFalse(result.applied());
        assertTrue(Files.exists(pending.resolve("plan.failed")));
        try (Stream<Path> files = Files.list(mods))
        {
            assertEquals(0, files.count());
        }
    }
}
