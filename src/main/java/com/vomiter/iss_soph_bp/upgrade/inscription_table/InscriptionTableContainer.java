package com.vomiter.iss_soph_bp.upgrade.inscription_table;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedcore.client.gui.INameableEmptySlot;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import org.jetbrains.annotations.NotNull;

import java.util.function.Supplier;

public class InscriptionTableContainer extends UpgradeContainerBase<InscriptionTableWrapper, InscriptionTableContainer> {

    public InscriptionTableContainer(Player player, int upgradeContainerId, InscriptionTableWrapper upgradeWrapper, UpgradeContainerType<InscriptionTableWrapper, InscriptionTableContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
        slots.add(new SlotSuppliedHandler(
                supplyFromWrapper(InscriptionTableWrapper::getBookInventory),
                0, -100, -100
        ));
        for (int i = 0; i < 12; i++) {
            slots.add(new ScrollSlot(
                    supplyFromWrapper(InscriptionTableWrapper::getScrollInventory),
                    i, -100, -100
            ));
        }
    }

    @Override
    public void handlePacket(@NotNull CompoundTag compoundTag) {

    }

    public class ScrollSlot extends SlotSuppliedHandler implements INameableEmptySlot {

        private final int slotIndex;

        public ScrollSlot(Supplier<IItemHandler> itemHandlerSupplier,
                          int slot, int xPosition, int yPosition) {
            super(itemHandlerSupplier, slot, xPosition, yPosition);
            this.slotIndex = slot;
        }

        @Override
        public boolean mayPlace(@NotNull ItemStack stack) {
            return !stack.isEmpty() && getItemHandler().insertItem(slotIndex, stack.copyWithCount(1), true).isEmpty();
        }

        @Override
        public boolean hasEmptyTooltip() {
            return false;
        }

        @Override
        public @NotNull Component getEmptyTooltip() {
            return Component.empty();
        }
    }
}
