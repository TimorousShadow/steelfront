#![windows_subsystem = "windows"]

mod game;
mod net;
mod server;

use serde::{Deserialize, Serialize};
use std::sync::atomic::{AtomicBool, Ordering};
use tauri::{AppHandle, Emitter};

static BUSY: AtomicBool = AtomicBool::new(false);

#[derive(Clone, Serialize, Deserialize)]
#[serde(default)]
pub struct Choice {
    pub memory: u32,
    pub shaders: bool,
    pub textures: bool,
    pub lite: bool,
}

impl Default for Choice {
    fn default() -> Self {
        Choice { memory: 4, shaders: true, textures: true, lite: false }
    }
}

#[derive(Clone, Serialize)]
struct Step {
    text: String,
    part: f64,
}

#[derive(Serialize)]
struct Overview {
    choice: Choice,
    installed: Option<String>,
    latest: Option<String>,
    problem: Option<String>,
}

#[tauri::command(async)]
fn overview() -> Overview {
    let latest = net::manifest();
    Overview {
        choice: game::choice(),
        installed: game::installed(),
        problem: latest.as_ref().err().cloned(),
        latest: latest.ok().map(|m| m.version),
    }
}

#[tauri::command(async)]
fn players() -> Option<(u32, u32)> {
    server::players(net::HOST, 25565)
}

#[tauri::command(async)]
fn keep(choice: Choice) -> Result<(), String> {
    game::keep(&choice)
}

#[tauri::command(async)]
fn folder() -> Result<(), String> {
    game::open_folder()
}

#[tauri::command(async)]
fn play(app: AppHandle, choice: Choice) -> Result<(), String> {
    if BUSY.swap(true, Ordering::SeqCst) {
        return Err("Already working on it.".into());
    }
    let last = std::cell::Cell::new((0u64, -1i64));
    let tell = |text: &str, part: f64| {
        let now = (text.len() as u64, (part * 400.0) as i64);
        if last.replace(now) == now {
            return;
        }
        let _ = app.emit("step", Step { text: text.into(), part });
    };
    let result = game::play(&choice, &tell);
    BUSY.store(false, Ordering::SeqCst);
    result
}

fn main() {
    if std::env::args().any(|a| a == "--check") {
        let result = game::play(&game::choice(), &|text, part| println!("{part:.2} {text}"));
        std::process::exit(match result {
            Ok(()) => 0,
            Err(e) => {
                let _ = std::fs::write(std::env::temp_dir().join("steelfront-check.txt"), e);
                1
            }
        });
    }
    tauri::Builder::default()
        .invoke_handler(tauri::generate_handler![overview, players, keep, folder, play])
        .run(tauri::generate_context!())
        .expect("window");
}
