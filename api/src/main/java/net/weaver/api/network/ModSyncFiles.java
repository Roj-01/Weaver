package net.weaver.api.network;

import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import net.weaver.api.annotation.Internal;

/**
 * Where the loader keeps the files mod sync reads and writes, and the jar each
 * loaded mod came from. Recorded by the loader at boot for Weaver's mod sync
 * (a server offering its mods and configs to a joining client).
 */
@Internal
public final class ModSyncFiles
{
    private static volatile Path modsDir = Path.of("mods");
    private static volatile Path configDir = Path.of("weaver", "config");
    private static volatile Path dataDir = Path.of("weaver", "data");
    private static volatile Map<String, Path> jarsById = Map.of();

    private ModSyncFiles()
    {
    }

    /** Called by the loader once the mods are discovered. */
    public static void install(Path mods, Path config, Path data, Map<String, Path> jars)
    {
        modsDir = Objects.requireNonNull(mods, "mods").toAbsolutePath().normalize();
        configDir = Objects.requireNonNull(config, "config").toAbsolutePath().normalize();
        dataDir = Objects.requireNonNull(data, "data").toAbsolutePath().normalize();
        jarsById = Map.copyOf(Objects.requireNonNull(jars, "jars"));
    }

    /** The mods folder the loader read. */
    public static Path modsDir()
    {
        return modsDir;
    }

    /** Weaver's config folder. */
    public static Path configDir()
    {
        return configDir;
    }

    /** Weaver's data folder; mod sync stages downloads under {@code sync/pending}. */
    public static Path dataDir()
    {
        return dataDir;
    }

    /** Every loaded mod's jar, by mod id. */
    public static Map<String, Path> jars()
    {
        return jarsById;
    }

    /** The jar a loaded mod came from, or null when unknown. */
    public static Path jar(String modId)
    {
        return jarsById.get(modId);
    }
}
