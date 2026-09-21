package me.lukiiy.lysten.mixin;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityRenderer.class)
public interface EntityRenderAccessor<T extends Entity, S extends EntityRenderState> {
    @Accessor("shadowRadius")
    void setShadowRadius(float value);

    @Accessor("shadowRadius")
    float getShadowRadius();

    @Invoker("finalizeRenderState")
    void invokeFinalizeRenderState(T entity, S state);
}
