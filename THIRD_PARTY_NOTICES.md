# Third-party notices

XClient bundles the following independent Fabric mods as nested JARs using
Fabric Loom's `include` configuration. Their original mod files remain separate
inside the built XClient JAR; their code is not merged into XClient's source.

## CIT Resewn fork 1.0

- Purpose: legacy OptiFine/MCPatcher `.properties` custom item textures and armor.
- Compatibility declared by the release: Minecraft 1.21.5-1.21.9, Fabric, client-side.
- License: MIT.
- Release: https://modrinth.com/mod/cit-resewn-fork/version/hK999CZp
- Original upstream project: https://github.com/SHsuperCM/CITResewn
- The supplied upstream archive's `LICENSE` is retained as `LICENSE-CIT-RESEWN-MIT`.

## Variants-CIT 5.1.0+1.21.5

- Purpose: JSON-based item, equipment/durability, and enchantment variants used by
  the supplied Phiro and Showy's durability packs.
- Compatibility: exact Minecraft 1.21.5 Fabric client release; Modrinth marks this
  release as Beta.
- License: EUPL-1.2.
- Release: https://modrinth.com/mod/variants-cit/version/5.1.0%2B1.21.5
- Source and full license: https://github.com/Estecka/mc-Variants-CIT

## Skyboxify 2.1 for Minecraft 1.21.5

- Purpose: OptiFine/MCPatcher custom sky definitions and textures.
- Compatibility: Minecraft 1.21.5 Fabric client release.
- License: GPL-3.0-only. The upstream project also retains an original MIT notice
  for portions derived from earlier work.
- Release: https://modrinth.com/mod/skyboxify/version/6r3DC8Qt
- Source and license: https://github.com/Legacy-Visuals-Project/Skyboxify
- A copy of GPL-3.0 is included as `LICENSE-SKYBOXIFY-GPL-3.0`.
- The original MIT notice is included as `LICENSE-SKYBOXIFY-ORIGINAL-MIT`.

## In-Game Account Switcher 9.0.9 (built from source, embedded)

- Purpose: switch Minecraft accounts (Microsoft and offline) in-game from the title screen "Switcher" button.
- Authors: Copyright (C) 2015-2022 The_Fireplace, Copyright (C) 2021-2026 VidTu, and contributors.
- License: LGPL-3.0-or-later. Full text in `ias/LICENSE-IAS-LGPL-3.0` (and `ias/LICENSE-GPL-3.0`), upstream notice in `ias/NOTICE-IAS`.
- Source: https://github.com/The-Fireplace-Minecraft-Mods/In-Game-Account-Switcher
- The upstream 1.21.5 source is included unmodified in the `ias` subproject (package `ru.vidtu.ias`). Its compiled classes are merged into the XClient jar at build time; it is not a separate mod.

## Important build note

The Gradle `include` configuration is non-transitive. These selected releases
declare Fabric API as their only required game dependency or no additional
required content; XClient already declares Fabric API. Optional Mod Menu
integration is not bundled because XClient does not require Mod Menu.

## Health Indicators (ported)

- Purpose: hearts / numbers / armor points above entities, filters, damage direction indicator.
- Original project: Health Indicators by AdyTech99 (https://github.com/AdyTech99/HealthIndicators).
- License: LGPL-3.0. The supplied upstream archive's `LICENSE` is retained as `LICENSE-HEALTH-INDICATORS-LGPL-3.0`.
- XClient contains a 1.21.5 / Yarn port of its rendering, tracking and damage-direction code (package
  `dev.xclient.healthindicators`), with settings screens that replace the upstream YACL screen.

## No Friendly Fire (independent implementation)

- Purpose: protected-players list that stops you from hitting friends, add/remove by crosshair key, clear key, on/off,
  and a near-tracking compass in the action bar.
- Inspired by the public description of the "No Friendly Fire" (FriendGuard) mod by lykiaofficial, which is
  "All Rights Reserved". No code, assets or decompiled output from that mod are used. XClient's version
  (package `dev.xclient.nofriendlyfire`) is written from scratch against Fabric API's `AttackEntityCallback`.
  
