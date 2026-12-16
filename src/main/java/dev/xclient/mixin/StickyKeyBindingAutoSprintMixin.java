package dev.xclient.mixin;

import dev.xclient.autosprintfix.AutoSprintFixState;
import net.minecraft.client.option.StickyKeyBinding;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(StickyKeyBinding.class)
public abstract class StickyKeyBindingAutoSprintMixin {
    @Inject(method = "untoggle", at = @At("HEAD"), cancellable = true)
    private void xclient$keepStickySprintDuringRespawn(CallbackInfo ci) {
        if (AutoSprintFixState.shouldPreserveStickySprint()) {
            ci.cancel();
        }
    }
}
