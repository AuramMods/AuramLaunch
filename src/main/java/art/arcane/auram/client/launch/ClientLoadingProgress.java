package art.arcane.auram.client.launch;

import art.arcane.auramlaunch.AuramLaunch;
import art.arcane.auramlaunch.client.ClientBranding;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.realmsclient.gui.screens.RealmsGenericErrorScreen;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.DatapackLoadFailureScreen;
import net.minecraft.client.gui.screens.GenericDirtMessageScreen;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.ProgressScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.SymlinkWarningScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.Connection;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.file.Path;
import java.time.ZoneId;
import java.util.ArrayDeque;
import java.util.EnumSet;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import static art.arcane.auram.client.launch.ProgressSampler.Workload.SERVER_JOIN;
import static art.arcane.auram.client.launch.ProgressSampler.Workload.WORLD_CREATE;
import static art.arcane.auram.client.launch.ProgressSampler.Workload.WORLD_LOAD;
import static art.arcane.auram.client.launch.ProgressSampler.Workload.WORLD_PREPARE;

@Mod.EventBusSubscriber(modid = AuramLaunch.MOD_ID, value = Dist.CLIENT)
public final class ClientLoadingProgress {
    public enum Phase {
        STARTING_INTEGRATED_SERVER, GENERATING_TERRAIN, CONNECTED, ENCRYPTING, LOGIN_ACCEPTED,
        PLAYER_LOGIN, RECEIVING_TERRAIN, REGISTRIES, APPLY_RECIPES, EMC_INPUTS, EMC_RECIPES, EMC_SOLVE, EMC_PUBLISH,
        CLIENT_RECIPES, CLIENT_TAGS, INDEX_RECIPES, LEVELS_READY, SERVER_INITIALIZED, SERVER_STARTED
    }

    private static final long FRAME_INTERVAL = TimeUnit.MILLISECONDS.toNanos(125);
    private static final ArrayDeque<Attempt> PENDING = new ArrayDeque<>();
    private static final ScheduledExecutorService WORKER = Executors.newSingleThreadScheduledExecutor(task -> {
        var thread = new Thread(task, "Auram loading progress");
        thread.setDaemon(true);
        return thread;
    });
    private static volatile Attempt current;
    private static final LoadingFrame.Backdrop BACKDROP = new LoadingFrame.Backdrop();
    private static Attempt backdropOwner;
    private static LaunchLog log;
    private static int titlePercent = -1;

    private ClientLoadingProgress() {}

    public static Attempt serverJoin() {
        return begin(SERVER_JOIN, false);
    }

    public static void createWorld() {
        begin(WORLD_CREATE, true);
    }

    public static void prepareWorld() {
        begin(WORLD_PREPARE, false);
    }

    public static void loadWorld() {
        begin(WORLD_LOAD, true);
    }

    private static synchronized Attempt begin(ProgressSampler.Workload workload, boolean continuing) {
        if (continuing && current != null && current.workload == workload) return current;
        if (current != null) end(current, -1);
        long startedAt = System.currentTimeMillis();
        Path gameDirectory = Minecraft.getInstance().gameDirectory.toPath();
        if (log == null) {
            log = new LaunchLog(gameDirectory.resolve("logs/latest.log"), ZoneId.systemDefault(), startedAt);
        }
        Attempt attempt = new Attempt(workload, new ProgressSampler(log, gameDirectory, workload, startedAt));
        current = attempt;
        boolean idle = PENDING.isEmpty();
        PENDING.addLast(attempt);
        if (idle) WORKER.execute(ClientLoadingProgress::sample);
        return attempt;
    }

    public static Attempt current() {
        return current;
    }

    public static void checkpoint(Phase phase) {
        Attempt attempt = current;
        if (attempt == null || !RenderSystem.isOnRenderThread()) return;
        attempt.mark(phase);
        refreshWhileLoading();
    }

    public static synchronized void abort(Attempt attempt) {
        if (attempt != null && current == attempt) end(attempt, -1);
    }

    private static void end(Attempt attempt, long endTime) {
        attempt.endedAt = endTime;
        current = null;
    }

