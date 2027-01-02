package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron.render.AlchemistCauldronRenderInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IStackableContentsUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;

public class AlchemistCauldronWrapper extends UpgradeWrapperBase<AlchemistCauldronWrapper, AlchemistCauldronItem> implements ITickableUpgrade, IRenderedTankUpgrade, IStackableContentsUpgrade {
    private final FluidStack[] fluidContents = new FluidStack[4];
    private final AlchemistCauldronItemHandler inventory;
    protected final ArrayList<ItemStack> outputItems = new ArrayList<>();
    private static final int COOK_DURATION = 100;
    private boolean recipeCheckPending = true;
    private boolean hasRecipe;
    public static final int REAGENT_SLOT_COUNT = 4;
    public final int FLUID_INPUT = 4;
    public final int FLUID_OUTPUT = 5;
    private Consumer<TankRenderInfo> updateTankRenderInfoCallback;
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
        var tanks = upgrade.get(ISSBPDataComponents.ALCHEMIST_TANKS.get());
        Arrays.fill(fluidContents, FluidStack.EMPTY);
        if (tanks != null){
            for (int i = 0; i < Math.min(tanks.size(), fluidContents.length); i++) {
                fluidContents[i] = tanks.get(i).copy();
            }
        }
        inventory = new AlchemistCauldronItemHandler(upgrade);
    }

    protected IStorageWrapper getStorageWrapper(){
        return storageWrapper;
    }

    public FluidStack[] getFluidContents(){
        return fluidContents;
    }

    @Override
    public void tick(@Nullable Entity entity, Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel) || !isEnabled()) return;
        AlchemistCauldronHandler.handleItemOutput(outputItems, storageWrapper, entity, level, pos);
        boolean transferFluids = !isInCooldown(level);
        if (transferFluids) {
            setCooldown(level, 10);
            AlchemistCauldronHandler.drainInventoryToFillWrapper(this, entity, level);
        }

        updateCookTime(level);

        if (transferFluids) {
            AlchemistCauldronHandler.drainWrapperToFillInventory(this, level);
            AlchemistCauldronHandler.handleItemOutput(outputItems, storageWrapper, entity, level, pos);
        }
    }

    private void updateCookTime(Level level) {
        if (recipeCheckPending) {
            hasRecipe = AlchemistCauldronProcessor.tryProcessAlchemistCauldronRecipe(this, level, true);
            recipeCheckPending = false;
        }

        int cookTime = upgrade.getOrDefault(ISSBPDataComponents.ALCHEMIST_COOK_TIME.get(), 0);
        int nextCookTime = hasRecipe ? cookTime + 1 : Math.max(0, cookTime - 1);
        if (nextCookTime >= COOK_DURATION) {
            AlchemistCauldronProcessor.tryProcessAlchemistCauldronRecipe(this, level, false);
            nextCookTime = 0;
        }
        if (nextCookTime != cookTime) {
            upgrade.set(ISSBPDataComponents.ALCHEMIST_COOK_TIME.get(), nextCookTime);
            save();
        }
    }

    float getBrewProgress() {
        return upgrade.getOrDefault(ISSBPDataComponents.ALCHEMIST_COOK_TIME.get(), 0) / (float) COOK_DURATION;
    }

    protected int getCapacity(IStorageWrapper storageWrapper){
        return ModItems.TANK_UPGRADE.get().getTankCapacity(storageWrapper);
    }

    @Override
    public int getMinimumMultiplierRequired() {
        long fluidAmount = Arrays.stream(fluidContents).mapToLong(FluidStack::getAmount).sum();
        return upgradeItem.getMinimumMultiplierRequired(storageWrapper, fluidAmount);
    }

    public void saveTanks(FluidStack[] fluidContents) {
        recipeCheckPending = true;
        upgrade.set(ISSBPDataComponents.ALCHEMIST_TANKS.get(), Arrays.stream(fluidContents).map(SimpleFluidContent::copyOf).toList());
        save();
        forceUpdateTankRenderInfo();
    }

    protected void saveInventory() {
        // ComponentItemHandler has already updated LENIENT_CONTAINER.
        save();
    }

    public void queueOutputItem(ItemStack stack) {
        outputItems.add(stack.copy());
    }

    public AlchemistCauldronItemHandler getInventory() {
        return inventory;
    }

    @Override
    public void setTankRenderInfoUpdateCallback(@NotNull Consumer<TankRenderInfo> callback) {
        this.updateTankRenderInfoCallback = callback;
    }

    @Override
    public void forceUpdateTankRenderInfo() {
        IRenderedTankUpgrade.TankRenderInfo renderInfo = new AlchemistCauldronRenderInfo(fluidContents, getCapacity(storageWrapper));
        this.updateTankRenderInfoCallback.accept(renderInfo);
    }

    public AlchemistCauldronFluidHandler getFluidHandler(){
        return new AlchemistCauldronFluidHandler();
    }

    public class AlchemistCauldronFluidHandler implements IFluidHandlerItem{
        @Override
        public ItemStack getContainer() {
            return AlchemistCauldronWrapper.this.upgrade;
        }

        @Override
        public int getTanks() {
            return fluidContents.length;
        }

        @Override
        public FluidStack getFluidInTank(int i) {
            return fluidContents[i].copy();
        }

        @Override
        public int getTankCapacity(int i) {
            int total = AlchemistCauldronWrapper.this.getCapacity(AlchemistCauldronWrapper.this.getStorageWrapper());
            for (int i1 = 0; i1 < fluidContents.length; i1++) {
                if (i != i1) total -= fluidContents[i1].getAmount();
            }
            return total;
        }

        @Override
        public boolean isFluidValid(int i, FluidStack fluidStack) {
            return fluidContents[i].isEmpty() || FluidStack.isSameFluidSameComponents(fluidStack, fluidContents[i]);
        }

        @Override
        public int fill(FluidStack fluidStack, FluidAction fluidAction) {
            var snapshot = fluidContents.clone();
            int filled = fillTanks(snapshot, fluidStack, getCapacity(storageWrapper));
            if (fluidAction == FluidAction.EXECUTE && filled > 0) {
                System.arraycopy(snapshot, 0, fluidContents, 0, snapshot.length);
                saveTanks(fluidContents);
            }
            return filled;
        }

        @Override
        public FluidStack drain(FluidStack fluidStack, FluidAction fluidAction) {
            int index = -1;
            for (int i = 0; i < fluidContents.length; i++) {
                if (FluidStack.isSameFluidSameComponents(fluidContents[i], fluidStack)) index = i;
            }
            if (index == -1) return FluidStack.EMPTY;
            return drainTank(index, fluidStack.getAmount(), fluidAction);
        }

        @Override
        public FluidStack drain(int max, FluidAction fluidAction) {
            int index = -1;
            for (int i = 0; i < fluidContents.length; i++) {
                if (!fluidContents[i].isEmpty()) index = i;
            }
            if (index == -1) return FluidStack.EMPTY;
            return drainTank(index, max, fluidAction);
        }

        public FluidStack drainTank(int index, int amountRequest, FluidAction fluidAction) {
            FluidStack stack = fluidContents[index];
            int amountResponse = Math.min(stack.getAmount(), amountRequest);
            if (amountResponse <= 0) return FluidStack.EMPTY;

            FluidStack response = stack.copyWithAmount(amountResponse);
            if (fluidAction == FluidAction.EXECUTE) {
                fluidContents[index] = stack.copyWithAmount(stack.getAmount() - amountResponse);
                saveTanks(fluidContents);
            }
            return response;
        }

        // Shared capacity calculation for live transfer and detached recipe snapshots.
        static int fillTanks(FluidStack[] contents, FluidStack resource, int capacity) {
            if (resource.isEmpty()) return 0;

            int remainingCapacity = capacity;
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
            if (slot == -1 || remainingCapacity <= 0) return 0;

            int amount = Math.min(remainingCapacity, resource.getAmount());
            contents[slot] = resource.copyWithAmount(contents[slot].getAmount() + amount);
            return amount;
        }
    }

    public class AlchemistCauldronItemHandler extends ComponentItemHandler {
        public AlchemistCauldronItemHandler(ItemStack upgrade) {
            super(upgrade, ModCoreDataComponents.LENIENT_CONTAINER.get(), 6);
        }

        protected void onContentsChanged(int slot, ItemStack oldStack, ItemStack newStack) {
            super.onContentsChanged(slot, oldStack, newStack);
            AlchemistCauldronWrapper.this.saveInventory();
            AlchemistCauldronWrapper.this.saveTanks(AlchemistCauldronWrapper.this.fluidContents);
        }

        public boolean isItemValid(int slot, ItemStack stack) {
            return true;
        }
    }

}
