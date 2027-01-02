package com.vomiter.iss_soph_bp.mixin.client;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronParticleHelper.ITintedBackpackParticle;
import io.redspace.ironsspellbooks.particle.CauldronParticleOptions;
import net.minecraft.world.level.BlockGetter;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CauldronParticleOptions.class, remap = false)
public abstract class CauldronParticleOptionsMixin implements ITintedBackpackParticle {
    @Unique
    private Vector3f issbp$tint;

    @Override
    public Vector3f issbp$getTint() {
        return issbp$tint;
    }

    @Override
    public void issbp$setTint(Vector3f tint) {
        this.issbp$tint = tint;
    }

    @Inject(method = "tint", at = @At("HEAD"), cancellable = true)
    private void issbp$applyTint(BlockGetter level, CallbackInfoReturnable<Vector3f> cir) {
        if (issbp$tint != null) {
            cir.setReturnValue(issbp$tint);
        }
    }
}
