# Changelog

All notable changes to Solid Self are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [1.4.1] - 2026-12-09

### Fixed
- Skins that change while playing, through mods that load skins their own way instead of through Minecraft's skin download, are now read again, so semi-transparent pixels are kept or dropped correctly. Minecraft 26.1 to 26.3

### Changed
- Faster: Solid Self's own work per player and piglin in each frame is down by about 90 % (measured in game: 25 to 41 nanoseconds before, now about 2 to 5). The solid render type is now worked out once per skin and remembered instead of every frame, and the hooks no longer create an object on every call. Player heads remember their render type too. What you see is unchanged
- License: Solid Self now uses the Cloaki License 1.0, one license for all of Cloaki's projects (also on [cloaki.de/lizenz](https://cloaki.de/lizenz/)). Released versions keep their license: up to 1.2.1 MIT, 1.3.0 to 1.4.0 Solid Self License 1.0 (kept in `LICENSES/`). [FORKING.md](FORKING.md) explains the new rules.

## [1.4.0] - 2026-12-06

### Added
- Banner and shield patterns are solid with shaders. Iris drew them like glass, after the passes that handle outlines and lighting, so they looked lighter than the cloth and could glow against a bright sky. Patterns with soft pixels, like the gradients, need blending and stay as they are. Patterns from resource packs are covered too
- New switch "Banner patterns" in the settings

### Not changed
- Sign text. TrueType fonts from resource packs were invisible on signs with shaders, which is a bug in Iris itself and is fixed in Iris 1.12.3 for Minecraft 26.3

## [1.3.0] - 2026-12-06

### Added
- Backport to Minecraft 26.1, 26.1.1 and 26.1.2, the versions where the Iris problem started ([#1](https://github.com/Cloakyi/solid-self/issues/1))
- Support for Minecraft 26.4, released as soon as 26.4 is out
- Piglins, piglin brutes and zombified piglins are solid as well. Vanilla draws them translucent like players, so they turned see-through with shaders
- NPC mods that draw their characters with the player model are covered too
- Semi-transparent skin pixels are kept: skins that have them are split into a solid mask, drawn with the other solid entities, and a glass mask, drawn afterwards. Solid pixels stay solid and nothing shines through them
- Settings screen, sorted into the master switch, what is drawn solid and the controls. Players and NPCs, player heads, piglins and semi-transparent skin pixels each have their own switch
- Open the settings from Mod Menu or with a new key, *Open Solid Self settings*. Both keys are also in Minecraft's own *Controls › Key Binds* under *Solid Self*, and the settings link straight to it
- Automated client test that renders a player with a semi-transparent skin and a piglin

### Changed
- There is now one file per Minecraft version: 26.1, 26.2, 26.3 and 26.4. Pick the one that matches your game
- New license: the Solid Self License 1.0 replaces the MIT License for this and all later versions, the backports included. It keeps the MIT permissions and adds three conditions: keep the notices, link the original repository visibly, and send an email to info@cloaki.de before commercial use. Versions up to 1.2.1 stay under the MIT License.
- Unified copyright notices (Cloaki, cloaki.de), added `NOTICE.md` and `FORKING.md`, and added license headers to the source files

### Performance
- Skins without semi-transparent pixels no longer schedule any work on the main thread
- The glass pass is found with one map lookup on the render type, so entities other than players cost nothing extra

### Fixed
- The settings could be read by the render thread before a change from the settings screen became visible to it

## [1.2.1] - 2026-11-15

### Added
- Support for Minecraft 26.3 (the same file works on 26.2 and 26.3)

### Fixed
- The game no longer crashes on startup with Minecraft 26.3, where the keybind input types were renamed

## [1.2.0] - 2026-10-14

### Fixed
- Player heads are now solid as well: placed heads, heads in item frames, held heads and heads worn by players, mobs or armor stands no longer turn see-through with shaders and get world outlines like other mob heads
- The toggle key also switches player heads

## [1.1.0] - 2026-10-04

First public release.

### Added
- Players are rendered with the cutout render type instead of translucent, so Iris shader effects like world outlines include them and they are no longer see-through
- Works for your own player and for other players, in singleplayer and on servers
- Toggle keybind under *Options → Controls → Key Binds → Solid Self* (unbound by default)
- The on/off state is saved in `config/solidself.properties`
- English and German translations

### Notes
- Requires Fabric API
- Semi-transparent skin pixels are shown either fully visible or fully invisible

[1.4.0]: https://github.com/Cloakyi/solid-self/releases/tag/v1.4.0
[1.3.0]: https://github.com/Cloakyi/solid-self/releases/tag/v1.3.0
[1.2.1]: https://github.com/Cloakyi/solid-self/releases/tag/v1.2.1
[1.2.0]: https://github.com/Cloakyi/solid-self/releases/tag/v1.2.0
[1.1.0]: https://github.com/Cloakyi/solid-self/releases/tag/v1.1.0
