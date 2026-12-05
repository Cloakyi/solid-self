# Changelog

All notable changes to Solid Self are documented here.
The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the project uses [Semantic Versioning](https://semver.org/).

## [1.3.0] - Unreleased

### Added
- Support for Minecraft 26.4. This version needs 26.4, Solid Self 1.2.1 stays available for 26.2 and 26.3
- Semi-transparent skin pixels are kept: skins that have them are split into a solid mask, drawn with the other solid entities, and a glass mask, drawn afterwards. Solid pixels stay solid and nothing shines through them
- Settings screen in Mod Menu: turn Solid Self and semi-transparent skin pixels on or off, and bind the toggle key
- Automated client test that renders a player with a semi-transparent skin

### Changed
- New license: the Solid Self License 1.0 replaces the MIT License for this and all later versions. It keeps the MIT permissions and adds three conditions: keep the notices, link the original repository visibly, and send an email to info@cloaki.de before commercial use. Versions up to 1.2.1 stay under the MIT License.
- Unified copyright notices (Cloaki, cloaki.de), added `NOTICE.md` and `FORKING.md`, and added license headers to the source files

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

[1.2.1]: https://github.com/Cloakyi/solid-self/releases/tag/v1.2.1
[1.2.0]: https://github.com/Cloakyi/solid-self/releases/tag/v1.2.0
[1.1.0]: https://github.com/Cloakyi/solid-self/releases/tag/v1.1.0
