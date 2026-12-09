// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import dev.cloakiy.solidself.compat.SkinTextures;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads skins that other mods register themselves, see {@link SkinTextures}. */
@Mixin(TextureManager.class)
public abstract class SkinTextureRegisterMixin {
    @Inject(method = "register(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/renderer/texture/AbstractTexture;)V",
            at = @At("HEAD"))
    private void solidself$readSkin(Identifier id, AbstractTexture texture, CallbackInfo ci) {
        if (texture instanceof DynamicTexture dynamic) SkinTextures.registered(id, dynamic);
    }
}
