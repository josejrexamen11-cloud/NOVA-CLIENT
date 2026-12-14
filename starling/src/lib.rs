//! NOVA Client — Starling / Sunrise native mod port.
//!
//! Separate from the Fabric implementation in the repository root.
//! This first hook-based slice provides a compact FPS HUD.

use std::sync::Mutex;
use std::time::Duration;

use mod_api::{self, DrawContext, Hooks};

const HUD_COLOR: u32 = 0xFFFF_FFFF;

#[derive(Default)]
struct FrameCounter {
    elapsed: f64,
    frames: u32,
    shown_fps: u32,
}

impl FrameCounter {
    fn frame(&mut self, elapsed: Duration) {
        let seconds = elapsed.as_secs_f64();
        if !seconds.is_finite() || seconds <= 0.0 {
            return;
        }

        self.elapsed += seconds;
        self.frames = self.frames.saturating_add(1);

        if self.elapsed >= 1.0 {
            self.shown_fps = self.frames;
            self.frames = 0;
            self.elapsed %= 1.0;
        }
    }
}

#[derive(Default)]
struct Nova {
    counter: Mutex<FrameCounter>,
}

#[mod_api::sunrise_mod]
impl Hooks for Nova {
    fn render_frame_pre(&self, elapsed: Duration, _world_partial_tick: f32, _partial_tick: f32) {
        self.counter
            .lock()
            .unwrap_or_else(|error| error.into_inner())
            .frame(elapsed);
    }

    fn render_gui_post(&self, draw: &mut dyn DrawContext) {
        let fps = self
            .counter
            .lock()
            .unwrap_or_else(|error| error.into_inner())
            .shown_fps;

        let label = format!("NOVA  {fps} FPS");
        draw.text(&label, [6.0, 6.0], HUD_COLOR, true);
    }
}
