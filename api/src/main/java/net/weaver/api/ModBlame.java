package net.weaver.api;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.weaver.api.annotation.Internal;
import net.weaver.api.network.ModFingerprints;
import net.weaver.api.network.ModSyncFiles;
import net.weaver.api.profile.ModProfiler;

/**
 * Names the mod behind a crash.
 *
 * <p>Walks the failure and its causes, frame by frame, and stops at the first frame that belongs
 * to a mod:</p>
 * <ul>
 *   <li>a class from a mod's jar;</li>
 *   <li>or a method a mod's mixin added to a game class. Mixin marks those with
 *       {@code @MixinMerged(mixin = ...)}, which names the mixin class, and through it the mod.
 *       A plain stack trace only shows the game class there.</li>
 * </ul>
 * <p>The JDK, the game, Weaver itself and common libraries are skipped.</p>
 *
 * <p>A crash during boot is also written to {@code <data>/safe-mode/suspect.txt}, so the next
 * start can leave that mod out (safe mode, run by the loader).</p>
 */
@Internal
public final class ModBlame
{
    /** The folder safe mode keeps its files in, under Weaver's data folder. */
    public static final String SAFE_MODE_DIR = "safe-mode";
    /** Present while a boot is under way; the loader deletes it when boot completes. */
    public static final String BOOTING = "booting";
    /** The mod blamed for the last crash during boot. */
    public static final String SUSPECT = "suspect.txt";

    private static final String[] FRAMEWORK = {
            "java.", "javax.", "jdk.", "sun.", "com.sun.", "net.minecraft.", "com.mojang.", "net.weaver.",
            "org.spongepowered.", "com.llamalad7.", "it.unimi.", "com.google.", "io.netty.", "org.apache.",
            "org.slf4j.", "org.objectweb.", "org.joml.", "org.lwjgl.", "com.electronwill."};

    private ModBlame()
    {
    }

    /**
     * The mod found responsible.
     *
     * @param mod     its id
     * @param version its version, or {@code ?}
     * @param where   the frame, as the stack trace prints it
     * @param how     {@code class} (the mod's own code) or {@code mixin <class>} (code its mixin
     *                added to a game class)
     */
    public record Blame(String mod, String version, String where, String how)
    {
        /** One line for logs and crash reports. */
        public String describe()
        {
            return mod + " " + version + " (" + how + ", at " + where + ")";
        }
    }

