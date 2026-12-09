// SPDX-License-Identifier: LicenseRef-Cloaki
// Copyright (c) 2026 Cloaki (https://cloaki.de). See LICENSE and NOTICE.md.

package dev.cloakiy.solidself;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

/**
 * Remembers which solid render type replaces which translucent one, so the work is done once per
 * skin or texture instead of once per entity and frame.
 *
 * <p>Vanilla makes exactly one translucent render type per texture and hands out the same object
 * every time, so that object identifies the texture. Render types don't override equals or
 * hashCode, so a lookup here is a plain identity hash, much cheaper than hashing the texture name
 * twice the way it was done before.
 */
public final class SolidTypes {
    /** Above this many entries the maps start over, so skins that are long gone don't pile up. */
    private static final int MAX = 1024;
    private static final Map<RenderType, RenderType> PLAYERS = new ConcurrentHashMap<>();
    private static final Map<RenderType, RenderType> OTHERS = new ConcurrentHashMap<>();

    private SolidTypes() {}

    /** The solid type remembered for a translucent one, or null if it isn't known yet. */
    public static @Nullable RenderType cached(RenderType translucent, boolean player) {
        return (player ? PLAYERS : OTHERS).get(translucent);
    }

    /**
     * Works out the solid type for the texture and remembers it. Returns the vanilla type and
     * remembers nothing if it is not vanilla's translucent type for this texture, for example
     * because another mod changed it.
     */
    public static RenderType compute(RenderType vanilla, Identifier texture, boolean player) {
        if (vanilla != RenderTypes.entityTranslucent(texture)) return vanilla;
        // entityCutout draws both sides of each face, like entityTranslucent does.
        SkinMasks.Masks masks = player && SolidSelf.keepGlassPixels() ? SkinMasks.get(texture) : null;
        RenderType solid = masks != null ? masks.solidType() : RenderTypes.entityCutout(texture);
        Map<RenderType, RenderType> map = player ? PLAYERS : OTHERS;
        if (map.size() >= MAX) map.clear();
        map.put(vanilla, solid);
        return solid;
    }

    /** Forgets everything, after a setting changed or a skin's masks were built or dropped. */
    public static void clear() {
        PLAYERS.clear();
        OTHERS.clear();
    }
}
