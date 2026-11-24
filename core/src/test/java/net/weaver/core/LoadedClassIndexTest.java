package net.weaver.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class LoadedClassIndexTest {

    private static final class Jvm {
        final List<Class<?>> defined = new ArrayList<>();
        int calls;

        Class<?>[] all() {
            calls++;
            return defined.toArray(new Class<?>[0]);
        }
    }

    @Test
    void snapshotAnswersWithoutScanning() {
        Jvm jvm = new Jvm();
        jvm.defined.add(String.class);
        LoadedClassIndex index = new LoadedClassIndex(jvm::all);
        index.snapshot();
        int afterSnapshot = jvm.calls;

        assertTrue(index.isLoaded("java.lang.String"));
        assertTrue(index.isLoaded("java/lang/String"));
        assertFalse(index.isLoaded("net.minecraft.world.entity.LivingEntity"));
        assertEquals(afterSnapshot, jvm.calls, "neither answer needs a scan");
        assertEquals(0, index.scans());
    }

    @Test
    void offeredButUndefinedIsNotLoadedUntilTheJvmSaysSo() {
        Jvm jvm = new Jvm();
        LoadedClassIndex index = new LoadedClassIndex(jvm::all);
        index.snapshot();

        // The recorder sees the class before the JVM defines it: still not loaded.
        index.transform(null, null, "java/lang/Integer", null, null, new byte[0]);
        assertFalse(index.isLoaded("java.lang.Integer"));
        assertEquals(1, index.scans());

        // Defined now: one more scan confirms it, and the answer is kept.
        jvm.defined.add(Integer.class);
        assertTrue(index.isLoaded("java.lang.Integer"));
        int calls = jvm.calls;
        assertTrue(index.isLoaded("java.lang.Integer"));
        assertEquals(calls, jvm.calls);
    }

    @Test
    void redefinitionsAreNotRecordedAsNewClasses() {
        Jvm jvm = new Jvm();
        LoadedClassIndex index = new LoadedClassIndex(jvm::all);
        index.snapshot();
        index.transform(null, null, "java/lang/Long", Long.class, null, new byte[0]);
        assertFalse(index.isLoaded("java.lang.Long"));
        assertEquals(0, index.scans());
    }
}
