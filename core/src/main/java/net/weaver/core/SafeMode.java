package net.weaver.core;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;
import net.weaver.api.ModBlame;

/**
 * Safe mode: a server or client that a mod keeps from starting starts without that mod.
 *
 * <ul>
 *   <li>Every boot leaves {@code <data>/safe-mode/booting}; a completed boot deletes it.</li>
 *   <li>A crash during boot names its mod ({@link ModBlame}) in {@code suspect.txt}.</li>
 *   <li>The next start finds both, so the last boot crashed because of that mod: the mod (by the
 *       SHA-256 of its jar) goes on {@code skipped.txt} and is not loaded. Mods that require it are
 *       rejected as usual for a missing dependency.</li>
 *   <li>A skipped mod comes back as soon as its jar changes (an update), or when the line is
 *       removed from {@code skipped.txt}. {@code -Dweaver.safeMode=off} turns all of this off.</li>
 * </ul>
 * Crashes after boot are only named, in the log and the crash report: a server that ran fine
 * keeps its mods.
 */
public final class SafeMode {

    /** {@code auto} (default) or {@code off}. */
    public static final String PROPERTY = "weaver.safeMode";
    static final String SKIPPED = "skipped.txt";

    /** A mod left out: the SHA-256 of the jar that crashed, and why. */
    public record Skip(String mod, String sha256, String reason) {
    }

    private SafeMode() {
    }

    static boolean enabled() {
        return !"off".equalsIgnoreCase(System.getProperty(PROPERTY, "auto"));
    }

    /**
     * Runs before discovery: turns a crash from the last boot into a skip, marks this boot as
     * started, and returns the mods to leave out.
     */
    public static Map<String, Skip> beforeDiscovery(Path dataDir, Consumer<String> log) {
        Path dir = dataDir.resolve(ModBlame.SAFE_MODE_DIR);
        if (!enabled()) {
            try {
                Files.deleteIfExists(dir.resolve(ModBlame.BOOTING));
            } catch (IOException ignored) {
                // off means off
            }
            return Map.of();
        }
        Map<String, Skip> skipped = read(dir.resolve(SKIPPED), log);
        Path booting = dir.resolve(ModBlame.BOOTING);
        Path suspect = dir.resolve(ModBlame.SUSPECT);
        try {
            if (Files.exists(booting) && Files.isRegularFile(suspect)) {
                Properties crash = new Properties();
                try (var reader = Files.newBufferedReader(suspect, StandardCharsets.UTF_8)) {
                    crash.load(reader);
                }
                String mod = crash.getProperty("mod", "");
                String sha = crash.getProperty("sha256", "");
                if (!mod.isEmpty() && !sha.isEmpty()) {
                    String reason = crash.getProperty("reason", "?") + " at " + crash.getProperty("at", "?");
                    skipped.put(mod, new Skip(mod, sha, reason));
                    write(dir.resolve(SKIPPED), skipped);
                    log.accept("[weaver] SAFE MODE the last start crashed in mod=" + mod + " version="
                            + crash.getProperty("version", "?") + " reason=" + reason
                            + " action=skip-until-its-jar-changes file=" + dir.resolve(SKIPPED));
                }
            }
            Files.deleteIfExists(suspect);
            Files.createDirectories(dir);
            Files.writeString(booting, Instant.now() + "\n", StandardCharsets.UTF_8);
        } catch (IOException | RuntimeException failure) {
            log.accept("[weaver] SAFE MODE unavailable reason=" + failure);
        }
        return skipped;
    }

    /** Whether {@code jar} (mod {@code id}) is left out this boot; a changed jar ends the skip. */
    public static boolean skips(Map<String, Skip> skipped, String id, Path jar, Path dataDir, Consumer<String> log) {
        Skip skip = skipped.get(id);
        if (skip == null) {
            return false;
        }
        String sha = sha256(jar);
        if (sha != null && sha.equals(skip.sha256())) {
            log.accept("[weaver] SAFE MODE skipped mod=" + id + " jar=" + jar.getFileName() + " reason=" + skip.reason()
                    + " hint=update-the-mod-or-remove-its-line-from " + dataDir.resolve(ModBlame.SAFE_MODE_DIR)
                    .resolve(SKIPPED) + " (or start with -D" + PROPERTY + "=off)");
            return true;
        }
        skipped.remove(id);
        try {
            write(dataDir.resolve(ModBlame.SAFE_MODE_DIR).resolve(SKIPPED), skipped);
        } catch (IOException ignored) {
            // the skip is ignored this boot anyway
        }
        log.accept("[weaver] SAFE MODE re-enabled mod=" + id + " reason=its-jar-changed");
        return false;
    }

    /** The boot completed: it no longer counts as crashed. */
    public static void bootComplete(Path dataDir) {
        try {
            Files.deleteIfExists(dataDir.resolve(ModBlame.SAFE_MODE_DIR).resolve(ModBlame.BOOTING));
        } catch (IOException ignored) {
            // the next start would treat a crash as a boot crash; only with a suspect, though
        }
    }

    static Map<String, Skip> read(Path file, Consumer<String> log) {
        Map<String, Skip> out = new LinkedHashMap<>();
        if (!Files.isRegularFile(file)) {
            return out;
        }
        try {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }
                String[] parts = trimmed.split(" ", 3);
                if (parts.length >= 2) {
                    out.put(parts[0], new Skip(parts[0], parts[1], parts.length > 2 ? parts[2] : ""));
                }
            }
        } catch (IOException unreadable) {
            log.accept("[weaver] SAFE MODE unreadable file=" + file + " reason=" + unreadable);
        }
        return out;
    }

    static void write(Path file, Map<String, Skip> skipped) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("# Mods Weaver leaves out because they crashed a start: <mod id> <jar SHA-256> <why>");
        lines.add("# A mod comes back when its jar changes, or when you delete its line.");
        for (Skip skip : skipped.values()) {
            lines.add(skip.mod() + " " + skip.sha256() + " " + skip.reason().replace('\n', ' '));
        }
        Files.createDirectories(file.getParent());
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    static String sha256(Path jar) {
        try (InputStream in = Files.newInputStream(jar)) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) > 0; ) {
                digest.update(buffer, 0, read);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (Exception unreadable) {
            return null;
        }
    }
}
