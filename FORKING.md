# Forks and code reuse

You are welcome to fork Solid Self, learn from it and reuse its code, including commercially. This page explains the [Solid Self License](LICENSE) in plain words. If this page and the license ever disagree, the license wins.

## Required by the license

These conditions apply to every version after 1.2.1 as soon as you copy, fork, modify or redistribute any substantial part of it, as source or as a built jar.

### 1. Keep the notices

- Ship the unchanged [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md) with your project, and inside your jar if you publish one.
- Do not remove or change the notices inside the files: the header of source and build files, the `pom` block in `build.gradle` and the `authors`, `contact` and `license` fields in `fabric.mod.json`. Add yourself next to Cloaki, never instead of Cloaki:

  ```java
  // SPDX-License-Identifier: LicenseRef-Solid-Self
  // Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.
  // Modifications Copyright (c) <year> <your name>
  ```

  `gradle.properties` uses `#` instead of `//`.

### 2. Link the repository visibly

Wherever you offer your version, show a clearly visible link to **<https://github.com/Cloakyi/solid-self>**: in the README, on the project page, on the mod page and on the download page. For example:

> Based on [Solid Self](https://github.com/Cloakyi/solid-self) by [Cloaki](https://cloaki.de).

### 3. Email before commercial use

Before you use Solid Self or your version of it commercially for the first time, write to **[info@cloaki.de](mailto:info@cloaki.de)** and include:

- **How and where** you use it commercially.
- **Every platform** where you uploaded or published it. List all of them, including the ones where you do not earn anything.
- **An email address** at which you can be reached.

Commercial means anything that earns money or another commercial advantage, directly or indirectly: selling it or access to it, paid downloads, subscriptions, early access, paywalls, ads, creator reward or monetisation programmes (for example on CurseForge or Modrinth), paid modpacks, or use within a business. If you earn nothing, you do not need to write.

You do not need to wait for an answer. The email is enough.

If you do not meet these conditions, the license does not allow you to use, copy or distribute the code.

## Versions up to 1.2.1

Versions up to 1.2.1 were released under the MIT License, and that stays true for them. Cloaki asks you to follow the three rules above for old versions too if you take them from today on. If you copy an old version that has no header or names "Cloakiy" or "Cloakyi", please add the current header. It is the same copyright holder.

## Please also

These are not license conditions, just fair play:

- Give your fork its own name, icon and mod id instead of "Solid Self" and `solidself`. "Fork of Solid Self" is fine.
- Do not present your version as the official one or as made or supported by Cloaki, and give your own support contact.
- Say what you changed.
- For unchanged reuploads, link to the official downloads on [Modrinth](https://modrinth.com/mod/solid-self) and the [GitHub releases](https://github.com/Cloakyi/solid-self/releases) instead.

## Copying only a few lines

Small, generic snippets are not protected on their own. If you copy a meaningful part of the code, for example a whole mixin or the toggle and config logic, the conditions above apply.

## Ideas, not code

Recreating the idea (swapping the translucent render type for cutout) without copying the code needs no permission. A mention is appreciated.

## Questions

Unsure whether your plan is fine? Ask first: [info@cloaki.de](mailto:info@cloaki.de).
