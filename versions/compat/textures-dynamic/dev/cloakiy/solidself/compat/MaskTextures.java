// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.compat;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

/** Registers the skin mask textures. Minecraft 26.1 to 26.3 version. */
public final class MaskTextures {
    private MaskTextures() {
    }

    /** Registers the image under the id. Takes ownership of the image. Main thread only. */
    public static void register(TextureManager textures, Identifier id, NativeImage image) {
        textures.register(id, new DynamicTexture(id::toString, image));
    }

    /** Frees a texture registered with {@link #register}. Main thread only. */
    public static void release(TextureManager textures, Identifier id) {
        textures.release(id);
    }

}
