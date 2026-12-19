package art.arcane.auramlaunch.client;

import net.minecraftforge.fml.loading.FMLPaths;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.nio.file.Files;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class TransitionSettingsTest {
    @Rule public final TemporaryFolder game = new TemporaryFolder();

    @Test
    public void sharesExistingTitleSplashAndToastPreferences() throws Exception {
        var root = game.getRoot().toPath();
        FMLPaths.loadAbsolutePaths(root);
        var file = root.resolve("config/auram/skip-transitions.json");
        Files.createDirectories(file.getParent());
        Files.writeString(file, """
                {"enabled":true,"removeTitleScreenFade":false,"removeToastsSFX":false}
                """);
        var active = TransitionSettings.INSTANCE;
        assertFalse(active.skipTitleFade());
        assertTrue(active.skipSplashFade());
        assertTrue(active.skipToastSlide());
        assertFalse(active.skipToastSounds());
        for (String data : new String[]{"null", "{bad", "{}"}) {
            Files.writeString(file, data);
            var defaults = TransitionSettings.read(file);
            assertFalse(defaults.skipTitleFade());
            assertFalse(defaults.skipSplashFade());
            assertFalse(defaults.skipToastSlide());
            assertFalse(defaults.skipToastSounds());
        }
        Files.delete(file);
        assertFalse(TransitionSettings.read(file).skipSplashFade());
        assertTrue(TransitionSettings.INSTANCE.skipSplashFade());
    }
}
