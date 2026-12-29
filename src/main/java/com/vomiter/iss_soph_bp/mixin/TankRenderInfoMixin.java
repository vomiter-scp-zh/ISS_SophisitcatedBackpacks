package com.vomiter.iss_soph_bp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronRenderInfo;
import net.minecraft.nbt.CompoundTag;
import net.p3pp3rf1y.sophisticatedcore.renderdata.RenderInfo;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(IRenderedTankUpgrade.TankRenderInfo.class)
public class TankRenderInfoMixin {
    @WrapMethod(method = "deserialize", remap = false)
    private static IRenderedTankUpgrade.TankRenderInfo issbp$deserialize(CompoundTag tag, Operation<IRenderedTankUpgrade.TankRenderInfo> original){
        var alchemistCauldron = AlchemistCauldronRenderInfo.deserialize(tag);
        if (alchemistCauldron != null) return alchemistCauldron;
        return original.call(tag);
    }
}
