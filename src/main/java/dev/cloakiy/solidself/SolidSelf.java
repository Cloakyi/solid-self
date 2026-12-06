// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import com.mojang.blaze3d.platform.InputConstants;
import dev.cloakiy.solidself.compat.Screens;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SolidSelf implements ClientModInitializer {
    public static final String MOD_ID = "solidself";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID + ".properties");

    /** One on/off setting, stored in config/solidself.properties under its key. */
    public enum Setting {
        /** Master switch, also flipped by the toggle key. Off means vanilla rendering everywhere. */
        ENABLED("enabled"),
        /** Players, mannequins and NPC mods that use the player model. */
        PLAYERS("players"),
        /** Placed, held, framed and worn player heads. */
        PLAYER_HEADS("playerHeads"),
        /** Piglins, piglin brutes and zombified piglins. */
        PIGLINS("piglins"),
        /** Keep semi-transparent skin pixels, see {@link SkinMasks}. */
        SEMI_TRANSPARENT_PIXELS("keepSemiTransparentPixels");

        final String key;
        // Read by the render thread, written by the main thread.
        volatile boolean value = true;

        Setting(String key) {
            this.key = key;
        }

        public boolean get() {
            return value;
        }

        public void set(boolean value) {
            this.value = value;
            save();
        }
    }

    private static KeyMapping toggleKey;
    private static KeyMapping settingsKey;

    public static boolean isEnabled() {
        return Setting.ENABLED.value;
    }

    public static void setEnabled(boolean value) {
        Setting.ENABLED.set(value);
    }

    /** Whether a part is drawn solid: the master switch and the part's own switch are both on. */
    public static boolean isActive(Setting part) {
        return Setting.ENABLED.value && part.value;
    }

    public static boolean keepGlassPixels() {
        return Setting.SEMI_TRANSPARENT_PIXELS.value;
    }

    public static void setKeepGlassPixels(boolean value) {
        Setting.SEMI_TRANSPARENT_PIXELS.set(value);
    }

    public static KeyMapping toggleKey() {
        return toggleKey;
    }

    public static KeyMapping settingsKey() {
        return settingsKey;
    }

    /** Rebinds a key and stores it in options.txt, the same place the Controls screen uses. */
    public static void rebind(KeyMapping mapping, InputConstants.Key key) {
        Minecraft client = Minecraft.getInstance();
        mapping.setKey(key);
        KeyMapping.resetMapping();
        client.options.save();
    }

    @Override
    public void onInitializeClient() {
        load();

        // Both keys show up under Options > Controls > Key Binds > Solid Self. Unbound by default.
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, MOD_ID));
        toggleKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.solidself.toggle", InputConstants.UNKNOWN.getValue(), category));
        settingsKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.solidself.settings", InputConstants.UNKNOWN.getValue(), category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                setEnabled(!isEnabled());
                if (client.player != null) {
                    client.player.sendOverlayMessage(isEnabled()
                            ? Component.translatable("message.solidself.enabled").withStyle(ChatFormatting.GREEN)
                            : Component.translatable("message.solidself.disabled").withStyle(ChatFormatting.RED));
                }
            }
            while (settingsKey.consumeClick()) {
                if (Screens.current(client) == null) Screens.open(client, new SolidSelfScreen(null));
            }
        });
    }

    private static void load() {
        if (!Files.exists(CONFIG)) return;
        Properties props = new Properties();
        try (Reader reader = Files.newBufferedReader(CONFIG)) {
            props.load(reader);
            for (Setting setting : Setting.values()) {
                setting.value = Boolean.parseBoolean(props.getProperty(setting.key, "true"));
            }
        } catch (IOException e) {
            LOGGER.warn("Could not read {}", CONFIG, e);
        }
    }

    private static void save() {
        Properties props = new Properties();
        for (Setting setting : Setting.values()) {
            props.setProperty(setting.key, Boolean.toString(setting.value));
        }
        try (Writer writer = Files.newBufferedWriter(CONFIG)) {
            props.store(writer, "Solid Self");
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", CONFIG, e);
        }
    }
}
