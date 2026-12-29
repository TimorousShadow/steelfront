<p align="center"><img src="media/banner.jpg" alt="Steelfront: a tank in front of two cooling towers at sunset"></p>

<p align="center">
  <b>A Minecraft survival server with tanks, aircraft, factions and nuclear power.</b><br>
  This repo shows what the launcher downloads and what it does on your PC.
</p>

<p align="center">
  <a href="https://steelfront.xyz/install">Install</a> ·
  <a href="DOWNLOADS.md">Every download</a> ·
  <a href="launcher">Launcher source</a> ·
  <a href="game">Game source</a> ·
  <a href="CHANGELOG.md">Changelog</a>
</p>

<table>
  <tr>
    <td width="50%"><img src="media/plant.jpg" alt="A nuclear power plant with two reactors and two cooling towers"></td>
    <td width="50%"><img src="media/carrier.jpg" alt="The deck of the flying carrier where players start"></td>
  </tr>
  <tr>
    <td><img src="media/shop.jpg" alt="The shop screen with buy and sell prices"></td>
    <td><img src="media/style.jpg" alt="The style screen with titles and a preview of the character"></td>
  </tr>
</table>

<h2><img src="media/head-join.png" height="35" alt="Join the server"></h2>

1. Install the [official Minecraft launcher](https://www.minecraft.net/download) and sign in once. You need Minecraft: Java Edition.
2. Get the Steelfront launcher from [steelfront.xyz/install](https://steelfront.xyz/install). On Mac and Linux, run `curl -fsSL https://steelfront.xyz/install/install.sh | bash` instead ([read it first](launcher/unix/install.sh)).
3. Press **Install**, then press **Play** in the Minecraft launcher that opens.

Windows warns about an unknown publisher because the launcher isn't signed with a paid certificate. You can compare its SHA-256 with the one in [DOWNLOADS.md](DOWNLOADS.md), or [build it yourself](launcher/README.md).

<h2><img src="media/head-download.png" height="35" alt="What you download"></h2>

<p align="center"><img src="media/how.png" alt="The launcher gets a signed list from steelfront.xyz, downloads each file from its official source, checks its SHA-256, and installs into two folders"></p>

Only one file is ours: `steelfront.jar`. The rest comes straight from the people who make it. [DOWNLOADS.md](DOWNLOADS.md) lists every file with its size, link and SHA-256.

<h2><img src="media/head-pc.png" height="35" alt="On your PC"></h2>

| | What the launcher does |
|---|---|
| **Creates** | `%APPDATA%\.steelfront`, with the game, its settings and its mods. On a Mac it's `~/Library/Application Support/steelfront`, on Linux `~/.steelfront` |
| **Changes** | In `%APPDATA%\.minecraft`, it installs Forge and adds a profile called Steelfront. It first saves a copy of your profile list as `launcher_profiles.json.before-steelfront` |
| **Moves** | Mods you add to the Steelfront folder yourself go to `removed mods`. It doesn't touch your other mod folders |
| **Reads** | How much memory your PC has, to pick the settings, and whether the Minecraft launcher is open |
| **Contacts** | `steelfront.xyz`, plus Modrinth, Forge and GitHub for downloads. The Forge installer also contacts Mojang |

It has no ads, analytics or background service, and it never asks for a password. You sign in inside Minecraft's own launcher.

**To remove it:** delete `%APPDATA%\.steelfront`, then delete the Steelfront profile in the Minecraft launcher.

**On the server,** we see what any Minecraft server sees: your username, account ID, IP address, chat and commands. It also saves your progress, when you were last online, in-game money transactions, reports and punishments.

<h2><img src="media/head-check.png" height="35" alt="Check it yourself"></h2>

**Check your installed files.** This compares them with the signed list. It only reads files and changes nothing.

```powershell
powershell -ExecutionPolicy Bypass -File tools\check.ps1
```

**Check that the game file matches this source.** This compiles [`game/`](game) and compares it with your `steelfront.jar`, instruction by instruction. You need Java 17.

```powershell
cd game
.\gradlew compare "-Pjar=$env:APPDATA\.steelfront\mods\steelfront.jar"
```

**Check the server itself.** This downloads every file on the list from its real source and checks the signature and SHA-256 of each. You need Python 3 and OpenSSL.

```
python tools/check.py
```

<h2><img src="media/head-private.png" height="35" alt="What stays private"></h2>

Three things in `steelfront.jar` can't be read here:

- **Server code.** Code that only runs on the server, such as damage, the bank and moderation, isn't in the file you download. Those methods are empty in the jar and here too. [EMPTIED.txt](game/EMPTIED.txt) lists all of them.
- **3D models.** They're encrypted in one file, `vault.bin`, and unlock when you join our server. It only holds models and their textures, never code. [CONTENTS.txt](game/CONTENTS.txt) lists what's inside.
- **Recoloured menus.** These are Minecraft's own menu pictures in our colours, so we can't republish them. [CONTENTS.txt](game/CONTENTS.txt) lists them too.

The keys that sign updates and identify the server aren't in this repo.

<h2><img src="media/head-credits.png" height="35" alt="Credits"></h2>

- **Create:** [Create](https://modrinth.com/mod/create) by The Create Team. Code MIT, art all rights reserved, used unmodified. The changed recipe files in our mod come from its MIT part.
- **Create Crafts & Additions:** [Create Crafts & Additions](https://modrinth.com/mod/createaddition) by MRH0. MIT, used unmodified.
- **Guns:** [Timeless and Classics Zero](https://modrinth.com/mod/timeless-and-classics-zero) by its authors. Code GPL-3.0, art CC BY-NC-ND 4.0, used unmodified.
- **Mods:** Embeddium, Oculus, FerriteCore, ModernFix, ImmediatelyFast and Entity Culling.
- **Looks:** Faithful 64x and Complementary Reimagined.
- **Fonts:** Montserrat, B612 and Silkscreen, under the SIL Open Font License.
- **Emojis:** Twemoji, under CC BY 4.0.
- **Sounds:** CC0 recordings from OpenGameArt. [Full list](game/src/main/resources/assets/steelfront/sounds/CREDITS.txt).

The code in this repo is under the [GPL-3.0](LICENSE). The Steelfront name, logo, pictures and artwork are not, and all rights to them are reserved.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
