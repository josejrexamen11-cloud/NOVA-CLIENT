//! NOVA Client — Starling / Sunrise native mod port.
//!
//! This is intentionally separate from the Fabric implementation in the repository root.
//! The native SDK pin must match the exact Starling build before this crate can be packaged.

use std::sync::Mutex;

use mod_api::{self, ClientHost, Corner, Hooks, RenderFramePreEvent, RenderGuiPostEvent};

const MOD_ID: &str = "nova_client";
const HUD_COLOR: u32 = 0xFFFF_FFFF;

#[derive(Default)]
struct FrameCounter {
    elapsed: f64,
    frames: u32,
    shown_fps: u32,
}

impl FrameCounter {
    fn frame(&mut self, seconds: f64) {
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
    fn render_frame_pre(&self, _host: &mut dyn ClientHost, event: &mut RenderFramePreEvent) {
        let mut counter = self.counter.lock().unwrap_or_else(|error| error.into_inner());
        counter.frame(event.elapsed.as_secs_f64());
    }

    fn render_gui_post(&self, host: &dyn ClientHost, event: &mut RenderGuiPostEvent<'_>) {
        if !host.on(MOD_ID) {
            return;
        }

        let fps = self
            .counter
            .lock()
            .unwrap_or_else(|error| error.into_inner())
            .shown_fps;

        let label = format!("NOVA  {fps} FPS");
        let draw = &mut *event.draw;
        let width = draw.text_width(&label) + 8.0;
        let height = 14.0;
        let (x, y) = event.corners.place(Corner::TopLeft, width, height);
        draw.text(&label, [x + 4.0, y + 3.0], HUD_COLOR, true);
    }
}
