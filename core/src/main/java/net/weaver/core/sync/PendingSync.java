package net.weaver.core.sync;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.weaver.api.network.ModSyncPlan;

/**
 * Applies a mod sync plan left by the previous run, before the loader reads the
 * mods folder.
 *
 * <p>The client stages every file a server sent under
 * {@code <data>/sync/pending/<sha256>.bin} and writes {@code plan.txt} only once
 * all of them arrived and matched their SHA-256. Here every staged file is hashed
 * again, and the jars to disable must still be the ones the plan names; if any
 * staged file is missing or differs, nothing is applied and the plan is kept as
 * {@code plan.failed} for inspection. Replaced jars move to {@code mods-disabled}
 * next to the mods folder; replaced config files are copied to
 * {@code <data>/sync/backup/<time>/} first.</p>
 */
public final class PendingSync
{
    private PendingSync()
    {
    }

    /** What happened. */
    public record Result(boolean applied, int mods, int configs, int disabled, String reason)
    {
        static Result nothing()
        {
            return new Result(false, 0, 0, 0, "no plan");
        }
    }

    /** The staging folder for a data folder. */
    public static Path pendingDir(Path dataDir)
    {
        return dataDir.resolve("sync").resolve("pending");
    }

    /** Applies the pending plan, if any. Never throws; failures are logged and reported. */
    public static Result apply(Path modsDir, Path configDir, Path dataDir, Consumer<String> log)
    {
        Path pending = pendingDir(dataDir);
        Path planFile = pending.resolve(ModSyncPlan.FILE);
        if (!Files.isRegularFile(planFile))
        {
            return Result.nothing();
        }
        ModSyncPlan.Read plan;
        try
        {
            plan = ModSyncPlan.read(planFile);
        }
        catch (IOException | RuntimeException bad)
        {
            return fail(planFile, "unreadable plan: " + bad.getMessage(), log);
        }
        // check everything before changing anything
        for (ModSyncPlan.Step step : plan.steps())
        {
            if (step.kind() == ModSyncPlan.Kind.DISABLE)
            {
                continue;
            }
            Path staged = pending.resolve(step.sha256() + ".bin");
            String actual = sha256(staged);
            if (!step.sha256().equals(actual))
            {
                return fail(planFile, "staged file " + step.target() + " is "
                        + (actual == null ? "missing" : "corrupt (sha256 " + actual + ")"), log);
            }
        }
        Path disabledDir = modsDir.toAbsolutePath().normalize().resolveSibling("mods-disabled");
        Path backupDir = dataDir.resolve("sync").resolve("backup")
                .resolve(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss")));
        int mods = 0;
        int configs = 0;
        int disabled = 0;
        List<String> skipped = new ArrayList<>();
        try
        {
            Files.createDirectories(modsDir);
            for (ModSyncPlan.Step step : plan.steps())
            {
                if (step.kind() != ModSyncPlan.Kind.DISABLE)
                {
                    continue;
                }
                Path jar = modsDir.resolve(step.target());
                if (!step.sha256().equals(sha256(jar)))
                {
                    // the player changed or removed it since: leave it alone
                    skipped.add(step.target());
                    continue;
                }
                Files.createDirectories(disabledDir);
                Files.move(jar, free(disabledDir.resolve(step.target())));
                disabled++;
            }
            for (ModSyncPlan.Step step : plan.steps())
            {
                Path staged = pending.resolve(step.sha256() + ".bin");
                switch (step.kind())
                {
                    case MOD ->
                    {
                        Path target = modsDir.resolve(step.target());
                        if (Files.exists(target) && !step.sha256().equals(sha256(target)))
                        {
                            Files.createDirectories(disabledDir);
                            Files.move(target, free(disabledDir.resolve(step.target())));
                            disabled++;
                        }
                        install(staged, target);
                        mods++;
                    }
                    case CONFIG ->
                    {
                        Path target = configDir.resolve(step.target()).normalize();
                        if (!target.startsWith(configDir.normalize()))
                        {
                            throw new IOException("config path escapes the config folder: " + step.target());
                        }
                        if (Files.exists(target))
                        {
                            Path backup = backupDir.resolve(step.target());
                            Files.createDirectories(backup.getParent());
                            Files.copy(target, backup, StandardCopyOption.REPLACE_EXISTING);
                        }
                        Files.createDirectories(target.getParent());
                        install(staged, target);
                        configs++;
                    }
                    case DISABLE ->
                    {
                    }
                }
            }
            for (ModSyncPlan.Step step : plan.steps())
            {
                Files.deleteIfExists(pending.resolve(step.sha256() + ".bin"));
            }
            Files.deleteIfExists(planFile);
        }
        catch (IOException | RuntimeException failure)
        {
            return fail(planFile, "apply failed after " + (mods + configs + disabled) + " steps: " + failure, log);
        }
        log.accept("[weaver] MOD SYNC APPLIED server=" + plan.server() + " mods=" + mods + " configs=" + configs
                + " disabled=" + disabled + (skipped.isEmpty() ? "" : " left-alone=" + skipped));
        return new Result(true, mods, configs, disabled, "");
    }

    private static void install(Path staged, Path target) throws IOException
    {
        Path temp = target.resolveSibling(target.getFileName() + ".weaver-sync.tmp");
        Files.copy(staged, temp, StandardCopyOption.REPLACE_EXISTING);
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
    }

    /** {@code wanted}, or {@code name-2.jar}, {@code name-3.jar}... when it is taken. */
    private static Path free(Path wanted)
    {
        if (!Files.exists(wanted))
        {
            return wanted;
        }
        String name = wanted.getFileName().toString();
        int dot = name.lastIndexOf('.');
        String stem = dot > 0 ? name.substring(0, dot) : name;
        String ext = dot > 0 ? name.substring(dot) : "";
        for (int i = 2; ; i++)
        {
            Path candidate = wanted.resolveSibling(stem + "-" + i + ext);
            if (!Files.exists(candidate))
            {
                return candidate;
            }
        }
    }

    private static Result fail(Path planFile, String reason, Consumer<String> log)
    {
        log.accept("[weaver] MOD SYNC NOT APPLIED reason=" + reason + " plan=" + planFile.resolveSibling("plan.failed"));
        try
        {
            Files.move(planFile, planFile.resolveSibling("plan.failed"), StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException ignored)
        {
            // the log line above already reports the failure
        }
        return new Result(false, 0, 0, 0, reason);
    }

    /** The file's SHA-256, or null when it cannot be read. */
    public static String sha256(Path file)
    {
        if (!Files.isRegularFile(file))
        {
            return null;
        }
        try (InputStream in = Files.newInputStream(file))
        {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[64 * 1024];
            for (int read; (read = in.read(buffer)) > 0; )
            {
                digest.update(buffer, 0, read);
            }
            return ModSyncPlan.hex(digest.digest());
        }
        catch (IOException | NoSuchAlgorithmException failure)
        {
            return null;
        }
    }
}
