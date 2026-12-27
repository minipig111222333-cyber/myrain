package dev.myrain.mixin;

import dev.myrain.Config;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Меняем только то, что видит клиент. Серверный мир не трогаем.
@Mixin(Level.class)
public class LevelMixin {
    @Shadow protected float rainLevel;

    @Inject(method = "getRainLevel", at = @At("HEAD"), cancellable = true)
    private void myrain$rain(float partialTick, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ClientLevel && (Config.INSTANCE.rain || Config.INSTANCE.thunder)) {
            cir.setReturnValue(1.0F);
        }
    }

    @Inject(method = "getThunderLevel", at = @At("HEAD"), cancellable = true)
    private void myrain$thunder(float partialTick, CallbackInfoReturnable<Float> cir) {
        if ((Object) this instanceof ClientLevel && Config.INSTANCE.thunder) {
            cir.setReturnValue(1.0F);
        }
    }

    // фейковый дождь не должен влиять на механики (например трезубец с тягуном)
    @Inject(method = "isRainingAt", at = @At("HEAD"), cancellable = true)
    private void myrain$noGameplay(BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ClientLevel && this.rainLevel <= 0.2F) {
            cir.setReturnValue(false);
        }
    }
}
