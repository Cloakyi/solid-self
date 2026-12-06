// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.compat;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;

/** Registers the skin mask textures. Minecraft 26.4 version. */
public final class MaskTextures {
    // Only touched on the main thread.
    private static final Map<Identifier, TextureResources> RESOURCES = new HashMap<>();

    private MaskTextures() {
    }

    /** Registers the image under the id. Takes ownership of the image. Main thread only. */
    public static void register(TextureManager textures, Identifier id, NativeImage image) {
        try (image) {
            TextureResources resources = TextureResources.from2dImage(id::toString, image);
            textures.registerProvider(id, new ExternalTextureProvider(resources));
            TextureResources old = RESOURCES.put(id, resources);
            if (old != null) old.close();
        }
    }

    /** Frees a texture registered with {@link #register}. Main thread only. */
    public static void release(TextureManager textures, Identifier id) {
        textures.release(id);
        TextureResources resources = RESOURCES.remove(id);
        if (resources != null) resources.close();
    }

}
