<div align="center">

# Solid Self

**Solid players with Iris shaders. No more see-through skins, and world outlines finally include you.**

[![Modrinth](https://img.shields.io/badge/Modrinth-Download-1bd96a?style=flat-square&logo=modrinth&logoColor=white)](https://modrinth.com/mod/solid-self)
[![Release](https://img.shields.io/github/v/release/Cloakyi/solid-self?style=flat-square&color=555&label=Release)](https://github.com/Cloakyi/solid-self/releases/latest)
[![Build](https://img.shields.io/github/actions/workflow/status/Cloakyi/solid-self/build.yml?branch=main&style=flat-square&label=Build)](https://github.com/Cloakyi/solid-self/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-26.1%20to%2026.3-555?style=flat-square)
![Fabric](https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=flat-square)
[![License](https://img.shields.io/badge/License-Cloaki%20License-555?style=flat-square)](LICENSE)

<img src="https://cdn.modrinth.com/data/cached_images/82379814b704589b09448fb9cecb33354e686f40.png" width="820" alt="Before and after: without Solid Self the player is see-through and has no outlines, with Solid Self it is solid and outlined">

[Download](https://modrinth.com/mod/solid-self) · [Wiki](https://github.com/Cloakyi/solid-self/wiki) · [Changelog](CHANGELOG.md) · [Report a bug](https://github.com/Cloakyi/solid-self/issues/new/choose)

</div>

<br>

## <img src="https://cdn.modrinth.com/data/cached_images/ab222e2e712612b189883a9529567dcafdc602da.png" width="24" alt="Pixel ladybug icon"> The problem

On Minecraft 26.x, players rendered with [Iris](https://modrinth.com/mod/iris) shaders turn partly see-through from some camera angles, especially against a bright sky. Shader effects that work on everything else, like world outlines, skip players completely.

It happens with different shader packs and isn't caused by your skin or resource packs. Upstream report: [Iris #3105](https://github.com/IrisShaders/Iris/issues/3105).

## <img src="https://cdn.modrinth.com/data/cached_images/501bc86a5da826baf1660f0e99878f8adc064e8b.png" width="24" alt="Pixel check mark icon"> What Solid Self does

| | |
|---|---|
| Solid players | Players are no longer see-through |
| Player heads | Placed, held and worn player heads are solid too |
| Piglins and NPCs | Piglins, piglin brutes, zombified piglins, mannequins and NPCs that use the player model are solid too |
| Banner patterns | Patterns on banners and shields are solid too, soft gradients stay as they are |
| Outlines | Shader effects like world outlines include players again |
| Everyone | Works for you and other players, in singleplayer and on servers |
| Skin details | Semi-transparent skin pixels stay semi-transparent, without letting anything shine through the solid parts |
| Settings | Switch players, player heads, piglins, banner patterns and semi-transparent pixels one by one, all in one sorted screen |
| Toggle | Turn it on and off with a key of your choice or in the settings |
| Lightweight | Client-side only, a few small mixins |

Invisibility, spectator mode, the first-person hand and entities that are meant to be see-through, like allays, vexes and slimes, stay vanilla.

> [!NOTE]
> Player heads still show semi-transparent skin pixels either fully visible or fully invisible. Players themselves keep them.

## <img src="https://cdn.modrinth.com/data/cached_images/9d0bf07626db022a6789547fbc2b9f52b9dfb055.png" width="24" alt="Pixel chest icon"> Installation

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft 26.1 to 26.3 (26.4 follows soon)
2. Download the Solid Self file for your Minecraft version. The version is in the file name, for example `solidself-1.4.1+26.3.jar`
3. Put [Fabric API](https://modrinth.com/mod/fabric-api) and Solid Self into your `mods` folder
4. Start the game

> [!TIP]
> Open the settings from [Mod Menu](https://modrinth.com/mod/modmenu) (*Mods › Solid Self › Settings*) or with the key **Open Solid Self settings**. There you can switch players and NPCs, player heads, piglins, banner patterns and semi-transparent skin pixels on or off one by one. Both keys are also in *Options › Controls › Key Binds › Solid Self*.

## <img src="https://cdn.modrinth.com/data/cached_images/fa84eeb7ab6355f19b77751e779c50a4ed7087b9.png" width="24" alt="Pixel pickaxe icon"> How it works

Vanilla draws players with the translucent entity render type. Iris draws translucent geometry after the shader's deferred passes, so effects in those passes never see the player.

Solid Self swaps that render type for cutout, the one most mobs use. Players are then drawn together with every other solid entity. Player heads and the piglin family get the same treatment, since vanilla draws them translucent as well. The check looks at the model, so NPC mods that use the player model are covered too.

Banner and shield patterns have their own render type, which Iris draws with its program for translucent blocks. Solid Self draws every pattern whose pixels are either fully there or fully gone with cutout instead, so it is drawn together with the banner cloth. Patterns with soft pixels, like the gradients, keep the vanilla type, since cutout would give them hard edges. Minecraft already marks each sprite when it builds the atlas, so this costs nothing and covers resource packs too.

Cutout can only draw a pixel fully or not at all. To keep semi-transparent skin pixels, Solid Self checks each skin once when it is downloaded. If it has semi-transparent pixels, it is split into two masks:

- the **solid mask** with every fully opaque pixel, drawn with cutout together with the other solid entities, so shaders see it
- the **glass mask** with only the semi-transparent pixels, drawn afterwards as translucent

The solid pass fills the depth buffer first, so glass pixels behind the body are hidden and nothing shines through solid pixels. Skins without semi-transparent pixels, which is most of them, keep the single cutout pass.

| File | Purpose |
|---|---|
| [`LivingEntityRendererMixin.java`](src/main/java/dev/cloakiy/solidself/mixin/LivingEntityRendererMixin.java) | Fix for players, piglins and NPCs |
| `GlassPassMixin.java` in [`versions/compat`](versions/compat) | Second pass for semi-transparent skin pixels |
| [`PlayerSkinRenderInfoMixin.java`](src/main/java/dev/cloakiy/solidself/mixin/PlayerSkinRenderInfoMixin.java) | Fix for player heads |
| [`BannerPatternMixin.java`](src/main/java/dev/cloakiy/solidself/mixin/BannerPatternMixin.java) | Fix for banner and shield patterns |
| [`SkinTextureDownloaderMixin.java`](src/main/java/dev/cloakiy/solidself/mixin/SkinTextureDownloaderMixin.java) | Reads each downloaded skin once |
| [`SolidTypes.java`](src/main/java/dev/cloakiy/solidself/SolidTypes.java) | Remembers the solid render type for each skin, so it isn't worked out every frame |
| [`skins-dynamic/`](versions/compat/skins-dynamic) | 26.1 to 26.3: reads skins that other mods register or change themselves |
| [`SkinMasks.java`](src/main/java/dev/cloakiy/solidself/SkinMasks.java) | Splits skins into solid and glass masks |
| [`SolidSelf.java`](src/main/java/dev/cloakiy/solidself/SolidSelf.java) | Toggle key and saved settings |
| [`SolidSelfScreen.java`](src/main/java/dev/cloakiy/solidself/SolidSelfScreen.java) | Settings screen (opened from Mod Menu) |

The [wiki](https://github.com/Cloakyi/solid-self/wiki/How-it-works) explains it in more detail.

## <img src="https://cdn.modrinth.com/data/cached_images/d982cde41463b81d29fdff97c71eb20de11fe38a.png" width="24" alt="Pixel lever icon"> Building

Requires JDK 25.

```bash
./gradlew build                  # Minecraft 26.3
./gradlew build -Pmc_target=26.1 # or 26.2, 26.4
```

The jar is written to `build/libs/`. Each target is set up in `versions/<target>/gradle.properties`. Code that differs between Minecraft versions lives in `versions/compat/`.

## <img src="https://cdn.modrinth.com/data/cached_images/28ef5fb89fc49aac86e4a6e941c05dae38d99c4f.png" width="24" alt="Pixel puzzle piece icon"> Contributing

Bug reports, compatibility reports and pull requests are welcome. Please read the [contributing guide](CONTRIBUTING.md) first.

[Bug report](https://github.com/Cloakyi/solid-self/issues/new?template=bug_report.yml) · [Compatibility report](https://github.com/Cloakyi/solid-self/issues/new?template=compatibility_report.yml) · [Feature request](https://github.com/Cloakyi/solid-self/issues/new?template=feature_request.yml)

<br>

---

<div align="center">

<sub>

[cloaki.de](https://cloaki.de) · [Modrinth](https://modrinth.com/user/Cloaki) · [Discord](https://discord.gg/suwEMTC9b7) · [support@cloaki.de](mailto:support@cloaki.de)

[License](LICENSE) · [Notice](NOTICE.md) · [Forks & reuse](FORKING.md) · [Impressum](https://cloaki.de/impressum/) · [Datenschutz](https://cloaki.de/datenschutz/) · [Haftungsausschluss](https://cloaki.de/haftung/)

© 2026 Cloaki. Solid Self is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.

</sub>

</div>
