# XClient Advanced (Minecraft 1.21.5 Fabric)

Client-side HUD starter with configurable toggles, draggable HUD editor, color cycling, and active HUD rendering for FPS, coordinates, armor status, potion effects, durability, keystrokes, and basic SMP/session information.

## Build
Use Java 21 and run `gradle build --no-daemon`. The JAR will be in `build/libs/`.

## Controls
- Right Shift: open XClient menu
- HUD Editor: drag the displayed HUD modules
- Settings: cycle HUD color and choose potion layout preset

## Notes
This project is designed for Fabric 1.21.5. The four potion presets are original approximations inspired by common PvP client layouts, not exact copies of proprietary client assets. SMP Info displays local session information available through the client; ping may be unavailable in singleplayer.


## Zoom
- Open the XClient menu with Right Shift.
- Enable the Zoom module in the module list.
- Open Settings / Presets -> Zoom settings to change zoom level and Hold/Toggle activation.
- Default zoom key is C. Rebind it under Minecraft Options -> Controls -> Key Binds.
- Zoom smoothly changes the camera FOV and restores the original FOV when released or disabled.

- 


## Brightness

XGui includes a configurable client-side brightness module. The default activation key is B.
Open XGui with Right Shift, select Visual (or All), and use the Brightness settings gear to adjust the light-level floor, activation mode, and keybind. A level of 100% forces the client light calculation to full brightness; lower levels raise the minimum light level.

Brightness is client-side only and does not change server light levels, mob spawning, or world data.



## Smooth Zoom
Zoom is applied at render-frame level with a frame-rate-independent ease-in/ease-out transition. It does not overwrite the user's Minecraft FOV option.


## Totem Tweaks (1.21.5)

XClient includes an optional client-side Totem Tweaks visualizer for passive mobs
and dropped item entities. It draws configurable colored outlines, with toggles
for each entity category and a selectable render distance. It does not outline
players or hostile entities and does not provide targeting, reach, or combat
indicators. Open Right Shift, enable **Totem Tweaks**, then open **Totem Tweaks
settings**.


## Totem Tweaks
Totem Tweaks provides client-side customization for the held totem and its pop animation.
Settings are available from XGui > Settings / Presets > Totem Tweaks.



## Shield Fixes (ported for Minecraft 1.21.5)

XClient includes a client-side port inspired by Walksy's MIT-licensed Shield Fixes source.
It restores the active shield stack/use timer for remote players when the server's
using-item state indicates that they are blocking, plays shield-block feedback when
you attack a player who is blocking, and plays the shield-break sound on shield-disable
status. The optional **Factor vanilla raise delay** setting waits for five tracked
use ticks before treating a remote shield as fully raised.

Open Right Shift, enable **Shield Fixes** in the PvP category, and use its gear button
to configure the delay option. WalksyLib is not required by XClient.

The supplied upstream source archive is configured for Minecraft 26.2; this XClient
implementation is a separate 1.21.5 Yarn-mappings port, not a binary or source drop-in.


## Auto Sprint Fix

Auto Sprint Fix preserves Minecraft's sticky/toggle sprint state while the client
processes a respawn. Enable **Auto Sprint Fix** in the PvP category. It is enabled
by default and can be switched off like the other XClient modules.

This is a 1.21.5 Yarn-mappings reimplementation of the behavior described by the
supplied AutoSprintFix source (MC-263293; upstream project by Fesaa, GPL-3.0).
It does not force sprint while moving; it prevents the respawn flow from clearing
the user's existing sticky/toggle-key state.


## Built-in Custom Item Textures, Durability Variants and OptiFine Skies (1.21.5)

XClient bundles three client-side compatibility engines automatically as nested Fabric
mods in the output XClient JAR. They load with XClient; there is no XGui button,
module toggle, or separate mod JAR to install.

- **Classic OptiFine/CIT `.properties` packs:** handled by the CIT Resewn fork. It
  recognises `assets/minecraft/optifine/cit` and
  `assets/minecraft/citresewn/cit`, including name-based item textures, armor CIT,
  damage conditions, and enchantment-related CIT rules.
