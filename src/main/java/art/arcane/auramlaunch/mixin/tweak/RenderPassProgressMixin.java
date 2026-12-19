package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pathways.FullScreenQuadRenderer", remap = false)
abstract class RenderPassProgressMixin {
    @Inject(method = "renderQuad", at = @At("HEAD"), require = 0)
    private void auram$betweenPasses(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
