package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "art.arcane.aurameconomy.emc.core.EconomyModel", remap = false)
abstract class EconomyModelProgressMixin {
    @Inject(method = {"addRecipe", "addImplicit"}, at = @At("HEAD"), require = 0)
    private void auram$recipe(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }

    @Inject(method = {"inferDownward", "dropSoftConflicts"}, at = @At("HEAD"), require = 0)
    private void auram$inferencePass(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
