package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.compat.ISSCompat;
import io.redspace.ironsspellbooks.block.alchemist_cauldron.AlchemistCauldronTile;
import io.redspace.ironsspellbooks.config.ServerConfigs;
import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.BrewAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.EmptyAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Predicate;

public class AlchemistCauldronHandler {
    static void handleItemOutput(ArrayList<ItemStack> outputItems, IStorageWrapper storageWrapper, @Nullable Entity entity, Level level, BlockPos pos) {
        if (level.isClientSide) return;
        var iterator = outputItems.iterator();
        while (iterator.hasNext()) {
            var item = iterator.next();
            if (item.isEmpty()) {
                iterator.remove();
                continue;
            }
            var remainder = ItemHandlerHelper.insertItemStacked(storageWrapper.getInventoryHandler(), item, false);
            if (remainder.isEmpty()) {
                iterator.remove();
                continue;
            }
            // Retain only the remainder if the world refuses to spawn the drop.
            item.setCount(remainder.getCount());
            if (level.addFreshEntity(new ItemEntity(level,
                    pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, remainder.copy()))) {
                iterator.remove();
            }
        }
    }

    static void drainInventoryToFillWrapper(AlchemistCauldronWrapper alchemistCauldronWrapper, @Nullable Entity entity, Level level) {
        var stack = alchemistCauldronWrapper.getInventory().getStackInSlot(alchemistCauldronWrapper.FLUID_INPUT);
        if (stack.isEmpty()) return;
        var drained = drainItemWithCauldronRecipe(alchemistCauldronWrapper, stack, level);
        if (drained == stack) drained = drainItemWithFluidCapability(alchemistCauldronWrapper, stack);
        if (drained == stack) return;
        alchemistCauldronWrapper.getInventory().setStackInSlot(alchemistCauldronWrapper.FLUID_INPUT, stack.copyWithCount(stack.getCount() - 1));
        if (!drained.isEmpty()) alchemistCauldronWrapper.outputItems.add(drained.copy());
    }

