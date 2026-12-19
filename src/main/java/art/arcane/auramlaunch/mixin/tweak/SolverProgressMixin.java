package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.LoadingWork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "art.arcane.aurameconomy.emc.core.EconomySolver", remap = false)
abstract class SolverProgressMixin {
    @Inject(method = "attempt", at = @At("RETURN"), require = 0)
    private void auram$afterPass(CallbackInfoReturnable<?> callback) {
        LoadingWork.completedPass();
    }
}
