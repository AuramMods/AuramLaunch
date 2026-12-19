package art.arcane.auramlaunch.mixin;

import art.arcane.auram.client.launch.LaunchProgress;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

import java.util.List;
import java.util.Set;

public final class LaunchMixinPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String targetClassName, String mixinClassName) { return true; }

    @Override
    public void onLoad(String mixinPackage) {
        if (FMLLoader.getDist() == Dist.CLIENT) {
            LaunchProgress.start(FMLPaths.GAMEDIR.get());
        } else {
            LaunchProgress.startServer(FMLPaths.GAMEDIR.get(), false);
        }
    }
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) { }
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String target, ClassNode node, String name, IMixinInfo info) { }
    @Override public void postApply(String target, ClassNode node, String name, IMixinInfo info) { }
}