- **Variants-CIT JSON packs:** handled by Variants-CIT. This is the format used by
  the supplied Phiro durability overlay and Showy's Dura+ pack.
- **OptiFine custom skies:** handled by Skyboxify, which reads OptiFine sky
  properties under `assets/minecraft/optifine/sky`.

The engines are always loaded, but resource packs still need to be enabled in
Minecraft's Resource Packs screen. XClient does not add textures or skies on its
own; the selected packs provide those assets and rules. Do not also install
separate copies of the bundled CIT Resewn fork, Variants-CIT, or Skyboxify in the
game's `mods` folder, as duplicate mod IDs can prevent the game from starting.

### Supplied pack format notes

- **Durability Overlay (Phiro811):** the supplied pack includes an `overlay_1_21_5`
  entry with pack format 55 and JSON durability definitions.
- **IndianBattles Durability Overlay:** uses classic `.properties` armor CIT under
  `assets/minecraft/citresewn/cit/armor`. Its metadata declares supported pack
  formats 34-46, not 55, so Minecraft 1.21.5 may flag it as an older/incompatible
  pack. This source pack was not modified.
- **Showy's Dura+ Overlay:** uses Variants-CIT JSON definitions for diamond and
  netherite armor and an enchantment-type definition. Its `pack.mcmeta` says
  1.21.4-1.21.11 and requires Variants-CIT; the pack itself was not modified.
- **Haimiya_Pack_1.0.5:** contains an OptiFine sky definition at
  `assets/minecraft/optifine/sky/world0/sky6.properties` with `starfield.png`.
  Its metadata advertises a broad supported range, but its declared `pack_format`
  is 64; actual visual compatibility on Minecraft 1.21.5 still needs an in-game
  check.

### Bundled engine versions

- CIT Resewn fork 1.0 (Modrinth declares Minecraft 1.21.5-1.21.9 compatibility).
- Variants-CIT 5.1.0+1.21.5 (Beta release for Minecraft 1.21.5).
- Skyboxify 2.1 (release for Minecraft 1.21.5).

The supplied `CITResewn-main.zip` is the upstream source and its versioned build
files target Minecraft 1.21.0/1.21.1. XClient keeps Minecraft 1.21.5 and uses
the maintained 1.21-compatible fork rather than downgrading or copying those
older renderer hooks directly.


## Discord Rich Presence

XClient can publish the current Minecraft state to the local Discord desktop client.
It shows the XClient application artwork, the current server/world name, and elapsed
session time. It is client-side only.

To enable it, create a Discord application and put its numeric Application ID in:
`config/xclient/discord_rpc.json`

Example:
```json
{
  "applicationId": "YOUR_DISCORD_APPLICATION_ID"
}
```

Upload `src/main/resources/assets/xclient/textures/gui/xclient_rpc_logo.jpg` to the
Discord Developer Portal application's Rich Presence Art Assets and name the asset
`xclient_logo` (lowercase). Discord uses registered application assets for the
large image; the bundled original is provided at its original resolution for upload.
Discord desktop must be running. If the config file is first generated while the game
is running, restart Minecraft after entering the Application ID.


## Discord Rich Presence

Open **XClient Settings → Discord Rich Presence** in-game. Enter the Discord
Application ID created in the Discord Developer Portal and press **Connect
Discord**. XClient communicates with the Discord Desktop application through
its local IPC interface and publishes the current Minecraft server/world and
session elapsed time using the `xclient_logo` Rich Presence asset.

The Discord account already signed in to Discord Desktop is used automatically.
This feature does not request Discord passwords, OAuth tokens, or account
credentials. Discord Desktop must be running and the `xclient_logo` image must
be uploaded in the application's Rich Presence assets. The connection choice
and Application ID are saved in `config/xclient/discord_rpc.json`; the settings
can also be changed from inside the game.
