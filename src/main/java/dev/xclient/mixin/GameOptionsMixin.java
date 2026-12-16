package dev.xclient.mixin;

import dev.xclient.BrightnessController;
import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameOptions.class)
public abstract class GameOptionsMixin {
    @Inject(method = "write()V", at = @At("HEAD"))
    private void xclient$beforeWrite(CallbackInfo ci) {
        BrightnessController.beforeOptionsWrite((GameOptions) (Object) this);
    }

    @Inject(method = "write()V", at = @At("RETURN"))
    private void xclient$afterWrite(CallbackInfo ci) {
        BrightnessController.afterOptionsWrite((GameOptions) (Object) this);
    }
}
