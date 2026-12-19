package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "art.arcane.aurameconomy.emc.core.EconomySolver", remap = false)
abstract class SolverProgressMixin {
    @Unique private int auram$costChecks;

    @Inject(method = {"attempt", "repair"}, at = @At(value = "INVOKE",
            target = "Lart/arcane/aurameconomy/emc/core/EconomySolver;cost(I[D)D"), require = 0)
    private void auram$queue(CallbackInfoReturnable<?> callback) {
        if ((++auram$costChecks & 4095) == 0) ClientLoadingProgress.refreshWhileLoading();
    }

    @Inject(method = "breakCycles", at = @At("HEAD"), require = 0)
    private void auram$cycles(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }

    @Inject(method = "attempt", at = @At("RETURN"), require = 0)
    private void auram$afterPass(CallbackInfoReturnable<?> callback) {
        var attempt = ClientLoadingProgress.current();
        if (attempt != null && RenderSystem.isOnRenderThread()) attempt.solverPass();
    }
}
