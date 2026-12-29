package com.vomiter.iss_soph_bp.upgrade.alchemist_cauldron;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedcore.client.gui.INameableEmptySlot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class AlchemistCauldronContainer extends UpgradeContainerBase<AlchemistCauldronWrapper, AlchemistCauldronContainer> {
    public AlchemistCauldronContainer(Player player, int upgradeContainerId, AlchemistCauldronWrapper upgradeWrapper, UpgradeContainerType<AlchemistCauldronWrapper, AlchemistCauldronContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
        Supplier<IItemHandler> inventory = supplyFromWrapper(AlchemistCauldronWrapper::getInventory);
        for (int slot = 0; slot < 6; slot++) {
            Component tooltip;
            if (slot < 4) {
                tooltip = Component.translatableWithFallback(
                        "gui.iss_soph_bp.alchemist_cauldron.reagent_slot", "Brewing reagent");
            } else if (slot == 4) {
                tooltip = Component.translatableWithFallback(
                        "gui.iss_soph_bp.alchemist_cauldron.fill_slot", "empty into the cauldron");
            } else {
                tooltip = Component.translatableWithFallback(
                        "gui.iss_soph_bp.alchemist_cauldron.drain_slot", "fill from the cauldron");
            }
            slots.add(new CauldronSlot(inventory, slot, tooltip));
        }
    }

    @Override
    public void handlePacket(@NotNull CompoundTag compoundTag) {
    }

    public FluidStack[] getFluidContents() {
        var fluids = upgradeWrapper.getFluidContents();
        FluidStack[] result = new FluidStack[fluids.length];
        for (int i = 0; i < fluids.length; i++) result[i] = fluids[i].copy();
        return result;
    }

    public float getBrewProgress() {
        return upgradeWrapper.getBrewProgress();
    }

    public int getTankCapacity() {
        return upgradeWrapper.getCapacity(upgradeWrapper.getStorageWrapper());
    }

    private static class CauldronSlot extends SlotSuppliedHandler implements INameableEmptySlot {
        private final Component emptyTooltip;

        private CauldronSlot(Supplier<IItemHandler> inventory, int slot, Component emptyTooltip) {
            super(inventory, slot, -2000, -2000);
            this.emptyTooltip = emptyTooltip;
        }

        @Override
        public boolean hasEmptyTooltip() {
            return true;
        }

        @Override
        public @NotNull Component getEmptyTooltip() {
            return emptyTooltip;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return Math.min(stack.getMaxStackSize(), getMaxStackSize());
        }
    }
}