    /**
     * The mod behind {@code failure}, or {@code null}. Stack frames come first. When every frame is
     * the game's or the loader's (the game rejected something a mod registered: a duplicate id, a
     * broken creative tab), the error messages are searched for a loaded mod's id used as a
     * namespace ({@code mod:...}) or in a translation key ({@code ....mod} / {@code mod....}).
     */
    public static Blame of(Throwable failure)
    {
        Set<Throwable> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Throwable current = failure; current != null && seen.add(current); current = current.getCause())
        {
            for (StackTraceElement frame : current.getStackTrace())
            {
                Blame blame = blame(frame);
                if (blame != null)
                {
                    return blame;
                }
            }
        }
        seen.clear();
        for (Throwable current = failure; current != null && seen.add(current); current = current.getCause())
        {
            Blame named = named(current.getMessage());
            if (named != null)
            {
                return named;
            }
        }
        return null;
    }

    /** A loaded mod whose id the message uses as a namespace or in a translation key. */
    static Blame named(String message)
    {
        if (message == null || message.isEmpty())
        {
            return null;
        }
        for (WeaverMods.Mod mod : WeaverMods.loaded())
        {
            String id = mod.id();
            if (id.length() < 3 || id.equals("minecraft") || id.equals("weaver"))
            {
                continue;
            }
            java.util.regex.Matcher matcher = java.util.regex.Pattern.compile(
                    "(?<![A-Za-z0-9_-])" + java.util.regex.Pattern.quote(id) + "(?=[:.])|(?<=\\.)"
                            + java.util.regex.Pattern.quote(id) + "(?![A-Za-z0-9_-])").matcher(message);
            if (matcher.find())
            {
                String quoted = message.length() > 160 ? message.substring(0, 160) + "..." : message;
                return new Blame(id, mod.version(), "\"" + quoted + "\"", "named in the error");
            }
        }
        return null;
    }

    private static Blame blame(StackTraceElement frame)
    {
        String name = frame.getClassName();
        String method = frame.getMethodName();
        boolean merged = method.indexOf('$') > 0 && name.startsWith("net.minecraft.");
        if (!merged && framework(name))
        {
            return null;
        }
        Class<?> type = find(name);
        if (type == null)
        {
            return null;
        }
        String mod;
        String how;
        if (merged)
        {
            String mixin = mixinOf(type, method);
            // the mixin class itself may not be loaded (Mixin forbids it): read where its file is
            mod = mixin == null ? null : ModProfiler.ownerOfClassFile(mixin);
            if (mod == null)
            {
                return null;
            }
            how = "mixin " + mixin;
        }
        else
        {
            mod = ModProfiler.ownerOf(type);
            how = "class";
        }
        if (mod.equals("minecraft") || mod.equals("weaver") || mod.startsWith("other:"))
        {
            return null;
        }
        String version = WeaverMods.find(mod).map(WeaverMods.Mod::version).orElse("?");
        return new Blame(mod, version, frame.toString(), how);
    }

    private static boolean framework(String name)
    {
        for (String prefix : FRAMEWORK)
        {
            if (name.startsWith(prefix))
            {
                return true;
            }
        }
        return false;
    }

    private static Class<?> find(String name)
    {
        for (ClassLoader loader : new ClassLoader[] {Thread.currentThread().getContextClassLoader(),
                ModBlame.class.getClassLoader(), ClassLoader.getSystemClassLoader()})
        {
            if (loader == null)
            {
                continue;
            }
            try
            {
                return Class.forName(name, false, loader);
            }
            catch (ClassNotFoundException | LinkageError notHere)
            {
                // next loader
            }
        }
        return null;
    }

    /** The mixin class that added method {@code name} to {@code type}, from its {@code @MixinMerged}. */
    static String mixinOf(Class<?> type, String name)
    {
        try
        {
            for (Method method : type.getDeclaredMethods())
            {
                if (!method.getName().equals(name))
                {
                    continue;
                }
                for (Annotation annotation : method.getDeclaredAnnotations())
                {
                    if (annotation.annotationType().getName().equals(
                            "org.spongepowered.asm.mixin.transformer.meta.MixinMerged"))
                    {
                        Object mixin = annotation.annotationType().getMethod("mixin").invoke(annotation);
                        return mixin == null ? null : mixin.toString();
                    }
                }
            }
        }
        catch (ReflectiveOperationException | RuntimeException | LinkageError unreadable)
        {
            return null;
        }
        return null;
    }

    /**
     * Reports a crash: logs the mod found responsible and, when it happened during boot, leaves
     * it for safe mode. Never throws.
     *
     * @param failure what crashed
     * @param context where it was caught, for the log
     * @return the blame, or {@code null}
     */
    public static Blame crashed(Throwable failure, String context)
    {
        try
        {
            Blame blame = of(failure);
            if (blame == null)
            {
                System.out.println("[weaver] CRASH SUSPECT none context=" + context + " reason=" + failure);
                return null;
            }
            Path dir = ModSyncFiles.dataDir().resolve(SAFE_MODE_DIR);
            boolean duringBoot = Files.exists(dir.resolve(BOOTING));
            System.out.println("[weaver] CRASH SUSPECT mod=" + blame.mod() + " version=" + blame.version()
                    + " how=" + blame.how() + " at=" + blame.where() + " context=" + context
                    + " during-boot=" + duringBoot);
            if (duringBoot)
            {
                String sha = ModFingerprints.sha256(blame.mod());
                String reason = String.valueOf(failure).replace('\n', ' ').replace('\r', ' ');
                if (reason.length() > 300)
                {
                    reason = reason.substring(0, 300);
                }
                String text = "mod=" + blame.mod() + "\nversion=" + blame.version() + "\nsha256="
                        + (sha == null ? "" : sha) + "\nhow=" + blame.how() + "\nat=" + blame.where()
                        + "\nreason=" + reason + "\ntime=" + Instant.now() + "\n";
                Files.createDirectories(dir);
                Path temp = dir.resolve(SUSPECT + ".tmp");
                Files.writeString(temp, text, StandardCharsets.UTF_8);
                Files.move(temp, dir.resolve(SUSPECT), StandardCopyOption.REPLACE_EXISTING);
            }
            return blame;
        }
        catch (IOException | RuntimeException | LinkageError ignored)
        {
            return null;
        }
    }
}
