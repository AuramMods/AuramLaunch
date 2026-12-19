package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import art.arcane.auram.client.launch.ClientLoadingProgress.Phase;
import art.arcane.auram.client.launch.LoadingWork;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Consumer;

@Pseudo
@Mixin(targets = "art.arcane.aurameconomy.emc.EmcEconomy", remap = false)
abstract class EconomyProgressMixin {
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

    @Coerce
    @WrapOperation(method = "solve(Lart/arcane/aurameconomy/emc/EmcEconomy$Inputs;J)Lart/arcane/aurameconomy/emc/core/EconomyRun;",
            at = @At(value = "INVOKE", target = "Lart/arcane/aurameconomy/emc/core/EconomyRun;run(Ljava/util/function/Consumer;)Lart/arcane/aurameconomy/emc/core/EconomyRun;"), require = 0)
    private static Object auram$solve(@Coerce Object run, Consumer<?> records, Operation<Object> original) {
        var attempt = ClientLoadingProgress.current();
        if (attempt == null || !RenderSystem.isOnRenderThread()) return original.call(run, records);
        ClientLoadingProgress.checkpoint(Phase.EMC_SOLVE);
        Object result = LoadingWork.solve(() -> original.call(run, records), ClientLoadingProgress::refreshWhileLoading,
                attempt::solverPass);
        ClientLoadingProgress.checkpoint(Phase.EMC_PUBLISH);
        return result;
    }
}
