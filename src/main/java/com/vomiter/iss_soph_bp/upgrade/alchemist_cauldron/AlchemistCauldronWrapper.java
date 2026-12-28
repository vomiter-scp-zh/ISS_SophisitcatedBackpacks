package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import io.redspace.ironsspellbooks.fluids.PotionFluid;
import io.redspace.ironsspellbooks.recipe_types.alchemist_cauldron.FillAlchemistCauldronRecipe;
import io.redspace.ironsspellbooks.registries.RecipeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;

public class AlchemistCauldronWrapper extends UpgradeWrapperBase<AlchemistCauldronWrapper, AlchemistCauldronItem> implements ITickableUpgrade {
    private final FluidStack[] fluidContents = new FluidStack[4];
    private final AlchemistCauldronItemHandler inventory;
    int FLUID_INPUT = 4;
    int FLUID_OUTPUT = 5;
    //0-3 brewing agent
    //4: fluid input
    //5:fluid output

    //4 fluid stacks with a shared volume limit
    //tick to do recipe
    //only 1 alchemist cauldron per backpack
    //when an alchemist cauldron is installed, only an extra tank can be installed
    //uses tank model, with 4 different fluid rendering


    protected AlchemistCauldronWrapper(IStorageWrapper storageWrapper, ItemStack upgrade, Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        var tanks = upgrade.get(ISSBPDataComponents.ALCHEMIST_TANKS);
        if (tanks != null){
            for (int i = 0; i < fluidContents.length; i++) {
                fluidContents[i] = tanks.get(i).copy();
            }
        } else {
            for (int i = 0; i < 4; i++) {
                fluidContents[i] = FluidStack.EMPTY;
            }
        }
        inventory = new AlchemistCauldronItemHandler(upgrade);
    }

    public FluidStack[] getFluidContents(){
        return fluidContents;
    }

    @Override
    public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
        ITickableUpgrade.super.tick(entity, level, pos);
        drainInventoryToFillWrapper(entity, level);
        tryProcessAlchemistCauldronRecipe();
        drainWrapperToFillInventory();


    }

    int getCapacity(IStorageWrapper storageWrapper){
        return ModItems.TANK_UPGRADE.get().getTankCapacity(storageWrapper);
    }

    ItemStack handleLeftOver(ItemStack itemStack){
        return itemStack;
    }

    void drainInventoryToFillWrapper(Entity entity, Level level) {
        var stack = inventory.getStackInSlot(FLUID_INPUT);
        if (stack == drainItemWithCauldronRecipe(stack, level)) return;
        if (stack.isEmpty()) return;

        var drained = drainItemWithFluidCapability(stack);
        if (stack == drained) return;

        if (stack.getCount() == 1) {
            inventory.setStackInSlot(FLUID_INPUT, drained);
        } else {
            inventory.setStackInSlot(FLUID_INPUT,
                    stack.copyWithCount(stack.getCount() - 1));
            var leftover = ItemHandlerHelper.insertItemStacked(storageWrapper.getInventoryHandler(), drained, false);
            if (!leftover.isEmpty()) {
                if (entity instanceof ServerPlayer player){
                    player.addItem(leftover);
                } else {
                    entity.spawnAtLocation(leftover);
                }
            }

        }
    }

    ItemStack drainItemWithCauldronRecipe(ItemStack stack, Level level){
        RecipeManager recipeManager = level.getRecipeManager();
        SingleRecipeInput fillRecipeInput = new SingleRecipeInput(stack);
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
            int amountThatCanFit = this.fillWrapper(recipe.result(), true).getAmount();
            if ((!recipe.mustFitAll() || amountThatCanFit == recipe.result().getAmount()) && amountThatCanFit != 0) {
                fillWrapper(recipe.result(), false);
                return recipe.assemble(fillRecipeInput, level.registryAccess());
            }
        }
        return stack;
    }

    ItemStack drainItemWithFluidCapability(ItemStack stack) {
        var handler = stack.copyWithCount(1)
                .getCapability(Capabilities.FluidHandler.ITEM);
        if (handler == null) return stack;

        var available = handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
        var accepted = fillWrapper(available, true);
        if (accepted.isEmpty()) return stack;

        var drained = handler.drain(accepted, IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty()) return stack;

        fillWrapper(drained, false);
        return handler.getContainer();
    }

    FluidStack fillWrapper(FluidStack resource, boolean simulate) {
        if (resource.isEmpty()) return FluidStack.EMPTY;

        var contents = getFluidContents();
        int remainingCapacity = getCapacity(storageWrapper);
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
        if (!simulate) {
            contents[slot] = resource.copyWithAmount(
                    contents[slot].getAmount() + amount
            );
            saveTanks(contents);
        }
        return resource.copyWithAmount(amount);
    }

    private void saveTanks(FluidStack[] fluidContents) {
        upgrade.set(ISSBPDataComponents.ALCHEMIST_TANKS, Arrays.stream(fluidContents).map(SimpleFluidContent::copyOf).toList());
    }

    void drainWrapperToFillItem(ItemStack stack, IStorageWrapper storageWrapper){
    }

    void drainWrapperToFillInventory(){
        //drain it from the first non empty fluidstack
    }

    void tryProcessAlchemistCauldronRecipe(){}



    public class AlchemistCauldronItemHandler extends ComponentItemHandler {
        public AlchemistCauldronItemHandler(ItemStack upgrade) {
            super(upgrade, ModCoreDataComponents.LENIENT_CONTAINER.get(), 6);
        }

        protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
            super.onContentsChanged(slot, oldStack, newStack);
            AlchemistCauldronWrapper.this.save();
        }

        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

}
