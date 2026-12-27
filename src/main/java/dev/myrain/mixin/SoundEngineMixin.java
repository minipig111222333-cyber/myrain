package dev.myrain.mixin;

import dev.myrain.Config;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SoundEngine.class)
public class SoundEngineMixin {
    @Inject(method = "play", at = @At("HEAD"), cancellable = true)
    private void myrain$muteRain(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
        if (!Config.INSTANCE.rainSound && instance.getIdentifier().getPath().startsWith("weather.rain")) {
            cir.setReturnValue(SoundEngine.PlayResult.NOT_STARTED);
        }
    }
}
