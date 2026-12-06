// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import dev.cloakiy.solidself.mixin.KeyBindsScreenAccessor;
import dev.cloakiy.solidself.mixin.KeyEntryAccessor;
import java.util.List;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;

/**
 * Vanilla's key binds screen, opened already scrolled to the Solid Self category, so the
 * keys don't have to be searched for at the bottom of the list.
 */
public class SolidSelfKeyBindsScreen extends KeyBindsScreen {
    public SolidSelfKeyBindsScreen(Screen parent, Options options) {
        super(parent, options);
    }

    @Override
    protected void init() {
        super.init();
        scrollToSolidSelf();
    }

    private void scrollToSolidSelf() {
        KeyBindsList list = ((KeyBindsScreenAccessor) this).solidself$list();
        if (list == null) return;
        List<KeyBindsList.Entry> entries = list.children();
        for (int i = 0; i < entries.size(); i++) {
            if (entries.get(i) instanceof KeyEntryAccessor entry
                    && entry.solidself$key() == SolidSelf.toggleKey()) {
                // Show the category heading right above the first key.
                int row = Math.max(0, i - 1);
                list.setScrollAmount(list.scrollAmount() + list.getRowTop(row) - list.getY() - 4);
                return;
            }
        }
    }
}
