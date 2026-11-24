package net.weaver.core;

import java.lang.instrument.ClassFileTransformer;
import java.lang.instrument.Instrumentation;
import java.security.ProtectionDomain;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

/**
 * "Has the JVM defined a class with this name?" without scanning every loaded class per question.
 *
 * <p>The Mixin engine asks this for every target of every config it arms, and Mixin asks it again
 * through the class tracker. Answering each question with {@code getAllLoadedClasses()} made arming
 * Weaver's own event config (158 targets) take about a second, and the cost grows with every mod.
 *
 * <p>The answer stays the JVM's own, as the engine requires ("seen by a transformer" is not
 * "defined"):
 * <ul>
 *   <li>a recorder transformer, installed before the snapshot, notes every class name the JVM
 *       offers for definition from then on;</li>
 *   <li>the snapshot holds every class defined before that;</li>
 *   <li>a name in neither set cannot have been defined, so the answer is {@code false} at once;</li>
 *   <li>a name the recorder saw but that is not confirmed yet may still be in the middle of its
 *       definition, so only then does the index ask the JVM (one full scan), and it keeps a
 *       positive answer.</li>
 * </ul>
 * Hidden classes never reach a transformer, but they are never mixin targets either.
 */
public final class LoadedClassIndex implements ClassFileTransformer {

    private final Set<String> confirmed = ConcurrentHashMap.newKeySet();
    private final Set<String> offered = ConcurrentHashMap.newKeySet();
    private final Supplier<Class<?>[]> loadedClasses;
    private final AtomicLong questions = new AtomicLong();
    private final AtomicLong scans = new AtomicLong();
    private volatile boolean released;

    LoadedClassIndex(Supplier<Class<?>[]> loadedClasses) {
        this.loadedClasses = loadedClasses;
    }

    /** Installs the recorder, then takes the snapshot, so no definition falls between the two. */
    public static LoadedClassIndex install(Instrumentation instrumentation) {
        LoadedClassIndex index = new LoadedClassIndex(instrumentation::getAllLoadedClasses);
        instrumentation.addTransformer(index, false);
        index.snapshot();
        return index;
    }

    /** Adds every class the JVM has defined right now to the confirmed set. */
    void snapshot() {
        for (Class<?> type : this.loadedClasses.get()) {
            this.confirmed.add(type.getName());
        }
    }

    /**
     * Stops recording and forgets the recorded names once boot is over: Mixin asks while it arms
     * configs, which happens during boot. A question after this scans the JVM's classes once
     * (and keeps a positive answer), which is slower but rare.
     *
     * @return how many recorded names were dropped
     */
    public int release(Instrumentation instrumentation) {
        if (this.released) {
            return 0;
        }
        this.released = true;
        if (instrumentation != null) {
            instrumentation.removeTransformer(this);
        }
        int dropped = this.offered.size();
        this.offered.clear();
        return dropped;
    }

    /** Recorder: notes the name and changes nothing. */
    @Override
    public byte[] transform(Module module, ClassLoader loader, String className,
                            Class<?> classBeingRedefined, ProtectionDomain protectionDomain,
                            byte[] classfileBuffer) {
        if (className != null && classBeingRedefined == null) {
            this.offered.add(className.replace('/', '.'));
        }
        return null;
    }

    @Override
    public byte[] transform(ClassLoader loader, String className, Class<?> classBeingRedefined,
                            ProtectionDomain protectionDomain, byte[] classfileBuffer) {
        return transform(null, loader, className, classBeingRedefined, protectionDomain, classfileBuffer);
    }

    /** The JVM's answer for a binary (dotted) or internal class name. */
    public boolean isLoaded(String name) {
        if (name == null) {
            return false;
        }
        this.questions.incrementAndGet();
        String dotted = name.replace('/', '.');
        if (this.confirmed.contains(dotted)) {
            return true;
        }
        if (!this.released && !this.offered.contains(dotted)) {
            return false;
        }
        this.scans.incrementAndGet();
        for (Class<?> type : this.loadedClasses.get()) {
            if (type.getName().equals(dotted)) {
                this.confirmed.add(dotted);
                return true;
            }
        }
        return false;
    }

    /** Questions answered so far. */
    public long questions() {
        return this.questions.get();
    }

    /** Questions that needed a full scan (a name offered for definition but not confirmed yet). */
    public long scans() {
        return this.scans.get();
    }
}
