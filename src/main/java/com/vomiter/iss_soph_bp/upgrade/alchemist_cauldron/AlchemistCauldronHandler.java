package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.EmptyAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Optional;
import java.util.function.Predicate;

public class AlchemistCauldronHandler {
    public static void handleItemOutput(ArrayList<ItemStack> outputItems, IStorageWrapper storageWrapper, @Nullable Entity entity, Level level, BlockPos pos) {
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

    public static void drainInventoryToFillWrapper(AlchemistCauldronWrapper alchemistCauldronWrapper, @Nullable Entity entity, Level level) {
        var stack = alchemistCauldronWrapper.getInventory().getStackInSlot(alchemistCauldronWrapper.FLUID_INPUT);
        if (stack.isEmpty()) return;
        var drained = drainItemWithCauldronRecipe(alchemistCauldronWrapper, stack, level, fluid -> true, false);
        if (drained == stack) drained = drainItemWithFluidCapability(alchemistCauldronWrapper, stack, false);
        if (drained == stack) return;
        alchemistCauldronWrapper.getInventory().setStackInSlot(alchemistCauldronWrapper.FLUID_INPUT, stack.copyWithCount(stack.getCount() - 1));
        if (!drained.isEmpty()) alchemistCauldronWrapper.outputItems.add(drained.copy());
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
            var fluidHandler = alchemistCauldronWrapper.getFluidHandler();
            int amountThatCanFit = fluidHandler.fill(recipe.result(), IFluidHandler.FluidAction.SIMULATE);
            if ((!recipe.mustFitAll() || amountThatCanFit == recipe.result().getAmount()) && amountThatCanFit != 0) {
                if (!simulate) fluidHandler.fill(recipe.result(), IFluidHandler.FluidAction.EXECUTE);
                return recipe.assemble(fillRecipeInput, level.registryAccess());
            }
        }
        return stack;
    }

    public static ItemStack drainItemWithFluidCapability(AlchemistCauldronWrapper alchemistCauldronWrapper,
                                                          ItemStack stack, boolean simulate) {
        return drainItemWithFluidCapability(alchemistCauldronWrapper, stack, fluid -> true, Integer.MAX_VALUE, simulate);
    }

    public static ItemStack drainItemWithFluidCapability(AlchemistCauldronWrapper alchemistCauldronWrapper,
                                                          ItemStack stack, Predicate<FluidStack> fluidFilter,
                                                          int maxTransfer, boolean simulate) {
        var handler = stack.copyWithCount(1)
                .getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null) return stack;

        var available = handler.drain(maxTransfer, IFluidHandler.FluidAction.SIMULATE);
        if (available.isEmpty() || !fluidFilter.test(available)) return stack;
        var fluidHandler = alchemistCauldronWrapper.getFluidHandler();
        int accepted = fluidHandler.fill(available, IFluidHandler.FluidAction.SIMULATE);
        if (accepted == 0) return stack;

        var drained = handler.drain(available.copyWithAmount(accepted), IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) return stack;

        // The handler belongs to a detached, single-item copy; only commit the tank on execution.
        if (!simulate) fluidHandler.fill(drained, IFluidHandler.FluidAction.EXECUTE);
        return handler.getContainer();
    }

    public static ItemStack drainWrapperToFillItem(AlchemistCauldronWrapper alchemistCauldronWrapper, ItemStack stack,
                                                     Level level, Predicate<FluidStack> fluidFilter, boolean includeFluidCapability,
                                                     Predicate<ItemStack> resultFilter, boolean simulate) {
        var fluidHandler = alchemistCauldronWrapper.getFluidHandler();
        for (int i = 0; i < fluidHandler.getTanks(); i++) {
            var fluid = fluidHandler.getFluidInTank(i);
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
                fluidHandler.drainTank(i, amount, IFluidHandler.FluidAction.EXECUTE);
            }
            return filled;
        }
        return stack;
    }

    public static void drainWrapperToFillInventory(AlchemistCauldronWrapper alchemistCauldronWrapper, Level level) {
        var stack = alchemistCauldronWrapper.getInventory().getStackInSlot(alchemistCauldronWrapper.FLUID_OUTPUT);
        if (stack.isEmpty()) return;
        var filled = drainWrapperToFillItem(alchemistCauldronWrapper, stack, level, fluid -> true, true, item -> true, false);
        if (filled == stack) return;
        alchemistCauldronWrapper.getInventory().setStackInSlot(alchemistCauldronWrapper.FLUID_OUTPUT, stack.copyWithCount(stack.getCount() - 1));
        if (!filled.isEmpty()) alchemistCauldronWrapper.outputItems.add(filled.copy());
    }

}
