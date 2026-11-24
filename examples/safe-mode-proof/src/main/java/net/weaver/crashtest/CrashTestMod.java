package net.weaver.crashtest;

import net.weaver.api.ModContext;
import net.weaver.api.WeaverMod;

/** A mod that breaks the game's start on purpose (when WEAVER_CRASHTEST=1), to test safe mode. */
public final class CrashTestMod implements WeaverMod {
    @Override
    public void onInitialize(ModContext context) {
        context.log("crashtest loaded; it breaks the start when WEAVER_CRASHTEST=1");
    }
}
