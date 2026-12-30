package com.vomiter.iss_soph_bp.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpWrapper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Function;

@Mixin(PumpUpgradeWrapper.class)
public class PumpUpgradeWrapperMixin {
    @WrapOperation(method = "handleFluidContainerInHand", at = @At(value = "INVOKE",
            target = "Lnet/p3pp3rf1y/sophisticatedcore/util/CapabilityHelper;getFromFluidHandler(Lnet/minecraft/world/item/ItemStack;Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;"), remap = false)
    private Object issbp$tryCauldronRecipe(ItemStack stack, Function<IFluidHandlerItem, Boolean> action,
                                          Object fallback, Operation<Object> original,
                                          IFluidHandler storageFluidHandler, Player player, InteractionHand hand) {
        Object result = original.call(stack, action, fallback);
        if (Boolean.FALSE.equals(result) && (Object) this instanceof AlchemistPumpWrapper pump) {
            return pump.tryProcessRecipeContainerInHand(player, hand);
        }
        return result;
    }
}
