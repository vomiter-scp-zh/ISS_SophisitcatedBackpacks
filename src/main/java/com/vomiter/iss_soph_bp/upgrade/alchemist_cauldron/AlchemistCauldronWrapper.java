package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.items.ComponentItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.init.ModItems;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IRenderedTankUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.ITickableUpgrade;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Consumer;

public class AlchemistCauldronWrapper extends UpgradeWrapperBase<AlchemistCauldronWrapper, AlchemistCauldronItem> implements ITickableUpgrade, IRenderedTankUpgrade {
    private final FluidStack[] fluidContents = new FluidStack[4];
    private final AlchemistCauldronItemHandler inventory;
    final ArrayList<ItemStack> outputItems = new ArrayList<>();
    private long nextBrewTime;
    final int FLUID_INPUT = 4;
    final int FLUID_OUTPUT = 5;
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
        if (isInCooldown(level)) return;
        setCooldown(level, 10);
        AlchemistCauldronHandler.drainInventoryToFillWrapper(this, entity, level);
        if (level.getGameTime() >= nextBrewTime) {
            nextBrewTime = level.getGameTime() + 100;
            AlchemistCauldronHandler.tryProcessAlchemistCauldronRecipe(this, level);
        }
        AlchemistCauldronHandler.drainWrapperToFillInventory(this, level);
        AlchemistCauldronHandler.handleItemOutput(outputItems, storageWrapper, entity, level, pos);
    }

    int getCapacity(IStorageWrapper storageWrapper){
        return ModItems.TANK_UPGRADE.get().getTankCapacity(storageWrapper);
    }

    protected void saveTanks(FluidStack[] fluidContents) {
        upgrade.set(ISSBPDataComponents.ALCHEMIST_TANKS.get(), Arrays.stream(fluidContents).map(SimpleFluidContent::copyOf).toList());
        save();
        forceUpdateTankRenderInfo();
    }

    protected void saveInventory() {
        // ComponentItemHandler has already updated LENIENT_CONTAINER.
        save();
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
        IRenderedTankUpgrade.TankRenderInfo renderInfo = new IRenderedTankUpgrade.TankRenderInfo();
        /*
        if (!this.contents.isEmpty()) {
            renderInfo.setFluid(this.contents);
            renderInfo.setFillRatio((float)Math.round((float)this.contents.getAmount() / (float)this.getTankCapacity() * 10.0F) / 10.0F);
        }

         */

        this.updateTankRenderInfoCallback.accept(renderInfo);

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
