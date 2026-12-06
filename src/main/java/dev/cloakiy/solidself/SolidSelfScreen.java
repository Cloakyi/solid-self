// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cloakiy.solidself.SolidSelf.Setting;
import dev.cloakiy.solidself.compat.Screens;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/**
 * Settings screen, opened from Mod Menu or with the settings key. Sorted into three parts:
 * the master switch, what is drawn solid, and the keys. Laid out in two columns like
 * vanilla's options screens. Both keys can also be changed under Options > Controls.
 */
public class SolidSelfScreen extends Screen {
    private static final int COLUMN = 150;
    private static final int FULL = COLUMN * 2 + 10;

    private final @Nullable Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    /** Buttons that only matter while the master switch is on. */
    private final List<AbstractWidget> parts = new ArrayList<>();
    private @Nullable Button toggleKeyButton;
    private @Nullable Button settingsKeyButton;
    private @Nullable KeyMapping listening;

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
        parts.add(rows.addChild(toggle(Setting.SEMI_TRANSPARENT_PIXELS, COLUMN)));

        rows.addChild(heading("solidself.settings.section.controls"), 2, grid.newCellSettings().paddingTop(6));
        toggleKeyButton = rows.addChild(keyButton(SolidSelf.toggleKey(), "solidself.settings.key.toggle"));
        settingsKeyButton = rows.addChild(keyButton(SolidSelf.settingsKey(), "solidself.settings.key.settings"));
        rows.addChild(Button.builder(Component.translatable("solidself.settings.allKeys"),
                        button -> Screens.open(minecraft, new KeyBindsScreen(this, minecraft.options)))
                .width(FULL)
                .tooltip(Tooltip.create(Component.translatable("solidself.settings.allKeys.tooltip")))
                .build(), 2);

        layout.addToContents(grid);
        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        updateParts();
        updateKeyButtons();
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

    private Button keyButton(KeyMapping mapping, String labelKey) {
        return Button.builder(Component.empty(), button -> {
                    listening = mapping;
                    updateKeyButtons();
                })
                .width(COLUMN)
                .tooltip(Tooltip.create(Component.translatable("solidself.settings.key.tooltip")))
                .build();
    }

    /** Greys out the part switches while Solid Self as a whole is off. */
    private void updateParts() {
        for (AbstractWidget widget : parts) widget.active = SolidSelf.isEnabled();
    }

    private void updateKeyButtons() {
        updateKeyButton(toggleKeyButton, SolidSelf.toggleKey(), "solidself.settings.key.toggle");
        updateKeyButton(settingsKeyButton, SolidSelf.settingsKey(), "solidself.settings.key.settings");
    }

    private void updateKeyButton(@Nullable Button button, KeyMapping mapping, String labelKey) {
        if (button == null) return;
        Component key = mapping.getTranslatedKeyMessage();
        if (listening == mapping) {
            key = Component.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                    .append(" <").withStyle(ChatFormatting.YELLOW);
        } else if (mapping.isUnbound()) {
            key = Component.translatable("solidself.settings.key.unbound").withStyle(ChatFormatting.GRAY);
        }
        button.setMessage(Component.translatable(labelKey, key));
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    @Override
    public void onClose() {
        Screens.open(minecraft, parent);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (listening == null) return super.keyPressed(event);

        // Escape removes the binding, like in vanilla's key binds screen.
        InputConstants.Key key = event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event);
        if (!event.isEscape() && key.equals(InputConstants.UNKNOWN)) return true;
        bind(key);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (listening == null) return super.mouseClicked(event, doubleClick);
        bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
        return true;
    }

    private void bind(InputConstants.Key key) {
        if (listening != null) SolidSelf.rebind(listening, key);
        listening = null;
        updateKeyButtons();
    }
}
