# Rusty Client — Starling 0.9.2 compatibility work

This directory is a development draft, **not yet an importable Starling 0.9.2 mod**.

## Important format correction

I checked the actual Starling v0.9.2 source and its native-mod build service. That release's Android **Compile** path accepts legacy native bundles with this layout:

- root `sunrise-native.json`
- `mixins/<mod-id>/horizon-mixin.toml`
- Rust helper source files under that same `mixins/<mod-id>/` folder

The package extension is `.hnmod`. It is not a Fabric `.jar`, and it is not the newer `.smod` project format. The build server specifically rejects packages without `sunrise-native.json` and `horizon-mixin.toml`.

The Rust HUD source currently in this folder uses the newer Sunrise `Hooks` API and is useful as a feature reference, but **must be ported to the legacy mixin bundle before importing it into Starling 0.9.2**. I am keeping it separate from NOVA's existing Fabric source.

## Planned PvP HUD

- FPS
- CPS
- WASD keystrokes
- Crosshair
- Later: armor/effects HUD, ping, HUD positioning and module settings

## References checked

- Starling 0.9.2 release: https://github.com/starling-client/starling/releases/tag/v0.9.2
- Starling native-mod build format: https://github.com/starling-client/starling/blob/v0.9.2/docs/starling-native-mods.md
- Starling build server implementation: https://github.com/starling-client/starling/blob/v0.9.2/packaging/android/mod_build_server.py
