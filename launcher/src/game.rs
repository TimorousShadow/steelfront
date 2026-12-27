use crate::net::{self, Manifest, Remote};
use crate::Choice;
use serde_json::{json, Value};
use std::cell::Cell;
use std::fs;
use std::os::windows::process::CommandExt;
use std::path::{Path, PathBuf};
use std::process::Command;

const QUIET: u32 = 0x08000000;
type Tell<'a> = &'a dyn Fn(&str, f64);

fn roaming() -> PathBuf {
    PathBuf::from(std::env::var_os("APPDATA").unwrap_or_default())
}

fn home() -> PathBuf {
    std::env::var_os("STEELFRONT_HOME").map(PathBuf::from).unwrap_or_else(|| roaming().join(".steelfront"))
}

fn minecraft() -> PathBuf {
    std::env::var_os("STEELFRONT_MINECRAFT").map(PathBuf::from).unwrap_or_else(|| roaming().join(".minecraft"))
}

fn say(e: std::io::Error) -> String {
    format!("Can't write to the game folder: {e}")
}

#[repr(C)]
#[derive(Default)]
struct Memory {
    length: u32,
    load: u32,
    total: u64,
    rest: [u64; 6],
}

#[link(name = "kernel32")]
extern "system" {
    fn GlobalMemoryStatusEx(memory: *mut Memory) -> i32;
}

fn ram() -> u64 {
    let mut m = Memory { length: std::mem::size_of::<Memory>() as u32, ..Default::default() };
    if unsafe { GlobalMemoryStatusEx(&mut m) } == 0 { 0 } else { m.total }
}

fn lite(choice: &Choice) -> Result<(), String> {
    let root = home();
    let mark = root.join("lite.txt");
    let was = fs::read_to_string(&mark).unwrap_or_default() == "on";
    if was == choice.lite {
        return Ok(());
    }
    let options = root.join("options.txt");
    let values = [("renderDistance", "6", "10"), ("simulationDistance", "5", "8"), ("graphicsMode", "0", "1"), ("ao", "false", "true"), ("renderClouds", "\"false\"", "\"true\""), ("particles", "1", "0"), ("entityShadows", "false", "true"), ("entityDistanceScaling", "0.5", "1.0"), ("biomeBlendRadius", "0", "2"), ("mipmapLevels", "2", "4")];
    for (key, low, normal) in values {
        line(&options, key, ':', if choice.lite { low } else { normal })?;
    }
    let display = root.join("config/steelfront-display.json");
    let mut now: Value = fs::read(&display).ok().and_then(|b| serde_json::from_slice(&b).ok()).filter(|v: &Value| v.is_object()).unwrap_or_else(|| json!({}));
    now["quality"] = json!(if choice.lite { 0 } else { 2 });
    if let Some(all) = now.as_object_mut() {
        all.remove("before");
    }
    fs::create_dir_all(root.join("config")).map_err(say)?;
    fs::write(&display, serde_json::to_vec_pretty(&now).unwrap_or_default()).map_err(say)?;
    fs::write(mark, if choice.lite { "on" } else { "off" }).map_err(say)
}

pub fn choice() -> Choice {
    match fs::read(home().join("launcher.json")) {
        Ok(b) => serde_json::from_slice(&b).unwrap_or_default(),
        Err(_) if ram() > 0 && ram() < 9 << 30 => Choice { memory: 3, shaders: false, textures: false, lite: true },
        Err(_) => Choice::default(),
    }
}

pub fn keep(choice: &Choice) -> Result<(), String> {
    fs::create_dir_all(home()).map_err(say)?;
    fs::write(home().join("launcher.json"), serde_json::to_vec_pretty(choice).unwrap_or_default()).map_err(say)
}

pub fn installed() -> Option<String> {
    fs::read_to_string(home().join("version.txt")).ok().map(|s| s.trim().to_string())
}

