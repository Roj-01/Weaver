package net.weaver.api.game.network.sync;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.weaver.api.WeaverMods;
import net.weaver.api.annotation.Internal;
import net.weaver.api.game.client.gui.ModSyncScreen;
import net.weaver.api.game.network.BridgeSession;
import net.weaver.api.game.network.GameNetworkBridge;
import net.weaver.api.network.ModFingerprints;
import net.weaver.api.network.ModSyncFiles;
import net.weaver.api.network.ModSyncPlan;
import net.weaver.api.network.NetworkModInfo;

/**
 * The client half of Weaver's mod sync.
 *
 * <p>When a Weaver server's {@code HELLO} lists mods this client lacks, or has in a
 * version the server would refuse, the handshake request is held back and the
 * client asks the server what it shares. If the server shares every missing mod,
 * the player sees the list (names, versions, sizes) and decides. Only after the
 * player agrees are the files fetched, over the same connection, each checked
 * against the SHA-256 the server announced; then an install plan is left for the
 * next start ({@link ModSyncPlan}), and the client disconnects with a message
 * asking for a restart. Declining, a server that shares nothing, or no answer
 * within 15 seconds lets the normal handshake go on, and the server refuses the
 * join as before.</p>
 *
 * <p>{@code -Dweaver.sync.client=false} turns it off; games started by Weaver Hub
 * leave it to the Hub.</p>
 */
@Internal
public final class ModSyncClient
{
    /** Set to {@code false} to turn client mod sync off. */
    public static final String PROPERTY = "weaver.sync.client";
    private static final long MAX_FILE_BYTES = 256L * 1024 * 1024;
    private static final long MAX_TOTAL_BYTES = Long.getLong("weaver.sync.maxTotalMb", 1024L) * 1024 * 1024;

    private static final Map<Connection, Job> JOBS = new ConcurrentHashMap<>();
    private static final ScheduledExecutorService TIMER = Executors.newSingleThreadScheduledExecutor(task -> {
        Thread thread = new Thread(task, "weaver-mod-sync-timer");
        thread.setDaemon(true);
        return thread;
    });

    private ModSyncClient()
    {
    }

    /** A server mod this client lacks ({@code localVersion} null) or has in a refused version. */
    public record Need(String id, String serverVersion, String localVersion)
    {
    }

    /** The client hello hook: holds the request while the server's offer is fetched. */
    public static boolean holdRequest(BridgeSession session, List<NetworkModInfo> serverMods)
    {
        if ("false".equalsIgnoreCase(System.getProperty(PROPERTY, "true")) || Boolean.getBoolean("weaver.hub"))
        {
            return false;
        }
        List<Need> needs = needs(serverMods);
        if (needs.isEmpty())
        {
            return false;
        }
        Connection connection = GameNetworkBridge.connectionOf(session);
        if (connection == null)
        {
            return false;
        }
        Job job = new Job(connection, session, needs);
        JOBS.put(connection, job);
        log("[weaver] MOD SYNC asking server=" + job.server + " needs=" + needs);
        job.send(ModSyncProtocol.list());
        TIMER.schedule(() -> Minecraft.getInstance().execute(job::timeout), 15, TimeUnit.SECONDS);
        return true;
    }

    /** Handles one clientbound {@code weaver:mod_sync} message, on the client thread. */
    public static void onPayload(Connection connection, byte[] body)
    {
        Job job = JOBS.get(connection);
        if (job == null)
        {
            return;
        }
        ModSyncProtocol.Message message;
        try
        {
            message = ModSyncProtocol.read(body);
        }
        catch (IllegalArgumentException malformed)
        {
            job.fail("the server sent a malformed reply (" + malformed.getMessage() + ")");
            return;
        }
        job.on(message);
    }

