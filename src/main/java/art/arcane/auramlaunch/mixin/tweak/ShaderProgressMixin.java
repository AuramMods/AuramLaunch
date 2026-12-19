package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.pipeline.transform.TransformPatcher", remap = false)
abstract class ShaderProgressMixin {
    @Inject(method = "transform", at = @At("HEAD"), require = 0)
    private static void auram$betweenPrograms(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
