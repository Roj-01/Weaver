package net.weaver.api.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ModSyncPlanTest
{
    private static final String A = "a".repeat(64);
    private static final String B = "0123456789abcdef".repeat(4);

    @TempDir
    Path dir;

    @Test
    void writesAndReadsBack() throws IOException
    {
        Path file = dir.resolve("pending").resolve(ModSyncPlan.FILE);
        List<ModSyncPlan.Step> steps = List.of(
                new ModSyncPlan.Step(ModSyncPlan.Kind.DISABLE, A, "old-1.0.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, B, "new-2.0.jar"),
                new ModSyncPlan.Step(ModSyncPlan.Kind.CONFIG, B, "examplemod/client.toml"));
        ModSyncPlan.write(file, "play.example.net:25565", steps);
        ModSyncPlan.Read read = ModSyncPlan.read(file);
        assertEquals("play.example.net:25565", read.server());
        assertEquals(steps, read.steps());
        assertTrue(Files.readString(file).startsWith(ModSyncPlan.HEADER + "\n"));
    }

    @Test
    void rejectsUnsafeNames()
    {
        assertFalse(ModSyncPlan.isJarName("../evil.jar"));
        assertFalse(ModSyncPlan.isJarName("dir/evil.jar"));
        assertFalse(ModSyncPlan.isJarName("evil.exe"));
        assertFalse(ModSyncPlan.isJarName(".hidden.jar"));
        assertFalse(ModSyncPlan.isJarName("a\\b.jar"));
        assertTrue(ModSyncPlan.isJarName("Example_Mod-1.2+mc26.3.jar"));
        assertFalse(ModSyncPlan.isConfigPath("../options.txt"));
        assertFalse(ModSyncPlan.isConfigPath("/etc/passwd"));
        assertFalse(ModSyncPlan.isConfigPath("a//b.toml"));
        assertFalse(ModSyncPlan.isConfigPath("C:/x.toml"));
        assertFalse(ModSyncPlan.isConfigPath("a/./b.toml"));
        assertFalse(ModSyncPlan.isConfigPath(""));
        assertTrue(ModSyncPlan.isConfigPath("examplemod/sub/client.toml"));
        assertFalse(ModSyncPlan.isSha256(A.toUpperCase()));
        assertFalse(ModSyncPlan.isSha256(A.substring(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new ModSyncPlan.Step(ModSyncPlan.Kind.MOD, A, "examplemod/client.toml"));
        assertThrows(IllegalArgumentException.class,
                () -> new ModSyncPlan.Step(ModSyncPlan.Kind.CONFIG, A, "../../mods/x.jar"));
    }

    @Test
    void rejectsAWholePlanWithOneBadLine() throws IOException
    {
        Path file = dir.resolve(ModSyncPlan.FILE);
        Files.writeString(file, ModSyncPlan.HEADER + "\nserver x:1\nmod " + A + " fine.jar\nconfig " + B
                + " ../escape.toml\n", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> ModSyncPlan.read(file));
        Files.writeString(file, "something else\nmod " + A + " fine.jar\n", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> ModSyncPlan.read(file));
        Files.writeString(file, ModSyncPlan.HEADER + "\nrun " + A + " fine.jar\n", StandardCharsets.UTF_8);
        assertThrows(IOException.class, () -> ModSyncPlan.read(file));
    }
}
