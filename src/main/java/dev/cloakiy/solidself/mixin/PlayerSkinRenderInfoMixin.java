// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.cloakiy.solidself.SolidSelf;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Player heads (placed, held, in item frames and worn) get their render type from this
 * cache entry, and vanilla uses the translucent type there as well. Swap it for the
 * cutout type that every other mob head already uses. The cached value is left as is,
 * so the toggle key takes effect immediately. Each cache entry remembers its replacement, so
 * after the first frame a head costs one comparison.
 */
@Mixin(targets = "net.minecraft.client.renderer.PlayerSkinRenderCache$RenderInfo")
public abstract class PlayerSkinRenderInfoMixin {
    @Shadow @Final private PlayerSkin playerSkin;
    /** Vanilla's type for this skin and its replacement, worked out on first use. Render thread only. */
    @Unique private @Nullable RenderType solidself$vanilla;
    @Unique private @Nullable RenderType solidself$cutout;

    @ModifyReturnValue(method = "renderType", at = @At("RETURN"))
    private RenderType solidself$useCutout(RenderType vanilla) {
        if (!SolidSelf.isActive(SolidSelf.Setting.PLAYER_HEADS)) return vanilla;
        if (vanilla == solidself$vanilla) return solidself$cutout;

        Identifier texture = this.playerSkin.body().texturePath();
        if (vanilla != RenderTypes.entityTranslucent(texture)) return vanilla;
        RenderType cutout = RenderTypes.entityCutoutZOffset(texture);
        solidself$cutout = cutout;
        solidself$vanilla = vanilla;
        return cutout;
    }
}
