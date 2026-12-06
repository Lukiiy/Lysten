package me.lukiiy.lysten.mixin;

import me.lukiiy.lysten.Common;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Mixin(ReloadableResourceManager.class)
@Environment(EnvType.CLIENT)
public class ReloadableResMixin {
    @Shadow @Final private PackType type;

    @Unique private static final Path PATH = FabricLoader.getInstance().getModContainer(Common.MOD_ID).flatMap(container -> container.findPath("fabric.mod.json")).map(Path::getParent).orElse(null);
    @Unique private static final PackResources PACK_RES = PATH != null ? new PathPackResources(new PackLocationInfo(Common.MOD_ID, Component.literal(Common.MOD_ID + " Resources"), PackSource.BUILT_IN, Optional.empty()), PATH) : null;

    @ModifyArgs(method = "createReload", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/packs/resources/MultiPackResourceManager;<init>(Lnet/minecraft/server/packs/PackType;Ljava/util/List;)V"))
    private void lysten$pack(Args args) {
        if (FabricLoader.getInstance().isModLoaded("fabric-resource-loader-v1") || type != PackType.CLIENT_RESOURCES) return;

        List<PackResources> packs = new ArrayList<>(args.get(1));

        packs.add(PACK_RES);
        args.set(1, packs);
    }
}