package me.lukiiy.lysten.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import me.lukiiy.lysten.Common;
import me.lukiiy.lysten.client.HurtColorSync;
import me.lukiiy.lysten.client.HurtTints;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OverlayTexture.class)
public abstract class OverlayTexMixin implements HurtColorSync {
    @Shadow @Final private DynamicTexture texture;
    @Unique private int lysten$applied = HurtTints.VANILLA_HIT_TINT;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void lysten$set(CallbackInfo ci) {
        Common.overlay = this;
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void lysten$unset(CallbackInfo ci) {
        if (Common.overlay == this) Common.overlay = null;
    }

    @Override
    public void lysten$sync() {
        int target = lysten$overlay(HurtTints.resolveHitColor());
        if (target == lysten$applied) return;

        NativeImage pixels = texture.getPixels();

        lysten$applied = target;
        for (int y = 0; y < 8; y++) for (int x = 0; x < 16; x++) pixels.setPixel(x, y, target);

        texture.upload();
    }

    @Unique
    private static int lysten$overlay(int argb) {
        return ARGB.color(255 - ARGB.alpha(argb), ARGB.red(argb), ARGB.green(argb), ARGB.blue(argb));
    }
}