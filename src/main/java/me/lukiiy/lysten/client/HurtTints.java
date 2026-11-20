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
        int base =  get(state);
        if (base == 0) return 0;

        int custom = Lysten.hitColor.get();
        if (custom == 0) return base;

        float strength = Math.max(ARGB.alphaFloat(Lysten.vanillaHitColor), ARGB.alphaFloat(custom));

        return ARGB.color(255, Math.min(255, Math.round(ARGB.red(custom) * strength)), Math.min(255, Math.round(ARGB.green(custom) * strength)), Math.min(255, Math.round(ARGB.blue(custom) * strength)));
    }
}