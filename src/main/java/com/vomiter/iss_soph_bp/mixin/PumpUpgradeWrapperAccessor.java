package com.vomiter.iss_soph_bp.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import javax.annotation.Nullable;

@Mixin(PumpUpgradeWrapper.class)
public interface PumpUpgradeWrapperAccessor {
    @Invoker("tick")
    int issbp$tick(IFluidHandlerItem storageFluidHandler, @Nullable Entity entity, Level level, BlockPos pos);
}