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
    public ScrollForgeContainer(Player player, int upgradeContainerId, ScrollForgeWrapper upgradeWrapper, UpgradeContainerType<ScrollForgeWrapper, ScrollForgeContainer> type) {
        super(player, upgradeContainerId, upgradeWrapper, type);
        for (int i = 0; i < upgradeWrapper.getIngredientInventory().getSlots(); i++) {
            slots.add(new SlotSuppliedHandler(
                    supplyFromWrapper(ScrollForgeWrapper::getIngredientInventory),
                    i,
                    -100, -100
            ));
        }
        slots.add(new Slot(upgradeWrapper.getResultInventory(), 0, -100, -100){

            @Override
            public boolean mayPickup(@NotNull Player player) {
                if (getItem().has(ISSBPDataComponents.SCROLL_FORGE_ERROR)){
                    return false;
                }
                var spellData = ISSHelper.getScrollSpell(getItem());
                var spell = spellData.getSpell();
                if (spell instanceof NoneSpell || !spell.canBeCraftedBy(player) || !spell.isEnabled()){
                    set(ItemStack.EMPTY);
                    return false;
                }
                if (!upgradeWrapper.canMakeScrollWithIngredients(spellData)) return false;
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
                upgradeWrapper.refreshResult(player);
            }
        });

        upgradeWrapper.refreshResult(player);
    }

    public void selectSpell(AbstractSpell spell) {
        upgradeWrapper.setSelected(spell);
        upgradeWrapper.refreshResult(player);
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
            if (spell instanceof NoneSpell || !spell.canBeCraftedBy(player) || !spell.isEnabled()){
                selectSpell(SpellRegistry.none());
                return;
            }
            selectSpell(spell);
        }
    }

    enum ActivityState {
        DISABLED,
        INK_ERROR,
        UNLEARNED_ERROR;
    }


}
