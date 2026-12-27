use ed25519_dalek::{Signature, VerifyingKey};
use serde::Deserialize;
use sha2::{Digest, Sha256};
use std::fs::{self, File};
use std::io::{Read, Write};
use std::path::{Component, Path, PathBuf};
use std::time::Duration;

pub const HOST: &str = "mc.timorousshadow.xyz";
const RELEASE: &[u8; 32] = include_bytes!("release.pub");

#[derive(Clone, Deserialize)]
pub struct Remote {
    #[serde(default)]
    pub path: String,
    pub url: String,
    pub sha256: String,
    pub size: u64,
    #[serde(default)]
    pub kind: String,
}

#[derive(Clone, Deserialize)]
pub struct Seed {
    pub path: String,
    pub text: String,
}

#[derive(Clone, Deserialize)]
pub struct Manifest {
    pub version: String,
    pub forge: String,
    pub installer: Remote,
    pub java: Remote,
    pub files: Vec<Remote>,
    pub seeds: Vec<Seed>,
    pub shaders: String,
    pub textures: String,
    pub icon: String,
}

fn client() -> Result<reqwest::blocking::Client, String> {
    reqwest::blocking::Client::builder()
        .user_agent("SteelfrontLauncher/0.1")
        .connect_timeout(Duration::from_secs(12))
        .timeout(None)
        .https_only(true)
        .build()
        .map_err(|e| e.to_string())
}

fn small(url: &str) -> Result<Vec<u8>, String> {
    let reply = client()?.get(url).timeout(Duration::from_secs(20)).send().and_then(|r| r.error_for_status()).map_err(|_| "Can't reach the Steelfront server. Check your internet connection.".to_string())?;
    let mut data = Vec::new();
    reply.take(4 << 20).read_to_end(&mut data).map_err(|e| e.to_string())?;
    Ok(data)
}

pub fn manifest() -> Result<Manifest, String> {
    let body = small(&format!("https://{HOST}/launcher/manifest.json"))?;
    let mark = small(&format!("https://{HOST}/launcher/manifest.sig"))?;
    check(&body, &mark)
}

fn check(body: &[u8], mark: &[u8]) -> Result<Manifest, String> {
    let bad = "The update isn't signed by Steelfront, so it was not installed.";
    let key = VerifyingKey::from_bytes(RELEASE).map_err(|_| bad)?;
    let mark = Signature::from_slice(mark).map_err(|_| bad)?;
    key.verify_strict(body, &mark).map_err(|_| bad)?;
    serde_json::from_slice(body).map_err(|_| "This launcher is too old. Download the new one.".into())
}

pub fn inside(root: &Path, path: &str) -> Result<PathBuf, String> {
    let relative = Path::new(path);
    if path.is_empty() || relative.components().any(|c| !matches!(c, Component::Normal(_))) {
        return Err(format!("Refused a file outside the game folder: {path}"));
    }
    Ok(root.join(relative))
}

pub fn matches(path: &Path, want: &Remote) -> bool {
    if fs::metadata(path).map(|m| m.len()).ok() != Some(want.size) {
        return false;
    }
    let Ok(mut file) = File::open(path) else { return false };
    let mut hash = Sha256::new();
    std::io::copy(&mut file, &mut hash).is_ok() && hex(&hash.finalize()) == want.sha256
}

fn hex(bytes: &[u8]) -> String {
    bytes.iter().map(|b| format!("{b:02x}")).collect()
}

pub fn fetch(want: &Remote, to: &Path, seen: &dyn Fn(u64)) -> Result<(), String> {
    if let Some(parent) = to.parent() {
        fs::create_dir_all(parent).map_err(|e| e.to_string())?;
    }
    let part = to.with_extension("part");
    let mut last = String::new();
    for _ in 0..3 {
        match attempt(want, &part, seen) {
            Ok(()) => return fs::rename(&part, to).map_err(|e| format!("Can't write {}: {e}", to.display())),
            Err(e) => last = e,
        }
    }
    let _ = fs::remove_file(&part);
    Err(last)
}

fn attempt(want: &Remote, part: &Path, seen: &dyn Fn(u64)) -> Result<(), String> {
    let name = want.url.rsplit('/').next().unwrap_or("file").replace("%20", " ").replace("%2B", "+");
    let mut reply = client()?.get(&want.url).send().and_then(|r| r.error_for_status()).map_err(|_| format!("Couldn't download {name}."))?;
    let mut file = File::create(part).map_err(|e| e.to_string())?;
    let mut hash = Sha256::new();
    let mut buffer = vec![0u8; 1 << 16];
    let mut done = 0u64;
    loop {
        let n = reply.read(&mut buffer).map_err(|_| format!("The download of {name} was cut off."))?;
        if n == 0 {
            break;
        }
        done += n as u64;
        if done > want.size {
            return Err(format!("{name} is not the expected file."));
        }
        hash.update(&buffer[..n]);
        file.write_all(&buffer[..n]).map_err(|e| e.to_string())?;
        seen(done);
    }
    if done != want.size || hex(&hash.finalize()) != want.sha256 {
        return Err(format!("{name} is not the expected file."));
    }
    Ok(())
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn signed_update_is_accepted_and_changed_ones_are_not() {
        let body = fs::read("dist/launcher/manifest.json").unwrap();
        let mark = fs::read("dist/launcher/manifest.sig").unwrap();
        assert!(check(&body, &mark).is_ok());
        for at in [0, 20, body.len() / 2, body.len() - 1] {
            let mut other = body.clone();
            other[at] ^= 1;
            assert!(check(&other, &mark).is_err());
        }
        let mut other = mark.clone();
        other[3] ^= 1;
        assert!(check(&body, &other).is_err());
        assert!(check(&body, &[]).is_err());
    }

    #[test]
    fn files_stay_in_the_game_folder() {
        let root = Path::new("C:/game");
        assert!(inside(root, "mods/a.jar").is_ok());
        for bad in ["", "../a", "mods/../../a", "C:/a", "/a", "\\\\host\\a"] {
            assert!(inside(root, bad).is_err(), "{bad}");
        }
    }
}
