package me.lukiiy.lysten.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import me.lukiiy.lysten.client.HurtTints;
import me.lukiiy.lysten.Lysten;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CapeLayer.class)
public class CapeLayerMixin {
    @WrapOperation(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/rendertype/RenderType;III)V"))
    private <S> void lysten$tintCape(SubmitNodeCollector instance, Model<? super S> model, S o, PoseStack poseStack, RenderType renderType, int lightCoords, int overlayCoords, int outlineColor, Operation<Void> original) {
        if (!Lysten.capeHitTint.get() || !(o instanceof AvatarRenderState avatar)) {
            original.call(instance, model, o, poseStack, renderType, lightCoords, overlayCoords, outlineColor);
            return;
        }

        int tint = HurtTints.resolveTint(avatar);
        if (tint == 0 || ARGB.alpha(tint) == 0) {
            original.call(instance, model, o, poseStack, renderType, lightCoords, overlayCoords, outlineColor);
            return;
        }

        instance.submitModel(model, o, poseStack, renderType, lightCoords, OverlayTexture.NO_OVERLAY, HurtTints.applyOver(-1, tint), null, outlineColor);
    }
}