    /**
     * Holds a configuration step while the connection's sync is open; it runs once
     * the handshake request has been sent.
     *
     * @return whether the step was held
     */
    public static boolean defer(Connection connection, Runnable step)
    {
        Job job = connection == null ? null : JOBS.get(connection);
        if (job == null)
        {
            return false;
        }
        job.deferred.add(step);
        return true;
    }

    /** Forgets the connection's job when it closes; a half-downloaded file is deleted. */
    public static void forget(Connection connection)
    {
        Job job = JOBS.remove(connection);
        if (job != null)
        {
            job.closed();
        }
    }

    /** The mods the server announced that this client cannot join with. */
    public static List<Need> needs(List<NetworkModInfo> serverMods)
    {
        Map<String, String> local = new HashMap<>();
        for (WeaverMods.Mod mod : WeaverMods.loaded())
        {
            if ("both".equals(mod.side()))
            {
                local.put(mod.id(), mod.version());
            }
        }
        List<Need> needs = new ArrayList<>();
        for (NetworkModInfo mod : serverMods)
        {
            String version = local.get(mod.id());
            if (version == null)
            {
                needs.add(new Need(mod.id(), mod.version(), null));
            }
            else if (!WeaverMods.networkCompatible(mod.id(), version, mod.version())
                    || !WeaverMods.clientAcceptsServer(mod.id(), version, mod.version()))
            {
                needs.add(new Need(mod.id(), mod.version(), version));
            }
        }
        return List.copyOf(needs);
    }

    static void log(String line)
    {
        System.out.println(line);
    }

    /** One sync, from the request to the plan. Its public methods are for {@link ModSyncScreen}. */
    public static final class Job
    {
        /** Where a sync stands. */
        public enum State
        {
            ASKED, OFFERED, DOWNLOADING, DONE, RELEASED, FAILED
        }

        /** A line of the consent list. */
        public record Line(String text, long size)
        {
        }

        private final Connection connection;
        private final BridgeSession session;
        private final List<Need> needs;
        private final String server;
        private volatile State state = State.ASKED;
        private final List<ModSyncPlan.Step> steps = new ArrayList<>();
        private final List<ModSyncProtocol.Entry> downloads = new ArrayList<>();
        private final List<Line> lines = new ArrayList<>();
        private final List<Runnable> deferred = new ArrayList<>();
        private long totalBytes;
        private long doneBytes;
        private int index;
        private OutputStream out;
        private MessageDigest digest;
        private long expected;

        Job(Connection connection, BridgeSession session, List<Need> needs)
        {
            this.connection = connection;
            this.session = session;
            this.needs = needs;
            this.server = address(connection.getRemoteAddress());
        }

        public String server()
        {
            return server;
        }

        public State state()
        {
            return state;
        }

        public List<Line> lines()
        {
            return List.copyOf(lines);
        }

        public long totalBytes()
        {
            return totalBytes;
        }

        /** Downloaded so far, 0 to 1. */
        public double progress()
        {
            return totalBytes == 0 ? 1.0 : (double) doneBytes / totalBytes;
        }

        /** {@code n of m: file} while downloading. */
        public String current()
        {
            if (state != State.DOWNLOADING || index >= downloads.size())
            {
                return "";
            }
            return (index + 1) + "/" + downloads.size() + ": " + downloads.get(index).name();
        }

        /** The player agreed: fetch everything. */
        public void accept()
        {
            if (state != State.OFFERED)
            {
                return;
            }
            state = State.DOWNLOADING;
            log("[weaver] MOD SYNC accepted server=" + server + " files=" + downloads.size() + " bytes=" + totalBytes);
            next();
        }

        /** The player stopped a download: nothing is installed and the connection closes. */
        public void abort()
        {
            if (state == State.DOWNLOADING)
            {
                fail("stopped by the player");
            }
        }

        /** The player declined: the handshake goes on and the server decides. */
        public void decline()
        {
            if (state == State.OFFERED)
            {
                log("[weaver] MOD SYNC declined server=" + server);
                release();
            }
        }

