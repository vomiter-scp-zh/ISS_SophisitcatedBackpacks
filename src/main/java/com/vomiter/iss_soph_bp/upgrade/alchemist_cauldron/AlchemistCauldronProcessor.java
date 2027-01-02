package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.compat.ISSCompat;
import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronTile;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.BrewAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;

import java.util.Optional;

public class AlchemistCauldronProcessor {
    public static boolean tryProcessAlchemistCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level, boolean simulate) {
        if (!(level instanceof ServerLevel server)) return false;
        boolean anyProcessed = false;
        ItemStack[] inputs = new ItemStack[alchemistCauldronWrapper.FLUID_INPUT];
        for (int slot = 0; slot < inputs.length; slot++) inputs[slot] = alchemistCauldronWrapper.getInventory().getStackInSlot(slot).copy();
        for (int slot = 0; slot < inputs.length; slot++) {
            var item = inputs[slot];
            if (item.isEmpty() || !ItemStack.matches(item, alchemistCauldronWrapper.getInventory().getStackInSlot(slot))) continue;
            var tankSnapshot = alchemistCauldronWrapper.getFluidContents().clone();
            ItemStack[] byproduct = {ItemStack.EMPTY};
            if (!tryProcessReagent(alchemistCauldronWrapper, server, tankSnapshot, item, simulate, byproduct)) continue;
            if (simulate) return true;
            anyProcessed = true;

            System.arraycopy(tankSnapshot, 0, alchemistCauldronWrapper.getFluidContents(), 0, tankSnapshot.length);
            alchemistCauldronWrapper.saveTanks(alchemistCauldronWrapper.getFluidContents());
            alchemistCauldronWrapper.getInventory().extractItem(slot, 1, false);
            // Only reagent slots receive brewing byproducts.
            ItemStack remainder = byproduct[0];
            for (int i = 0; i < alchemistCauldronWrapper.FLUID_INPUT && !remainder.isEmpty(); i++) {
                remainder = alchemistCauldronWrapper.getInventory().insertItem(i, remainder, false);
            }
            if (!remainder.isEmpty()) alchemistCauldronWrapper.outputItems.add(remainder.copy());
        }
        return anyProcessed;
    }

    public static boolean canProcessReagent(AlchemistCauldronWrapper cauldron, ServerLevel level, ItemStack item) {
        return !item.isEmpty() && tryProcessReagent(cauldron, level, cauldron.getFluidContents().clone(),
                item, true, new ItemStack[]{ItemStack.EMPTY});
    }

    private static boolean tryProcessReagent(AlchemistCauldronWrapper cauldron, ServerLevel level,
                                             FluidStack[] tankSnapshot, ItemStack item, boolean simulate, ItemStack[] byproduct) {
        if (item.is(ItemRegistry.SCROLL.get()) && processScroll(cauldron, level, tankSnapshot, item, simulate)) {
            return true;
        }
        if (processBrewing(cauldron, level, tankSnapshot, item, byproduct)) return true;
        if (!ServerConfigs.ALLOW_CAULDRON_BREWING.get() || !level.potionBrewing().isIngredient(item)) return false;
        System.arraycopy(cauldron.getFluidContents(), 0, tankSnapshot, 0, tankSnapshot.length);
        return processVanillaBrewing(cauldron, level, tankSnapshot, item);
    }

    private static boolean processVanillaBrewing(AlchemistCauldronWrapper alchemistCauldronWrapper, ServerLevel server, FluidStack[] tankSnapshot, ItemStack item) {
        boolean processed = false;
        var results = new FluidStack[tankSnapshot.length];
        int capacity = alchemistCauldronWrapper.getCapacity(alchemistCauldronWrapper.getStorageWrapper());
        for (int i = 0; i < tankSnapshot.length; i++) {
            var base = PotionFluid.from(alchemistCauldronWrapper.getFluidContents()[i]);
            if (base.isEmpty() || !(server.potionBrewing().hasPotionMix(base, item)
                    || server.potionBrewing().hasContainerMix(base, item))) continue;
            var result = PotionFluid.from(server.potionBrewing().mix(item, base));
            if (result.isEmpty()) continue;
            results[i] = result.copyWithAmount(alchemistCauldronWrapper.getFluidContents()[i].getAmount());
            tankSnapshot[i] = FluidStack.EMPTY;
            processed = true;
        }
        for (var result : results) {
            if (result != null && AlchemistCauldronWrapper.AlchemistCauldronFluidHandler.fillTanks(tankSnapshot, result, capacity) != result.getAmount()) {
                processed = false;
                break;
            }
        }
        return processed;
    }

    private static boolean processBrewing(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level, FluidStack[] tankSnapshot, ItemStack item, ItemStack[]byproduct) {
        var tankSnapShotForBrewing = tankSnapshot.clone();
        int capacity = alchemistCauldronWrapper.getCapacity(alchemistCauldronWrapper.getStorageWrapper());
        boolean processed = false;
        for (int i = 0; i < tankSnapShotForBrewing.length; i++) {
            var fluid = alchemistCauldronWrapper.getFluidContents()[i];
            if (fluid.isEmpty()) continue;
            var input = new BrewAlchemistCauldronRecipe.Input(fluid, item.copyWithCount(1));
            var match = level.getRecipeManager().getRecipeFor(
                    RecipeRegistry.ALCHEMIST_CAULDRON_BREW_TYPE.get(), input, level);
            if (match.isEmpty()) continue;
            var recipe = match.get().value();
            if (fluid.getAmount() < recipe.fluidIn().getAmount()) continue;
            tankSnapShotForBrewing = tankSnapshot.clone();
            tankSnapShotForBrewing[i] = fluid.copyWithAmount(fluid.getAmount() - recipe.fluidIn().getAmount());
            boolean fits = true;
            for (var result : recipe.results()) {
                if (AlchemistCauldronWrapper.AlchemistCauldronFluidHandler.fillTanks(tankSnapShotForBrewing, result, capacity) != result.getAmount()) {
                    fits = false;
                    break;
                }
            }
            if (!fits) break;
            byproduct[0] = recipe.byproduct().orElse(ItemStack.EMPTY).copy();
            processed = true;
            break;
        }
        if (processed){
            System.arraycopy(tankSnapShotForBrewing, 0, tankSnapshot, 0, tankSnapshot.length);
        }

        return processed;
    }

    private static boolean processScroll(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level, FluidStack[] tankSnapshot, ItemStack item, boolean simulate) {
        if (ISSCompat.get().readScroll(item) == null) return false;
        boolean processed = false;
        var tankSnaShotForScroll = tankSnapshot.clone();
        int capacity = alchemistCauldronWrapper.getCapacity(alchemistCauldronWrapper.getStorageWrapper());
        for (int i = 0; i < tankSnaShotForScroll.length; i++) {
            var water = tankSnaShotForScroll[i];
            if (!water.is(Tags.Fluids.WATER) || water.getAmount() < 250) continue;
            processed = true;
            double recycleChance = ServerConfigs.SCROLL_RECYCLE_CHANCE.get();
            // A failed recycle still consumes the scroll; simulation must not roll the random outcome.
            if (simulate) return true;
            var recycledInk = AlchemistCauldronTile.getInkFromScroll(item);
            if (recycledInk != null && (level.random.nextFloat() < recycleChance)) {
                tankSnaShotForScroll[i] = water.copyWithAmount(water.getAmount() - 250);
                FluidStack ink;
                if (recycledInk.fluid() == null){
                    ink = FluidStack.EMPTY;
                } else ink = new FluidStack(recycledInk.fluid(), 250);
                if (AlchemistCauldronWrapper.AlchemistCauldronFluidHandler.fillTanks(tankSnaShotForScroll, ink, capacity) != 250 && recycledInk.fluid() != null) processed = false;
            }
            break;
        }
        if (processed){
            System.arraycopy(tankSnaShotForScroll, 0, tankSnapshot, 0, tankSnapshot.length);
        }
        return processed;
    }

    public static Optional<AlchemistCauldronWrapper> getAlchemistCauldron(IStorageWrapper storageWrapper){
        return storageWrapper
                .getUpgradeHandler()
                .getTypeWrappers(AlchemistCauldronItem.TYPE)
                .stream()
                .findFirst();
    }
}
