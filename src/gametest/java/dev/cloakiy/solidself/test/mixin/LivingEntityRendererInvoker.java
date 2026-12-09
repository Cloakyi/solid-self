// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.test.mixin;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Lets the benchmark call the method Solid Self hooks into, the same way vanilla does every frame. */
@Mixin(LivingEntityRenderer.class)
public interface LivingEntityRendererInvoker {
    @Invoker("getRenderType")
    RenderType solidselftest$getRenderType(LivingEntityRenderState state, boolean bodyVisible, boolean translucent, boolean glowing);
}
