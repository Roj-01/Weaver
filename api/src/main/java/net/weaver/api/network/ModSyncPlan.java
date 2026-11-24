package net.weaver.api.network;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import net.weaver.api.annotation.Internal;

/**
 * The install plan mod sync leaves for the next start: files a client downloaded
 * from a server, checked by SHA-256, and the local jars they replace. The client
 * writes it after the player agreed and every file arrived intact; the loader
 * applies it before it reads the mods folder.
 *
 * <p>The format is a small text file, one step per line:</p>
 *
 * <pre>{@code
 * weaver-sync-plan 1
 * server <host:port>
 * mod <sha256> <file name>          (staged file -> mods folder)
 * config <sha256> <relative path>   (staged file -> Weaver config folder)
 * disable <sha256> <file name>      (jar in the mods folder -> mods-disabled)
 * }</pre>
 *
 * <p>Names and paths are checked here, on write and on read, so a plan can never
 * point outside its folders.</p>
 */
@Internal
public final class ModSyncPlan
{
    /** The plan's first line. */
    public static final String HEADER = "weaver-sync-plan 1";
    /** The plan file name inside the staging folder. */
    public static final String FILE = "plan.txt";

    private static final Pattern SHA256 = Pattern.compile("[0-9a-f]{64}");
    private static final Pattern FILE_NAME = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._+-]{0,127}");
    private static final Pattern PATH_SEGMENT = Pattern.compile("[A-Za-z0-9_][A-Za-z0-9._+-]{0,63}");

    /** What a step does. */
    public enum Kind
    {
        /** Install a downloaded mod jar into the mods folder. */
        MOD,
        /** Install a downloaded config file into Weaver's config folder. */
        CONFIG,
        /** Move a local mod jar to {@code mods-disabled}. */
        DISABLE
    }

    /** One step: the file's SHA-256 and its name (a mod or disabled jar) or relative path (a config). */
    public record Step(Kind kind, String sha256, String target)
    {
        public Step
        {
            Objects.requireNonNull(kind, "kind");
            if (!isSha256(sha256))
            {
                throw new IllegalArgumentException("not a lower-case SHA-256: " + sha256);
            }
            if (kind == Kind.CONFIG ? !isConfigPath(target) : !isJarName(target))
            {
                throw new IllegalArgumentException("unsafe " + kind.name().toLowerCase(Locale.ROOT)
                        + " target: " + target);
            }
        }
    }

    private ModSyncPlan()
    {
    }

    /** Whether {@code value} is a lower-case hex SHA-256. */
    public static boolean isSha256(String value)
    {
        return value != null && SHA256.matcher(value).matches();
    }

    /** Whether {@code name} is a plain jar file name (no folders, no dots first, ends in {@code .jar}). */
    public static boolean isJarName(String name)
    {
        return name != null && FILE_NAME.matcher(name).matches() && name.endsWith(".jar");
    }

    /**
     * Whether {@code path} is a safe relative path: 1 to 8 segments joined with
     * {@code /}, each starting with a letter, digit or underscore (so no {@code ..}
     * and no hidden files), 200 characters at most.
     */
    public static boolean isConfigPath(String path)
    {
        if (path == null || path.isEmpty() || path.length() > 200)
        {
            return false;
        }
        String[] segments = path.split("/", -1);
        if (segments.length > 8)
        {
            return false;
        }
        for (String segment : segments)
        {
            if (!PATH_SEGMENT.matcher(segment).matches())
            {
                return false;
            }
        }
        return true;
    }

    /** The lower-case hex form of a digest. */
    public static String hex(byte[] digest)
    {
        return HexFormat.of().formatHex(digest);
    }

    /** Writes a plan (to a temporary file first, then moved into place). */
    public static void write(Path file, String server, List<Step> steps) throws IOException
    {
        Objects.requireNonNull(file, "file");
        StringBuilder text = new StringBuilder(HEADER).append('\n');
        String origin = server == null ? "" : server.replaceAll("[^A-Za-z0-9.:\\[\\]_-]", "");
        text.append("server ").append(origin.isEmpty() ? "unknown" : origin).append('\n');
        for (Step step : steps)
        {
            text.append(step.kind().name().toLowerCase(Locale.ROOT)).append(' ').append(step.sha256())
                    .append(' ').append(step.target()).append('\n');
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null)
        {
            Files.createDirectories(parent);
        }
        Path temp = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temp, text, StandardCharsets.UTF_8);
        Files.move(temp, file, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                java.nio.file.StandardCopyOption.ATOMIC_MOVE);
    }

    /** A plan read back: the server it came from and its steps. */
    public record Read(String server, List<Step> steps)
    {
    }

    /** Reads a plan; any malformed line rejects the whole plan. */
    public static Read read(Path file) throws IOException
    {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !HEADER.equals(lines.get(0).trim()))
        {
            throw new IOException("not a mod sync plan: " + file);
        }
        String server = "unknown";
        List<Step> steps = new ArrayList<>();
        for (int i = 1; i < lines.size(); i++)
        {
            String line = lines.get(i).trim();
            if (line.isEmpty())
            {
                continue;
            }
            String[] parts = line.split(" ", 3);
            if (parts.length == 2 && parts[0].equals("server"))
            {
                server = parts[1];
                continue;
            }
            if (parts.length != 3)
            {
                throw new IOException("bad plan line " + (i + 1) + ": " + line);
            }
            Kind kind;
            try
            {
                kind = Kind.valueOf(parts[0].toUpperCase(Locale.ROOT));
            }
            catch (IllegalArgumentException unknown)
            {
                throw new IOException("bad plan line " + (i + 1) + ": " + line);
            }
            try
            {
                steps.add(new Step(kind, parts[1], parts[2]));
            }
            catch (IllegalArgumentException unsafe)
            {
                throw new IOException("bad plan line " + (i + 1) + ": " + unsafe.getMessage());
            }
        }
        return new Read(server, List.copyOf(steps));
    }
}
