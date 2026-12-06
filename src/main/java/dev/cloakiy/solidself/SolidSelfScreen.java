// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import dev.cloakiy.solidself.SolidSelf.Setting;
import dev.cloakiy.solidself.compat.Screens;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Settings screen, opened from Mod Menu or with the settings key. Sorted into the master
 * switch and what is drawn solid, laid out in two columns like vanilla's options screens.
 * The keys live in vanilla's key binds screen; the button at the bottom opens it scrolled
 * to Solid Self's category.
 */
public class SolidSelfScreen extends Screen {
    private static final int COLUMN = 150;
    private static final int FULL = COLUMN * 2 + 10;

    private final @Nullable Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    /** Buttons that only matter while the master switch is on. */
    private final List<AbstractWidget> parts = new ArrayList<>();

    public SolidSelfScreen(@Nullable Screen parent) {
        super(Component.translatable("solidself.settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        parts.clear();
        layout.addTitleHeader(title, font);

        GridLayout grid = new GridLayout().columnSpacing(10).rowSpacing(4);
        GridLayout.RowHelper rows = grid.createRowHelper(2);

        rows.addChild(toggle(Setting.ENABLED, FULL), 2);

        rows.addChild(heading("solidself.settings.section.solid"), 2, grid.newCellSettings().paddingTop(6));
        parts.add(rows.addChild(toggle(Setting.PLAYERS, COLUMN)));
        parts.add(rows.addChild(toggle(Setting.PLAYER_HEADS, COLUMN)));
        parts.add(rows.addChild(toggle(Setting.PIGLINS, COLUMN)));
        parts.add(rows.addChild(toggle(Setting.BANNERS, COLUMN)));
        parts.add(rows.addChild(toggle(Setting.SEMI_TRANSPARENT_PIXELS, COLUMN)));

        rows.addChild(heading("solidself.settings.section.controls"), 2, grid.newCellSettings().paddingTop(6));
        rows.addChild(Button.builder(Component.translatable("solidself.settings.keys"),
                        button -> Screens.open(minecraft, new SolidSelfKeyBindsScreen(this, minecraft.options)))
                .width(FULL)
                .tooltip(Tooltip.create(Component.translatable("solidself.settings.keys.tooltip")))
                .build(), 2);

        layout.addToContents(grid);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        updateParts();
        repositionElements();
    }

    private CycleButton<Boolean> toggle(Setting setting, int width) {
        String key = "solidself.settings." + setting.key;
        return CycleButton.onOffBuilder(setting.get())
                .withTooltip(value -> Tooltip.create(Component.translatable(key + ".tooltip")))
                .create(0, 0, width, 20, Component.translatable(key), (button, value) -> {
                    setting.set(value);
                    if (setting == Setting.ENABLED) updateParts();
                });
    }

    private StringWidget heading(String key) {
        return new StringWidget(FULL, 9, Component.translatable(key).withStyle(ChatFormatting.GRAY), font);
    }

    /** Greys out the part switches while Solid Self as a whole is off. */
    private void updateParts() {
        for (AbstractWidget widget : parts) widget.active = SolidSelf.isEnabled();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        Screens.open(minecraft, parent);
    }
}
