# AuramLaunch

AuramLaunch owns startup and loading progress, application branding, title and splash transitions and base resource packs.

Install `AuramLaunch-1.0.2.jar` on both sides with AuramCore 1.0.443 or later. Older releases of Core already include this functionality. Keep the existing `AuramLaunchEarly-1.0.227.jar` transformation service in `mods/` and the Java agent at `branding/auram-bootstrap.jar`. Both are compatible with this release and neither replaces the Forge jar. See [the launcher contract](docs/BRANDING.md) for packaging and installation.

Build for Minecraft 1.20.1 and Forge 47.4.10 with Java 17 and `./gradlew clean build --no-daemon`. Publish the reobfuscated `AuramLaunch-<version>.jar` from `build/libs`, not a development or slim jar. Set `mod_version` in `gradle.properties` for later releases.

The mixin plugin starts the fallback sampler on both sides. Core signals completion after the dedicated server recipe cache is ready. The client tracks Forge loading, world creation, joins and reloads. Timings stay in `logs/` with seeds in `config/auram/loading-progress/`. The title, splash and Core toast hooks share `config/auram/skip-transitions.json`.

## World entry

Normal frames finish with the latest progress bar. When loading occupies the render thread, checkpoints can redraw that bar over a saved loading background every 125 ms. They use AuramFlow's window handoff or the native window, without running another tick, dispatching input or generating frames. A single uninterrupted driver call or mod callback can still take longer than this interval.

The client counts completed solver passes, loaded dimensions, spawn chunks and server lifecycle events alongside learned timings. Creation settings and the actual creation have separate histories. AuramEconomy stays on its original thread. Checkpoints in recipe ingestion, solver queues, cycle detection and publication keep the bar moving without waiting for a background solver to get CPU time. KubeJS batches stay on their original pool. Tests and the isolated pack fixture in `tools/entry-qa` cover these paths.

During world entry the client buffers Portalix's decompressed model input and skips Voxy's explicit `System.gc()` request when constructing the renderer on a loading screen. The JVM still controls automatic collections, including full collections under memory pressure. Normal in-game renderer reloads keep their original behavior.

## Base resource packs

Put ZIPs or unpacked pack directories next to `oresourcepacks/packs.json` in the game directory. List only the packs to load, from lowest to highest priority:

```json
{"enabled": ["Base.zip", "Extra textures"]}
```

AuramLaunch reads the list at client startup and on resource reload (F3+T). It inserts the packs after the vanilla and Forge defaults, before player packs. The client hook runs before KubeJS chooses where to insert its generated assets so the bundled ZIPs retain their usual priority. Base packs never enter the selection screen or `options.txt`. Players can add overrides to `resourcepacks` as usual. Unlisted packs stay disabled.

## Application Branding

- The client window title is `Auram`; its application/window icon uses the pack's purple unicorn, including the macOS Dock icon.
- A separate startup agent brands Forge's earliest loading window. The launcher supplies the native macOS application name/bundle and passes the branding flags.
- See [docs/BRANDING.md](docs/BRANDING.md) for the launcher contract, build artifacts and direct Java validation.