pub fn open_folder() -> Result<(), String> {
    fs::create_dir_all(home()).map_err(say)?;
    Command::new("explorer").arg(home()).spawn().map(|_| ()).map_err(|e| e.to_string())
}

pub fn play(choice: &Choice, tell: Tell) -> Result<(), String> {
    keep(choice)?;
    tell("Checking for updates", 0.02);
    let m = net::manifest()?;
    if !minecraft().exists() && !official() {
        return Err("Install the official Minecraft launcher first and sign in once.".into());
    }
    files(&m, tell)?;
    forge(&m, tell)?;
    tell("Adding the Steelfront profile", 0.96);
    seeds(&m, choice)?;
    profile(&m, choice)?;
    fs::write(home().join("version.txt"), &m.version).map_err(say)?;
    if std::env::var_os("STEELFRONT_STAY").is_none() {
        tell("Opening the Minecraft launcher", 1.0);
        open()?;
    }
    Ok(())
}

fn download(list: Vec<(Remote, PathBuf)>, label: &str, from: f64, to: f64, tell: Tell) -> Result<(), String> {
    let total: u64 = list.iter().map(|(r, _)| r.size).sum::<u64>().max(1);
    let before = Cell::new(0u64);
    for (want, path) in &list {
        net::fetch(want, path, &|n| {
            let done = before.get() + n;
            tell(&format!("{label}, {} of {} MB", done >> 20, (total >> 20).max(1)), from + (to - from) * done as f64 / total as f64);
        })?;
        before.set(before.get() + want.size);
    }
    Ok(())
}

fn files(m: &Manifest, tell: Tell) -> Result<(), String> {
    let root = home();
    let mut missing = Vec::new();
    for file in &m.files {
        let path = net::inside(&root, &file.path)?;
        if !net::matches(&path, file) {
            missing.push((file.clone(), path));
        }
    }
    download(missing, "Downloading game files", 0.05, 0.45, tell)?;
    let mods = root.join("mods");
    if let Ok(list) = fs::read_dir(&mods) {
        for entry in list.flatten() {
            let name = format!("mods/{}", entry.file_name().to_string_lossy());
            if entry.path().is_file() && !m.files.iter().any(|f| f.path == name) {
                let aside = root.join("removed mods");
                fs::create_dir_all(&aside).map_err(say)?;
                fs::rename(entry.path(), aside.join(entry.file_name())).map_err(|_| "Close Minecraft first, then try again.".to_string())?;
            }
        }
    }
    Ok(())
}

fn java(m: &Manifest, tell: Tell) -> Result<PathBuf, String> {
    let gamma = "java-runtime-gamma/windows-x64/java-runtime-gamma/bin/java.exe";
    let local = PathBuf::from(std::env::var_os("LOCALAPPDATA").unwrap_or_default());
    let own = home().join("java");
    let known = [
        local.join("Packages/Microsoft.4297127D64EC6_8wekyb3d8bbwe/LocalCache/Local/runtime").join(gamma),
        minecraft().join("runtime").join(gamma),
        PathBuf::from("C:/Program Files (x86)/Minecraft Launcher/runtime").join(gamma),
    ];
    if std::env::var_os("STEELFRONT_OWN_JAVA").is_none() {
        if let Some(found) = known.into_iter().find(|p| p.exists()) {
            return Ok(found);
        }
    }
    let find = || fs::read_dir(&own).ok()?.flatten().map(|e| e.path().join("bin/java.exe")).find(|p| p.exists());
    if let Some(found) = find() {
        return Ok(found);
    }
    let pack = home().join("java.zip");
    download(vec![(m.java.clone(), pack.clone())], "Downloading Java", 0.45, 0.6, tell)?;
    let file = fs::File::open(&pack).map_err(say)?;
    zip::ZipArchive::new(file).and_then(|mut z| z.extract(&own)).map_err(|e| format!("Couldn't unpack Java: {e}"))?;
    let _ = fs::remove_file(&pack);
    find().ok_or_else(|| "Couldn't unpack Java.".into())
}

