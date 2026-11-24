package net.weaver.mixin.core;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Stream;

/**
 * On-disk cache of woven classes, so a second boot with the same mods skips the Mixin engine for
 * classes it already wove.
 *
 * <p>Every boot starts a namespace from a fingerprint of everything that decides the woven bytes:
 * the loader's own salt (Weaver build, every mod jar's SHA-256, side, Java version) and the content
 * of every armed config with its mixin classes. Any change gives a new namespace, so a stale entry
 * is never used; the older namespaces are deleted. Inside a namespace an entry is keyed by the
 * SHA-256 of the class bytes the engine was given, and stores the woven bytes with their own
 * SHA-256 (checked on every read) and the per-config apply counts the audit needs.
 *
 * <p>The engine only stores a class that wove cleanly: first attempt, no engine errors, no
 * synthetic classes, no config plugin among its owners (a plugin may expect its apply hooks to
 * run), and no method renamed with Mixin's per-boot id ({@link #reusable}).
 */
final class TransformCache {

    private static final String MAGIC = "weaver-mixin-cache 4";

    private final Path root;
    private final String salt;
    private volatile Path namespace;
    private volatile boolean disabled;
    private final AtomicInteger hits = new AtomicInteger();
    private final AtomicInteger stores = new AtomicInteger();
    private final AtomicInteger misses = new AtomicInteger();

    TransformCache(Path root, String salt) {
        this.root = root;
        this.salt = salt;
    }

    /** One cached weave. */
    record Entry(byte[] woven, Map<String, Integer> applies, Path file) {
    }

    boolean ready() {
        return this.namespace != null && !this.disabled;
    }

    boolean disabled() {
        return this.disabled;
    }

    /** Stops using the cache for the rest of this boot (a config armed after weaving started). */
    void disable(String reason) {
        if (!this.disabled) {
            this.disabled = true;
            Marker.emit("MIXIN CACHE disabled reason=" + reason);
        }
    }

    /** Fixes the namespace from the armed configs' content; deletes older namespaces. */
    void open(String configsFingerprint) {
        if (this.namespace != null || this.disabled) {
            return;
        }
        String id = sha256((this.salt + "\n" + configsFingerprint).getBytes(StandardCharsets.UTF_8)).substring(0, 24);
        Path dir = this.root.resolve(id);
        try {
            Files.createDirectories(dir);
            int removed = 0;
            try (DirectoryStream<Path> others = Files.newDirectoryStream(this.root)) {
                for (Path other : others) {
                    if (!other.getFileName().toString().equals(id) && Files.isDirectory(other)) {
                        deleteTree(other);
                        removed++;
                    }
                }
            }
            this.namespace = dir;
            int entries;
            try (Stream<Path> files = Files.list(dir)) {
                entries = (int) files.count();
            }
            if (Boolean.getBoolean("weaver.mixin.cacheDebug")) {
                Files.writeString(dir.resolve("fingerprint.txt"), this.salt + "\n" + configsFingerprint);
            }
            Marker.emit("MIXIN CACHE ok=true namespace=" + id + " entries=" + entries + " stale-removed=" + removed
                    + " dir=" + Marker.text(dir.toString()));
        } catch (IOException | RuntimeException failure) {
            disable("unusable-dir:" + Marker.oneLine(failure));
        }
    }

