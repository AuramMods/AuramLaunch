package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "me.cortex.voxy.client.core.VoxyRenderSystem", remap = false)
abstract class TerrainStartupMixin {
    @WrapWithCondition(method = "<init>(Lme/cortex/voxy/common/world/WorldEngine;Lme/cortex/voxy/common/thread/ServiceManager;IIZ)V",
            at = @At(value = "INVOKE", target = "Ljava/lang/System;gc()V"), require = 0)
    private boolean auram$allowExplicitCollection() {
        return !RenderSystem.isOnRenderThread() || !ClientLoadingProgress.showingLoadingView();
    }
}
