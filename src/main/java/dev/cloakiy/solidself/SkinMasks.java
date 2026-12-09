// SPDX-License-Identifier: LicenseRef-Cloaki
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
    /** Checksum of the pixels last read per skin, so the same image is never read twice. */
    private static final Map<Identifier, Long> CHECKSUMS = new ConcurrentHashMap<>();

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

    /**
     * Called with the final skin image: from vanilla's skin download (off the main thread), and on
     * 26.1 to 26.3 also when a mod registers or changes a skin texture itself (main thread).
     * An image with the same pixels as last time is skipped.
     */
    public static void onSkinLoaded(Identifier skin, NativeImage image) {
        long checksum = checksum(image);
        Long previous = CHECKSUMS.get(skin);
        if (previous != null && previous == checksum) return;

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

        // Remembered only after a full read, so an image that failed to read is tried again next time.
        if (CHECKSUMS.size() >= 4096) CHECKSUMS.clear();
        CHECKSUMS.put(skin, checksum);

        // Nothing to build and nothing old to replace: skip the main thread task. This is the common case.
        if (solid == null && !MASKS.containsKey(skin)) return;

        NativeImage solidImage = solid;
        NativeImage glassImage = glass;
        Minecraft.getInstance().execute(() -> register(skin, solidImage, glassImage));
    }

    /** A 64-bit fingerprint of size and pixels. */
    private static long checksum(NativeImage image) {
        long hash = 0x9E3779B97F4A7C15L ^ ((long) image.getWidth() << 32 | image.getHeight());
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                hash = (hash ^ image.getPixel(x, y)) * 0x100000001B3L;
                hash ^= hash >>> 29;
            }
        }
        return hash;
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
        // The skin now has masks, other masks or none: work its render type out again.
        SolidTypes.clear();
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
