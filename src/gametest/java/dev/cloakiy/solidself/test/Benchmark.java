// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself.test;

import dev.cloakiy.solidself.SolidSelf;
import dev.cloakiy.solidself.test.mixin.LivingEntityRendererInvoker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.piglin.Piglin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Measures what Solid Self adds to the render type lookup that vanilla does for every player and
 * piglin in every frame. Prints nanoseconds per call with the mod on and off; the difference is
 * Solid Self's own cost. Best of several rounds, after a warm-up, so the JIT has settled.
 */
final class Benchmark {
    private static final Logger LOGGER = LoggerFactory.getLogger("solidself-bench");
    private static final int CALLS = 2_000_000;
    private static int sink;

    private Benchmark() {}

    @SuppressWarnings({"unchecked", "rawtypes"})
    static void run(Minecraft client) {
        Entity player = client.player;
        Entity piglin = null;
        for (Entity e : client.level.entitiesForRendering()) if (e instanceof Piglin) piglin = e;
        if (piglin == null) throw new AssertionError("No piglin for the benchmark");

        for (Entity entity : new Entity[] {player, piglin}) {
            EntityRenderer renderer = client.getEntityRenderDispatcher().getRenderer(entity);
            LivingEntityRenderState state = (LivingEntityRenderState) renderer.createRenderState(entity, 0f);
            LivingEntityRendererInvoker invoker = (LivingEntityRendererInvoker) renderer;
            String name = entity == player ? "player" : "piglin";
            check(invoker, state, entity == player);

            SolidSelf.setEnabled(false);
            double off = best(invoker, state);
            SolidSelf.setEnabled(true);
            SolidSelf.setKeepGlassPixels(true);
            double on = best(invoker, state);
            SolidSelf.setKeepGlassPixels(false);
            double onNoGlass = best(invoker, state);
            SolidSelf.setKeepGlassPixels(true);
            LOGGER.info("SOLIDSELF-BENCH {}: off {} ns, on {} ns (cost {} ns), on without glass pixels {} ns (cost {} ns)",
                    name, fmt(off), fmt(on), fmt(on - off), fmt(onNoGlass), fmt(onNoGlass - off));
        }
        LOGGER.info("SOLIDSELF-BENCH sink {}", sink);
    }

    /** The cached path must give exactly the types the uncached one did, also after settings change. */
    private static void check(LivingEntityRendererInvoker invoker, LivingEntityRenderState state, boolean player) {
        net.minecraft.resources.Identifier texture = player ? SolidSelfClientGameTest.skin
                : net.minecraft.resources.Identifier.withDefaultNamespace("textures/entity/piglin/piglin.png");
        net.minecraft.client.renderer.rendertype.RenderType translucent = net.minecraft.client.renderer.rendertype.RenderTypes.entityTranslucent(texture);
        net.minecraft.client.renderer.rendertype.RenderType cutout = net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(texture);
        for (int round = 0; round < 2; round++) { // first round fills the cache, second reads it
            SolidSelf.setEnabled(false);
            expect(invoker.solidselftest$getRenderType(state, true, false, false), translucent, "mod off");
            SolidSelf.setEnabled(true);
            SolidSelf.setKeepGlassPixels(true);
            expect(invoker.solidselftest$getRenderType(state, true, false, false),
                    player ? dev.cloakiy.solidself.SkinMasks.get(texture).solidType() : cutout, "mod on");
            expect(invoker.solidselftest$getRenderType(state, true, false, false),
                    player ? dev.cloakiy.solidself.SkinMasks.get(texture).solidType() : cutout, "mod on, cached");
            SolidSelf.setKeepGlassPixels(false);
            expect(invoker.solidselftest$getRenderType(state, true, false, false), cutout, "without glass pixels");
            SolidSelf.setKeepGlassPixels(true);
        }
    }

    /** The render type the local player gets right now. */
    @SuppressWarnings({"unchecked", "rawtypes"})
    static void expectPlayer(Minecraft client, Object expected, String what) {
        EntityRenderer renderer = client.getEntityRenderDispatcher().getRenderer(client.player);
        LivingEntityRenderState state = (LivingEntityRenderState) renderer.createRenderState(client.player, 0f);
        expect(((LivingEntityRendererInvoker) renderer).solidselftest$getRenderType(state, true, false, false), expected, what);
    }

    private static void expect(Object actual, Object expected, String what) {
        if (actual != expected) throw new AssertionError("Wrong render type (" + what + "): " + actual + " instead of " + expected);
    }

    private static double best(LivingEntityRendererInvoker invoker, LivingEntityRenderState state) {
        for (int i = 0; i < 3; i++) round(invoker, state);
        double best = Double.MAX_VALUE;
        for (int i = 0; i < 7; i++) best = Math.min(best, round(invoker, state));
        return best;
    }

    private static double round(LivingEntityRendererInvoker invoker, LivingEntityRenderState state) {
        int acc = 0;
        long start = System.nanoTime();
        for (int i = 0; i < CALLS; i++) acc += System.identityHashCode(invoker.solidselftest$getRenderType(state, true, false, false));
        long time = System.nanoTime() - start;
        sink += acc;
        return (double) time / CALLS;
    }

    private static String fmt(double ns) {
        return String.format(java.util.Locale.ROOT, "%.1f", ns);
    }
}
