package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "com.almostreliable.unified.recipe.RecipeTransformer", remap = false)
abstract class UnificationProgressMixin {
    @Inject(method = "unifyRecipe", at = @At("HEAD"), require = 0)
    private void auram$betweenRecipes(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }

    @Inject(method = "handleDuplicate", at = @At("HEAD"), require = 0)
    private void auram$betweenComparisons(CallbackInfoReturnable<Boolean> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