    static ItemStack drainItemWithCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack, Level level){
        return drainItemWithCauldronRecipe(alchemistCauldronWrapper, stack, level, fluid -> true);
    }

    public static ItemStack drainItemWithCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack,
                                                        Level level, Predicate<FluidStack> fluidFilter) {
        return drainItemWithCauldronRecipe(alchemistCauldronWrapper, stack, level, fluidFilter, false);
    }

    public static ItemStack drainItemWithCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack,
                                                        Level level, Predicate<FluidStack> fluidFilter, boolean simulate) {
        RecipeManager recipeManager = level.getRecipeManager();
        SingleRecipeInput fillRecipeInput = new SingleRecipeInput(stack.copyWithCount(1));
        Optional<FillAlchemistCauldronRecipe> fillRecipe = recipeManager.getRecipeFor(RecipeRegistry.ALCHEMIST_CAULDRON_FILL_TYPE.get(), fillRecipeInput, level).map(RecipeHolder::value);
        if (fillRecipe.isEmpty() && stack.has(DataComponents.POTION_CONTENTS)) {
            FluidStack fluid;
            if (stack.get(DataComponents.POTION_CONTENTS).is(Potions.WATER)) {
                fluid = new FluidStack(Fluids.WATER, 250);
            } else {
                fluid = PotionFluid.from(stack);
            }
            fillRecipe = Optional.of(new FillAlchemistCauldronRecipe(Ingredient.of(stack), new ItemStack(Items.GLASS_BOTTLE), fluid, true, BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.BOTTLE_EMPTY)));
        }
        if (fillRecipe.isPresent()) {
            FillAlchemistCauldronRecipe recipe = fillRecipe.get();
            if (!fluidFilter.test(recipe.result())) return stack;
            int amountThatCanFit = fillWrapper(alchemistCauldronWrapper, recipe.result(), true).getAmount();
            if ((!recipe.mustFitAll() || amountThatCanFit == recipe.result().getAmount()) && amountThatCanFit != 0) {
                if (!simulate) fillWrapper(alchemistCauldronWrapper, recipe.result(), false);
                return recipe.assemble(fillRecipeInput, level.registryAccess());
            }
        }
        return stack;
    }

    static ItemStack drainItemWithFluidCapability(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack) {
        return drainItemWithFluidCapability(alchemistCauldronWrapper, stack, false);
    }

    public static ItemStack drainItemWithFluidCapability(AlchemistCauldronWrapper alchemistCauldronWrapper,
                                                          ItemStack stack, boolean simulate) {
        var handler = stack.copyWithCount(1)
                .getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null) return stack;

        var available = handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
        var accepted = fillWrapper(alchemistCauldronWrapper, available, true);
        if (accepted.isEmpty()) return stack;

        var drained = handler.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) return stack;

        // The handler belongs to a detached, single-item copy; only commit the tank on execution.
        if (!simulate) fillWrapper(alchemistCauldronWrapper, drained, false);
        return handler.getContainer();
    }

    public static FluidStack fillWrapper(AlchemistCauldronWrapper alchemistCauldronWrapper, FluidStack resource, boolean simulate) {
        var contents = alchemistCauldronWrapper.getFluidContents().clone();
        var filled = fillTanks(alchemistCauldronWrapper, contents, resource);
        if (!simulate && !filled.isEmpty()) {
            System.arraycopy(contents, 0, alchemistCauldronWrapper.getFluidContents(), 0, contents.length);
            alchemistCauldronWrapper.saveTanks(alchemistCauldronWrapper.getFluidContents());
        }
        return filled;
    }

    public static FluidStack drainFluid(AlchemistCauldronWrapper alchemistCauldronWrapper, int index, int amountRequest, boolean simulate){
        var contents = alchemistCauldronWrapper.getFluidContents();
        FluidStack stack = contents[index];
        int amountResponse = Math.min(stack.getAmount(), amountRequest);
        if (amountResponse <= 0) return FluidStack.EMPTY;

        FluidStack response = stack.copyWithAmount(amountResponse);
        if (!simulate){
            contents[index] = stack.copyWithAmount(stack.getAmount() - amountResponse);
            alchemistCauldronWrapper.saveTanks(contents);
        }
        return response;
    }

    private static FluidStack fillTanks(AlchemistCauldronWrapper alchemistCauldronWrapper, FluidStack[] contents, FluidStack resource) {
        if (resource.isEmpty()) return FluidStack.EMPTY;

        int remainingCapacity = alchemistCauldronWrapper.getCapacity(alchemistCauldronWrapper.getStorageWrapper());
        int emptySlot = -1;
        int matchingSlot = -1;

        for (int i = 0; i < contents.length; i++) {
            var content = contents[i];
            remainingCapacity -= content.getAmount();
            if (content.isEmpty()) {
                if (emptySlot == -1) emptySlot = i;
            } else if (FluidStack.isSameFluidSameComponents(content, resource)) {
                matchingSlot = i;
            }
        }

        int slot = matchingSlot != -1 ? matchingSlot : emptySlot;
        if (slot == -1 || remainingCapacity <= 0) return FluidStack.EMPTY;

        int amount = Math.min(remainingCapacity, resource.getAmount());
        contents[slot] = resource.copyWithAmount(contents[slot].getAmount() + amount);
        return resource.copyWithAmount(amount);
    }

    static ItemStack drainWrapperToFillItem(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack, Level level) {
        return drainWrapperToFillItem(alchemistCauldronWrapper, stack, level, fluid -> true, true, item -> true, false);
    }

    public static ItemStack fillItemWithCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack,
                                                       Level level, Predicate<FluidStack> fluidFilter) {
        return fillItemWithCauldronRecipe(alchemistCauldronWrapper, stack, level, fluidFilter, item -> true, false);
    }

    public static ItemStack fillItemWithCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack,
                                                       Level level, Predicate<FluidStack> fluidFilter,
                                                       Predicate<ItemStack> resultFilter, boolean simulate) {
        return drainWrapperToFillItem(alchemistCauldronWrapper, stack, level, fluidFilter, false, resultFilter, simulate);
    }

    private static ItemStack drainWrapperToFillItem(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack,
                                                     Level level, Predicate<FluidStack> fluidFilter, boolean includeFluidCapability,
                                                     Predicate<ItemStack> resultFilter, boolean simulate) {
        for (int i = 0; i < alchemistCauldronWrapper.getFluidContents().length; i++) {
            var fluid = alchemistCauldronWrapper.getFluidContents()[i];
            if (fluid.isEmpty() || !fluidFilter.test(fluid)) continue;
            var input = new EmptyAlchemistCauldronRecipe.Input(stack.copyWithCount(1), fluid);
            var match = level.getRecipeManager().getRecipeFor(
                    RecipeRegistry.ALCHEMIST_CAULDRON_EMPTY_TYPE.get(), input, level);
            int amount;
            ItemStack filled;
            if (match.isPresent()) {
                var recipe = match.get().value();
                amount = recipe.fluid().getAmount();
                filled = recipe.assemble(input, level.registryAccess());
            } else if (stack.is(Items.GLASS_BOTTLE)) {
                filled = PotionFluid.from(fluid);
                if (filled.isEmpty()) continue;
                amount = 250;
            } else {
                if (!includeFluidCapability) continue;
                var handler = stack.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
                if (handler == null) continue;
                amount = handler.fill(fluid.copy(), IFluidHandler.FluidAction.EXECUTE);
                filled = handler.getContainer();
            }
            if (amount <= 0 || amount > fluid.getAmount()) {
                if (!includeFluidCapability) continue;
                return stack;
            }
            if (!resultFilter.test(filled)) continue;
            if (!simulate) {
                drainFluid(alchemistCauldronWrapper, i, amount, false);
            }
            return filled;
        }
        return stack;
    }

    static void drainWrapperToFillInventory(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level) {
        var stack = alchemistCauldronWrapper.getInventory().getStackInSlot(alchemistCauldronWrapper.FLUID_OUTPUT);
        if (stack.isEmpty()) return;
        var filled = drainWrapperToFillItem(alchemistCauldronWrapper, stack, level);
        if (filled == stack) return;
        alchemistCauldronWrapper.getInventory().setStackInSlot(alchemistCauldronWrapper.FLUID_OUTPUT, stack.copyWithCount(stack.getCount() - 1));
        if (!filled.isEmpty()) alchemistCauldronWrapper.outputItems.add(filled.copy());
    }

    static boolean tryProcessAlchemistCauldronRecipe(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level, boolean simulate) {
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
            if (result != null && fillTanks(alchemistCauldronWrapper, tankSnapshot, result).getAmount() != result.getAmount()) {
                processed = false;
                break;
            }
        }
        return processed;
    }

    private static boolean processBrewing(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level, FluidStack[] tankSnapshot, ItemStack item, ItemStack[]byproduct) {
        var tankSnapShotForBrewing = tankSnapshot.clone();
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
                if (fillTanks(alchemistCauldronWrapper, tankSnapShotForBrewing, result).getAmount() != result.getAmount()) {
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
        for (int i = 0; i < tankSnaShotForScroll.length; i++) {
            var water = tankSnaShotForScroll[i];
            if (!water.is(Tags.Fluids.WATER) || water.getAmount() < 250) continue;
            processed = true;
            double recycleChance = ServerConfigs.SCROLL_RECYCLE_CHANCE.get();
            // A failed recycle still consumes the scroll; simulation must not roll the random outcome.
            if (simulate && recycleChance < 1) return true;
            var recycledInk = AlchemistCauldronTile.getInkFromScroll(item);
            if (recycledInk != null && (simulate || level.random.nextFloat() < recycleChance)) {
                tankSnaShotForScroll[i] = water.copyWithAmount(water.getAmount() - 250);
                FluidStack ink;
                if (recycledInk.fluid() == null){
                    ink = FluidStack.EMPTY;
                } else ink = new FluidStack(recycledInk.fluid(), 250);
                if (fillTanks(alchemistCauldronWrapper, tankSnaShotForScroll, ink).getAmount() != 250 && recycledInk.fluid() != null) processed = false;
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
