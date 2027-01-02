package com.vomiter.iss_soph_bp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronRenderInfo;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderInfo;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(RenderInfo.class)
public class RenderInfoMixin {
    @WrapMethod(method = "isDifferentFluidOrFillStep")
    private boolean iss$isDifferent(IRenderedTankUpgrade.TankRenderInfo existingInfo, IRenderedTankUpgrade.TankRenderInfo newInfo, Operation<Boolean> original){
        if (existingInfo instanceof AlchemistCauldronRenderInfo cauldronRenderInfo){
            return cauldronRenderInfo.isDifferentRenderInfo(newInfo);
        } else if (newInfo instanceof AlchemistCauldronRenderInfo){
            return true;
        }
        return original.call(existingInfo, newInfo);
    }
}
