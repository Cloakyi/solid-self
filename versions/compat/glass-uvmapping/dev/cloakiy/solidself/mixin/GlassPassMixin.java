// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cloakiy.solidself.SkinMasks;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.UvMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Adds the second, translucent pass for the semi-transparent pixels of a split skin, see
 * {@link SkinMasks}. Minecraft 26.3 and later.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class GlassPassMixin {
    @WrapOperation(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private void solidself$submitGlassPass(SubmitNodeCollector collector, Model<?> model, Object state, PoseStack poseStack,
                                           RenderType renderType, int light, int overlay, int color, UvMapping uvMapping, int outlineColor,
                                           Operation<Void> original) {
        original.call(collector, model, state, poseStack, renderType, light, overlay, color, uvMapping, outlineColor);

        // A plain map lookup on the render type, so other entities cost next to nothing here.
        RenderType glass = SkinMasks.glassTypeFor(renderType);
        if (glass != null) {
            original.call(collector, model, state, poseStack, glass, light, overlay, color, uvMapping, 0);
        }
    }
}
