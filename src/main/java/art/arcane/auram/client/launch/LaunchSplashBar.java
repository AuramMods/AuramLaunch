package art.arcane.auram.client.launch;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;

public final class LaunchSplashBar {
    private LaunchSplashBar() {}

    public static void draw(GuiGraphics graphics, int width, int top, int bottom, int alpha) {
        draw(graphics, width, top, bottom, alpha, LaunchProgress.value());
    }

    static void draw(GuiGraphics graphics, int width, int top, int bottom, int alpha, float progress) {
        if (width <= 0 || bottom <= top || alpha <= 0) return;
        // Forge passes a GuiGraphics backed by Minecraft's shared RenderBuffers source,
        // while its loading overlay itself renders with a raw Tesselator. During a
        // large pack startup that source's render-type map may still be changing. A
        // fill flushes the source and can leave its fastutil iterator with an invalid
        // index. The bar is self-contained, so render it through a short-lived source.
        var isolated = new GuiGraphics(Minecraft.getInstance(),
                MultiBufferSource.immediate(new BufferBuilder(256)));
        isolated.fill(0, top, width, bottom, (alpha << 24) | 0x505050);
        int right = Math.round(width * progress);
        if (right > 0) isolated.fill(0, top, right, bottom, (alpha << 24) | 0xFFFFFF);
        isolated.flush();
    }
}