        void on(ModSyncProtocol.Message message)
        {
            switch (message.type())
            {
                case ModSyncProtocol.OFFER -> offered(message.entries());
                case ModSyncProtocol.CHUNK -> chunk(message);
                case ModSyncProtocol.ERROR -> fail("the server refused: " + message.reason());
                default -> fail("unexpected reply " + message.type());
            }
        }

        void timeout()
        {
            if (state == State.ASKED)
            {
                log("[weaver] MOD SYNC no-offer server=" + server + " action=join-as-usual");
                release();
            }
        }

        void closed()
        {
            closeOut();
            if (state == State.DOWNLOADING)
            {
                state = State.FAILED;
                deleteParts();
            }
        }

        private void offered(List<ModSyncProtocol.Entry> offer)
        {
            if (state != State.ASKED)
            {
                return;
            }
            String unsatisfied;
            try
            {
                unsatisfied = plan(offer);
            }
            catch (IllegalArgumentException unsafe)
            {
                unsatisfied = "unusable offer (" + unsafe.getMessage() + ")";
            }
            if (unsatisfied != null)
            {
                log("[weaver] MOD SYNC cannot-help server=" + server + " reason=" + unsatisfied + " action=join-as-usual");
                release();
                return;
            }
            state = State.OFFERED;
            log("[weaver] MOD SYNC offer server=" + server + " files=" + downloads.size() + " bytes=" + totalBytes
                    + " steps=" + steps.size());
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.setScreenAndShow(new ModSyncScreen(minecraft.gui.screen(), this));
        }

        /** Builds the steps from the offer; the reason it cannot help, or null. */
        private String plan(List<ModSyncProtocol.Entry> offer)
        {
            Path mods = ModSyncFiles.modsDir();
            Path config = ModSyncFiles.configDir();
            Map<String, ModSyncProtocol.Entry> modsById = new LinkedHashMap<>();
            for (ModSyncProtocol.Entry entry : offer)
            {
                if (entry.kind() == ModSyncProtocol.Kind.MOD)
                {
                    modsById.put(entry.id(), entry);
                }
            }
            Set<String> loadedHashes = new HashSet<>();
            for (WeaverMods.Mod mod : WeaverMods.loaded())
            {
                String sha = ModFingerprints.sha256(mod.id());
                if (sha != null)
                {
                    loadedHashes.add(sha);
                }
            }
            Set<String> disabledNames = new HashSet<>();
            for (Need need : needs)
            {
                ModSyncProtocol.Entry entry = modsById.get(need.id());
                if (entry == null)
                {
                    return "the server does not share " + need.id();
                }
                if (need.localVersion() != null)
                {
                    Path jar = ModSyncFiles.jar(need.id());
                    String sha = ModFingerprints.sha256(need.id());
                    if (jar != null && sha != null && mods.equals(jar.toAbsolutePath().normalize().getParent())
                            && ModSyncPlan.isJarName(jar.getFileName().toString()))
                    {
                        steps.add(new ModSyncPlan.Step(ModSyncPlan.Kind.DISABLE, sha, jar.getFileName().toString()));
                        disabledNames.add(jar.getFileName().toString());
                    }
                    else
                    {
                        return need.id() + " " + need.localVersion() + " is not a jar in the mods folder";
                    }
                }
                download(entry, ModSyncPlan.Kind.MOD, jarTarget(mods, entry, disabledNames));
                lines.add(new Line(need.localVersion() == null
                        ? "+ " + need.id() + " " + entry.version()
                        : "^ " + need.id() + " " + need.localVersion() + " -> " + entry.version(), entry.size()));
            }
            for (ModSyncProtocol.Entry entry : offer)
            {
                if (entry.kind() == ModSyncProtocol.Kind.EXTRA_MOD && !loadedHashes.contains(entry.sha256())
                        && !entry.sha256().equals(sha256(mods.resolve(entry.name()))))
                {
                    download(entry, ModSyncPlan.Kind.MOD, jarTarget(mods, entry, disabledNames));
                    lines.add(new Line("+ " + entry.name(), entry.size()));
                }
                else if (entry.kind() == ModSyncProtocol.Kind.CONFIG
                        && !entry.sha256().equals(sha256(config.resolve(entry.name()))))
                {
                    download(entry, ModSyncPlan.Kind.CONFIG, entry.name());
                    lines.add(new Line("* config/" + entry.name(), entry.size()));
                }
            }
            for (ModSyncProtocol.Entry entry : downloads)
            {
                if (entry.size() > MAX_FILE_BYTES)
                {
                    return entry.name() + " is larger than " + (MAX_FILE_BYTES >> 20) + " MiB";
                }
            }
            if (totalBytes > MAX_TOTAL_BYTES)
            {
                return "the files add up to more than " + (MAX_TOTAL_BYTES >> 20) + " MiB";
            }
            return null;
        }

