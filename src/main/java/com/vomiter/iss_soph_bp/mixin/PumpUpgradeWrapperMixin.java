package com.vomiter.iss_soph_bp.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.vomiter.iss_soph_bp.upgrade.alchemist_pump.AlchemistPumpWrapper;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidUtil;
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

    @Shadow(remap = false)
    private int getMaxInOut() {throw new AssertionError();}

    protected PumpUpgradeWrapperMixin(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
    }

    @Inject(method = "handleInWorldInteractions", at = @At("HEAD"), remap = false, cancellable = true)
    private void issbp$handleTheBackpack(IFluidHandlerItem alchemistTank, Entity entity, Level level, BlockPos pos,
                                         CallbackInfoReturnable<Optional<Integer>> cir) {
        if (!((Object) this instanceof AlchemistPumpWrapper pump)) return;
        if (pump.shouldInteractWithBackpackItemInventory()
                && pump.tryProcessBackpackItemInventory(level, getMaxInOut())) {
            cir.setReturnValue(Optional.of(3));
            return;
        }
        if (!pump.shouldInteractWithFluidHandlers()) return;

        var backpackTank = storageWrapper.getFluidHandler().orElse(null);
        if (backpackTank == null) return;

        IFluidHandler source = pump.isInput() ? backpackTank : alchemistTank;
        IFluidHandler destination = pump.isInput() ? alchemistTank : backpackTank;
        int maxTransfer = getMaxInOut();
        for (int i = 0; i < source.getTanks(); i++) {
            var fluid = source.getFluidInTank(i);
            if (fluid.isEmpty() || !pump.getFluidFilterLogic().fluidMatches(fluid)) continue;

            if (!FluidUtil.tryFluidTransfer(destination, source, fluid.copyWithAmount(maxTransfer), true).isEmpty()) {
                cir.setReturnValue(Optional.of(3));
                return;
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
