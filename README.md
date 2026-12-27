# MinePhone 0.1.0 (step 1) - Fabric, Minecraft 1.21.11, client-side only

## Build
Option A (on your PC): install JDK 21 and Gradle 9.2.1, then run `gradle build` in this folder.
Option B (no setup): upload this folder to a GitHub repository (including `.github`),
open the Actions tab, wait for "build", download `minephone-jar`.
The mod jar is `build/libs/minephone-0.1.0.jar` (not the `-sources` one).

## Install
1. Install Fabric Loader for 1.21.11 (fabricmc.net/use).
2. Put Fabric API for 1.21.11 and the MinePhone jar in your `mods` folder.
3. In Options > Controls, unbind **Social Interactions** (vanilla also uses P), or give MinePhone another key.

## Use
P opens, Esc closes. Click to unlock. Scroll long lists and the calendar. Ctrl+V pastes.
Settings are saved in `config/minephone.json`.

## Multiplayer
Everything in this step runs only on your computer and sends nothing to the server.
Some servers limit client mods, so check their rules.

## Not built yet
Camera and gallery, music, phone in hand, notification sounds, custom icons and wallpapers,
Discord, TikTok.

## Porting to other versions
`core/` and `apps/` are plain Java. Only `platform/` (and the build files) depend on Minecraft.
