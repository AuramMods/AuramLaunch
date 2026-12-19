package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.cortex.voxy.client.core.model.bakery.SoftwareModelTextureBakery", remap = false)
abstract class TerrainTextureProgressMixin {
    @Inject(method = "setupTexture", at = {@At("HEAD"), @At("RETURN")}, require = 0)
    private void auram$aroundReadback(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
