package net.weaver.api.profile;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import net.weaver.api.annotation.Internal;
import net.weaver.api.network.ModSyncFiles;

/**
 * Measures how much of each tick every mod costs, while a profile runs ({@code /weaver lag}).
 *
 * <p>Three kinds of time are counted, per mod:</p>
 * <ul>
 *   <li><b>events</b>: the mod's event listeners, timed one by one by the event bus;</li>
 *   <li><b>entities</b>: ticking the entities whose type the mod registered (its namespace);</li>
 *   <li><b>block entities</b>: the same for block entities.</li>
 * </ul>
 * Listener time spent inside an entity or block entity tick is counted for the listener's mod and
 * taken out of the entity's, so nothing is counted twice. When no profile runs, the cost is one
 * volatile read per post or tick.
 */
@Internal
public final class ModProfiler
{
    /** Event listener time. */
    public static final int EVENTS = 0;
    /** Entity tick time. */
    public static final int ENTITIES = 1;
    /** Block entity tick time. */
    public static final int BLOCK_ENTITIES = 2;

    /** Read on every post and tick: true only while a profile runs. */
    public static volatile boolean active;

    private static final Map<String, LongAdder[]> TIMES = new ConcurrentHashMap<>();
    private static final Map<Class<?>, String> OWNERS = new ConcurrentHashMap<>();
    private static final ThreadLocal<long[]> NESTED = ThreadLocal.withInitial(() -> new long[1]);
    private static volatile Map<Path, String> modsByJar;
    private static long startNanos;

    private ModProfiler()
    {
    }

    /** Starts a profile, clearing the last one. */
    public static synchronized void start()
    {
        TIMES.clear();
        startNanos = System.nanoTime();
        active = true;
    }

    /** Stops the profile; the numbers stay readable until the next start. */
    public static synchronized void stop()
    {
        active = false;
    }

    /** Wall time since the profile started. */
    public static long elapsedNanos()
    {
        return System.nanoTime() - startNanos;
    }

    /** Adds time to a mod. */
    public static void add(String mod, int kind, long nanos)
    {
        if (nanos <= 0)
        {
            return;
        }
        TIMES.computeIfAbsent(mod, key -> new LongAdder[] {new LongAdder(), new LongAdder(), new LongAdder()})[kind]
                .add(nanos);
    }

    /** Times one listener call; its time also counts as nested time for an enclosing tick. */
    public static void listener(String mod, long nanos)
    {
        add(mod, EVENTS, nanos);
        NESTED.get()[0] += nanos;
    }

    /** The listener time counted on this thread so far (to subtract from an enclosing tick). */
    public static long nested()
    {
        return NESTED.get()[0];
    }

    /** One row of a report. */
    public record Row(String mod, long events, long entities, long blockEntities)
    {
        public long total()
        {
            return events + entities + blockEntities;
        }
    }

    /** The rows, the costliest first. */
    public static List<Row> rows()
    {
        List<Row> rows = new ArrayList<>();
        TIMES.forEach((mod, times) -> rows.add(new Row(mod, times[EVENTS].sum(), times[ENTITIES].sum(),
                times[BLOCK_ENTITIES].sum())));
        rows.sort(Comparator.comparingLong(Row::total).reversed());
        return rows;
    }

    /**
     * The mod a class came from: the mod whose jar holds it, {@code weaver} for the loader's own
     * classes, {@code minecraft} for the game and the JDK.
     */
    public static String ownerOf(Class<?> type)
    {
        if (type == null)
        {
            return "minecraft";
        }
        return OWNERS.computeIfAbsent(type, ModProfiler::findOwner);
    }

    /** The mod an object's class came from (see {@link #ownerOf(Class)}). */
    public static String ownerOf(Object instance)
    {
        return instance == null ? "minecraft" : ownerOf(instance.getClass());
    }

    private static String findOwner(Class<?> type)
    {
        String name = type.getName();
        if (name.startsWith("net.weaver."))
        {
            return "weaver";
        }
        if (name.startsWith("net.minecraft.") || name.startsWith("com.mojang.") || name.startsWith("java.")
                || name.startsWith("jdk.") || name.startsWith("sun."))
        {
            return "minecraft";
        }
        try
        {
            CodeSource source = type.getProtectionDomain().getCodeSource();
            if (source != null && source.getLocation() != null)
            {
                Path jar = Path.of(source.getLocation().toURI()).toAbsolutePath().normalize();
                String mod = jars().get(jar);
                if (mod != null)
                {
                    return mod;
                }
            }
        }
        catch (URISyntaxException | RuntimeException unknown)
        {
            // fall through
        }
        String simple = name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
        return "other:" + simple.toLowerCase(Locale.ROOT);
    }

    /**
     * The mod whose jar holds class {@code name}, found from the class file's location without
     * loading the class (Mixin forbids loading a mixin class), or {@code null}.
     */
    public static String ownerOfClassFile(String name)
    {
        String path = name.replace('.', '/') + ".class";
        for (ClassLoader loader : new ClassLoader[] {Thread.currentThread().getContextClassLoader(),
                ModProfiler.class.getClassLoader(), ClassLoader.getSystemClassLoader()})
        {
            if (loader == null)
            {
                continue;
            }
            java.net.URL url = loader.getResource(path);
            if (url == null)
            {
                continue;
            }
            try
            {
                String text = url.toString();
                if (text.startsWith("jar:") && text.contains("!/"))
                {
                    Path jar = Path.of(new java.net.URI(text.substring(4, text.indexOf("!/"))))
                            .toAbsolutePath().normalize();
                    String mod = jars().get(jar);
                    if (mod != null)
                    {
                        return mod;
                    }
                }
            }
            catch (URISyntaxException | RuntimeException unreadable)
            {
                // next loader
            }
        }
        return null;
    }

    private static Map<Path, String> jars()
    {
        Map<Path, String> known = modsByJar;
        if (known == null)
        {
            Map<Path, String> built = new ConcurrentHashMap<>();
            ModSyncFiles.jars().forEach((mod, jar) -> built.put(jar.toAbsolutePath().normalize(), mod));
            modsByJar = known = built;
        }
        return known;
    }
}
