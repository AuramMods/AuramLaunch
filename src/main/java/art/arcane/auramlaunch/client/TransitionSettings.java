package art.arcane.auramlaunch.client;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

public final class TransitionSettings {
    public static final TransitionSettings INSTANCE = read(FMLPaths.CONFIGDIR.get().resolve("auram/skip-transitions.json"));

    private boolean enabled;
    private boolean removeTitleScreenFade = true;
    private boolean removeSplashFade = true;
    private boolean removeToastsSlide = true;
    private boolean removeToastsSFX = true;

    static TransitionSettings read(Path config) {
        try (var reader = Files.newBufferedReader(config)) {
            var settings = new Gson().fromJson(reader, TransitionSettings.class);
            return settings == null ? new TransitionSettings() : settings;
        } catch (NoSuchFileException ignored) {
            return new TransitionSettings();
        } catch (IOException | JsonParseException error) {
            LogUtils.getLogger().warn("Could not read {}", config, error);
            return new TransitionSettings();
        }
    }

    public boolean skipTitleFade() {
        return enabled && removeTitleScreenFade;
    }

    public boolean skipSplashFade() {
        return enabled && removeSplashFade;
    }

    public boolean skipToastSlide() {
        return enabled && removeToastsSlide;
    }

    public boolean skipToastSounds() {
        return enabled && removeToastsSFX;
    }
}
