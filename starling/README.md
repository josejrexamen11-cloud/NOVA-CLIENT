# NOVA Client — Starling Edition

This directory is the separate Rust-native port of NOVA for Starling v0.9.2.

It does not replace or modify the existing Fabric mod in the repository root.

## Target

- Starling v0.9.2 (Minecraft Java 26.3)
- Sunrise native mod API
- Native .smod package (not Fabric .jar, and not the older Horizon .hmod)
- ARM64 Android / Starling's exact pinned game SDK

Starling v0.9.2 is built on Sunrise. Its current mod format is a native .smod built against the exact Sunrise build used by the game. The older .hmod format described by earlier Starling documentation is not the correct target for this release.

## Port plan

1. FPS counter and compact HUD rendering.
2. Keystrokes and CPS overlay.
3. NOVA module screen and enable/disable settings.
4. Draggable and resizable HUD editor.
5. Clock, ping, armor and other supported client HUD modules.
6. Stretch-screen and performance options where the Sunrise API exposes supported client hooks.

Each feature must use the supported Sunrise mod API. Fabric mixins and Java-only APIs cannot be copied directly.

## Build status

Port scaffold only — no installable .smod has been published yet.

A native package must pin the exact Sunrise SDK build that Starling v0.9.2 runs. Do not substitute a random Sunrise Nightly: the native ABI must match the game build exactly. Once the matching SDK pin is confirmed, the project can be generated and checked with cargo sunrise-mod and built as target/sunrise-mod/nova_client.smod.

Native mods run in-process with the permissions granted by the player. Only install source you trust.
