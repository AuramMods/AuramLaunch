package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = {"me.cortex.voxy.client.core.gl.GlBuffer", "me.cortex.voxy.client.core.gl.GlTexture"}, remap = false)
abstract class TerrainBufferProgressMixin {
    @Inject(method = "zero", at = @At("HEAD"), require = 0)
    private void auram$betweenBuffers(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
