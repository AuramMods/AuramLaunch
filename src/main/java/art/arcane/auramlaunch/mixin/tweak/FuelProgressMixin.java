package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"cofh.thermal.core.util.managers.dynamo.StirlingFuelManager",
        "cofh.thermal.core.util.managers.dynamo.GourmandFuelManager"}, remap = false)
abstract class FuelProgressMixin {
    @Inject(method = "createConvertedRecipes", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;"), require = 0)
    private void auram$betweenFuels(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
