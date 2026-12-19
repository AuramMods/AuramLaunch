package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.cortex.voxy.client.core.rendering.util.UploadStream", remap = false)
abstract class TerrainUploadProgressMixin {
    @Inject(method = "commit", at = @At("HEAD"), require = 0)
    private void auram$betweenUploads(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
