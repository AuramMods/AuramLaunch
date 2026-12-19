package art.arcane.auram.client.launch;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL30C;
import org.lwjgl.system.MemoryStack;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

final class LoadingFrame implements Runnable {
    private static final float[] TRACK = {0x50 / 255F, 0x50 / 255F, 0x50 / 255F, 1};
    private static final float[] FILL = {1, 1, 1, 1};

    private final long handle;
    private final int width, height, thickness, texture, sourceWidth, sourceHeight;
    private final float progress;
    private boolean presented;

    private LoadingFrame(Window window, Backdrop source, float progress) {
        handle = window.getWindow();
        width = window.getWidth();
        height = window.getHeight();
        thickness = Math.max(1, Math.round((float) height / window.getGuiScaledHeight()));
        texture = source.texture;
        sourceWidth = source.width;
        sourceHeight = source.height;
        this.progress = progress;
    }

    static final class Backdrop {
        private int texture, width, height, stage;
        private Object screen;

        void capture(RenderTarget source, Object loadingScreen, int spawnProgress) {
            if (source.frameBufferId <= 0 || source.viewWidth <= 0 || source.viewHeight <= 0) return;
            boolean allocate = texture == 0 || width != source.viewWidth || height != source.viewHeight;
            if (!allocate && screen == loadingScreen && stage == spawnProgress) return;
            int read = GL30C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
            int bound = GL30C.glGetInteger(GL30C.GL_TEXTURE_BINDING_2D);
            try {
                if (texture == 0) texture = GL30C.glGenTextures();
                GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, source.frameBufferId);
                GL30C.glBindTexture(GL30C.GL_TEXTURE_2D, texture);
                if (allocate) {
                    GL30C.glTexParameteri(GL30C.GL_TEXTURE_2D, GL30C.GL_TEXTURE_MAX_LEVEL, 0);
                    GL30C.glCopyTexImage2D(GL30C.GL_TEXTURE_2D, 0, GL30C.GL_RGBA8, 0, 0, source.viewWidth, source.viewHeight, 0);
                } else {
                    GL30C.glCopyTexSubImage2D(GL30C.GL_TEXTURE_2D, 0, 0, 0, 0, 0, width, height);
                }
                stage = spawnProgress;
                width = source.viewWidth;
                height = source.viewHeight;
                screen = loadingScreen;
            } finally {
                GL30C.glBindTexture(GL30C.GL_TEXTURE_2D, bound);
                GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, read);
            }
        }

        void clear() {
            if (texture != 0) GL30C.glDeleteTextures(texture);
            texture = 0;
            screen = null;
        }
    }

    private static final class Flow {
        private static final Method SPLASH = lookup();

        private static Method lookup() {
            try {
                return Class.forName("art.arcane.auramflow.display.Display").getMethod("splash", Runnable.class);
            } catch (ReflectiveOperationException unavailable) {
                return null;
            }
        }
    }

    static boolean present(Window window, Backdrop source, float progress) {
        if (window.getWidth() <= 0 || window.getHeight() <= 0 || source.texture == 0
                || GLFW.glfwGetWindowAttrib(window.getWindow(), GLFW.GLFW_ICONIFIED) == GLFW.GLFW_TRUE) return false;
        LoadingFrame frame = new LoadingFrame(window, source, progress);
        if (GLFW.glfwGetCurrentContext() == frame.handle) {
            frame.run();
        } else if (Flow.SPLASH != null) {
            try {
                Flow.SPLASH.invoke(null, frame);
            } catch (IllegalAccessException | InvocationTargetException failure) {
                throw new IllegalStateException("Could not present on AuramFlow's window", failure);
            }
        }
        return frame.presented;
    }

    @Override public void run() {
        if (GLFW.glfwGetCurrentContext() != handle) return;
        int original = GL30C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
        int local = GL30C.glGenFramebuffers();
        try {
            GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, local);
            GL30C.glFramebufferTexture2D(GL30C.GL_READ_FRAMEBUFFER, GL30C.GL_COLOR_ATTACHMENT0,
                    GL30C.GL_TEXTURE_2D, texture, 0);
            if (GL30C.glCheckFramebufferStatus(GL30C.GL_READ_FRAMEBUFFER) == GL30C.GL_FRAMEBUFFER_COMPLETE) {
                draw(local, progress);
            }
        } finally {
            GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, original);
            GL30C.glDeleteFramebuffers(local);
        }
    }

    private void draw(int framebuffer, float progress) {
        int originalRead = GL30C.glGetInteger(GL30C.GL_READ_FRAMEBUFFER_BINDING);
        int originalDraw = GL30C.glGetInteger(GL30C.GL_DRAW_FRAMEBUFFER_BINDING);
        boolean scissorEnabled = GL30C.glIsEnabled(GL30C.GL_SCISSOR_TEST);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            var originalScissor = stack.mallocInt(4);
            var originalMask = stack.malloc(4);
            GL30C.glGetIntegerv(GL30C.GL_SCISSOR_BOX, originalScissor);
            GL30C.glGetBooleani_v(GL30C.GL_COLOR_WRITEMASK, 0, originalMask);

            try {
                // Reuse the last loading screen. No screen events, client ticks or queued work run here.
                GL30C.glDisable(GL30C.GL_SCISSOR_TEST);
                GL30C.glColorMaski(0, true, true, true, true);
                GL30C.glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, 0);
                GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, framebuffer);
                GL30C.glBlitFramebuffer(0, 0, sourceWidth, sourceHeight, 0, 0, width, height,
                        GL30C.GL_COLOR_BUFFER_BIT, GL30C.GL_NEAREST);

                GL30C.glEnable(GL30C.GL_SCISSOR_TEST);
                GL30C.glScissor(0, 0, width, thickness);
                GL30C.glClearBufferfv(GL30C.GL_COLOR, 0, TRACK);
                int right = Math.round(width * progress);
                if (right > 0) {
                    GL30C.glScissor(0, 0, right, thickness);
                    GL30C.glClearBufferfv(GL30C.GL_COLOR, 0, FILL);
                }
                GLFW.glfwSwapBuffers(handle);
                presented = true;
            } finally {
                GL30C.glBindFramebuffer(GL30C.GL_READ_FRAMEBUFFER, originalRead);
                GL30C.glBindFramebuffer(GL30C.GL_DRAW_FRAMEBUFFER, originalDraw);
                GL30C.glScissor(originalScissor.get(0), originalScissor.get(1),
                        originalScissor.get(2), originalScissor.get(3));
                if (!scissorEnabled) GL30C.glDisable(GL30C.GL_SCISSOR_TEST);
                GL30C.glColorMaski(0, originalMask.get(0) != 0, originalMask.get(1) != 0,
                        originalMask.get(2) != 0, originalMask.get(3) != 0);
            }
        }
    }
}