fn forge(m: &Manifest, tell: Tell) -> Result<(), String> {
    let root = minecraft();
    let id = root.join("versions").join(&m.forge).join(format!("{}.json", m.forge));
    let done = home().join("forge.txt");
    if id.exists() && (fs::read_to_string(&done).ok().as_deref() == Some(m.forge.as_str()) || root.join("libraries/net/minecraftforge/forge").exists()) {
        return Ok(());
    }
    let java = java(m, tell)?;
    fs::create_dir_all(&root).map_err(say)?;
    let profiles = root.join("launcher_profiles.json");
    if !profiles.exists() {
        fs::write(&profiles, "{\"profiles\":{},\"settings\":{},\"version\":3}").map_err(say)?;
    }
    let jar = home().join("forge-installer.jar");
    download(vec![(m.installer.clone(), jar.clone())], "Downloading Forge", 0.6, 0.65, tell)?;
    tell("Installing Forge, this takes a minute or two", 0.7);
    let out = Command::new(java).arg("-jar").arg(&jar).arg("--installClient").arg(&root).current_dir(home()).creation_flags(QUIET).output().map_err(|e| format!("Couldn't start the Forge installer: {e}"))?;
    let _ = fs::write(home().join("forge-install.log"), &out.stdout);
    if !out.status.success() || !id.exists() {
        return Err("Forge didn't install. The details are in forge-install.log in the game folder.".into());
    }
    let _ = fs::remove_file(&jar);
    let _ = fs::remove_file(home().join("forge-installer.jar.log"));
    fs::write(done, &m.forge).map_err(say)
}

fn line(path: &Path, key: &str, mark: char, value: &str) -> Result<(), String> {
    let old = fs::read_to_string(path).unwrap_or_default();
    let start = format!("{key}{mark}");
    let mut lines: Vec<String> = old.lines().filter(|l| !l.starts_with(&start)).map(String::from).collect();
    lines.push(format!("{start}{value}"));
    if let Some(parent) = path.parent() {
        fs::create_dir_all(parent).map_err(say)?;
    }
    fs::write(path, lines.join("\n") + "\n").map_err(say)
}

fn seeds(m: &Manifest, choice: &Choice) -> Result<(), String> {
    let root = home();
    for seed in &m.seeds {
        let path = net::inside(&root, &seed.path)?;
        if !path.exists() {
            if let Some(parent) = path.parent() {
                fs::create_dir_all(parent).map_err(say)?;
            }
            fs::write(path, &seed.text).map_err(say)?;
        }
    }
    let oculus = root.join("config/oculus.properties");
    line(&oculus, "shaderPack", '=', &m.shaders)?;
    line(&oculus, "enableShaders", '=', if choice.shaders { "true" } else { "false" })?;
    let options = root.join("options.txt");
    let old = fs::read_to_string(&options).unwrap_or_default();
    let mut packs: Vec<String> = old.lines().find_map(|l| l.strip_prefix("resourcePacks:")).and_then(|l| serde_json::from_str(l).ok()).unwrap_or_else(|| vec!["vanilla".into(), "mod_resources".into()]);
    let ours = format!("file/{}", m.textures);
    packs.retain(|p| *p != ours);
    if choice.textures {
        packs.push(ours);
    }
    line(&options, "resourcePacks", ':', &serde_json::to_string(&packs).unwrap_or_default())?;
    lite(choice)
}

fn running() -> bool {
    let list = Command::new("tasklist").args(["/FO", "CSV", "/NH"]).creation_flags(QUIET).output().map(|o| String::from_utf8_lossy(&o.stdout).to_lowercase()).unwrap_or_default();
    list.contains("\"minecraft.exe\"") || list.contains("\"minecraftlauncher.exe\"")
}

