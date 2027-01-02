package com.vomiter.iss_soph_bp.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.iss_soph_bp.registry.ISSBPItems;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import net.p3pp3rf1y.sophisticatedcore.upgrades.pump.PumpUpgradeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;

@Mixin(PumpUpgradeWrapper.class)
public abstract class PumpUpgradeWrapperMixin extends UpgradeWrapperBase {

    @Shadow
    protected abstract int getMaxInOut();

    @Shadow
    public abstract boolean isInput();

    protected PumpUpgradeWrapperMixin(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
    }

    @Inject(method = "handleInWorldInteractions", at = @At("HEAD"), remap = false, cancellable = true)
    private void issbp$handleTheBackpack(IFluidHandlerItem alchemistTank, Entity entity, Level level, BlockPos pos, CallbackInfoReturnable<Optional<Integer>> cir){
        if (!upgrade.is(ISSBPItems.ALCHEMIST_PUMP_UPGRADE.get())) return;
        var backpackTank = storageWrapper.getFluidHandler().orElse(null);
        if(backpackTank == null) return;
        for (int j = 0; j < backpackTank.getTanks(); j++) {
            for (int i = 0; i < alchemistTank.getTanks(); i++) {
                if (isInput()){
                    if (alchemistTank.isFluidValid(i, backpackTank.getFluidInTank(j))){
                        var fluid = backpackTank.drain(new FluidStack(backpackTank.getFluidInTank(j).getFluidHolder(), getMaxInOut()), IFluidHandler.FluidAction.EXECUTE);
                        alchemistTank.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
                        cir.setReturnValue(Optional.of(3));
                    }
                } else {
                    if (backpackTank.isFluidValid(j, alchemistTank.getFluidInTank(i))){
                        var fluid = alchemistTank.drain(new FluidStack(alchemistTank.getFluidInTank(i).getFluidHolder(), getMaxInOut()), IFluidHandler.FluidAction.EXECUTE);
                        backpackTank.fill(fluid, IFluidHandler.FluidAction.EXECUTE);
                        cir.setReturnValue(Optional.of(3));
                    }
                }
            }
        }
    }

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
