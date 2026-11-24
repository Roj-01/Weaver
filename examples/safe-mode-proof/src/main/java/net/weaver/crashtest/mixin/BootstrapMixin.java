package net.weaver.crashtest.mixin;

import net.minecraft.server.Bootstrap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Bootstrap.class)
public abstract class BootstrapMixin {
    @Inject(method = "bootStrap", at = @At("HEAD"))
    private static void crashtest$breakTheStart(CallbackInfo callback) {
        if ("1".equals(System.getenv("WEAVER_CRASHTEST"))) {
            throw new IllegalStateException("crashtest broke the start on purpose");
        }
    }
}
