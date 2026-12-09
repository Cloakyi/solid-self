// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import dev.cloakiy.solidself.compat.SkinTextures;
import net.minecraft.client.renderer.texture.DynamicTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads a skin again when a mod changes its pixels in place, see {@link SkinTextures}. */
@Mixin(DynamicTexture.class)
public abstract class SkinTextureUploadMixin {
    @Inject(method = "upload", at = @At("TAIL"))
    private void solidself$readSkinAgain(CallbackInfo ci) {
        SkinTextures.uploaded((DynamicTexture) (Object) this);
    }
}
