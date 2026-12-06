// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cloakiy.solidself.compat.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

/** Settings screen, opened from Mod Menu. The toggle key can be changed here as well as in Controls. */
public class SolidSelfScreen extends Screen {
    private static final int WIDTH = 240;

    private final @Nullable Screen parent;
    private final HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private @Nullable Button keyButton;
    private boolean listening;

    public SolidSelfScreen(@Nullable Screen parent) {
        super(Component.translatable("solidself.settings.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        layout.addTitleHeader(title, font);

        LinearLayout list = layout.addToContents(LinearLayout.vertical().spacing(6));
        list.addChild(CycleButton.onOffBuilder(SolidSelf.isEnabled())
                .withTooltip(value -> Tooltip.create(
                        Component.translatable("solidself.settings.enabled.tooltip")))
                .create(0, 0, WIDTH, 20, Component.translatable("solidself.settings.enabled"),
                        (button, value) -> SolidSelf.setEnabled(value)));
        list.addChild(CycleButton.onOffBuilder(SolidSelf.keepGlassPixels())
                .withTooltip(value -> Tooltip.create(
                        Component.translatable("solidself.settings.glass.tooltip")))
                .create(0, 0, WIDTH, 20, Component.translatable("solidself.settings.glass"),
                        (button, value) -> SolidSelf.setKeepGlassPixels(value)));

        keyButton = list.addChild(Button.builder(Component.empty(), button -> {
                    listening = true;
                    updateKeyButton();
                })
                .width(WIDTH)
                .tooltip(Tooltip.create(Component.translatable("solidself.settings.key.tooltip")))
                .build());
        updateKeyButton();

        layout.addToFooter(Button.builder(CommonComponents.GUI_DONE, button -> onClose()).width(200).build());
        layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
    }

    @Override
    protected void repositionElements() {
        layout.arrangeElements();
    }

    private void updateKeyButton() {
        if (keyButton == null) return;
        Component key = SolidSelf.toggleKey().getTranslatedKeyMessage();
        if (listening) {
            key = Component.literal("> ").append(key.copy().withStyle(ChatFormatting.WHITE, ChatFormatting.UNDERLINE))
                    .append(" <").withStyle(ChatFormatting.YELLOW);
        } else if (SolidSelf.toggleKey().isUnbound()) {
            key = Component.translatable("solidself.settings.key.unbound").withStyle(ChatFormatting.GRAY);
        }
        keyButton.setMessage(Component.translatable("solidself.settings.key", key));
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (!listening) return super.keyPressed(event);

        // Escape removes the binding, like in vanilla's key binds screen.
        InputConstants.Key key = event.isEscape() ? InputConstants.UNKNOWN : InputConstants.getKey(event);
        if (!event.isEscape() && key.equals(InputConstants.UNKNOWN)) return true;
        bind(key);
        return true;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!listening) return super.mouseClicked(event, doubleClick);
        bind(InputConstants.Type.MOUSE.getOrCreate(event.button()));
        return true;
    }

    private void bind(InputConstants.Key key) {
        SolidSelf.setToggleKey(key);
        listening = false;
        updateKeyButton();
    }

    @Override
    public void onClose() {
        Screens.open(minecraft, parent);
    }
}
