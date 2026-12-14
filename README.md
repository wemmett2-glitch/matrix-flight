# Matrix Flight

A client-side Fabric visual mod for Minecraft Java 26.3. When the local player glides with an Elytra, it displays a green Matrix-style digital rain, outward-moving hyperspace streaks, a pulsing portal ring, and a subtle green tint. The overlay disappears when Elytra gliding stops.

This is a visual-only client mod. It does not change movement, Elytra speed, packets, server state, or gameplay.

## Requirements

- Minecraft Java Edition 26.3
- Java 25 or newer (64-bit JDK recommended)
- Fabric Loader 0.19.5 or newer
- Fabric API 0.166.2+26.3 or newer
- Internet connection for the first build (Gradle downloads the build dependencies)

## Build on Windows

1. Install a 64-bit JDK 25 or newer.
2. Extract this project folder.
3. Double-click `build.bat`.
4. When it finishes, open `build/libs/` and copy `matrix-flight-1.0.0.jar` into your Minecraft instance's `mods` folder.

The batch file downloads Gradle 9.6 automatically if it is not already present. You do not need to type a Gradle command or use `gradlew.bat`.

## Notes

This is a HUD-based effect, not a replacement for Minecraft's 3D world renderer. Install Fabric Loader and the matching Fabric API in the Minecraft instance before launching.

This independent community mod is not affiliated with Mojang or Microsoft.