        private void download(ModSyncProtocol.Entry entry, ModSyncPlan.Kind kind, String target)
        {
            steps.add(new ModSyncPlan.Step(kind, entry.sha256(), target));
            if (downloads.stream().noneMatch(known -> known.sha256().equals(entry.sha256())))
            {
                downloads.add(entry);
                totalBytes += entry.size();
            }
        }

        /** The offered name when it is free (or holds this very file, or is being disabled), else {@code id-sha8.jar}. */
        private static String jarTarget(Path mods, ModSyncProtocol.Entry entry, Set<String> disabledNames)
        {
            Path existing = mods.resolve(entry.name());
            if (!Files.exists(existing) || disabledNames.contains(entry.name())
                    || entry.sha256().equals(sha256(existing)))
            {
                return entry.name();
            }
            String base = entry.id().isEmpty() ? "mod" : entry.id().replaceAll("[^A-Za-z0-9._+-]", "_");
            return base + "-" + entry.sha256().substring(0, 8) + ".jar";
        }

        private void next()
        {
            Path pending = pendingDir();
            while (index < downloads.size())
            {
                ModSyncProtocol.Entry entry = downloads.get(index);
                Path staged = pending.resolve(entry.sha256() + ".bin");
                if (entry.sha256().equals(sha256(staged)))
                {
                    doneBytes += entry.size();
                    index++;
                    continue;
                }
                try
                {
                    Files.createDirectories(pending);
                    out = Files.newOutputStream(pending.resolve(entry.sha256() + ".part"), StandardOpenOption.CREATE,
                            StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
                    digest = MessageDigest.getInstance("SHA-256");
                }
                catch (IOException | NoSuchAlgorithmException failure)
                {
                    fail("cannot write " + pending + ": " + failure.getMessage());
                    return;
                }
                expected = 0;
                send(ModSyncProtocol.fetch(entry.sha256(), 0));
                return;
            }
            finish();
        }

        private void chunk(ModSyncProtocol.Message message)
        {
            if (state != State.DOWNLOADING || index >= downloads.size())
            {
                return;
            }
            ModSyncProtocol.Entry entry = downloads.get(index);
            if (!entry.sha256().equals(message.sha256()) || message.offset() != expected
                    || message.total() != entry.size())
            {
                fail("the server sent a chunk that does not belong to " + entry.name());
                return;
            }
            try
            {
                out.write(message.data());
            }
            catch (IOException failure)
            {
                fail("cannot write " + entry.name() + ": " + failure.getMessage());
                return;
            }
            digest.update(message.data());
            expected += message.data().length;
            doneBytes += message.data().length;
            if (expected < entry.size())
            {
                if (message.data().length == 0)
                {
                    fail("the server sent an empty chunk for " + entry.name());
                    return;
                }
                send(ModSyncProtocol.fetch(entry.sha256(), expected));
                return;
            }
            closeOut();
            String actual = ModSyncPlan.hex(digest.digest());
            Path part = pendingDir().resolve(entry.sha256() + ".part");
            if (!actual.equals(entry.sha256()))
            {
                fail(entry.name() + " does not match its SHA-256 (got " + actual + ")");
                return;
            }
            try
            {
                Files.move(part, pendingDir().resolve(entry.sha256() + ".bin"), StandardCopyOption.REPLACE_EXISTING);
            }
            catch (IOException failure)
            {
                fail("cannot stage " + entry.name() + ": " + failure.getMessage());
                return;
            }
            index++;
            next();
        }

        private void finish()
        {
            Path planFile = pendingDir().resolve(ModSyncPlan.FILE);
            List<ModSyncPlan.Step> all = new ArrayList<>();
            try
            {
                if (Files.isRegularFile(planFile))
                {
                    // an earlier sync not applied yet: keep its steps unless this one replaces them
                    for (ModSyncPlan.Step old : ModSyncPlan.read(planFile).steps())
                    {
                        if (steps.stream().noneMatch(step -> step.kind() == old.kind()
                                && step.target().equals(old.target())))
                        {
                            all.add(old);
                        }
                    }
                }
                all.addAll(steps);
                ModSyncPlan.write(planFile, server, all);
            }
            catch (IOException | RuntimeException failure)
            {
                fail("cannot write the install plan: " + failure.getMessage());
                return;
            }
            state = State.DONE;
            JOBS.remove(connection);
            log("[weaver] MOD SYNC downloaded server=" + server + " files=" + downloads.size() + " bytes=" + totalBytes
                    + " plan=" + planFile);
            connection.disconnect(Component.translatableWithFallback("weaver.sync.downloaded",
                    "Weaver downloaded %s file(s) from this server and checked each one. Restart Minecraft to "
                            + "install them, then join again.", downloads.size()));
        }

        private void release()
        {
            state = State.RELEASED;
            JOBS.remove(connection);
            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.gui.screen() instanceof ModSyncScreen screen)
            {
                minecraft.setScreenAndShow(screen.previous());
            }
            session.releaseRequest();
            List<Runnable> held = List.copyOf(deferred);
            deferred.clear();
            held.forEach(Runnable::run);
        }

