// SPDX-License-Identifier: LicenseRef-Solid-Self
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import dev.cloakiy.solidself.SkinMasks;
import dev.cloakiy.solidself.SolidSelf;
import dev.cloakiy.solidself.SolidSelf.Setting;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.monster.piglin.AbstractPiglinModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Vanilla renders players, mannequins and the piglin family with the translucent entity
 * render type. With Iris that draws them after the deferred passes, so shader effects that
 * read the depth buffer there (e.g. world outlines, reflections) skip them and they can look
 * see-through. Swap it for a cutout type so they are drawn with the other solid entities.
 *
 * <p>The check is on the model, not the renderer, so NPC mods that draw their characters with
 * the player model are covered too. Entities that are meant to be see-through (allays, vexes,
 * slimes, breezes, invisible mobs) keep vanilla rendering.
 *
 * <p>Skins with semi-transparent pixels are drawn in two passes, see {@link SkinMasks} and
 * {@link GlassPassMixin}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    @Inject(method = "getRenderType", at = @At("RETURN"), cancellable = true)
    private void solidself$useCutout(LivingEntityRenderState state, boolean bodyVisible, boolean translucent,
                                     boolean glowing, CallbackInfoReturnable<RenderType> cir) {
        if (!SolidSelf.isEnabled() || !bodyVisible || translucent) return;

        Model<?> model = ((LivingEntityRenderer<?, ?, ?>) (Object) this).getModel();
        boolean player = model instanceof PlayerModel;
        if (player ? !SolidSelf.isActive(Setting.PLAYERS)
                : !(model instanceof AbstractPiglinModel) || !SolidSelf.isActive(Setting.PIGLINS)) return;

        Identifier texture = solidself$texture(state);
        if (cir.getReturnValue() != RenderTypes.entityTranslucent(texture)) return;

        // entityCutout draws both sides of each face, like entityTranslucent does.
        SkinMasks.Masks masks = player && SolidSelf.keepGlassPixels() ? SkinMasks.get(texture) : null;
        cir.setReturnValue(masks != null ? masks.solidType() : RenderTypes.entityCutout(texture));
    }

    @SuppressWarnings("unchecked")
    private Identifier solidself$texture(LivingEntityRenderState state) {
        return ((LivingEntityRenderer<?, LivingEntityRenderState, ?>) (Object) this).getTextureLocation(state);
    }
}
