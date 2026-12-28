package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;

public class AlchemistCauldronWrapper extends UpgradeWrapperBase<AlchemistCauldronWrapper, AlchemistCauldronItem> implements ITickableUpgrade {
    private final FluidStack[] fluidContents = new FluidStack[4];
    private final AlchemistCauldronItemHandler inventory;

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

    //4 fluid stacks with a shared volume limit
    //4 item slot
    //tick to do recipe
    //only 1 alchemist cauldron per backpack
    //when an alchemist cauldron is installed, only an extra tank can be installed
    //uses tank model, with 4 different fluid rendering

    @Override
    public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
        ITickableUpgrade.super.tick(entity, level, pos);
        drainInventoryToFillWrapper();
        tryProcessAlchemistCauldronRecipe();
        drainWrapperToFillInventory();


    }

    int getCapacity(IStorageWrapper storageWrapper){
        return ModItems.TANK_UPGRADE.get().getTankCapacity(storageWrapper);
    }

    ItemStack handleLeftOver(ItemStack itemStack){
        return itemStack;
    }

    void drainInventoryToFillWrapper() {
        ArrayList<ItemStack> results = new ArrayList<>();

        for (int i = 0; i < inventory.getSlots(); i++) {
            var stack = inventory.getStackInSlot(i);
            if (stack.isEmpty()) continue;

            var drained = drainItemToFillWrapper(stack);
            if (stack == drained) continue;

            if (stack.getCount() == 1) {
                inventory.setStackInSlot(i, drained);
            } else {
                inventory.setStackInSlot(i,
                        stack.copyWithCount(stack.getCount() - 1));
                results.add(drained);
            }
        }

        for (var result : results) {
            var leftover = ItemHandlerHelper.insertItemStacked(
                    inventory, result, false
            );
            if (!leftover.isEmpty()) {
                handleLeftOver(leftover);
            }
        }
    }

    ItemStack drainItemToFillWrapper(ItemStack stack) {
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
            super(upgrade, ModCoreDataComponents.LENIENT_CONTAINER.get(), 4);
        }

        private void migrateLegacyContents() {
            ItemContainerContents current = this.getContents();

            for(int slot = 0; slot <= 1; ++slot) {
                ItemStack stack = this.getStackFromContents(current, slot);
                if (!stack.isEmpty()) {
                    ItemStack remainder = this.insertItem(slot + 2, stack, false);
                    if (remainder.getCount() != stack.getCount()) {
                        this.updateContents(this.getContents(), remainder, slot);
                    }
                }
            }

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
