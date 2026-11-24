package net.weaver.api.game.network.sync;

import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.weaver.api.WeaverMods;
import net.weaver.api.annotation.Internal;
import net.weaver.api.network.ModFingerprints;
import net.weaver.api.network.ModSyncFiles;
import net.weaver.api.network.ModSyncPlan;

/**
 * The server half of Weaver's mod sync: answers {@code LIST} with the files this
 * server shares and serves them in chunks to clients that ask by SHA-256.
 *
 * <p>Nothing is shared until the server's owner turns it on in
 * {@code weaver-sync.properties} (written with everything off the first time a
 * client asks): {@code serve-mods} offers the mods the server loaded with side
 * {@code both} plus any jar in {@code weaver-sync/mods/}, {@code serve-configs}
 * offers the files under {@code weaver-sync/config/}. Only files in the current
 * offer can be fetched, and only by their hash.</p>
 */
@Internal
public final class ModSyncServer
{
    /** The settings file: {@code weaver-sync.properties} in the server's folder, or {@code -Dweaver.sync.settings}. */
    public static final Path SETTINGS = Path.of(System.getProperty("weaver.sync.settings", "weaver-sync.properties"));
    /** The folder with extra jars ({@code mods/}) and config files ({@code config/}) to share. */
    public static final Path FOLDER = Path.of(System.getProperty("weaver.sync.folder", "weaver-sync"));

    private static final String DEFAULTS = """
            # Weaver mod sync: offer this server's files to players who join without them.
            # A joining player sees the list (names, versions, sizes, SHA-256) and must agree
            # before anything is downloaded. Files are sent over the game connection and the
            # player's game checks every byte against its SHA-256 before installing it on the
            # next start.
            #
            # Share only files you may redistribute: check each mod's license.
            #
            # serve-mods: the mods this server loaded with side "both", and any jar in weaver-sync/mods/
            serve-mods=false
            # serve-configs: the files under weaver-sync/config/, installed into the player's
            # Weaver config folder at the same relative paths
            serve-configs=false
            # the largest file offered, in MiB
            max-file-mb=64
            """;

    /** Hashes of extra files, keyed by path, valid while size and modification time match. */
    private static final Map<Path, Hashed> HASHES = new ConcurrentHashMap<>();
    /** What the last offer listed, by SHA-256: the only files a client may fetch. */
    private static volatile Map<String, Path> served = Map.of();
    /** Bytes each connection may still fetch: twice its offer plus 1 MiB, so a client cannot loop downloads. */
    private static final Map<Connection, Long> BUDGET =
            java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    private record Hashed(long size, long modified, String sha256)
    {
    }

    /** The server's settings. */
    public record Settings(boolean serveMods, boolean serveConfigs, long maxFileBytes)
    {
    }

    private ModSyncServer()
    {
    }

    /** Handles one serverbound {@code weaver:mod_sync} message, on the server thread. */
    public static void onPayload(Connection connection, byte[] body)
    {
        ModSyncProtocol.Message message;
        try
        {
            message = ModSyncProtocol.read(body);
        }
        catch (IllegalArgumentException malformed)
        {
            send(connection, ModSyncProtocol.error("malformed request"));
            return;
        }
        switch (message.type())
        {
            case ModSyncProtocol.LIST -> sendOffer(connection);
            case ModSyncProtocol.FETCH -> sendChunk(connection, message.sha256(), message.offset());
            default -> send(connection, ModSyncProtocol.error("unexpected message " + message.type()));
        }
    }

    /** The settings, written with everything off when the file is missing. */
    public static Settings settings()
    {
        Properties properties = new Properties();
        try
        {
            if (!Files.exists(SETTINGS))
            {
                Files.writeString(SETTINGS, DEFAULTS, StandardCharsets.UTF_8);
                System.out.println("[weaver] MOD SYNC settings written path=" + SETTINGS.toAbsolutePath()
                        + " serve-mods=false serve-configs=false");
            }
            try (var reader = Files.newBufferedReader(SETTINGS, StandardCharsets.UTF_8))
            {
                properties.load(reader);
            }
        }
        catch (IOException unreadable)
        {
            System.out.println("[weaver] MOD SYNC settings unreadable path=" + SETTINGS + " reason=" + unreadable
                    + " action=share-nothing");
        }
        boolean mods = flag(properties, "serve-mods", "weaver.sync.serveMods");
        boolean configs = flag(properties, "serve-configs", "weaver.sync.serveConfigs");
        long maxMb = 64;
        try
        {
            maxMb = Math.max(1, Math.min(1024, Long.parseLong(properties.getProperty("max-file-mb", "64").trim())));
        }
        catch (NumberFormatException ignored)
        {
            // keep the default
        }
        return new Settings(mods, configs, maxMb * 1024 * 1024);
    }

    private static boolean flag(Properties properties, String key, String systemProperty)
    {
        String forced = System.getProperty(systemProperty);
        return Boolean.parseBoolean(forced != null ? forced : properties.getProperty(key, "false").trim());
    }

