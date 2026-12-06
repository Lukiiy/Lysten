package me.lukiiy.lysten.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import me.lukiiy.lysten.Common;
import me.lukiiy.lysten.client.IngameConfScreen;
import me.lukiiy.lysten.platform.Services;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PauseScreen.class)
public abstract class PauseMixin {
    @Inject(method = "createPauseMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/layouts/GridLayout$RowHelper;addChild(Lnet/minecraft/client/gui/layouts/LayoutElement;I)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    private void lysten$configBtn(CallbackInfo ci, @Local(name = "iconButtonRow") LinearLayout iconButtonRow) {
        if (!Common.pauseBtn.get() && Services.PLATFORM.isModLoaded("modmenu")) return;

        iconButtonRow.addChild(SpriteIconButton.builder(Component.literal(Common.MOD_NAME), _ -> Minecraft.getInstance().setScreenAndShow(new IngameConfScreen((PauseScreen) (Object) this)), true).width(20).sprite(Identifier.fromNamespaceAndPath(Common.MOD_ID, "button"), 15, 15).withTootip().build());
    }

    @Inject(method = "extractBackground", at = @At("TAIL"))
    private void lysten$bg(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
        if (!Common.containerExtraPause.get()) return;

        Font font = ((Screen) (Object) this).getFont();
        Component good = Common.parseText(Common.containerExtra.get());

        graphics.text(font, good, graphics.guiWidth() - font.width(good) - 10, graphics.guiHeight() - font.lineHeight - 10, 0xFFFFFFFF, true);
    }
}
