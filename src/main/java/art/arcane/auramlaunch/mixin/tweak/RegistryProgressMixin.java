package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import net.minecraft.resources.RegistryDataLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RegistryDataLoader.class)
abstract class RegistryProgressMixin {
    @Inject(method = "loadRegistryContents", at = @At("HEAD"))
    private static void auram$registry(CallbackInfo callback) {
        ClientLoadingProgress.checkpoint(ClientLoadingProgress.Phase.REGISTRIES);
    }

    @Inject(method = "loadRegistryContents", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;", remap = false))
    private static void auram$entry(CallbackInfo callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
