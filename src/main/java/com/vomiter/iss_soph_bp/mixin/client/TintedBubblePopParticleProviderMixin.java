package com.vomiter.iss_soph_bp.mixin.client;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronParticleHelper.ITintedBackpackParticle;
import io.redspace.ironsspellbooks.particle.CauldronParticleOptions;
import io.redspace.ironsspellbooks.particle.TintedBubblePopParticle;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = TintedBubblePopParticle.Provider.class, remap = false)
public abstract class TintedBubblePopParticleProviderMixin {
    private static final float SCALE = 1.8f / 16f;

    @Inject(method = "createParticle(Lio/redspace/ironsspellbooks/particle/CauldronParticleOptions;Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDD)Lnet/minecraft/client/particle/Particle;", at = @At("RETURN"))
    private void issbp$scaleParticle(
            CauldronParticleOptions options,
            ClientLevel level,
            double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed,
            CallbackInfoReturnable<Particle> cir
    ) {
        if (((ITintedBackpackParticle) options).issbp$getTint() == null) return;

        Particle particle = cir.getReturnValue();
        particle.scale(SCALE);
        particle.setParticleSpeed(
                xSpeed * SCALE,
                ySpeed * SCALE,
                zSpeed * SCALE
        );
    }
}