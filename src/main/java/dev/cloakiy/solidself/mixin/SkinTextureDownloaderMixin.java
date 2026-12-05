// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import dev.cloakiy.solidself.SkinMasks;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.core.ClientAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Reads every downloaded skin once, after legacy fixes and before vanilla uploads it, to build its masks. */
@Mixin(SkinTextureDownloader.class)
public abstract class SkinTextureDownloaderMixin {
    @Inject(method = "registerTextureInManager", at = @At("HEAD"))
    private void solidself$buildMasks(ClientAsset.Texture texture, NativeImage contents,
                                      CallbackInfoReturnable<CompletableFuture<ClientAsset.Texture>> cir) {
        SkinMasks.onSkinLoaded(texture.texturePath(), contents);
    }
}
