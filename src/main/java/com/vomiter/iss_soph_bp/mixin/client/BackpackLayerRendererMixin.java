package com.vomiter.iss_soph_bp.mixin.client;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronParticleHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackLayerRenderer;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderInfo;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BackpackLayerRenderer.class, remap = false)
public abstract class BackpackLayerRendererMixin {
    @Shadow
    private static Vector3f getBackpackMiddleFacePoint(LivingEntity entity, Vector3f vector) {
        throw new AssertionError();
    }

    @Inject(method = "renderUpgrades", at = @At("HEAD"))
    private static void issbp$renderCauldronParticles(LivingEntity entity, RenderInfo renderInfo, CallbackInfo ci) {
        if (!Minecraft.getInstance().isPaused()) {
            AlchemistCauldronParticleHelper.spawnWornParticles(
                    entity, renderInfo, vector -> getBackpackMiddleFacePoint(entity, vector));
        }
    }
}
