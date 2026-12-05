# Forks and code reuse

Solid Self is open source and you are welcome to fork it, learn from it and reuse its code. These rules say how. They apply to **every version** of the code, including old releases and commits, as soon as you copy it.

## What you must do

These follow from the [MIT License](LICENSE) and apply whenever you copy, fork, modify or redistribute any part of Solid Self, whole or in part, as source or as a built jar:

1. **Keep the license and the notice.** Ship the unchanged [LICENSE](LICENSE) and [NOTICE.md](NOTICE.md) with your project, and inside your jar if you publish one.
2. **Keep the copyright lines.** Do not remove or edit the `SPDX-License-Identifier` and `Copyright (c) 2026 Cloaki` header from files you copy. This includes the build files (`build.gradle`, `settings.gradle`, `gradle.properties`), the `pom` block in `build.gradle` and the `authors`, `contact` and `license` fields in `fabric.mod.json`. They are part of the [notice](NOTICE.md#what-belongs-to-this-notice). Add your own line below it for your changes:

   ```java
   // SPDX-License-Identifier: MIT
   // Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.
   // Modifications Copyright (c) <year> <your name>
   ```

   Build files use `#` instead of `//` in `gradle.properties`. In your own `pom` and `fabric.mod.json`, add yourself next to Cloaki. Do not replace Cloaki.

3. **Old versions too.** If you copy an older version that has no header or only says "Cloakiy" or "Cloakyi", add the current header and notice yourself. It is the same copyright holder.
4. **Credit the original.** Put a visible line in your README and on your mod page, for example: *"Based on [Solid Self](https://github.com/Cloakyi/solid-self) by [Cloaki](https://cloaki.de), MIT License."*
5. **Say that it is modified.** Your version must not look like the original. State clearly what you changed.

## What you must not do

The MIT License covers the code, not the identity of the project. Please do not:

- use the name **"Solid Self"**, the icon or the mod id `solidself` for your fork. Pick your own name, icon and id. A hint like "fork of Solid Self" is fine.
- present your version as the official one, or as made, endorsed or supported by Cloaki.
- use the Solid Self pages, screenshots, banners or downloads on Modrinth, GitHub or [cloaki.de](https://cloaki.de) as your own.
- point support requests for your version to Cloaki. Give your own contact.
- claim the original code as your own work. The original parts stay under the MIT License with their notice. Your own additions can be under any license compatible with MIT.

Reuploads of unchanged jars are not forks. Please link to the official downloads instead, on [Modrinth](https://modrinth.com/mod/solid-self) and the [GitHub releases](https://github.com/Cloakyi/solid-self/releases).

## Copying only a few lines

Small, generic snippets are not protected on their own. If you copy a meaningful part of the code, for example a whole mixin or the toggle and config logic, treat it as a fork and follow the rules above.

## Ideas, not code

Recreating the idea (swapping the translucent render type for cutout) without copying the code needs no permission. A mention is appreciated, though not required.

## Questions

Unsure whether your plan is fine? Ask first: [support@cloaki.de](mailto:support@cloaki.de) or [cloaki.de](https://cloaki.de).
