// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cloakiy.solidself.SkinMasks;
import dev.cloakiy.solidself.SolidTypes;
import dev.cloakiy.solidself.SolidSelf;
import dev.cloakiy.solidself.SolidSelf.Setting;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.monster.piglin.AbstractPiglinModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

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
 * {@link GlassPassMixin}. Which solid type replaces which translucent one is remembered, see
 * {@link SolidTypes}.
 */
@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {
    // ModifyReturnValue instead of a cancellable Inject: no callback object per entity and frame.
    @ModifyReturnValue(method = "getRenderType", at = @At("RETURN"))
    private RenderType solidself$useCutout(RenderType vanilla, LivingEntityRenderState state, boolean bodyVisible,
                                           boolean translucent, boolean glowing) {
        if (vanilla == null || !bodyVisible || translucent || !SolidSelf.isEnabled()) return vanilla;

        Model<?> model = ((LivingEntityRenderer<?, ?, ?>) (Object) this).getModel();
        boolean player = model instanceof PlayerModel;
        if (player ? !SolidSelf.isActive(Setting.PLAYERS)
                : !(model instanceof AbstractPiglinModel) || !SolidSelf.isActive(Setting.PIGLINS)) return vanilla;

        RenderType solid = SolidTypes.cached(vanilla, player);
        return solid != null ? solid : SolidTypes.compute(vanilla, solidself$texture(state), player);
    }

    @SuppressWarnings("unchecked")
    private Identifier solidself$texture(LivingEntityRenderState state) {
        return ((LivingEntityRenderer<?, LivingEntityRenderState, ?>) (Object) this).getTextureLocation(state);
    }
}
