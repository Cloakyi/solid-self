// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cloakiy.solidself.compat.MaskTextures;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Splits skins with semi-transparent pixels into two masks, so each part can take the
 * render path that suits it:
 *
 * <ul>
 *   <li>the <b>solid mask</b> keeps only fully opaque pixels and is drawn with the cutout
 *       type, together with all other solid entities, so shader effects see it;</li>
 *   <li>the <b>glass mask</b> keeps only semi-transparent pixels and is drawn afterwards
 *       with the translucent type. The depth of the solid pass hides glass pixels that are
 *       behind the body, so nothing shines through solid pixels.</li>
 * </ul>
 *
 * Masks are built once per downloaded skin (a 64x64 scan) and only for skins that actually
 * have semi-transparent pixels. All other skins keep the plain single-pass cutout path.
 */
public final class SkinMasks {
    private static final Map<Identifier, Masks> MASKS = new ConcurrentHashMap<>();
    /** Solid pass render type to glass pass render type, read by the renderer once per entity and frame. */
    private static final Map<RenderType, RenderType> GLASS_BY_SOLID = new ConcurrentHashMap<>();

    public record Masks(Identifier solid, Identifier glass, RenderType solidType, RenderType glassType) {
        void release(TextureManager textures) {
            GLASS_BY_SOLID.remove(solidType);
            MaskTextures.release(textures, solid);
            MaskTextures.release(textures, glass);
        }
    }

    private SkinMasks() {
    }

    public static @Nullable Masks get(Identifier skin) {
        return MASKS.get(skin);
    }

    /** The glass pass for a solid mask render type, or null for every other render type. */
    public static @Nullable RenderType glassTypeFor(RenderType solidType) {
        return GLASS_BY_SOLID.isEmpty() ? null : GLASS_BY_SOLID.get(solidType);
    }

    /** Called with the final skin image before vanilla registers it. Runs off the main thread. */
    public static void onSkinLoaded(Identifier skin, NativeImage image) {
        NativeImage solid = null;
        NativeImage glass = null;
        int width = image.getWidth();
        int height = image.getHeight();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getPixel(x, y);
                int alpha = pixel >>> 24;
                if (alpha == 0 || alpha == 255) continue;

                if (solid == null) {
                    solid = copyOpaque(image);
                    glass = new NativeImage(width, height, true);
                }
                glass.setPixel(x, y, pixel);
            }
        }

        // Nothing to build and nothing old to replace: skip the main thread task. This is the common case.
        if (solid == null && !MASKS.containsKey(skin)) return;

        NativeImage solidImage = solid;
        NativeImage glassImage = glass;
        Minecraft.getInstance().execute(() -> register(skin, solidImage, glassImage));
    }

    private static NativeImage copyOpaque(NativeImage image) {
        NativeImage copy = new NativeImage(image.getWidth(), image.getHeight(), true);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixel(x, y);
                if (pixel >>> 24 == 255) copy.setPixel(x, y, pixel);
            }
        }
        return copy;
    }

    private static void register(Identifier skin, @Nullable NativeImage solid, @Nullable NativeImage glass) {
        TextureManager textures = Minecraft.getInstance().getTextureManager();
        Masks old = MASKS.remove(skin);
        if (old != null) old.release(textures);
        if (solid == null || glass == null) return;

        String base = skin.getNamespace() + "/" + skin.getPath();
        Identifier solidId = Identifier.fromNamespaceAndPath(SolidSelf.MOD_ID, base + "/solid");
        Identifier glassId = Identifier.fromNamespaceAndPath(SolidSelf.MOD_ID, base + "/glass");
        MaskTextures.register(textures, solidId, solid);
        MaskTextures.register(textures, glassId, glass);
        RenderType solidType = RenderTypes.entityCutout(solidId);
        RenderType glassType = RenderTypes.entityTranslucent(glassId, false);
        MASKS.put(skin, new Masks(solidId, glassId, solidType, glassType));
        GLASS_BY_SOLID.put(solidType, glassType);
    }
}
