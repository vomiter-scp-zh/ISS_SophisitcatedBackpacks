package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.ISSHelper;
import io.redspace.ironsspellbooks.api.spells.SpellData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.common.gui.SlotSuppliedHandler;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.UpgradeContainerType;
import org.jetbrains.annotations.NotNull;

public class ScrollForgeContainer extends UpgradeContainerBase<ScrollForgeWrapper, ScrollForgeContainer> {
    private final ResultContainer resultInventory = new ResultContainer();
    public ScrollForgeContainer(Player player, int upgradeContainerId, ScrollForgeWrapper upgradeWrapper, UpgradeContainerType<ScrollForgeWrapper, ScrollForgeContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
        for (int i = 0; i < upgradeWrapper.getIngredientInventory().getSlots(); i++) {
            slots.add(new SlotSuppliedHandler(
                    supplyFromWrapper(ScrollForgeWrapper::getIngredientInventory),
                    i,
                    -100, -100
            ));
        }
        slots.add(new Slot(resultInventory, 0, -100, -100){
            @Override
            public void onTake(Player player, ItemStack stack) {
                super.onTake(player, stack);
                for (int i = 0; i < upgradeWrapper.getIngredientInventory().getSlots(); i++) {
                    upgradeWrapper.getIngredientInventory()
                            .extractItem(i, 1, false);
                }
                refreshResult();
            }
        });
    }

    public void refreshResult(){
        var spell = upgradeWrapper.getSelected();
        resultInventory.setItem(0, ISSHelper.createScroll(new SpellData(upgradeWrapper.getSelected(), spell.getMinLevelForRarity(upgradeWrapper.getInkRarity()))));
    }

    @Override
    public void handlePacket(@NotNull CompoundTag compoundTag) {

    }
}
