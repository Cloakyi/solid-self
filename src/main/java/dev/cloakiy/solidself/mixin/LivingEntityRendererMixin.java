// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.cloakiy.solidself.SkinMasks;
import dev.cloakiy.solidself.SolidSelf;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla renders players with the translucent entity render type. With Iris that
 * draws them after the deferred passes, so shader effects that read the depth
 * buffer there (e.g. world outlines) skip the player and it can look see-through.
 * Swap it for the cutout type so the player is drawn with the other opaque entities.
 *
 * <p>Skins with semi-transparent pixels are drawn in two passes, see {@link SkinMasks}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getRenderType", at = @At("RETURN"), cancellable = true)
    private void solidself$useCutout(LivingEntityRenderState state, boolean bodyVisible, boolean translucent,
                                     boolean glowing, CallbackInfoReturnable<RenderType> cir) {
        if (!SolidSelf.isEnabled() || !((Object) this instanceof AvatarRenderer<?>) || !bodyVisible || translucent) return;

        Identifier texture = solidself$texture(state);
        if (cir.getReturnValue() != RenderTypes.entityTranslucent(texture)) return;

        SkinMasks.Masks masks = SolidSelf.keepGlassPixels() ? SkinMasks.get(texture) : null;
        cir.setReturnValue(RenderTypes.entityCutout(masks != null ? masks.solid() : texture));
    }

    /** Adds the second, translucent pass for the semi-transparent pixels of a split skin. */
    @WrapOperation(method = "submit", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;IIILnet/minecraft/client/renderer/texture/UvMapping;I)V"))
    private void solidself$submitGlassPass(SubmitNodeCollector collector, Model<?> model, Object state, PoseStack poseStack,
                                           RenderType renderType, int light, int overlay, int color, UvMapping uvMapping,
                                           int outlineColor, Operation<Void> original) {
        original.call(collector, model, state, poseStack, renderType, light, overlay, color, uvMapping, outlineColor);

        if (!((Object) this instanceof AvatarRenderer<?>)) return;
        SkinMasks.Masks masks = SkinMasks.get(solidself$texture((LivingEntityRenderState) state));
        if (masks == null || renderType != RenderTypes.entityCutout(masks.solid())) return;

        original.call(collector, model, state, poseStack, RenderTypes.entityTranslucent(masks.glass(), false),
                light, overlay, color, uvMapping, 0);
    }

    @SuppressWarnings("unchecked")
    private Identifier solidself$texture(LivingEntityRenderState state) {
        return ((LivingEntityRenderer<?, LivingEntityRenderState, ?>) (Object) this).getTextureLocation(state);
    }
}