        private void fail(String reason)
        {
            log("[weaver] MOD SYNC failed server=" + server + " reason=" + reason);
            state = State.FAILED;
            JOBS.remove(connection);
            closeOut();
            deleteParts();
            connection.disconnect(Component.translatableWithFallback("weaver.sync.failed",
                    "Weaver could not download this server's mods: %s. Nothing was installed.", reason));
        }

        private void send(byte[] body)
        {
            connection.send(new ServerboundCustomPayloadPacket(new ModSyncPayload(body)));
        }

        private void closeOut()
        {
            if (out != null)
            {
                try
                {
                    out.close();
                }
                catch (IOException ignored)
                {
                    // the file is deleted or rewritten anyway
                }
                out = null;
            }
        }

        private void deleteParts()
        {
            for (ModSyncProtocol.Entry entry : downloads)
            {
                try
                {
                    Files.deleteIfExists(pendingDir().resolve(entry.sha256() + ".part"));
                }
                catch (IOException ignored)
                {
                    // a leftover part file is overwritten by the next try
                }
            }
        }
    }

    static Path pendingDir()
    {
        return ModSyncFiles.dataDir().resolve("sync").resolve("pending");
    }

    static String sha256(Path file)
    {
        if (!Files.isRegularFile(file))
        {
            return null;
        }
        try (var in = Files.newInputStream(file))
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) > 0; )
            {
                digest.update(buffer, 0, read);
            }
            return ModSyncPlan.hex(digest.digest());
        }
        catch (IOException | NoSuchAlgorithmException unreadable)
        {
            return null;
        }
    }

    static String address(SocketAddress remote)
    {
        if (remote instanceof InetSocketAddress inet)
        {
            return inet.getHostString() + ":" + inet.getPort();
        }
        return remote == null ? "unknown" : remote.toString().toLowerCase(Locale.ROOT);
    }
}
