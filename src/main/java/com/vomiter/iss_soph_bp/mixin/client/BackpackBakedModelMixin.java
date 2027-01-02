package com.vomiter.iss_soph_bp.mixin.client;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronRenderHelper;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronRenderInfo;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.p3pp3rf1y.sophisticatedbackpacks.client.render.BackpackDynamicModel;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(BackpackDynamicModel.BackpackBakedModel.class)
public abstract class BackpackBakedModelMixin {
    @Shadow
    @Nullable
    private IRenderedTankUpgrade.TankRenderInfo rightTankRenderInfo;

    @Shadow
    @Nullable
    private IRenderedTankUpgrade.TankRenderInfo leftTankRenderInfo;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void iss$bpmodel(Map models, Map partShapes, ItemTransforms itemTransforms, CallbackInfo ci){
        for (Object o : models.keySet()) {
            if (o instanceof Enum<?> enumObject){
                AlchemistCauldronRenderHelper.modelParts.put(enumObject.name(), enumObject);
            }
        }
    }

    @Inject(method = "getQuads", at = @At("RETURN"), cancellable = true)
    private void iss$getQuads(BlockState state, Direction side, RandomSource rand, ModelData extraData, RenderType renderType, CallbackInfoReturnable<List<BakedQuad>> cir){
        if (renderType != null && !renderType.equals(RenderType.TRANSLUCENT)) return;

        var self = (BackpackDynamicModel.BackpackBakedModel)(Object)this;
        ArrayList<BakedQuad> extra = new ArrayList<>();

        //can't get rightTankRenderInfo/leftTankRenderInfo in TankModelMixin
        if (rightTankRenderInfo instanceof AlchemistCauldronRenderInfo cauldronRenderInfo){
            extra.addAll(AlchemistCauldronRenderHelper.getFluidsFromModel(self, "RIGHT_TANK_FLUID", cauldronRenderInfo));
        }
        if (leftTankRenderInfo instanceof AlchemistCauldronRenderInfo cauldronRenderInfo){
            extra.addAll(AlchemistCauldronRenderHelper.getFluidsFromModel(self, "LEFT_TANK_FLUID", cauldronRenderInfo));
        }
        if (!extra.isEmpty()){
            extra.addAll(cir.getReturnValue());
            cir.setReturnValue(extra);
        }
    }
}
