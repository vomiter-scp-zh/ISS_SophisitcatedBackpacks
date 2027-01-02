package com.vomiter.iss_soph_bp.upgrade.alchemist_pump;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronHandler;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;

import java.util.function.Predicate;

public class AlchemistPumpHandler {
    static boolean interactWithItemInventory(AlchemistCauldronWrapper cauldron, InventoryHandler inventory,
                                             ServerLevel level, boolean input, int maxTransfer, Predicate<FluidStack> filter) {
        //recipe first; capability later
        return interactWithItemInventory(cauldron, inventory, level, input, true, maxTransfer, filter)
                || interactWithItemInventory(cauldron, inventory, level, input, false, maxTransfer, filter);
    }

    private static boolean interactWithItemInventory(AlchemistCauldronWrapper cauldron, InventoryHandler inventory,
                                                     ServerLevel level, boolean input, boolean useRecipe, int maxTransfer,
                                                     Predicate<FluidStack> filter) {
        for (int slot = 0; slot < inventory.getSlots(); slot++) {
            if (interactWithItemInventorySlot(cauldron, inventory, slot, level, input, useRecipe, maxTransfer, filter)) return true;
        }
        return false;
    }

    private static boolean interactWithItemInventorySlot(AlchemistCauldronWrapper cauldron, InventoryHandler inventory,
                                                         int slot, ServerLevel level, boolean input, boolean useRecipe,
                                                         int maxTransfer, Predicate<FluidStack> filter) {
        ItemStack source = inventory.getStackInSlot(slot).copy();
        if (source.isEmpty()) return false;
        ItemStack single = inventory.extractItem(slot, 1, true);
        if (single.isEmpty()) return false;

        Predicate<ItemStack> canStore = result -> result.isEmpty() || inventory.insertItem(result, true).isEmpty();

        // Removing the last container from a slot may free space for its result.
        Predicate<ItemStack> previewFilter = result -> source.getCount() == 1 || canStore.test(result);

        ItemStack preview = drainOrFillAnItem(cauldron, single, level, input, useRecipe, maxTransfer, filter, previewFilter, true);
        if (preview == single || !previewFilter.test(preview)) return false;

        ItemStack extracted = inventory.extractItem(slot, 1, false);
        if (extracted.isEmpty()) return false;
        preview = drainOrFillAnItem(cauldron, extracted, level, input, useRecipe, maxTransfer, filter, canStore, true);
        if (preview == extracted || !canStore.test(preview)) {
            inventory.setStackInSlot(slot, source);
            return false;
        }

        ItemStack result = drainOrFillAnItem(cauldron, extracted, level, input, useRecipe, maxTransfer, filter, canStore, false);
        if (result == extracted) {
            inventory.setStackInSlot(slot, source);
            return false;
        }
        ItemStack remainder = result.isEmpty() ? ItemStack.EMPTY : inventory.insertItem(result, false);
        if (!remainder.isEmpty()) cauldron.queueOutputItem(remainder);
        return true;
    }

    private static ItemStack drainOrFillAnItem(AlchemistCauldronWrapper cauldron, ItemStack stack,
                                               ServerLevel level, boolean input, boolean useRecipe, int maxTransfer,
                                               Predicate<FluidStack> filter, Predicate<ItemStack> resultFilter, boolean simulate) {
        if (input) {
            return useRecipe
                    ? AlchemistCauldronHandler.drainItemWithCauldronRecipe(cauldron, stack, level, filter, simulate)
                    : AlchemistCauldronHandler.drainItemWithFluidCapability(cauldron, stack, filter, maxTransfer, simulate);
        }
        return useRecipe
                ? AlchemistCauldronHandler.drainWrapperToFillItem(cauldron, stack, level, filter, false, resultFilter, simulate)
                : fillItemWithFluidCapability(cauldron, stack, maxTransfer, filter, resultFilter, simulate);
    }

    private static ItemStack fillItemWithFluidCapability(AlchemistCauldronWrapper cauldron, ItemStack stack,
                                                         int maxTransfer, Predicate<FluidStack> filter,
                                                         Predicate<ItemStack> resultFilter, boolean simulate) {
        var fluidHandler = cauldron.getFluidHandler();
        for (int i = 0; i < fluidHandler.getTanks(); i++) {
            var fluid = fluidHandler.getFluidInTank(i);
            if (fluid.isEmpty() || !filter.test(fluid)) continue;
            var handler = stack.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
            if (handler == null) return stack;
            int amount = handler.fill(fluid.copyWithAmount(Math.min(maxTransfer, fluid.getAmount())), IFluidHandler.FluidAction.EXECUTE);
            if (amount <= 0 || amount > fluid.getAmount()) continue;
            ItemStack result = handler.getContainer();
            if (!resultFilter.test(result)) continue;
            if (!simulate) fluidHandler.drainTank(i, amount, IFluidHandler.FluidAction.EXECUTE);
            return result;
        }
        return stack;
    }
}
