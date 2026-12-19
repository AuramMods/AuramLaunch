package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import art.arcane.auram.client.launch.ClientLoadingProgress.Phase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "art.arcane.aurameconomy.emc.EmcEconomy", remap = false)
abstract class EconomyProgressMixin {
    private static final String SOLVE = "solve(Lart/arcane/aurameconomy/emc/EmcEconomy$Inputs;J)Lart/arcane/aurameconomy/emc/core/EconomyRun;";
    private static final String RUN = "Lart/arcane/aurameconomy/emc/core/EconomyRun;run(Ljava/util/function/Consumer;)Lart/arcane/aurameconomy/emc/core/EconomyRun;";

    @Inject(method = "inputs", at = @At("HEAD"), require = 0)
    private static void auram$capture(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.checkpoint(Phase.EMC_INPUTS);
    }

    @Inject(method = "inputs", at = @At(value = "INVOKE", target = "Ljava/util/Iterator;next()Ljava/lang/Object;"), require = 0)
    private static void auram$readInputs(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }

    @Inject(method = "inputs", at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V", ordinal = 1), require = 0)
    private static void auram$recipes(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.checkpoint(Phase.EMC_RECIPES);
    }

    @Inject(method = "canon", at = @At(value = "INVOKE", target = "Ljava/util/List;sort(Ljava/util/Comparator;)V"), require = 0)
    private static void auram$sortInputs(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.refreshWhileLoading();
    }

    @Inject(method = SOLVE, at = @At(value = "INVOKE", target = RUN), require = 0)
    private static void auram$solve(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.checkpoint(Phase.EMC_SOLVE);
    }

    @Inject(method = SOLVE, at = @At(value = "INVOKE", target = RUN, shift = At.Shift.AFTER), require = 0)
    private static void auram$publish(CallbackInfoReturnable<?> callback) {
        ClientLoadingProgress.checkpoint(Phase.EMC_PUBLISH);
    }
}
