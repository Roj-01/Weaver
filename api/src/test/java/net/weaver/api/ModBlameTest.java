package net.weaver.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ModBlameTest
{
    @BeforeEach
    void mods()
    {
        WeaverMods.install(List.of(new WeaverMods.Mod("crashy", "1.2.0", "Crashy", "both"),
                new WeaverMods.Mod("lib", "1.0.0", "Lib", "both")));
    }

    @AfterEach
    void clear()
    {
        WeaverMods.install(List.of());
    }

    @Test
    void namesAModThatTheGameRejected()
    {
        RuntimeException failure = new RuntimeException("Failed to start",
                new IllegalArgumentException("Duplicate position: itemGroup.crashy vs. Building Blocks"));
        ModBlame.Blame blame = ModBlame.of(failure);
        assertNotNull(blame);
        assertEquals("crashy", blame.mod());
        assertEquals("1.2.0", blame.version());
        assertEquals("named in the error", blame.how());
        assertEquals("crashy", ModBlame.of(new IllegalStateException("Duplicate key crashy:ruby")).mod());
    }

    @Test
    void doesNotGuessFromPlainWords()
    {
        assertNull(ModBlame.of(new IllegalStateException("the crashy lib failed")));
        assertNull(ModBlame.of(new IllegalStateException("library:thing")));
        assertNull(ModBlame.of(new IllegalStateException((String) null)));
        assertNull(ModBlame.of(new IllegalStateException("the lib failed")));
        assertEquals("lib", ModBlame.of(new IllegalStateException("Unknown key lib:x")).mod());
    }

    @Test
    void gameAndLoaderFramesAreNotBlamed()
    {
        RuntimeException failure = new RuntimeException("boom");
        failure.setStackTrace(new StackTraceElement[] {
                new StackTraceElement("net.minecraft.server.Main", "main", "Main.java", 1),
                new StackTraceElement("net.weaver.core.LoaderAgent", "premain", "LoaderAgent.java", 2),
                new StackTraceElement("java.lang.Thread", "run", "Thread.java", 3)});
        assertNull(ModBlame.of(failure));
    }
}
