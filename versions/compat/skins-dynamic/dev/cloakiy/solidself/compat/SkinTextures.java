// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.compat;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cloakiy.solidself.SkinMasks;
import dev.cloakiy.solidself.SolidSelf;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Skins that don't come through vanilla's skin download, for example from mods that change skins
 * while playing. Every skin-sized texture that is registered is read like a downloaded skin, and
 * read again when its pixels are uploaded anew. {@link SkinMasks} skips images it has already
 * seen, so vanilla's own skins are not read twice. Minecraft 26.1 to 26.3, where skins are
 * DynamicTextures.
 */
public final class SkinTextures {
    private static final Logger LOGGER = LoggerFactory.getLogger(SolidSelf.MOD_ID);
    /** Skin-sized textures and their names. Weak keys, so released textures drop out on their own. */
    private static final Map<DynamicTexture, Identifier> KNOWN = Collections.synchronizedMap(new WeakHashMap<>());

    private SkinTextures() {}

    public static void registered(Identifier id, DynamicTexture texture) {
        if (!maySkin(id)) return;
        NativeImage pixels = texture.getPixels();
        if (!skinShaped(pixels)) return;
        KNOWN.put(texture, id);
        read(id, pixels);
    }

    public static void uploaded(DynamicTexture texture) {
        if (KNOWN.isEmpty()) return;
        Identifier id = KNOWN.get(texture);
        if (id == null) return;
        NativeImage pixels = texture.getPixels();
        if (skinShaped(pixels)) read(id, pixels);
    }

    /**
     * Not our own masks, and of Minecraft's own textures only skins: server and world icons are
     * 64x64 as well but never worn by a player.
     */
    private static boolean maySkin(Identifier id) {
        String namespace = id.getNamespace();
        if (namespace.equals(SolidSelf.MOD_ID)) return false;
        return !namespace.equals(Identifier.DEFAULT_NAMESPACE) || id.getPath().startsWith("skins/");
    }

    /** Never break the other mod's texture: a skin we can't read just keeps its old masks. */
    private static void read(Identifier id, NativeImage pixels) {
        try {
            SkinMasks.onSkinLoaded(id, pixels);
        } catch (RuntimeException e) {
            LOGGER.warn("Could not read skin texture {}", id, e);
        }
    }

    /** A readable colour image of 64x64, or 64x32 for old skins. */
    private static boolean skinShaped(@Nullable NativeImage image) {
        return image != null && !image.isClosed() && image.format() == NativeImage.Format.RGBA
                && image.getWidth() == 64 && (image.getHeight() == 64 || image.getHeight() == 32);
    }
}
