// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.test;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cloakiy.solidself.SkinMasks;
import dev.cloakiy.solidself.SolidSelf;
import dev.cloakiy.solidself.SolidSelfKeyBindsScreen;
import dev.cloakiy.solidself.SolidSelfScreen;
import dev.cloakiy.solidself.mixin.KeyBindsScreenAccessor;
import dev.cloakiy.solidself.compat.MaskTextures;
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
    private static final Identifier SECOND_SKIN = Identifier.fromNamespaceAndPath("solidself-test", "skins/glass_hat_2");
    /** The test skin as it was loaded, for the live skin change test. */
    private static NativeImage glassSkin;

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
            glassSkin = new NativeImage(image.getWidth(), image.getHeight(), true);
            glassSkin.copyFrom(image);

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

            context.runOnClient(Benchmark::run);
            testLiveSkinChange(context);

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

            testBannersAndSigns(context, world);
        }
        skin = null;

        testSettingsScreen(context);
    }

    /**
     * A skin that changes while playing, like skin mods do: first new pixels under the same name
     * (glass gone, then back), then a different skin name. The remembered render types must follow.
     */
    private static void testLiveSkinChange(ClientGameTestContext context) {
        context.runOnClient(client -> SkinMasks.onSkinLoaded(TEST_SKIN, withoutGlass(glassSkin)));
        context.waitTick();
        context.runOnClient(client -> {
            if (SkinMasks.get(TEST_SKIN) != null) throw new AssertionError("Masks should be gone after the glass pixels were removed");
            Benchmark.expectPlayer(client, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(TEST_SKIN), "same skin without glass");
        });

        context.runOnClient(client -> SkinMasks.onSkinLoaded(TEST_SKIN, copy(glassSkin)));
        context.waitTick();
        context.runOnClient(client -> Benchmark.expectPlayer(client, SkinMasks.get(TEST_SKIN).solidType(), "same skin with glass again"));

        context.runOnClient(client -> {
            SkinMasks.onSkinLoaded(SECOND_SKIN, copy(glassSkin));
            MaskTextures.register(client.getTextureManager(), SECOND_SKIN, copy(glassSkin));
        });
        context.waitTick();
        skin = SECOND_SKIN;
        context.runOnClient(client -> Benchmark.expectPlayer(client, SkinMasks.get(SECOND_SKIN).solidType(), "switched to another skin"));
        skin = TEST_SKIN;
        context.runOnClient(client -> Benchmark.expectPlayer(client, SkinMasks.get(TEST_SKIN).solidType(), "switched back"));

        testSkinModPaths(context);
    }

    /**
     * Like a skin mod that bypasses vanilla's skin download: it registers its own texture under the
     * skin's name, or changes the pixels of the registered texture and uploads them. Only on 26.1
     * to 26.3, where skins are DynamicTextures; 26.4 has no such class.
     */
    private static void testSkinModPaths(ClientGameTestContext context) {
        Class<?> dynamic;
        try {
            dynamic = Class.forName("net.minecraft.client.renderer.texture.DynamicTexture");
        } catch (ClassNotFoundException e) {
            return;
        }
        // 1. A new texture under the same name, without glass pixels.
        context.runOnClient(client -> {
            Object texture = newDynamicTexture(dynamic, withoutGlass(glassSkin));
            invoke(client.getTextureManager(), "register", TEST_SKIN, texture);
        });
        context.waitTick();
        context.runOnClient(client -> Benchmark.expectPlayer(client,
                net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(TEST_SKIN), "skin mod registered a skin without glass"));

        // 2. The same texture object gets glass pixels in place and is uploaded again.
        context.runOnClient(client -> {
            Object texture = invoke(client.getTextureManager(), "getTexture", TEST_SKIN);
            NativeImage pixels = (NativeImage) invoke(texture, "getPixels");
            pixels.copyFrom(glassSkin);
            invoke(texture, "upload");
        });
        context.waitTick();
        context.runOnClient(client -> {
            if (SkinMasks.get(TEST_SKIN) == null) throw new AssertionError("Masks should be built after the skin mod uploaded glass pixels");
            Benchmark.expectPlayer(client, SkinMasks.get(TEST_SKIN).solidType(), "skin mod uploaded glass pixels in place");
        });

        // 3. A skin-sized texture that is not a colour image must not trip Solid Self up.
        context.runOnClient(client -> {
            NativeImage gray = new NativeImage(NativeImage.Format.LUMINANCE, 64, 64, true);
            Object texture;
            try {
                texture = newDynamicTexture(dynamic, gray);
            } catch (RuntimeException e) {
                gray.close();
                return; // 26.2 and later refuse such textures themselves, so no mod can register one
            }
            invoke(client.getTextureManager(), "register", Identifier.fromNamespaceAndPath("solidself-test", "gray"), texture);
            invoke(texture, "upload");
        });
        context.waitTick();
    }

    private static Object newDynamicTexture(Class<?> dynamic, NativeImage image) {
        try {
            return dynamic.getConstructor(java.util.function.Supplier.class, NativeImage.class)
                    .newInstance((java.util.function.Supplier<String>) () -> "solidself-test skin mod", image);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /** Calls the public method with that name and number of arguments. */
    private static Object invoke(Object target, String name, Object... args) {
        for (java.lang.reflect.Method m : target.getClass().getMethods()) {
            if (!m.getName().equals(name) || m.getParameterCount() != args.length) continue;
            if (args.length > 0 && !m.getParameterTypes()[0].isInstance(args[0])) continue;
            try {
                return m.invoke(target, args);
            } catch (ReflectiveOperationException e) {
                throw new RuntimeException(e);
            }
        }
        throw new AssertionError("No method " + name + " on " + target.getClass());
    }

    private static NativeImage copy(NativeImage image) {
        NativeImage copy = new NativeImage(image.getWidth(), image.getHeight(), true);
        copy.copyFrom(image);
        return copy;
    }

    private static NativeImage withoutGlass(NativeImage image) {
        NativeImage copy = copy(image);
        for (int y = 0; y < 16; y++) for (int x = 32; x < 64; x++) copy.setPixel(x, y, GLASS | 0xFF_000000);
        return copy;
    }

    /** A banner with patterns and a sign with text right in front of the camera, with Solid Self on and off. */
    private static void testBannersAndSigns(ClientGameTestContext context, TestSingleplayerContext world) {
        // The TrueType font pack is only there in the shader test, see build.gradle.
        context.runOnClient(client -> {
            var packs = client.getResourcePackRepository();
            packs.reload();
            if (packs.getAvailableIds().contains("file/ttf-test")) {
                var selected = new java.util.ArrayList<>(packs.getSelectedIds());
                selected.add("file/ttf-test");
                packs.setSelected(selected);
                client.reloadResourcePacks();
            }
        });
        context.waitTicks(60);

        world.getServer().runCommand("tp @e[type=piglin] 0 -200 0");
        world.getServer().runCommand("tp @a 0 ~ 0 180 20");
        world.getServer().runCommand("execute at @p run setblock ~-1 ~ ~-3 minecraft:white_banner[rotation=0]"
                + "{patterns:[{pattern:\"minecraft:gradient\",color:\"blue\"},{pattern:\"minecraft:gradient_up\",color:\"red\"},"
                + "{pattern:\"minecraft:creeper\",color:\"black\"}]}");
        world.getServer().runCommand("execute at @p run setblock ~ ~ ~-3 minecraft:white_wool");
        world.getServer().runCommand("execute at @p run setblock ~1 ~ ~-3 minecraft:oak_sign[rotation=0]"
                + "{front_text:{messages:[\"Bitmap\",{text:\"TrueType\",font:\"solidself-test:ttf\"},"
                + "{text:\"TTF Text\",font:\"solidself-test:ttf\"},\"Bitmap\"]}}");
        context.runOnClient(client -> client.options.setCameraType(CameraType.FIRST_PERSON));
        context.waitTicks(20);

        SolidSelf.setEnabled(true);
        context.waitTicks(5);
        context.takeScreenshot("solidself-banner-sign-on");

        SolidSelf.setEnabled(false);
        context.waitTicks(5);
        context.takeScreenshot("solidself-banner-sign-vanilla");
        SolidSelf.setEnabled(true);

        if (context.computeOnClient(client -> setShaders(false))) {
            context.waitTicks(20);
            context.takeScreenshot("solidself-banner-sign-noshader");
            context.runOnClient(client -> setShaders(true));
            context.waitTicks(20);
        }
    }

    /** Turns Iris shaders on or off through its API, if Iris is there. */
    private static boolean setShaders(boolean on) {
        try {
            Object api = Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("getInstance").invoke(null);
            Object config = api.getClass().getMethod("getConfig").invoke(api);
            config.getClass().getMethod("setShadersEnabledAndApply", boolean.class).invoke(config, on);
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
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

    /** Opens the settings screen, then the key binds from there, which must be scrolled to Solid Self. */
    private static void testSettingsScreen(ClientGameTestContext context) {
        context.setScreen(() -> new SolidSelfScreen(null));
        context.waitTick();
        context.takeScreenshot("solidself-settings");

        context.runOnClient(client -> {
            if (!SolidSelf.settingsKey().saveString().equals("key.keyboard.unknown")) {
                throw new AssertionError("The settings key should be unbound by default");
            }
        });

        context.clickScreenButton("Solid Self Key Binds...");
        context.waitTicks(2);
        context.takeScreenshot("solidself-keybinds");
        context.runOnClient(client -> {
            if (!(dev.cloakiy.solidself.compat.Screens.current(client) instanceof SolidSelfKeyBindsScreen screen)) {
                throw new AssertionError("The key binds screen did not open");
            }
            if (((KeyBindsScreenAccessor) screen).solidself$list().scrollAmount() <= 0) {
                throw new AssertionError("The key binds screen should be scrolled to Solid Self");
            }
        });
        context.setScreen(() -> null);
    }
}
