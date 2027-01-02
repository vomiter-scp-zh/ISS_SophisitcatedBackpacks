package com.vomiter.iss_soph_bp.upgrade.alchemist_logistic;

import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronProcessor;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.AlchemistCauldronWrapper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import net.p3pp3rf1y.sophisticatedcore.util.InventoryHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class AlchemistLogisticHandler {

    static boolean putItemInCauldron(AlchemistCauldronWrapper cauldron, InventoryHandler backpack,
                                     ServerLevel level, Predicate<ItemStack> filter) {
        var reagents = cauldron.getInventory();
        for (int slot = 0; slot < backpack.getSlots(); slot++) {
            ItemStack candidate = backpack.extractItem(slot, 1, true);
            if (candidate.isEmpty() || !filter.test(candidate)
                    || !AlchemistCauldronProcessor.canProcessReagent(cauldron, level, candidate)) continue;

            int target = -1;
            for (int i = 0; i < AlchemistCauldronWrapper.REAGENT_SLOT_COUNT; i++) {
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

    static boolean takeItemFromCauldron(AlchemistCauldronWrapper cauldron, InventoryHandler backpack, Predicate<ItemStack> filter) {
        var reagents = cauldron.getInventory();
        for (int slot = 0; slot < AlchemistCauldronWrapper.REAGENT_SLOT_COUNT; slot++) {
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


}