fn profile(m: &Manifest, choice: &Choice) -> Result<(), String> {
    let root = minecraft();
    let now = stamp();
    let memory = choice.memory.clamp(2, 16);
    for name in ["launcher_profiles.json", "launcher_profiles_microsoft_store.json"] {
        let path = root.join(name);
        if !path.exists() {
            continue;
        }
        let text = fs::read_to_string(&path).map_err(say)?;
        let mut all: Value = serde_json::from_str(&text).map_err(|_| format!("Minecraft's {name} is damaged. Open the Minecraft launcher once to repair it."))?;
        if !all["profiles"].is_object() {
            all["profiles"] = json!({});
        }
        let old = all["profiles"]["steelfront"].clone();
        let mut new = json!({
            "created": old["created"].as_str().unwrap_or(&now),
            "gameDir": home().to_string_lossy(),
            "icon": m.icon,
            "javaArgs": format!("-Xmx{memory}G -XX:+UseG1GC -XX:MaxGCPauseMillis=50"),
            "lastUsed": now,
            "lastVersionId": m.forge,
            "name": "Steelfront",
            "type": "custom"
        });
        let mut same = old.clone();
        same["lastUsed"] = new["lastUsed"].clone();
        if same != new {
            if std::env::var_os("STEELFRONT_STAY").is_none() && running() {
                return Err("Close the Minecraft launcher, then press Play again.".into());
            }
        }
        if let Some(o) = new.as_object_mut() {
            o.retain(|_, v| !v.is_null());
        }
        all["profiles"]["steelfront"] = new;
        let backup = root.join(format!("{name}.before-steelfront"));
        if !backup.exists() {
            fs::write(&backup, &text).map_err(say)?;
        }
        let part = root.join(format!("{name}.steelfront-part"));
        fs::write(&part, serde_json::to_vec_pretty(&all).unwrap_or_default()).map_err(say)?;
        fs::rename(&part, &path).map_err(say)?;
    }
    Ok(())
}

fn stamp() -> String {
    let secs = std::time::SystemTime::now().duration_since(std::time::UNIX_EPOCH).map(|d| d.as_secs()).unwrap_or(0) as i64;
    let days = secs.div_euclid(86400);
    let z = days + 719468;
    let era = z.div_euclid(146097);
    let doe = z.rem_euclid(146097);
    let yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let day = doy - (153 * mp + 2) / 5 + 1;
    let month = if mp < 10 { mp + 3 } else { mp - 9 };
    let year = yoe + era * 400 + if month <= 2 { 1 } else { 0 };
    let s = secs.rem_euclid(86400);
    format!("{year:04}-{month:02}-{day:02}T{:02}:{:02}:{:02}.000Z", s / 3600, s / 60 % 60, s % 60)
}

fn store() -> PathBuf {
    PathBuf::from(std::env::var_os("LOCALAPPDATA").unwrap_or_default()).join("Packages/Microsoft.4297127D64EC6_8wekyb3d8bbwe")
}

fn classic() -> Option<PathBuf> {
    ["C:/Program Files (x86)/Minecraft Launcher/MinecraftLauncher.exe", "C:/Program Files/Minecraft Launcher/MinecraftLauncher.exe", "C:/XboxGames/Minecraft Launcher/Content/Minecraft.exe"].iter().map(PathBuf::from).find(|p| p.exists())
}

fn official() -> bool {
    store().exists() || classic().is_some()
}

fn open() -> Result<(), String> {
    let started = if store().exists() {
        Command::new("explorer").arg("shell:AppsFolder\\Microsoft.4297127D64EC6_8wekyb3d8bbwe!Minecraft").spawn()
    } else if let Some(path) = classic() {
        Command::new(path).spawn()
    } else {
        return Err("Install the official Minecraft launcher from minecraft.net, then press Play again.".into());
    };
    started.map(|_| ()).map_err(|e| format!("Couldn't open the Minecraft launcher: {e}"))
}
