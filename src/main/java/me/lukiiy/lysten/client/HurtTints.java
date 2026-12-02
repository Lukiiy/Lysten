package me.lukiiy.lysten.client;

import me.lukiiy.lysten.Lysten;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.ARGB;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

public class HurtTints {
    private static final Map<LivingEntityRenderState, Integer> damaged = Collections.synchronizedMap(new WeakHashMap<>());

    public static void set(LivingEntityRenderState state, int tint) {
        damaged.put(state, tint);
    }

    public static int get(LivingEntityRenderState state) {
        return damaged.getOrDefault(state, 0);
    }

    public static void remove(LivingEntityRenderState state) {
        damaged.remove(state);
    }

    public static int resolveTint(LivingEntityRenderState state) {
        int base = get(state);
        if (base == 0) return 0;

        int custom = Lysten.hitColor.get();
        if (custom == 0) return base;

        return custom;
    }

    public static int applyOver(int base, int tint) {
        float s = (tint == Lysten.vanillaHitColor || Lysten.hitColor.get() == 0) ? .6f : 1;

        return applyOver(base, tint, s);
    }

    public static int applyOver(int base, int tint, float bold) {
        if (tint == 0) return base;

        float strength = Math.clamp(ARGB.alphaFloat(tint) * bold, 0, 1);
        if (strength <= 0) return base;

        int blend = ARGB.srgbLerp(strength, base, ARGB.opaque(tint));

        return ARGB.color(ARGB.alpha(base), ARGB.red(blend), ARGB.green(blend), ARGB.blue(blend));
    }
}