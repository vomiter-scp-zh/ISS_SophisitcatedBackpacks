package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import io.redspace.ironsspellbooks.particle.CauldronParticleOptions;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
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
    private static final int COOK_DURATION = 100;
    private boolean recipeCheckPending = true;
    private boolean hasRecipe;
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
    public void clientTick(@Nullable Entity entity, @NotNull Level level, @NotNull BlockPos pos) {
        ITickableUpgrade.super.clientTick(entity, level, pos);
        level.addParticle(
                new CauldronParticleOptions(ParticleRegistry.TINTED_BUBBLE_POP_PARTICLE.get(), pos),
                false,
                (float)pos.getX() + Mth.randomBetween(level.random, 0.2F, 0.8F),
                (double)((float)pos.getY()) + 0.01,
                (float)pos.getZ() + Mth.randomBetween(level.random, 0.2F, 0.8F),
                0.0F, 0.0F, 0.0F);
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
            hasRecipe = AlchemistCauldronHandler.tryProcessAlchemistCauldronRecipe(this, level, true);
            recipeCheckPending = false;
        }

        int cookTime = upgrade.getOrDefault(ISSBPDataComponents.ALCHEMIST_COOK_TIME.get(), 0);
        int nextCookTime = hasRecipe ? cookTime + 1 : Math.max(0, cookTime - 1);
        if (nextCookTime >= COOK_DURATION) {
            AlchemistCauldronHandler.tryProcessAlchemistCauldronRecipe(this, level, false);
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

    int getCapacity(IStorageWrapper storageWrapper){
        return ModItems.TANK_UPGRADE.get().getTankCapacity(storageWrapper);
    }

    protected void saveTanks(FluidStack[] fluidContents) {
        recipeCheckPending = true;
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
        IRenderedTankUpgrade.TankRenderInfo renderInfo = new AlchemistCauldronRenderInfo(fluidContents, getCapacity(storageWrapper));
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