    /** The woven bytes for {@code input}, or {@code null}. */
    Entry find(byte[] input) {
        Path dir = this.namespace;
        if (dir == null || this.disabled) {
            return null;
        }
        Path file = dir.resolve(sha256(input) + ".bin");
        if (!Files.isRegularFile(file)) {
            this.misses.incrementAndGet();
            return null;
        }
        try {
            byte[] all = Files.readAllBytes(file);
            int headerEnd = indexOf(all, (byte) 0);
            if (headerEnd < 0) {
                throw new IOException("no header");
            }
            String[] header = new String(all, 0, headerEnd, StandardCharsets.UTF_8).split("\n");
            if (header.length < 3 || !MAGIC.equals(header[0]) || !header[1].startsWith("sha=")
                    || !header[2].startsWith("applies=")) {
                throw new IOException("bad header");
            }
            byte[] woven = java.util.Arrays.copyOfRange(all, headerEnd + 1, all.length);
            if (!header[1].substring(4).equals(sha256(woven))) {
                throw new IOException("woven bytes do not match their SHA-256");
            }
            Map<String, Integer> applies = new LinkedHashMap<>();
            String list = header[2].substring(8);
            if (!list.isEmpty()) {
                for (String pair : list.split(",")) {
                    int at = pair.lastIndexOf('=');
                    applies.put(pair.substring(0, at), Integer.parseInt(pair.substring(at + 1)));
                }
            }
            this.hits.incrementAndGet();
            return new Entry(woven, applies, file);
        } catch (IOException | RuntimeException broken) {
            Marker.emit("MIXIN CACHE entry-dropped file=" + Marker.text(file.getFileName().toString())
                    + " reason=" + Marker.oneLine(broken));
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
                // the next store overwrites it
            }
            this.misses.incrementAndGet();
            return null;
        }
    }

    /** Byte sequences that tie a woven class to state made during its own boot. */
    private static final byte[][] BOOT_BOUND = {
            // Mixin renames conflicting @Unique methods with a per-boot id (name$md$<id>$<n>), and
            // other classes call them by that name.
            "$md$".getBytes(StandardCharsets.US_ASCII),
            // Mixin's own generated helpers (@ModifyArgs Args classes).
            "org/spongepowered/asm/synthetic".getBytes(StandardCharsets.US_ASCII),
    };

    /** Whether a woven class can be reused by a later boot (it names nothing made during its boot). */
    static boolean reusable(byte[] woven) {
        for (byte[] marker : BOOT_BOUND) {
            if (contains(woven, marker)) {
                return false;
            }
        }
        return true;
    }

    private static boolean contains(byte[] haystack, byte[] needle) {
        outer:
        for (int i = 0; i + needle.length <= haystack.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (haystack[i + j] != needle[j]) {
                    continue outer;
                }
            }
            return true;
        }
        return false;
    }

    /** The woven bytes of an entry file read again (Mixin asks for a served class's metadata). */
    static byte[] wovenOf(Path file) throws IOException {
        byte[] all = Files.readAllBytes(file);
        int headerEnd = indexOf(all, (byte) 0);
        if (headerEnd < 0) {
            throw new IOException("no header in " + file);
        }
        return java.util.Arrays.copyOfRange(all, headerEnd + 1, all.length);
    }

    /** Stores one clean weave. Failures only cost the cache entry. */
    void store(byte[] input, byte[] woven, Map<String, Integer> applies) {
        Path dir = this.namespace;
        if (dir == null || this.disabled || !reusable(woven)) {
            return;
        }
        try {
            StringBuilder header = new StringBuilder(MAGIC).append('\n');
            header.append("sha=").append(sha256(woven)).append('\n');
            header.append("applies=");
            boolean first = true;
            for (Map.Entry<String, Integer> entry : applies.entrySet()) {
                if (entry.getKey().indexOf(',') >= 0 || entry.getKey().indexOf('\n') >= 0) {
                    return;
                }
                header.append(first ? "" : ",").append(entry.getKey()).append('=').append(entry.getValue());
                first = false;
            }
            ByteArrayOutputStream out = new ByteArrayOutputStream(woven.length + 256);
            out.write(header.toString().getBytes(StandardCharsets.UTF_8));
            out.write(0);
            out.write(woven);
            Path file = dir.resolve(sha256(input) + ".bin");
            Path temp = dir.resolve(file.getFileName() + "." + Thread.currentThread().threadId() + ".tmp");
            Files.write(temp, out.toByteArray());
            Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            this.stores.incrementAndGet();
        } catch (IOException | RuntimeException failure) {
            Marker.emit("MIXIN CACHE store-failed reason=" + Marker.oneLine(failure));
        }
    }

    String stats() {
        return "hits=" + this.hits.get() + " misses=" + this.misses.get() + " stores=" + this.stores.get();
    }

    static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    private static int indexOf(byte[] bytes, byte value) {
        for (int i = 0; i < bytes.length && i < 64 * 1024; i++) {
            if (bytes[i] == value) {
                return i;
            }
        }
        return -1;
    }

    private static void deleteTree(Path dir) throws IOException {
        try (Stream<Path> walk = Files.walk(dir)) {
            for (Path path : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }
}
