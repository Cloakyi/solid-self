// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.test;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cloakiy.solidself.SkinMasks;
import dev.cloakiy.solidself.SolidSelf;
import dev.cloakiy.solidself.SolidSelfScreen;
import dev.cloakiy.solidself.compat.MaskTextures;
import com.mojang.blaze3d.platform.InputConstants;
import java.io.InputStream;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;
import net.minecraft.resources.Identifier;

/**
 * Renders a player whose hat layer is semi-transparent blue and takes screenshots in each mode:
 * masks on (glass over a solid head), masks off (opaque hat) and the mod off (vanilla).
 */
public class SolidSelfClientGameTest implements FabricClientGameTest {
    public static volatile Identifier skin;

    private static final Identifier TEST_SKIN = Identifier.fromNamespaceAndPath("solidself-test", "skins/glass_hat");
    private static final int GLASS = 0x80_3060FF; // ARGB, alpha 128

    @Override
    public void runTest(ClientGameTestContext context) {
        context.runOnClient(client -> {
            NativeImage image;
            try (InputStream in = client.getResourceManager()
                    .open(Identifier.withDefaultNamespace("textures/entity/player/wide/steve.png"))) {
                image = NativeImage.read(in);
            } catch (java.io.IOException e) {
                throw new java.io.UncheckedIOException(e);
            }
            // Hat layer: x 32-63, y 0-15. Make all of it semi-transparent blue.
            for (int y = 0; y < 16; y++) for (int x = 32; x < 64; x++) image.setPixel(x, y, GLASS);

            // Same steps as a downloaded skin: masks first, then the skin itself.
            SkinMasks.onSkinLoaded(TEST_SKIN, image);
            MaskTextures.register(client.getTextureManager(), TEST_SKIN, image);
        });
        context.waitTick();
        context.runOnClient(client -> {
            SkinMasks.Masks masks = SkinMasks.get(TEST_SKIN);
            if (masks == null) throw new AssertionError("No masks were built for a skin with semi-transparent pixels");
        });
        skin = TEST_SKIN;

        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getServer().runCommand("time set noon");
            world.getServer().runCommand("weather clear");
            world.getServer().runCommand("tp @a 0 ~ 0 180 10");
            // A piglin next to the player, which Solid Self also draws as solid.
            world.getServer().runCommand("execute at @p run summon piglin ^1.5 ^ ^3 {NoAI:1b,IsImmuneToZombification:1b,Rotation:[0f,0f]}");
            waitForChunksRender(world);
            context.runOnClient(client -> {
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            });
            context.waitTicks(20);

            SolidSelf.setEnabled(true);
            SolidSelf.setKeepGlassPixels(true);
            context.waitTicks(5);
            context.takeScreenshot("solidself-masks-on");

            SolidSelf.setKeepGlassPixels(false);
            context.waitTicks(5);
            context.takeScreenshot("solidself-masks-off");

            SolidSelf.setKeepGlassPixels(true);
            SolidSelf.Setting.PIGLINS.set(false);
            context.waitTicks(5);
            context.takeScreenshot("solidself-piglins-off");
            SolidSelf.Setting.PIGLINS.set(true);

            SolidSelf.setEnabled(false);
            context.waitTicks(5);
            context.takeScreenshot("solidself-vanilla");

            SolidSelf.setEnabled(true);
            SolidSelf.setKeepGlassPixels(true);
        }
        skin = null;

        testSettingsScreen(context);
    }

    /** getConnection() since Fabric API for 26.2, getClientLevel() before. The test source is shared by all targets. */
    private static void waitForChunksRender(TestSingleplayerContext world) {
        for (String getter : new String[] {"getConnection", "getClientLevel"}) {
            try {
                java.lang.reflect.Method get = TestSingleplayerContext.class.getMethod(getter);
                get.getReturnType().getMethod("waitForChunksRender").invoke(get.invoke(world));
                return;
            } catch (NoSuchMethodException e) {
                // try the next one
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
        throw new AssertionError("No way to wait for chunks to render");
    }

    /** Opens the settings screen, binds the toggle key to K there and checks that the binding took. */
    private static void testSettingsScreen(ClientGameTestContext context) {
        context.setScreen(() -> new SolidSelfScreen(null));
        context.waitTick();
        context.takeScreenshot("solidself-settings");

        context.clickScreenButton("Toggle: Not bound");
        context.getInput().pressKey(InputConstants.KEY_K);
        context.waitTick();
        context.takeScreenshot("solidself-settings-bound");

        // The settings key opens the screen from the game as well.
        context.runOnClient(client -> {
            if (!SolidSelf.settingsKey().saveString().equals("key.keyboard.unknown")) {
                throw new AssertionError("The settings key should be unbound by default");
            }
        });

        context.runOnClient(client -> {
            String bound = SolidSelf.toggleKey().saveString();
            if (!bound.equals("key.keyboard.k")) {
                throw new AssertionError("Toggle key should be K, but is " + bound);
            }
        });
        context.setScreen(() -> null);
    }
}
