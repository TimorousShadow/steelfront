# Steelfront launcher

A small Windows app made with [Tauri](https://tauri.app). It installs the game files and opens the official Minecraft launcher.

| File | What it does |
|---|---|
| [`src/net.rs`](src/net.rs) | Downloads files, checks the signature and every SHA-256 |
| [`src/game.rs`](src/game.rs) | Everything it writes to your PC |
| [`src/server.rs`](src/server.rs) | Asks the server how many players are online |
| [`src/main.rs`](src/main.rs) | Connects the window to the code above |
| [`ui/`](ui) | The window |
| [`dist/launcher/`](dist/launcher) | A copy of the signed list on our server |

## Build it

You need [Rust](https://rustup.rs) and the [Tauri requirements for Windows](https://tauri.app/start/prerequisites/).

```powershell
cargo test --locked
cargo build --release --locked
```

The app is then in `target\release\Steelfront.exe`. It works like ours, but its SHA-256 will be different, because each build records things like its time and folder.

## Mac and Linux

The launcher in [`unix/`](unix) is written in Java. It reads the same signed list, refuses the same changed files and installs the same mods. [`unix/install.sh`](unix/install.sh) downloads it with a copy of Java 17 from Eclipse Temurin and checks the SHA-256 of both.
