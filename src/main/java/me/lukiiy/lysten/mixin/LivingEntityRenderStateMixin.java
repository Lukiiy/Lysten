package me.lukiiy.lysten.mixin;

import me.lukiiy.lysten.client.HurtState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
public class LivingEntityRenderStateMixin implements HurtState {
    @Unique
    private float lysten$hurtTime;

    @Override
    public float lysten$getHurtTime() {
        return lysten$hurtTime;
    }

    @Override
    public void lysten$setHurtTime(float t) {
        lysten$hurtTime = t;
    }
}