package art.arcane.auramlaunch.mixin.jei;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "art.arcane.auramindex.client.jei.JeiStartWork", remap = false)
abstract class IndexProgressMixin {
    @Inject(method = "enqueueBatchedRecipeRegistration", at = @At("HEAD"), require = 0)
    private static void auram$indexing(CallbackInfo callback) {
        ClientLoadingProgress.checkpoint(ClientLoadingProgress.Phase.INDEX_RECIPES);
    }

    @Inject(method = "hasTime", at = @At("HEAD"), require = 0)
    private static void auram$betweenJobs(CallbackInfoReturnable<Boolean> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
