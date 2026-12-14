# Rusty Client

A client-side Fabric mod for Minecraft Java Edition 1.21.11.

## HUD
- Compact transparent center panel with a single MODS button; no center logo.
- Left HUD shortcut opens the draggable HUD editor.
- Right shortcut opens the client menu.
- Compact WASD + LMB/RMB keystrokes at the lower-left.
- Small right-edge FPS/Ping scoreboard.
- Vanilla boss bar and hotbar are left intact.

## Controls
- C — open/close the module menu.
- Right Shift — open/close Edit HUD.
- Click MODS in the center overlay to open the module menu.
- Click HUD beside it to open Edit HUD.
- HUD button clicks are consumed by the overlay, so they do not trigger an accidental in-game attack or use.

## Modules
FPS, clock, keystrokes, CPS, ping, armor HUD, potion effects, totem count, Free Look, No Animations, Crystal Optimizer, Stretch Screen, FPS Boost and Recording Mode.

HUD modules can be moved and resized in Edit HUD. Performance options can be restored by turning the selected profile off.

## Requirements
- Minecraft Java Edition 1.21.11
- Fabric Loader 0.18.4+
- Fabric API for 1.21.11
- Java 21

## Build
Run gradle build with JDK 21. The remapped JAR is generated in build/libs/.
GitHub Actions uploads the rusty-client-minecraft-1.21.11 artifact on pushes to the build branch and manual workflow runs.
