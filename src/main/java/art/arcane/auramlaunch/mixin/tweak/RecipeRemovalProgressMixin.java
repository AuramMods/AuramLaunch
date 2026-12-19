package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.blamejared.crafttweaker.api.recipe.RecipeList", remap = false)
abstract class RecipeRemovalProgressMixin {
    @Inject(method = "removeByRecipeTest", at = @At("HEAD"), require = 0)
    private void auram$betweenRemovals(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