    private static void sample() {
        Attempt attempt;
        synchronized (ClientLoadingProgress.class) {
            attempt = PENDING.getFirst();
        }
        boolean repeat = false;
        try {
            repeat = attempt.sampler.update(System.nanoTime(), () -> attempt.endedAt, false);
        } catch (RuntimeException | LinkageError e) {
            ProgressSampler.LOGGER.debug("Loading progress worker stopped for {}", attempt.workload, e);
        }
        synchronized (ClientLoadingProgress.class) {
            if (!repeat) PENDING.removeFirst();
            if (!PENDING.isEmpty()) {
                WORKER.schedule(ClientLoadingProgress::sample, repeat ? 100 : 0, TimeUnit.MILLISECONDS);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void opening(ScreenEvent.Opening event) {
        Attempt attempt = current;
        if (attempt == null) return;
        Screen next = event.getNewScreen();
        if (next instanceof CreateWorldScreen && attempt.workload == WORLD_PREPARE) {
            synchronized (ClientLoadingProgress.class) {
                if (current == attempt) end(attempt, System.currentTimeMillis());
            }
        } else if (next instanceof ReceivingLevelScreen) {
            attempt.mark(Phase.RECEIVING_TERRAIN);
        } else if (next instanceof LevelLoadingScreen) {
            attempt.mark(Phase.GENERATING_TERRAIN);
        } else if (next instanceof TitleScreen || next instanceof JoinMultiplayerScreen
                || next instanceof CreateWorldScreen || next instanceof SelectWorldScreen
                || next instanceof DisconnectedScreen || next instanceof DisconnectedRealmsScreen
                || next instanceof RealmsGenericErrorScreen || next instanceof AlertScreen
                || next instanceof DatapackLoadFailureScreen || next instanceof SymlinkWarningScreen) {
            abort(attempt);
        }
    }

    @SubscribeEvent
    public static void startingServer(ServerAboutToStartEvent event) {
        Attempt attempt = current;
        if (attempt != null && (attempt.workload == WORLD_CREATE || attempt.workload == WORLD_LOAD)) {
            attempt.server = event.getServer();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void loadedDimension(LevelEvent.Load event) {
        Attempt attempt = current;
        if (attempt != null && event.getLevel() instanceof ServerLevel level && level.getServer() == attempt.server) {
            attempt.dimension(level.getServer().registryAccess().registryOrThrow(Registries.LEVEL_STEM).size());
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void loadedLevels(ServerStartingEvent event) {
        Attempt attempt = current;
        if (attempt != null && event.getServer() == attempt.server) attempt.mark(Phase.LEVELS_READY);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void initializedServer(ServerStartedEvent event) {
        Attempt attempt = current;
        if (attempt != null && event.getServer() == attempt.server) attempt.mark(Phase.SERVER_INITIALIZED);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void startedServer(ServerStartedEvent event) {
        Attempt attempt = current;
        if (attempt != null && event.getServer() == attempt.server) attempt.mark(Phase.SERVER_STARTED);
    }

    @SubscribeEvent
    public static void loggedIn(ClientPlayerNetworkEvent.LoggingIn event) {
        Attempt attempt = current;
        if (attempt != null) {
            attempt.playConnection = event.getConnection();
            attempt.mark(Phase.PLAYER_LOGIN);
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        Attempt attempt = current;
        if (attempt != null && attempt.playConnection != null) abort(attempt);
    }

    public static void beforeFrame() {
        Attempt attempt = current;
        if (backdropOwner != null && backdropOwner != attempt) {
            BACKDROP.clear();
            backdropOwner = null;
        }
        if (attempt == null) {
            restoreTitle();
            return;
        }
        attempt.loadingScreen = null;
    }

    public static void finishFrame(Minecraft client) {
        Attempt attempt = current;
        if (attempt == null) return;
        if (attempt.loadingScreen != null && client.getOverlay() == null) {
            if (attempt.loadingScreen instanceof LevelLoadingScreen && client.getProgressListener() != null) {
                attempt.terrain(client.getProgressListener().getProgress());
            }
            BACKDROP.capture(client.getMainRenderTarget(), attempt.loadingScreen, attempt.spawnProgress);
            backdropOwner = attempt;
            var graphics = new GuiGraphics(client, client.renderBuffers().bufferSource());
            draw(graphics);
            graphics.flush();
            attempt.nextRefresh = System.nanoTime() + FRAME_INTERVAL;
            restoreTitle();
            return;
        }
        if (attempt.playConnection == null) return;
        if (client.screen == null && client.getOverlay() == null && client.level != null && client.player != null
                && client.level.hasChunkAt(client.player.blockPosition())
                && attempt.playConnection.isConnected() && client.getConnection() != null
                && client.getConnection().getConnection() == attempt.playConnection) {
            synchronized (ClientLoadingProgress.class) {
                if (current == attempt) end(attempt, System.currentTimeMillis());
            }
            restoreTitle();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(ScreenEvent.Render.Post event) {
        Attempt attempt = current;
        Screen screen = event.getScreen();
        if (attempt == null || Minecraft.getInstance().getOverlay() != null) return;
        if (loading(screen)) attempt.loadingScreen = screen;
    }

    private static boolean loading(Screen screen) {
        return screen instanceof ConnectScreen || screen instanceof ReceivingLevelScreen
                || screen instanceof LevelLoadingScreen || screen instanceof ProgressScreen
                || screen instanceof GenericDirtMessageScreen || screen instanceof RealmsLongRunningMcoTaskScreen;
    }

    public static boolean showingLoadingView() {
        if (current == null) return false;
        Minecraft client = Minecraft.getInstance();
        return client.getOverlay() == null && (client.screen == null || loading(client.screen));
    }

    public static void refreshWhileLoading() {
        Attempt attempt = current;
        if (attempt == null || !RenderSystem.isOnRenderThread() || attempt.presenting) return;
        long now = System.nanoTime();
        if ((attempt.nextRefresh != 0 && now - attempt.nextRefresh < 0) || LaunchProgress.collecting()) return;
        attempt.nextRefresh = now + FRAME_INTERVAL;
        attempt.presenting = true;
        try {
            present(attempt);
        } finally {
            attempt.presenting = false;
        }
    }

    private static void present(Attempt attempt) {
        if (!showingLoadingView()) return;
        Minecraft client = Minecraft.getInstance();
        float progress = attempt.sampler.displayed();
        if (backdropOwner == attempt && LoadingFrame.present(client.getWindow(), BACKDROP, progress)) {
            restoreTitle();
            return;
        }

        int percent = Math.min(99, Math.round(progress * 100));
        if (percent != titlePercent) {
            client.getWindow().setTitle(ClientBranding.name() + " " + percent + "%");
            titlePercent = percent;
        }
    }

    private static void restoreTitle() {
        if (titlePercent >= 0 && RenderSystem.isOnRenderThread()) {
            Minecraft.getInstance().updateTitle();
            titlePercent = -1;
        }
    }

    public static void draw(GuiGraphics graphics) {
        Attempt attempt = current;
        if (attempt == null) return;
        var window = Minecraft.getInstance().getWindow();
        int bottom = window.getGuiScaledHeight();
        LaunchSplashBar.draw(graphics, window.getGuiScaledWidth(), bottom - 1, bottom, 255,
                attempt.sampler.displayed());
    }

    public static final class Attempt {
        private final ProgressSampler.Workload workload;
        private final ProgressSampler sampler;
        private final EnumSet<Phase> phases = EnumSet.noneOf(Phase.class);
        private volatile long endedAt;
        private volatile MinecraftServer server;
        private Connection playConnection;
        private Screen loadingScreen;
        private boolean presenting;
        private long nextRefresh;
        private int passes, dimensions, spawnProgress;

        private Attempt(ProgressSampler.Workload workload, ProgressSampler sampler) {
            this.workload = workload;
            this.sampler = sampler;
        }

        private double preparation(double portion) {
            return workload == WORLD_PREPARE ? portion : workload == WORLD_LOAD ? portion * .25 : 0;
        }

        public synchronized void solverPass() {
            if (endedAt != 0 || !phases.contains(Phase.EMC_SOLVE) || phases.contains(Phase.EMC_PUBLISH)
                    || ++passes > 64 || Integer.bitCount(passes) != 1) return;
            double portion = .60 + .04 * (Integer.numberOfTrailingZeros(passes) + 1);
            sampler.checkpoint("EMC_PASS_" + passes, System.currentTimeMillis(), preparation(portion));
        }

        private synchronized void dimension(int total) {
            if (endedAt != 0 || dimensions >= total || phases.contains(Phase.LEVELS_READY)) return;
            double start = workload == WORLD_CREATE ? .10 : .27;
            dimensions++;
            sampler.checkpoint("DIMENSION_" + dimensions, System.currentTimeMillis(),
                    start + (.44 - start) * dimensions / total);
        }

        private synchronized void terrain(int percent) {
            if (endedAt != 0 || percent < spawnProgress + 5 || spawnProgress == 100) return;
            spawnProgress = Math.min(100, percent / 5 * 5);
            sampler.checkpoint("SPAWN_" + spawnProgress, System.currentTimeMillis(), .44 + .10 * spawnProgress / 100);
        }

        public synchronized void mark(Phase phase) {
            if (endedAt != 0 || !phases.add(phase)) return;
            boolean remote = workload == SERVER_JOIN;
            double floor = switch (phase) {
                case REGISTRIES -> preparation(.05);
                case APPLY_RECIPES -> preparation(.30);
                case EMC_INPUTS -> preparation(.40);
                case EMC_RECIPES -> preparation(.50);
                case EMC_SOLVE -> preparation(.60);
                case EMC_PUBLISH -> preparation(.95);
                case STARTING_INTEGRATED_SERVER -> workload == WORLD_CREATE ? .05 : .25;
                case GENERATING_TERRAIN -> workload == WORLD_CREATE ? .10 : .27;
                case LEVELS_READY -> .55;
                case SERVER_INITIALIZED -> .61;
                case SERVER_STARTED -> .68;
                case CONNECTED -> remote ? .03 : .70;
                case LOGIN_ACCEPTED -> remote ? .20 : .72;
                case RECEIVING_TERRAIN -> remote ? .40 : .78;
                case CLIENT_RECIPES -> remote ? .50 : .80;
                case CLIENT_TAGS -> remote ? .55 : .82;
                case INDEX_RECIPES -> remote ? .70 : .88;
                default -> 0;
            };
            sampler.checkpoint(phase.name(), System.currentTimeMillis(), floor);
        }
    }
}
