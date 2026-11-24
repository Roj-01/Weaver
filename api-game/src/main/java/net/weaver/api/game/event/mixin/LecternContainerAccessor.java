package net.weaver.api.game.event.mixin;

import net.minecraft.world.level.block.entity.LecternBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The lectern behind a lectern's book container, for {@code LecternBookEvent} {@code TAKE}. */
@Mixin(targets = "net.minecraft.world.level.block.entity.LecternBlockEntity$1")
public interface LecternContainerAccessor {
    @Accessor("this$0")
    LecternBlockEntity weaver$lectern();
}
