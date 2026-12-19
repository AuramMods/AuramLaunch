package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreateWorldScreen.class)
abstract class CreateWorldProgressMixin {
    @Inject(method = "openFresh", at = @At("HEAD"))
    private static void auram$prepareWorldData(CallbackInfo ci) {
        ClientLoadingProgress.prepareWorld();
    }

    @Inject(method = "createNewWorld", at = @At("HEAD"))
    private void auram$startWorldCreation(CallbackInfo ci) {
        ClientLoadingProgress.createWorld();
    }
}
