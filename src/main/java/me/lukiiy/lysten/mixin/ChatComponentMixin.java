package me.lukiiy.lysten.mixin;

import me.lukiiy.lysten.Lysten;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(ChatComponent.class)
public class ChatComponentMixin {
    @ModifyConstant(method = "*", constant = @Constant(intValue = 100))
    private static int lysten$maxHistory(int original) {
        return Lysten.maxChatHistory.get();
    }

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ArrayListDeque;<init>(I)V"))
    private int lysten$maxRecentHistory(int original) {
        return Lysten.maxChatHistory.get();
    }

    @ModifyVariable(method = "addMessage", at = @At("HEAD"), argsOnly = true)
    private Component lysten$shadows(Component contents) {
        return Lysten.chatShadow.get() ? contents : contents.copy().withStyle(contents.getStyle().withoutShadow());
    }
}
