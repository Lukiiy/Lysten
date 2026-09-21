package me.lukiiy.lysten.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import me.lukiiy.lysten.client.LystenClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererMixin {
    @Shadow @Final private EntityRenderDispatcher entityRenderDispatcher;

    @ModifyArg(method = "submitHitOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SubmitNodeCollector;submitShapeOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/world/phys/shapes/VoxelShape;Lnet/minecraft/client/renderer/rendertype/RenderType;IFZ)V"), index = 1)
    private VoxelShape lysten$changeShape(VoxelShape shape) {
        return LystenClient.blockOutlineFull.get() ? Shapes.block() : shape;
    }

    @ModifyArg(method = "submitBlockOutline", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;submitHitOutline(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/rendertype/RenderType;Lnet/minecraft/client/renderer/state/level/BlockOutlineRenderState;IFZ)V"), index = 4)
    private int lysten$changeColor(int color) {
        int actual = LystenClient.blockOutlineColor.get();

        return actual != 0 ? actual : color;
    }

    @Inject(method = "submitEntities", at = @At("TAIL"))
    private void lysten$forceLocalShadow(PoseStack poseStack, LevelRenderState levelRenderState, SubmitNodeCollector output, CallbackInfo ci) {
        if (!LystenClient.forceLocalShadow.get()) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;

        if (player == null || mc.level == null || !mc.options.getCameraType().isFirstPerson()) return;

        EntityRenderer<LocalPlayer, EntityRenderState> renderer = (EntityRenderer<LocalPlayer, EntityRenderState>) this.entityRenderDispatcher.getRenderer(player);

        Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
        EntityRenderState state = renderer.createRenderState();

        renderer.extractRenderState(player, state, levelRenderState.cameraRenderState.cameraEntityPartialTicks);
        state.distanceToCameraSq = 0.0;

        ((EntityRenderAccessor<LocalPlayer, EntityRenderState>) renderer).invokeFinalizeRenderState(player, state);

        if (!state.shadowPieces.isEmpty()) {
            poseStack.pushPose();
            poseStack.translate(state.x - cameraPos.x(), state.y - cameraPos.y(), state.z - cameraPos.z());
            output.submitShadow(poseStack, state.shadowRadius, state.shadowPieces);
            poseStack.popPose();
        }
    }
}
