package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import net.minecraft.client.Minecraft;
import net.minecraft.util.thread.BlockableEventLoop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockableEventLoop.class)
abstract class LoadingTasksMixin {
    @Inject(method = "pollTask", at = @At("HEAD"))
    private void auram$betweenTasks(CallbackInfoReturnable<Boolean> callback) {
        if ((Object) this instanceof Minecraft) ClientLoadingProgress.refreshWhileLoading();
    }
}
