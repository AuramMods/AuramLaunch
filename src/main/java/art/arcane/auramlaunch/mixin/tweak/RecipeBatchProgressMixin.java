package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import art.arcane.auram.client.launch.LoadingWork;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

import java.util.concurrent.ForkJoinPool;
import java.util.concurrent.ForkJoinTask;

@Pseudo
@Mixin(targets = "dev.latvian.mods.kubejs.recipe.RecipesEventJS", remap = false)
abstract class RecipeBatchProgressMixin {
    @WrapOperation(method = {"runInParallel(Ljava/lang/Runnable;)V", "runInParallel(Ljava/util/concurrent/Callable;)Ljava/lang/Object;"},
            at = @At(value = "INVOKE",
            target = "Ljava/util/concurrent/ForkJoinPool;invoke(Ljava/util/concurrent/ForkJoinTask;)Ljava/lang/Object;"), require = 0)
    private static Object auram$awaitBatch(ForkJoinPool pool, ForkJoinTask<?> batch, Operation<Object> original) {
        if (ClientLoadingProgress.current() == null || !RenderSystem.isOnRenderThread()) return original.call(pool, batch);
        return LoadingWork.await(pool.submit(batch), ClientLoadingProgress::refreshWhileLoading);
    }
}
