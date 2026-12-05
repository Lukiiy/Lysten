package me.lukiiy.lysten.client;

import me.lukiiy.lysten.Lysten;
import net.minecraft.util.ARGB;

public class HurtTints {
    public static final int VANILLA_HIT_TINT = -1291911168; // From OverlayTexture
    public static final int VANILLA_TINT_ALPHA = 77; // 255 - VANILLA_HIT_TINT's opacity

    public static int applyOver(int base, int tint, float bold) {
        if (tint == 0) return base;

        float strength = Math.clamp(ARGB.alphaFloat(tint) * bold, 0, 1);
        if (strength <= 0) return base;

        int blend = ARGB.srgbLerp(strength, base, ARGB.opaque(tint));

        return ARGB.color(ARGB.alpha(base), ARGB.red(blend), ARGB.green(blend), ARGB.blue(blend));
    }

    public static int resolveHitColor() {
        int custom = Lysten.hitColor.get();
        int fColor = custom != 0 ? custom : VANILLA_HIT_TINT;
        int alpha = ARGB.alpha(custom) == 0 ? VANILLA_TINT_ALPHA : ARGB.alpha(custom);

        return ARGB.color(alpha, ARGB.red(fColor), ARGB.green(fColor), ARGB.blue(fColor));
    }
}