#!/bin/bash
set -euo pipefail

main() {
  local site="https://mc.timorousshadow.xyz/install"
  local jar_sum="b14b350f72b5679ea9865af411f5d643255adc8bef29b9ee7dc2900043725856"
  local base="https://github.com/adoptium/temurin17-binaries/releases/download/jdk-17.0.21.1%2B2/OpenJDK17U-jre"
  local system machine url sum root bin
  system="$(uname -s)"
  machine="$(uname -m)"
  [ "$(id -u)" != 0 ] || stop "Run this without sudo, as your normal user."

  case "$system/$machine" in
    Darwin/arm64) url="${base}_aarch64_mac_hotspot_17.0.21.1_2.tar.gz"; sum="398046289ca1acef2d3800d74c55a31f08b2fee32a17ee7c1c4e4ad7489f8311" ;;
    Darwin/x86_64) url="${base}_x64_mac_hotspot_17.0.21.1_2.tar.gz"; sum="5b92ba9954ca63470e896cb50acd17c94dc95d03208803617d04dc53ea2c845b" ;;
    Linux/x86_64) url="${base}_x64_linux_hotspot_17.0.21.1_2.tar.gz"; sum="5a092a0bc21de4c3d855480edd7945be9cfe157b38cdb84dac280511893bb009" ;;
    *) stop "Steelfront doesn't run on $system $machine. It needs a Mac, or 64-bit Linux on an Intel or AMD processor." ;;
  esac

  if [ "$system" = Darwin ]; then
    root="$HOME/Library/Application Support/steelfront-launcher"
  else
    root="${XDG_DATA_HOME:-$HOME/.local/share}/steelfront-launcher"
  fi
  mkdir -p "$root"
  work="$(mktemp -d "$root/new.XXXXXX")"
  trap 'rm -rf "$work"' EXIT

  if [ "$(cat "$root/java.txt" 2>/dev/null || true)" != "$sum" ]; then
    echo "Downloading Java 17 (about 45 MB)"
    get "$url" "$work/java.tar.gz" "$sum"
    mkdir "$work/java"
    tar -xzf "$work/java.tar.gz" -C "$work/java" --strip-components 1
    rm -rf "$root/java"
    mv "$work/java" "$root/java"
    echo "$sum" > "$root/java.txt"
  fi
  if [ "$system" = Darwin ]; then bin="$root/java/Contents/Home/bin/java"; else bin="$root/java/bin/java"; fi
  [ -x "$bin" ] || stop "Java didn't unpack correctly. Run this again."

  echo "Downloading the Steelfront launcher"
  get "$site/steelfront-launcher.jar" "$work/launcher.jar" "$jar_sum"
  mv "$work/launcher.jar" "$root/launcher.jar"
  get "$site/icon.png" "$work/icon.png" "3b926f20e9054b9acb8d058e93c9819f6b0873421e8921cf56f2a0d0f8f072c3"
  mv "$work/icon.png" "$root/icon.png"

  if [ "$system" = Darwin ]; then mac; else linux; fi
}

mac() {
  local app="$HOME/Applications/Steelfront.app"
  mkdir -p "$app/Contents/MacOS" "$app/Contents/Resources" "$work/icon.iconset"
  cat > "$app/Contents/Info.plist" <<'PLIST'
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0"><dict>
<key>CFBundleName</key><string>Steelfront</string>
<key>CFBundleIdentifier</key><string>xyz.timorousshadow.steelfront</string>
<key>CFBundleExecutable</key><string>Steelfront</string>
<key>CFBundleIconFile</key><string>icon</string>
<key>CFBundlePackageType</key><string>APPL</string>
<key>CFBundleVersion</key><string>1</string>
<key>NSHighResolutionCapable</key><true/>
</dict></plist>
PLIST
  cat > "$app/Contents/MacOS/Steelfront" <<'RUN'
#!/bin/bash
root="$HOME/Library/Application Support/steelfront-launcher"
exec "$root/java/Contents/Home/bin/java" -Xdock:name=Steelfront -Xdock:icon="$root/icon.png" -jar "$root/launcher.jar" "$@"
RUN
  chmod +x "$app/Contents/MacOS/Steelfront"
  if command -v sips >/dev/null && command -v iconutil >/dev/null; then
    for size in 128 256; do sips -z $size $size "$root/icon.png" --out "$work/icon.iconset/icon_${size}x${size}.png" >/dev/null 2>&1 || true; done
    iconutil -c icns "$work/icon.iconset" -o "$app/Contents/Resources/icon.icns" >/dev/null 2>&1 || true
  fi
  echo
  echo "Done. Steelfront is in the Applications folder inside your home folder."
  [ -n "${STEELFRONT_QUIET:-}" ] || open "$app"
}

linux() {
  local menu="${XDG_DATA_HOME:-$HOME/.local/share}/applications"
  mkdir -p "$HOME/.local/bin" "$menu"
  printf '#!/bin/bash\nexec "%s" -jar "%s" "$@"\n' "$bin" "$root/launcher.jar" > "$HOME/.local/bin/steelfront"
  chmod +x "$HOME/.local/bin/steelfront"
  printf '[Desktop Entry]\nType=Application\nName=Steelfront\nComment=Steelfront launcher\nExec="%s"\nIcon=%s\nCategories=Game;\nTerminal=false\n' "$HOME/.local/bin/steelfront" "$root/icon.png" > "$menu/steelfront.desktop"
  echo
  echo "Done. Open Steelfront from your applications menu, or run: ~/.local/bin/steelfront"
  if [ -z "${STEELFRONT_QUIET:-}" ] && [ -n "${DISPLAY:-}${WAYLAND_DISPLAY:-}" ]; then
    nohup "$HOME/.local/bin/steelfront" >/dev/null 2>&1 &
  fi
}

get() {
  local have
  curl -fL --proto '=https' --retry 3 --progress-bar -o "$2" "$1" || stop "Couldn't download $1"
  if command -v sha256sum >/dev/null; then have="$(sha256sum "$2" | cut -d' ' -f1)"; else have="$(shasum -a 256 "$2" | cut -d' ' -f1)"; fi
  [ "$have" = "$3" ] || stop "The download from $1 isn't the expected file, so nothing was installed."
}

stop() {
  echo "$1" >&2
  exit 1
}

main
