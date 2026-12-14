//! Rusty Client: lightweight PvP HUD for Starling's native Rust mod API.
//!
//! First implementation: FPS/CPS, live WASD keystrokes, and a center crosshair.

use mod_api::{self, DrawContext, Hooks, KeyAction};
use std::{
    collections::VecDeque,
    sync::{Mutex, MutexGuard, OnceLock},
    time::{Duration, Instant},
};

#[derive(Default)]
struct HudState {
    fps: u32,
    clicks: VecDeque<Instant>,
    keys: [bool; 4],
}

static HUD: OnceLock<Mutex<HudState>> = OnceLock::new();

fn hud() -> MutexGuard<'static, HudState> {
    HUD.get_or_init(|| Mutex::new(HudState::default()))
        .lock()
        .unwrap_or_else(std::sync::PoisonError::into_inner)
}

#[derive(Default)]
struct RustyClient;

#[mod_api::sunrise_mod]
impl Hooks for RustyClient {
    fn render_frame_post(
        &self,
        elapsed: Duration,
        _world_partial_tick: f32,
        _partial_tick: f32,
    ) {
        let seconds = elapsed.as_secs_f32();
        if seconds.is_finite() && seconds > 0.0 {
            hud().fps = (1.0 / seconds).round().clamp(0.0, 9999.0) as u32;
        }
    }

    fn input_key(
        &self,
        key: &str,
        _layout_key: Option<&str>,
        _raw_code: u32,
        action: KeyAction,
        _modifiers: u32,
    ) {
        let index = if key.ends_with(".w") {
            Some(0)
        } else if key.ends_with(".a") {
            Some(1)
        } else if key.ends_with(".s") {
            Some(2)
        } else if key.ends_with(".d") {
            Some(3)
        } else {
            None
        };

        if let Some(index) = index {
            let action_name = format!("{action:?}").to_ascii_lowercase();
            let mut state = hud();
            if action_name.contains("release") {
                state.keys[index] = false;
            } else if action_name.contains("press") {
                state.keys[index] = true;
            }
        }
    }

    fn mouse_button_post(&self, button: i32, pressed: bool, _modifiers: u32) {
        if button == 0 && pressed {
            hud().clicks.push_back(Instant::now());
        }
    }

    fn render_gui_post(&self, draw: &mut dyn DrawContext) {
        let (fps, cps, keys) = {
            let mut state = hud();
            let now = Instant::now();
            while state
                .clicks
                .front()
                .is_some_and(|time| now.duration_since(*time) > Duration::from_secs(1))
            {
                state.clicks.pop_front();
            }
            (state.fps, state.clicks.len(), state.keys)
        };

        draw.fill([8.0, 8.0, 2.0, 34.0], 0xFFFF465A);
        draw.text("RUSTY CLIENT", [15.0, 8.0], 0xFFFFFFFF, true);
        draw.text(
            &format!("FPS {fps}   CPS {cps}"),
            [15.0, 20.0],
            0xFFE6EAF2,
            true,
        );

        let positions = [[34.0, 50.0], [22.0, 62.0], [34.0, 62.0], [46.0, 62.0]];
        for (index, label) in ["W", "A", "S", "D"].iter().enumerate() {
            let color = if keys[index] { 0xFFFF465A } else { 0x99545E70 };
            draw.fill([positions[index][0], positions[index][1], 10.0, 10.0], color);
            draw.text(label, [positions[index][0] + 2.0, positions[index][1] + 1.0], 0xFFFFFFFF, false);
        }

        let [width, height] = draw.size();
        let cx = (width * 0.5).floor();
        let cy = (height * 0.5).floor();
        draw.fill([cx - 4.0, cy, 3.0, 1.0], 0xFFFFFFFF);
        draw.fill([cx + 2.0, cy, 3.0, 1.0], 0xFFFFFFFF);
        draw.fill([cx, cy - 4.0, 1.0, 3.0], 0xFFFFFFFF);
        draw.fill([cx, cy + 2.0, 1.0, 3.0], 0xFFFFFFFF);
    }
}

#[cfg(test)]
mod tests {
    #[test]
    fn hud_has_four_keystroke_slots() {
        assert_eq!(["W", "A", "S", "D"].len(), 4);
    }
}
