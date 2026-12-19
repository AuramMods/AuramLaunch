package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "art.arcane.aurameconomy.emc.core.Publisher", remap = false)
abstract class PublisherProgressMixin {
    @Inject(method = {"integerPass", "repairRound"}, at = @At("HEAD"), require = 0)
    private void auram$round(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }
}
