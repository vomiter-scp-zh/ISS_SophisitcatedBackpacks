package com.vomiter.iss_soph_bp.upgrade.arcane_anvil;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.p3pp3rf1y.sophisticatedcore.api.IStorageWrapper;
import net.p3pp3rf1y.sophisticatedcore.init.ModCoreDataComponents;
import net.p3pp3rf1y.sophisticatedcore.inventory.StatefulComponentItemHandler;
import net.p3pp3rf1y.sophisticatedcore.upgrades.UpgradeWrapperBase;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class ArcaneAnvilWrapper extends UpgradeWrapperBase<ArcaneAnvilWrapper, ArcaneAnvilItem> {
    private final ArcaneAnvilInventory inventory;

    protected ArcaneAnvilWrapper(IStorageWrapper storageWrapper, ItemStack upgrade,
                                 Consumer<ItemStack> upgradeSaveHandler) {
        super(storageWrapper, upgrade, upgradeSaveHandler);
        inventory = new ArcaneAnvilInventory();
    }

    public ArcaneAnvilInventory getInventory() {
        return inventory;
    }

    @Override
    public boolean canBeDisabled() {
        return false;
    }

    public class ArcaneAnvilInventory extends StatefulComponentItemHandler {
        public ArcaneAnvilInventory() {
            super(upgrade, ModCoreDataComponents.LENIENT_CONTAINER.get(), 2);
        }

        @Override
        protected void onContentsChanged(int slot, @NotNull ItemStack oldStack, @NotNull ItemStack newStack) {
            super.onContentsChanged(slot, oldStack, newStack);
            ArcaneAnvilWrapper.this.save();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return stack.isEmpty() || super.isItemValid(slot, stack);
        }

        void consumeInputs() {
            for (int slot = 0; slot < getSlots(); slot++) {
                ItemStack stack = getStackInSlot(slot);
                stacks.set(slot, stack.copyWithCount(stack.getCount() - 1));
            }
            parent.set(component, ItemContainerContents.fromItems(stacks));
            ArcaneAnvilWrapper.this.save();
        }
    }
}
