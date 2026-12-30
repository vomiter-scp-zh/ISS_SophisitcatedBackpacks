package com.vomiter.iss_soph_bp.upgrade.scroll_forge;

import com.vomiter.iss_soph_bp.ISSHelper;
import com.vomiter.iss_soph_bp.registry.ISSBPDataComponents;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.NoneSpell;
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
            public boolean mayPickup(@NotNull Player player) {
                if (getItem().has(ISSBPDataComponents.SCROLL_FORGE_ERROR)){
                    return false;
                }
                if (ISSHelper.getScrollSpell(getItem()).getSpell() instanceof NoneSpell){
                    return false;
                }
                for (int i = 0; i < upgradeWrapper.getIngredientInventory().getSlots(); i++) {
                    if(upgradeWrapper.getIngredientInventory()
                            .extractItem(i, 1, true).isEmpty()) return false;
                }
                return super.mayPickup(player);
            }

            @Override
            public boolean mayPlace(@NotNull ItemStack stack) {
                return false;
            }

            @Override
            public void onTake(@NotNull Player player, @NotNull ItemStack stack) {
                super.onTake(player, stack);
                for (int i = 0; i < upgradeWrapper.getIngredientInventory().getSlots(); i++) {
                    upgradeWrapper.getIngredientInventory()
                            .extractItem(i, 1, false);
                }
                refreshResult();
            }
        });

        refreshResult();
    }

    public void refreshResult(){
        var spell = upgradeWrapper.getSelected();
        resultInventory.setItem(0, getUpgradeWrapper().createScroll(spell));
    }

    public void selectSpell(AbstractSpell spell) {
        upgradeWrapper.setSelected(spell);
        refreshResult();
        sendDataToServer(() -> {
            CompoundTag tag = new CompoundTag();
            tag.putString("selectedSpell", spell.getSpellId());
            return tag;
        });
    }

    @Override
    public void handlePacket(CompoundTag tag) {
        if (tag.contains("selectedSpell")) {
            var spell = SpellRegistry.getSpell(tag.getString("selectedSpell"));
            if (spell.canBeCraftedBy(player)) selectSpell(spell);
            else selectSpell(SpellRegistry.none());
        }
    }

    enum ActivityState {
        DISABLED,
        INK_ERROR,
        UNLEARNED_ERROR;
    }


}
