package me.lukiiy.lysten.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import me.lukiiy.lysten.client.HurtState;
import me.lukiiy.lysten.Lysten;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin<S extends LivingEntityRenderState> {
    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void lysten$extract(LivingEntity entity, S state, float partialTicks, CallbackInfo ci) {
        if (Lysten.overlay != null) Lysten.overlay.lysten$sync();

        float hurt = Lysten.survivalTestHurt.get() && entity.hurtTime > 0 ? Math.max(0, entity.hurtTime - partialTicks) : 0;

        ((HurtState) state).lysten$setHurtTime(hurt);
    }

    @Inject(method = "getShadowRadius(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;)F", at = @At("HEAD"), cancellable = true)
    private void lysten$shadow(S state, CallbackInfoReturnable<Float> cir) {
        if (state.deathTime > 0) cir.setReturnValue(0f);
    }

    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    private void lysten$cancelRender(S state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera, CallbackInfo ci) {
        if (Lysten.deathAnimStyle.get() == Lysten.DeathAnimationStyle.INVISIBLE && state.deathTime > 0) ci.cancel();
    }

    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getCameraEntity()Lnet/minecraft/world/entity/Entity;"))
    private Entity lysten$renderOwnNametag(Entity original) {
        return Lysten.renderOwnNametag.get() && !(Minecraft.getInstance().gui.screen() instanceof AbstractContainerScreen<?>) && !(original instanceof LocalPlayer l && l.gameMode() == GameType.SPECTATOR) ? null : original;
    }

    @Inject(method = "setupRotations", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/PoseStack;rotateDegrees(Lcom/mojang/math/Axis;F)V", ordinal = 1), cancellable = true, locals = LocalCapture.CAPTURE_FAILSOFT)
    private void lysten$deathRot(S state, PoseStack poseStack, float bodyRot, float entityScale, CallbackInfo ci, float h) {
        switch (Lysten.deathAnimStyle.get()) {
            case NONE -> {
                poseStack.rotateDegrees(Axis.YP, 0);
                ci.cancel();
            }

            case FALLBACK -> {
                poseStack.rotateDegrees(Axis.XN, h * -90);
                ci.cancel();
            }

            case null, default -> {}
        }
    }

    @Inject(method = "setupRotations", at = @At("TAIL"))
    private void lysten$survivaltestHurtAnim(S state, PoseStack poseStack, float bodyRot, float entityScale, CallbackInfo ci) { // TODO
        float hurt = ((HurtState) state).lysten$getHurtTime();
        if (hurt <= 0) return;

        float progress = 1 - (hurt / 10f);
        float snapEnd = .15f;
        float holdEnd = .35f;
        float angle;

        if (progress < snapEnd) {
            float delta = progress / snapEnd;

            angle = delta * 28;
        } else if (progress < holdEnd) {
            angle = 28;
        } else {
            float delta = (progress - holdEnd) / (1 - holdEnd);

            angle = (1 - delta) * 28;
        }

        float pivotY = state.boundingBoxHeight * .2f;

        poseStack.translate(0, pivotY, 0);
        poseStack.rotateDegrees(Axis.XP, angle);
        poseStack.translate(0, -pivotY, 0);
    }

    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/LivingEntity;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;isHidden()Z"))
    private boolean lysten$namesInF1(boolean hidden) {
        if (Lysten.renderNamesInF1.get()) return false;

        return hidden;
    }
}