    /** The files this server shares now. */
    public static List<ModSyncProtocol.Entry> offer(Settings settings)
    {
        List<ModSyncProtocol.Entry> entries = new ArrayList<>();
        Map<String, Path> byHash = new LinkedHashMap<>();
        if (settings.serveMods())
        {
            for (WeaverMods.Mod mod : WeaverMods.loaded())
            {
                if (!"both".equals(mod.side()))
                {
                    continue;
                }
                Path jar = ModSyncFiles.jar(mod.id());
                String sha = ModFingerprints.sha256(mod.id());
                add(entries, byHash, settings, ModSyncProtocol.Kind.MOD, mod.id(), mod.version(), jar, sha,
                        jar == null ? null : jar.getFileName().toString());
            }
            for (Path jar : files(FOLDER.resolve("mods"), 1))
            {
                String name = jar.getFileName().toString();
                if (name.endsWith(".jar"))
                {
                    add(entries, byHash, settings, ModSyncProtocol.Kind.EXTRA_MOD, "", "", jar, hash(jar), name);
                }
            }
        }
        if (settings.serveConfigs())
        {
            Path root = FOLDER.resolve("config");
            for (Path file : files(root, 8))
            {
                String relative = root.relativize(file).toString().replace('\\', '/');
                add(entries, byHash, settings, ModSyncProtocol.Kind.CONFIG, "", "", file, hash(file), relative);
            }
        }
        served = Map.copyOf(byHash);
        return entries;
    }

    private static void add(List<ModSyncProtocol.Entry> entries, Map<String, Path> byHash, Settings settings,
                            ModSyncProtocol.Kind kind, String id, String version, Path file, String sha, String name)
    {
        if (file == null || sha == null || name == null || entries.size() >= ModSyncProtocol.MAX_ENTRIES)
        {
            return;
        }
        if (kind != ModSyncProtocol.Kind.CONFIG)
        {
            name = jarName(name);
        }
        try
        {
            long size = Files.size(file);
            if (size > settings.maxFileBytes())
            {
                System.out.println("[weaver] MOD SYNC skipped file=" + name + " reason=larger than max-file-mb");
                return;
            }
            entries.add(new ModSyncProtocol.Entry(kind, id, version, name, size, sha));
            byHash.put(sha, file);
        }
        catch (IOException | IllegalArgumentException unusable)
        {
            System.out.println("[weaver] MOD SYNC skipped file=" + name + " reason=" + unusable.getMessage());
        }
    }

    /** A jar file name every client accepts: unusual characters become {@code _}. */
    static String jarName(String name)
    {
        String stem = name.endsWith(".jar") ? name.substring(0, name.length() - 4) : name;
        String clean = stem.replaceAll("[^A-Za-z0-9._+-]", "_");
        if (clean.isEmpty() || !Character.isLetterOrDigit(clean.charAt(0)))
        {
            clean = "mod" + clean;
        }
        if (clean.length() > 120)
        {
            clean = clean.substring(0, 120);
        }
        return clean + ".jar";
    }

    private static List<Path> files(Path root, int depth)
    {
        if (!Files.isDirectory(root))
        {
            return List.of();
        }
        try (Stream<Path> walk = Files.walk(root, depth))
        {
            return walk.filter(Files::isRegularFile).sorted().toList();
        }
        catch (IOException unreadable)
        {
            return List.of();
        }
    }

    private static void sendOffer(Connection connection)
    {
        Settings settings = settings();
        List<ModSyncProtocol.Entry> entries = offer(settings);
        long bytes = entries.stream().mapToLong(ModSyncProtocol.Entry::size).sum();
        BUDGET.put(connection, 2 * bytes + 1024 * 1024);
        System.out.println("[weaver] MOD SYNC offer to=" + connection.getRemoteAddress() + " files=" + entries.size()
                + " bytes=" + bytes + " serve-mods=" + settings.serveMods() + " serve-configs=" + settings.serveConfigs());
        send(connection, ModSyncProtocol.offer(entries));
    }

    private static void sendChunk(Connection connection, String sha, long offset)
    {
        Path file = served.get(sha);
        if (file == null)
        {
            send(connection, ModSyncProtocol.error("not offered: " + sha));
            return;
        }
        try (RandomAccessFile in = new RandomAccessFile(file.toFile(), "r"))
        {
            long total = in.length();
            if (offset > total)
            {
                send(connection, ModSyncProtocol.error("offset past the end of " + sha));
                return;
            }
            int length = (int) Math.min(ModSyncProtocol.CHUNK_BYTES, total - offset);
            Long left = BUDGET.get(connection);
            if (left == null || left < length)
            {
                send(connection, ModSyncProtocol.error("download limit reached for this connection"));
                return;
            }
            BUDGET.put(connection, left - length);
            byte[] data = new byte[length];
            in.seek(offset);
            in.readFully(data);
            send(connection, ModSyncProtocol.chunk(sha, offset, total, data, data.length));
        }
        catch (IOException unreadable)
        {
            send(connection, ModSyncProtocol.error("cannot read " + sha));
        }
    }

    private static void send(Connection connection, byte[] body)
    {
        connection.send(new ClientboundCustomPayloadPacket(new ModSyncPayload(body)));
    }

    private static String hash(Path file)
    {
        try
        {
            long size = Files.size(file);
            long modified = Files.getLastModifiedTime(file).toMillis();
            Hashed known = HASHES.get(file);
            if (known != null && known.size() == size && known.modified() == modified)
            {
                return known.sha256();
            }
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            try (InputStream in = Files.newInputStream(file))
            {
                byte[] buffer = new byte[64 * 1024];
                for (int read; (read = in.read(buffer)) > 0; )
                {
                    digest.update(buffer, 0, read);
                }
            }
            String sha = ModSyncPlan.hex(digest.digest());
            HASHES.put(file, new Hashed(size, modified, sha));
            return sha;
        }
        catch (IOException | NoSuchAlgorithmException unreadable)
        {
            return null;
        }
    }
}
