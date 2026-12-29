package com.vomiter.iss_soph_bp.mixin;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronRenderHelper;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(BackpackDynamicModel.BackpackBakedModel.class)
public abstract class BackpackBakedModelMixin {
    @Inject(method = "<init>", at = @At("TAIL"))
    private void iss$bpmodel(Map models, Map partShapes, ItemTransforms itemTransforms, CallbackInfo ci){
        for (Object o : models.keySet()) {
            if (o instanceof Enum<?> enumObject){
                AlchemistCauldronRenderHelper.modelParts.put(enumObject.name(), enumObject);
            }
        }
    }
}
