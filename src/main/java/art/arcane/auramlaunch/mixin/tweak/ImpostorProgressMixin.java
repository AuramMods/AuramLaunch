package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "fr.clixmods.livinghorizon.render.impostor.GlBake", remap = false)
abstract class ImpostorProgressMixin {
    @Inject(method = "download", at = @At("HEAD"), require = 0)
    private static void auram$betweenDownloads(CallbackInfoReturnable<int[]> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
