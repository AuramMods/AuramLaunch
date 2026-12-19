package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "art.arcane.auramflow.display.Display", remap = false)
abstract class LoadingDisplayMixin {
    @Inject(method = "camera", at = @At("HEAD"), cancellable = true, require = 0)
    private static void auram$useRealFramesDuringEntry(CallbackInfo callback) {
        if (ClientLoadingProgress.showingLoadingView()) callback.cancel();
    }
}
