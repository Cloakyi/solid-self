// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.cloakiy.solidself.SolidSelf;
import java.util.function.Function;
import net.minecraft.client.renderer.blockentity.BannerRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.resources.model.sprite.SpriteGetter;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Banner and shield patterns use their own render type, and Iris draws it with the program for
 * translucent blocks, after the passes that work out outlines and lighting. The pattern then
 * looks lighter than the cloth under it and can glow through against a bright sky.
 *
 * A pattern whose pixels are all either fully there or fully gone is drawn with the cutout type
 * instead, which Iris draws together with the banner itself. Patterns with soft pixels, like the
 * gradients, need blending and stay as they are. Minecraft works out which is which for every
 * sprite when it builds the atlas, so resource packs are covered too.
 */
@Mixin(BannerRenderer.class)
public abstract class BannerPatternMixin {
    @WrapOperation(method = "submitPatternLayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/resources/model/sprite/SpriteId;renderType(Ljava/util/function/Function;)Lnet/minecraft/client/renderer/rendertype/RenderType;"))
    private static RenderType solidself$useCutout(SpriteId pattern, Function<Identifier, RenderType> factory,
                                                  Operation<RenderType> original,
                                                  @Local(argsOnly = true) SpriteGetter sprites) {
        if (SolidSelf.isActive(SolidSelf.Setting.BANNERS) && !sprites.get(pattern).transparency().hasTranslucent()) {
            return original.call(pattern, (Function<Identifier, RenderType>) RenderTypes::entityCutout);
        }
        return original.call(pattern, factory);
    }
}
