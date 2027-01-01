package com.vomiter.iss_soph_bp.upgrade.arcane_anvil;

import com.vomiter.iss_soph_bp.compat.ISSCompat;
import io.redspace.ironsspellbooks.gui.arcane_anvil.ArcaneAnvilMenu;
import io.redspace.ironsspellbooks.item.Scroll;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import net.p3pp3rf1y.sophisticatedcore.upgrades.IUpgradeWrapper;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;
import java.util.function.BiFunction;

public class ArcaneAnvilContainer extends UpgradeContainerBase<ArcaneAnvilWrapper, ArcaneAnvilContainer> {
    private final ArcaneAnvilMenuDelegate anvilMenu;
    private final Slot resultSlot;

    public ArcaneAnvilContainer(Player player, int upgradeContainerId, ArcaneAnvilWrapper upgradeWrapper,
                               UpgradeContainerType<ArcaneAnvilWrapper, ArcaneAnvilContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
        anvilMenu = new ArcaneAnvilMenuDelegate(player);

        for (int i = 0; i < 2; i++) {
            slots.add(new SlotSuppliedHandler(supplyFromWrapper(ArcaneAnvilWrapper::getInventory), i, -100, -100) {
                @Override
                public void setChanged() {
                    super.setChanged();
                    refreshRecipeResult();
                }
            });
        }
        resultSlot = anvilMenu.getSlot(anvilMenu.getResultSlot());
        resultSlot.x = -100;
        resultSlot.y = -100;
        slots.add(resultSlot);

        refreshRecipeResult();
    }

    @Override
    public void handlePacket(@NotNull CompoundTag compoundTag) {
    }

    @Override
    public void setUpgradeWrapper(IUpgradeWrapper updatedUpgradeWrapper) {
        super.setUpgradeWrapper(updatedUpgradeWrapper);
        refreshRecipeResult();
    }

    @Override
    public void refreshRecipeResult() {
        anvilMenu.refreshInputs();
    }

    @Override
    public boolean allowsPickupAll(Slot slot) {
        return slot != resultSlot;
    }

    private static ContainerLevelAccess playerAccess(Player player) {
        if (player.level().isClientSide()) {
            return ContainerLevelAccess.NULL;
        }
        return new ContainerLevelAccess() {
            @Override
            public <T> Optional<T> evaluate(BiFunction<Level, BlockPos, T> function) {
                return Optional.ofNullable(function.apply(player.level(), player.blockPosition()));
            }
        };
    }

    private class ArcaneAnvilMenuDelegate extends ArcaneAnvilMenu {
        private ArcaneAnvilMenuDelegate(Player player) {
            super(0, new Inventory(player), playerAccess(player));
        }

        private void refreshInputs() {
            ItemStack base = upgradeWrapper.getInventory().getStackInSlot(0).copyWithCount(1);
            ItemStack modifier = upgradeWrapper.getInventory().getStackInSlot(1).copyWithCount(1);
            if (ItemStack.matches(base, inputSlots.getItem(0))
                    && ItemStack.matches(modifier, inputSlots.getItem(1))) {
                return;
            }

            inputSlots.setItem(0, base);
            inputSlots.setItem(1, modifier);
            if (isBlankScroll(base) || isBlankScroll(modifier)) {
                resultSlots.setItem(0, ItemStack.EMPTY);
                return;
            }
            createResult();
        }

        private boolean isBlankScroll(ItemStack stack) {
            return stack.getItem() instanceof Scroll && !ISSCompat.get().hasScrollData(stack);
        }

        @Override
        public void slotsChanged(Container container) {
        }

        @Override
        protected boolean mayPickup(Player player, boolean hasStack) {
            return hasStack && !inputSlots.getItem(0).isEmpty() && !inputSlots.getItem(1).isEmpty();
        }

        @Override
        protected void onTake(Player player, ItemStack stack) {
            super.onTake(player, stack); //super only consumed copied ingredients
            upgradeWrapper.getInventory().consumeInputs(); //consume real ingredient from wrapper
            refreshInputs();
        }
    }
}
