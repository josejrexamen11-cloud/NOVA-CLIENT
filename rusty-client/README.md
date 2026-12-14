# Rusty Client

Separate native Rust mod project inside NOVA-CLIENT for Starling 0.9.2.

## First implementation

- FPS readout from Starling's frame callback
- CPS counter from primary mouse-button events (rolling one-second window)
- Live WASD indicator (observes input without intercepting it)
- Minimal center crosshair
- Draws after the HUD pass; no Java/Fabric code

## Build compatibility

Starling 0.9.2 is the launcher/app version, not the native SDK build identifier. A native mod must pin the exact Sunrise game commit and API shipped by the target Starling build. The exact SDK commit has not been confirmed from the public 0.9.2 release metadata, so this project does not invent one.

Use the Starling 0.9.2-matched cargo sunrise-mod tool and SDK, generate the native manifest, then run:

    cargo sunrise-mod check
    cargo sunrise-mod build

The resulting package is target/sunrise-mod/rusty_client.smod. The 0.9.2 source documentation specifies the .smod package format; it is not a .hmod file.

## API references

- https://github.com/starling-client/starling/tree/v0.9.2
- https://github.com/starling-client/starling/blob/v0.9.2/docs/modding/src/start/writing-hooks.md
- https://github.com/starling-client/starling/blob/v0.9.2/crates/sunrise-mod-vocab/src/host/draw.rs
