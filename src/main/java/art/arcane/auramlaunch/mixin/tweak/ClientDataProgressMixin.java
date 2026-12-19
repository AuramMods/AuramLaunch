package art.arcane.auramlaunch.mixin.tweak;

import art.arcane.auram.client.launch.ClientLoadingProgress;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
abstract class ClientDataProgressMixin {
    @Inject(method = "handleUpdateRecipes", at = @At("RETURN"))
    private void auram$recipesApplied(CallbackInfo callback) {
        ClientLoadingProgress.checkpoint(ClientLoadingProgress.Phase.CLIENT_RECIPES);
    }

    @Inject(method = "handleUpdateTags", at = @At("RETURN"))
    private void auram$tagsApplied(CallbackInfo callback) {
        ClientLoadingProgress.checkpoint(ClientLoadingProgress.Phase.CLIENT_TAGS);
    }
}
