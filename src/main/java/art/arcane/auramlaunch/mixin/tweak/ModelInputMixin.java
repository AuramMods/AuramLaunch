package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.io.BufferedInputStream;
import java.io.InputStream;

@Pseudo
@Mixin(targets = "dev.portalix.client.gun.model.GunModelLoader", remap = false)
abstract class ModelInputMixin {
    @ModifyArg(method = "load", at = @At(value = "INVOKE", target = "Ljava/io/DataInputStream;<init>(Ljava/io/InputStream;)V"), require = 0)
    private static InputStream auram$bufferInflatedModel(InputStream input) {
        return ClientLoadingProgress.current() == null ? input : new BufferedInputStream(input);
    }
}
