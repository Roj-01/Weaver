package net.weaver.api.game.event.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.vault.VaultServerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Reads whether a vault rewarded a player (package-private in 26.3), for {@code VaultKeyEventsMixin}. */
@Mixin(VaultServerData.class)
public interface VaultServerDataInvoker {
    @Invoker("hasRewardedPlayer")
    boolean weaver$hasRewardedPlayer(Player player);
}
