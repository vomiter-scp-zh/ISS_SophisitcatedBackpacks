package com.vomiter.iss_soph_bp.upgrade.alchemist_logistic;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronHandler;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;

import java.util.function.Predicate;

public class AlchemistLogisticHandler {
    static boolean transferContainer(AlchemistCauldronWrapper cauldron, InventoryHandler backpack,
                                     ServerLevel level, boolean input, Predicate<ItemStack> filter) {
        // Search container recipes first, then fluid capabilities.
        return transferContainer(cauldron, backpack, level, input, true, filter)
                || transferContainer(cauldron, backpack, level, input, false, filter);
    }

    private static boolean transferContainer(AlchemistCauldronWrapper cauldron, InventoryHandler backpack,
                                             ServerLevel level, boolean input, boolean recipe, Predicate<ItemStack> filter) {
        for (int slot = 0; slot < backpack.getSlots(); slot++) {
            if (transferContainer(cauldron, backpack, slot, level, input, recipe, filter)) return true;
        }
        return false;
    }

    static boolean importReagent(AlchemistCauldronWrapper cauldron, InventoryHandler backpack,
                                 ServerLevel level, Predicate<ItemStack> filter) {
        var reagents = cauldron.getInventory();
        for (int slot = 0; slot < backpack.getSlots(); slot++) {
            ItemStack candidate = backpack.extractItem(slot, 1, true);
            if (candidate.isEmpty() || !filter.test(candidate)
                    || !AlchemistCauldronHandler.canProcessReagent(cauldron, level, candidate)) continue;

            int target = -1;
            for (int i = 0; i < AlchemistCauldronWrapper.REAGENT_SLOTS; i++) {
                if (!reagents.insertItem(i, candidate, true).isEmpty()) continue;
                if (target == -1) target = i;
                if (!reagents.getStackInSlot(i).isEmpty()) {
                    target = i;
                    break;
                }
            }
            if (target == -1) continue;

            ItemStack extracted = backpack.extractItem(slot, 1, false);
            if (extracted.isEmpty()) continue;
            ItemStack remainder = reagents.insertItem(target, extracted, false);
            if (!remainder.isEmpty()) {
                // Destination rejected the item; restore the removed unit in its source slot.
                ItemStack original = backpack.getStackInSlot(slot);
                backpack.setStackInSlot(slot, original.isEmpty() ? remainder : original.copyWithCount(original.getCount() + remainder.getCount()));
                continue;
            }
            return true;
        }
        return false;
    }

    static boolean exportReagent(AlchemistCauldronWrapper cauldron, InventoryHandler backpack, Predicate<ItemStack> filter) {
        var reagents = cauldron.getInventory();
        for (int slot = 0; slot < AlchemistCauldronWrapper.REAGENT_SLOTS; slot++) {
            ItemStack candidate = reagents.extractItem(slot, 1, true);
            if (candidate.isEmpty() || !filter.test(candidate)
                    || !backpack.insertItem(candidate, true).isEmpty()) continue;

            ItemStack extracted = reagents.extractItem(slot, 1, false);
            if (extracted.isEmpty()) continue;
            ItemStack remainder = backpack.insertItem(extracted, false);
            if (!remainder.isEmpty()) {
                reagents.insertItem(slot, remainder, false);
                continue;
            }
            return true;
        }
        return false;
    }

    /**
     * Transform one container from the main backpack inventory using recipes or fluid capabilities.
     * In output mode the filter applies to the filled container, not the empty bottle.
     */
    private static boolean transferContainer(AlchemistCauldronWrapper cauldron, InventoryHandler inventory,
                                             int slot, Level level, boolean input, boolean recipe, Predicate<ItemStack> filter) {
        ItemStack source = inventory.getStackInSlot(slot).copy();
        if (source.isEmpty() || (input && !filter.test(source))) return false;
        ItemStack single = inventory.extractItem(slot, 1, true);
        if (single.isEmpty()) return false;

        Predicate<ItemStack> canStore = result -> result.isEmpty() || inventory.insertItem(result, true).isEmpty();
        Predicate<ItemStack> outputFilter = result -> !result.isEmpty() && filter.test(result);
        // A single container may free the very slot needed for its result.
        Predicate<ItemStack> previewFilter = outputFilter.and(result -> source.getCount() == 1 || canStore.test(result));
        ItemStack preview = convertContainer(cauldron, single, level, input, recipe, previewFilter, true);
        if (preview == single || (source.getCount() > 1 && !canStore.test(preview))) return false;

        ItemStack extracted = inventory.extractItem(slot, 1, false);
        if (extracted.isEmpty()) return false;

        // Now that the source is removed, only choose output recipes whose result fits.
        Predicate<ItemStack> storedOutputFilter = outputFilter.and(canStore);
        preview = convertContainer(cauldron, extracted, level, input, recipe, storedOutputFilter, true);
        if (preview == extracted || !canStore.test(preview)) {
            // Restore the exact source item; no fluid has been changed yet.
            inventory.setStackInSlot(slot, source.copy());
            return false;
        }

        ItemStack result = convertContainer(cauldron, extracted, level, input, recipe, storedOutputFilter, false);
        if (result == extracted) {
            inventory.setStackInSlot(slot, source.copy());
            return false;
        }
        ItemStack remainder = result.isEmpty() ? ItemStack.EMPTY : inventory.insertItem(result, false);
        if (!remainder.isEmpty()) cauldron.queueOutputItem(remainder);
        return true;
    }

    private static ItemStack convertContainer(AlchemistCauldronWrapper cauldron, ItemStack stack, Level level,
                                              boolean input, boolean recipe, Predicate<ItemStack> outputFilter, boolean simulate) {
        if (input) {
            return recipe
                    ? AlchemistCauldronHandler.drainItemWithCauldronRecipe(cauldron, stack, level, fluid -> true, simulate)
                    : AlchemistCauldronHandler.drainItemWithFluidCapability(cauldron, stack, simulate);
        }
        return recipe
                ? AlchemistCauldronHandler.fillItemWithCauldronRecipe(cauldron, stack, level, fluid -> true, outputFilter, simulate)
                : fillItemWithFluidCapability(cauldron, stack, outputFilter, simulate);
    }

    private static ItemStack fillItemWithFluidCapability(AlchemistCauldronWrapper cauldron, ItemStack stack,
                                                         Predicate<ItemStack> resultFilter, boolean simulate) {
        var fluids = cauldron.getFluidContents();
        for (int i = 0; i < fluids.length; i++) {
            var fluid = fluids[i];
            if (fluid.isEmpty()) continue;
            // Each candidate must start with its own copy, including when a filter rejects it.
            var handler = stack.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
            if (handler == null) return stack;
            int amount = handler.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
            if (amount <= 0 || amount > fluid.getAmount()) continue;
            ItemStack result = handler.getContainer();
            if (!resultFilter.test(result)) continue;
            if (!simulate) AlchemistCauldronHandler.drainFluid(cauldron, i, amount, false);
            return result;
        }
        return stack;
    }
}
