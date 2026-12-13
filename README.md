# NOVA Client

A standalone client-side Fabric mod for Minecraft Java Edition 1.21.11.

## Current features
- Right Shift opens the NOVA in-game menu.
- Dark navy/blue module panel.
- Toggleable FPS, clock, and WASD HUD elements.
- Fabric client-only mod; no server installation is required.

## Requirements
- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.4 or newer
- Fabric API for Minecraft 1.21.11
- Java 21

## Build
Run `gradle build` with Gradle 8.14.3 and JDK 21. The remapped mod JAR is generated in `build/libs/`.

GitHub Actions builds the project on pushes to `main` and manual workflow dispatch. Download the `nova-client-minecraft-1.21.11` artifact from the completed workflow run.

## Install
Copy the built NOVA JAR and the matching Fabric API JAR into your Minecraft `mods` folder, then launch the Fabric 1.21.11 profile.

## Status
This is an early implementation. CPS, ping, freelook, armor HUD, persistent configuration, and the draggable HUD editor are not implemented yet.
